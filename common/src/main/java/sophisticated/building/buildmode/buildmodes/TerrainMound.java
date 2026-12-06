package sophisticated.building.buildmode.buildmodes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.buildmode.BuildParams;
import sophisticated.building.buildmode.ShapeList;
import sophisticated.building.buildmode.ModeOptions;
import sophisticated.building.buildmode.ThreeClicksBuildMode;

import java.util.ArrayList;
import java.util.List;

/**
 * TerrainMound - Creates various natural-looking terrain shapes for terraforming.
 * Supports multiple terrain types: Mound, Slope, Flat, Mountain, and Wall.
 * Direction-based shapes (Slope, Wall) face from the first click towards the second click.
 * 
 * Click 1: Set the center or corner point (depends on CIRCLE_START setting)
 * Click 2: Set the radius/extent
 * Click 3: Set the maximum height
 */
public class TerrainMound extends ThreeClicksBuildMode {

	/**
	 * Generates the block positions for terrain based on the selected type.
	 */
	public static List<BlockPos> getTerrainBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2, int x3, int y3, int z3) {
		return getTerrainBlocks(axisLimit,
				options.circleCorner(),
				!options.hollow(),
				options.terrainNoise(),
				options.terrainType(), x1, y1, z1, x2, z2, y3, null);
	}

	/** Terrain shapes (a plain enum so the shape code does not need the option classes). */
	public enum Type {MOUND, SLOPE, FLAT, MOUNTAIN, WALL}

	public static Type typeOf(ModeOptions.ActionEnum option) {
		// if-chain, not a switch: a switch makes this class load ModeOptions.ActionEnum (and so the registries) with it
		if (option == ModeOptions.ActionEnum.TERRAIN_SLOPE) return Type.SLOPE;
		if (option == ModeOptions.ActionEnum.TERRAIN_FLAT) return Type.FLAT;
		if (option == ModeOptions.ActionEnum.TERRAIN_MOUNTAIN) return Type.MOUNTAIN;
		if (option == ModeOptions.ActionEnum.TERRAIN_WALL) return Type.WALL;
		return Type.MOUND;
	}

	/**
	 * Pure version (no player, no options). The result depends only on the arguments: preview and placed blocks are
	 * identical. Nothing leaves the clicked ellipse or rises above the clicked height. Slope and Wall face from the
	 * first click towards the second click (snapped to 8 directions), never the camera. A null seed derives it from
	 * the clicked position.
	 */
	public static List<BlockPos> getTerrainBlocks(int axisLimit, boolean corner, boolean filled, boolean noise,
												  Type type, int x1, int y1, int z1, int x2, int z2, int y3, Integer seedOrNull) {
		List<BlockPos> list = new ShapeList();

		double cx = x1;
		double cz = z1;
		if (corner) {
			cx = (x1 + x2) / 2.0;
			cz = (z1 + z2) / 2.0;
		}

		double rx = Math.min(Math.max(1.0, Math.abs(x2 - cx)), axisLimit) + 0.5;
		double rz = Math.min(Math.max(1.0, Math.abs(z2 - cz)), axisLimit) + 0.5;
		int height = Math.min(Math.max(1, Math.abs(y3 - y1)), axisLimit) + 1;
		int heightDir = y3 >= y1 ? 1 : -1;
		int seed = seedOrNull != null ? seedOrNull : (int) ((long) Math.floor(cx) * 31 + (long) Math.floor(cz) * 17 + y1 * 13L) & 0xFFFF;

		int minX = (int) Math.floor(cx - rx);
		int minZ = (int) Math.floor(cz - rz);
		int w = (int) Math.ceil(cx + rx) - minX + 1;
		int l = (int) Math.ceil(cz + rz) - minZ + 1;
		double[] raw = new double[w * l];
		double top = 0;

		double radius = Math.max(rx, rz);
		double lam = Math.max(5.0, radius * 0.55);
		// Facing from the first click to the second click, snapped to 8 directions
		int octant = Math.floorMod((int) Math.rint(Math.atan2(z2 - z1, x2 - x1) / (Math.PI / 4)), 8);
		if (x2 == x1 && z2 == z1) octant = 2;
		double dirX = DIR_X[octant];
		double dirZ = DIR_Z[octant];

		for (int i = 0; i < w; i++) {
			for (int j = 0; j < l; j++) {
				int x = minX + i;
				int z = minZ + j;
				double dx = (x - cx) / rx;
				double dz = (z - cz) / rz;
				double d = Math.hypot(dx, dz);
				double n = 0.0;
				if (noise) {
					n = fbm(x / lam, z / lam, seed, 3);
					double wob = fbm(x / (radius * 0.8) + 40, z / (radius * 0.8) + 40, seed + 7, 2);
					d = d / (0.80 + 0.20 * (wob * 0.5 + 0.5)); // wobbly outline, stays inside the ellipse
				}
				if (d >= 1) continue;
				double along = dx * dirX + dz * dirZ; // -1 back .. +1 front
				double edge = 1 - smoothstep(0.70, 1.0, d);
				double f;
				switch (type) {
					case MOUNTAIN: {
						double r = noise ? 1 - Math.abs(fbm(x / lam + 9, z / lam + 9, seed + 3, 3)) : 0.5;
						f = Math.pow(1 - d, 1.1) * (0.6 + 0.7 * r * r) + 0.15 * edge * (1 - d * d);
						break;
					}
					case FLAT:
						f = 1 - smoothstep(0.55 + 0.10 * n, 1.0, d);
						f += 0.10 * n * 4 * f * (1 - f);
						break;
					case SLOPE:
						f = Math.min(1, Math.max(0, 0.5 - 0.55 * along)) * edge * (1 + 0.12 * n);
						break;
					case WALL: {
						// steep face toward the front, gentle back
						double t = along + 0.10 * n;
						f = (1 - smoothstep(0.15, 0.40, t)) * (0.35 + 0.65 * smoothstep(-1.0, 0.0, t)) * edge;
						break;
					}
					case MOUND:
					default:
						f = 0.5 * (1 + Math.cos(Math.PI * d)) * (1 + 0.45 * n); // gentle foot, round top
						break;
				}
				if (f > 0) {
					raw[i * l + j] = f;
					top = Math.max(top, f);
				}
			}
		}
		if (type == Type.FLAT) top = 1.0;
		if (top <= 0) return list;

		// Blocks per column; the peak is exactly the clicked height
		int[][] cnt = new int[w + 2][l + 2]; // padded by one empty column on each side
		for (int i = 0; i < w; i++) {
			for (int j = 0; j < l; j++) {
				if (raw[i * l + j] > 0) cnt[i + 1][j + 1] = (int) Math.min(height, Math.rint(raw[i * l + j] / top * height));
			}
		}
		// Despike: no 1-wide pillar or pit that differs by more than 1 from all four neighbours
		for (int pass = 0; pass < 2; pass++) {
			for (int i = 1; i <= w; i++) {
				for (int j = 1; j <= l; j++) {
					int c = cnt[i][j];
					if (c < 1) continue;
					int hi = Math.max(Math.max(cnt[i + 1][j], cnt[i - 1][j]), Math.max(cnt[i][j + 1], cnt[i][j - 1]));
					int lo = Math.min(Math.min(cnt[i + 1][j], cnt[i - 1][j]), Math.min(cnt[i][j + 1], cnt[i][j - 1]));
					if (c > hi + 1) cnt[i][j] = hi + 1;
					else if (c < lo - 1) cnt[i][j] = lo - 1;
				}
			}
		}

		for (int i = 1; i <= w; i++) {
			for (int j = 1; j <= l; j++) {
				int c = cnt[i][j];
				if (c < 1) continue;
				int from = 0;
				if (!filled) {
					// Surface: a skin from the lowest neighbour up, closes every step, no floating blocks
					int lo = Math.min(Math.min(cnt[i + 1][j], cnt[i - 1][j]), Math.min(cnt[i][j + 1], cnt[i][j - 1]));
					from = Math.min(c - 1, lo);
				}
				for (int k = from; k < c; k++) {
					list.add(new BlockPos(minX + i - 1, y1 + k * heightDir, minZ + j - 1));
				}
			}
		}
		return list;
	}

	// Facing table for the 8 directions (x, z); index 2 = +z
	private static final double S = Math.sqrt(0.5);
	private static final double[] DIR_X = {1, S, 0, -S, -1, -S, 0, S};
	private static final double[] DIR_Z = {0, S, 1, S, 0, -S, -1, -S};

	private static double smoothstep(double a, double b, double v) {
		double t = Math.min(1, Math.max(0, (v - a) / (b - a)));
		return t * t * (3 - 2 * t);
	}

	/** Hash of an integer lattice point, in [0, 1]. */
	private static double lattice(int ix, int iz, int seed) {
		int n = ix * 374761393 + iz * 668265263 + seed * 1442695041;
		n = (n ^ (n >>> 13)) * 1274126177;
		return ((n ^ (n >>> 16)) & 0xFFFF) / 65535.0;
	}

	/** Smooth value noise in [-1, 1]. */
	private static double valueNoise(double x, double z, int seed) {
		int ix = (int) Math.floor(x);
		int iz = (int) Math.floor(z);
		double fx = x - ix;
		double fz = z - iz;
		double ux = fx * fx * (3 - 2 * fx);
		double uz = fz * fz * (3 - 2 * fz);
		double a = lattice(ix, iz, seed);
		double b = lattice(ix + 1, iz, seed);
		double c = lattice(ix, iz + 1, seed);
		double d = lattice(ix + 1, iz + 1, seed);
		return ((a + (b - a) * ux) * (1 - uz) + (c + (d - c) * ux) * uz) * 2 - 1;
	}

	private static double fbm(double x, double z, int seed, int octaves) {
		double v = 0;
		double amp = 1;
		double total = 0;
		for (int o = 0; o < octaves; o++) {
			v += amp * valueNoise(x, z, seed + o * 101);
			total += amp;
			amp *= 0.5;
			x *= 2;
			z *= 2;
		}
		return v / total;
	}

	@Override
	protected BlockPos findSecondPos(Player player, BlockPos firstPos, boolean skipRaytrace) {
		// Second click defines the radius on the floor plane
		return Floor.findFloor(player, firstPos, skipRaytrace);
	}

	@Override
	protected BlockPos findThirdPos(Player player, BlockPos firstPos, BlockPos secondPos, boolean skipRaytrace) {
		// Third click defines the height
		return findHeight(player, secondPos, skipRaytrace);
	}

	@Override
	protected List<BlockPos> getIntermediateBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2) {
		// Show a circle preview while dragging for radius (uses same CIRCLE_START logic)
		return Circle.getCircleBlocks(options.circleCorner(), false, x1, y1, z1, x2, y2, z2);
	}

	@Override
	protected List<BlockPos> getFinalBlocks(BuildParams.Options options, int axisLimit, int x1, int y1, int z1, int x2, int y2, int z2, int x3, int y3, int z3) {
		return getTerrainBlocks(options, axisLimit, x1, y1, z1, x2, y2, z2, x3, y3, z3);
	}
}
