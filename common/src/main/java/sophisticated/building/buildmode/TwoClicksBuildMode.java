package sophisticated.building.buildmode;

import java.util.Arrays;
import java.util.Collections;
import net.minecraft.core.BlockPos;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.SophisticatedBuildingClient;
import sophisticated.building.attachment.AttachmentHandler;
import sophisticated.building.utilities.BlockEntry;
import sophisticated.building.utilities.BlockSet;

import java.util.List;

public abstract class TwoClicksBuildMode extends BaseBuildMode {

	protected BlockEntry firstBlockEntry;

	@Override
	public void initialize() {
		super.initialize();
		firstBlockEntry = null;
	}

	@Override
	public boolean onClick(BlockSet blocks) {
		super.onClick(blocks);

		if (clicks == 1) {
			//First click, remember starting position
			firstBlockEntry = SophisticatedBuildingClient.BUILDER_CHAIN.getStartPos();

			//If clicking in air, reset and try again
			if (firstBlockEntry == null) clicks = 0;

		} else {
			//Second click, place blocks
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
		BlockPos secondPos = findSecondPos(player, firstBlockEntry.blockPos, true);
		if (secondPos == null) return;

		anchors = Collections.unmodifiableList(Arrays.asList(firstPos, secondPos));
		blocks.clear();
		for (BlockPos pos : getBlocks(ModeOptions.current(), anchors, AttachmentHandler.getMaxBlocksPerAxis(player, false))) {
			if (blocks.containsKey(pos)) continue;
			blocks.add(new BlockEntry(pos));
		}
		blocks.firstPos = firstPos;
		blocks.lastPos = secondPos;
	}

	@Override
	public List<BlockPos> getBlocks(BuildParams.Options options, List<BlockPos> anchors, int axisLimit) {
		BlockPos first = anchors.get(0);
		if (anchors.size() < 2) return Collections.singletonList(first);
		//Limit amount of blocks we can place per row
		BlockPos second = limitToAxis(first, anchors.get(1), axisLimit);
		return ShapeList.bounded(scansVolume(), first, Collections.singletonList(second), () -> getAllBlocks(options, axisLimit, first.getX(), first.getY(), first.getZ(), second.getX(), second.getY(), second.getZ()));
	}

	//Whether the shape walks the whole box of the clicks (and is refused for a huge box, see ShapeList); false: its work follows its blocks
	protected boolean scansVolume() {
		return false;
	}

	//Finds the place of the second block pos based on criteria (floor must be on same height as first click, wall on same plane etc)
	protected abstract BlockPos findSecondPos(Player player, BlockPos firstPos, boolean skipRaytrace);

	//After first and second pos are known, we want all the blocks
	protected abstract List<BlockPos> getAllBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2);
}
