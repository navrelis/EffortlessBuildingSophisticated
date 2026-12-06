package sophisticated.building.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import sophisticated.building.CommonConfig;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.utilities.BlockEntry;
import sophisticated.building.utilities.BlockSet;
import sophisticated.building.utilities.FixedStack;

import java.util.ArrayList;
import java.util.List;

import static sophisticated.building.gametest.GameTestSupport.*;

/**
 * A creative build of about 100,000 blocks is applied in chunks over several ticks (LargeBuilds), as one undo entry, and
 * the server ticks stay short. Measures the longest tick (time between two ticks of the test) and the heap kept by the
 * build; the numbers are logged ("LARGEBUILD ...") for the I10 report. The undo of the whole build is spread the same way (its longest tick is logged too).
 */
public class LargeBuildGameTest implements FabricGameTest {

    private static final int X = 46, Y = 46, Z = 47; //99,452 blocks, within the creative limit of 100,000

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 600, batch = "large_build")
    public void creativeBuildOf100kBlocks(GameTestHelper helper) {
        ServerPlayer player = spawnPlayer(helper, GameType.CREATIVE);
        player.getInventory().setItem(0, new ItemStack(Items.STONE, 64));
        ConfigScope config = ConfigScope.baseline();
        //A config file written by an older version still holds the old creative limit
        sophisticated.building.config.SimpleConfigValue<Integer> creativeLimit = fabricValue(CommonConfig.maxBlocksPlacedAtOnce.creative);
        int oldLimit = creativeLimit.get();
        creativeLimit.set(creativeLimit.getDefault());
        //The area is bigger than what the test structure keeps loaded: placing in unloaded chunks is refused
        BlockPos areaStart = helper.absolutePos(new BlockPos(1, 2, 1));
        for (int cx = areaStart.getX() >> 4; cx <= (areaStart.getX() + X) >> 4; cx++) {
            for (int cz = areaStart.getZ() >> 4; cz <= (areaStart.getZ() + Z) >> 4; cz++) { helper.getLevel().setChunkForced(cx, cz, true); helper.getLevel().getChunk(cx, cz); }
        }
        Runnable restore = () -> {
            for (int cx = areaStart.getX() >> 4; cx <= (areaStart.getX() + X) >> 4; cx++) {
                for (int cz = areaStart.getZ() >> 4; cz <= (areaStart.getZ() + Z) >> 4; cz++) helper.getLevel().setChunkForced(cx, cz, false);
            }
            creativeLimit.set(oldLimit);
            config.close();
            removePlayer(player);
        };
        //High above the natural terrain of the 1.17 test world (blocks that are already stone are not changed, so not in the undo entry)
        BlockPos start = helper.absolutePos(new BlockPos(1, 2, 1)).above(120);
        List<BlockEntry> entries = new ArrayList<>(X * Y * Z);
        for (int x = 0; x < X; x++) {
            for (int y = 0; y < Y; y++) {
                for (int z = 0; z < Z; z++) entries.add(place(start.offset(x, y, z), Blocks.STONE.defaultBlockState()));
            }
        }
        int total = entries.size();
        BlockSet blocks = new BlockSet(entries, start, start.offset(X - 1, Y - 1, Z - 1), false);
        System.gc();
        long heapBefore = usedHeap();
        long[] last = {System.nanoTime()};
        long[] max = {0};
        int[] ticks = {0};
        helper.onEachTick(() -> {
            long now = System.nanoTime();
            if (ticks[0]++ > 0) max[0] = Math.max(max[0], now - last[0]);
            last[0] = now;
        });
        SophisticatedBuilding.SERVER_BLOCK_PLACER.placeBlocksDelayed(player, blocks, helper.getLevel().getGameTime());
        //A second large build while the first is waiting or running is refused
        BlockSet second = new BlockSet(new ArrayList<>(entries), start, start, false);
        SophisticatedBuilding.SERVER_BLOCK_PLACER.placeBlocksDelayed(player, second, helper.getLevel().getGameTime());
        long queued = SophisticatedBuilding.SERVER_BLOCK_PLACER.getDelayedEntries().stream().filter(e -> e.player() == player).count();
        GameTestSupport.assertTrue(queued == 1, "the second large build was queued (" + queued + " entries)");

        helper.startSequence()
                .thenWaitUntil(() -> {
                    if (SophisticatedBuilding.SERVER_BLOCK_PLACER.largeBuilds().runningCount() > 0) {
                        //While the job runs, another large build is refused too
                        SophisticatedBuilding.SERVER_BLOCK_PLACER.placeBlocksDelayed(player, new BlockSet(new ArrayList<>(entries), start, start, false), helper.getLevel().getGameTime());
                        GameTestSupport.assertTrue(SophisticatedBuilding.SERVER_BLOCK_PLACER.largeBuilds().runningCount() == 1
                                && SophisticatedBuilding.SERVER_BLOCK_PLACER.getDelayedEntries().isEmpty(), "a second job or entry was accepted");
                    }
                    GameTestSupport.assertTrue(helper.getLevel().getGameTime() > blocks.size() / 2048 + 3
                            && SophisticatedBuilding.SERVER_BLOCK_PLACER.largeBuilds().runningCount() == 0
                            && SophisticatedBuilding.SERVER_BLOCK_PLACER.getDelayedEntries().isEmpty(), "build still running");
                })
                .thenExecute(() -> {
                    try {
                    FixedStack<BlockSet> undoStack = SophisticatedBuilding.UNDO_REDO.undoStacks.get(player.getUUID());
                    GameTestSupport.assertTrue(SophisticatedBuilding.SERVER_BLOCK_PLACER.largeBuilds().runningCount() == 0, "one job only, and it ended");
                    GameTestSupport.assertTrue(undoStack != null && undoStack.elements().size() == 1, "one undo entry for the whole build");
                    expectEquals(helper, "blocks in the undo entry", total, undoStack.elements().get(0).size());
                    expectEquals(helper, "first block", Blocks.STONE.defaultBlockState(), helper.getLevel().getBlockState(start));
                    expectEquals(helper, "last block", Blocks.STONE.defaultBlockState(), helper.getLevel().getBlockState(start.offset(X - 1, Y - 1, Z - 1)));
                    System.gc();
                    long heapDelta = usedHeap() - heapBefore;
                    SophisticatedBuilding.logger.info("LARGEBUILD blocks={} ticks={} maxTickMs={} heapDeltaMB={}", total, ticks[0],
                            max[0] / 1_000_000, heapDelta / (1024 * 1024));
                    GameTestSupport.assertTrue(max[0] / 1_000_000 < 250, "a server tick of " + max[0] / 1_000_000 + " ms during the build");

                    max[0] = 0;
                    last[0] = System.nanoTime();
                    SophisticatedBuilding.UNDO_REDO.undo(player);
                    } catch (RuntimeException e) {
                        restore.run();
                        throw e;
                    }
                })
                .thenWaitUntil(() -> GameTestSupport.assertTrue(SophisticatedBuilding.SERVER_BLOCK_PLACER.largeBuilds().runningCount() == 0, "undo still running"))
                .thenExecute(() -> {
                    try {
                        SophisticatedBuilding.logger.info("LARGEBUILD undo of {} blocks: maxTickMs={}", total, max[0] / 1_000_000);
                        GameTestSupport.assertTrue(helper.getLevel().getBlockState(start).isAir(), "first block not undone");
                        GameTestSupport.assertTrue(helper.getLevel().getBlockState(start.offset(X - 1, Y - 1, Z - 1)).isAir(), "last block not undone");
                    } finally {
                        restore.run();
                    }
                    helper.succeed();
                });
    }

    private static long usedHeap() {
        Runtime runtime = Runtime.getRuntime();
        return runtime.totalMemory() - runtime.freeMemory();
    }
}
