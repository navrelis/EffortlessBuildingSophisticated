package sophisticated.building.utilities;

import net.minecraft.network.chat.TranslatableComponent;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import sophisticated.building.config.ConfigEditing;
import sophisticated.building.config.ConfigValue;
import sophisticated.building.config.ServerConfigEditor;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

/**
 * {@code /ebr config list|get <key>|set <key> <value>|reset <key>}: the server config at runtime. Visible to everyone who
 * may change something (the {@code configPermissionLevel} option); every change is checked again in {@link ServerConfigEditor}.
 */
public final class ConfigCommand {

    private static final String LANG = "effortlessbuildingexpanded.commands.config.";

    private ConfigCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("ebr")
                .then(Commands.literal("config")
                        .requires(source -> ServerConfigEditor.canEdit(source::hasPermission))
                        .then(Commands.literal("list").executes(context -> list(context.getSource())))
                        .then(Commands.literal("get")
                                .then(Commands.argument("key", StringArgumentType.word())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(keys(), builder))
                                        .executes(context -> get(context.getSource(), StringArgumentType.getString(context, "key")))))
                        .then(Commands.literal("set")
                                .then(Commands.argument("key", StringArgumentType.word())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(keys(), builder))
                                        .then(Commands.argument("value", StringArgumentType.greedyString())
                                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                        valueSuggestions(StringArgumentType.getString(context, "key")), builder))
                                                .executes(context -> set(context.getSource(),
                                                        StringArgumentType.getString(context, "key"),
                                                        StringArgumentType.getString(context, "value"))))))
                        .then(Commands.literal("reset")
                                .then(Commands.argument("key", StringArgumentType.word())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(keys(), builder))
                                        .executes(context -> reset(context.getSource(), StringArgumentType.getString(context, "key")))))));
    }

    private static Stream<String> keys() {
        return ServerConfigEditor.entries().stream().map(ServerConfigEditor.Entry::path);
    }

    /** Values worth suggesting for a key: true/false for switches, the default and the range ends for numbers. */
    static List<String> valueSuggestions(String key) {
        ServerConfigEditor.Entry entry = ServerConfigEditor.find(key);
        if (entry == null) return Collections.emptyList();
        ConfigValue<?> value = entry.value();
        if (value.getDefault() instanceof Boolean) return Arrays.asList("true", "false");
        if (value instanceof sophisticated.building.config.ChoiceConfigValue) return ((sophisticated.building.config.ChoiceConfigValue) value).getChoices();
        if (value instanceof sophisticated.building.config.NumberConfigValue<?>) {
            sophisticated.building.config.NumberConfigValue<?> number = (sophisticated.building.config.NumberConfigValue<?>) value;
            return Arrays.asList(String.valueOf(number.getDefault()), String.valueOf(number.getMin()), String.valueOf(number.getMax()));
        }
        return Collections.emptyList();
    }

    private static int list(CommandSourceStack source) {
        source.sendSuccess(new TranslatableComponent(LANG + "list.header"), false);
        for (ServerConfigEditor.Entry entry : ServerConfigEditor.entries()) {
            source.sendSuccess(new TranslatableComponent(LANG + "list.entry", entry.path(), ConfigEditing.format(entry.value().get())), false);
        }
        return ServerConfigEditor.entries().size();
    }

    private static int get(CommandSourceStack source, String key) {
        ServerConfigEditor.Entry entry = ServerConfigEditor.find(key);
        if (entry == null) {
            source.sendFailure(new TranslatableComponent(LANG + "unknown_key", key.length() > 64 ? key.substring(0, 64) : key));
            return 0;
        }
        ConfigValue<?> value = entry.value();
        String range = ConfigEditing.range(value);
        source.sendSuccess(new TranslatableComponent(LANG + "get", entry.path(), ConfigEditing.format(value.get()),
                ConfigEditing.format(value.getDefault()), range.isEmpty() ? "-" : range), false);
        return 1;
    }

    private static int set(CommandSourceStack source, String key, String value) {
        return report(source, ServerConfigEditor.set(source.getServer(), source::hasPermission, key, value));
    }

    private static int reset(CommandSourceStack source, String key) {
        return report(source, ServerConfigEditor.reset(source.getServer(), source::hasPermission, key));
    }

    private static int report(CommandSourceStack source, ServerConfigEditor.Outcome outcome) {
        Component message = new TranslatableComponent(outcome.key(), outcome.args());
        if (outcome.ok()) {
            source.sendSuccess(message, true);
            return 1;
        }
        source.sendFailure(message);
        return 0;
    }
}
