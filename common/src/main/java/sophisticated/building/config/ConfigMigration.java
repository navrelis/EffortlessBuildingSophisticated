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

    /** The value to use: the new default when {@code stored} is the old default, else {@code stored}. */
    public static int migrated(int stored, int oldDefault, int newDefault) {
        return stored == oldDefault ? newDefault : stored;
    }

    /** Once per server run, before the config is sent to players. */
    public static void run() {
        if (done) return;
        done = true;
        boolean common = migrate(CommonConfig.maxBlocksPlacedAtOnce.creative, 10000)
                | migrate(CommonConfig.maxBlocksPerAxis.creative, 1000);
        boolean server = migrate(ServerConfig.validation.maxBlocksPlacedAtOnce, 10000);
        if (common) Services.CONFIG.save(CommonConfig.spec);
        if (server) Services.CONFIG.save(ServerConfig.spec);
    }

    public static void onServerStopped() {
        done = false;
    }

    private static boolean migrate(ConfigValue<Integer> value, int oldDefault) {
        int stored = value.get();
        int updated = migrated(stored, oldDefault, value.getDefault());
        if (updated == stored) return false;
        value.set(updated);
        SophisticatedBuilding.logger.info("Config {} was the old default {}, now the new default {}", value.getPath(), stored, updated);
        return true;
    }
}
