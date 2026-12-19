package sophisticated.building.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.block.state.properties.WallSide;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.utilities.BlockEntry;
import sophisticated.building.utilities.BlockSet;
import sophisticated.building.utilities.ConnectingBlocks;

import java.util.Arrays;

import static sophisticated.building.gametest.GameTestSupport.*;

/** Panes, fences and walls placed in a batch connect like hand placed ones; other blocks keep the planned state. */
public class ConnectingBlocksGameTest implements FabricGameTest {

    @GameTest(template = EMPTY_STRUCTURE)
    public void paneRowConnectsAndGapStaysOpen(GameTestHelper helper) {
        ServerPlayer player = spawnPlayer(helper, GameType.CREATIVE);
        try (var config = ConfigScope.baseline()) {
            apply(helper, player, Blocks.GLASS_PANE, at(1, 1), at(2, 1), at(3, 1), at(5, 1));
            expectSides(helper, at(1, 1), Direction.EAST);
            expectSides(helper, at(2, 1), Direction.EAST, Direction.WEST);
            expectSides(helper, at(3, 1), Direction.WEST);
            expectSides(helper, at(5, 1));
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void paneCornerConnectsReplacingAndUndoUpdateNeighbours(GameTestHelper helper) {
        ServerPlayer player = spawnPlayer(helper, GameType.CREATIVE);
        try (var config = ConfigScope.baseline()) {
            apply(helper, player, Blocks.IRON_BARS, at(2, 2), at(3, 2), at(3, 3));
            expectSides(helper, at(2, 2), Direction.EAST);
            expectSides(helper, at(3, 2), Direction.WEST, Direction.SOUTH);
            expectSides(helper, at(3, 3), Direction.NORTH);

            //Replaced by a block the neighbours cannot attach to
            apply(helper, player, Blocks.TORCH, at(3, 2));
            expectSides(helper, at(2, 2));
            expectSides(helper, at(3, 3));

            helper.assertTrue(SophisticatedBuilding.UNDO_REDO.undo(player), "undo() should find the set");
            expectSides(helper, at(2, 2), Direction.EAST);
            expectSides(helper, at(3, 2), Direction.WEST, Direction.SOUTH);
            expectSides(helper, at(3, 3), Direction.NORTH);

            helper.assertTrue(SophisticatedBuilding.UNDO_REDO.redo(player), "redo() should find the set");
            expectSides(helper, at(2, 2));
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    //A full block placed later in the batch (random bag) is connected to as well
    @GameTest(template = EMPTY_STRUCTURE)
    public void paneConnectsToAFullBlockPlacedLater(GameTestHelper helper) {
        ServerPlayer player = spawnPlayer(helper, GameType.CREATIVE);
        try (var config = ConfigScope.baseline()) {
            SophisticatedBuilding.SERVER_BLOCK_PLACER.applyBlockSet(player, set(
                    place(helper.absolutePos(at(2, 2)), Blocks.GLASS_PANE.defaultBlockState()),
                    place(helper.absolutePos(at(3, 2)), Blocks.STONE.defaultBlockState())));
            expectSides(helper, at(2, 2), Direction.EAST);
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    public void breakingAPaneDisconnectsTheNeighbours(GameTestHelper helper) {
        ServerPlayer player = spawnPlayer(helper, GameType.CREATIVE);
        var config = ConfigScope.baseline();
        apply(helper, player, Blocks.GLASS_PANE, at(1, 1), at(2, 1), at(3, 1));
        SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(player, set(breaking(helper.absolutePos(at(2, 1)))));

        helper.startSequence()
                .thenWaitUntil(() -> helper.assertBlockPresent(Blocks.AIR, at(2, 1)))
                .thenExecute(() -> {
                    expectSides(helper, at(1, 1));
                    expectSides(helper, at(3, 1));
                    config.close();
                    removePlayer(player);
                })
                .thenSucceed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void fenceRowConnects(GameTestHelper helper) {
        ServerPlayer player = spawnPlayer(helper, GameType.CREATIVE);
        try (var config = ConfigScope.baseline()) {
            apply(helper, player, Blocks.OAK_FENCE, at(1, 1), at(2, 1));
            expectSides(helper, at(1, 1), Direction.EAST);
            expectSides(helper, at(2, 1), Direction.WEST);
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    //Placed layer by layer: the lower walls follow the ones above them (tall sides)
    @GameTest(template = EMPTY_STRUCTURE)
    public void twoHighWallRowConnects(GameTestHelper helper) {
        ServerPlayer player = spawnPlayer(helper, GameType.CREATIVE);
        try (var config = ConfigScope.baseline()) {
            apply(helper, player, Blocks.COBBLESTONE_WALL, at(1, 1), at(2, 1), at(1, 1).above(), at(2, 1).above());
            expectWall(helper, at(1, 1), WallSide.TALL, WallSide.NONE);
            expectWall(helper, at(2, 1), WallSide.NONE, WallSide.TALL);
            expectWall(helper, at(1, 1).above(), WallSide.LOW, WallSide.NONE);
            expectWall(helper, at(2, 1).above(), WallSide.NONE, WallSide.LOW);
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void otherBlocksKeepThePlannedState(GameTestHelper helper) {
        ServerPlayer player = spawnPlayer(helper, GameType.CREATIVE);
        try (var config = ConfigScope.baseline()) {
            //A shape no neighbour calls for: a shape update would make it straight again
            BlockState stairs = Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.SHAPE, StairsShape.INNER_LEFT);
            SophisticatedBuilding.SERVER_BLOCK_PLACER.applyBlockSet(player, set(
                    place(helper.absolutePos(at(2, 2)), stairs),
                    place(helper.absolutePos(at(3, 2)), Blocks.GLASS_PANE.defaultBlockState())));
            expectState(helper, at(2, 2), stairs);
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    //What the placement preview draws: planned neighbours count, rejected ones do not
    @GameTest(template = EMPTY_STRUCTURE)
    public void previewJoinsValidPlannedBlocks(GameTestHelper helper) {
        BlockState pane = Blocks.GLASS_PANE.defaultBlockState();
        BlockEntry corner = place(helper.absolutePos(at(3, 2)), pane);
        BlockEntry west = place(helper.absolutePos(at(2, 2)), pane);
        BlockEntry south = place(helper.absolutePos(at(3, 3)), pane);
        BlockEntry rejected = place(helper.absolutePos(at(4, 2)), pane);
        rejected.invalid = true;
        BlockEntry gap = place(helper.absolutePos(at(6, 2)), pane);
        BlockSet planned = set(corner, west, south, rejected, gap);
        helper.setBlock(at(3, 1), Blocks.STONE);

        BlockState expected = pane.setValue(BlockStateProperties.WEST, true)
                .setValue(BlockStateProperties.SOUTH, true).setValue(BlockStateProperties.NORTH, true);
        expectEquals(helper, "corner (planned west and south, stone in the world north, rejected east)",
                expected, ConnectingBlocks.preview(corner, planned, helper.getLevel()));
        expectEquals(helper, "pane behind the gap", pane, ConnectingBlocks.preview(gap, planned, helper.getLevel()));
        helper.assertBlockPresent(Blocks.AIR, at(3, 2));
        helper.succeed();
    }

    private static BlockPos at(int x, int z) {
        return new BlockPos(x, 1, z);
    }

    /** One batch of this block in its unconnected default state, as the client plans it. */
    private static void apply(GameTestHelper helper, ServerPlayer player, Block block, BlockPos... relative) {
        SophisticatedBuilding.SERVER_BLOCK_PLACER.applyBlockSet(player, set(Arrays.stream(relative)
                .map(pos -> place(helper.absolutePos(pos), block.defaultBlockState()))
                .toArray(BlockEntry[]::new)));
    }

    private static void expectSides(GameTestHelper helper, BlockPos relative, Direction... connected) {
        BlockState state = helper.getBlockState(relative);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            var property = switch (side) {
                case NORTH -> BlockStateProperties.NORTH;
                case EAST -> BlockStateProperties.EAST;
                case SOUTH -> BlockStateProperties.SOUTH;
                default -> BlockStateProperties.WEST;
            };
            helper.assertTrue(state.hasProperty(property) && state.getValue(property) == Arrays.asList(connected).contains(side),
                    "Block at " + relative + " should connect exactly to " + Arrays.toString(connected) + " but was " + state);
        }
    }

    private static void expectWall(GameTestHelper helper, BlockPos relative, WallSide east, WallSide west) {
        BlockState state = helper.getBlockState(relative);
        helper.assertTrue(state.getValue(WallBlock.EAST_WALL) == east && state.getValue(WallBlock.WEST_WALL) == west,
                "Wall at " + relative + " should have east=" + east + " west=" + west + " but was " + state);
    }
}
