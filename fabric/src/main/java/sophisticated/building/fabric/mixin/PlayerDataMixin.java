package sophisticated.building.fabric.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sophisticated.building.LegacyIds;
import sophisticated.building.attachment.PowerLevel;
import sophisticated.building.fabric.FabricPlayerData;

/** The mod's per-player data on the player object, saved and loaded with the player (see {@link FabricPlayerData}). */
@Mixin(Player.class)
abstract class PlayerDataMixin implements FabricPlayerData.Holder {

    @Unique
    private PowerLevel effortlessbuildingremastered$powerLevel;
    @Unique
    private CompoundTag effortlessbuildingremastered$data = new CompoundTag();

    @Override
    public PowerLevel effortlessbuildingremastered$getPowerLevel() {
        return effortlessbuildingremastered$powerLevel;
    }

    @Override
    public void effortlessbuildingremastered$setPowerLevel(PowerLevel powerLevel) {
        effortlessbuildingremastered$powerLevel = powerLevel;
    }

    @Override
    public CompoundTag effortlessbuildingremastered$getData() {
        return effortlessbuildingremastered$data;
    }

    @Override
    public void effortlessbuildingremastered$setData(CompoundTag data) {
        effortlessbuildingremastered$data = data;
    }

    // Minecraft 1.21.6+: entities are saved through ValueOutput / ValueInput; the mod's data is one compound tag
    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void effortlessbuildingremastered$save(ValueOutput output, CallbackInfo ci) {
        CompoundTag tag = FabricPlayerData.save((Player) (Object) this);
        if (tag != null) output.store(FabricPlayerData.TAG, CompoundTag.CODEC, tag);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void effortlessbuildingremastered$load(ValueInput input, CallbackInfo ci) {
        // Up to 5.2.0 the data was saved under the old mod id
        FabricPlayerData.load((Player) (Object) this, input.read(FabricPlayerData.TAG, CompoundTag.CODEC)
                .or(() -> input.read(LegacyIds.OLD_MODID, CompoundTag.CODEC)).orElseGet(CompoundTag::new));
    }
}
