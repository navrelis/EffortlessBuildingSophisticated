package sophisticated.building.forge;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.MissingMappingsEvent;
import sophisticated.building.LegacyIds;
import sophisticated.building.SophisticatedBuilding;

/**
 * Worlds saved up to 5.2.0 list the mod's registry entries under the old id in their registry snapshot: each is
 * remapped to the entry of the same path under the new id (which also makes the old name an alias of the new one).
 * Holder lookups by name, which ignore those aliases, are covered by {@code LegacyRegistryNamesMixin}.
 */
@Mod.EventBusSubscriber(modid = SophisticatedBuilding.MODID)
public final class ForgeLegacyIds {

    private ForgeLegacyIds() {
    }

    @SubscribeEvent
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void onMissingMappings(MissingMappingsEvent event) {
        remap(event, (ResourceKey) event.getKey());
    }

    private static <T> void remap(MissingMappingsEvent event, ResourceKey<? extends Registry<T>> registryKey) {
        for (String oldModId : LegacyIds.OLD_MODIDS) {
            for (MissingMappingsEvent.Mapping<T> mapping : event.getMappings(registryKey, oldModId)) {
                ResourceLocation newId = LegacyIds.remap(mapping.getKey());
                if (mapping.getRegistry().containsKey(newId)) {
                    mapping.remap(mapping.getRegistry().getValue(newId));
                }
            }
        }
    }
}
