package sophisticated.building.buildmode.buildmodes;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.buildmode.BuildParams;
import sophisticated.building.buildmode.ShapeList;
import sophisticated.building.buildmode.ShapeMath;
import sophisticated.building.buildmode.ThreeClicksBuildMode;

import java.util.ArrayList;
import java.util.List;

public class Sphere extends ThreeClicksBuildMode {

	public static List<BlockPos> getSphereBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2, int x3, int y3, int z3) {
		return getSphereBlocks(options.circleCorner(),
				options.hollow(), x1, y1, z1, x2, z2, y3);
	}

	/** Pure version (no options). */
	public static List<BlockPos> getSphereBlocks(boolean corner, boolean hollow, int x1, int y1, int z1, int x2, int z2, int y3) {
		List<BlockPos> list = new ShapeList();

		float centerX = x1;
		float centerY = y1;
		float centerZ = z1;

		//Adjust for CIRCLE_START
		if (corner) {
			centerX = x1 + (x2 - x1) / 2f;
			centerY = y1 + (y3 - y1) / 2f;
			centerZ = z1 + (z2 - z1) / 2f;
		} else {
			x1 = (int) (centerX - (x2 - centerX));
			y1 = (int) (centerY - (y3 - centerY));
			z1 = (int) (centerZ - (z2 - centerZ));
		}

		float radiusX = Mth.abs(x2 - centerX);
		float radiusY = Mth.abs(y3 - centerY);
		float radiusZ = Mth.abs(z2 - centerZ);

		if (!hollow)
			addSphereBlocks(list, x1, y1, z1, x2, y3, z2, centerX, centerY, centerZ, radiusX, radiusY, radiusZ);
		else
			addHollowSphereBlocks(list, x1, y1, z1, x2, y3, z2, centerX, centerY, centerZ, radiusX, radiusY, radiusZ);

		return list;
	}

	public static void addSphereBlocks(List<BlockPos> list, int x1, int y1, int z1, int x2, int y2, int z2,
									   float centerX, float centerY, float centerZ, float radiusX, float radiusY, float radiusZ) {
		ShapeMath.fill(list, Math.min(x1, x2), Math.max(x1, x2), Math.min(y1, y2), Math.max(y1, y2), Math.min(z1, z2), Math.max(z1, z2),
				(x, y, z) -> inside(centerX, centerY, centerZ, radiusX, radiusY, radiusZ, x, y, z));
	}

	/** Hollow = the solid ellipsoid's outer layer (every block with a face neighbour outside): always closed. */
	public static void addHollowSphereBlocks(List<BlockPos> list, int x1, int y1, int z1, int x2, int y2, int z2,
											 float centerX, float centerY, float centerZ, float radiusX, float radiusY, float radiusZ) {
		int minX = Math.min(x1, x2), maxX = Math.max(x1, x2);
		int minY = Math.min(y1, y2), maxY = Math.max(y1, y2);
		int minZ = Math.min(z1, z2), maxZ = Math.max(z1, z2);
		ShapeMath.shell(list, minX, maxX, minY, maxY, minZ, maxZ, false,
				(x, y, z) -> x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ
						&& inside(centerX, centerY, centerZ, radiusX, radiusY, radiusZ, x, y, z));
	}

	/** The real ellipsoid equation, with the same +0.4 on each radius that Circle uses. */
	private static boolean inside(float centerX, float centerY, float centerZ, float radiusX, float radiusY, float radiusZ, int x, int y, int z) {
		double a = (x - centerX) / (radiusX + 0.4);
		double b = (y - centerY) / (radiusY + 0.4);
		double c = (z - centerZ) / (radiusZ + 0.4);
		return a * a + b * b + c * c < 1;
	}

	@Override
	public BlockPos findSecondPos(Player player, BlockPos firstPos, boolean skipRaytrace) {
		return Floor.findFloor(player, firstPos, skipRaytrace);
	}

	@Override
	public BlockPos findThirdPos(Player player, BlockPos firstPos, BlockPos secondPos, boolean skipRaytrace) {
		return findHeight(player, secondPos, skipRaytrace);
	}

	@Override
	public List<BlockPos> getIntermediateBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2) {
		return Circle.getCircleBlocks(options, axisLimit, x1, y1, z1, x2, y2, z2);
	}

	@Override
	public List<BlockPos> getFinalBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2, int x3, int y3, int z3) {
		return getSphereBlocks(options, axisLimit, x1, y1, z1, x2, y2, z2, x3, y3, z3);
	}
}
