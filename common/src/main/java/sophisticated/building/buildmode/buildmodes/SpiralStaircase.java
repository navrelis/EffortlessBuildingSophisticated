package sophisticated.building.buildmode.buildmodes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.buildmode.BuildParams;
import sophisticated.building.buildmode.ShapeList;
import sophisticated.building.buildmode.ShapeMath;
import sophisticated.building.buildmode.ThreeClicksBuildMode;

import java.util.List;

/**
 * Spiral staircase: one tread per layer, turning counter-clockwise around the centre, with a full turn every N treads
 * (about two blocks of arc at the outer edge, at least 8 so there is always headroom). A tread is the wedge of its
 * angle (every column whose centre lies in it) plus the columns its centre line crosses from the centre to the rim,
 * so it reaches the centre at every size, also where the wedge is narrower than a block. Filled adds a central
 * pillar, hollow leaves the centre open. Clicks: centre or corner, radius, height.
 */
public class SpiralStaircase extends ThreeClicksBuildMode {

	@Override
	protected boolean scansVolume() {
		return false;
	}

	public static List<BlockPos> getSpiralBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2, int x3, int y3, int z3) {
		return getSpiralBlocks(options.circleCorner(),
				!options.hollow(), x1, y1, z1, x2, z2, y3);
	}

	/** Steps per turn for the given footprint radii. */
	public static int stepsPerTurn(double ox, double oz) {
		return Math.max(8, (int) Math.round(Math.PI * Math.max(ox, oz)));
	}

	/** Pure version (no options). */
	public static List<BlockPos> getSpiralBlocks(boolean corner, boolean filled, int x1, int y1, int z1, int x2, int z2, int y3) {
		List<BlockPos> list = new ShapeList();
		double cx = corner ? (x1 + x2) / 2.0 : x1;
		double cz = corner ? (z1 + z2) / 2.0 : z1;
		double ox = Math.abs(x2 - cx);
		double oz = Math.abs(z2 - cz);
		double rx = ox + 0.4;
		double rz = oz + 0.4;
		int height = Math.abs(y3 - y1) + 1;
		int dir = y3 >= y1 ? 1 : -1;
		int turn = stepsPerTurn(ox, oz);
		double perTread = 2 * Math.PI / turn;
		// up to 3 blocks wide the footprint is the whole square: a round one has no ring to walk on around the centre
		boolean square = Math.max(ox, oz) < 2;

		for (int x = (int) Math.floor(cx - ox); x <= (int) Math.ceil(cx + ox); x++) {
			for (int z = (int) Math.floor(cz - oz); z <= (int) Math.ceil(cz + oz); z++) {
				double a = (x - cx) / rx;
				double b = (z - cz) / rz;
				if (!square && a * a + b * b >= 1) continue;
				boolean centre = Math.hypot(x - cx, z - cz) <= 0.75;
				if (centre && (filled || Math.max(ox, oz) >= 1)) {
					// central pillar, or the open centre of a hollow staircase
					for (int k = 0; filled && k < height; k++) list.add(new BlockPos(x, y1 + k * dir, z));
					continue;
				}
				double angle = Math.atan2(b, a);
				if (angle < 0) angle += 2 * Math.PI;
				// tread s is the wedge around the angle s * perTread; this column lies in the wedge of tread own
				int own = (int) Math.floor(angle / perTread + 0.5);
				// where a tread is under 1.5 blocks wide, also the treads whose centre line crosses this column: the
				// angles between its four corners (a line through a corner counts for the column on one side only)
				int first = own, last = own;
				if (!centre && !square && Math.hypot(x - cx, z - cz) * perTread < 1.5) {
					double lo = 0, hi = 0;
					for (int i = 0; i < 4; i++) {
						double d = Math.atan2((z - cz + (i < 2 ? -0.5 : 0.5)) / rz, (x - cx + (i % 2 == 0 ? -0.5 : 0.5)) / rx) - angle;
						d -= 2 * Math.PI * Math.round(d / (2 * Math.PI));
						lo = Math.min(lo, d);
						hi = Math.max(hi, d);
					}
					first = Math.min(own, (int) Math.ceil((angle + lo) / perTread + 1e-9));
					last = Math.max(own, (int) Math.floor((angle + hi) / perTread + 1e-9));
				}
				for (int s = first; s <= last; s++) {
					for (int k = Math.floorMod(s, turn); k < height; k += turn) list.add(new BlockPos(x, y1 + k * dir, z));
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
		return Circle.getCircleBlocks(options.circleCorner(), false, x1, y1, z1, x2, y2, z2);
	}

	@Override
	protected List<BlockPos> getFinalBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2, int x3, int y3, int z3) {
		return getSpiralBlocks(options, axisLimit, x1, y1, z1, x2, y2, z2, x3, y3, z3);
	}
}
