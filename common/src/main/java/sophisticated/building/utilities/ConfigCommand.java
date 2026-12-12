package sophisticated.building.utilities;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionProviderCheck;
import net.minecraft.server.permissions.PermissionSet;
import com.mojang.serialization.MapCodec;
import sophisticated.building.config.ConfigEditing;
import sophisticated.building.config.ConfigValue;
import sophisticated.building.config.ServerConfigEditor;

import java.util.List;
import java.util.stream.Stream;

/**
 * {@code /ebe config list|get <key>|set <key> <value>|reset <key>}: the server config at runtime. Visible to everyone who
 * may change something (the {@code configPermissionLevel} option); every change is checked again in {@link ServerConfigEditor}.
 */
public final class ConfigCommand {

    private static final String LANG = "effortlessbuildingexpanded.commands.config.";

    private ConfigCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("ebe")
                .then(Commands.literal("config")
                        .requires(new PermissionProviderCheck<>(new EditCheck()))
                        .then(Commands.literal("list").executes(context -> list(context.getSource())))
                        .then(Commands.literal("get")
                                .then(Commands.argument("key", StringArgument.word())
                                        .suggests(SuggestionProviders.serverOnly((server, context, builder) -> SuggestionContext.suggest(keys(), builder)))
                                        .executes(context -> get(context.getSource(), StringArgument.getString(context, "key")))))
                        .then(Commands.literal("set")
                                .then(Commands.argument("key", StringArgument.word())
                                        .suggests(SuggestionProviders.serverOnly((server, context, builder) -> SuggestionContext.suggest(keys(), builder)))
                                        .then(Commands.argument("value", StringArgument.greedyString())
                                                .suggests(SuggestionProviders.serverOnly((server, context, builder) -> SuggestionContext.suggest(
                                                        valueSuggestions(StringArgument.getString(context, "key")), builder)))
                                                .executes(context -> set(context.getSource(),
                                                        StringArgument.getString(context, "key"),
                                                        StringArgument.getString(context, "value"))))))
                        .then(Commands.literal("reset")
                                .then(Commands.argument("key", StringArgument.word())
                                        .suggests(SuggestionProviders.serverOnly((server, context, builder) -> SuggestionContext.suggest(keys(), builder)))
                                        .executes(context -> reset(context.getSource(), StringArgument.getString(context, "key")))))));
    }

    /** 26.4 only takes {@link PermissionProviderCheck} requirements; the level is read from the config at every check. */
    private record EditCheck() implements PermissionCheck {
        @Override
        public boolean check(PermissionSet permissions) {
            return ServerConfigEditor.canEdit(ServerConfigEditor.levelCheck(permissions));
        }

        @Override
        public MapCodec<EditCheck> codec() {
            return MapCodec.unit(this);
        }
    }

    private static Stream<String> keys() {
        return ServerConfigEditor.entries().stream().map(ServerConfigEditor.Entry::path);
    }

    /** Values worth suggesting for a key: true/false for switches, the default and the range ends for numbers. */
    static List<String> valueSuggestions(String key) {
        ServerConfigEditor.Entry entry = ServerConfigEditor.find(key);
        if (entry == null) return List.of();
        ConfigValue<?> value = entry.value();
        if (value.getDefault() instanceof Boolean) return List.of("true", "false");
        if (value instanceof sophisticated.building.config.ChoiceConfigValue choice) return choice.getChoices();
        if (value instanceof sophisticated.building.config.NumberConfigValue<?> number) {
            return List.of(String.valueOf(number.getDefault()), String.valueOf(number.getMin()), String.valueOf(number.getMax()));
        }
        return List.of();
    }

    private static int list(CommandSourceStack source) {
        source.sendSuccess(() -> Component.translatable(LANG + "list.header"), false);
        for (ServerConfigEditor.Entry entry : ServerConfigEditor.entries()) {
            source.sendSuccess(() -> Component.translatable(LANG + "list.entry", entry.path(), ConfigEditing.format(entry.value().get())), false);
        }
        return ServerConfigEditor.entries().size();
    }

    private static int get(CommandSourceStack source, String key) {
        ServerConfigEditor.Entry entry = ServerConfigEditor.find(key);
        if (entry == null) {
            source.sendFailure(Component.translatable(LANG + "unknown_key", key.length() > 64 ? key.substring(0, 64) : key));
            return 0;
        }
        ConfigValue<?> value = entry.value();
        String range = ConfigEditing.range(value);
        source.sendSuccess(() -> Component.translatable(LANG + "get", entry.path(), ConfigEditing.format(value.get()),
                ConfigEditing.format(value.getDefault()), range.isEmpty() ? "-" : range), false);
        return 1;
    }

    private static int set(CommandSourceStack source, String key, String value) {
        return report(source, ServerConfigEditor.set(source.getServer(), ServerConfigEditor.levelCheck(source.permissions()), key, value));
    }

    private static int reset(CommandSourceStack source, String key) {
        return report(source, ServerConfigEditor.reset(source.getServer(), ServerConfigEditor.levelCheck(source.permissions()), key));
    }

    private static int report(CommandSourceStack source, ServerConfigEditor.Outcome outcome) {
        Component message = Component.translatable(outcome.key(), outcome.args());
        if (outcome.ok()) {
            source.sendSuccess(() -> message, true);
            return 1;
        }
        source.sendFailure(message);
        return 0;
    }
}
