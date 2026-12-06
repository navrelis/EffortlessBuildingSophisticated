package sophisticated.building.buildmode;

import java.util.Collections;
import net.minecraft.core.BlockPos;
import sophisticated.building.utilities.BlockSet;

import java.util.List;

public interface IBuildMode {

	//Reset values here, start over
	void initialize();

	//Returns if we should place blocks now
	boolean onClick(BlockSet blocks);

	void findCoordinates(BlockSet blocks);

	/**
	 * The blocks of this mode for the clicked positions in {@code params} (1 to 3 anchors), each anchor after the
	 * first limited to {@code axisLimit} blocks per axis from it. Pure: the client (preview) and the server (request)
	 * get the same list. One anchor: the clicked block alone.
	 */
	default List<BlockPos> getBlocks(BuildParams.Options options, List<BlockPos> anchors, int axisLimit) {
		return Collections.singletonList(anchors.get(0));
	}

	/** The anchors the last {@link #findCoordinates} used, empty when it found none (then the start block is the build). */
	default List<BlockPos> getAnchors() {
		return Collections.emptyList();
	}
}
