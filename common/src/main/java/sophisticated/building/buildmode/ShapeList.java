package sophisticated.building.buildmode;

import java.util.Collections;
import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * The block list of a shape generator, bounded: with per-axis limits up to 1,000,000 a shape could otherwise take
 * all the memory or time before the blocks-at-once limit cuts it. A list stops at {@link #MAX_POSITIONS} entries
 * (a little above the largest blocks-at-once limit; client and server cut at the same place, so their lists stay
 * equal), and a shape that scans a volume larger than {@link #MAX_SCAN_VOLUME} is not generated at all.
 */
public final class ShapeList extends ArrayList<BlockPos> {

    public static final int MAX_POSITIONS = 1_200_000;
    public static final long MAX_SCAN_VOLUME = 16_000_000L;

    private static final class Full extends RuntimeException {
        final transient List<BlockPos> list;

        Full(List<BlockPos> list) {
            super(null, null, false, false);
            this.list = list;
        }
    }

    @Override
    public boolean add(BlockPos pos) {
        if (size() >= MAX_POSITIONS) throw new Full(this);
        return super.add(pos);
    }

    /**
     * Runs {@code generator}, returning what it had when the list filled up. {@code scansVolume}: the generator walks
     * the whole box of the clicks, so a box over {@link #MAX_SCAN_VOLUME} yields only {@code first}.
     */
    public static List<BlockPos> bounded(boolean scansVolume, BlockPos first, List<BlockPos> clicks, Supplier<List<BlockPos>> generator) {
        if (scansVolume) {
            long volume = 1;
            int[] min = {first.getX(), first.getY(), first.getZ()};
            int[] max = min.clone();
            for (BlockPos pos : clicks) {
                int[] c = {pos.getX(), pos.getY(), pos.getZ()};
                for (int i = 0; i < 3; i++) {
                    min[i] = Math.min(min[i], c[i]);
                    max[i] = Math.max(max[i], c[i]);
                }
            }
            for (int i = 0; i < 3; i++) volume *= (long) max[i] - min[i] + 1;
            if (volume > MAX_SCAN_VOLUME || volume < 0) return Collections.singletonList(first);
        }
        try {
            return generator.get();
        } catch (Full full) {
            return full.list;
        }
    }
}
