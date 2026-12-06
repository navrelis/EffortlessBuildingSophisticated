package sophisticated.building.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterGuiOverlaysEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.overlay.VanillaGuiOverlay;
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
        modEventBus.addListener(SophisticatedBuildingNeoForgeClient::registerGuiOverlays);
    }

    public static void registerGuiOverlays(RegisterGuiOverlaysEvent event) {
        MaterialCostOverlay overlay = new MaterialCostOverlay();
        event.registerAbove(VanillaGuiOverlay.CROSSHAIR.id(), SophisticatedBuilding.asResource("material_cost_overlay"),
                (gui, guiGraphics, partialTick, screenWidth, screenHeight) -> overlay.render(guiGraphics, partialTick));
    }

    public static void registerMenuScreens(final RegisterMenuScreensEvent event) {
        event.register(SophisticatedBuilding.RANDOMIZER_BAG_CONTAINER.get(), RandomizerBagScreen::new);
        event.register(SophisticatedBuilding.GOLDEN_RANDOMIZER_BAG_CONTAINER.get(), GoldenRandomizerBagScreen::new);
        event.register(SophisticatedBuilding.DIAMOND_RANDOMIZER_BAG_CONTAINER.get(), DiamondRandomizerBagScreen::new);
        event.register(SophisticatedBuilding.OMEGA_RANDOMIZER_BAG_CONTAINER.get(), OmegaRandomizerBagScreen::new);
    }

    public static void registerKeyMappings(final RegisterKeyMappingsEvent event) {
        // Register keybindings for mod controls
        for (var keyBinding : ClientEvents.keyBindings) {
            event.register(keyBinding);
        }
    }
}
