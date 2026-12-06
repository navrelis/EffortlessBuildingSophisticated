package sophisticated.building.forge;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import sophisticated.building.ClientConfig;
import sophisticated.building.CommonConfig;
import sophisticated.building.LegacyIds;
import sophisticated.building.ServerConfig;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.forge.platform.ForgePlatformHelper;

/**
 * Forge entry point. Sophisticated Backpacks has no Forge build for Minecraft 1.19.4, so this loader ships no backpack
 * integration (the Building Upgrades stay placeholder items).
 */
@Mod(SophisticatedBuilding.MODID)
public class SophisticatedBuildingForge {

    public SophisticatedBuildingForge() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        // Fills the deferred registers, which must happen before they are registered to the mod bus.
        SophisticatedBuilding.init();

        modEventBus.addListener(PowerLevelCapability::register);

        ForgePlatformHelper.registerDeferredRegisters(modEventBus);
        ForgeNetworking.setupPackets();
        // Old item ids (up to 5.2.0) as aliases of the new ones
        modEventBus.addListener(EventPriority.LOWEST, ForgeLegacyIds::onRegister);

        // Register config (the SERVER config is per world; Forge syncs it to the clients). Up to 5.2.0 the files were
        // sophisticatedbuilding-<type>.toml; the per-world server config is copied by ServerLifecycleHooksMixin
        LegacyIds.copyConfigs(FMLPaths.CONFIGDIR.get(), ".toml");
        LegacyIds.copyConfigs(FMLPaths.GAMEDIR.get().resolve("defaultconfigs"), ".toml");
        ModLoadingContext context = ModLoadingContext.get();
        context.registerConfig(ModConfig.Type.COMMON, (ForgeConfigSpec) CommonConfig.spec);
        context.registerConfig(ModConfig.Type.SERVER, (ForgeConfigSpec) ServerConfig.spec);
        if (FMLEnvironment.dist.isClient()) {
            context.registerConfig(ModConfig.Type.CLIENT, (ForgeConfigSpec) ClientConfig.spec);
            SophisticatedBuildingForgeClient.onConstructorClient(modEventBus);
        }
    }
}
