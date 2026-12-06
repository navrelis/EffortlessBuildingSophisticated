package sophisticated.building.fabric.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sophisticated.building.fabric.FabricCommonEvents;
import sophisticated.building.fabric.FabricPlayerData;

/**
 * Dimension changes on Minecraft 1.16.3, where Fabric API 0.25.0 has no ServerEntityWorldChangeEvents (see
 * {@link FabricCommonEvents}): through a portal (changeDimension) or a cross-dimension teleport (teleportTo), like
 * AFTER_PLAYER_CHANGE_WORLD of later Fabric API versions. Fired only when the player's level really changed. Also the
 * player data copy of ServerPlayerEvents.COPY_FROM (restoreFrom).
 */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {

    @Unique
    private ServerLevel effortlessbuildingremastered$originLevel;

    @Inject(method = "changeDimension", at = @At("HEAD"))
    private void effortlessbuildingremastered$beforeChangeDimension(ServerLevel destination, CallbackInfoReturnable<Entity> cir) {
        effortlessbuildingremastered$originLevel = self().getLevel();
    }

    @Inject(method = "changeDimension", at = @At("RETURN"))
    private void effortlessbuildingremastered$afterChangeDimension(ServerLevel destination, CallbackInfoReturnable<Entity> cir) {
        effortlessbuildingremastered$fireIfLevelChanged();
    }

    @Inject(method = "teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDFF)V", at = @At("HEAD"))
    private void effortlessbuildingremastered$beforeTeleport(ServerLevel destination, double x, double y, double z, float yRot, float xRot, CallbackInfo ci) {
        effortlessbuildingremastered$originLevel = self().getLevel();
    }

    @Inject(method = "teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDFF)V", at = @At("RETURN"))
    private void effortlessbuildingremastered$afterTeleport(ServerLevel destination, double x, double y, double z, float yRot, float xRot, CallbackInfo ci) {
        effortlessbuildingremastered$fireIfLevelChanged();
    }

    // Death, respawn and leaving the End build a new player object from the old one (PlayerList.respawn calls this):
    // it takes over the mod's data, where ServerPlayerEvents.COPY_FROM of later Fabric API versions fires
    @Inject(method = "restoreFrom", at = @At("TAIL"))
    private void effortlessbuildingremastered$afterRestoreFrom(ServerPlayer oldPlayer, boolean alive, CallbackInfo ci) {
        FabricPlayerData.copy(oldPlayer, self());
    }

    @Unique
    private void effortlessbuildingremastered$fireIfLevelChanged() {
        ServerLevel origin = effortlessbuildingremastered$originLevel;
        effortlessbuildingremastered$originLevel = null;
        if (origin != null && origin != self().getLevel()) {
            FabricCommonEvents.onPlayerChangedWorld(self());
        }
    }

    @Unique
    private ServerPlayer self() {
        return (ServerPlayer) (Object) this;
    }
}
