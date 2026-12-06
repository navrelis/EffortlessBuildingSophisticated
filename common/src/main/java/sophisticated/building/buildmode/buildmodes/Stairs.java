package sophisticated.building.buildmode.buildmodes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.buildmode.BuildParams;
import sophisticated.building.buildmode.ShapeList;
import sophisticated.building.buildmode.ShapeMath;
import sophisticated.building.buildmode.ThreeClicksBuildMode;

import java.util.ArrayList;
import java.util.List;

/**
 * Stairs: a staircase over the rectangle of clicks 1 and 2, rising along its longer side from the first click, up
 * to the height of the third click (down when the third click is lower). Every column is one tread; filled also fills
 * the support below, hollow only places the tread and the riser up to it.
 */
public class Stairs extends ThreeClicksBuildMode {

	@Override
	protected boolean scansVolume() {
		return false;
	}

	public static List<BlockPos> getStairsBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2, int x3, int y3, int z3) {
		return getStairsBlocks(!options.hollow(), x1, y1, z1, x2, z2, y3);
	}

	/** Tread height (0 based) of column i of length columns, rising to height levels. */
	public static int treadOf(int i, int length, int height) {
		return Math.max(0, (i + 1) * height / length - 1);
	}

	/** Pure version (no options). */
	public static List<BlockPos> getStairsBlocks(boolean filled, int x1, int y1, int z1, int x2, int z2, int y3) {
		List<BlockPos> list = new ShapeList();
		boolean alongX = Math.abs(x2 - x1) >= Math.abs(z2 - z1);
		int length = (alongX ? Math.abs(x2 - x1) : Math.abs(z2 - z1)) + 1;
		int height = Math.abs(y3 - y1) + 1;
		int dir = y3 >= y1 ? 1 : -1;
		int stepAlong = alongX ? (x2 >= x1 ? 1 : -1) : (z2 >= z1 ? 1 : -1);
		int widthFrom = alongX ? Math.min(z1, z2) : Math.min(x1, x2);
		int widthTo = alongX ? Math.max(z1, z2) : Math.max(x1, x2);

		for (int i = 0; i < length; i++) {
			int tread = treadOf(i, length, height);
			int from = 0;
			//The first riser starts on the ground
			if (!filled) from = i == 0 ? 0 : Math.min(tread, treadOf(i - 1, length, height) + 1);
			for (int w = widthFrom; w <= widthTo; w++) {
				int x = alongX ? x1 + i * stepAlong : w;
				int z = alongX ? w : z1 + i * stepAlong;
				for (int k = from; k <= tread; k++) list.add(new BlockPos(x, y1 + k * dir, z));
			}
		}
		return list;
	}

	@Override
	protected BlockPos findSecondPos(Player player, BlockPos firstPos, boolean skipRaytrace) {
		return Floor.findFloor(player, firstPos, skipRaytrace);
	}

	@Override
	protected BlockPos findThirdPos(Player player, BlockPos firstPos, BlockPos secondPos, boolean skipRaytrace) {
		return findHeight(player, secondPos, skipRaytrace);
	}

	@Override
	protected List<BlockPos> getIntermediateBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2) {
		List<BlockPos> list = new ShapeList();
		Floor.addFloorBlocks(list, x1, x2, y1, z1, z2);
		return list;
	}

	@Override
	protected List<BlockPos> getFinalBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2, int x3, int y3, int z3) {
		return getStairsBlocks(options, axisLimit, x1, y1, z1, x2, y2, z2, x3, y3, z3);
	}
}
