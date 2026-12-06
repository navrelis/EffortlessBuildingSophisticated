package sophisticated.building.buildmode.buildmodes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.buildmode.BuildParams;
import sophisticated.building.buildmode.ShapeList;
import sophisticated.building.buildmode.ShapeMath;
import sophisticated.building.buildmode.ThreeClicksBuildMode;

import java.util.ArrayList;
import java.util.List;

public class Cone extends ThreeClicksBuildMode {

	public static List<BlockPos> getConeBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2, int x3, int y3, int z3) {
		return getConeBlocks(options.circleCorner(),
				options.hollow(), x1, y1, z1, x2, z2, y3);
	}

	/**
	 * Pure version (no options). The radius shrinks in equal steps; the tip is 1 block for odd and 2 blocks for even
	 * sizes (per axis), so it is always centred. Hollow = outer layer of the solid cone, always closed.
	 */
	public static List<BlockPos> getConeBlocks(boolean corner, boolean hollow, int x1, int y1, int z1, int x2, int z2, int y3) {
		List<BlockPos> list = new ShapeList();

		double cx = corner ? (x1 + x2) / 2.0 : x1;
		double cz = corner ? (z1 + z2) / 2.0 : z1;
		double baseX = Math.abs(x2 - cx);
		double baseZ = Math.abs(z2 - cz);
		int height = Math.abs(y3 - y1) + 1;
		int heightDir = y3 >= y1 ? 1 : -1;
		// Smallest layer radius: a half block when the centre sits between two blocks
		double minX = cx - Math.floor(cx) != 0 ? 0.5 : 0.0;
		double minZ = cz - Math.floor(cz) != 0 ? 0.5 : 0.0;

		double[] layerX = new double[height];
		double[] layerZ = new double[height];
		for (int k = 0; k < height; k++) {
			double t = 1 - k / (double) height;
			layerX[k] = Math.max((baseX + 0.5) * t - 0.5, minX) + 0.4;
			layerZ[k] = Math.max((baseZ + 0.5) * t - 0.5, minZ) + 0.4;
		}

		int minBX = (int) Math.floor(cx - layerX[0]) - 1;
		int maxBX = (int) Math.ceil(cx + layerX[0]) + 1;
		int minBZ = (int) Math.floor(cz - layerZ[0]) - 1;
		int maxBZ = (int) Math.ceil(cz + layerZ[0]) + 1;
		int minY = Math.min(y1, y1 + (height - 1) * heightDir);
		int maxY = Math.max(y1, y1 + (height - 1) * heightDir);
		final double fcx = cx;
		final double fcz = cz;
		ShapeMath.Solid solid = (x, y, z) -> {
			int k = (y - y1) * heightDir;
			return k >= 0 && k < height && ShapeMath.inEllipse(x - fcx, z - fcz, layerX[k], layerZ[k]);
		};
		if (hollow) ShapeMath.shell(list, minBX, maxBX, minY, maxY, minBZ, maxBZ, false, solid);
		else ShapeMath.fill(list, minBX, maxBX, minY, maxY, minBZ, maxBZ, solid);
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
		return getConeBlocks(options, axisLimit, x1, y1, z1, x2, y2, z2, x3, y3, z3);
	}
}
