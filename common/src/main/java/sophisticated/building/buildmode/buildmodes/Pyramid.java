package sophisticated.building.buildmode.buildmodes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.buildmode.BuildParams;
import sophisticated.building.buildmode.ShapeList;
import sophisticated.building.buildmode.ShapeMath;
import sophisticated.building.buildmode.ThreeClicksBuildMode;

import java.util.ArrayList;
import java.util.List;

public class Pyramid extends ThreeClicksBuildMode {

	public static List<BlockPos> getPyramidBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2, int x3, int y3, int z3) {
		return getPyramidBlocks(options.hollow(), x1, y1, z1, x2, z2, y3);
	}

	/** Pure version (no options). Hollow = outer layer of the solid pyramid, always closed. */
	public static List<BlockPos> getPyramidBlocks(boolean hollow, int x1, int y1, int z1, int x2, int z2, int y3) {
		List<BlockPos> list = new ShapeList();

		int minX = Math.min(x1, x2);
		int maxX = Math.max(x1, x2);
		int minZ = Math.min(z1, z2);
		int maxZ = Math.max(z1, z2);

		int heightDir = y3 > y1 ? 1 : -1;
		int totalHeight = Math.abs(y3 - y1) + 1;
		int baseWidthX = maxX - minX;
		int baseWidthZ = maxZ - minZ;

		// Shrinkage per layer: none at layer 0, the full amount on the top layer
		int[] shrinkX = new int[totalHeight];
		int[] shrinkZ = new int[totalHeight];
		for (int layer = 0; layer < totalHeight; layer++) {
			float ratio = (totalHeight > 1) ? (float) layer / (totalHeight - 1) : 0;
			shrinkX[layer] = (int) (ratio * baseWidthX / 2);
			shrinkZ[layer] = (int) (ratio * baseWidthZ / 2);
		}

		int minY = Math.min(y1, y1 + (totalHeight - 1) * heightDir);
		int maxY = Math.max(y1, y1 + (totalHeight - 1) * heightDir);
		ShapeMath.Solid solid = (x, y, z) -> {
			int k = (y - y1) * heightDir;
			return k >= 0 && k < totalHeight
					&& x >= minX + shrinkX[k] && x <= maxX - shrinkX[k] && z >= minZ + shrinkZ[k] && z <= maxZ - shrinkZ[k];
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
		List<BlockPos> base = new ShapeList();
		Floor.addFloorBlocks(base, x1, x2, y1, z1, z2);
		return base;
	}

	@Override
	protected List<BlockPos> getFinalBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2, int x3, int y3, int z3) {
		return getPyramidBlocks(options, axisLimit, x1, y1, z1, x2, y2, z2, x3, y3, z3);
	}
}
