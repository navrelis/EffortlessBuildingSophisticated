package sophisticated.building.forge.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.CapabilityDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import sophisticated.building.LegacyIds;

/**
 * Capabilities saved up to 5.2.0 are keyed by the old mod id (the player's {@code sophisticatedbuilding:power_level}
 * in {@code ForgeCaps}): their keys are renamed before the capabilities read them, so only the new key is written back.
 */
@Mixin(value = CapabilityDispatcher.class, remap = false)
abstract class CapabilityDispatcherMixin {

    // Name only (the descriptor holds a Minecraft class, named differently at runtime and in dev); the ordinal skips the
    // bridge deserializeNBT(Tag)
    @ModifyVariable(method = "deserializeNBT", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private CompoundTag effortlessbuildingremastered$renameLegacyKeys(CompoundTag nbt) {
        LegacyIds.renameKeys(nbt);
        return nbt;
    }
}
