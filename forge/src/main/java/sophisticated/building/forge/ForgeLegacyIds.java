package sophisticated.building.forge;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.MissingMappingsEvent;
import net.minecraftforge.registries.RegisterEvent;
import sophisticated.building.LegacyIds;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.forge.mixin.ForgeRegistryAccessor;

import java.util.List;

/**
 * Worlds saved up to 5.2.0 have the mod's items under the old id: every item gets its old name as a registry alias
 * (through {@link ForgeRegistryAccessor}; Forge 1.19.2 reads item stacks through {@code Registry.get(ResourceLocation)}, which resolves aliases), and the
 * old names in a world's registry snapshot are remapped to the entry of the same path under the new id.
 */
@Mod.EventBusSubscriber(modid = SophisticatedBuilding.MODID)
public final class ForgeLegacyIds {

    private ForgeLegacyIds() {
    }

    /** Mod bus, lowest priority: after the mod's deferred registers have registered their items. */
    @SuppressWarnings("unchecked")
    public static void onRegister(RegisterEvent event) {
        if (event.getRegistryKey().equals(Registry.ITEM_REGISTRY)) {
            ForgeRegistry<Item> items = (ForgeRegistry<Item>) (Object) event.getForgeRegistry();
            for (ResourceLocation id : List.copyOf(items.getKeys())) {
                if (id.getNamespace().equals(SophisticatedBuilding.MODID)) {
                    for (ResourceLocation old : LegacyIds.oldIds(id.getPath())) ((ForgeRegistryAccessor) items).effortlessbuildingexpanded$addAlias(old, id);
                }
            }
        }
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
