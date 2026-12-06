package sophisticated.building.gametest;

import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import sophisticated.building.ServerConfig;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.network.message.ModifierSettingsPacket;
import sophisticated.building.network.message.BuildRequestPacket;
import sophisticated.building.platform.Services;
import sophisticated.building.systems.ServerBlockPlacer;
import sophisticated.building.utilities.BlockEntry;
import sophisticated.building.utilities.BlockSet;
import sophisticated.building.utilities.ModifierLimits;

import java.util.ArrayList;
import java.util.List;

import static sophisticated.building.gametest.GameTestSupport.*;

/**
 * What a modified client can send, through the server checks behind a build request ({@link sophisticated.building.systems.BuildRequests}) (audit-core S1 to S4, B2, B3): block
 * states that do not belong to the charged item, states without an item, operator blocks, items that are not held,
 * far and overflowing positions, huge counts, many modifiers, parallel breaks and request floods. None of it may place,
 * break or queue anything; the positive controls show that the same request with honest values is accepted.
 */
public class HostilePacketGameTest {

    private static final BlockPos REL = new BlockPos(1, 1, 1);
    private static final BlockState STONE = Blocks.STONE.defaultBlockState();

    //The server's own checks behind a build request (BuildRequests hands its blocks to these), with any block set
    private static void sendPlace(ServerPlayer player, BlockSet blocks, long placeTime) {
        if (SophisticatedBuilding.SERVER_BLOCK_PLACER.acquireRequest(player)) {
            SophisticatedBuilding.SERVER_BLOCK_PLACER.placeBlocksDelayed(player, blocks, placeTime);
        }
    }

    private static void sendBreak(ServerPlayer player, BlockSet blocks) {
        if (SophisticatedBuilding.SERVER_BLOCK_PLACER.acquireRequest(player)) {
            SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(player, blocks);
        }
    }

    private static BlockSet single(BlockPos pos, BlockEntry entry) {
        return new BlockSet(List.of(entry), pos, pos, false);
    }

    private static int pending(ServerPlayer player, boolean breakingOnly) {
        int count = 0;
        for (ServerBlockPlacer.DelayedEntry entry : SophisticatedBuilding.SERVER_BLOCK_PLACER.getDelayedEntries()) {
            if (entry.player() == player && (!breakingOnly || entry.breaking())) count++;
        }
        return count;
    }

    private static ServerPlayer survivalHolding(GameTestHelper helper, ItemStack held) {
        ServerPlayer player = spawnPlayer(helper, GameType.SURVIVAL);
        player.getInventory().setItem(0, held);
        return player;
    }

    //region S1

    @GameTest(environment = "effortlessbuildingexpanded-gametest:hostile_packet")
    public void honestRequestIsAccepted(GameTestHelper helper) {
        ServerPlayer player = survivalHolding(helper, new ItemStack(Items.STONE, 4));
        try (var config = ConfigScope.baseline()) {
            BlockPos pos = helper.absolutePos(REL);
            sendPlace(player, single(pos, place(pos, STONE)), 0);
            expectEquals(helper, "queued requests", 1, pending(player, false));
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    //Survival: pay one dirt, place a diamond block
    @GameTest(environment = "effortlessbuildingexpanded-gametest:hostile_packet")
    public void stateOfAnotherItemIsRefused(GameTestHelper helper) {
        ServerPlayer player = survivalHolding(helper, new ItemStack(Items.DIRT, 4));
        try (var config = ConfigScope.baseline()) {
            BlockPos pos = helper.absolutePos(REL);
            sendPlace(player, single(pos, new BlockEntry(pos, Blocks.DIAMOND_BLOCK.defaultBlockState(), Items.DIRT)), 0);
            expectEquals(helper, "queued requests", 0, pending(player, false));
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    @GameTest(environment = "effortlessbuildingexpanded-gametest:hostile_packet")
    public void statesWithoutAnItemAreRefused(GameTestHelper helper) {
        ServerPlayer player = survivalHolding(helper, new ItemStack(Items.DIRT, 4));
        try (var config = ConfigScope.baseline()) {
            BlockPos pos = helper.absolutePos(REL);
            BlockState[] states = {Blocks.LAVA.defaultBlockState(), Blocks.WATER.defaultBlockState(), Blocks.FIRE.defaultBlockState(),
                    Blocks.NETHER_PORTAL.defaultBlockState(), Blocks.END_PORTAL.defaultBlockState(), Blocks.AIR.defaultBlockState()};
            for (BlockState state : states) {
                //Charged to dirt (held), and to the items players hold for these blocks
                sendPlace(player, single(pos, new BlockEntry(pos, state, Items.DIRT)), 0);
                sendPlace(player, single(pos, new BlockEntry(pos, state, Items.LAVA_BUCKET)), 0);
                sendPlace(player, single(pos, new BlockEntry(pos, state, null)), 0);
            }
            expectEquals(helper, "queued requests", 0, pending(player, false));
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    //Spawners, barriers, bedrock and command blocks have an item but only operators in creative place them
    @GameTest(environment = "effortlessbuildingexpanded-gametest:hostile_packet")
    public void operatorBlocksAreRefusedForPlayersWithoutOperatorCreative(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(REL);
        net.minecraft.world.item.Item[] items = {Items.SPAWNER, Items.BARRIER, Items.BEDROCK, Items.COMMAND_BLOCK, Items.STRUCTURE_BLOCK, Items.JIGSAW};
        for (GameType mode : new GameType[]{GameType.SURVIVAL, GameType.CREATIVE}) {
            for (net.minecraft.world.item.Item item : items) {
                ServerPlayer player = spawnPlayer(helper, mode);
                try (var config = ConfigScope.baseline()) {
                    expectFalse(helper, player.hasPermissions(2), "The test player must not be an operator");
                    player.getInventory().setItem(0, new ItemStack(item, 2));
                    BlockState state = ((net.minecraft.world.item.BlockItem) item).getBlock().defaultBlockState();
                    sendPlace(player, single(pos, new BlockEntry(pos, state, item)), 0);
                    expectEquals(helper, mode + " " + item + " queued requests", 0, pending(player, false));
                } finally {
                    removePlayer(player);
                }
            }
        }
        helper.succeed();
    }

    @GameTest(environment = "effortlessbuildingexpanded-gametest:hostile_packet")
    public void itemThatIsNotHeldIsRefused(GameTestHelper helper) {
        ServerPlayer player = survivalHolding(helper, new ItemStack(Items.DIRT, 4));
        try (var config = ConfigScope.baseline()) {
            player.getInventory().setItem(1, new ItemStack(Items.STONE, 4));
            BlockPos pos = helper.absolutePos(REL);
            sendPlace(player, single(pos, place(pos, STONE)), 0);
            expectEquals(helper, "queued requests for stone with dirt in hand", 0, pending(player, false));
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    @GameTest(environment = "effortlessbuildingexpanded-gametest:hostile_packet")
    public void bagRequestsMustUseTheBagsItems(GameTestHelper helper) {
        ItemStack bag = new ItemStack(SophisticatedBuilding.RANDOMIZER_BAG_ITEM.get());
        SophisticatedBuilding.RANDOMIZER_BAG_ITEM.get().getBagInventory(bag).setStackInSlot(0, new ItemStack(Items.STONE, 1));
        ServerPlayer player = survivalHolding(helper, bag);
        try (var config = ConfigScope.baseline()) {
            player.getInventory().setItem(1, new ItemStack(Items.DIRT, 4));
            player.getInventory().setItem(2, new ItemStack(Items.STONE, 4));
            BlockPos pos = helper.absolutePos(REL);
            sendPlace(player, single(pos, place(pos, Blocks.DIRT.defaultBlockState())), 0);
            expectEquals(helper, "queued requests for dirt, which is not in the bag", 0, pending(player, false));
            sendPlace(player, single(pos, place(pos, STONE)), 0);
            expectEquals(helper, "queued requests for stone from the bag", 1, pending(player, false));
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    //A request without states cannot break through the place packet, a break request cannot place through its states
    @GameTest(environment = "effortlessbuildingexpanded-gametest:hostile_packet")
    public void placePacketCannotBreakAndBreakPacketCannotPlace(GameTestHelper helper) {
        ServerPlayer survival = survivalHolding(helper, new ItemStack(Items.STONE, 4));
        ServerPlayer creative = spawnPlayer(helper, GameType.CREATIVE);
        try (var config = ConfigScope.baseline()) {
            BlockPos stonePos = helper.absolutePos(REL);
            helper.setBlock(REL, Blocks.STONE);
            sendPlace(survival, single(stonePos, new BlockEntry(stonePos, null, Items.STONE)), 0);
            expectEquals(helper, "queued requests of a place packet without states", 0, pending(survival, false));

            BlockPos airPos = helper.absolutePos(new BlockPos(2, 1, 1));
            creative.getInventory().setItem(0, new ItemStack(Items.DIAMOND_BLOCK));
            sendBreak(creative, single(airPos, new BlockEntry(airPos, Blocks.DIAMOND_BLOCK.defaultBlockState(), Items.DIAMOND_BLOCK)));
            helper.assertBlockPresent(Blocks.AIR, new BlockPos(2, 1, 1));
        } finally {
            removePlayer(survival);
            removePlayer(creative);
        }
        helper.succeed();
    }

    //endregion

    //region S2

    //A request has no counts to inflate; its few fields are checked while decoding
    @GameTest(environment = "effortlessbuildingexpanded-gametest:hostile_packet")
    public void malformedRequestsAreRefusedWhileDecoding(GameTestHelper helper) {
        expectDecoderException(helper, "an unknown build mode", request(255, 0, 1));
        expectDecoderException(helper, "unknown option bits", request(0, 1 << 20, 1));
        expectDecoderException(helper, "no anchor", request(0, 0, 0));
        expectDecoderException(helper, "four anchors", request(0, 0, 4));
        helper.succeed();
    }

    private static FriendlyByteBuf request(int mode, int options, int anchors) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeByte(0).writeByte(mode);
        buf.writeVarInt(options);
        buf.writeByte(0).writeByte(anchors);
        buf.writeLong(0);
        return buf;
    }

    private static void expectDecoderException(GameTestHelper helper, String what, FriendlyByteBuf buf) {
        try {
            new BuildRequestPacket(buf);
        } catch (DecoderException expected) {
            return;
        }
        helper.fail(what + " should be refused while decoding");
    }

    //endregion

    //region Positions

    @GameTest(environment = "effortlessbuildingexpanded-gametest:hostile_packet")
    public void farAndOverflowingPositionsAreRefused(GameTestHelper helper) {
        ServerPlayer player = survivalHolding(helper, new ItemStack(Items.STONE, 64));
        try (var config = ConfigScope.baseline()) {
            BlockPos start = helper.absolutePos(REL);
            int[] xs = {Integer.MIN_VALUE, Integer.MAX_VALUE, 30_000_000, -30_000_000, start.getX() + 100};
            for (int x : xs) {
                BlockPos far = new BlockPos(x, start.getY(), start.getZ());
                sendPlace(player, new BlockSet(List.of(place(start, STONE), place(far, STONE)), start, start, false), 0);
                sendPlace(player, new BlockSet(List.of(place(far, STONE)), far, far, false), 0);
            }
            BlockPos high = new BlockPos(start.getX(), Integer.MAX_VALUE, start.getZ());
            sendPlace(player, new BlockSet(List.of(place(start, STONE), place(high, STONE)), start, start, false), 0);
            expectEquals(helper, "queued requests", 0, pending(player, false));
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    //endregion

    //region S4

    @GameTest(environment = "effortlessbuildingexpanded-gametest:hostile_packet")
    public void manyModifiersAreCappedAndStripped(GameTestHelper helper) {
        ServerPlayer player = survivalHolding(helper, new ItemStack(Items.STONE, 64));
        try (var config = ConfigScope.baseline()) {
            ListTag list = new ListTag();
            for (int i = 0; i < 2000; i++) {
                CompoundTag mirror = new CompoundTag();
                mirror.putString("type", "Mirror");
                mirror.putBoolean("enabled", true);
                mirror.putInt("radius", 1_000_000);
                mirror.putString("junk", "x".repeat(200));
                list.add(mirror);
            }
            CompoundTag array = new CompoundTag();
            array.putString("type", "Array");
            array.putBoolean("enabled", true);
            array.put("offset", new IntArrayTag(new int[500]));
            array.putInt("count", Integer.MAX_VALUE);
            list.add(0, array);
            CompoundTag tag = new CompoundTag();
            tag.put(ModifierLimits.LIST_KEY, list);
            ModifierSettingsPacket.ServerHandler.handleServer(new ModifierSettingsPacket(tag), player);

            CompoundTag stored = Services.PLATFORM.getPersistentData(player).getCompoundOrEmpty(ModifierSettingsPacket.DATA_KEY);
            ListTag storedList = stored.getListOrEmpty(ModifierLimits.LIST_KEY);
            expectTrue(helper, storedList.size() <= ModifierLimits.MAX_MODIFIERS, "stored " + storedList.size() + " modifiers");
            for (int i = 0; i < storedList.size(); i++) {
                expectFalse(helper, storedList.getCompoundOrEmpty(i).contains("junk"), "unknown key kept");
                expectFalse(helper, storedList.getCompoundOrEmpty(i).contains("offset"), "malformed offset kept");
            }

            //The reach of 2000 mirrors would have allowed this block; with the cap it is out of reach
            BlockPos start = helper.absolutePos(REL);
            BlockPos far = start.above(400);
            sendPlace(player, new BlockSet(List.of(place(start, STONE), place(far, STONE)), start, start, false), 0);
            expectEquals(helper, "queued requests with a block 400 above", 0, pending(player, false));
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    //endregion

    //region S3, B3

    @GameTest(environment = "effortlessbuildingexpanded-gametest:hostile_packet")
    public void parallelBreaksAreQueuedOnePerPlayer(GameTestHelper helper) {
        ServerPlayer player = spawnPlayer(helper, GameType.SURVIVAL);
        try (var config = ConfigScope.baseline()) {
            player.getInventory().setItem(0, new ItemStack(Items.IRON_PICKAXE));
            fabricValue(ServerConfig.validation.maxRequestsPerSecond).set(1000);
            for (int x = 1; x <= 5; x++) helper.setBlock(new BlockPos(x, 1, 1), Blocks.STONE);
            for (int x = 1; x <= 5; x++) {
                BlockPos pos = helper.absolutePos(new BlockPos(x, 1, 1));
                sendBreak(player, single(pos, breaking(pos)));
            }
            expectEquals(helper, "pending breaks after 5 break packets in one tick", 1, pending(player, true));
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    @GameTest(environment = "effortlessbuildingexpanded-gametest:hostile_packet")
    public void packetFloodIsLimitedPerSecond(GameTestHelper helper) {
        ServerPlayer player = survivalHolding(helper, new ItemStack(Items.STONE, 64));
        try (var config = ConfigScope.baseline()) {
            fabricValue(ServerConfig.validation.maxRequestsPerSecond).set(5);
            for (int i = 0; i < 12; i++) {
                BlockPos pos = helper.absolutePos(new BlockPos(1 + i % 6, 1, 1 + i / 6));
                sendPlace(player, single(pos, place(pos, STONE)), 0);
            }
            expectEquals(helper, "queued requests of 12 packets with a budget of 5", 5, pending(player, false));
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    @GameTest(environment = "effortlessbuildingexpanded-gametest:hostile_packet")
    public void queueIsBoundedAndTheApplyTimeIsClamped(GameTestHelper helper) {
        ServerPlayer player = survivalHolding(helper, new ItemStack(Items.STONE, 64));
        try (var config = ConfigScope.baseline()) {
            fabricValue(ServerConfig.validation.maxRequestsPerSecond).set(1000);
            long now = helper.getLevel().getGameTime();
            for (int i = 0; i < 30; i++) {
                BlockPos pos = helper.absolutePos(new BlockPos(1 + i % 6, 1, 1 + i / 6));
                sendPlace(player, single(pos, place(pos, STONE)), now + 1_000_000_000L);
            }
            expectEquals(helper, "queued requests", ServerBlockPlacer.MAX_PENDING_PER_PLAYER, pending(player, false));
            for (ServerBlockPlacer.DelayedEntry entry : SophisticatedBuilding.SERVER_BLOCK_PLACER.getDelayedEntries()) {
                if (entry.player() == player) {
                    expectTrue(helper, entry.placeTime() <= now + ServerBlockPlacer.MAX_APPLY_DELAY_TICKS,
                            "apply time " + (entry.placeTime() - now) + " ticks ahead");
                }
            }
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    //endregion

    //region B2

    @GameTest(environment = "effortlessbuildingexpanded-gametest:hostile_packet")
    public void queuedRequestIsDroppedAfterAChangeOfDimension(GameTestHelper helper) {
        ServerPlayer player = survivalHolding(helper, new ItemStack(Items.STONE, 4));
        ServerLevel overworld = helper.getLevel();
        ServerLevel nether = overworld.getServer().getLevel(Level.NETHER);
        expectTrue(helper, nether != null, "The test server has no nether");
        try (var config = ConfigScope.baseline()) {
            BlockPos pos = helper.absolutePos(REL);
            sendPlace(player, single(pos, place(pos, STONE)), 0);
            expectEquals(helper, "queued requests", 1, pending(player, false));

            player.setServerLevel(nether);
            SophisticatedBuilding.SERVER_BLOCK_PLACER.tick();
            expectEquals(helper, "queued requests after the player is in the nether", 0, pending(player, false));
            expectTrue(helper, nether.getBlockState(pos).isAir(), "Nothing may be placed in the nether");
        } finally {
            player.setServerLevel(overworld);
            removePlayer(player);
        }
        helper.succeed();
    }

    //endregion

    //region B1, B9

    //Bag in hand, build mode off: one block costs one item (before: two, and the last item was lost)
    @GameTest(environment = "effortlessbuildingexpanded-gametest:hostile_packet")
    public void bagInVanillaModeChargesOneItemPerBlock(GameTestHelper helper) {
        for (int stock : new int[]{1, 3}) {
            ItemStack bag = new ItemStack(SophisticatedBuilding.RANDOMIZER_BAG_ITEM.get());
            SophisticatedBuilding.RANDOMIZER_BAG_ITEM.get().getBagInventory(bag).setStackInSlot(0, new ItemStack(Items.STONE, 1));
            ServerPlayer player = survivalHolding(helper, bag);
            try (var config = ConfigScope.baseline()) {
                player.getInventory().setItem(1, new ItemStack(Items.STONE, stock));
                helper.setBlock(REL, Blocks.COBBLESTONE);
                BlockPos floor = helper.absolutePos(REL);
                InteractionResult result = bag.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                        new BlockHitResult(Vec3.atCenterOf(floor), Direction.UP, floor, false)));
                expectTrue(helper, result.consumesAction(), "useOn result " + result);
                helper.assertBlockPresent(Blocks.STONE, REL.above());
                expectEquals(helper, "stone left from " + stock, stock - 1, count(player, Items.STONE));
            } finally {
                removePlayer(player);
            }
            helper.setBlock(REL.above(), Blocks.AIR);
        }
        helper.succeed();
    }

    //Mining ice succeeds (water above a solid block on NeoForge and Forge, like vanilla) and counts as a build step that can be undone
    @GameTest(environment = "effortlessbuildingexpanded-gametest:hostile_packet")
    public void brokenIceCountsAsBroken(GameTestHelper helper) {
        ServerPlayer player = spawnPlayer(helper, GameType.SURVIVAL);
        try (var config = ConfigScope.baseline()) {
            player.getInventory().setItem(0, new ItemStack(Items.IRON_PICKAXE));
            helper.setBlock(REL, Blocks.STONE);
            helper.setBlock(REL.above(), Blocks.ICE);
            BlockPos ice = helper.absolutePos(REL.above());
            SophisticatedBuilding.SERVER_BLOCK_PLACER.applyBlockSet(player, single(ice, breaking(ice)));
            //Fabric never turns ice into water (FabricBlockEventHelper.doesBrokenIceTurnIntoWater), NeoForge and Forge do: only the fixed branch
            expectFalse(helper, helper.getBlockState(REL.above()).is(Blocks.ICE), "The ice should be gone");
            var undo = SophisticatedBuilding.UNDO_REDO.undoStacks.get(player.getUUID());
            expectTrue(helper, undo != null && !undo.isEmpty(), "The broken ice should be on the undo stack");
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    //endregion
}
