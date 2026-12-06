package sophisticated.building.fabric.mixin;

import net.minecraft.core.MappedRegistry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import sophisticated.building.LegacyIds;

/**
 * Registry lookups by name resolve the mod's old ids ({@code sophisticatedbuilding:*}, up to 5.2.0) to the new ones,
 * so items saved by an old version (inventories, chests, backpacks, item frames: all decoded through
 * {@code get}) load as the renamed items: the same lookup-time resolution as NeoForge's registry aliases
 * ({@code addAlias}).
 */
@Mixin(MappedRegistry.class)
abstract class LegacyRegistryNamesMixin {

    @ModifyVariable(method = {
            "get(Lnet/minecraft/resources/Identifier;)Ljava/util/Optional;",
            "getValue(Lnet/minecraft/resources/Identifier;)Ljava/lang/Object;",
            "containsKey(Lnet/minecraft/resources/Identifier;)Z"
    }, at = @At("HEAD"), argsOnly = true)
    private Identifier effortlessbuildingremastered$remapLegacyName(Identifier name) {
        return LegacyIds.remap(name);
    }

    @ModifyVariable(method = {
            "get(Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;",
            "getValue(Lnet/minecraft/resources/ResourceKey;)Ljava/lang/Object;",
            "containsKey(Lnet/minecraft/resources/ResourceKey;)Z"
    }, at = @At("HEAD"), argsOnly = true)
    private ResourceKey<Object> effortlessbuildingremastered$remapLegacyKey(ResourceKey<Object> key) {
        return LegacyIds.remap(key);
    }
}
