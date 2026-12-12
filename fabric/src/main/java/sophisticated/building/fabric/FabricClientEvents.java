package sophisticated.building.fabric;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import sophisticated.building.ClientEvents;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.client.gui.MaterialCostOverlay;
import sophisticated.building.config.ModConfigs;
import sophisticated.building.gui.DiamondRandomizerBagScreen;
import sophisticated.building.gui.GoldenRandomizerBagScreen;
import sophisticated.building.gui.OmegaRandomizerBagScreen;
import sophisticated.building.gui.RandomizerBagScreen;
import sophisticated.building.render.RenderHandler;

public final class FabricClientEvents {
    private static Screen lastScreen;
    private static ClientLevel lastWorld;
    private static final MaterialCostOverlay MATERIAL_COST_OVERLAY = new MaterialCostOverlay();

    private FabricClientEvents() {
    }

    public static void register() {
        registerKeyMappings();
        registerMenuScreens();
        registerLifecycleEvents();
        registerRenderEvents();

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            ClientEvents.onLoggingOut();
            // Drop the values synced from the server we just left.
            ModConfigs.restoreLocalServer();
        });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> client.execute(ClientEvents::onLoggingIn));
    }

    private static void registerKeyMappings() {
        for (var keyBinding : ClientEvents.keyBindings) {
            KeyMappingHelper.registerKeyMapping(keyBinding);
        }
    }

    private static void registerMenuScreens() {
        registerMenuScreen(SophisticatedBuilding.RANDOMIZER_BAG_CONTAINER.get(), RandomizerBagScreen::new);
        registerMenuScreen(SophisticatedBuilding.GOLDEN_RANDOMIZER_BAG_CONTAINER.get(), GoldenRandomizerBagScreen::new);
        registerMenuScreen(SophisticatedBuilding.DIAMOND_RANDOMIZER_BAG_CONTAINER.get(), DiamondRandomizerBagScreen::new);
        registerMenuScreen(SophisticatedBuilding.OMEGA_RANDOMIZER_BAG_CONTAINER.get(), OmegaRandomizerBagScreen::new);
    }

    // MenuScreens.register is private since 26.4; screens are entries of a client registry.
    private static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void registerMenuScreen(
            MenuType<M> type, MenuScreens.ScreenConstructor<M, U> factory) {
        Registry.register(BuiltInClientRegistries.MENU_SCREEN,
                ResourceKey.create(ClientRegistries.MENU_SCREEN, BuiltInRegistries.MENU.getKey(type)), factory);
    }

    private static void registerLifecycleEvents() {
        ClientTickEvents.START_CLIENT_TICK.register(client -> ClientEvents.onClientTickPre());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ClientEvents.onClientTickPost();
            ClientEvents.onKeyPress();
            sophisticated.building.create.events.ClientEvents.onTick();

            // Fabric has no screen opening event: detect the change once per tick.
            Screen currentScreen = client.gui.screen();
            if (currentScreen != lastScreen) {
                if (currentScreen != null) {
                    ClientEvents.onGuiOpen(currentScreen);
                }
                lastScreen = currentScreen;
            }
        });

        ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register((client, world) -> {
            if (lastWorld != null && lastWorld != world) {
                sophisticated.building.create.events.ClientEvents.onUnloadWorld(lastWorld);
            }
            if (world != null) {
                sophisticated.building.create.events.ClientEvents.onLoadWorld(world);
            }
            lastWorld = world;
        });
    }

    private static void registerRenderEvents() {
        // Block previews, mirror/array lines, ghost blocks and outlines: Minecraft 26.2 has no immediate drawing in the
        // level render any more, so they are submitted with the level's other geometry (Fabric API for 26.2: while the
        // submits are collected) and drawn by the game in its feature phases.
        LevelRenderEvents.COLLECT_SUBMITS.register(context ->
                RenderHandler.onSubmitLevel(context.poseStack(), context.submitNodeCollector()));

        // Last HUD element, where the deprecated HudRenderCallback drew (Fabric API for 1.21.6+).
        HudElementRegistry.addLast(SophisticatedBuilding.asResource("hud"), guiGraphics -> {
            RenderHandler.onRenderGui(guiGraphics);
            MATERIAL_COST_OVERLAY.extractRenderState(guiGraphics, DeltaTracker.ZERO);
        });
    }
}
