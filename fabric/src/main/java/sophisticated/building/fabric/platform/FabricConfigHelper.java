package sophisticated.building.fabric.platform;

import sophisticated.building.config.ConfigSpec;
import sophisticated.building.config.ConfigType;
import sophisticated.building.config.IConfigBuilder;
import sophisticated.building.config.ModConfigs;
import sophisticated.building.platform.services.IConfigHelper;

import java.util.Locale;

/**
 * Fabric config backend: one JSON file per type, {@code config/effortlessbuildingremastered-<type>.json}
 * (see {@link sophisticated.building.config.ModConfigs}).
 */
public final class FabricConfigHelper implements IConfigHelper {

    @Override
    public IConfigBuilder createBuilder(ConfigType type) {
        return new ConfigSpec.Builder(type.name().toLowerCase(Locale.ROOT));
    }

    @Override
    public void save(Object spec) {
        ModConfigs.save(ModConfigs.spec(spec));
    }

    @Override
    public void syncServerConfig(net.minecraft.server.MinecraftServer server) {
        for (net.minecraft.server.level.ServerPlayer player : server.getPlayerList().getPlayers()) {
            net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, sophisticated.building.network.message.ServerConfigSyncPacket.fromCurrent());
        }
    }
}
