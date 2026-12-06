package sophisticated.building.fabric;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.config.ConfigMigration;
import sophisticated.building.config.ConfigMigration;
import sophisticated.building.config.ModConfigs;

/**
 * Sophisticated Backpacks has no Fabric build for this Minecraft version, so this loader ships no
 * backpack integration (the Building Upgrades stay placeholder items).
 */
public final class FabricBootstrap {
    private static final Logger LOGGER = LogManager.getLogger(SophisticatedBuilding.MODID);

    private FabricBootstrap() {
    }

    public static void initializeCommon() {
        LOGGER.info("Initializing Effortless Building Expanded for Fabric");
        ModConfigs.loadCommonAndServer();
        // Re-read so edits to the server config between singleplayer worlds take effect. Migrated right after, before any
        // player joins: the join sends the config to the client, which in singleplayer shares these static values.
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            ModConfigs.loadServer();
            ConfigMigration.run();
        });
        SophisticatedBuilding.init();
        FabricNetworking.setupCommon();
        FabricCommonEvents.register();
    }

    public static void initializeClient() {
        LOGGER.info("Initializing Effortless Building Expanded Fabric client hooks");
        ModConfigs.loadClient();
        FabricClientNetworking.setupClient();
        FabricClientEvents.register();
    }
}
