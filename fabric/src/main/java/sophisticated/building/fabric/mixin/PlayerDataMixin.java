package sophisticated.building.fabric.mixin;

import java.util.Optional;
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
    private PowerLevel effortlessbuildingexpanded$powerLevel;
    @Unique
    private CompoundTag effortlessbuildingexpanded$data = new CompoundTag();

    @Override
    public PowerLevel effortlessbuildingexpanded$getPowerLevel() {
        return effortlessbuildingexpanded$powerLevel;
    }

    @Override
    public void effortlessbuildingexpanded$setPowerLevel(PowerLevel powerLevel) {
        effortlessbuildingexpanded$powerLevel = powerLevel;
    }

    @Override
    public CompoundTag effortlessbuildingexpanded$getData() {
        return effortlessbuildingexpanded$data;
    }

    @Override
    public void effortlessbuildingexpanded$setData(CompoundTag data) {
        effortlessbuildingexpanded$data = data;
    }

    // Minecraft 1.21.6+: entities are saved through ValueOutput / ValueInput; the mod's data is one compound tag
    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void effortlessbuildingexpanded$save(ValueOutput output, CallbackInfo ci) {
        CompoundTag tag = FabricPlayerData.save((Player) (Object) this);
        if (tag != null) output.store(FabricPlayerData.TAG, CompoundTag.CODEC, tag);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void effortlessbuildingexpanded$load(ValueInput input, CallbackInfo ci) {
        // Older versions saved the data under an old mod id (newest first)
        Optional<CompoundTag> saved = input.read(FabricPlayerData.TAG, CompoundTag.CODEC);
        for (int i = LegacyIds.OLD_MODIDS.size() - 1; i >= 0 && saved.isEmpty(); i--) {
            saved = input.read(LegacyIds.OLD_MODIDS.get(i), CompoundTag.CODEC);
        }
        FabricPlayerData.load((Player) (Object) this, saved.orElseGet(CompoundTag::new));
    }
}
