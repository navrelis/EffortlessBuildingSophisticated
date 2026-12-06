package sophisticated.building;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import sophisticated.building.buildmode.buildmodes.TerrainMound;
import sophisticated.building.buildmode.buildmodes.TerrainMound.Type;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TerrainMoundTest {

	private static final int SEED = 384;

	private static List<BlockPos> terrain(int x1, int y1, int z1, int x2, int z2, int y3, Type type, boolean noise, boolean filled) {
		return TerrainMound.getTerrainBlocks(1000, true, filled, noise, type, x1, y1, z1, x2, z2, y3, SEED);
	}

	/** Block counts of the Python prototype (docs/comparison/harness/proto.py, seed 384): filled, hollow. */
	@ParameterizedTest
	@CsvSource({
				"0,0,0,16,16,8,MOUND,true,501,184",
				"0,0,0,16,16,8,MOUND,false,617,213",
				"0,0,0,16,16,8,SLOPE,true,664,251",
				"0,0,0,16,16,8,SLOPE,false,857,297",
				"0,0,0,16,16,8,FLAT,true,1002,327",
				"0,0,0,16,16,8,FLAT,false,1237,381",
				"0,0,0,16,16,8,MOUNTAIN,true,557,197",
				"0,0,0,16,16,8,MOUNTAIN,false,677,205",
				"0,0,0,16,16,8,WALL,true,773,275",
				"0,0,0,16,16,8,WALL,false,881,295",
				"16,0,16,0,0,8,MOUND,true,501,184",
				"16,0,16,0,0,8,MOUND,false,617,213",
				"16,0,16,0,0,8,SLOPE,true,721,261",
				"16,0,16,0,0,8,SLOPE,false,857,297",
				"16,0,16,0,0,8,FLAT,true,1002,327",
				"16,0,16,0,0,8,FLAT,false,1237,381",
				"16,0,16,0,0,8,MOUNTAIN,true,557,197",
				"16,0,16,0,0,8,MOUNTAIN,false,677,205",
				"16,0,16,0,0,8,WALL,true,755,270",
				"16,0,16,0,0,8,WALL,false,881,295",
				"-10,5,-7,14,17,25,MOUND,true,2424,622",
				"-10,5,-7,14,17,25,MOUND,false,3057,689",
				"-10,5,-7,14,17,25,SLOPE,true,3473,810",
				"-10,5,-7,14,17,25,SLOPE,false,4315,922",
				"-10,5,-7,14,17,25,FLAT,true,4985,1077",
				"-10,5,-7,14,17,25,FLAT,false,6293,1237",
				"-10,5,-7,14,17,25,MOUNTAIN,true,2261,604",
				"-10,5,-7,14,17,25,MOUNTAIN,false,3388,693",
				"-10,5,-7,14,17,25,WALL,true,3745,918",
				"-10,5,-7,14,17,25,WALL,false,4428,965"
	})
	void countsMatchThePrototype(int x1, int y1, int z1, int x2, int z2, int y3, Type type, boolean noise, int filled, int hollow) {
		assertEquals(filled, terrain(x1, y1, z1, x2, z2, y3, type, noise, true).size());
		assertEquals(hollow, terrain(x1, y1, z1, x2, z2, y3, type, noise, false).size());
	}

	@Test
	void neverExceedsClickedHeightAndPeaksAtIt() {
		for (Type type : types()) {
			for (boolean noise : new boolean[]{true, false}) {
				for (int h : new int[]{3, 8, 30}) {
					List<BlockPos> blocks = terrain(0, 64, 0, 40, 40, 64 + h, type, noise, true);
					int max = blocks.stream().mapToInt(BlockPos::getY).max().getAsInt();
					int min = blocks.stream().mapToInt(BlockPos::getY).min().getAsInt();
					assertEquals(64 + h, max, type + " noise=" + noise + " h=" + h);
					assertEquals(64, min);
				}
			}
		}
	}

	@Test
	void buildsDownwardWhenThirdClickIsBelowTheBase() {
		List<BlockPos> blocks = terrain(0, 64, 0, 20, 20, 58, Type.MOUND, true, true);
		assertEquals(64, blocks.stream().mapToInt(BlockPos::getY).max().getAsInt());
		assertEquals(58, blocks.stream().mapToInt(BlockPos::getY).min().getAsInt());
	}

	@Test
	void staysInsideTheClickedEllipse() {
		for (Type type : types()) {
			for (BlockPos p : terrain(0, 0, 0, 30, 18, 12, type, true, true)) {
				double dx = (p.getX() - 15.0) / 15.5;
				double dz = (p.getZ() - 9.0) / 9.5;
				assertTrue(dx * dx + dz * dz < 1.0 + 1e-9, type + " " + p);
			}
		}
	}

	@Test
	void deterministic() {
		for (Type type : types()) {
			assertEquals(TerrainMound.getTerrainBlocks(1000, true, true, true, type, 3, 70, -5, 25, 19, 80, null),
					TerrainMound.getTerrainBlocks(1000, true, true, true, type, 3, 70, -5, 25, 19, 80, null));
		}
	}

	@Test
	void slopeAndWallFollowTheClicksNotTheCamera() {
		// Clicking towards +x: the slope is high on the first click side (low x), low on the far side
		List<BlockPos> blocks = terrain(0, 0, 0, 20, 0, 10, Type.SLOPE, false, true);
		int west = blocks.stream().filter(p -> p.getX() <= 6).mapToInt(BlockPos::getY).max().getAsInt();
		int east = blocks.stream().filter(p -> p.getX() >= 14).mapToInt(BlockPos::getY).max().getAsInt();
		assertTrue(west > east, "west " + west + " east " + east);
	}

	@Test
	void noPillarsOrPitsOnNoisyTerrain() {
		for (Type type : types()) {
			Set<BlockPos> s = new HashSet<>(terrain(0, 0, 0, 40, 40, 30, type, true, true));
			for (BlockPos p : s) {
				if (!s.contains(p.above())) { // column top
					int top = p.getY();
					int hi = Math.max(Math.max(topOf(s, p.getX() + 1, p.getZ()), topOf(s, p.getX() - 1, p.getZ())),
							Math.max(topOf(s, p.getX(), p.getZ() + 1), topOf(s, p.getX(), p.getZ() - 1)));
					assertTrue(top <= hi + 1, type + " pillar at " + p);
				}
			}
		}
	}

	private static int topOf(Set<BlockPos> s, int x, int z) {
		for (int y = 40; y >= -1; y--) if (s.contains(new BlockPos(x, y, z))) return y;
		return -1;
	}

	/** Hollow terrain is a closed skin: nothing of the filled terrain is reachable from outside (ground is solid). */
	@Test
	void hollowIsClosed() {
		for (Type type : types()) {
			for (boolean noise : new boolean[]{true, false}) {
				List<BlockPos> full = terrain(0, 0, 0, 24, 20, 14, type, noise, true);
				List<BlockPos> hollow = terrain(0, 0, 0, 24, 20, 14, type, noise, false);
				assertEquals(0, ShapeTestSupport.leaks(full, hollow, true), type + " noise=" + noise);
			}
		}
	}

	private static Type[] types() {
		return new Type[]{Type.MOUND, Type.SLOPE, Type.FLAT,
				Type.MOUNTAIN, Type.WALL};
	}
}
