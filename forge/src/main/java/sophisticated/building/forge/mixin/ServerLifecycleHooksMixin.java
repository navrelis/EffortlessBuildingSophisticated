package sophisticated.building.forge.mixin;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.fmllegacy.server.ServerLifecycleHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sophisticated.building.LegacyIds;

/**
 * Copies a world's old server config ({@code serverconfig/sophisticatedbuilding-server.toml}, up to 5.2.0) to the new
 * name before Forge loads the server configs. No event fires before that load.
 */
@Mixin(value = ServerLifecycleHooks.class, remap = false)
abstract class ServerLifecycleHooksMixin {

    @Inject(method = "handleServerAboutToStart", at = @At("HEAD"))
    private static void effortlessbuildingremastered$copyLegacyServerConfig(MinecraftServer server, CallbackInfoReturnable<Boolean> cir) {
        LegacyIds.copyConfigs(server.getWorldPath(LevelResource.ROOT).resolve("serverconfig"), ".toml");
    }
}
