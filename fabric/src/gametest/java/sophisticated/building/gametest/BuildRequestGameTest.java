package sophisticated.building.gametest;

import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.attachment.AttachmentHandler;
import sophisticated.building.buildmode.BuildModeEnum;
import sophisticated.building.buildmode.BuildParams;
import sophisticated.building.network.message.BuildRequestPacket;
import sophisticated.building.network.message.BuildResultPacket.Status;
import sophisticated.building.network.message.HelloPacket;
import sophisticated.building.systems.BuildRequests;
import sophisticated.building.systems.BuildSettings;
import sophisticated.building.systems.ServerBlockPlacer;
import sophisticated.building.utilities.BlockEntry;
import sophisticated.building.utilities.BlockSet;

import java.util.ArrayList;
import java.util.List;

import static sophisticated.building.gametest.GameTestSupport.*;

/**
 * The compact build request (audit-core section 5): the server computes the positions itself and refuses a request whose
 * count or hash differs from its own, whose clicks are out of reach, whose count is over the player's limit or whose
 * slot is not the selected one; a client without the matching hello is ignored.
 */
public class BuildRequestGameTest {

    private static ServerPlayer survivalWithStone(GameTestHelper helper) {
        ServerPlayer player = spawnPlayer(helper, GameType.SURVIVAL);
        player.getInventory().setItem(0, new ItemStack(Items.STONE, 64));
        player.getInventory().setSelectedSlot(0);
        HelloPacket.Handler.handle(new HelloPacket(HelloPacket.PROTOCOL), player);
        return player;
    }

    private static BuildParams line(GameTestHelper helper, int length) {
        BlockPos start = helper.absolutePos(new BlockPos(1, 1, 1));
        return params(BuildModeEnum.LINE, start, start.east(length - 1));
    }

    private static BuildParams params(BuildModeEnum mode, BlockPos... anchors) {
        return new BuildParams(mode, BuildParams.Options.DEFAULT, List.of(anchors), Direction.NORTH, Direction.UP,
                new Vec3(0.5, 1, 0.5), BuildSettings.ReplaceMode.ONLY_AIR);
    }

    //What an honest client sends: its count and hash match the server's computation
    private static BuildRequestPacket honest(ServerPlayer player, BuildParams params, int slot) {
        BlockSet positions = BuildRequests.positions(player, params);
        return new BuildRequestPacket(false, false, true, params, slot, 1L, 0, positions.size(), BuildRequests.positionHash(positions.keySet()));
    }

    private static BuildRequestPacket withCountAndHash(BuildRequestPacket request, int count, int hash) {
        return new BuildRequestPacket(request.breaking(), request.skipFirst(), request.protectTileEntities(), request.params(),
                request.slot(), request.seed(), request.delay(), count, hash);
    }

    private static int pending(ServerPlayer player) {
        int count = 0;
        for (ServerBlockPlacer.DelayedEntry entry : SophisticatedBuilding.SERVER_BLOCK_PLACER.getDelayedEntries()) {
            if (entry.player() == player) count++;
        }
        return count;
    }

    // the placer is shared by all tests that run at the same time: only this player's entry counts
    private static ServerBlockPlacer.DelayedEntry entryOf(ServerPlayer player) {
        for (ServerBlockPlacer.DelayedEntry entry : SophisticatedBuilding.SERVER_BLOCK_PLACER.getDelayedEntries()) {
            if (entry.player() == player) return entry;
        }
        throw new IllegalStateException("no queued entry of the player");
    }

    private static void expectRefused(GameTestHelper helper, ServerPlayer player, String what, Status expected, BuildRequestPacket request) {
        expectEquals(helper, what, expected, BuildRequests.handle(player, request));
        expectEquals(helper, "queued requests after " + what, 0, pending(player));
    }

    private static BuildRequestPacket roundTrip(BuildRequestPacket request) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        request.write(buf);
        return new BuildRequestPacket(buf);
    }

    @GameTest(environment = "effortlessbuildingexpanded-gametest:isolated_req_1")
    public void requestRoundTripsAndBuildsTheServersPositions(GameTestHelper helper) {
        ServerPlayer player = survivalWithStone(helper);
        try (var config = ConfigScope.baseline()) {
            BuildRequestPacket request = honest(player, line(helper, 4), 0);
            BuildRequestPacket decoded = roundTrip(request);
            expectEquals(helper, "decoded request", request, decoded);
            expectEquals(helper, "status", Status.ACCEPTED, BuildRequests.handle(player, decoded));
            expectEquals(helper, "queued requests", 1, pending(player));
            ServerBlockPlacer.DelayedEntry entry = entryOf(player);
            expectEquals(helper, "queued blocks", 4, entry.blocks().size());
            for (BlockEntry block : entry.blocks()) expectEquals(helper, "state", Blocks.STONE.defaultBlockState(), block.newBlockState);
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    @GameTest(environment = "effortlessbuildingexpanded-gametest:isolated_req_2")
    public void otherPositionsThanThePreviewAreAMismatch(GameTestHelper helper) {
        ServerPlayer player = survivalWithStone(helper);
        try (var config = ConfigScope.baseline()) {
            BuildRequestPacket request = honest(player, line(helper, 4), 0);
            expectRefused(helper, player, "another hash", Status.MISMATCH, withCountAndHash(request, request.count(), request.hash() + 1));
            expectRefused(helper, player, "another count", Status.MISMATCH, withCountAndHash(request, request.count() - 1, request.hash()));
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    @GameTest(environment = "effortlessbuildingexpanded-gametest:isolated_req_3")
    public void clicksOutOfReachAreRefused(GameTestHelper helper) {
        ServerPlayer player = survivalWithStone(helper);
        try (var config = ConfigScope.baseline()) {
            BlockPos far = player.blockPosition().above(60);
            expectRefused(helper, player, "a first click 60 blocks up", Status.REJECTED, honest(player, params(BuildModeEnum.DISABLED, far), 0));
            BlockPos start = helper.absolutePos(new BlockPos(1, 1, 1));
            expectRefused(helper, player, "a second click 1000 blocks away", Status.REJECTED,
                    honest(player, params(BuildModeEnum.LINE, start, start.east(1000)), 0));
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    @GameTest(environment = "effortlessbuildingexpanded-gametest:isolated_req_4")
    public void countsOverTheLimitAreRefused(GameTestHelper helper) {
        ServerPlayer player = survivalWithStone(helper);
        try (var config = ConfigScope.baseline()) {
            BuildRequestPacket request = honest(player, line(helper, 4), 0);
            int limit = AttachmentHandler.getMaxBlocksPlacedAtOnce(player, false);
            expectRefused(helper, player, "a count over the limit", Status.REJECTED, withCountAndHash(request, limit + 1, request.hash()));
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    @GameTest(environment = "effortlessbuildingexpanded-gametest:isolated_req_5")
    public void forgedSlotDelayOrMissingHelloAreRefused(GameTestHelper helper) {
        ServerPlayer player = survivalWithStone(helper);
        try (var config = ConfigScope.baseline()) {
            player.getInventory().setItem(3, new ItemStack(Items.DIAMOND_BLOCK, 64));
            BuildParams params = line(helper, 4);
            expectRefused(helper, player, "a slot that is not selected", Status.REJECTED, honest(player, params, 3));
            BuildRequestPacket request = honest(player, params, 0);
            expectRefused(helper, player, "a delay of 41 ticks", Status.REJECTED, new BuildRequestPacket(false, false, true, params, 0, 1L,
                    ServerBlockPlacer.MAX_APPLY_DELAY_TICKS + 1, request.count(), request.hash()));
            HelloPacket.Handler.handle(new HelloPacket(1), player);
            expectRefused(helper, player, "a client of protocol 1", null, request);
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    @GameTest(environment = "effortlessbuildingexpanded-gametest:isolated_req_6")
    public void anchorCountsAndHitPositionsMustFitTheMode(GameTestHelper helper) {
        ServerPlayer player = survivalWithStone(helper);
        try (var config = ConfigScope.baseline()) {
            fabricValue(sophisticated.building.ServerConfig.validation.maxRequestsPerSecond).set(1000);
            BlockPos start = helper.absolutePos(new BlockPos(1, 1, 1));
            expectRefused(helper, player, "a three-click mode with one click", Status.REJECTED, honest(player, params(BuildModeEnum.CUBE, start), 0));
            expectRefused(helper, player, "a one-click mode with three clicks", Status.REJECTED,
                    honest(player, params(BuildModeEnum.SINGLE, start, start.east(), start.east(2)), 0));
            for (double bad : new double[]{Double.NaN, 1e30, Double.NEGATIVE_INFINITY, -0.5}) {
                BuildParams params = new BuildParams(BuildModeEnum.SINGLE, BuildParams.Options.DEFAULT, List.of(start), Direction.NORTH,
                        Direction.UP, new Vec3(0.5, bad, 0.5), BuildSettings.ReplaceMode.ONLY_AIR);
                expectRefused(helper, player, "hit y " + bad, Status.REJECTED, honest(player, params, 0));
            }
            expectEquals(helper, "an honest single click after them", Status.ACCEPTED, BuildRequests.handle(player, honest(player,
                    params(BuildModeEnum.SINGLE, start), 0)));
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    //Logs the C2S bytes of a 30 000 block place: the build request against the old block list packet (BlockSet + place time)
    @GameTest(environment = "effortlessbuildingexpanded-gametest:isolated_req_7")
    public void requestSizeOfA30kPlace(GameTestHelper helper) {
        BlockPos start = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockPos end = start.offset(29, 39, 24);
        BuildRequestPacket request = new BuildRequestPacket(false, false, true, params(BuildModeEnum.CUBE, start, end), 0,
                0x1234_5678_9abc_def0L, 5, 30_000, 0x7fff_1234);
        FriendlyByteBuf now = new FriendlyByteBuf(Unpooled.buffer());
        request.write(now);

        List<BlockEntry> entries = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(start, end)) {
            entries.add(new BlockEntry(pos.immutable(), Blocks.STONE.defaultBlockState(), Items.STONE));
        }
        BlockSet blocks = new BlockSet(entries, start, end, false);
        FriendlyByteBuf before = new FriendlyByteBuf(Unpooled.buffer());
        BlockSet.encode(before, blocks);
        before.writeLong(0);

        SophisticatedBuilding.logger.info("C2S bytes of a {} block place: build request {}, block list packet before {}",
                blocks.size(), now.readableBytes(), before.readableBytes());
        expectTrue(helper, now.readableBytes() < 64, "build request of " + now.readableBytes() + " bytes");
        helper.succeed();
    }
}
