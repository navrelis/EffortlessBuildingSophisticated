package sophisticated.building.smoketest.backpack;

import net.minecraft.client.gui.screens.Screen;
import net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackScreen;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContainer;

import javax.annotation.Nullable;

/**
 * {@link SmokeBackpackScreens} against the Sophisticated Backpacks 1.18 GUI API. This copy is the one of forge-1.18:
 * Sophisticated Backpacks 1.18 has no Sophisticated Core, the storage screen is {@link BackpackScreen} and its menu
 * is a {@link BackpackContainer} that holds one upgrade container per upgrade with a settings tab.
 */
public final class SophisticatedBackpacksScreens implements SmokeBackpackScreens {

    @Override
    public boolean isStorageScreen(@Nullable Screen screen) {
        return screen instanceof BackpackScreen;
    }

    @Override
    public int upgradeSettingsTabs(Screen screen) {
        return ((BackpackScreen) screen).getMenu().getUpgradeContainers().size();
    }

    @Override
    public boolean switchOffUpgrade(Screen screen, int slot) {
        BackpackContainer menu = ((BackpackScreen) screen).getMenu();
        if (!menu.canDisableUpgrade(slot)) return false;
        menu.setUpgradeEnabled(slot, false);
        return true;
    }
}
