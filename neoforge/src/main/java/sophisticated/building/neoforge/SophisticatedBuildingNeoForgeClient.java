package sophisticated.building.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
import net.neoforged.neoforge.registries.RegisterEvent;
import sophisticated.building.ClientEvents;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.client.gui.MaterialCostOverlay;
import sophisticated.building.gui.DiamondRandomizerBagScreen;
import sophisticated.building.gui.GoldenRandomizerBagScreen;
import sophisticated.building.gui.OmegaRandomizerBagScreen;
import sophisticated.building.gui.RandomizerBagScreen;

/**
 * Client registrations on the mod event bus.
 */
public class SophisticatedBuildingNeoForgeClient {

    public static void onConstructorClient(IEventBus modEventBus) {
        modEventBus.addListener(SophisticatedBuildingNeoForgeClient::registerMenuScreens);
        modEventBus.addListener(SophisticatedBuildingNeoForgeClient::registerKeyMappings);
        modEventBus.addListener(SophisticatedBuildingNeoForgeClient::registerHudLayers);
    }

    public static void registerHudLayers(RegisterHudLayersEvent event) {
        MaterialCostOverlay materialCostOverlay = new MaterialCostOverlay();
        event.registerAbove(VanillaHudLayers.CROSSHAIR, SophisticatedBuilding.asResource("material_cost_overlay"),
                guiGraphics -> materialCostOverlay.extractRenderState(guiGraphics, DeltaTracker.ZERO));
    }

    // Menu screens are entries of a client registry since 26.4.
    public static void registerMenuScreens(final RegisterEvent event) {
        if (!ClientRegistries.MENU_SCREEN.equals(event.getRegistryKey())) return;
        registerMenuScreen(event, SophisticatedBuilding.RANDOMIZER_BAG_CONTAINER.get(), RandomizerBagScreen::new);
        registerMenuScreen(event, SophisticatedBuilding.GOLDEN_RANDOMIZER_BAG_CONTAINER.get(), GoldenRandomizerBagScreen::new);
        registerMenuScreen(event, SophisticatedBuilding.DIAMOND_RANDOMIZER_BAG_CONTAINER.get(), DiamondRandomizerBagScreen::new);
        registerMenuScreen(event, SophisticatedBuilding.OMEGA_RANDOMIZER_BAG_CONTAINER.get(), OmegaRandomizerBagScreen::new);
    }

    private static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void registerMenuScreen(
            RegisterEvent event, MenuType<M> type, MenuScreens.ScreenConstructor<M, U> factory) {
        event.register(ClientRegistries.MENU_SCREEN, BuiltInRegistries.MENU.getKey(type), () -> factory);
    }

    public static void registerKeyMappings(final RegisterKeyMappingsEvent event) {
        event.registerCategory(ClientEvents.KEY_CATEGORY);
        // Register keybindings for mod controls
        for (var keyBinding : ClientEvents.keyBindings) {
            event.register(keyBinding);
        }
    }
}
