package sophisticated.building.config;

import sophisticated.building.utilities.BalancePreset;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * An option whose value comes from the active {@link BalancePreset} unless the preset is custom: {@link #get} is the
 * effective value, {@link #raw} the one of the option's own key (what {@link #set} changes).
 */
public class PresetValue<T> implements ConfigValue<T> {
    protected final ConfigValue<T> option;
    private final Supplier<BalancePreset> preset;
    private final Function<BalancePreset, T> fromPreset;

    public PresetValue(ConfigValue<T> option, Supplier<BalancePreset> preset, Function<BalancePreset, T> fromPreset) {
        this.option = option;
        this.preset = preset;
        this.fromPreset = fromPreset;
    }

    /** The option behind this one, with its own key and value. */
    public ConfigValue<T> option() {
        return option;
    }

    /** The value of the option's own key, whatever the preset is. */
    public T raw() {
        return option.get();
    }

    /** The value this option would have under {@code preset}. */
    public T under(BalancePreset preset) {
        return preset.isCustom() ? option.get() : fromPreset.apply(preset);
    }

    @Override
    public T get() {
        BalancePreset active;
        try {
            active = preset.get();
        } catch (IllegalStateException e) {
            // The server config is not loaded (yet), e.g. on a client outside a world
            return option.get();
        }
        return under(active);
    }

    @Override
    public void set(T value) {
        option.set(value);
    }

    @Override
    public T getDefault() {
        return option.getDefault();
    }

    @Override
    public String getPath() {
        return option.getPath();
    }

    /** A number option with its range. */
    public static final class Number<T extends java.lang.Number> extends PresetValue<T> implements NumberConfigValue<T> {
        public Number(NumberConfigValue<T> option, Supplier<BalancePreset> preset, Function<BalancePreset, T> fromPreset) {
            super(option, preset, fromPreset);
        }

        @Override
        public T getMin() {
            return ((NumberConfigValue<T>) option).getMin();
        }

        @Override
        public T getMax() {
            return ((NumberConfigValue<T>) option).getMax();
        }
    }
}
