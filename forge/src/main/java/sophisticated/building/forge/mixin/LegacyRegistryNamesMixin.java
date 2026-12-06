package sophisticated.building.forge.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Registry lookups by name resolve the mod's old ids ({@code sophisticatedbuilding:*}, up to 5.2.0) to the new ones, so
 * items saved by an old version (inventories, chests, item frames: {@code ItemStack.of} reads them through the
 * registry wrapper, which asks {@code ForgeRegistry}) load as the renamed items. The aliases that
 * {@code ForgeLegacyIds} sets through the missing mappings remap exist only for worlds whose registry snapshot lists
 * the old names. Forge's own class and methods: no obfuscated names, no refmap.
 */
@Mixin(value = ForgeRegistry.class, remap = false)
abstract class LegacyRegistryNamesMixin {

    // Names only: the descriptors hold Minecraft classes, named differently at runtime (SRG) and in dev (Mojang). The
    // ordinal skips getValue(int), which has no ResourceLocation
    @ModifyVariable(method = {"getValue", "getRaw", "containsKey"}, at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private ResourceLocation effortlessbuildingexpanded$remapLegacyName(ResourceLocation name) {
        // Not LegacyIds.remap: this runs while Minecraft's classes load, before the mod classes are available to the registry
        if (name == null) return null;
        String namespace = name.getNamespace();
        return "sophisticatedbuilding".equals(namespace) || "effortlessbuildingremastered".equals(namespace)
                ? new ResourceLocation("effortlessbuildingexpanded", name.getPath()) : name;
    }
}
