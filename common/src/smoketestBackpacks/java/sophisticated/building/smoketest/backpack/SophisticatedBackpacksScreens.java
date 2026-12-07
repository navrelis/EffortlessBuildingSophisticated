package sophisticated.building.smoketest.backpack;

import net.minecraft.client.gui.screens.Screen;
import net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackScreen;

import javax.annotation.Nullable;

/**
 * {@link SmokeBackpackScreens} against the GUI API of Sophisticated Backpacks 1.16.5 (before Sophisticated Core: the
 * classes live in {@code net.p3pp3rf1y.sophisticatedbackpacks.client.gui}, the tabs sit in the screen's
 * {@code getUpgradeSettingsControl()}, one per upgrade with a settings container). That build has no on/off switch next
 * to the upgrade slots, so {@link #switchOffUpgrade} never finds one.
 */
public final class SophisticatedBackpacksScreens implements SmokeBackpackScreens {

    @Override
    public boolean isStorageScreen(@Nullable Screen screen) {
        return screen instanceof BackpackScreen;
    }

    @Override
    public int upgradeSettingsTabs(Screen screen) {
        return (int) ((BackpackScreen) screen).getUpgradeSettingsControl().children().stream()
                // the backpack's own settings tab is always there; only tabs of upgrades count
                .filter(tab -> !tab.getClass().getSimpleName().equals("BackpackSettingsTab")).count();
    }

    @Override
    public boolean switchOffUpgrade(Screen screen, int slot) {
        return false;
    }

    @Override
    public boolean hasUpgradeSwitch() {
        return false;
    }
}
