package sophisticated.building.forge;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.IForgeRegistryEntry;
import sophisticated.building.LegacyIds;
import sophisticated.building.SophisticatedBuilding;

/**
 * Worlds saved up to 5.2.0 list the mod's registry entries under the old id in their registry snapshot: each is
 * remapped to the entry of the same path under the new id (which also makes the old name an alias of the new one).
 * Lookups by name outside a saved snapshot are covered by {@code LegacyRegistryNamesMixin}.
 */
@Mod.EventBusSubscriber(modid = SophisticatedBuilding.MODID)
public final class ForgeLegacyIds {

    private ForgeLegacyIds() {
    }

    @SubscribeEvent
    public static void onMissingItems(RegistryEvent.MissingMappings<Item> event) {
        remap(event);
    }

    @SubscribeEvent
    public static void onMissingMenus(RegistryEvent.MissingMappings<MenuType<?>> event) {
        remap(event);
    }

    private static <T extends IForgeRegistryEntry<T>> void remap(RegistryEvent.MissingMappings<T> event) {
        // Forge 34 has no getMappings(modid): every missing mapping, the old namespace is filtered by remap
        for (RegistryEvent.MissingMappings.Mapping<T> mapping : event.getAllMappings()) {
            ResourceLocation newId = LegacyIds.remap(mapping.key);
            if (newId != mapping.key && mapping.registry.containsKey(newId)) {
                mapping.remap(mapping.registry.getValue(newId));
            }
        }
    }
}
