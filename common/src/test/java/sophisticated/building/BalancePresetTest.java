package sophisticated.building;

import org.junit.jupiter.api.Test;
import sophisticated.building.utilities.BalancePreset;
import sophisticated.building.utilities.BalancePreset.Limit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BalancePresetTest {

    private static int[] row(BalancePreset preset, Limit limit) {
        return new int[]{preset.limit(limit, 0), preset.limit(limit, 1), preset.limit(limit, 2), preset.limit(limit, 3)};
    }

    private static void assertRow(int[] expected, BalancePreset preset, Limit limit) {
        assertEquals(java.util.Arrays.toString(expected), java.util.Arrays.toString(row(preset, limit)), preset + " " + limit);
    }

    @Test
    void balancedIsTheNewLevelTable() {
        assertRow(new int[]{8, 16, 32, 48}, BalancePreset.BALANCED, Limit.REACH);
        assertRow(new int[]{256, 512, 1024, 2048}, BalancePreset.BALANCED, Limit.BLOCKS);
        assertRow(new int[]{16, 32, 48, 64}, BalancePreset.BALANCED, Limit.AXIS);
        assertRow(new int[]{32, 64, 96, 128}, BalancePreset.BALANCED, Limit.MIRROR);
    }

    @Test
    void hardcoreIsTheOldLevelTable() {
        assertRow(new int[]{0, 8, 16, 32}, BalancePreset.HARDCORE, Limit.REACH);
        assertRow(new int[]{128, 256, 512, 2048}, BalancePreset.HARDCORE, Limit.BLOCKS);
        assertRow(new int[]{8, 16, 24, 32}, BalancePreset.HARDCORE, Limit.AXIS);
        assertRow(new int[]{16, 32, 48, 64}, BalancePreset.HARDCORE, Limit.MIRROR);
    }

    @Test
    void casualGivesEveryLevelTheLimitsOfLevelThree() {
        for (Limit limit : Limit.values()) {
            int top = BalancePreset.BALANCED.limit(limit, 3);
            for (int level = 0; level <= 3; level++) {
                assertEquals(top, BalancePreset.CASUAL.limit(limit, level), limit + " at level " + level);
            }
        }
        assertEquals(48, BalancePreset.CASUAL.limit(Limit.REACH, 0));
        assertEquals(2048, BalancePreset.CASUAL.limit(Limit.BLOCKS, 0));
    }

    @Test
    void levelsNeverShrink() {
        for (BalancePreset preset : new BalancePreset[]{BalancePreset.CASUAL, BalancePreset.BALANCED, BalancePreset.HARDCORE}) {
            for (Limit limit : Limit.values()) {
                for (int level = 1; level <= 3; level++) {
                    assertTrue(preset.limit(limit, level) >= preset.limit(limit, level - 1), preset + " " + limit + " level " + level);
                }
            }
        }
    }

    @Test
    void survivalValuesOfTheThreePresets() {
        assertEquals(1.0, BalancePreset.CASUAL.durabilityMultiplier);
        assertEquals(1.5, BalancePreset.BALANCED.durabilityMultiplier);
        assertEquals(3.0, BalancePreset.HARDCORE.durabilityMultiplier);
        assertEquals(0.005, BalancePreset.CASUAL.exhaustionPerBlock);
        assertEquals(0.01, BalancePreset.BALANCED.exhaustionPerBlock);
        assertEquals(0.03, BalancePreset.HARDCORE.exhaustionPerBlock);
        assertEquals(0, BalancePreset.CASUAL.minFoodLevel);
        assertEquals(6, BalancePreset.BALANCED.minFoodLevel);
        assertEquals(10, BalancePreset.HARDCORE.minFoodLevel);
        assertTrue(BalancePreset.CASUAL.survivalReplace);
        assertTrue(BalancePreset.BALANCED.survivalReplace);
        assertFalse(BalancePreset.HARDCORE.survivalReplace);
    }

    @Test
    void byNameIsCaseInsensitiveAndFallsBackToBalanced() {
        assertEquals(BalancePreset.CASUAL, BalancePreset.byName("casual"));
        assertEquals(BalancePreset.HARDCORE, BalancePreset.byName("HardCore"));
        assertEquals(BalancePreset.CUSTOM, BalancePreset.byName("custom"));
        assertEquals(BalancePreset.BALANCED, BalancePreset.byName("nightmare"));
        assertEquals(BalancePreset.BALANCED, BalancePreset.byName(null));
        assertEquals(BalancePreset.byName(BalancePreset.DEFAULT_NAME), BalancePreset.BALANCED);
        for (BalancePreset preset : BalancePreset.values()) {
            assertEquals(preset, BalancePreset.byName(preset.id()));
        }
        assertTrue(BalancePreset.CUSTOM.isCustom());
        assertFalse(BalancePreset.BALANCED.isCustom());
    }
}
