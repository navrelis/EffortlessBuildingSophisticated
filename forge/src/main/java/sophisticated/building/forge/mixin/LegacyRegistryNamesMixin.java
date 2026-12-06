package sophisticated.building.forge.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import sophisticated.building.LegacyIds;

/**
 * Registry lookups by name resolve the mod's old ids ({@code sophisticatedbuilding:*}, up to 5.2.0) to the new ones, so
 * items saved by an old version (inventories, chests, item frames: {@code ItemStack.of} reads them through the
 * registry wrapper, which asks {@code ForgeRegistry}) load as the renamed items. The aliases that
 * {@code ForgeLegacyIds} sets through the missing mappings remap exist only for worlds whose registry snapshot lists
 * the old names. Forge's own class and methods: no obfuscated names, no refmap.
 */
@Mixin(value = ForgeRegistry.class, remap = false)
abstract class LegacyRegistryNamesMixin {

    @ModifyVariable(method = {"getValue(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraftforge/registries/IForgeRegistryEntry;",
            "getRaw(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraftforge/registries/IForgeRegistryEntry;",
            "containsKey(Lnet/minecraft/resources/ResourceLocation;)Z"}, at = @At("HEAD"), argsOnly = true)
    private ResourceLocation effortlessbuildingremastered$remapLegacyName(ResourceLocation name) {
        return LegacyIds.remap(name);
    }
}
