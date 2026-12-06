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
 * Arch: a half ellipse standing in the vertical plane through the first click. Clicks 1 and 2 give the span (along
 * the longer horizontal side), click 3 the height at the crown. The Line Thickness option sets the depth. Hollow is
 * the curve only, filled the whole half ellipse.
 */
public class Arch extends ThreeClicksBuildMode {

	public static List<BlockPos> getArchBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2, int x3, int y3, int z3) {
		return getArchBlocks(options.hollow(),
				options.thickness(), x1, y1, z1, x2, z2, y3);
	}

	/** Pure version (no options). Thickness is the depth in blocks, centred on the first click. */
	public static List<BlockPos> getArchBlocks(boolean hollow, int thickness, int x1, int y1, int z1, int x2, int z2, int y3) {
		List<BlockPos> list = new ShapeList();
		boolean alongX = Math.abs(x2 - x1) >= Math.abs(z2 - z1);
		int a1 = alongX ? x1 : z1;
		int a2 = alongX ? x2 : z2;
		int depth = alongX ? z1 : x1;
		double c = (a1 + a2) / 2.0;
		double half = Math.abs(a2 - a1) / 2.0;
		int h = Math.abs(y3 - y1);
		int dir = y3 >= y1 ? 1 : -1;
		double rx = half + 0.4;
		double ry = h + 0.4;
		int lo = (int) Math.floor(c - half);
		int hi = (int) Math.ceil(c + half);
		int side = Math.max(1, thickness) / 2;

		for (int a = lo; a <= hi; a++) {
			for (int k = 0; k <= h; k++) {
				if (!inside(a, k, c, rx, ry, h)) continue;
				// Ring: a plane neighbour outside the half ellipse; the ground below counts as solid
				if (hollow && inside(a - 1, k, c, rx, ry, h) && inside(a + 1, k, c, rx, ry, h)
						&& (k == 0 || inside(a, k - 1, c, rx, ry, h)) && inside(a, k + 1, c, rx, ry, h)) continue;
				for (int d = depth - side; d <= depth + side; d++) {
					list.add(alongX ? new BlockPos(a, y1 + k * dir, d) : new BlockPos(d, y1 + k * dir, a));
				}
			}
		}
		return list;
	}

	private static boolean inside(int a, int k, double c, double rx, double ry, int h) {
		if (k < 0 || k > h) return false;
		double u = (a - c) / rx;
		double v = k / ry;
		return u * u + v * v < 1;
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
		return Line.getLineBlocks(x1, y1, z1, x2, y1, z2, 1);
	}

	@Override
	protected List<BlockPos> getFinalBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2, int x3, int y3, int z3) {
		return getArchBlocks(options, axisLimit, x1, y1, z1, x2, y2, z2, x3, y3, z3);
	}
}
