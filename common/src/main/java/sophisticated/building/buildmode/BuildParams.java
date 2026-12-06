package sophisticated.building.buildmode;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import sophisticated.building.buildmode.buildmodes.TerrainMound;
import sophisticated.building.systems.BuildSettings;

import java.util.List;

/**
 * What the player did for one build, and nothing else: the mode with its options, the clicked positions (anchors, the
 * results of the client's ray casts), the player's facing, the clicked face, the hit position inside the clicked block
 * (relative to its corner) and the replace mode. The client fills it from its state, the server from a request; the
 * shape code reads only this, so both compute the same blocks. Limits (blocks per axis, blocks at once) are not part of
 * it: each side uses its own.
 */
public record BuildParams(BuildModeEnum mode, Options options, List<BlockPos> anchors, Direction facing, Direction face,
						  Vec3 hit, BuildSettings.ReplaceMode replaceMode) {

	public BuildParams {
		anchors = List.copyOf(anchors);
	}

	public enum CubeFill {FULL, HOLLOW, SKELETON}

	/**
	 * The mode options as plain values (the radial menu's {@link ModeOptions.ActionEnum} needs the client icons).
	 * {@code hollow} is the Fill option (Full or Hollow), {@code thickness} the line thickness in blocks (1, 3 or 5).
	 */
	public record Options(boolean hollow, CubeFill cubeFill, boolean shortEdge, int thickness, boolean circleCorner,
						  boolean terrainNoise, TerrainMound.Type terrainType, boolean capsClosed) {

		public static final Options DEFAULT = new Options(false, CubeFill.FULL, true, 1, true, true, TerrainMound.Type.MOUND, false);
	}
}
