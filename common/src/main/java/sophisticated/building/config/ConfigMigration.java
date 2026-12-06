package sophisticated.building.config;

import sophisticated.building.CommonConfig;
import sophisticated.building.ServerConfig;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.platform.Services;

/**
 * Config files written before 7.0.0 hold the old creative build limits as if the player had chosen them. A value that
 * still equals the old default is moved to the new default, once (it no longer equals the old one afterwards).
 */
public final class ConfigMigration {

    private static boolean done = false;

    private ConfigMigration() {
    }

    /** The config version that holds the 7.0.0 defaults. */
    public static final int VERSION = 7;

    /**
     * The value to use: the new default when the file is older than {@link #VERSION} and {@code stored} is the old
     * default, else {@code stored} (a file of this version keeps what the admin chose, whatever it is).
     */
    public static int migrated(int stored, int oldDefault, int newDefault, int fileVersion) {
        return fileVersion < VERSION && stored == oldDefault ? newDefault : stored;
    }

    /** Once per server run, before the config is sent to players. */
    public static void run() {
        if (done) return;
        done = true;
        if (CommonConfig.configVersion.get() < VERSION) {
            migrate(CommonConfig.maxBlocksPlacedAtOnce.creative, 10000, CommonConfig.configVersion.get());
            migrate(CommonConfig.maxBlocksPerAxis.creative, 1000, CommonConfig.configVersion.get());
            CommonConfig.configVersion.set(VERSION);
            Services.CONFIG.save(CommonConfig.spec);
        }
        if (ServerConfig.configVersion.get() < VERSION) {
            migrate(ServerConfig.validation.maxBlocksPlacedAtOnce, 10000, ServerConfig.configVersion.get());
            ServerConfig.configVersion.set(VERSION);
            Services.CONFIG.save(ServerConfig.spec);
        }
    }

    public static void onServerStopped() {
        done = false;
    }

    private static void migrate(ConfigValue<Integer> value, int oldDefault, int fileVersion) {
        int stored = value.get();
        int updated = migrated(stored, oldDefault, value.getDefault(), fileVersion);
        if (updated == stored) return;
        value.set(updated);
        SophisticatedBuilding.logger.info("Config {} was the old default {}, now the new default {}", value.getPath(), stored, updated);
    }
}
