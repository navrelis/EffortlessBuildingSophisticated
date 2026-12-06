package sophisticated.building.buildmode.buildmodes;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.buildmode.BuildParams;
import sophisticated.building.buildmode.ShapeList;
import sophisticated.building.buildmode.ShapeMath;
import sophisticated.building.buildmode.TwoClicksBuildMode;

import java.util.ArrayList;
import java.util.List;

public class Circle extends TwoClicksBuildMode {

	@Override
	protected boolean scansVolume() {
		return false;
	}

	public static List<BlockPos> getCircleBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2) {
		return getCircleBlocks(options.circleCorner(),
				options.hollow(), x1, y1, z1, x2, y2, z2);
	}

	/** Pure version (no options). */
	public static List<BlockPos> getCircleBlocks(boolean corner, boolean hollow, int x1, int y1, int z1, int x2, int y2, int z2) {
		List<BlockPos> list = new ShapeList();

		float centerX = x1;
		float centerZ = z1;

		//Adjust for CIRCLE_START
		if (corner) {
			centerX = x1 + (x2 - x1) / 2f;
			centerZ = z1 + (z2 - z1) / 2f;
		} else {
			x1 = (int) (centerX - (x2 - centerX));
			z1 = (int) (centerZ - (z2 - centerZ));
		}

		float radiusX = Mth.abs(x2 - centerX);
		float radiusZ = Mth.abs(z2 - centerZ);

		if (!hollow)
			addCircleBlocks(list, x1, y1, z1, x2, y2, z2, centerX, centerZ, radiusX, radiusZ);
		else
			addHollowCircleBlocks(list, x1, y1, z1, x2, y2, z2, centerX, centerZ, radiusX, radiusZ);

		return list;
	}

	public static void addCircleBlocks(List<BlockPos> list, int x1, int y1, int z1, int x2, int y2, int z2, float centerX, float centerZ, float radiusX, float radiusZ) {

		for (int l = x1; x1 < x2 ? l <= x2 : l >= x2; l += x1 < x2 ? 1 : -1) {

			for (int n = z1; z1 < z2 ? n <= z2 : n >= z2; n += z1 < z2 ? 1 : -1) {

				if (inside(centerX, centerZ, radiusX, radiusZ, l, n))
					list.add(new BlockPos(l, y1, n));
			}
		}
	}

	public static void addHollowCircleBlocks(List<BlockPos> list, int x1, int y1, int z1, int x2, int y2, int z2, float centerX, float centerZ, float radiusX, float radiusZ) {
		// Cells of the filled ellipse that have a side neighbour outside: always a closed outline
		int minX = Math.min(x1, x2);
		int maxX = Math.max(x1, x2);
		int minZ = Math.min(z1, z2);
		int maxZ = Math.max(z1, z2);
		ShapeMath.shell(list, minX, maxX, y1, y1, minZ, maxZ, true,
				(x, y, z) -> x >= minX && x <= maxX && z >= minZ && z <= maxZ && inside(centerX, centerZ, radiusX, radiusZ, x, z));
	}

	/** The real ellipse equation with +0.4 on each radius, like Sphere, Dome and Cone (a 1 wide ellipse is a line). */
	private static boolean inside(float centerX, float centerZ, float radiusX, float radiusZ, int x, int z) {
		return ShapeMath.inEllipse(x - centerX, z - centerZ, radiusX + 0.4, radiusZ + 0.4);
	}

	@Override
	protected BlockPos findSecondPos(Player player, BlockPos firstPos, boolean skipRaytrace) {
		return Floor.findFloor(player, firstPos, skipRaytrace);
	}

	@Override
	protected List<BlockPos> getAllBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2) {
		return getCircleBlocks(options, axisLimit, x1, y1, z1, x2, y2, z2);
	}
}
