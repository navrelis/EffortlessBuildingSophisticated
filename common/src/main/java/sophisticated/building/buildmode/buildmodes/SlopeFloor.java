package sophisticated.building.buildmode.buildmodes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.buildmode.BuildParams;
import sophisticated.building.buildmode.ShapeList;
import sophisticated.building.buildmode.ThreeClicksBuildMode;

import java.util.ArrayList;
import java.util.List;

public class SlopeFloor extends ThreeClicksBuildMode {

	@Override
	protected boolean scansVolume() {
		return false;
	}

	//Add slope floor from first to second
	public static List<BlockPos> getSlopeFloorBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2, int x3, int y3, int z3) {
		return getSlopeFloorBlocks(axisLimit,
				options.shortEdge(), x1, y1, z1, x2, z2, y3);
	}

	/** Pure version (no player, no options). The slope is always 1 block thick: the Line thickness option does not apply. */
	public static List<BlockPos> getSlopeFloorBlocks(int axisLimit, boolean shortEdge, int x1, int y1, int z1, int x2, int z2, int y3) {
		List<BlockPos> list = new ShapeList();

		//Determine whether to use x or z axis to slope up
		boolean onXAxis = true;

		int xLength = Math.abs(x2 - x1);
		int zLength = Math.abs(z2 - z1);

		if (shortEdge) {
			//Slope along short edge
			if (zLength > xLength) onXAxis = false;
		} else {
			//Slope along long edge
			if (zLength <= xLength) onXAxis = false;
		}

		if (onXAxis) {
			//Along X goes up

			//Get diagonal line blocks
			List<BlockPos> diagonalLineBlocks = DiagonalLine.getDiagonalLineBlocks(x1, y1, z1, x2, y3, z1, 1f, 1);

			//Limit amount of blocks we can place
			int lowest = Math.min(z1, z2);
			int highest = Math.max(z1, z2);

			if (highest - lowest >= axisLimit) highest = lowest + axisLimit - 1;

			//Copy diagonal line on x axis
			for (int z = lowest; z <= highest; z++) {
				for (BlockPos blockPos : diagonalLineBlocks) {
					list.add(new BlockPos(blockPos.getX(), blockPos.getY(), z));
				}
			}

		} else {
			//Along Z goes up

			//Get diagonal line blocks
			List<BlockPos> diagonalLineBlocks = DiagonalLine.getDiagonalLineBlocks(x1, y1, z1, x1, y3, z2, 1f, 1);

			//Limit amount of blocks we can place
			int lowest = Math.min(x1, x2);
			int highest = Math.max(x1, x2);

			if (highest - lowest >= axisLimit) highest = lowest + axisLimit - 1;

			//Copy diagonal line on x axis
			for (int x = lowest; x <= highest; x++) {
				for (BlockPos blockPos : diagonalLineBlocks) {
					list.add(new BlockPos(x, blockPos.getY(), blockPos.getZ()));
				}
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
		return Floor.getFloorBlocks(options, axisLimit, x1, y1, z1, x2, y2, z2);
	}

	@Override
	protected List<BlockPos> getFinalBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2, int x3, int y3, int z3) {
		return getSlopeFloorBlocks(options, axisLimit, x1, y1, z1, x2, y2, z2, x3, y3, z3);
	}
}
