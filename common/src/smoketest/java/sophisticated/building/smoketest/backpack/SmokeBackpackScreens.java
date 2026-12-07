package sophisticated.building.smoketest.backpack;

import net.minecraft.client.gui.screens.Screen;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.ServiceLoader;

/**
 * Client side of the Sophisticated Backpacks fixture: finds the mod's widgets in a Sophisticated Backpacks storage
 * screen so the harness can click them where a player would. Implemented next to {@link SmokeBackpacks} in
 * {@code common/src/smoketestBackpacks} and registered in {@code META-INF/services}; a separate service because it
 * references client classes (only the client scenarios load it). Every method must run on the client thread.
 */
public interface SmokeBackpackScreens {

    /** The screens of this loader build, or empty when it has no Sophisticated Backpacks. */
    static Optional<SmokeBackpackScreens> find() {
        return ServiceLoader.load(SmokeBackpackScreens.class, SmokeBackpackScreens.class.getClassLoader()).findFirst();
    }

    /** A point on the screen in GUI coordinates. */
    record Point(double x, double y) {
    }

    /** The screen is a Sophisticated Backpacks storage screen (the backpack screen). */
    boolean isStorageScreen(@Nullable Screen screen);

    /** Number of upgrade settings tabs the storage screen shows (one per upgrade that has a settings container). */
    int upgradeSettingsTabs(Screen screen);

    /**
     * Switches the upgrade in the upgrade slot off the way the on/off switch next to the slot does; false when the
     * backpack offers no switch for that upgrade.
     */
    boolean switchOffUpgrade(Screen screen, int slot);

    /** False when this Sophisticated Backpacks build has no on/off switch next to the upgrade slots (before Sophisticated Core). */
    default boolean hasUpgradeSwitch() {
        return true;
    }
}
