package sophisticated.building.utilities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Panes, iron bars, fences and walls: their connections follow from their neighbours, while batches are placed
 * without shape updates to keep every other block's planned state.
 */
public final class ConnectingBlocks {

    private ConnectingBlocks() {
    }

    public static boolean connects(BlockState state) {
        return state.getBlock() instanceof IronBarsBlock || state.getBlock() instanceof FenceBlock
                || state.getBlock() instanceof WallBlock;
    }

    /** Shape updates for the connecting neighbours of a changed block; no other neighbour is touched. */
    public static void updateNeighbours(Level level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            update(level, pos.relative(direction), direction.getOpposite());
        }
    }

    private static void update(Level level, BlockPos pos, Direction towardsChange) {
        BlockState state = level.getBlockState(pos);
        if (!connects(state)) return;
        BlockPos changed = pos.relative(towardsChange);
        BlockState updated = state.updateShape(level, level, pos, towardsChange, changed, level.getBlockState(changed), level.getRandom());
        if (updated == state) return;
        level.setBlock(pos, updated, 18);
        //A wall's post and height also depend on the wall above it
        if (updated.getBlock() instanceof WallBlock) update(level, pos.below(), Direction.UP);
    }

    /**
     * The state a planned block will have once the batch is placed: connected to the valid planned blocks around it,
     * else to what is in the world. Other blocks are returned unchanged.
     */
    public static BlockState preview(BlockEntry entry, BlockSet planned, LevelAccessor level) {
        BlockState state = entry.newBlockState;
        if (!connects(state)) return state;
        for (Direction direction : Direction.values()) {
            BlockPos pos = entry.blockPos.relative(direction);
            BlockEntry neighbour = planned.get(pos);
            boolean willBePlaced = neighbour != null && !neighbour.invalid && neighbour.newBlockState != null
                    && !planned.isSkipped(neighbour);
            BlockState neighbourState = willBePlaced ? neighbour.newBlockState : level.getBlockState(pos);
            state = state.updateShape(level, level, entry.blockPos, direction, pos, neighbourState, level.getRandom());
        }
        return state;
    }
}
