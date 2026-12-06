package sophisticated.building.utilities;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tool wear of balanced breaking with a fractional durability multiplier (1.5 = alternately 1 and 2 uses): the part that
 * does not fit into a whole use is carried to the player's next block, so n blocks cost floor(n * multiplier).
 */
public final class ToolWear {
    private static final Map<UUID, Double> CARRY = new ConcurrentHashMap<>();

    private ToolWear() {
    }

    /** The most uses one block can cost: what a tool needs left to be chosen. */
    public static int maxUses(double multiplier) {
        return Math.max(1, (int) Math.ceil(multiplier - 1e-9));
    }

    /** The uses the next block of this player costs; the remainder of the multiplier is kept for the one after it. */
    public static int next(UUID player, double multiplier) {
        double[] used = new double[1];
        CARRY.compute(player, (id, carry) -> {
            double total = Math.max(1.0, multiplier) + (carry == null ? 0 : carry);
            double whole = Math.floor(total + 1e-9);
            used[0] = whole;
            return total - whole;
        });
        return (int) used[0];
    }

    /** The uses {@code blocks} blocks cost a player whose carried remainder is 0. */
    public static int total(int blocks, double multiplier) {
        return (int) Math.floor(blocks * Math.max(1.0, multiplier) + 1e-9);
    }

    /** Forgets the carried remainder (logout, tests). */
    public static void reset(UUID player) {
        CARRY.remove(player);
    }
}
