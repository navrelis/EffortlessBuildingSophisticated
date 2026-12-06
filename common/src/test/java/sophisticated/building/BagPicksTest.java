package sophisticated.building;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;
import sophisticated.building.item.BagPicks;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The randomizer bag picks are a pure function of positions, seed, weights and counts, so the client's preview and the
 * server's build agree.
 */
class BagPicksTest {
	private static final List<String> KEYS = java.util.Arrays.asList("stone", "dirt", "sand");
	private static final int[] EQUAL = {1, 1, 1};

	private static List<BlockPos> cube(int size) {
		List<BlockPos> positions = new ArrayList<>();
		for (int x = 0; x < size; x++)
			for (int y = 0; y < size; y++)
				for (int z = 0; z < size; z++) positions.add(new BlockPos(x - 100, y + 60, z + 2000));
		return positions;
	}

	@Test
	void sameInputsGiveSamePicksInAnyOrder() {
		List<BlockPos> positions = cube(6);
		List<BlockPos> shuffled = new ArrayList<>(positions);
		Collections.shuffle(shuffled, new Random(7));
		Map<String, Integer> counts = mapOf("stone", 50, "dirt", 40, "sand", 30);
		assertEquals(BagPicks.pick(KEYS, EQUAL, counts, positions, 42L), BagPicks.pick(KEYS, EQUAL, counts, shuffled, 42L));
		assertEquals(BagPicks.pick(KEYS, EQUAL, null, positions, 42L), BagPicks.pick(KEYS, EQUAL, null, new HashSet<>(positions), 42L));
	}

	@Test
	void seedChangesThePattern() {
		List<BlockPos> positions = cube(5);
		assertNotEquals(BagPicks.pick(KEYS, EQUAL, null, positions, 1L), BagPicks.pick(KEYS, EQUAL, null, positions, 2L));
	}

	@Test
	void creativePicksAllTemplatesForEveryPosition() {
		List<BlockPos> positions = cube(5);
		Map<BlockPos, Integer> picks = BagPicks.pick(KEYS, EQUAL, null, positions, 9L);
		assertEquals(positions.size(), picks.size());
		assertEquals(setOf(0, 1, 2), new HashSet<>(picks.values()));
	}

	@Test
	void countsLimitThePicks() {
		List<BlockPos> positions = cube(4);
		//No sand, 5 stone, 3 dirt: 8 positions get a template, the rest none
		Map<BlockPos, Integer> picks = BagPicks.pick(KEYS, EQUAL, mapOf("stone", 5, "dirt", 3), positions, 3L);
		assertEquals(8, picks.size());
		assertEquals(5, Collections.frequency(picks.values(), 0));
		assertEquals(3, Collections.frequency(picks.values(), 1));
		assertFalse(picks.containsValue(2));
	}

	@Test
	void templatesWithTheSameItemShareOneCount() {
		Map<BlockPos, Integer> picks = BagPicks.pick(java.util.Arrays.asList("stone", "stone"), new int[]{1, 1}, mapOf("stone", 4), cube(3), 5L);
		assertEquals(4, picks.size());
	}

	@Test
	void runningOutFillsTheFirstSortedPositions() {
		List<BlockPos> positions = cube(3);
		Map<BlockPos, Integer> picks = BagPicks.pick(KEYS, EQUAL, mapOf("stone", 2), positions, 11L);
		List<BlockPos> sorted = new ArrayList<>(positions);
		sorted.sort(BagPicks.ORDER);
		assertEquals(setOf(sorted.get(0), sorted.get(1)), picks.keySet());
	}

	@Test
	void zeroWeightIsNeverPickedAndAllZeroIsEqual() {
		List<BlockPos> positions = cube(5);
		assertFalse(BagPicks.pick(KEYS, new int[]{3, 0, 1}, null, positions, 8L).containsValue(1));
		assertEquals(setOf(0, 1, 2), new HashSet<>(BagPicks.pick(KEYS, new int[]{0, 0, 0}, null, positions, 8L).values()));
	}

	private static Map<String, Integer> mapOf(Object... keysAndValues) {
		Map<String, Integer> map = new java.util.HashMap<>();
		for (int i = 0; i < keysAndValues.length; i += 2) map.put((String) keysAndValues[i], (Integer) keysAndValues[i + 1]);
		return map;
	}

	@SafeVarargs
	private static <T> Set<T> setOf(T... values) {
		return new HashSet<>(java.util.Arrays.asList(values));
	}
}
