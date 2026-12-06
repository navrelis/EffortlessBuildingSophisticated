package sophisticated.building;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;
import sophisticated.building.buildmode.BuildParams;
import sophisticated.building.buildmode.IBuildMode;
import sophisticated.building.buildmode.ThreeClicksBuildMode;
import sophisticated.building.buildmode.buildmodes.*;
import sophisticated.building.buildmodifier.Array;
import sophisticated.building.buildmodifier.BuildModifiers;
import sophisticated.building.buildmodifier.Mirror;
import sophisticated.building.buildmodifier.RadialMirror;
import sophisticated.building.utilities.BlockEntry;
import sophisticated.building.utilities.BlockSet;

import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Every build mode computes the same positions from {@link BuildParams} as it did from the client's static option state
 * before the refactor: the expected values were recorded with the old code (in a game, since the old option classes
 * need the client icons), for every combination of the mode's options, in the radial menu's order, on three anchor sets
 * (one beyond the axis limit). The options a mode does not show keep the value the previous mode left, as they did.
 */
class BuildParamsTest {

	private static final int AXIS = 16;
	private static final BlockPos[][] ANCHORS = {
			{new BlockPos(0, 64, 0), new BlockPos(5, 64, 3), new BlockPos(5, 70, 3)},
			{new BlockPos(10, 60, -4), new BlockPos(3, 60, -12), new BlockPos(3, 55, -12)},
			{new BlockPos(0, 64, 0), new BlockPos(40, 64, -35), new BlockPos(40, 90, -35)},
	};

	//name, mode, its options in the radial menu's order; the recorded value
	private static final Object[][] MODES = {
			{"LINE", new Line(), "THICKNESS", -60078926997847811L},
			{"WALL", new Wall(), "FILL", -7850874485042993519L},
			{"FLOOR", new Floor(), "FILL", 4666922681032044095L},
			{"CUBE", new Cube(), "CUBE", 8081740721025772207L},
			{"DIAGONAL_LINE", new DiagonalLine(), "THICKNESS", 5765739684698178562L},
			{"DIAGONAL_WALL", new DiagonalWall(), "FILL", 2759133958912657061L},
			{"SLOPE_FLOOR", new SlopeFloor(), "EDGE", 2932138060576016104L},
			{"STAIRS", new Stairs(), "FILL", 8473522239964129869L},
			// 2026-12-06: treads now reach the centre in one piece at every size, hollow leaves the centre open
			{"SPIRAL_STAIRCASE", new SpiralStaircase(), "CIRCLE FILL", 8050278355476492894L},
			{"CIRCLE", new Circle(), "CIRCLE FILL", -5075695188317882942L},
			{"CYLINDER", new Cylinder(), "CIRCLE FILL CAPS", 7517800584153868979L},
			{"DOME", new Dome(), "CIRCLE FILL", 7603633164315854093L},
			{"TORUS", new Torus(), "CIRCLE FILL", -5731465778492508868L},
			{"SPHERE", new Sphere(), "CIRCLE FILL", -3535577158798419227L},
			{"ARCH", new Arch(), "FILL THICKNESS", -1292456375124446812L},
			{"PYRAMID", new Pyramid(), "FILL", 3289908614259427875L},
			{"CONE", new Cone(), "CIRCLE FILL", -4117483348002754308L},
			{"TERRAIN_MOUND", new TerrainMound(), "CIRCLE FILL NOISE TYPE", -8820534344487535854L},
	};

	//The option state, starting at the defaults of the radial menu
	private boolean hollow, shortEdge = true, corner = true, noise = true, caps;
	private BuildParams.CubeFill cube = BuildParams.CubeFill.FULL;
	private int thickness = 1;
	private TerrainMound.Type type = TerrainMound.Type.MOUND;

	private static int valueCount(String option) {
		switch (option) {
			case "THICKNESS":
			case "CUBE":
				return 3;
			case "TYPE":
				return 5;
			default:
				return 2;
		}
	}

	private void set(String option, int value) {
		switch (option) {
			case "FILL":
				hollow = value == 1;
				break;
			case "CUBE":
				cube = BuildParams.CubeFill.values()[value];
				break;
			case "EDGE":
				shortEdge = value == 0;
				break;
			case "THICKNESS":
				thickness = 1 + 2 * value;
				break;
			case "CIRCLE":
				corner = value == 0;
				break;
			case "NOISE":
				noise = value == 1;
				break;
			case "CAPS":
				caps = value == 1;
				break;
			case "TYPE":
				type = TerrainMound.Type.values()[value];
				break;
			default:
				throw new IllegalArgumentException(option);
		}
	}

	private BuildParams.Options options() {
		return new BuildParams.Options(hollow, cube, shortEdge, thickness, corner, noise, type, caps);
	}

	static long hash(Collection<BlockPos> list) {
		List<BlockPos> sorted = new ArrayList<>(new LinkedHashSet<>(list));
		sorted.sort(Comparator.<BlockPos>comparingInt(p -> p.getX()).thenComparingInt(p -> p.getY()).thenComparingInt(p -> p.getZ()));
		long h = sorted.size();
		for (BlockPos p : sorted) h = h * 1000003L ^ p.asLong();
		return h;
	}

	@Test
	void everyModeGivesThePositionsOfTheOldCode() {
		for (Object[] row : MODES) {
			IBuildMode mode = (IBuildMode) row[1];
			String[] opts = ((String) row[2]).split(" ");
			int[] counter = new int[opts.length];
			long h = 17;
			while (true) {
				for (int i = 0; i < opts.length; i++) set(opts[i], counter[i]);
				BuildParams.Options options = options();
				for (BlockPos[] a : ANCHORS) {
					h = h * 31 + hash(mode.getBlocks(options, java.util.Arrays.asList(a[0], a[1]), AXIS));
					if (mode instanceof ThreeClicksBuildMode) h = h * 31 + hash(mode.getBlocks(options, java.util.Arrays.asList(a), AXIS));
				}
				//Next combination, the first option changes slowest
				int i = opts.length - 1;
				while (i >= 0 && ++counter[i] == valueCount(opts[i])) counter[i--] = 0;
				if (i < 0) break;
			}
			assertEquals((long) row[3], h, (String) row[0]);
		}
	}

	@Test
	void oneAnchorIsTheClickedBlock() {
		BlockPos pos = new BlockPos(3, 70, -2);
		assertEquals(java.util.Arrays.asList(pos), new Cube().getBlocks(BuildParams.Options.DEFAULT, java.util.Arrays.asList(pos), AXIS));
		assertEquals(java.util.Arrays.asList(pos), new Line().getBlocks(BuildParams.Options.DEFAULT, java.util.Arrays.asList(pos), AXIS));
		assertEquals(java.util.Arrays.asList(pos), new Single().getBlocks(BuildParams.Options.DEFAULT, java.util.Arrays.asList(pos), AXIS));
	}

	//Modifiers depend only on their settings and the axis limit: a set rebuilt from the saved settings gives the same blocks
	@Test
	void modifiersFromSavedSettingsGiveTheSameBlocks() {
		BuildModifiers modifiers = new BuildModifiers();
		Mirror mirror = new Mirror();
		mirror.position = new net.minecraft.world.phys.Vec3(4, 64, 4);
		mirror.mirrorY = true;
		mirror.radius = 20;
		modifiers.addModifierSettings(mirror);
		Array array = new Array();
		array.offset = new net.minecraft.core.Vec3i(0, 0, 3);
		array.count = 3;
		modifiers.addModifierSettings(array);
		RadialMirror radial = new RadialMirror();
		radial.position = new net.minecraft.world.phys.Vec3(0, 64, 0);
		radial.slices = 3;
		modifiers.addModifierSettings(radial);

		BuildModifiers copy = new BuildModifiers();
		copy.deserializeNBT(modifiers.serializeNBT());

		BlockSet a = line();
		BlockSet b = line();
		modifiers.findCoordinates(a, AXIS);
		copy.findCoordinates(b, AXIS);
		assertEquals(a.keySet(), b.keySet());
		for (BlockEntry entry : a) {
			BlockEntry other = b.get(entry.blockPos);
			assertEquals(java.util.Arrays.asList(entry.mirrorX, entry.mirrorY, entry.mirrorZ, entry.rotation), java.util.Arrays.asList(other.mirrorX, other.mirrorY, other.mirrorZ, other.rotation));
		}
		org.junit.jupiter.api.Assertions.assertTrue(a.size() > 5 * 4, "modifiers added blocks: " + a.size());
	}

	private static BlockSet line() {
		List<BlockEntry> entries = new ArrayList<>();
		for (BlockPos pos : Line.getLineBlocks(1, 65, 2, 5, 65, 2, 1)) entries.add(new BlockEntry(pos));
		return new BlockSet(entries, entries.get(0).blockPos, entries.get(entries.size() - 1).blockPos, false);
	}
}
