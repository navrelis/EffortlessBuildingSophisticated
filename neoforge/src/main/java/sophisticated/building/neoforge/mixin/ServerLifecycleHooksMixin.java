package sophisticated.building.neoforge.mixin;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sophisticated.building.LegacyIds;

/**
 * Copies a world's old server config override ({@code serverconfig/sophisticatedbuilding-server.toml}, up to 5.2.0)
 * to the new name before NeoForge loads the server configs. No event fires before that load.
 */
@Mixin(ServerLifecycleHooks.class)
abstract class ServerLifecycleHooksMixin {

    @Inject(method = "handleServerAboutToStart", at = @At("HEAD"), remap = false)
    private static void effortlessbuildingremastered$copyLegacyServerConfig(MinecraftServer server, CallbackInfo ci) {
        LegacyIds.copyConfigs(server.getWorldPath(LevelResource.ROOT).resolve("serverconfig"), ".toml");
    }
}
