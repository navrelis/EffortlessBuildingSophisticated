package sophisticated.building.buildmode;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import sophisticated.building.buildmode.buildmodes.TerrainMound;
import sophisticated.building.systems.BuildSettings;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * What the player did for one build, and nothing else: the mode with its options, the clicked positions (anchors, the
 * results of the client's ray casts), the player's facing, the clicked face, the hit position inside the clicked block
 * (relative to its corner) and the replace mode. The client fills it from its state, the server from a request; the
 * shape code reads only this, so both compute the same blocks. Limits (blocks per axis, blocks at once) are not part of
 * it: each side uses its own.
 */
public final class BuildParams {

	private final BuildModeEnum mode;
	private final Options options;
	private final List<BlockPos> anchors;
	private final Direction facing;
	private final Direction face;
	private final Vec3 hit;
	private final BuildSettings.ReplaceMode replaceMode;

	public BuildParams(BuildModeEnum mode, Options options, List<BlockPos> anchors, Direction facing, Direction face,
					   Vec3 hit, BuildSettings.ReplaceMode replaceMode) {
		this.mode = mode;
		this.options = options;
		this.anchors = Collections.unmodifiableList(new ArrayList<>(anchors));
		this.facing = facing;
		this.face = face;
		this.hit = hit;
		this.replaceMode = replaceMode;
	}

	public BuildModeEnum mode() { return mode; }

	public Options options() { return options; }

	public List<BlockPos> anchors() { return anchors; }

	public Direction facing() { return facing; }

	public Direction face() { return face; }

	public Vec3 hit() { return hit; }

	public BuildSettings.ReplaceMode replaceMode() { return replaceMode; }

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (!(o instanceof BuildParams)) return false;
		BuildParams p = (BuildParams) o;
		return mode == p.mode && Objects.equals(options, p.options) && anchors.equals(p.anchors) && facing == p.facing
				&& face == p.face && Objects.equals(hit, p.hit) && replaceMode == p.replaceMode;
	}

	@Override
	public int hashCode() {
		return Objects.hash(mode, options, anchors, facing, face, hit, replaceMode);
	}

	@Override
	public String toString() {
		return "BuildParams[mode=" + mode + ", options=" + options + ", anchors=" + anchors + ", facing=" + facing + ", face=" + face
				+ ", hit=" + hit + ", replaceMode=" + replaceMode + "]";
	}

	public enum CubeFill {FULL, HOLLOW, SKELETON}

	/**
	 * The mode options as plain values (the radial menu's {@link ModeOptions.ActionEnum} needs the client icons).
	 * {@code hollow} is the Fill option (Full or Hollow), {@code thickness} the line thickness in blocks (1, 3 or 5).
	 */
	public static final class Options {

		private final boolean hollow;
		private final CubeFill cubeFill;
		private final boolean shortEdge;
		private final int thickness;
		private final boolean circleCorner;
		private final boolean terrainNoise;
		private final TerrainMound.Type terrainType;
		private final boolean capsClosed;

		public Options(boolean hollow, CubeFill cubeFill, boolean shortEdge, int thickness, boolean circleCorner,
					   boolean terrainNoise, TerrainMound.Type terrainType, boolean capsClosed) {
			this.hollow = hollow;
			this.cubeFill = cubeFill;
			this.shortEdge = shortEdge;
			this.thickness = thickness;
			this.circleCorner = circleCorner;
			this.terrainNoise = terrainNoise;
			this.terrainType = terrainType;
			this.capsClosed = capsClosed;
		}

		public boolean hollow() { return hollow; }

		public CubeFill cubeFill() { return cubeFill; }

		public boolean shortEdge() { return shortEdge; }

		public int thickness() { return thickness; }

		public boolean circleCorner() { return circleCorner; }

		public boolean terrainNoise() { return terrainNoise; }

		public TerrainMound.Type terrainType() { return terrainType; }

		public boolean capsClosed() { return capsClosed; }

		@Override
		public boolean equals(Object o) {
			if (this == o) return true;
			if (!(o instanceof Options)) return false;
			Options p = (Options) o;
			return hollow == p.hollow && cubeFill == p.cubeFill && shortEdge == p.shortEdge && thickness == p.thickness
					&& circleCorner == p.circleCorner && terrainNoise == p.terrainNoise && terrainType == p.terrainType
					&& capsClosed == p.capsClosed;
		}

		@Override
		public int hashCode() {
			return Objects.hash(hollow, cubeFill, shortEdge, thickness, circleCorner, terrainNoise, terrainType, capsClosed);
		}

		@Override
		public String toString() {
			return "Options[hollow=" + hollow + ", cubeFill=" + cubeFill + ", shortEdge=" + shortEdge + ", thickness=" + thickness
					+ ", circleCorner=" + circleCorner + ", terrainNoise=" + terrainNoise + ", terrainType=" + terrainType
					+ ", capsClosed=" + capsClosed + "]";
		}


		public static final Options DEFAULT = new Options(false, CubeFill.FULL, true, 1, true, true, TerrainMound.Type.MOUND, false);
	}
}
