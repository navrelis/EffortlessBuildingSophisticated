package sophisticated.building.forge.platform;

import net.minecraftforge.common.ForgeConfigSpec;
import sophisticated.building.config.ChoiceConfigValue;
import sophisticated.building.config.ConfigType;
import sophisticated.building.config.ConfigValue;
import sophisticated.building.config.IConfigBuilder;
import sophisticated.building.config.NumberConfigValue;
import sophisticated.building.platform.services.IConfigHelper;

import java.util.List;

/**
 * Forge config backend: the options become {@link ForgeConfigSpec} values (TOML files with the same
 * names, sections and keys as on NeoForge; the SERVER config is per world and synced to the clients).
 * The specs are registered by {@code SophisticatedBuildingForge}.
 */
public final class ForgeConfigHelper implements IConfigHelper {

    @Override
    public IConfigBuilder createBuilder(ConfigType type) {
        return new Builder(new ForgeConfigSpec.Builder());
    }

    /** Writes the values set through {@link ConfigValue#set} to the TOML file of the (loaded) config. */
    @Override
    public void save(Object spec) {
        ((ForgeConfigSpec) spec).save();
    }

    private static final class Builder implements IConfigBuilder {
        private final ForgeConfigSpec.Builder builder;

        public Builder(ForgeConfigSpec.Builder builder) {
            this.builder = builder;
        }

        public ForgeConfigSpec.Builder builder() {
            return builder;
        }

        @Override
        public IConfigBuilder comment(String... lines) {
            builder.comment(lines);
            return this;
        }

        @Override
        public IConfigBuilder push(String section) {
            builder.push(section);
            return this;
        }

        @Override
        public IConfigBuilder pop() {
            builder.pop();
            return this;
        }

        @Override
        public IConfigBuilder worldRestart() {
            builder.worldRestart();
            return this;
        }

        /** Every Forge config value is only read on its own side; there is no sync to leave out. */
        @Override
        public IConfigBuilder notSynced() {
            return this;
        }

        @Override
        public ConfigValue<Boolean> define(String key, boolean defaultValue) {
            return new Value<>(builder.define(key, defaultValue), defaultValue);
        }

        @Override
        @SuppressWarnings("unchecked")
        public ConfigValue<List<String>> defineList(String key, List<String> defaultValue) {
            ForgeConfigSpec.ConfigValue<List<? extends String>> value = builder.defineList(key, defaultValue, o -> true);
            return new ConfigValue<List<String>>() {
                @Override
                public List<String> get() {
                    return (List<String>) value.get();
                }

                @Override
                public void set(List<String> newValue) {
                    value.set(newValue);
                }

                @Override
                public List<String> getDefault() {
                    return defaultValue;
                }

                @Override
                public String getPath() {
                    return String.join(".", value.getPath());
                }
            };
        }

        @Override
        public ChoiceConfigValue defineChoice(String key, String defaultValue, List<String> choices) {
            return new ChoiceValue(builder.defineInList(key, defaultValue, new java.util.ArrayList<>(choices)), defaultValue, new java.util.ArrayList<>(choices));
        }

        @Override
        public NumberConfigValue<Integer> defineInRange(String key, int defaultValue, int min, int max) {
            return new NumberValue<>(builder.defineInRange(key, defaultValue, min, max), defaultValue, min, max);
        }

        @Override
        public NumberConfigValue<Double> defineInRange(String key, double defaultValue, double min, double max) {
            return new NumberValue<>(builder.defineInRange(key, defaultValue, min, max), defaultValue, min, max);
        }

        @Override
        public ForgeConfigSpec build() {
            return builder.build();
        }
    }

    /**
     * A loader-neutral view of a ForgeConfigSpec value; set() changes the loaded config in memory. Forge 35/36's
     * ConfigValue has no getDefault(), so the default the value was defined with is kept here.
     */
    private static class Value<T> implements ConfigValue<T> {
        private final ForgeConfigSpec.ConfigValue<T> value;
        private final T defaultValue;

        Value(ForgeConfigSpec.ConfigValue<T> value, T defaultValue) {
            this.value = value;
            this.defaultValue = defaultValue;
        }

        @Override
        public T get() {
            return value.get();
        }

        @Override
        public void set(T newValue) {
            value.set(newValue);
        }

        @Override
        public T getDefault() {
            return defaultValue;
        }

        @Override
        public String getPath() {
            return String.join(".", value.getPath());
        }
    }

    private static final class ChoiceValue extends Value<String> implements ChoiceConfigValue {
        private final List<String> choices;

        ChoiceValue(ForgeConfigSpec.ConfigValue<String> value, String defaultValue, List<String> choices) {
            super(value, defaultValue);
            this.choices = choices;
        }

        @Override
        public List<String> getChoices() {
            return choices;
        }
    }

    private static final class NumberValue<T extends Number & Comparable<? super T>> extends Value<T> implements NumberConfigValue<T> {
        private final T min;
        private final T max;

        NumberValue(ForgeConfigSpec.ConfigValue<T> value, T defaultValue, T min, T max) {
            super(value, defaultValue);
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
}
