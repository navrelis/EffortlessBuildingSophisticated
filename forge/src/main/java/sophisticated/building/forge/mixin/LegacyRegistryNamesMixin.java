package sophisticated.building.forge.mixin;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import sophisticated.building.LegacyIds;

/**
 * Holder lookups by name resolve the mod's old ids ({@code sophisticatedbuilding:*}, up to 5.2.0) to the new ones, so
 * items saved by an old version (inventories, chests, item frames: all decoded through {@code getHolder}) load as the
 * renamed items. Forge's registry wrapper answers {@code getHolder} from its own name map and ignores the registry's
 * aliases (which {@code ForgeLegacyIds} sets through the missing mappings remap and which cover {@code get}).
 */
@Mixin(targets = "net.minecraftforge.registries.NamespacedWrapper")
abstract class LegacyRegistryNamesMixin {

    @ModifyVariable(method = "getHolder(Lnet/minecraft/resources/ResourceLocation;)Ljava/util/Optional;", at = @At("HEAD"), argsOnly = true, remap = false)
    private ResourceLocation effortlessbuildingremastered$remapLegacyName(ResourceLocation name) {
        return LegacyIds.remap(name);
    }

    @ModifyVariable(method = "getHolder(Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;", at = @At("HEAD"), argsOnly = true, remap = false)
    private ResourceKey<Object> effortlessbuildingremastered$remapLegacyKey(ResourceKey<Object> key) {
        return LegacyIds.remap(key);
    }
}
