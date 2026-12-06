package sophisticated.building.fabric.mixin;

import net.minecraft.core.MappedRegistry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import sophisticated.building.LegacyIds;

/**
 * Registry lookups by name resolve the mod's old ids ({@code sophisticatedbuilding:*}, up to 5.2.0) to the new ones,
 * so items saved by an old version (inventories, chests, backpacks, item frames: all decoded through
 * {@code getHolder}) load as the renamed items. Fabric API for 1.21.1 has no registry aliases (NeoForge's
 * {@code addAlias}); this is the same lookup-time resolution.
 */
@Mixin(MappedRegistry.class)
abstract class LegacyRegistryNamesMixin {

    @ModifyVariable(method = {
            "getHolder(Lnet/minecraft/resources/ResourceLocation;)Ljava/util/Optional;",
            "get(Lnet/minecraft/resources/ResourceLocation;)Ljava/lang/Object;",
            "containsKey(Lnet/minecraft/resources/ResourceLocation;)Z"
    }, at = @At("HEAD"), argsOnly = true)
    private ResourceLocation effortlessbuildingremastered$remapLegacyName(ResourceLocation name) {
        return LegacyIds.remap(name);
    }

    @ModifyVariable(method = {
            "getHolder(Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;",
            "get(Lnet/minecraft/resources/ResourceKey;)Ljava/lang/Object;",
            "containsKey(Lnet/minecraft/resources/ResourceKey;)Z"
    }, at = @At("HEAD"), argsOnly = true)
    private ResourceKey<Object> effortlessbuildingremastered$remapLegacyKey(ResourceKey<Object> key) {
        return LegacyIds.remap(key);
    }
}
