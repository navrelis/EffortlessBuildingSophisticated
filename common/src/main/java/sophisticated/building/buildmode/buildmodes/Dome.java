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
 * Dome: the upper half of an ellipsoid standing on the base ellipse (clicks 1 and 2), as high as the third click
 * (below the base when the third click is lower). Hollow is an open-bottomed shell, closed on the sides and top.
 */
public class Dome extends ThreeClicksBuildMode {

	public static List<BlockPos> getDomeBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2, int x3, int y3, int z3) {
		return getDomeBlocks(options.circleCorner(),
				options.hollow(), x1, y1, z1, x2, z2, y3);
	}

	/** Pure version (no options). */
	public static List<BlockPos> getDomeBlocks(boolean corner, boolean hollow, int x1, int y1, int z1, int x2, int z2, int y3) {
		List<BlockPos> list = new ShapeList();
		double cx = corner ? (x1 + x2) / 2.0 : x1;
		double cz = corner ? (z1 + z2) / 2.0 : z1;
		double bx = Math.abs(x2 - cx);
		double bz = Math.abs(z2 - cz);
		int h = Math.abs(y3 - y1);
		int dir = y3 >= y1 ? 1 : -1;
		double rx = bx + 0.4;
		double rz = bz + 0.4;
		double ry = h + 0.4;

		int minX = (int) Math.floor(cx - bx);
		int maxX = (int) Math.ceil(cx + bx);
		int minZ = (int) Math.floor(cz - bz);
		int maxZ = (int) Math.ceil(cz + bz);
		int minY = Math.min(y1, y1 + h * dir);
		int maxY = Math.max(y1, y1 + h * dir);
		final double fcx = cx;
		final double fcz = cz;
		ShapeMath.Solid solid = (x, y, z) -> {
			int k = (y - y1) * dir;
			if (k < 0 || k > h) return false;
			double a = (x - fcx) / rx;
			double b = (z - fcz) / rz;
			double c = k / ry;
			return a * a + b * b + c * c < 1;
		};
		if (!hollow) {
			ShapeMath.fill(list, minX, maxX, minY, maxY, minZ, maxZ, solid);
		} else {
			// The ground under the dome counts as solid: the bottom stays open
			ShapeMath.Solid closedBelow = (x, y, z) -> (y - y1) * dir < 0 ? solid.at(x, y1, z) : solid.at(x, y, z);
			ShapeMath.shell(list, minX, maxX, minY, maxY, minZ, maxZ, false, closedBelow);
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
		return Circle.getCircleBlocks(options.circleCorner(), false, x1, y1, z1, x2, y2, z2);
	}

	@Override
	protected List<BlockPos> getFinalBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2, int x3, int y3, int z3) {
		return getDomeBlocks(options, axisLimit, x1, y1, z1, x2, y2, z2, x3, y3, z3);
	}
}
