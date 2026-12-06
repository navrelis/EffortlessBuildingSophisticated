package sophisticated.building.item;

import net.minecraft.core.BlockPos;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;

/**
 * Which randomizer bag template each position of a build gets, as a pure function of the positions, a seed, the
 * templates' weights and how many of each the player has. The client previews with it and sends the seed; the server
 * recomputes the same picks from its own inventory. Positions are walked sorted by x, y, z, each with its own
 * {@code SplittableRandom(mixSeed(pos, seed))}; only templates with a remaining count above 0 can be picked (all of
 * them when there are no counts, in creative), and each pick uses one of its count.
 */
public final class BagPicks {

	/** The order the positions are walked in: by x, then y, then z. */
	public static final Comparator<BlockPos> ORDER = Comparator.<BlockPos>comparingInt(pos -> pos.getX())
			.thenComparingInt(pos -> pos.getY()).thenComparingInt(pos -> pos.getZ());

	private BagPicks() {
	}

	/**
	 * @param keys      the item of each template; templates with the same key share one count
	 * @param weights   the weight of each template; all 0 means equal weights
	 * @param remaining the count per key, null for unlimited (creative)
	 * @return the picked template index per position; positions left without a template are absent
	 */
	public static <K> Map<BlockPos, Integer> pick(List<K> keys, int[] weights, @Nullable Map<K, Integer> remaining,
												  Collection<BlockPos> positions, long seed) {
		Map<K, Integer> left = remaining == null ? null : new HashMap<>(remaining);
		List<BlockPos> sorted = new ArrayList<>(positions);
		sorted.sort(ORDER);

		Map<BlockPos, Integer> picks = new HashMap<>();
		List<Integer> available = new ArrayList<>();
		for (BlockPos pos : sorted) {
			available.clear();
			int totalWeight = 0;
			for (int i = 0; i < keys.size(); i++) {
				if (left != null && left.getOrDefault(keys.get(i), 0) <= 0) continue;
				available.add(i);
				totalWeight += Math.max(0, weights[i]);
			}
			//Counts only go down: nothing is left for the remaining positions either
			if (available.isEmpty()) break;

			int index = pickIndex(available, weights, totalWeight, new SplittableRandom(mixSeed(pos.asLong(), seed)));
			picks.put(pos, index);
			if (left != null) left.merge(keys.get(index), -1, Integer::sum);
		}
		return picks;
	}

	private static int pickIndex(List<Integer> available, int[] weights, int totalWeight, SplittableRandom random) {
		if (totalWeight <= 0) return available.get(random.nextInt(available.size()));
		int value = random.nextInt(totalWeight);
		for (int index : available) {
			value -= Math.max(0, weights[index]);
			if (value < 0) return index;
		}
		return available.get(available.size() - 1);
	}

	/** MurmurHash3 finalization mixing of two values. */
	static long mixSeed(long a, long b) {
		long h = a ^ b;
		h ^= h >>> 33;
		h *= 0xff51afd7ed558ccdL;
		h ^= h >>> 33;
		h *= 0xc4ceb9fe1a85ec53L;
		h ^= h >>> 33;
		return h;
	}
}
