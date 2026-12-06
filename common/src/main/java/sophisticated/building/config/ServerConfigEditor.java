package sophisticated.building.config;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import sophisticated.building.CommonConfig;
import sophisticated.building.ServerConfig;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.network.message.CommonConfigSyncPacket;
import sophisticated.building.network.message.ServerSettingsPacket;
import sophisticated.building.platform.Services;
import sophisticated.building.utilities.BalancePreset;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntPredicate;

/**
 * Edits the server's config at runtime for the {@code /ebr config} command and the Server Settings screen: both go through
 * {@link #set} / {@link #reset}, which check the permission, parse and range check the value, apply it, save the loader's
 * config file and tell the clients. The editable options are all of the common and server config.
 */
public final class ServerConfigEditor {
    /** Permission level needed to change {@link ServerConfig.Admin#configPermissionLevel} itself (the console has it). */
    public static final int ADMIN_LEVEL = 4;

    public static final class Entry {
        private final String path;
        private final ConfigValue<?> value;
        private final Object spec;

        public Entry(String path, ConfigValue<?> value, Object spec) {
            this.path = path;
            this.value = value;
            this.spec = spec;
        }

        public String path() { return path; }

        public ConfigValue<?> value() { return value; }

        public Object spec() { return spec; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Entry)) return false;
            Entry e = (Entry) o;
            return path.equals(e.path) && value.equals(e.value) && java.util.Objects.equals(spec, e.spec);
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hash(path, value, spec);
        }

        @Override
        public String toString() {
            return "Entry[path=" + path + ", value=" + value + ", spec=" + spec + "]";
        }
    }

    /** What happened: a translation key for the player and its arguments. */
    public static final class Outcome {
        private final boolean ok;
        private final String key;
        private final Object[] args;

        public Outcome(boolean ok, String key, Object... args) {
            this.ok = ok;
            this.key = key;
            this.args = args;
        }

        public boolean ok() { return ok; }

        public String key() { return key; }

        public Object[] args() { return args; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Outcome)) return false;
            Outcome e = (Outcome) o;
            return ok == e.ok && key.equals(e.key) && java.util.Arrays.equals(args, e.args);
        }

        @Override
        public int hashCode() {
            return 31 * java.util.Objects.hash(ok, key) + java.util.Arrays.hashCode(args);
        }

        @Override
        public String toString() {
            return "Outcome[ok=" + ok + ", key=" + key + ", args=" + java.util.Arrays.toString(args) + "]";
        }
    }

    private static List<Entry> entries;

    private ServerConfigEditor() {
    }

    /** Every editable option in definition order (common config, then server config). */
    public static synchronized List<Entry> entries() {
        if (entries == null) {
            List<Entry> found = new ArrayList<>();
            collect(CommonConfig.class, CommonConfig.spec, found);
            collect(ServerConfig.class, ServerConfig.spec, found);
            entries = java.util.Collections.unmodifiableList(new java.util.ArrayList<>(found));
        }
        return entries;
    }

    private static void collect(Class<?> holder, Object spec, List<Entry> into) {
        try {
            for (Field section : holder.getDeclaredFields()) {
                if (!Modifier.isStatic(section.getModifiers()) || section.getType().getEnclosingClass() != holder) continue;
                Object sectionObject = section.get(null);
                for (Field field : section.getType().getFields()) {
                    if (field.get(sectionObject) instanceof ConfigValue<?>) { ConfigValue<?> value = (ConfigValue<?>) field.get(sectionObject);
                        into.add(new Entry(value.getPath(), value, spec));
                    }
                }
            }
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot list the config of " + holder.getName(), e);
        }
    }

    public static Entry find(String path) {
        if (path == null || path.length() > ConfigEditing.MAX_KEY_LENGTH) return null;
        for (Entry entry : entries()) {
            if (entry.path().equals(path)) return entry;
        }
        return null;
    }

    /** The permission level needed to change this option. */
    public static int requiredLevel(Entry entry) {
        return entry.value() == ServerConfig.admin.configPermissionLevel ? ADMIN_LEVEL : ServerConfig.admin.configPermissionLevel.get();
    }

    /** Whether the permissions allow changing the options in general (the Server Settings screen shows then). */
    public static boolean canEdit(IntPredicate hasPermission) {
        return hasPermission.test(ServerConfig.admin.configPermissionLevel.get());
    }

    public static boolean canEditPermissionLevel(IntPredicate hasPermission) {
        return hasPermission.test(ADMIN_LEVEL);
    }

    /** Changes one option to the text's value. {@code hasPermission} answers "has the actor this permission level". */
    public static Outcome set(MinecraftServer server, IntPredicate hasPermission, String path, String text) {
        Entry entry = find(path);
        if (entry == null) return new Outcome(false, "effortlessbuildingexpanded.commands.config.unknown_key", shorten(path));
        if (!hasPermission.test(requiredLevel(entry))) {
            return new Outcome(false, "effortlessbuildingexpanded.commands.config.no_permission", requiredLevel(entry));
        }
        Object parsed;
        try {
            parsed = ConfigEditing.parse(entry.value(), text);
        } catch (ConfigEditing.Invalid e) {
            return new Outcome(false, e.key(), e.args());
        }
        return apply(server, entry, parsed);
    }

    public static Outcome reset(MinecraftServer server, IntPredicate hasPermission, String path) {
        Entry entry = find(path);
        if (entry == null) return new Outcome(false, "effortlessbuildingexpanded.commands.config.unknown_key", shorten(path));
        if (!hasPermission.test(requiredLevel(entry))) {
            return new Outcome(false, "effortlessbuildingexpanded.commands.config.no_permission", requiredLevel(entry));
        }
        return apply(server, entry, entry.value().getDefault());
    }

    /**
     * Changing an option a preset governs makes the preset custom first, with every option set to the value the preset
     * gave it, so nothing else changes.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void leavePreset(Entry changed) {
        if (!(changed.value() instanceof PresetValue) || ServerConfig.currentPreset().isCustom()) return;
        for (Entry entry : entries()) {
            if (entry.value() instanceof PresetValue) {
                PresetValue governed = (PresetValue) entry.value();
                governed.set(governed.get());
            }
        }
        ServerConfig.preset.preset.set(BalancePreset.CUSTOM.id());
        Services.CONFIG.save(CommonConfig.spec);
        Services.CONFIG.save(ServerConfig.spec);
    }

    private static Outcome apply(MinecraftServer server, Entry entry, Object parsed) {
        try {
            leavePreset(entry);
            ConfigEditing.apply(entry.value(), parsed);
            Services.CONFIG.save(entry.spec());
        } catch (IllegalStateException e) {
            // NeoForge/Forge: the config is not loaded (yet)
            return new Outcome(false, "effortlessbuildingexpanded.commands.config.not_loaded", entry.path());
        }
        SophisticatedBuilding.logger.info("Server config {} is now {}", entry.path(), ConfigEditing.format(parsed));
        onChanged(server);
        return new Outcome(true, "effortlessbuildingexpanded.commands.config.changed", entry.path(), ConfigEditing.format(parsed));
    }

    /** Tells every player the new values: the power level limits, the server config (Fabric; the other loaders sync it themselves) and the Server Settings data. */
    private static void onChanged(MinecraftServer server) {
        Services.CONFIG.syncServerConfig(server);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            Services.NETWORK.sendToPlayer(player, CommonConfigSyncPacket.fromCurrent());
            sendSettings(player);
        }
    }

    public static void sendSettings(ServerPlayer player) {
        IntPredicate permission = player.createCommandSourceStack()::hasPermission;
        Services.NETWORK.sendToPlayer(player, ServerSettingsPacket.forPlayer(canEdit(permission), canEditPermissionLevel(permission)));
    }

    private static String shorten(String text) {
        return text == null ? "" : text.length() <= ConfigEditing.MAX_KEY_LENGTH ? text : text.substring(0, ConfigEditing.MAX_KEY_LENGTH) + "...";
    }
}
