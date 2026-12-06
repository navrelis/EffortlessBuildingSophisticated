package sophisticated.building;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;
import sophisticated.building.buildmode.buildmodes.Arch;
import sophisticated.building.buildmode.buildmodes.Cylinder;
import sophisticated.building.buildmode.buildmodes.Dome;
import sophisticated.building.buildmode.buildmodes.SpiralStaircase;
import sophisticated.building.buildmode.buildmodes.Stairs;
import sophisticated.building.buildmode.buildmodes.Sphere;
import sophisticated.building.buildmode.buildmodes.Torus;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Dome, Arch, Torus, Spiral Staircase, Stairs and Cylinder caps. Counts are regression values of the first render-checked version. */
class NewShapesTest {

	private static Set<BlockPos> set(List<BlockPos> l) {
		return new HashSet<>(l);
	}

	@Test
	void domeCountsSymmetryAndOpenBottomShell() {
		List<BlockPos> full = Dome.getDomeBlocks(true, false, 0, 0, 0, 20, 20, 9);
		List<BlockPos> shell = Dome.getDomeBlocks(true, true, 0, 0, 0, 20, 20, 9);
		assertEquals(2294, full.size());
		assertEquals(517, shell.size());
		assertEquals(set(full), ShapeTestSupport.mirrored(full, true, false, true));
		assertEquals(0, ShapeTestSupport.leaks(full, shell, true)); // ground below is solid
		assertEquals(0, full.stream().mapToInt(BlockPos::getY).min().getAsInt());
		assertEquals(9, full.stream().mapToInt(BlockPos::getY).max().getAsInt());
		// the base layer is the Sphere's equator slice only when it is as high as it is wide: half of a round sphere
		List<BlockPos> half = Dome.getDomeBlocks(true, false, 0, 0, 0, 16, 16, 8);
		assertEquals(Sphere.getSphereBlocks(true, false, 0, 0, 0, 16, 16, 16).stream().filter(p -> p.getY() >= 8).count(), half.size());
	}

	@Test
	void domeBelowTheBaseBuildsDownward() {
		List<BlockPos> bowl = Dome.getDomeBlocks(true, false, 0, 5, 0, 10, 10, -3);
		assertEquals(5, bowl.stream().mapToInt(BlockPos::getY).max().getAsInt());
		assertEquals(-3, bowl.stream().mapToInt(BlockPos::getY).min().getAsInt());
	}

	@Test
	void torusCountsSymmetryAndClosedPipe() {
		List<BlockPos> full = Torus.getTorusBlocks(true, false, 0, 0, 0, 24, 24, 6);
		List<BlockPos> shell = Torus.getTorusBlocks(true, true, 0, 0, 0, 24, 24, 6);
		assertEquals(2128, full.size());
		assertEquals(940, shell.size());
		assertEquals(set(full), ShapeTestSupport.mirrored(full, true, true, true));
		assertEquals(0, ShapeTestSupport.leaks(full, shell, false));
		// a hole in the middle
		assertTrue(!set(full).contains(new BlockPos(12, 3, 12)));
	}

	@Test
	void archCountsSymmetryAndShape() {
		List<BlockPos> full = Arch.getArchBlocks(false, 1, 0, 0, 0, 16, 0, 10);
		List<BlockPos> curve = Arch.getArchBlocks(true, 1, 0, 0, 0, 16, 0, 10);
		assertEquals(149, full.size());
		assertEquals(27, curve.size());
		assertEquals(set(full), ShapeTestSupport.mirrored(full, true, false, false));
		assertEquals(set(curve), ShapeTestSupport.mirrored(curve, true, false, false));
		assertTrue(curve.contains(new BlockPos(8, 10, 0))); // crown
		assertTrue(curve.contains(new BlockPos(0, 0, 0)) && curve.contains(new BlockPos(16, 0, 0))); // feet
		assertTrue(!curve.contains(new BlockPos(8, 0, 0))); // open underneath
		// depth follows the thickness, centred on the first click
		assertEquals(3 * curve.size(), set(Arch.getArchBlocks(true, 3, 0, 0, 0, 16, 0, 10)).size());
		// along z the same arch, turned
		assertEquals(curve.size(), Arch.getArchBlocks(true, 1, 0, 0, 0, 0, 16, 10).size());
	}

	@Test
	void stairsRiseOneTreadPerColumnAndStayClimbable() {
		List<BlockPos> full = Stairs.getStairsBlocks(true, 0, 0, 0, 14, 4, 7);
		List<BlockPos> hollow = Stairs.getStairsBlocks(false, 0, 0, 0, 14, 4, 7);
		assertEquals(290, full.size());
		assertEquals(75, hollow.size());
		Set<BlockPos> h = set(hollow);
		for (int x = 1; x <= 14; x++) { // every tread is at most one above the previous one: a player can walk up
			int prev = top(h, x - 1);
			int cur = top(h, x);
			assertTrue(cur - prev <= 1 && cur >= prev, "x=" + x + " " + prev + "->" + cur);
		}
		assertEquals(7, top(h, 14));
		assertEquals(set(full), ShapeTestSupport.mirrored(full, false, false, true));
	}

	private static int top(Set<BlockPos> s, int x) {
		for (int y = 40; y >= 0; y--) if (s.contains(new BlockPos(x, y, 2))) return y;
		return -1;
	}

	@Test
	void spiralHasOneStepPerLayerAndConnectedSteps() {
		List<BlockPos> steps = SpiralStaircase.getSpiralBlocks(true, false, 0, 0, 0, 10, 10, 20);
		assertEquals(131, steps.size());
		Set<BlockPos> s = set(steps);
		for (int y = 0; y <= 20; y++) {
			final int fy = y;
			List<BlockPos> layer = steps.stream().filter(p -> p.getY() == fy).collect(java.util.stream.Collectors.toList());
			assertTrue(!layer.isEmpty(), "layer " + y);
			if (y < 20) { // the next step touches this one (shares an edge or corner column)
				assertTrue(layer.stream().anyMatch(p -> s.stream().anyMatch(q -> q.getY() == fy + 1 && Math.abs(q.getX() - p.getX()) <= 1 && Math.abs(q.getZ() - p.getZ()) <= 1)), "gap after layer " + y);
			}
		}
		// the same clicks always give the same staircase; the pillar adds the central column
		assertEquals(steps, SpiralStaircase.getSpiralBlocks(true, false, 0, 0, 0, 10, 10, 20));
		assertTrue(SpiralStaircase.getSpiralBlocks(true, true, 0, 0, 0, 10, 10, 20).size() > steps.size());
		assertTrue(set(SpiralStaircase.getSpiralBlocks(true, true, 0, 0, 0, 10, 10, 20)).containsAll(s));
	}

	@Test
	void cylinderCapsOnlyChangeTheHollowEnds() {
		List<BlockPos> open = Cylinder.getCylinderBlocks(true, true, false, 0, 0, 0, 12, 12, 8);
		List<BlockPos> closed = Cylinder.getCylinderBlocks(true, true, true, 0, 0, 0, 12, 12, 8);
		assertEquals(288, open.size());
		assertEquals(482, closed.size());
		assertTrue(set(closed).containsAll(set(open)));
		assertEquals(0, ShapeTestSupport.leaks(Cylinder.getCylinderBlocks(true, false, false, 0, 0, 0, 12, 12, 8), closed, false));
		assertTrue(ShapeTestSupport.leaks(Cylinder.getCylinderBlocks(true, false, false, 0, 0, 0, 12, 12, 8), open, false) > 0);
		// filled cylinders ignore the caps
		assertEquals(Cylinder.getCylinderBlocks(true, false, false, 0, 0, 0, 12, 12, 8), Cylinder.getCylinderBlocks(true, false, true, 0, 0, 0, 12, 12, 8));
	}
}
