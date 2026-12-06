package sophisticated.building;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.junit.jupiter.api.Test;
import sophisticated.building.buildmode.BaseBuildMode;
import sophisticated.building.buildmode.BuildParams;
import sophisticated.building.buildmode.BuildParams.CubeFill;
import sophisticated.building.buildmode.IBuildMode;
import sophisticated.building.buildmode.buildmodes.Arch;
import sophisticated.building.buildmode.buildmodes.Circle;
import sophisticated.building.buildmode.buildmodes.Cone;
import sophisticated.building.buildmode.buildmodes.Cube;
import sophisticated.building.buildmode.buildmodes.Cylinder;
import sophisticated.building.buildmode.buildmodes.DiagonalLine;
import sophisticated.building.buildmode.buildmodes.DiagonalWall;
import sophisticated.building.buildmode.buildmodes.Dome;
import sophisticated.building.buildmode.buildmodes.Floor;
import sophisticated.building.buildmode.buildmodes.Line;
import sophisticated.building.buildmode.buildmodes.Pyramid;
import sophisticated.building.buildmode.buildmodes.SlopeFloor;
import sophisticated.building.buildmode.buildmodes.Sphere;
import sophisticated.building.buildmode.buildmodes.SpiralStaircase;
import sophisticated.building.buildmode.buildmodes.Stairs;
import sophisticated.building.buildmode.buildmodes.TerrainMound;
import sophisticated.building.buildmode.buildmodes.Torus;
import sophisticated.building.buildmode.buildmodes.Wall;

import java.util.Collections;
import java.util.Arrays;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The block set of every build mode: exact positions for small cases, and the rules that hold for all sizes. */
class BuildModeShapesTest {

	private static final BlockPos O = BlockPos.ZERO;

	private static BuildParams.Options options(boolean hollow, boolean corner) {
		return new BuildParams.Options(hollow, CubeFill.FULL, true, 1, corner, false, TerrainMound.Type.MOUND, false);
	}

	private static BuildParams.Options cube(CubeFill fill) {
		return new BuildParams.Options(false, fill, true, 1, true, false, TerrainMound.Type.MOUND, false);
	}

	private static Set<BlockPos> set(Collection<BlockPos> list) {
		return new HashSet<>(list);
	}

	private static Set<BlockPos> set(int... xyz) {
		Set<BlockPos> set = new HashSet<>();
		for (int i = 0; i < xyz.length; i += 3) set.add(new BlockPos(xyz[i], xyz[i + 1], xyz[i + 2]));
		return set;
	}

	private static Set<BlockPos> box(int x1, int y1, int z1, int x2, int y2, int z2) {
		Set<BlockPos> set = new HashSet<>();
		for (int x = x1; x <= x2; x++) for (int y = y1; y <= y2; y++) for (int z = z1; z <= z2; z++) set.add(new BlockPos(x, y, z));
		return set;
	}

	private static Set<BlockPos> moved(Collection<BlockPos> list, int sx, int sy, int sz, int dx, int dy, int dz) {
		Set<BlockPos> set = new HashSet<>();
		for (BlockPos p : list) set.add(new BlockPos(p.getX() * sx + dx, p.getY() * sy + dy, p.getZ() * sz + dz));
		return set;
	}

	private static Set<BlockPos> layerAt(Collection<BlockPos> blocks, int y) {
		Set<BlockPos> layer = new HashSet<>();
		for (BlockPos p : blocks) if (p.getY() == y) layer.add(p);
		return layer;
	}

	private static Map<String, IBuildMode> modes() {
		Map<String, IBuildMode> modes = new LinkedHashMap<>();
		for (IBuildMode mode : new IBuildMode[]{new Line(), new Wall(), new Floor(), new Cube(), new DiagonalLine(), new DiagonalWall(),
				new SlopeFloor(), new Stairs(), new SpiralStaircase(), new Circle(), new Cylinder(), new Dome(), new Torus(), new Sphere(),
				new Arch(), new Pyramid(), new Cone(), new TerrainMound()}) {
			modes.put(mode.getClass().getSimpleName(), mode);
		}
		return modes;
	}

	private static boolean round(IBuildMode mode) {
		return mode instanceof SpiralStaircase || mode instanceof Circle || mode instanceof Cylinder || mode instanceof Dome
				|| mode instanceof Torus || mode instanceof Sphere || mode instanceof Cone || mode instanceof TerrainMound;
	}

	// ---- Rules for every mode ----

	@Test
	void everyModeBuildsTheClickedBlockForOneClickAndForEqualClicks() {
		BlockPos click = new BlockPos(7, -3, -9);
		modes().forEach((name, mode) -> {
			for (boolean hollow : new boolean[]{false, true}) {
				for (boolean corner : new boolean[]{true, false}) {
					String what = name + " hollow=" + hollow + " corner=" + corner;
					assertEquals(Collections.singleton(click), set(mode.getBlocks(options(hollow, corner), Arrays.asList(click), 100)), what);
					if (mode instanceof TerrainMound) continue; // a mound is at least 3 wide and 2 high
					assertEquals(Collections.singleton(click), set(mode.getBlocks(options(hollow, corner), Arrays.asList(click, click), 100)), what);
					assertEquals(Collections.singleton(click), set(mode.getBlocks(options(hollow, corner), Arrays.asList(click, click, click), 100)), what);
				}
			}
		});
	}

	@Test
	void everyModeIsTheSameShapeAnywhereInTheWorldAndUpsideDown() {
		List<BlockPos> clicks = Arrays.asList(O, new BlockPos(5, 0, 3), new BlockPos(5, 4, 3));
		List<BlockPos> far = Arrays.asList(new BlockPos(-3000, -60, 2000), new BlockPos(-2995, -60, 2003), new BlockPos(-2995, -56, 2003));
		List<BlockPos> down = Arrays.asList(O, new BlockPos(5, 0, 3), new BlockPos(5, -4, 3));
		List<BlockPos> west = Arrays.asList(O, new BlockPos(-5, 0, 3), new BlockPos(-5, 4, 3));
		modes().forEach((name, mode) -> {
			for (boolean hollow : new boolean[]{false, true}) {
				for (boolean corner : new boolean[]{true, false}) {
					String what = name + " hollow=" + hollow + " corner=" + corner;
					Set<BlockPos> here = set(mode.getBlocks(options(hollow, corner), clicks, 100));
					assertFalse(here.isEmpty(), what);
					assertEquals(moved(here, 1, 1, 1, -3000, -60, 2000), set(mode.getBlocks(options(hollow, corner), far, 100)), what + " moved");
					assertEquals(moved(here, 1, -1, 1, 0, 0, 0), set(mode.getBlocks(options(hollow, corner), down, 100)), what + " downward");
					// A spiral always turns the same way, and a diagonal rounds half blocks to one side
					if (mode instanceof SpiralStaircase || mode instanceof DiagonalWall || mode instanceof DiagonalLine) continue;
					assertEquals(moved(here, -1, 1, 1, 0, 0, 0), set(mode.getBlocks(options(hollow, corner), west, 100)), what + " to the west");
				}
			}
		});
	}

	@Test
	void everyModeStaysInsideTheBlocksPerAxis() {
		List<BlockPos> clicks = Arrays.asList(O, new BlockPos(40, 0, -40), new BlockPos(40, 40, -40));
		modes().forEach((name, mode) -> {
			for (boolean corner : new boolean[]{true, false}) {
				// From the centre a round shape reaches as far back as forward
				int back = !corner && round(mode) ? 7 : 0;
				for (BlockPos p : mode.getBlocks(options(false, corner), clicks, 8)) {
					String what = name + " corner=" + corner + " " + p;
					assertTrue(p.getX() >= -back && p.getX() <= 7, what);
					assertTrue(p.getY() >= -back && p.getY() <= 7, what);
					assertTrue(p.getZ() >= -7 && p.getZ() <= back, what);
				}
			}
		});
		assertEquals(new BlockPos(7, 7, -7), BaseBuildMode.limitToAxis(O, new BlockPos(40, 40, -40), 8));
		assertEquals(new BlockPos(3, -7, 0), BaseBuildMode.limitToAxis(O, new BlockPos(3, -8, 0), 8));
	}

	// ---- Basic ----

	@Test
	void line() {
		assertEquals(box(0, 0, 0, 3, 0, 0), set(Line.getLineBlocks(0, 0, 0, 3, 0, 0, 1)));
		assertEquals(box(-3, 0, 0, 0, 0, 0), set(Line.getLineBlocks(0, 0, 0, -3, 0, 0, 1)));
		assertEquals(box(0, -2, 0, 0, 0, 0), set(Line.getLineBlocks(0, 0, 0, 0, -2, 0, 1)));
		assertEquals(box(0, 0, 0, 0, 0, 5), set(Line.getLineBlocks(0, 0, 0, 0, 0, 5, 1)));
		assertEquals(box(0, -1, -1, 3, 1, 1), set(Line.getLineBlocks(0, 0, 0, 3, 0, 0, 3)));
		assertEquals(box(-2, 0, -2, 2, 3, 2), set(Line.getLineBlocks(0, 0, 0, 0, 3, 0, 5)));
		assertEquals(4, Line.getLineBlocks(0, 0, 0, 3, 0, 0, 1).size()); // no duplicates
		assertEquals(box(0, 0, 0, 2, 0, 0), set(new Line().getBlocks(options(false, true), Arrays.asList(O, new BlockPos(10, 0, 0)), 3)));
	}

	@Test
	void wall() {
		assertEquals(box(0, 0, 0, 0, 2, 3), set(Wall.getWallBlocks(options(false, true), 100, 0, 0, 0, 0, 2, 3)));
		assertEquals(box(-3, -2, 0, 0, 0, 0), set(Wall.getWallBlocks(options(false, true), 100, 0, 0, 0, -3, -2, 0)));
		Set<BlockPos> frame = box(0, 0, 0, 0, 3, 4);
		frame.removeAll(box(0, 1, 1, 0, 2, 3));
		assertEquals(frame, set(Wall.getWallBlocks(options(true, true), 100, 0, 0, 0, 0, 3, 4)));
		assertEquals(moved(frame, 1, -1, -1, 0, 0, 0), set(Wall.getWallBlocks(options(true, true), 100, 0, 0, 0, 0, -3, -4)));
		Set<BlockPos> frameZ = box(0, 0, 5, 4, 3, 5);
		frameZ.removeAll(box(1, 1, 5, 3, 2, 5));
		assertEquals(frameZ, set(Wall.getWallBlocks(options(true, true), 100, 0, 0, 5, 4, 3, 5)));
		// one block high or wide: a line, hollow or not
		assertEquals(box(0, 0, 0, 0, 0, 4), set(Wall.getWallBlocks(options(true, true), 100, 0, 0, 0, 0, 0, 4)));
		assertEquals(box(0, 0, 0, 0, 4, 0), set(Wall.getWallBlocks(options(true, true), 100, 0, 0, 0, 0, 4, 0)));
	}

	@Test
	void floor() {
		assertEquals(box(0, 5, 0, 2, 5, 3), set(Floor.getFloorBlocks(options(false, true), 100, 0, 5, 0, 2, 5, 3)));
		assertEquals(box(-2, 5, -3, 0, 5, 0), set(Floor.getFloorBlocks(options(false, true), 100, 0, 5, 0, -2, 5, -3)));
		assertEquals(12, Floor.getFloorBlocks(options(false, true), 100, 0, 5, 0, 2, 5, 3).size());
		Set<BlockPos> frame = box(0, 5, 0, 3, 5, 4);
		frame.removeAll(box(1, 5, 1, 2, 5, 3));
		assertEquals(frame, set(Floor.getFloorBlocks(options(true, true), 100, 0, 5, 0, 3, 5, 4)));
		assertEquals(frame, set(Floor.getFloorBlocks(options(true, true), 100, 3, 5, 4, 0, 5, 0)));
	}

	@Test
	void cube() {
		assertEquals(box(0, 0, 0, 2, 2, 2), set(Cube.getCubeBlocks(cube(CubeFill.FULL), 100, 0, 0, 0, 2, 2, 2)));
		assertEquals(27, Cube.getCubeBlocks(cube(CubeFill.FULL), 100, 0, 0, 0, 2, 2, 2).size());
		assertEquals(box(-2, -3, -1, 0, 0, 0), set(Cube.getCubeBlocks(cube(CubeFill.FULL), 100, 0, 0, 0, -2, -3, -1)));
		Set<BlockPos> shell = box(0, 0, 0, 4, 3, 2);
		shell.removeAll(box(1, 1, 1, 3, 2, 1));
		assertEquals(shell, set(Cube.getCubeBlocks(cube(CubeFill.HOLLOW), 100, 0, 0, 0, 4, 3, 2)));
		assertEquals(moved(shell, -1, -1, -1, 0, 0, 0), set(Cube.getCubeBlocks(cube(CubeFill.HOLLOW), 100, 0, 0, 0, -4, -3, -2)));
		// skeleton: the 12 edges of a 4x4x4 box
		Set<BlockPos> edges = new HashSet<>();
		for (BlockPos p : box(0, 0, 0, 3, 3, 3)) {
			int onFace = (p.getX() % 3 == 0 ? 1 : 0) + (p.getY() % 3 == 0 ? 1 : 0) + (p.getZ() % 3 == 0 ? 1 : 0);
			if (onFace >= 2) edges.add(p);
		}
		assertEquals(32, edges.size());
		assertEquals(edges, set(Cube.getCubeBlocks(cube(CubeFill.SKELETON), 100, 0, 0, 0, 3, 3, 3)));
		// after the second click: the floor, an outline for the skeleton
		assertEquals(box(0, 0, 0, 3, 0, 3), set(new Cube().getBlocks(cube(CubeFill.HOLLOW), Arrays.asList(O, new BlockPos(3, 0, 3)), 100)));
		assertEquals(12, set(new Cube().getBlocks(cube(CubeFill.SKELETON), Arrays.asList(O, new BlockPos(3, 0, 3)), 100)).size());
	}

	// ---- Diagonal ----

	@Test
	void diagonalLine() {
		assertEquals(Arrays.asList(O, new BlockPos(1, 1, 1), new BlockPos(2, 2, 2), new BlockPos(3, 3, 3)), DiagonalLine.getDiagonalLineBlocks(0, 0, 0, 3, 3, 3, 10, 1));
		assertEquals(box(0, 0, 0, 0, 0, 4), set(DiagonalLine.getDiagonalLineBlocks(0, 0, 0, 0, 0, 4, 10, 1)));
		for (int a = -6; a <= 6; a++) {
			for (int b = -6; b <= 6; b++) {
				for (int c = -6; c <= 6; c++) {
					for (float samples : new float[]{1, 10}) {
						List<BlockPos> line = DiagonalLine.getDiagonalLineBlocks(0, 0, 0, a, b, c, samples, 1);
						String what = a + " " + b + " " + c + " x" + samples;
						assertEquals(O, line.get(0), what);
						assertEquals(new BlockPos(a, b, c), line.get(line.size() - 1), what);
						assertEquals(line.size(), set(line).size(), what);
						for (int i = 1; i < line.size(); i++) { // no gap: every block touches the one before
							BlockPos d = line.get(i).subtract(line.get(i - 1));
							assertTrue(Math.abs(d.getX()) <= 1 && Math.abs(d.getY()) <= 1 && Math.abs(d.getZ()) <= 1, what);
						}
					}
				}
			}
		}
		Set<BlockPos> thick = new HashSet<>();
		for (BlockPos p : DiagonalLine.getDiagonalLineBlocks(0, 0, 0, 4, 2, -3, 10, 1)) thick.addAll(moved(box(-1, -1, -1, 1, 1, 1), 1, 1, 1, p.getX(), p.getY(), p.getZ()));
		assertEquals(thick, set(DiagonalLine.getDiagonalLineBlocks(0, 0, 0, 4, 2, -3, 10, 3)));
	}

	@Test
	void diagonalWall() {
		Set<BlockPos> full = set(DiagonalWall.getDiagonalWallBlocks(0, 0, 0, 3, 0, 3, 3, 2, 3, false));
		assertEquals(set(0, 0, 0, 1, 0, 1, 2, 0, 2, 3, 0, 3, 0, 1, 0, 1, 1, 1, 2, 1, 2, 3, 1, 3, 0, 2, 0, 1, 2, 1, 2, 2, 2, 3, 2, 3), full);
		assertEquals(set(0, 0, 0, 1, 0, 1, 2, 0, 2, 3, 0, 3, 0, 1, 0, 3, 1, 3, 0, 2, 0, 1, 2, 1, 2, 2, 2, 3, 2, 3),
				set(DiagonalWall.getDiagonalWallBlocks(0, 0, 0, 3, 0, 3, 3, 2, 3, true)));
		assertEquals(moved(full, 1, -1, 1, 0, 0, 0), set(DiagonalWall.getDiagonalWallBlocks(0, 0, 0, 3, 0, 3, 3, -2, 3, false)));
		for (int a = -9; a <= 9; a++) { // the wall always reaches the second click
			for (int c = -9; c <= 9; c++) {
				Set<BlockPos> wall = set(DiagonalWall.getDiagonalWallBlocks(0, 0, 0, a, 0, c, a, 3, c, true));
				for (int y = 0; y <= 3; y++) {
					assertTrue(wall.contains(new BlockPos(0, y, 0)), a + " " + c);
					assertTrue(wall.contains(new BlockPos(a, y, c)), a + " " + c);
				}
			}
		}
	}

	@Test
	void slopeFloor() {
		// short edge raised: up along x, 2 wide
		assertEquals(set(0, 0, 0, 1, 1, 0, 2, 2, 0, 0, 0, 1, 1, 1, 1, 2, 2, 1), set(SlopeFloor.getSlopeFloorBlocks(100, true, 0, 0, 0, 2, 1, 2)));
		// long edge raised: up along z, 3 wide
		Set<BlockPos> longEdge = set(SlopeFloor.getSlopeFloorBlocks(100, false, 0, 0, 0, 2, 1, 2));
		assertEquals(box(0, 0, 0, 2, 0, 0), layerAt(longEdge, 0));
		assertEquals(box(0, 2, 1, 2, 2, 1), layerAt(longEdge, 2));
		for (int dx = -12; dx <= 12; dx++) {
			for (int dz = -12; dz <= 12; dz++) {
				for (int dy = -12; dy <= 12; dy++) {
					for (boolean shortEdge : new boolean[]{true, false}) {
						List<BlockPos> slope = SlopeFloor.getSlopeFloorBlocks(100, shortEdge, 0, 0, 0, dx, dz, dy);
						Set<BlockPos> blocks = set(slope);
						String what = dx + " " + dz + " " + dy + " " + shortEdge;
						assertEquals(slope.size(), blocks.size(), what);
						boolean alongX = shortEdge ? Math.abs(dz) <= Math.abs(dx) : Math.abs(dz) > Math.abs(dx);
						// the low edge on the first click, the raised edge on the height of the third: full width
						for (int w = Math.min(0, alongX ? dz : dx); w <= Math.max(0, alongX ? dz : dx); w++) {
							assertTrue(blocks.contains(alongX ? new BlockPos(0, 0, w) : new BlockPos(w, 0, 0)), what);
							assertTrue(blocks.contains(alongX ? new BlockPos(dx, dy, w) : new BlockPos(w, dy, dz)), what);
						}
					}
				}
			}
		}
	}

	@Test
	void stairs() {
		assertEquals(set(0, 0, 0, 1, 0, 0, 1, 1, 0, 2, 0, 0, 2, 1, 0, 2, 2, 0), set(Stairs.getStairsBlocks(true, 0, 0, 0, 2, 0, 2)));
		assertEquals(set(0, 0, 0, 1, 1, 0, 2, 2, 0), set(Stairs.getStairsBlocks(false, 0, 0, 0, 2, 0, 2)));
		assertEquals(set(0, 0, 0, -1, -1, 0, -2, -2, 0), set(Stairs.getStairsBlocks(false, 0, 0, 0, -2, 0, -2)));
		// along z when that side is longer, as wide as the other side
		assertEquals(set(0, 0, 0, 1, 0, 0, 0, 1, 1, 1, 1, 1, 0, 2, 2, 1, 2, 2), set(Stairs.getStairsBlocks(false, 0, 0, 0, 1, 2, 2)));
		// steeper than 1:1: hollow has every riser from the ground up, nothing floats
		assertEquals(box(0, 0, 0, 0, 2, 0), set(Stairs.getStairsBlocks(false, 0, 0, 0, 0, 0, 2)));
		assertEquals(set(0, 0, 0, 0, 1, 0, 0, 2, 0, 1, 3, 0, 1, 4, 0, 1, 5, 0), set(Stairs.getStairsBlocks(false, 0, 0, 0, 1, 0, 5)));
		for (int length = 1; length <= 12; length++) {
			for (int height = 1; height <= 30; height++) {
				List<BlockPos> full = Stairs.getStairsBlocks(true, 0, 0, 0, length - 1, 0, height - 1);
				List<BlockPos> hollow = Stairs.getStairsBlocks(false, 0, 0, 0, length - 1, 0, height - 1);
				String what = length + " " + height;
				assertEquals(full.size(), set(full).size(), what);
				assertTrue(set(full).containsAll(hollow), what);
				assertTrue(hollow.contains(O), what);
				assertTrue(hollow.contains(new BlockPos(length - 1, height - 1, 0)), what);
				for (BlockPos p : hollow) { // every block stands on the ground, on another block or against the column before
					assertTrue(p.getY() == 0 || hollow.contains(p.below()) || hollow.contains(p.west()) || hollow.contains(p.west().below()), what + " " + p);
				}
			}
		}
	}

	@Test
	void spiralStaircase() {
		// filled: the pillar in the centre block, as high as the third click
		Set<BlockPos> filled = set(SpiralStaircase.getSpiralBlocks(false, true, 0, 0, 0, 3, 3, 9));
		for (int y = 0; y <= 9; y++) assertTrue(filled.contains(new BlockPos(0, y, 0)));
		List<BlockPos> steps = SpiralStaircase.getSpiralBlocks(false, false, 0, 0, 0, 3, 3, 9);
		assertEquals(steps.size(), set(steps).size());
		Set<BlockPos> footprint = set(Circle.getCircleBlocks(false, false, 0, 0, 0, 3, 0, 3));
		Set<Integer> layers = new HashSet<>();
		for (BlockPos p : steps) {
			assertTrue(footprint.contains(new BlockPos(p.getX(), 0, p.getZ())), p.toString());
			assertTrue(p.getY() >= 0 && p.getY() <= 9, p.toString());
			layers.add(p.getY());
		}
		assertEquals(10, layers.size());
		assertEquals(moved(steps, 1, -1, 1, 0, 0, 0), set(SpiralStaircase.getSpiralBlocks(false, false, 0, 0, 0, 3, 3, -9)));
	}

	@Test
	void spiralStaircaseSmallestIsOneBlockPerStepAroundThePillar() {
		// 3x3: the pillar and the eight blocks around it, each one higher than the one before
		int[][] ring = {{1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}, {-1, -1}, {0, -1}, {1, -1}};
		Set<BlockPos> expected = new HashSet<>();
		for (int y = 0; y <= 9; y++) {
			expected.add(new BlockPos(0, y, 0));
			expected.add(new BlockPos(ring[y % 8][0], y, ring[y % 8][1]));
		}
		List<BlockPos> blocks = SpiralStaircase.getSpiralBlocks(false, true, 0, 0, 0, 1, 1, 9);
		assertEquals(expected.size(), blocks.size());
		assertEquals(expected, set(blocks));
		// the same from the corners
		assertEquals(moved(expected, 1, 1, 1, 1, 0, 1), set(SpiralStaircase.getSpiralBlocks(true, true, 0, 0, 0, 2, 2, 9)));
		// hollow: the same without the pillar
		for (int y = 0; y <= 9; y++) expected.remove(new BlockPos(0, y, 0));
		assertEquals(expected, set(SpiralStaircase.getSpiralBlocks(false, false, 0, 0, 0, 1, 1, 9)));
	}

	@Test
	void spiralStaircaseRadiusTwo() {
		// one turn of radius 2 around the pillar, layer by layer (x,z pairs): straight steps of two blocks and
		// diagonal steps that also take the block beside the pillar
		int[][] treads = {
				{1, 0, 2, 0}, {1, 0, 1, 1, 1, 2, 2, 1}, {0, 1, 0, 2}, {0, 1, -1, 1, -1, 2, -2, 1},
				{-1, 0, -2, 0}, {-1, 0, -1, -1, -1, -2, -2, -1}, {0, -1, 0, -2}, {0, -1, 1, -1, 1, -2, 2, -1}};
		Set<BlockPos> expected = new HashSet<>();
		for (int y = 0; y < 8; y++) {
			expected.add(new BlockPos(0, y, 0));
			for (int i = 0; i < treads[y].length; i += 2) expected.add(new BlockPos(treads[y][i], y, treads[y][i + 1]));
		}
		assertEquals(expected, set(SpiralStaircase.getSpiralBlocks(false, true, 0, 0, 0, 2, 2, 7)));
	}

	/**
	 * Every size: each layer holds one tread, which is in one piece, reaches the centre, stays inside its wedge (or on
	 * its centre line) and touches the next tread along an edge; nothing floats; the outer part has no stacked blocks;
	 * and a player can walk from the bottom tread up to every tread, one block up at a time.
	 */
	@Test
	void spiralStaircaseIsWalkableAndInOnePieceAtEverySize() {
		int[] heights = {1, 2, 3, 5, 8, 9, 13, 21, 30, 40};
		for (int size = 1; size <= 40; size++) {
			for (boolean corner : new boolean[]{false, true}) {
				if (corner ? size < 2 : size > 20) continue;
				for (boolean filled : new boolean[]{true, false}) {
					for (int height : heights) {
						checkSpiral(corner, filled, size, height);
					}
				}
			}
		}
	}

	private static void checkSpiral(boolean corner, boolean filled, int size, int height) {
		String what = "spiral corner=" + corner + " filled=" + filled + " size=" + size + " height=" + height;
		List<BlockPos> list = SpiralStaircase.getSpiralBlocks(corner, filled, 0, 0, 0, size, size, height - 1);
		Set<BlockPos> blocks = set(list);
		assertEquals(blocks.size(), list.size(), what + " duplicates");
		double c = corner ? size / 2.0 : 0, radius = corner ? size / 2.0 : size;
		int turn = SpiralStaircase.stepsPerTurn(radius, radius);

		List<Set<BlockPos>> treads = new ArrayList<>();
		for (int y = 0; y < height; y++) treads.add(new HashSet<>());
		int pillar = 0;
		for (BlockPos p : blocks) {
			assertTrue(p.getY() >= 0 && p.getY() < height, what + " " + p);
			double dx = p.getX() - c, dz = p.getZ() - c, distance = Math.hypot(dx, dz);
			if (filled && distance <= 0.75) {
				pillar++;
				continue;
			}
			treads.get(p.getY()).add(p);
			if (distance <= 0.75) continue;
			// inside the wedge of its tread, or a column its centre line crosses
			double off = Math.atan2(dz, dx) - 2 * Math.PI * p.getY() / turn;
			off -= 2 * Math.PI * Math.round(off / (2 * Math.PI));
			assertTrue(Math.abs(off) <= Math.PI / turn + 1e-9 || Math.abs(off) < Math.PI / 2 && distance * Math.abs(Math.sin(off)) <= 0.7072, what + " outside its tread " + p);
			// where a tread is at least 1.5 blocks wide a column holds one block per turn
			if (radius < 2 || distance * 2 * Math.PI / turn >= 1.5) {
				for (int k = 1; k < turn; k++) assertFalse(blocks.contains(p.above(k)), what + " stacked " + p);
			}
		}
		if (filled) assertEquals(height * (c % 1 == 0 ? 1 : 4), pillar, what + " pillar");
		long steps = blocks.size() - pillar;
		assertTrue(steps >= (long) height * Math.max(1, (int) radius - 1), what + " too few blocks: " + steps);
		assertTrue(steps <= (long) height * (Math.PI * (radius + 1) * (radius + 1) / turn + 2 * radius + 2), what + " too many blocks: " + steps);

		for (int y = 0; y < height; y++) {
			Set<BlockPos> tread = treads.get(y);
			assertFalse(tread.isEmpty(), what + " no tread in layer " + y);
			assertEquals(tread.size(), reach(tread, tread.iterator().next(), false).size(), what + " tread in pieces, layer " + y);
			assertTrue(tread.stream().anyMatch(p -> Math.abs(p.getX() - c) <= 1.5 && Math.abs(p.getZ() - c) <= 1.5), what + " tread away from the centre, layer " + y);
			if (y + 1 < height) {
				Set<BlockPos> next = treads.get(y + 1);
				assertTrue(tread.stream().anyMatch(p -> Direction.Plane.HORIZONTAL.stream().anyMatch(d -> next.contains(p.relative(d).above()))), what + " gap after layer " + y);
			}
		}
		assertEquals(blocks.size(), reach(blocks, list.get(0), true).size(), what + " floating blocks");

		// walking: stand on a block with two free blocks above; go to a neighbouring column, at most one block up or
		// down, with room to jump
		Set<BlockPos> seen = new HashSet<>();
		Deque<BlockPos> queue = new ArrayDeque<>();
		for (BlockPos p : treads.get(0)) if (standable(blocks, p) && seen.add(p)) queue.add(p);
		while (!queue.isEmpty()) {
			BlockPos p = queue.poll();
			for (Direction d : Direction.Plane.HORIZONTAL) {
				for (int dy = -1; dy <= 1; dy++) {
					BlockPos q = p.relative(d).above(dy);
					if (!standable(blocks, q) || blocks.contains((dy == 1 ? p : q).above(3))) continue;
					if (seen.add(q)) queue.add(q);
				}
			}
		}
		for (int y = 0; y < height; y++) {
			assertTrue(treads.get(y).stream().anyMatch(seen::contains), what + " cannot walk up to layer " + y);
		}
	}

	private static boolean standable(Set<BlockPos> blocks, BlockPos p) {
		return blocks.contains(p) && !blocks.contains(p.above()) && !blocks.contains(p.above(2));
	}

	/** The blocks reachable from start through faces, with {@code edges} also through shared edges. */
	private static Set<BlockPos> reach(Set<BlockPos> blocks, BlockPos start, boolean edges) {
		Set<BlockPos> seen = new HashSet<>(Collections.singleton(start));
		Deque<BlockPos> queue = new ArrayDeque<>(Arrays.asList(start));
		while (!queue.isEmpty()) {
			BlockPos p = queue.poll();
			for (int dx = -1; dx <= 1; dx++) {
				for (int dy = -1; dy <= 1; dy++) {
					for (int dz = -1; dz <= 1; dz++) {
						int n = Math.abs(dx) + Math.abs(dy) + Math.abs(dz);
						if (n == 0 || n > (edges ? 2 : 1)) continue;
						BlockPos q = p.offset(dx, dy, dz);
						if (blocks.contains(q) && seen.add(q)) queue.add(q);
					}
				}
			}
		}
		return seen;
	}

	// ---- Circular ----

	@Test
	void circle() {
		assertEquals(set(0, 0, 0), set(Circle.getCircleBlocks(true, false, 0, 0, 0, 0, 0, 0)));
		assertEquals(set(0, 0, 0), set(Circle.getCircleBlocks(false, true, 0, 0, 0, 0, 0, 0)));
		// one block wide: a line
		assertEquals(box(0, 0, 0, 0, 0, 4), set(Circle.getCircleBlocks(true, false, 0, 0, 0, 0, 0, 4)));
		assertEquals(box(-4, 0, 0, 0, 0, 0), set(Circle.getCircleBlocks(true, true, 0, 0, 0, -4, 0, 0)));
		assertEquals(box(-2, 0, 0, 2, 0, 0), set(Circle.getCircleBlocks(false, false, 0, 0, 0, 2, 0, 0)));
		assertEquals(set(1, 0, 0, 0, 0, 1, 1, 0, 1, 2, 0, 1, 1, 0, 2), set(Circle.getCircleBlocks(true, false, 0, 0, 0, 2, 0, 2)));
		assertEquals(box(0, 0, 0, 1, 0, 1), set(Circle.getCircleBlocks(true, false, 0, 0, 0, 1, 0, 1)));
		Set<BlockPos> five = box(0, 0, 0, 4, 0, 4);
		five.removeAll(set(0, 0, 0, 4, 0, 0, 0, 0, 4, 4, 0, 4));
		assertEquals(five, set(Circle.getCircleBlocks(true, false, 0, 0, 0, 4, 0, 4)));
		assertEquals(five, set(Circle.getCircleBlocks(true, false, 4, 0, 4, 0, 0, 0)));
		assertEquals(moved(five, 1, 1, 1, -2, 0, -2), set(Circle.getCircleBlocks(false, false, 0, 0, 0, 2, 0, -2)));
		Set<BlockPos> ring = new HashSet<>(five);
		ring.removeAll(box(1, 0, 1, 3, 0, 3));
		assertEquals(ring, set(Circle.getCircleBlocks(true, true, 0, 0, 0, 4, 0, 4)));
		for (int w = 1; w <= 24; w++) {
			for (int d = 1; d <= 24; d++) {
				List<BlockPos> full = Circle.getCircleBlocks(true, false, 0, 0, 0, w - 1, 0, d - 1);
				Set<BlockPos> blocks = set(full);
				assertEquals(full.size(), blocks.size());
				// symmetric, and (odd sizes: a block on the centre line) it touches all four sides of the clicked rectangle
				assertEquals(blocks, moved(full, -1, 1, 1, w - 1, 0, 0), w + "x" + d);
				assertEquals(blocks, moved(full, 1, 1, -1, 0, 0, d - 1), w + "x" + d);
				if (w % 2 == 1 && d % 2 == 1) assertTrue(blocks.contains(new BlockPos(0, 0, (d - 1) / 2)) && blocks.contains(new BlockPos((w - 1) / 2, 0, 0)), w + "x" + d);
			}
		}
	}

	@Test
	void cylinder() {
		assertEquals(box(0, 0, 0, 0, 3, 0), set(Cylinder.getCylinderBlocks(true, false, false, 0, 0, 0, 0, 0, 3)));
		Set<BlockPos> disc = set(Circle.getCircleBlocks(true, false, 0, 0, 0, 4, 0, 4));
		Set<BlockPos> ring = set(Circle.getCircleBlocks(true, true, 0, 0, 0, 4, 0, 4));
		Set<BlockPos> full = new HashSet<>(), open = new HashSet<>(), closed = new HashSet<>();
		for (int y = 0; y <= 3; y++) {
			full.addAll(moved(disc, 1, 1, 1, 0, y, 0));
			open.addAll(moved(ring, 1, 1, 1, 0, y, 0));
			closed.addAll(moved(y == 0 || y == 3 ? disc : ring, 1, 1, 1, 0, y, 0));
		}
		assertEquals(full, set(Cylinder.getCylinderBlocks(true, false, false, 0, 0, 0, 4, 4, 3)));
		assertEquals(full, set(Cylinder.getCylinderBlocks(true, false, true, 0, 0, 0, 4, 4, 3)));
		assertEquals(open, set(Cylinder.getCylinderBlocks(true, true, false, 0, 0, 0, 4, 4, 3)));
		assertEquals(closed, set(Cylinder.getCylinderBlocks(true, true, true, 0, 0, 0, 4, 4, 3)));
		assertEquals(moved(closed, 1, -1, 1, 0, 0, 0), set(Cylinder.getCylinderBlocks(true, true, true, 0, 0, 0, 4, 4, -3)));
		assertEquals(84, Cylinder.getCylinderBlocks(true, false, false, 0, 0, 0, 4, 4, 3).size()); // no duplicates
	}

	@Test
	void roundShapesStandOnTheCircleOfTheSecondClick() {
		for (int w = 1; w <= 14; w++) {
			for (int d = 1; d <= 14; d++) {
				for (boolean corner : new boolean[]{true, false}) {
					Set<BlockPos> base = set(Circle.getCircleBlocks(corner, false, 0, 0, 0, w - 1, 0, d - 1));
					String what = w + "x" + d + " corner=" + corner;
					assertEquals(base, layerAt(Dome.getDomeBlocks(corner, false, 0, 0, 0, w - 1, d - 1, 5), 0), "dome " + what);
					assertEquals(base, layerAt(Cone.getConeBlocks(corner, false, 0, 0, 0, w - 1, d - 1, 5), 0), "cone " + what);
					assertEquals(base, layerAt(Cylinder.getCylinderBlocks(corner, false, false, 0, 0, 0, w - 1, d - 1, 5), 0), "cylinder " + what);
				}
			}
		}
	}

	@Test
	void dome() {
		// 3 wide, 1 up: a plus with a block on top; hollow leaves out only the covered centre
		assertEquals(set(1, 0, 0, 0, 0, 1, 1, 0, 1, 2, 0, 1, 1, 0, 2, 1, 1, 1), set(Dome.getDomeBlocks(true, false, 0, 0, 0, 2, 2, 1)));
		assertEquals(set(1, 0, 0, 0, 0, 1, 2, 0, 1, 1, 0, 2, 1, 1, 1), set(Dome.getDomeBlocks(true, true, 0, 0, 0, 2, 2, 1)));
		for (int w = 1; w <= 12; w++) {
			for (int h = 0; h <= 12; h++) {
				int top = h;
				List<BlockPos> full = Dome.getDomeBlocks(true, false, 0, 0, 0, w - 1, w - 1, h);
				List<BlockPos> hollow = Dome.getDomeBlocks(true, true, 0, 0, 0, w - 1, w - 1, h);
				assertEquals(full.size(), set(full).size());
				assertTrue(set(full).containsAll(hollow));
				assertEquals(0, ShapeTestSupport.leaks(full, hollow, true), w + " " + h);
				if (w % 2 == 1) assertTrue(full.stream().anyMatch(p -> p.getY() == top), w + " " + h); // as high as the third click
				assertTrue(full.stream().allMatch(p -> p.getY() >= 0 && p.getY() <= top));
			}
		}
	}

	@Test
	void sphere() {
		assertEquals(set(1, 1, 1, 0, 1, 1, 2, 1, 1, 1, 0, 1, 1, 2, 1, 1, 1, 0, 1, 1, 2), set(Sphere.getSphereBlocks(true, false, 0, 0, 0, 2, 2, 2)));
		assertEquals(set(0, 1, 1, 2, 1, 1, 1, 0, 1, 1, 2, 1, 1, 1, 0, 1, 1, 2), set(Sphere.getSphereBlocks(true, true, 0, 0, 0, 2, 2, 2)));
		assertEquals(57, Sphere.getSphereBlocks(true, false, 0, 0, 0, 4, 4, 4).size());
		// from the centre: the same ball around the first click
		assertEquals(moved(Sphere.getSphereBlocks(true, false, 0, 0, 0, 4, 4, 4), 1, 1, 1, -2, -2, -2), set(Sphere.getSphereBlocks(false, false, 0, 0, 0, 2, 2, 2)));
		// flat: the circle
		assertEquals(set(Circle.getCircleBlocks(true, false, 0, 0, 0, 6, 0, 4)), set(Sphere.getSphereBlocks(true, false, 0, 0, 0, 6, 4, 0)));
		for (int w = 1; w <= 10; w++) {
			for (int h = 1; h <= 10; h++) {
				List<BlockPos> full = Sphere.getSphereBlocks(true, false, 0, 0, 0, w - 1, w - 1, h - 1);
				List<BlockPos> hollow = Sphere.getSphereBlocks(true, true, 0, 0, 0, w - 1, w - 1, h - 1);
				assertEquals(full.size(), set(full).size());
				assertTrue(set(full).containsAll(hollow));
				assertEquals(0, ShapeTestSupport.leaks(full, hollow, false), w + " " + h);
			}
		}
	}

	@Test
	void torus() {
		// flat ring of radius 3 around the first click, open in the middle
		Set<BlockPos> ring = set(Torus.getTorusBlocks(false, false, 0, 0, 0, 3, 3, 0));
		assertEquals(set(3, 0, 0, -3, 0, 0, 0, 0, 3, 0, 0, -3, 3, 0, 1, 3, 0, -1, -3, 0, 1, -3, 0, -1, 1, 0, 3, -1, 0, 3, 1, 0, -3, -1, 0, -3,
				2, 0, 2, 2, 0, -2, -2, 0, 2, -2, 0, -2), ring);
		// 9 wide with a 3 high tube: the hole stays open, the tube is as high as the clicks
		Set<BlockPos> tube = set(Torus.getTorusBlocks(true, false, 0, 0, 0, 8, 8, 2));
		assertFalse(tube.contains(new BlockPos(4, 1, 4)));
		assertTrue(tube.contains(new BlockPos(1, 0, 4)) && tube.contains(new BlockPos(1, 2, 4)) && tube.contains(new BlockPos(0, 1, 4)));
		for (boolean corner : new boolean[]{true, false}) {
			for (int r = 0; r <= 7; r++) {
				for (int t = 0; t <= 10; t++) {
					int top = t;
					List<BlockPos> full = Torus.getTorusBlocks(corner, false, 0, 0, 0, r, r, t);
					List<BlockPos> hollow = Torus.getTorusBlocks(corner, true, 0, 0, 0, r, r, t);
					String what = "corner=" + corner + " r=" + r + " t=" + t;
					assertFalse(full.isEmpty(), what);
					assertEquals(full.size(), set(full).size(), what);
					assertTrue(set(full).containsAll(hollow), what);
					assertEquals(0, ShapeTestSupport.leaks(full, hollow, false), what); // a closed pipe, also when the tube is thicker than the ring
					assertTrue(full.stream().allMatch(p -> p.getY() >= 0 && p.getY() <= top), what);
				}
			}
		}
	}

	// ---- Roof ----

	@Test
	void arch() {
		assertEquals(set(0, 0, 0, 1, 0, 0, 2, 0, 0, 1, 1, 0), set(Arch.getArchBlocks(false, 1, 0, 0, 0, 2, 0, 1)));
		assertEquals(set(0, 0, 0, 2, 0, 0, 1, 1, 0), set(Arch.getArchBlocks(true, 1, 0, 0, 0, 2, 0, 1)));
		assertEquals(set(0, 0, 0, -2, 0, 0, -1, -1, 0), set(Arch.getArchBlocks(true, 1, 0, 0, 0, -2, 0, -1)));
		// along z when that side is longer; the thickness is the depth around the first click
		assertEquals(set(0, 0, 0, 0, 0, 2, 0, 1, 1), set(Arch.getArchBlocks(true, 1, 0, 0, 0, 1, 2, 1)));
		Set<BlockPos> deep = new HashSet<>();
		for (int z = -2; z <= 2; z++) deep.addAll(set(0, 0, z, 2, 0, z, 1, 1, z));
		assertEquals(deep, set(Arch.getArchBlocks(true, 5, 0, 0, 0, 2, 0, 1)));
		for (int span = 1; span <= 20; span++) {
			for (int h = 0; h <= 20; h++) {
				List<BlockPos> full = Arch.getArchBlocks(false, 1, 0, 0, 0, span - 1, 0, h);
				List<BlockPos> curve = Arch.getArchBlocks(true, 1, 0, 0, 0, span - 1, 0, h);
				Set<BlockPos> blocks = set(curve);
				String what = span + " " + h;
				assertEquals(full.size(), set(full).size(), what);
				assertTrue(set(full).containsAll(curve), what);
				// both feet on the clicks, the crown on the height of the third click
				assertTrue(blocks.contains(O) && blocks.contains(new BlockPos(span - 1, 0, 0)), what);
				if (span % 2 == 1) assertTrue(blocks.contains(new BlockPos((span - 1) / 2, h, 0)), what);
			}
		}
	}

	@Test
	void pyramid() {
		Set<BlockPos> steps = box(0, 0, 0, 4, 0, 4);
		steps.addAll(box(1, 1, 1, 3, 1, 3));
		steps.add(new BlockPos(2, 2, 2));
		assertEquals(steps, set(Pyramid.getPyramidBlocks(false, 0, 0, 0, 4, 4, 2)));
		assertEquals(35, Pyramid.getPyramidBlocks(false, 0, 0, 0, 4, 4, 2).size());
		assertEquals(moved(steps, -1, -1, -1, 0, 0, 0), set(Pyramid.getPyramidBlocks(false, 0, 0, 0, -4, -4, -2)));
		Set<BlockPos> shell = new HashSet<>(steps);
		shell.remove(new BlockPos(2, 1, 2));
		assertEquals(shell, set(Pyramid.getPyramidBlocks(true, 0, 0, 0, 4, 4, 2)));
		// even base: a 2x2 top
		assertEquals(box(2, 2, 2, 3, 2, 3), layerAt(Pyramid.getPyramidBlocks(false, 0, 0, 0, 5, 5, 2), 2));
		assertEquals(box(0, 0, 0, 4, 0, 2), set(Pyramid.getPyramidBlocks(true, 0, 0, 0, 4, 2, 0)));
	}

	@Test
	void cone() {
		assertEquals(set(1, 0, 0, 0, 0, 1, 1, 0, 1, 2, 0, 1, 1, 0, 2, 1, 1, 1), set(Cone.getConeBlocks(true, false, 0, 0, 0, 2, 2, 1)));
		assertEquals(set(1, 0, 0, 0, 0, 1, 1, 0, 1, 2, 0, 1, 1, 0, 2, 1, -1, 1), set(Cone.getConeBlocks(true, true, 0, 0, 0, 2, 2, -1)));
		for (int w = 1; w <= 12; w++) {
			for (int h = 1; h <= 12; h++) {
				List<BlockPos> full = Cone.getConeBlocks(true, false, 0, 0, 0, w - 1, w - 1, h - 1);
				List<BlockPos> hollow = Cone.getConeBlocks(true, true, 0, 0, 0, w - 1, w - 1, h - 1);
				String what = w + " " + h;
				assertEquals(full.size(), set(full).size(), what);
				assertTrue(set(full).containsAll(hollow), what);
				assertEquals(0, ShapeTestSupport.leaks(full, hollow, false), what);
				// the tip: 1 block for odd, 2x2 for even sizes, on the height of the third click
				if (h >= w) assertEquals(w % 2 == 1 ? 1 : 4, layerAt(full, h - 1).size(), what);
			}
		}
	}

	// ---- Terrain ----

	@Test
	void terrain() {
		for (TerrainMound.Type type : TerrainMound.Type.values()) {
			for (boolean noise : new boolean[]{false, true}) {
				for (boolean corner : new boolean[]{true, false}) {
					List<BlockPos> full = TerrainMound.getTerrainBlocks(100, corner, true, noise, type, 0, 0, 0, 12, 9, 6, null);
					List<BlockPos> skin = TerrainMound.getTerrainBlocks(100, corner, false, noise, type, 0, 0, 0, 12, 9, 6, null);
					String what = type + " noise=" + noise + " corner=" + corner;
					assertFalse(full.isEmpty(), what);
					assertEquals(full.size(), set(full).size(), what);
					assertEquals(full, TerrainMound.getTerrainBlocks(100, corner, true, noise, type, 0, 0, 0, 12, 9, 6, null), what); // preview = build
					assertTrue(set(full).containsAll(skin), what);
					assertEquals(0, ShapeTestSupport.leaks(full, skin, true), what);
					int minX = corner ? 0 : -12, minZ = corner ? 0 : -9;
					for (BlockPos p : full) {
						assertTrue(p.getX() >= minX - 1 && p.getX() <= 13 && p.getZ() >= minZ - 1 && p.getZ() <= 10, what + " " + p);
						assertTrue(p.getY() >= 0 && p.getY() <= 6, what + " " + p);
						assertTrue(p.getY() == 0 || full.contains(p.below()), what + " " + p); // filled: nothing floats
					}
					assertTrue(full.stream().anyMatch(p -> p.getY() == 6), what); // the peak on the height of the third click
					assertEquals(moved(full, 1, -1, 1, 0, 0, 0), set(TerrainMound.getTerrainBlocks(100, corner, true, noise, type, 0, 0, 0, 12, 9, -6, null)), what);
				}
			}
		}
	}
}
