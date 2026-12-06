package sophisticated.building.neoforge.platform;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLLoader;
import net.minecraft.util.Prediction;
import net.neoforged.neoforge.registries.DeferredRegister;
import sophisticated.building.LegacyIds;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.attachment.PowerLevel;
import sophisticated.building.inventory.IItemHandler;
import sophisticated.building.inventory.ItemStackHandler;
import sophisticated.building.neoforge.NeoForgeAttachments;
import sophisticated.building.platform.services.IPlatformHelper;

import java.util.function.Function;
import java.util.function.Supplier;

public final class NeoForgePlatformHelper implements IPlatformHelper {

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SophisticatedBuilding.MODID);
    private static final DeferredRegister<MenuType<?>> CONTAINERS = DeferredRegister.create(BuiltInRegistries.MENU, SophisticatedBuilding.MODID);
    private static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SophisticatedBuilding.MODID);

    /** Registers the deferred registers filled by {@code SophisticatedBuilding}'s initialisation. */
    public static void registerDeferredRegisters(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        CONTAINERS.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
    }

    @Override
    public String getPlatformName() {
        return "NeoForge";
    }

    @Override
    public boolean isModLoaded(String modId) {
        try {
            // ModList is available after mod discovery; fall back to the loading mod list before that
            var modList = ModList.get();
            if (modList != null) {
                return modList.isLoaded(modId);
            }
            return FMLLoader.getCurrent().getLoadingModList().getModFileById(modId) != null;
        } catch (Exception e) {
            // If anything fails, assume not loaded
            return false;
        }
    }

    @Override
    public boolean isPhysicalClient() {
        return FMLEnvironment.getDist().isClient();
    }

    @Override
    public <T extends Item> Supplier<T> registerItem(String path, Function<Item.Properties, T> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, SophisticatedBuilding.asResource(path));
        // Items saved up to 5.2.0 under the old mod id load as this item
        LegacyIds.oldIds(path).forEach(old -> ITEMS.addAlias(old, key.identifier()));
        return ITEMS.register(path, () -> factory.apply(new Item.Properties().setId(key)));
    }

    @Override
    public Supplier<CreativeModeTab> registerCreativeTab(String path, Supplier<CreativeModeTab> tab) {
        return CREATIVE_MODE_TABS.register(path, tab);
    }

    @Override
    public <T extends AbstractContainerMenu> Supplier<MenuType<T>> registerMenu(String path, MenuType.MenuSupplier<T> factory) {
        return CONTAINERS.register(path, () -> new MenuType<>(factory, FeatureFlags.REGISTRY.allFlags()));
    }

    @Override
    public CreativeModeTab.Builder creativeTabBuilder() {
        return CreativeModeTab.builder();
    }

    @Override
    public PowerLevel getPowerLevel(Player player) {
        return player.getData(NeoForgeAttachments.POWER_LEVEL);
    }

    @Override
    public void setPowerLevel(Player player, PowerLevel powerLevel) {
        player.setData(NeoForgeAttachments.POWER_LEVEL, powerLevel);
    }

    @Override
    public boolean hasPowerLevel(Player player) {
        return player.hasData(NeoForgeAttachments.POWER_LEVEL);
    }

    @Override
    public CompoundTag getPersistentData(Player player) {
        return player.getPersistentData();
    }

    /**
     * The bag inventory in the bag's container component, the same data the bags' item capability exposes to other
     * mods (NeoForge 21.9+ replaced the item handler capability with the transfer API; the mod keeps its own
     * item handler view of the component, as on Fabric and Forge).
     */
    @Override
    public IItemHandler getBagInventory(ItemStack bag, int size) {
        return new ItemStackHandler.BagItemStackHandler(bag, size);
    }

    @Override
    public void giveItemToPlayer(Player player, ItemStack stack) {
        // NeoForge 26.3 removed ItemHandlerHelper#giveItemToPlayer: the vanilla equivalent (inventory, else dropped)
        player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
    }
}
