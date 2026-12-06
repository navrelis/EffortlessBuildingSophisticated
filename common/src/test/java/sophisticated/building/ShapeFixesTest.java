package sophisticated.building;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import sophisticated.building.buildmode.buildmodes.Circle;
import sophisticated.building.buildmode.buildmodes.Cone;
import sophisticated.building.buildmode.buildmodes.DiagonalLine;
import sophisticated.building.buildmode.buildmodes.Pyramid;
import sophisticated.building.buildmode.buildmodes.SlopeFloor;
import sophisticated.building.buildmode.buildmodes.Sphere;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Hollow shells, ellipsoid, cone tip and slope floor (audit docs/comparison/audit-modes.md). Counts are from proto.py. */
class ShapeFixesTest {

	/** x1,y1,z1,x2,z2,y3, filled, hollow of proto.ellipsoid */
	@ParameterizedTest
	@CsvSource({
			"0,0,0,16,16,8,1317,486",
			"0,0,0,17,17,17,3016,768",
			"0,0,0,20,10,6,829,382",
			"0,0,0,8,8,20,833,354",
			"-7,3,2,10,12,-9,1298,454"
	})
	void sphereMatchesTheEllipsoidPrototype(int x1, int y1, int z1, int x2, int z2, int y3, int filled, int hollow) {
		List<BlockPos> full = Sphere.getSphereBlocks(true, false, x1, y1, z1, x2, z2, y3);
		List<BlockPos> shell = Sphere.getSphereBlocks(true, true, x1, y1, z1, x2, z2, y3);
		assertEquals(filled, full.size());
		assertEquals(hollow, shell.size());
		assertEquals(0, ShapeTestSupport.leaks(full, shell, false));
		assertEquals(new HashSet<>(full), ShapeTestSupport.mirrored(full, true, true, true));
	}

	/** x1,y1,z1,x2,z2,y3, filled, hollow of proto.cone */
	@ParameterizedTest
	@CsvSource({
			"0,0,0,16,16,6,623,382",
			"0,0,0,17,17,7,792,444",
			"0,0,0,20,10,9,676,365",
			"0,0,0,9,9,21,592,328",
			"-7,3,2,10,12,-9,724,370"
	})
	void coneMatchesThePrototype(int x1, int y1, int z1, int x2, int z2, int y3, int filled, int hollow) {
		List<BlockPos> full = Cone.getConeBlocks(true, false, x1, y1, z1, x2, z2, y3);
		List<BlockPos> shell = Cone.getConeBlocks(true, true, x1, y1, z1, x2, z2, y3);
		assertEquals(filled, full.size());
		assertEquals(hollow, shell.size());
		assertEquals(0, ShapeTestSupport.leaks(full, shell, false));
		assertEquals(new HashSet<>(full), ShapeTestSupport.mirrored(full, true, false, true));
	}

	@Test
	void coneTipIsCentredForEvenAndOddSizes() {
		// 16 wide (0..15): 2x2 tip; 17 wide (0..16): single block tip
		long even = Cone.getConeBlocks(true, false, 0, 0, 0, 15, 15, 7).stream().filter(p -> p.getY() == 7).count();
		long odd = Cone.getConeBlocks(true, false, 0, 0, 0, 16, 16, 7).stream().filter(p -> p.getY() == 7).count();
		assertEquals(4, even);
		assertEquals(1, odd);
		// The same clicks at a negative position give the same cone
		assertEquals(Cone.getConeBlocks(true, false, 0, 0, 0, 15, 15, 7).size(), Cone.getConeBlocks(true, false, -1000, 0, -1000, -985, -985, 7).size());
	}

	@Test
	void flatHollowConeAndPyramidDoNotLeak() {
		List<BlockPos> cone = Cone.getConeBlocks(true, false, 0, 0, 0, 20, 20, 6);
		assertEquals(0, ShapeTestSupport.leaks(cone, Cone.getConeBlocks(true, true, 0, 0, 0, 20, 20, 6), false));
		for (int[] c : new int[][]{{0, 20, 6}, {0, 16, 5}, {0, 8, 20}, {0, 11, 30}}) {
			List<BlockPos> full = Pyramid.getPyramidBlocks(false, 0, 0, 0, c[1], c[1], c[2]);
			List<BlockPos> shell = Pyramid.getPyramidBlocks(true, 0, 0, 0, c[1], c[1], c[2]);
			assertEquals(0, ShapeTestSupport.leaks(full, shell, false), "pyramid " + c[1] + " h" + c[2]);
			assertEquals(new HashSet<>(full), ShapeTestSupport.mirrored(full, true, false, true));
		}
	}

	@Test
	void pyramidStepsAreUnchanged() {
		// 9x9 base, 5 layers: widths 9, 7, 5, 3, 1
		assertEquals(81 + 49 + 25 + 9 + 1, Pyramid.getPyramidBlocks(false, 0, 0, 0, 8, 8, 4).size());
	}

	@Test
	void hollowEllipsesAreClosedOutlines() {
		int bad = 0;
		for (int w = 2; w <= 32; w++) {
			for (int d = 2; d <= 32; d++) {
				List<BlockPos> full = Circle.getCircleBlocks(true, false, 0, 0, 0, w - 1, 0, d - 1);
				List<BlockPos> ring = Circle.getCircleBlocks(true, true, 0, 0, 0, w - 1, 0, d - 1);
				assertTrue(new HashSet<>(full).containsAll(ring));
				if (ShapeTestSupport.leaks(full, ring, false, true) != 0) bad++;
				if (w == d) assertEquals(new HashSet<>(full), ShapeTestSupport.mirrored(full, true, false, true));
			}
		}
		assertEquals(0, bad);
		// the outline of a filled circle is its own subset, only thinner than before
		assertTrue(Circle.getCircleBlocks(true, true, 0, 0, 0, 24, 0, 24).size() < Circle.getCircleBlocks(true, false, 0, 0, 0, 24, 0, 24).size());
	}

	@Test
	void roundSphereKeepsItsShape() {
		// A round sphere is block-identical to the old formula; 17 wide has 2517 blocks (audit)
		assertEquals(2517, Sphere.getSphereBlocks(true, false, 0, 0, 0, 16, 16, 16).size());
	}

	@Test
	void flattenedAndStretchedSpheresKeepEveryBlockOfTheEllipsoid() {
		// 17x9x17 dome: the old angle formula lost 292 of 1317 blocks; the real ellipsoid has them all
		List<BlockPos> dome = Sphere.getSphereBlocks(true, false, 0, 0, 0, 16, 16, 8);
		assertEquals(1317, dome.size());
		assertTrue(dome.contains(new BlockPos(8, 0, 8)));
		assertTrue(dome.contains(new BlockPos(8, 8, 8)));
	}

	@Test
	void slopeFloorIsOneBlockThick() {
		// The pure overload takes no thickness: one diagonal line (thickness 1) copied across the 7 wide floor
		List<BlockPos> slope = SlopeFloor.getSlopeFloorBlocks(1000, false, 0, 0, 0, 6, 6, 6);
		Set<BlockPos> unique = new HashSet<>(slope);
		assertEquals(7 * DiagonalLine.getDiagonalLineBlocks(0, 0, 0, 0, 6, 6, 1f, 1).size(), unique.size());
		assertEquals(0, unique.stream().mapToInt(BlockPos::getY).min().getAsInt());
	}
}
