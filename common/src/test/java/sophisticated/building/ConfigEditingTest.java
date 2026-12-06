package sophisticated.building;

import org.junit.jupiter.api.Test;
import sophisticated.building.config.ConfigEditing;
import sophisticated.building.config.ConfigValue;
import sophisticated.building.config.NumberConfigValue;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConfigEditingTest {

    private static class Stub<T> implements ConfigValue<T> {
        T value;
        final T defaultValue;

        Stub(T defaultValue) {
            this.defaultValue = defaultValue;
            this.value = defaultValue;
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
            return "Test.stub";
        }
    }

    private static final class Number<T extends java.lang.Number> extends Stub<T> implements NumberConfigValue<T> {
        final T min;
        final T max;

        Number(T defaultValue, T min, T max) {
            super(defaultValue);
            this.min = min;
            this.max = max;
        }

        @Override
        public T getMin() {
            return min;
        }

        @Override
        public T getMax() {
            return max;
        }
    }

    private static String reasonOf(ConfigValue<?> config, String text) {
        return assertThrows(ConfigEditing.Invalid.class, () -> ConfigEditing.parse(config, text)).key();
    }

    @Test
    void booleansAreStrict() throws Exception {
        Stub<Boolean> config = new Stub<>(true);
        assertEquals(false, ConfigEditing.parse(config, " FALSE "));
        assertEquals(true, ConfigEditing.parse(config, "true"));
        reasonOf(config, "yes");
        reasonOf(config, "1");
        reasonOf(config, "");
    }

    @Test
    void integersAreRangeChecked() throws Exception {
        Number<Integer> config = new Number<>(30, 1, 1000);
        assertEquals(1, ConfigEditing.parse(config, "1"));
        assertEquals(1000, ConfigEditing.parse(config, "1000"));
        assertEquals(500, ConfigEditing.parse(config, " 500 "));
        assertEquals("effortlessbuildingexpanded.commands.config.out_of_range", reasonOf(config, "0"));
        assertEquals("effortlessbuildingexpanded.commands.config.out_of_range", reasonOf(config, "1001"));
        assertEquals("effortlessbuildingexpanded.commands.config.not_integer", reasonOf(config, "1.5"));
        assertEquals("effortlessbuildingexpanded.commands.config.not_integer", reasonOf(config, "99999999999"));
        assertEquals("effortlessbuildingexpanded.commands.config.not_integer", reasonOf(config, "abc"));
    }

    @Test
    void doublesRejectNonFiniteAndOutOfRange() throws Exception {
        Number<Double> config = new Number<>(0.005, 0.0, 1.0);
        assertEquals(0.25, ConfigEditing.parse(config, "0.25"));
        assertEquals("effortlessbuildingexpanded.commands.config.out_of_range", reasonOf(config, "1.5"));
        assertEquals("effortlessbuildingexpanded.commands.config.out_of_range", reasonOf(config, "-0.1"));
        assertEquals("effortlessbuildingexpanded.commands.config.not_number", reasonOf(config, "NaN"));
        assertEquals("effortlessbuildingexpanded.commands.config.not_number", reasonOf(config, "Infinity"));
        assertEquals("effortlessbuildingexpanded.commands.config.not_number", reasonOf(config, "x"));
    }

    @Test
    void listsAreSplitAndBounded() throws Exception {
        Stub<List<String>> config = new Stub<>(java.util.Arrays.asList("a"));
        assertEquals(java.util.Arrays.asList("Steve", "Alex"), ConfigEditing.parse(config, " Steve, Alex ,,"));
        assertEquals(java.util.Collections.emptyList(), ConfigEditing.parse(config, "[]"));
        reasonOf(config, String.join("", java.util.Collections.nCopies(ConfigEditing.MAX_LIST_ENTRY_LENGTH + 1, "x")));
        reasonOf(config, String.join("", java.util.Collections.nCopies(ConfigEditing.MAX_LIST_ENTRIES + 1, "a,")));
    }

    @Test
    void hugeTextsAreRefusedBeforeParsing() {
        Number<Integer> config = new Number<>(1, 0, 10);
        assertEquals("effortlessbuildingexpanded.commands.config.too_long", reasonOf(config, String.join("", java.util.Collections.nCopies(ConfigEditing.MAX_VALUE_LENGTH + 1, "1"))));
        assertEquals("effortlessbuildingexpanded.commands.config.too_long", reasonOf(config, null));
    }

    @Test
    void formatReadsBack() throws Exception {
        assertEquals("a,b", ConfigEditing.format(java.util.Arrays.asList("a", "b")));
        assertEquals("0.005", ConfigEditing.format(0.005));
        assertEquals("1 ~ 10", ConfigEditing.range(new Number<>(1, 1, 10)));
        assertEquals("", ConfigEditing.range(new Stub<>(true)));
    }
}
