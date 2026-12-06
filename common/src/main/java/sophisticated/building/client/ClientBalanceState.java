package sophisticated.building.client;

/**
 * Client-side holder for the player's balanced breaking state, populated only by {@code BalanceStatePacket} from the
 * server (login, respawn, dimension change, refused balanced operations, and when the server's effective setting
 * changes). Cleared when leaving the world or server.
 * No loader imports - callable from common client code on either loader.
 */
public class ClientBalanceState {
    private static volatile boolean active = false;

    private ClientBalanceState() {
    }

    public static void set(boolean newActive) {
        active = newActive;
    }

    /** Whether balanced breaking is on for this player's server (game mode not considered). */
    public static boolean isActive() {
        return active;
    }

    public static void clear() {
        active = false;
    }
}
