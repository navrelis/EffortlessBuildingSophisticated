package sophisticated.building.utilities;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * How many place, break, undo and redo requests one player may send per second (20 ticks): a fixed window per player.
 * A modified client can send them as fast as it likes; the server only runs this many. No Minecraft imports so this
 * class is directly unit-testable (see {@code RequestBudgetTest}).
 */
public final class RequestBudget {

    public static final int ALLOWED = 0;
    /** Over the limit; the first refusal of a window, the one to tell the player about. */
    public static final int REFUSED = 1;
    /** Over the limit again in the same window: dropped without a message, so a flood gets no flood of answers. */
    public static final int REFUSED_SILENT = 2;

    private static final int WINDOW_TICKS = 20;

    //Per player: window start tick, requests in the window, refusals in the window
    private final Map<UUID, long[]> windows = new HashMap<>();

    /** Counts a request of this player at game time {@code now}: {@link #ALLOWED} or one of the refusals. */
    public int tryAcquire(UUID player, long now, int perSecond) {
        long[] window = windows.computeIfAbsent(player, id -> new long[]{now, 0, 0});
        if (now - window[0] >= WINDOW_TICKS || now < window[0]) {
            window[0] = now;
            window[1] = 0;
            window[2] = 0;
        }
        if (window[1] < perSecond) {
            window[1]++;
            return ALLOWED;
        }
        return window[2]++ == 0 ? REFUSED : REFUSED_SILENT;
    }

    public void forget(UUID player) {
        windows.remove(player);
    }
}
