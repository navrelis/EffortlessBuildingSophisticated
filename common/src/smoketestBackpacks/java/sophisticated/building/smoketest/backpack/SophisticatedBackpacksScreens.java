package sophisticated.building.smoketest.backpack;

import net.minecraft.client.gui.screens.Screen;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;

import javax.annotation.Nullable;

/**
 * {@link SmokeBackpackScreens} against the Sophisticated Core GUI API (same on the official NeoForge builds and the
 * Fabric port for 1.21.1): the storage screen's menu holds one upgrade container per upgrade with a settings tab, and
 * {@code setUpgradeEnabled} is what the on/off switch next to an upgrade slot calls.
 */
public final class SophisticatedBackpacksScreens implements SmokeBackpackScreens {

    @Override
    public boolean isStorageScreen(@Nullable Screen screen) {
        return screen instanceof StorageScreenBase<?>;
    }

    @Override
    public int upgradeSettingsTabs(Screen screen) {
        return ((StorageScreenBase<?>) screen).getMenu().getUpgradeContainers().size();
    }

    @Override
    public boolean switchOffUpgrade(Screen screen, int slot) {
        var menu = ((StorageScreenBase<?>) screen).getMenu();
        if (!menu.canDisableUpgrade(slot)) return false;
        menu.setUpgradeEnabled(slot, false);
        return true;
    }
}
