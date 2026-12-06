package sophisticated.building.buildmode;

import java.util.Arrays;
import java.util.Collections;
import net.minecraft.core.BlockPos;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import sophisticated.building.SophisticatedBuildingClient;
import sophisticated.building.attachment.AttachmentHandler;
import sophisticated.building.utilities.BlockEntry;
import sophisticated.building.utilities.BlockSet;

import java.util.ArrayList;
import java.util.List;

public abstract class ThreeClicksBuildMode extends BaseBuildMode {
	protected BlockEntry firstBlockEntry;
	protected BlockEntry secondBlockEntry;

	//Finds height after floor has been chosen in buildmodes with 3 clicks
	@Override
	public void initialize() {
		super.initialize();
		firstBlockEntry = null;
		secondBlockEntry = null;
	}

	@Override
	public boolean onClick(BlockSet blocks) {
		super.onClick(blocks);

		if (clicks == 1) {
			//First click, remember starting position
			firstBlockEntry = SophisticatedBuildingClient.BUILDER_CHAIN.getStartPos();

			//If clicking in air, reset and try again
			if (firstBlockEntry == null) clicks = 0;

		} else if (clicks == 2) {
			//Second click, find second position

			if (blocks.size() == 0) {
				clicks = 0;
				return false;
			}

			Player player = SophisticatedBuildingClient.clientPlayer();
			BlockPos secondPos = findSecondPos(player, firstBlockEntry.blockPos, true);
			secondBlockEntry = new BlockEntry(secondPos);
		} else {
			//Third click, place blocks
			clicks = 0;
			return true;
		}
		return false;
	}

	@Override
	public void findCoordinates(BlockSet blocks) {
		anchors = Collections.emptyList();
		if (clicks == 0) return;

		Player player = SophisticatedBuildingClient.clientPlayer();
		if (firstBlockEntry == null || firstBlockEntry.blockPos == null) return;
		BlockPos firstPos = firstBlockEntry.blockPos;
		BlockPos lastPos;
		if (clicks == 1) {
			lastPos = findSecondPos(player, firstPos, true);
			if (lastPos == null) return;
			anchors = Collections.unmodifiableList(Arrays.asList(firstPos, lastPos));
		} else {
			if (secondBlockEntry == null || secondBlockEntry.blockPos == null) return;
			BlockPos secondPos = secondBlockEntry.blockPos;
			lastPos = findThirdPos(player, firstPos, secondPos, true);
			if (lastPos == null) return;
			anchors = Collections.unmodifiableList(Arrays.asList(firstPos, secondPos, lastPos));
		}

		blocks.clear();
		for (BlockPos pos : getBlocks(ModeOptions.current(), anchors, AttachmentHandler.getMaxBlocksPerAxis(player, false))) {
			if (blocks.containsKey(pos)) continue;
			blocks.add(new BlockEntry(pos));
		}
		blocks.firstPos = firstPos;
		blocks.lastPos = lastPos;
	}

	//Two anchors: the intermediate blocks (after the second click), three: the final blocks
	@Override
	public List<BlockPos> getBlocks(BuildParams.Options options, List<BlockPos> anchors, int axisLimit) {
		BlockPos first = anchors.get(0);
		if (anchors.size() < 2) return Collections.singletonList(first);
		//Limit amount of blocks you can place per row
		BlockPos second = limitToAxis(first, anchors.get(1), axisLimit);
		int x1 = first.getX(), y1 = first.getY(), z1 = first.getZ();
		if (anchors.size() == 2) {
			return ShapeList.bounded(scansVolume(), first, Collections.singletonList(second), () -> getIntermediateBlocks(options, axisLimit, x1, y1, z1, second.getX(), second.getY(), second.getZ()));
		}
		BlockPos third = limitToAxis(first, anchors.get(2), axisLimit);
		return ShapeList.bounded(scansVolume(), first, Collections.unmodifiableList(Arrays.asList(second, third)), () -> getFinalBlocks(options, axisLimit, x1, y1, z1, second.getX(), second.getY(), second.getZ(), third.getX(), third.getY(), third.getZ()));
	}

	//Whether the shape walks the whole box of the clicks (and is refused for a huge box, see ShapeList); false: its work follows its blocks
	protected boolean scansVolume() {
		return true;
	}

	public static BlockPos findHeight(Player player, BlockPos secondPos, boolean skipRaytrace) {
		Vec3 look = BuildModes.getPlayerLookVec(player);
		Vec3 start = new Vec3(player.getX(), player.getY() + player.getEyeHeight(), player.getZ());

		List<HeightCriteria> criteriaList = new ArrayList<>(3);

		//X
		Vec3 xBound = BuildModes.findXBound(secondPos.getX(), start, look);
		criteriaList.add(new HeightCriteria(xBound, secondPos, start));

		//Z
		Vec3 zBound = BuildModes.findZBound(secondPos.getZ(), start, look);
		criteriaList.add(new HeightCriteria(zBound, secondPos, start));

		//Remove invalid criteria
		int reach = AttachmentHandler.getBuildModeReach(player);
		criteriaList.removeIf(criteria -> !criteria.isValid(start, look, reach, player, skipRaytrace));

		//If none are valid, return empty list of blocks
		if (criteriaList.isEmpty()) return null;

		//If only 1 is valid, choose that one
		HeightCriteria selected = criteriaList.get(0);

		//If multiple are valid, choose based on criteria
		if (criteriaList.size() > 1) {
			//Select the one that is closest (from wall position to its line counterpart)
			for (int i = 1; i < criteriaList.size(); i++) {
				HeightCriteria criteria = criteriaList.get(i);
				if (criteria.distToLineSq < 2.0 && selected.distToLineSq < 2.0) {
					//Both very close to line, choose closest to player
					if (criteria.distToPlayerSq < selected.distToPlayerSq)
						selected = criteria;
				} else {
					//Pick closest to line
					if (criteria.distToLineSq < selected.distToLineSq)
						selected = criteria;
				}
			}
		}
		return new BlockPos(selected.lineBound);
	}

//	protected abstract BlockEntry findSecondPos(List<BlockEntry> blocks);

	//Finds the place of the second block pos
//	@Deprecated
	protected abstract BlockPos findSecondPos(Player player, BlockPos firstPos, boolean skipRaytrace);

	//Finds the place of the third block pos
	protected abstract BlockPos findThirdPos(Player player, BlockPos firstPos, BlockPos secondPos, boolean skipRaytrace);

	//After first and second pos are known, we want to visualize the blocks in a way (like floor for cube)
	protected abstract List<BlockPos> getIntermediateBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2);

	//After first, second and third pos are known, we want all the blocks
	protected abstract List<BlockPos> getFinalBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2, int x3, int y3, int z3);

	static class HeightCriteria {
		Vec3 planeBound;
		Vec3 lineBound;
		double distToLineSq;
		double distToPlayerSq;

		HeightCriteria(Vec3 planeBound, BlockPos secondPos, Vec3 start) {
			this.planeBound = planeBound;
			this.lineBound = toLongestLine(this.planeBound, secondPos);
			this.distToLineSq = this.lineBound.subtract(this.planeBound).lengthSqr();
			this.distToPlayerSq = this.planeBound.subtract(start).lengthSqr();
		}

		//Make it from a plane into a line, on y axis only
		private Vec3 toLongestLine(Vec3 boundVec, BlockPos secondPos) {
			BlockPos bound = new BlockPos(boundVec);
			return new Vec3(secondPos.getX(), bound.getY(), secondPos.getZ());
		}

		//check if its not behind the player and its not too close and not too far
		//also check if raytrace from player to block does not intersect blocks
		public boolean isValid(Vec3 start, Vec3 look, int reach, Player player, boolean skipRaytrace) {

			return BuildModes.isCriteriaValid(start, look, reach, player, skipRaytrace, lineBound, planeBound, distToPlayerSq);
		}
	}
}
