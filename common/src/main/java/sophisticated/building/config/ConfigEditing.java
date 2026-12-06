package sophisticated.building.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Parsing and checking of config values typed by a player (command or settings screen): strict, range checked
 * against the config's own limits, bounded in size. Pure logic, no Minecraft access.
 */
public final class ConfigEditing {
    public static final int MAX_KEY_LENGTH = 64;
    public static final int MAX_VALUE_LENGTH = 2048;
    public static final int MAX_LIST_ENTRIES = 256;
    public static final int MAX_LIST_ENTRY_LENGTH = 64;

    private ConfigEditing() {
    }

    /** A value that was refused; {@link #key()} is the translation key of the reason. */
    public static final class Invalid extends Exception {
        private final String key;
        private final transient Object[] args;

        Invalid(String key, Object... args) {
            super(key, null, false, false);
            this.key = key;
            this.args = args;
        }

        public String key() {
            return key;
        }

        public Object[] args() {
            return args;
        }
    }

    /** Whether the option holds a list (not editable in the settings screen). */
    public static boolean isList(ConfigValue<?> value) {
        return value.getDefault() instanceof List;
    }

    /** The text of the value as the command prints it and {@link #parse} reads it back. */
    public static String format(Object value) {
        if (value instanceof List<?>) { List<?> list = (List<?>) value;
            return String.join(",", list.stream().map(String::valueOf).collect(java.util.stream.Collectors.toList()));
        }
        return String.valueOf(value);
    }

    /** "min ~ max" of a number option, else empty. */
    public static String range(ConfigValue<?> value) {
        return value instanceof NumberConfigValue<?> ? ((NumberConfigValue<?>) value).getMin() + " ~ " + ((NumberConfigValue<?>) value).getMax() : "";
    }

    /** Parses {@code text} as a new value of {@code config}; throws {@link Invalid} for anything out of type, range or size. */
    public static Object parse(ConfigValue<?> config, String text) throws Invalid {
        if (text == null || text.length() > MAX_VALUE_LENGTH) {
            throw new Invalid("effortlessbuildingexpanded.commands.config.too_long", MAX_VALUE_LENGTH);
        }
        String trimmed = text.trim();
        Object defaultValue = config.getDefault();
        if (config instanceof ChoiceConfigValue) { ChoiceConfigValue choice = (ChoiceConfigValue) config;
            String lower = trimmed.toLowerCase(Locale.ROOT);
            if (!choice.getChoices().contains(lower)) {
                throw new Invalid("effortlessbuildingexpanded.commands.config.not_choice", trimmed, String.join(", ", choice.getChoices()));
            }
            return lower;
        }
        if (defaultValue instanceof Boolean) {
            String lower = trimmed.toLowerCase(Locale.ROOT);
            if (lower.equals("true")) return Boolean.TRUE;
            if (lower.equals("false")) return Boolean.FALSE;
            throw new Invalid("effortlessbuildingexpanded.commands.config.not_boolean", trimmed);
        }
        if (defaultValue instanceof Integer) {
            NumberConfigValue<?> number = (NumberConfigValue<?>) config;
            int parsed;
            try {
                parsed = Integer.parseInt(trimmed);
            } catch (NumberFormatException e) {
                throw new Invalid("effortlessbuildingexpanded.commands.config.not_integer", trimmed);
            }
            if (parsed < number.getMin().intValue() || parsed > number.getMax().intValue()) {
                throw new Invalid("effortlessbuildingexpanded.commands.config.out_of_range", parsed, range(config));
            }
            return parsed;
        }
        if (defaultValue instanceof Double) {
            NumberConfigValue<?> number = (NumberConfigValue<?>) config;
            double parsed;
            try {
                parsed = Double.parseDouble(trimmed);
            } catch (NumberFormatException e) {
                throw new Invalid("effortlessbuildingexpanded.commands.config.not_number", trimmed);
            }
            if (Double.isNaN(parsed) || Double.isInfinite(parsed)) {
                throw new Invalid("effortlessbuildingexpanded.commands.config.not_number", trimmed);
            }
            if (parsed < number.getMin().doubleValue() || parsed > number.getMax().doubleValue()) {
                throw new Invalid("effortlessbuildingexpanded.commands.config.out_of_range", parsed, range(config));
            }
            return parsed;
        }
        if (defaultValue instanceof List) {
            List<String> entries = new ArrayList<>();
            if (!trimmed.equals("[]")) {
                for (String entry : trimmed.split(",")) {
                    String name = entry.trim();
                    if (name.isEmpty()) continue;
                    if (name.length() > MAX_LIST_ENTRY_LENGTH || entries.size() >= MAX_LIST_ENTRIES) {
                        throw new Invalid("effortlessbuildingexpanded.commands.config.list_too_big", MAX_LIST_ENTRIES, MAX_LIST_ENTRY_LENGTH);
                    }
                    entries.add(name);
                }
            }
            return java.util.Collections.unmodifiableList(new java.util.ArrayList<>(entries));
        }
        throw new Invalid("effortlessbuildingexpanded.commands.config.unsupported");
    }

    /** Sets the option to the parsed value; the type was checked by {@link #parse}. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void apply(ConfigValue<?> config, Object parsed) {
        ((ConfigValue) config).set(parsed);
    }
}
