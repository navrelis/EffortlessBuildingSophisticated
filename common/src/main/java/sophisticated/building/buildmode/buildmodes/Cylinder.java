package sophisticated.building.buildmode.buildmodes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.buildmode.BuildParams;
import sophisticated.building.buildmode.ShapeList;
import sophisticated.building.buildmode.ThreeClicksBuildMode;

import java.util.ArrayList;
import java.util.List;

public class Cylinder extends ThreeClicksBuildMode {

	public static List<BlockPos> getCylinderBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2, int x3, int y3, int z3) {
		return getCylinderBlocks(options.circleCorner(),
				options.hollow(), options.capsClosed(),
				x1, y1, z1, x2, z2, y3);
	}

	/** Pure version (no options). Closed caps only matter when hollow: the top and bottom layer are then filled discs. */
	public static List<BlockPos> getCylinderBlocks(boolean corner, boolean hollow, boolean capped, int x1, int y1, int z1, int x2, int z2, int y3) {
		List<BlockPos> list = new ShapeList();

		List<BlockPos> circleBlocks = Circle.getCircleBlocks(corner, hollow, x1, y1, z1, x2, y1, z2);
		List<BlockPos> disc = hollow && capped ? Circle.getCircleBlocks(corner, false, x1, y1, z1, x2, y1, z2) : circleBlocks;

		int lowest = Math.min(y1, y3);
		int highest = Math.max(y1, y3);

		//Copy circle on y axis
		for (int y = lowest; y <= highest; y++) {
			for (BlockPos blockPos : (y == lowest || y == highest) ? disc : circleBlocks) {
				list.add(new BlockPos(blockPos.getX(), y, blockPos.getZ()));
			}
		}

		return list;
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
		return getCylinderBlocks(options, axisLimit, x1, y1, z1, x2, y2, z2, x3, y3, z3);
	}
}
