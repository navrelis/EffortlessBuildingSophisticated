package sophisticated.building.utilities;

import sophisticated.building.network.message.ServerSettingsPacket;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Client: what the server last told this player about its editable config (see {@link ServerSettingsPacket}): whether the
 * player may edit it and the current values by option path. Cleared when leaving the world or server.
 */
public final class ServerSettingsState {
    private static volatile boolean canEdit;
    private static volatile boolean canEditPermissionLevel;
    private static volatile Map<String, String> values = Collections.emptyMap();

    private ServerSettingsState() {
    }

    public static void apply(boolean canEdit, boolean canEditPermissionLevel, List<ServerSettingsPacket.Value> received) {
        Map<String, String> map = new HashMap<>();
        for (ServerSettingsPacket.Value value : received) {
            map.put(value.path(), value.value());
        }
        ServerSettingsState.values = Collections.unmodifiableMap(new HashMap<>(map));
        ServerSettingsState.canEdit = canEdit;
        ServerSettingsState.canEditPermissionLevel = canEditPermissionLevel;
    }

    public static void clear() {
        canEdit = false;
        canEditPermissionLevel = false;
        values = Collections.emptyMap();
    }

    public static boolean canEdit() {
        return canEdit;
    }

    public static boolean canEditPermissionLevel() {
        return canEditPermissionLevel;
    }

    /** The server's value of an option as text, or null if the server sent none. */
    public static String value(String path) {
        return values.get(path);
    }
}
