package sophisticated.building;

import org.junit.jupiter.api.Test;
import sophisticated.building.config.ConfigValue;
import sophisticated.building.config.PresetValue;
import sophisticated.building.utilities.BalancePreset;
import sophisticated.building.utilities.BalancePreset.Limit;

import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PresetValueTest {

    private static final class Plain<T> implements ConfigValue<T> {
        private T value;
        private final T defaultValue;

        Plain(T value) {
            this.value = value;
            this.defaultValue = value;
        }

        @Override
        public T get() {
            return value;
        }

        @Override
        public void set(T value) {
            this.value = value;
        }

        @Override
        public T getDefault() {
            return defaultValue;
        }

        @Override
        public String getPath() {
            return "Section.key";
        }
    }

    private static PresetValue<Integer> reachLevel0(Plain<Integer> own, Supplier<BalancePreset> preset) {
        return new PresetValue<>(own, preset, p -> p.limit(Limit.REACH, 0));
    }

    @Test
    void aPresetSuppliesTheValueAndCustomReadsTheOption() {
        Plain<Integer> own = new Plain<>(5);
        BalancePreset[] active = {BalancePreset.BALANCED};
        PresetValue<Integer> value = reachLevel0(own, () -> active[0]);

        assertEquals(8, value.get());
        active[0] = BalancePreset.HARDCORE;
        assertEquals(0, value.get());
        active[0] = BalancePreset.CASUAL;
        assertEquals(48, value.get());
        active[0] = BalancePreset.CUSTOM;
        assertEquals(5, value.get());
        assertEquals(5, value.raw());
    }

    @Test
    void settingChangesTheOptionOnly() {
        Plain<Integer> own = new Plain<>(5);
        PresetValue<Integer> value = reachLevel0(own, () -> BalancePreset.BALANCED);
        value.set(77);
        assertEquals(77, own.get());
        assertEquals(77, value.raw());
        assertEquals(8, value.get());
        assertEquals(8, value.under(BalancePreset.BALANCED));
        assertEquals(77, value.under(BalancePreset.CUSTOM));
        assertEquals(5, value.getDefault());
        assertEquals("Section.key", value.getPath());
    }

    @Test
    void anUnloadedServerConfigFallsBackToTheOption() {
        Plain<Integer> own = new Plain<>(5);
        PresetValue<Integer> value = reachLevel0(own, () -> {
            throw new IllegalStateException("Cannot get config value before config is loaded");
        });
        assertEquals(5, value.get());
    }
}
