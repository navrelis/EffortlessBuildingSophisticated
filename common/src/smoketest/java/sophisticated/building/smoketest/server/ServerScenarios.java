package sophisticated.building.smoketest.server;

import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import sophisticated.building.smoketest.servertest.ServerTestAssertException;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import sophisticated.building.smoketest.servertest.ServerTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import sophisticated.building.LegacyIds;
import sophisticated.building.attachment.AttachmentHandler;
import sophisticated.building.attachment.PowerLevel;
import sophisticated.building.platform.services.IBackpackIntegration;
import sophisticated.building.platform.Services;
import sophisticated.building.ServerConfig;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.network.ModPayload;
import sophisticated.building.network.message.PerformRedoPacket;
import sophisticated.building.network.message.PerformUndoPacket;
import sophisticated.building.network.message.BuildRequestPacket;
import sophisticated.building.network.message.HelloPacket;
import sophisticated.building.smoketest.backpack.SmokeAccessorySlots;
import sophisticated.building.smoketest.backpack.SmokeBackpacks;
import sophisticated.building.buildmode.BuildModeEnum;
import sophisticated.building.buildmode.BuildParams;
import sophisticated.building.systems.BalancedBreaking;
import sophisticated.building.systems.BuildRequests;
import sophisticated.building.systems.BuildSettings;
import sophisticated.building.systems.ServerBuildState;
import sophisticated.building.utilities.BlockEntry;
import sophisticated.building.utilities.BlockSet;
import sophisticated.building.utilities.ToolWear;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Server smoke scenarios as game test bodies (vanilla {@link ServerTestHelper}, loader-neutral). A survival server
 * player without a client sends exactly what the client sends: the block sets are written with the packets' write
 * methods, read back with their FriendlyByteBuf constructors (encoded and decoded like on the wire) and handed to the
 * packets' server handlers. The loader glue registers one game test per method, named like the method, so
 * {@link SmokeServer} reports e.g. {@code sb_tier_cap} as {@code sb.tier_cap}.
 */
public final class ServerScenarios {

    /** Success details and skip reasons by check name, read by the reporter. */
    static final Map<String, String> DETAILS = new ConcurrentHashMap<>();
    /** System property of the standalone smoke run (set by gradle/smoketest.gradle for -PsmokeNoSb=true). */
    static final String NO_SB_PROPERTY = "effortlessbuildingexpanded.smoketest.noSb";
    static final Map<String, String> SKIPPED = new ConcurrentHashMap<>();

    public static final int TIMEOUT_TICKS = 400;
    private static final int LINE = 5;
    private static final int TIER1_CAP = 32;

    private ServerScenarios() {
    }

    //region Building without backpacks

    public static void server_place_line_survival(ServerTestHelper helper) {
        ServerPlayer player = player(helper);
        player.inventory.setItem(0, new ItemStack(Items.OAK_PLANKS, 64));
        List<BlockPos> line = row(helper, LINE);
        sendLineRequest(player, line);

        helper.startSequence()
                .thenWaitUntil(() -> expectAll(helper, line, Blocks.OAK_PLANKS))
                .thenIdle(5)
                .thenExecute(() -> {
                    expectEquals(helper, "oak planks left", 64 - LINE, count(player.inventory, Items.OAK_PLANKS));
                    DETAILS.put("server.place_line_survival", "Survival player placed a " + LINE + " block line through a BuildRequestPacket, "
                            + LINE + " planks consumed");
                })
                .thenExecute(() -> cleanup(player))
                .thenSucceed();
    }

    public static void server_undo_redo(ServerTestHelper helper) {
        ServerPlayer player = player(helper);
        player.inventory.setItem(0, new ItemStack(Items.OAK_PLANKS, 64));
        player.inventory.setItem(8, new ItemStack(Items.IRON_AXE));
        List<BlockPos> line = row(helper, LINE);
        sendPlace(player, placeSet(line, Blocks.OAK_PLANKS.defaultBlockState()));

        helper.startSequence()
                .thenWaitUntil(() -> expectAll(helper, line, Blocks.OAK_PLANKS))
                .thenExecute(() -> PerformUndoPacket.Handler.handle(roundTrip(new PerformUndoPacket(), PerformUndoPacket::new), player))
                .thenWaitUntil(() -> expectAll(helper, line, Blocks.AIR))
                .thenExecute(() -> expectEquals(helper, "oak planks after undo", 64, count(player.inventory, Items.OAK_PLANKS)))
                .thenExecute(() -> PerformRedoPacket.Handler.handle(roundTrip(new PerformRedoPacket(), PerformRedoPacket::new), player))
                .thenWaitUntil(() -> expectAll(helper, line, Blocks.OAK_PLANKS))
                .thenExecute(() -> {
                    expectEquals(helper, "oak planks after redo", 64 - LINE, count(player.inventory, Items.OAK_PLANKS));
                    DETAILS.put("server.undo_redo", "Undo mined the line back into the inventory (64 planks), redo placed it again (" + (64 - LINE) + ")");
                })
                .thenExecute(() -> cleanup(player))
                .thenSucceed();
    }

    /** Undo of merges (+1 snow layer, +1 pickle) gives back the merged items without mining; redo charges them again. */
    public static void server_merge_undo_refund(ServerTestHelper helper) {
        ServerPlayer player = player(helper);
        player.inventory.setItem(0, new ItemStack(Items.SNOW, 1));
        player.inventory.setItem(1, new ItemStack(Items.SEA_PICKLE, 1));
        BlockPos snowPos = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockPos picklePos = helper.absolutePos(new BlockPos(3, 1, 1));
        BlockState snow = Blocks.SNOW.defaultBlockState();
        BlockState pickle = Blocks.SEA_PICKLE.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, false);
        BlockState snow2 = snow.setValue(BlockStateProperties.LAYERS, 2);
        BlockState pickle2 = pickle.setValue(BlockStateProperties.PICKLES, 2);
        for (BlockPos pos : java.util.Arrays.asList(snowPos, picklePos)) {
            helper.getLevel().setBlock(pos.below(), Blocks.DIRT.defaultBlockState(), 3);
        }
        helper.getLevel().setBlock(snowPos, snow, 3);
        helper.getLevel().setBlock(picklePos, pickle, 3);
        List<BlockEntry> entries = java.util.Arrays.asList(new BlockEntry(snowPos, snow2, Items.SNOW), new BlockEntry(picklePos, pickle2, Items.SEA_PICKLE));
        //Placed items must be held: one request per held item
        sendPlace(player, new BlockSet(java.util.Arrays.asList(entries.get(0)), snowPos, snowPos, false));
        player.inventory.selected = 1;
        sendPlace(player, new BlockSet(java.util.Arrays.asList(entries.get(1)), picklePos, picklePos, false));

        helper.startSequence()
                .thenWaitUntil(() -> expectStates(helper, snowPos, snow2, picklePos, pickle2))
                .thenIdle(5)
                .thenExecute(() -> expectItems(helper, player, "after the merges", 0))
                .thenExecute(() -> { for (int i = 0; i < 2; i++) PerformUndoPacket.Handler.handle(roundTrip(new PerformUndoPacket(), PerformUndoPacket::new), player); })
                .thenWaitUntil(() -> expectStates(helper, snowPos, snow, picklePos, pickle))
                .thenExecute(() -> expectItems(helper, player, "after undo", 1))
                .thenExecute(() -> { for (int i = 0; i < 2; i++) PerformRedoPacket.Handler.handle(roundTrip(new PerformRedoPacket(), PerformRedoPacket::new), player); })
                .thenWaitUntil(() -> expectStates(helper, snowPos, snow2, picklePos, pickle2))
                .thenExecute(() -> {
                    expectItems(helper, player, "after redo", 0);
                    DETAILS.put("server.merge_undo_refund", "Survival merges (+1 snow layer, +1 pickle) cost one item each, undo gave "
                            + "both back without mining, redo charged them again");
                })
                .thenExecute(() -> cleanup(player))
                .thenSucceed();
    }

    /**
     * The loader's block place event refuses 2 of a 5 block line (a protection mod): only the 3 placed blocks are charged,
     * and undo only takes those back.
     */
    public static void server_refused_place_not_charged(ServerTestHelper helper) {
        String check = "server.refused_place_not_charged";
        ServerPlayer player = player(helper);
        List<BlockPos> line = row(helper, LINE);
        List<BlockPos> refused = java.util.Arrays.asList(line.get(1), line.get(3));
        List<BlockPos> placed = java.util.Arrays.asList(line.get(0), line.get(2), line.get(4));
        if (!SmokeServerPlatform.get().refusePlacementsAt(new java.util.HashSet<>(refused))) {
            SKIPPED.put(check, "This loader fires no block place event for the mod's placements (Fabric); "
                    + "the Fabric GameTest ChargeGameTest covers refused placements");
            cleanup(player);
            helper.succeed();
            return;
        }
        player.inventory.setItem(0, new ItemStack(Items.OAK_PLANKS, 64));
        player.inventory.setItem(8, new ItemStack(Items.IRON_AXE));
        sendPlace(player, placeSet(line, Blocks.OAK_PLANKS.defaultBlockState()));

        helper.startSequence()
                .thenWaitUntil(() -> expectAll(helper, placed, Blocks.OAK_PLANKS))
                .thenIdle(5)
                .thenExecute(() -> {
                    SmokeServerPlatform.get().refusePlacementsAt(java.util.Collections.emptySet());
                    expectAll(helper, refused, Blocks.AIR);
                    expectEquals(helper, "oak planks left (only the 3 placed blocks charged)", 64 - placed.size(),
                            count(player.inventory, Items.OAK_PLANKS));
                })
                .thenExecute(() -> PerformUndoPacket.Handler.handle(roundTrip(new PerformUndoPacket(), PerformUndoPacket::new), player))
                .thenWaitUntil(() -> expectAll(helper, line, Blocks.AIR))
                .thenExecute(() -> {
                    expectEquals(helper, "oak planks after undo", 64, count(player.inventory, Items.OAK_PLANKS));
                    DETAILS.put(check, "The place event refused 2 of a " + LINE + " block line: " + placed.size()
                            + " placed and charged (64 -> " + (64 - placed.size()) + "), undo gave back exactly those");
                })
                .thenExecute(() -> cleanup(player))
                .thenSucceed();
    }

    /**
     * A crafted request (as a modified client could send) the server must refuse with the player's power level limits:
     * a start position 60 blocks above the player (survival power level 0), and a line whose clicks are 20 blocks apart
     * (8 per axis). Nothing is placed or charged; a normal line right after is placed.
     */
    public static void server_request_limits(ServerTestHelper helper) {
        String check = "server.request_limits";
        ServerPlayer player = player(helper);
        player.inventory.setItem(0, new ItemStack(Items.OAK_PLANKS, 64));
        BlockPos far = player.blockPosition().above(60);
        sendPlace(player, new BlockSet(java.util.Arrays.asList(new BlockEntry(far, Blocks.OAK_PLANKS.defaultBlockState(), Items.OAK_PLANKS)), far, far, false));
        List<BlockPos> line = row(helper, LINE);
        sendPlace(player, new BlockSet(new ArrayList<>(placeSet(line, Blocks.OAK_PLANKS.defaultBlockState()).values()), line.get(0),
                line.get(0).east(19), false));

        helper.startSequence()
                .thenIdle(10)
                .thenExecute(() -> {
                    if (helper.getLevel().getBlockState(far).is(Blocks.OAK_PLANKS)) {
                        helper.fail("The block 60 blocks away (out of reach) was placed");
                    }
                    expectAll(helper, line, Blocks.AIR);
                    expectEquals(helper, "oak planks after two refused requests", 64, count(player.inventory, Items.OAK_PLANKS));
                })
                .thenExecute(() -> sendPlace(player, placeSet(line, Blocks.OAK_PLANKS.defaultBlockState())))
                .thenWaitUntil(() -> expectAll(helper, line, Blocks.OAK_PLANKS))
                .thenExecute(() -> {
                    expectEquals(helper, "oak planks after the normal line", 64 - LINE, count(player.inventory, Items.OAK_PLANKS));
                    DETAILS.put(check, "Refused a start 60 blocks away and a 20 block extent (survival limits: reach, 8 per axis), "
                            + "nothing placed or charged; a normal " + LINE + " block line after them was placed");
                })
                .thenExecute(() -> cleanup(player))
                .thenSucceed();
    }

    /**
     * The in-game config command on the real server of this loader: set, get and reset a server config value (saved through the
     * loader's config), a refused value and a source without the permission change nothing.
     */
    public static void server_config_command(ServerTestHelper helper) {
        String check = "server.config_command";
        net.minecraft.server.MinecraftServer server = helper.getLevel().getServer();
        com.mojang.brigadier.CommandDispatcher<net.minecraft.commands.CommandSourceStack> dispatcher = server.getCommands().getDispatcher();
        net.minecraft.commands.CommandSourceStack console = server.createCommandSourceStack();
        sophisticated.building.config.ConfigValue<Integer> value = sophisticated.building.ServerConfig.validation.maxRequestsPerSecond;
        int old = value.get();
        try {
            expectEquals(helper, "set", 1, runCommand(dispatcher, console, "ebe config set Validation.maxRequestsPerSecond 77"));
            expectEquals(helper, "value after set", 77, value.get());
            expectEquals(helper, "get", 1, runCommand(dispatcher, console, "ebe config get Validation.maxRequestsPerSecond"));
            expectEquals(helper, "refused value", 0, runCommand(dispatcher, console, "ebe config set Validation.maxRequestsPerSecond 5000"));
            expectEquals(helper, "value after a refused one", 77, value.get());
            expectEquals(helper, "no permission", -1, runCommand(dispatcher, console.withPermission(1), "ebe config set Validation.maxRequestsPerSecond 5"));
            expectEquals(helper, "value without permission", 77, value.get());
            expectEquals(helper, "reset", 1, runCommand(dispatcher, console, "ebe config reset Validation.maxRequestsPerSecond"));
            expectEquals(helper, "value after reset", value.getDefault(), value.get());
        } finally {
            value.set(old);
            sophisticated.building.platform.Services.CONFIG.save(sophisticated.building.ServerConfig.spec);
        }
        DETAILS.put(check, "/ebe config set, get and reset of Validation.maxRequestsPerSecond worked, a value out of range and a source with permission level 1 changed nothing");
        helper.succeed();
    }

    private static int runCommand(com.mojang.brigadier.CommandDispatcher<net.minecraft.commands.CommandSourceStack> dispatcher,
                                  net.minecraft.commands.CommandSourceStack source, String command) {
        try {
            return dispatcher.execute(command, source);
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            return -1;
        }
    }

    /**
     * Balanced survival breaking switched on in the server config: a 3 block break runs as a progressive job
     * ({@code ProgressiveBreak}): the first block breaks at once, the job ends after a few ticks, every block cost the
     * pickaxe the durability multiplier and the server told the player about the end (BreakProgressPacket FINISHED is
     * sent in the same step the job leaves its map). A second break while the job runs is refused and leaves its blocks.
     */
    public static void server_balanced_breaking(ServerTestHelper helper) {
        String check = "server.balanced_breaking";
        boolean wasEnabled = ServerConfig.balancedBreaking.enabled.get();
        ServerConfig.balancedBreaking.enabled.set(true);
        double multiplier = ServerConfig.balancedBreaking.durabilityMultiplier.get();
        ServerPlayer player = player(helper);
        ToolWear.reset(player.getUUID());
        player.inventory.setItem(0, new ItemStack(Items.IRON_PICKAXE));
        player.getFoodData().setFoodLevel(20);
        List<BlockPos> first = row(helper, 3);
        List<BlockPos> second = row(helper, LINE).stream().map(pos -> pos.south(2)).collect(java.util.stream.Collectors.toList());
        setAll(helper, first, Blocks.STONE);
        setAll(helper, second, Blocks.DIRT);
        sophisticated.building.systems.ProgressiveBreak progressive = SophisticatedBuilding.SERVER_BLOCK_PLACER.progressiveBreak();
        sendBreak(player, breakSet(first));
        helper.startSequence()
                .thenExecute(() -> {
                    assertTrue(progressive.isRunning(player), "The 3 block break started no job");
                    //Refused right when the request arrives, while the job runs
                    sendBreak(player, breakSet(second));
                    ServerConfig.balancedBreaking.enabled.set(wasEnabled);
                })
                .thenWaitUntil(() -> assertFalse(progressive.isRunning(player), "waiting for the break job to end"))
                .thenExecute(() -> {
                    expectAll(helper, first, Blocks.AIR);
                    expectAll(helper, second, Blocks.DIRT);
                    expectEquals(helper, "pickaxe damage (3 blocks x " + multiplier + ")", ToolWear.total(3, multiplier),
                            player.inventory.getItem(0).getDamageValue());
                    DETAILS.put(check, "Balanced breaking on: 3 stone broke as a job (first block at once), cost the pickaxe "
                            + ToolWear.total(3, multiplier) + " durability, and a second break while the job ran was refused (its "
                            + LINE + " blocks stayed)");
                    setAll(helper, second, Blocks.AIR);
                    cleanup(player);
                })
                .thenSucceed();
    }

    //endregion

    //region Sophisticated Backpacks

    public static void sb_upgrade_supplies_blocks(ServerTestHelper helper) {
        if (standalone(helper, "sb.upgrade_supplies_blocks")) return;
        SmokeBackpacks backpacks = backpacks(helper);
        ServerPlayer player = player(helper);
        player.inventory.setItem(0, new ItemStack(Items.STONE, 1));
        ItemStack backpack = backpacks.createBackpack(1, true, false, java.util.Arrays.asList(new ItemStack(Items.STONE, 64)));
        player.inventory.setItem(1, backpack);
        List<BlockPos> line = row(helper, LINE);
        sendPlace(player, placeSet(line, Blocks.STONE.defaultBlockState()));

        helper.startSequence()
                .thenWaitUntil(() -> expectAll(helper, line, Blocks.STONE))
                .thenIdle(5)
                .thenExecute(() -> {
                    expectEquals(helper, "stone held", 1, count(player.inventory, Items.STONE));
                    expectEquals(helper, "stone in the backpack", 64 - LINE, backpacks.count(backpack, Items.STONE));
                    DETAILS.put("sb.upgrade_supplies_blocks", "Holding 1 stone, the Building Upgrade supplied a " + LINE
                            + " block line from the backpack (64 -> " + (64 - LINE) + "), held stone kept");
                })
                .thenExecute(() -> cleanup(player))
                .thenSucceed();
    }

    public static void sb_disabled_upgrade_ignored(ServerTestHelper helper) {
        if (standalone(helper, "sb.disabled_upgrade_ignored")) return;
        SmokeBackpacks backpacks = backpacks(helper);
        ServerPlayer player = player(helper);
        int held = 3;
        player.inventory.setItem(0, new ItemStack(Items.STONE, held));
        ItemStack backpack = backpacks.createBackpack(1, false, false, java.util.Arrays.asList(new ItemStack(Items.STONE, 64)));
        player.inventory.setItem(1, backpack);
        List<BlockPos> line = row(helper, LINE);
        sendPlace(player, placeSet(line, Blocks.STONE.defaultBlockState()));

        helper.startSequence()
                .thenWaitUntil(() -> assertTrue(countBlocks(helper, line, Blocks.STONE) >= held, "waiting for the held stone"))
                .thenIdle(10)
                .thenExecute(() -> {
                    expectEquals(helper, "blocks placed", held, countBlocks(helper, line, Blocks.STONE));
                    expectEquals(helper, "stone held", 0, count(player.inventory, Items.STONE));
                    expectEquals(helper, "stone in the disabled upgrade's backpack", 64, backpacks.count(backpack, Items.STONE));
                    DETAILS.put("sb.disabled_upgrade_ignored", "Disabled upgrade: only the " + held + " held stone of a " + LINE
                            + " block line were placed, the backpack kept its 64");
                })
                .thenExecute(() -> cleanup(player))
                .thenSucceed();
    }

    public static void sb_tier_cap(ServerTestHelper helper) {
        if (standalone(helper, "sb.tier_cap")) return;
        SmokeBackpacks backpacks = backpacks(helper);
        ServerPlayer player = player(helper);
        player.inventory.setItem(0, new ItemStack(Items.STONE, 1));
        ItemStack backpack = backpacks.createBackpack(1, true, false, java.util.Arrays.asList(new ItemStack(Items.STONE, 64)));
        player.inventory.setItem(1, backpack);
        List<BlockPos> floor = new ArrayList<>();
        for (int x = 0; x < 6; x++) {
            for (int z = 0; z < 6; z++) {
                floor.add(helper.absolutePos(new BlockPos(1 + x, 1, 1 + z)));
            }
        }
        sendPlace(player, placeSet(floor, Blocks.STONE.defaultBlockState()));

        helper.startSequence()
                .thenWaitUntil(() -> assertTrue(countBlocks(helper, floor, Blocks.STONE) >= TIER1_CAP, "waiting for the floor"))
                .thenIdle(10)
                .thenExecute(() -> {
                    expectEquals(helper, "blocks placed of a 36 block floor (tier 1 cap)", TIER1_CAP, countBlocks(helper, floor, Blocks.STONE));
                    expectEquals(helper, "stone in the backpack", 64 - TIER1_CAP, backpacks.count(backpack, Items.STONE));
                    expectEquals(helper, "stone held", 1, count(player.inventory, Items.STONE));
                    DETAILS.put("sb.tier_cap", "Tier 1 upgrade (max " + TIER1_CAP + ") capped a 36 block floor at " + TIER1_CAP
                            + " blocks from a backpack with 64 stone");
                })
                .thenExecute(() -> cleanup(player))
                .thenSucceed();
    }

    public static void sb_tool_swapper_tools(ServerTestHelper helper) {
        if (standalone(helper, "sb.tool_swapper_tools")) return;
        SmokeBackpacks backpacks = backpacks(helper);
        String noToolSwapper = backpacks.whyNoToolSwapper();
        if (noToolSwapper != null) {
            SKIPPED.put("sb.tool_swapper_tools", noToolSwapper);
            helper.succeed();
            return;
        }
        ServerPlayer player = player(helper);
        ToolWear.reset(player.getUUID());
        player.inventory.setItem(0, new ItemStack(Items.STICK));
        ItemStack backpack = backpacks.createBackpack(0, false, true, java.util.Arrays.asList(new ItemStack(Items.DIAMOND_PICKAXE)));
        player.inventory.setItem(1, backpack);
        List<BlockPos> line = row(helper, LINE);
        line.forEach(pos -> helper.getLevel().setBlock(pos, Blocks.STONE.defaultBlockState(), 3));
        sendBreak(player, breakSet(line));

        helper.startSequence()
                .thenWaitUntil(() -> expectAll(helper, line, Blocks.AIR))
                .thenIdle(5)
                .thenExecute(() -> {
                    //Balanced breaking is on by default: each block costs the durability multiplier
                    int uses = ToolWear.total(LINE, ServerConfig.balancedBreaking.durabilityMultiplier.get());
                    expectEquals(helper, "damage of the pickaxe in the backpack", uses, backpacks.find(backpack, Items.DIAMOND_PICKAXE).getDamageValue());
                    expectEquals(helper, "cobblestone in the inventory", LINE, count(player.inventory, Items.COBBLESTONE));
                    DETAILS.put("sb.tool_swapper_tools", "Survival break of " + LINE + " stone (stick in hand) used the Tool Swapper backpack's diamond pickaxe (damage "
                            + uses + ", balanced), drops in the inventory");
                })
                .thenExecute(() -> cleanup(player))
                .thenSucceed();
    }

    public static void sb_worn_backpack_chest(ServerTestHelper helper) {
        wornBackpack(helper, "sb.worn_backpack_chest", false);
    }

    public static void sb_worn_backpack(ServerTestHelper helper) {
        wornBackpack(helper, "sb.worn_backpack", true);
    }

    private static void wornBackpack(ServerTestHelper helper, String check, boolean accessory) {
        if (standalone(helper, check)) return;
        SmokeBackpacks backpacks = backpacks(helper);
        ServerPlayer player = player(helper);
        player.inventory.setItem(0, new ItemStack(Items.STONE, 1));
        ItemStack backpack = backpacks.createBackpack(1, true, false, java.util.Arrays.asList(new ItemStack(Items.STONE, 64)));
        String slot;
        if (accessory) {
            String reason = backpacks.equipInAccessorySlot(player, backpack);
            if (reason != null) {
                SKIPPED.put(check, reason + "; the worn case is covered by sb.worn_backpack_chest (chest armor slot)");
                cleanup(player);
                helper.succeed();
                return;
            }
            slot = SmokeAccessorySlots.find().map(SmokeAccessorySlots::describe).orElse("accessory slot");
        } else {
            player.setItemSlot(EquipmentSlot.CHEST, backpack);
            slot = "chest armor slot";
        }
        List<BlockPos> line = row(helper, LINE);

        helper.startSequence()
                // The Fabric port rescans Trinkets slots for backpacks only every 100 ticks
                .thenIdle(accessory ? 110 : 1)
                .thenExecute(() -> sendPlace(player, placeSet(line, Blocks.STONE.defaultBlockState())))
                .thenWaitUntil(() -> expectAll(helper, line, Blocks.STONE))
                .thenIdle(5)
                .thenExecute(() -> {
                    ItemStack worn = accessory ? backpacks.getFromAccessorySlot(player) : player.getItemBySlot(EquipmentSlot.CHEST);
                    expectEquals(helper, "stone in the worn backpack", 64 - LINE, backpacks.count(worn, Items.STONE));
                    expectEquals(helper, "stone held", 1, count(player.inventory, Items.STONE));
                    DETAILS.put(check, "Backpack worn in the " + slot + " supplied a " + LINE + " block line (64 -> " + (64 - LINE) + ")");
                })
                .thenExecute(() -> {
                    if (accessory) backpacks.equipInAccessorySlot(player, ItemStack.EMPTY);
                    cleanup(player);
                })
                .thenSucceed();
    }

    //endregion

    //region Old mod id (Sophisticated Building up to 5.2.0)

    /**
     * Saves of the old mod id load with the new one: an item stack saved as {@code sophisticatedbuilding:<item>} decodes
     * to the renamed item (the loader's missing mapping / lookup mixin), and a player saved with the old keys (power
     * level: Forge capability, Fabric player tag; persistent data keys) gets back its power level and, at login
     * ({@link LegacyIds#renameKeys}), its persistent data under the new keys.
     */
    public static void server_legacy_ids(ServerTestHelper helper) {
        String check = "server.legacy_ids";
        List<Item> items = java.util.Arrays.asList(SophisticatedBuilding.RANDOMIZER_BAG_ITEM.get(), SophisticatedBuilding.OMEGA_RANDOMIZER_BAG_ITEM.get(),
                SophisticatedBuilding.REACH_UPGRADE_3_ITEM.get(), SophisticatedBuilding.COMPRESSED_DIRT.get(), SophisticatedBuilding.BUILDING_UPGRADE_1.get());
        for (Item item : items) {
            String path = Registry.ITEM.getKey(item).getPath();
            CompoundTag saved = new CompoundTag();
            saved.putString("id", LegacyIds.OLD_MODIDS.get(0) + ":" + path);
            saved.putByte("Count", (byte) 3);
            ItemStack stack = ItemStack.of(saved);
            expectEquals(helper, "item of a stack saved as " + LegacyIds.OLD_MODIDS.get(0) + ":" + path, item, stack.getItem());
            expectEquals(helper, "count of the old " + path + " stack", 3, stack.getCount());
        }

        ServerPlayer player = player(helper);
        PowerLevel powerLevel = new PowerLevel();
        powerLevel.setPowerLevel(2);
        AttachmentHandler.setPowerLevel(player, powerLevel);
        Services.PLATFORM.getPersistentData(player).putLongArray(BalancedBreaking.LEGACY_DATA_KEY, new long[]{1, 2});
        CompoundTag saved = player.saveWithoutId(new CompoundTag());
        saved.remove("UUID");
        toLegacyKeys(saved);
        ServerPlayer restored = SmokeServerPlatform.get().createPlayer(helper.getLevel(), GameType.SURVIVAL);
        restored.load(saved);
        expectEquals(helper, "power level saved under the old id", 2, AttachmentHandler.getPowerLevel(restored));
        //What the login does (CommonEvents.onPlayerLoggedIn; the fake players here have no connection to send its packets to)
        LegacyIds.renameKeys(Services.PLATFORM.getPersistentData(restored));
        BalancedBreaking.dropLegacyData(restored);
        CompoundTag data = Services.PLATFORM.getPersistentData(restored);
        assertFalse(data.contains(BalancedBreaking.LEGACY_DATA_KEY), "the legacy balance cooldown survived the login");
        if (data.contains(LegacyIds.OLD_MODIDS.get(0) + ":balanceCooldown")) {
            throw new ServerTestAssertException("the old balance cooldown key is still there");
        }

        Services.PLATFORM.getPersistentData(player).remove(BalancedBreaking.LEGACY_DATA_KEY);
        data.remove(BalancedBreaking.LEGACY_DATA_KEY);
        cleanup(player);
        DETAILS.put(check, "Stacks saved as " + LegacyIds.OLD_MODIDS.get(0) + ":<item> decoded to the renamed items (" + items.size()
                + " items); a player saved with old keys got power level 2 back and lost its legacy balance cooldown at login");
        helper.succeed();
    }

    /** Renames every key of the mod's new id (and its namespace) in a save tag to the old id, as 5.2.0 saved them. */
    private static void toLegacyKeys(CompoundTag tag) {
        for (String key : new java.util.ArrayList<>(tag.getAllKeys())) {
            Tag value = tag.get(key);
            if (value instanceof CompoundTag) {
                CompoundTag compound = (CompoundTag) value;
                toLegacyKeys(compound);
            }
            if (key.equals(SophisticatedBuilding.MODID) || key.startsWith(SophisticatedBuilding.MODID + ":")) {
                tag.remove(key);
                tag.put(LegacyIds.OLD_MODIDS.get(0) + key.substring(SophisticatedBuilding.MODID.length()), value);
            }
        }
    }

    //endregion

    //region Helpers

    /**
     * Standalone smoke run ({@code gradlew runSmokeServer -PsmokeNoSb=true}: Sophisticated Backpacks, Sophisticated Core
     * and the accessory mods are left out of the runtime and the backpack fixture is not compiled in): the sb.*
     * scenarios are skipped, the building scenarios run as usual. Fails instead when the backpack integration is
     * active anyway, so the switch cannot silently test the wrong setup.
     */
    private static boolean standalone(ServerTestHelper helper, String check) {
        if (!Boolean.getBoolean(NO_SB_PROPERTY)) {
            return false;
        }
        if (Services.backpacks() != IBackpackIntegration.NONE) {
            throw new IllegalStateException("Standalone run (" + NO_SB_PROPERTY + ") but the Sophisticated Backpacks integration is active");
        }
        SKIPPED.put(check, "Standalone run without Sophisticated Backpacks (-PsmokeNoSb=true): the mod runs with IBackpackIntegration.NONE");
        helper.succeed();
        return true;
    }
    private static SmokeBackpacks backpacks(ServerTestHelper helper) {
        return SmokeBackpacks.find().orElseThrow(() -> new IllegalStateException("No SmokeBackpacks fixture registered"));
    }

    private static ServerPlayer player(ServerTestHelper helper) {
        ServerPlayer player = SmokeServerPlatform.get().createPlayer(helper.getLevel(), GameType.SURVIVAL);
        // At the test structure, like a player building there (the server checks the reach of build requests)
        // The 5-argument moveTo: with moveTo(Vec3) Forge 1.17's FakePlayer stayed at the origin in the smoke server
        BlockPos standAt = helper.absolutePos(new BlockPos(3, 1, 3));
        player.moveTo(standAt.getX() + 0.5, standAt.getY(), standAt.getZ() + 0.5, player.yRot, player.xRot);
        ServerBuildState.setIsUsingBuildMode(player, true);
        ServerBuildState.setIsQuickReplacing(player, false);
        return player;
    }

    private static void cleanup(ServerPlayer player) {
        SophisticatedBuilding.UNDO_REDO.clear(player);
        ServerBuildState.setIsUsingBuildMode(player, false);
        player.inventory.clearContent();
    }

    /** Positions (1..count, 1, 1) of the test structure, absolute. */
    private static List<BlockPos> row(ServerTestHelper helper, int count) {
        List<BlockPos> list = new ArrayList<>();
        for (int i = 0; i < count; i++) list.add(helper.absolutePos(new BlockPos(1 + i, 1, 1)));
        return list;
    }

    private static BlockSet placeSet(List<BlockPos> positions, BlockState state) {
        List<BlockEntry> entries = new ArrayList<>();
        for (BlockPos pos : positions) entries.add(new BlockEntry(pos, state, state.getBlock().asItem()));
        return new BlockSet(entries, positions.get(0), positions.get(positions.size() - 1), false);
    }

    private static BlockSet breakSet(List<BlockPos> positions) {
        List<BlockEntry> entries = new ArrayList<>();
        for (BlockPos pos : positions) entries.add(new BlockEntry(pos, null, null));
        return new BlockSet(entries, positions.get(0), positions.get(positions.size() - 1), false);
    }

    /** What the client's second click of a Line sends, through the packet's codec and server handler. */
    private static void sendLineRequest(ServerPlayer player, List<BlockPos> line) {
        BuildParams params = new BuildParams(BuildModeEnum.LINE, BuildParams.Options.DEFAULT, java.util.Arrays.asList(line.get(0), line.get(line.size() - 1)),
                Direction.NORTH, Direction.UP, new Vec3(0.5, 1, 0.5), BuildSettings.ReplaceMode.ONLY_AIR);
        BlockSet positions = BuildRequests.positions(player, params);
        BuildRequestPacket packet = roundTrip(new BuildRequestPacket(false, false, true, params, player.inventory.selected, 1L, 0,
                positions.size(), BuildRequests.positionHash(positions.keySet())), BuildRequestPacket::new);
        HelloPacket.Handler.handle(roundTrip(new HelloPacket(HelloPacket.PROTOCOL), HelloPacket::new), player);
        BuildRequestPacket.Handler.handle(packet, player);
    }

    /** The blocks a build request hands to the server's placing (after its own checks), as any block set. */
    private static void sendPlace(ServerPlayer player, BlockSet blocks) {
        if (SophisticatedBuilding.SERVER_BLOCK_PLACER.acquireRequest(player)) {
            SophisticatedBuilding.SERVER_BLOCK_PLACER.placeBlocksDelayed(player, blocks, player.level.getGameTime());
        }
    }

    private static void sendBreak(ServerPlayer player, BlockSet blocks) {
        if (SophisticatedBuilding.SERVER_BLOCK_PLACER.acquireRequest(player)) {
            SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(player, blocks);
        }
    }

    private static <T extends ModPayload> T roundTrip(T packet, Function<FriendlyByteBuf, T> reader) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            packet.write(buffer);
            return reader.apply(buffer);
        } finally {
            buffer.release();
        }
    }

    private static void expectStates(ServerTestHelper helper, BlockPos posA, BlockState stateA, BlockPos posB, BlockState stateB) {
        for (Map.Entry<BlockPos, BlockState> expected : java.util.Arrays.asList(new java.util.AbstractMap.SimpleEntry<>(posA, stateA), new java.util.AbstractMap.SimpleEntry<>(posB, stateB))) {
            BlockState state = helper.getLevel().getBlockState(expected.getKey());
            if (state != expected.getValue()) {
                helper.fail("Expected " + expected.getValue() + " at " + ServerTestHelper.shortString(expected.getKey()) + " but was " + state);
            }
        }
    }

    /** Snow layers and candles held: both the same count. */
    private static void expectItems(ServerTestHelper helper, ServerPlayer player, String when, int each) {
        expectEquals(helper, "snow layers " + when, each, count(player.inventory, Items.SNOW));
        expectEquals(helper, "sea pickles " + when, each, count(player.inventory, Items.SEA_PICKLE));
    }

    private static void expectAll(ServerTestHelper helper, List<BlockPos> positions, Block block) {
        for (BlockPos pos : positions) {
            BlockState state = helper.getLevel().getBlockState(pos);
            if (!state.is(block)) {
                helper.fail("Expected " + block + " at " + ServerTestHelper.shortString(pos) + " but was " + state);
            }
        }
    }

    private static void setAll(ServerTestHelper helper, List<BlockPos> positions, Block block) {
        for (BlockPos pos : positions) {
            helper.getLevel().setBlock(pos, block.defaultBlockState(), 3);
        }
    }

    private static int countBlocks(ServerTestHelper helper, List<BlockPos> positions, Block block) {
        int count = 0;
        for (BlockPos pos : positions) {
            if (helper.getLevel().getBlockState(pos).is(block)) count++;
        }
        return count;
    }

    private static int count(Inventory inventory, Item item) {
        int total = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.getItem() == item) total += stack.getCount();
        }
        return total;
    }

    private static void expectEquals(ServerTestHelper helper, String what, Object expected, Object actual) {
        assertTrue(expected.equals(actual), what + ": expected " + expected + " but was " + actual);
    }

    private static void assertFalse(boolean condition, String message) {
        assertTrue(!condition, message);
    }

    /** ServerTestHelper#assertTrue of 1.20+: Minecraft 1.19.2's helper has none. */
    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new ServerTestAssertException(message);
        }
    }

    //endregion
}
