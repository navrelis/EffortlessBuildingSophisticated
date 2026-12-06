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
 * Torus: a ring lying flat. Clicks 1 and 2 give the outer ellipse, the third click the thickness of the tube (its
 * vertical size). Hollow is a pipe.
 */
public class Torus extends ThreeClicksBuildMode {

	public static List<BlockPos> getTorusBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2, int x3, int y3, int z3) {
		return getTorusBlocks(options.circleCorner(),
				options.hollow(), x1, y1, z1, x2, z2, y3);
	}

	/** Pure version (no options). */
	public static List<BlockPos> getTorusBlocks(boolean corner, boolean hollow, int x1, int y1, int z1, int x2, int z2, int y3) {
		List<BlockPos> list = new ShapeList();
		double cx = corner ? (x1 + x2) / 2.0 : x1;
		double cz = corner ? (z1 + z2) / 2.0 : z1;
		double ox = Math.abs(x2 - cx);
		double oz = Math.abs(z2 - cz);
		double cy = (y1 + y3) / 2.0;
		double tube = Math.abs(y3 - y1) / 2.0;
		// Semi-axes of the ring through the middle of the tube
		double mx = Math.max(ox - tube, 0.5);
		double mz = Math.max(oz - tube, 0.5);
		double reach = (tube + 0.4) * (tube + 0.4);

		int minX = (int) Math.floor(cx - ox);
		int maxX = (int) Math.ceil(cx + ox);
		int minZ = (int) Math.floor(cz - oz);
		int maxZ = (int) Math.ceil(cz + oz);
		int minY = Math.min(y1, y3);
		int maxY = Math.max(y1, y3);
		final double fcx = cx;
		final double fcz = cz;
		// A point ring (1x1 base) has its middle in the centre block
		double centre = ox == 0 && oz == 0 ? 0 : Math.min(mx, mz);
		// Nothing outside the clicked box: a tube thicker than the ring is cut there, and the shell closes the cut
		ShapeMath.Solid solid = (x, y, z) -> {
			if (x < minX || x > maxX || z < minZ || z > maxZ || y < minY || y > maxY) return false;
			double dx = x - fcx;
			double dz = z - fcz;
			double len = Math.hypot(dx, dz);
			double rho = Math.hypot(dx / mx, dz / mz);
			// horizontal distance to the ring along the same ray from the centre
			double q = rho < 1e-9 ? centre : len * Math.abs(1 - 1 / rho);
			double dy = y - cy;
			return q * q + dy * dy < reach;
		};
		if (hollow) ShapeMath.shell(list, minX, maxX, minY, maxY, minZ, maxZ, false, solid);
		else ShapeMath.fill(list, minX, maxX, minY, maxY, minZ, maxZ, solid);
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
		return getTorusBlocks(options, axisLimit, x1, y1, z1, x2, y2, z2, x3, y3, z3);
	}
}
