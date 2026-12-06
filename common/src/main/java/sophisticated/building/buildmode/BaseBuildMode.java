package sophisticated.building.buildmode;

import java.util.Collections;
import net.minecraft.core.BlockPos;
import sophisticated.building.utilities.BlockSet;

import java.util.List;

public abstract class BaseBuildMode implements IBuildMode {

	protected int clicks;
	protected List<BlockPos> anchors = Collections.emptyList();

	@Override
	public void initialize() {
		clicks = 0;
		anchors = Collections.emptyList();
	}

	@Override
	public boolean onClick(BlockSet blocks) {
		clicks++;
		return false;
	}

	@Override
	public List<BlockPos> getAnchors() {
		return anchors;
	}

	//The anchor moved to at most axisLimit blocks per axis from the first one
	protected static BlockPos limitToAxis(BlockPos first, BlockPos anchor, int axisLimit) {
		return new BlockPos(limit(first.getX(), anchor.getX(), axisLimit), limit(first.getY(), anchor.getY(), axisLimit),
				limit(first.getZ(), anchor.getZ(), axisLimit));
	}

	private static int limit(int first, int value, int axisLimit) {
		if (value - first >= axisLimit) return first + axisLimit - 1;
		if (first - value >= axisLimit) return first - axisLimit + 1;
		return value;
	}
}
