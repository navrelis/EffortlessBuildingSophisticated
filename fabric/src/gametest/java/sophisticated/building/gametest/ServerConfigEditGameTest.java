package sophisticated.building.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import sophisticated.building.CommonConfig;
import sophisticated.building.ServerConfig;
import sophisticated.building.config.ConfigEditing;
import sophisticated.building.config.ModConfigs;
import sophisticated.building.config.ServerConfigEditor;
import sophisticated.building.network.message.CommonConfigSyncPacket;
import sophisticated.building.network.message.ServerConfigSyncPacket;
import sophisticated.building.network.message.ServerSettingsPacket;
import sophisticated.building.network.message.SetServerConfigValuePacket;
import sophisticated.building.platform.Services;
import sophisticated.building.utilities.ServerSettingsState;

import java.util.ArrayList;
import java.util.List;

import static sophisticated.building.gametest.GameTestSupport.*;

/**
 * Editing the server config in game: the {@code /ebe config} command (set, get, reset, refused values), the permission
 * (configPermissionLevel, itself only at level 4), the sync to the players after a change, and what a modified client can
 * send in a SetServerConfigValue packet (no permission, unknown key, out of range, huge strings, floods).
 */
public class ServerConfigEditGameTest {

    private static final String REQUESTS = "Validation.maxRequestsPerSecond";
    private static final String PERMISSION = "Admin.configPermissionLevel";

    /** All editable values as they are now; close() puts them back and saves the files. */
    private static final class Snapshot implements AutoCloseable {
        private final List<Runnable> restorers = new ArrayList<>();

        Snapshot() {
            for (ServerConfigEditor.Entry entry : ServerConfigEditor.entries()) {
                restore(entry);
            }
            //The preset goes back last: setting any single option after it would switch it to custom
            restore(ServerConfigEditor.find("Preset.preset"));
        }

        @SuppressWarnings({"unchecked", "rawtypes"})
        private void restore(ServerConfigEditor.Entry entry) {
            Object old = entry.value().get();
            restorers.add(() -> ((sophisticated.building.config.ConfigValue) entry.value()).set(old));
        }

        @Override
        public void close() {
            restorers.forEach(Runnable::run);
            Services.CONFIG.save(CommonConfig.spec);
            Services.CONFIG.save(ServerConfig.spec);
        }
    }

    private static CommandSourceStack source(GameTestHelper helper, int level) {
        return helper.getLevel().getServer().createCommandSourceStack().withPermission(level);
    }

    /** The command's result, or -1 if the source may not use it (not a known command for it). */
    private static int run(GameTestHelper helper, int level, String command) {
        try {
            return helper.getLevel().getServer().getCommands().getDispatcher().execute(command, source(helper, level));
        } catch (CommandSyntaxException e) {
            return -1;
        }
    }

    private static Object value(String path) {
        return ServerConfigEditor.find(path).value().get();
    }

    @GameTest(environment = "effortlessbuildingexpanded-gametest:config_edit_1")
    public void commandSetGetReset(GameTestHelper helper) {
        try (var snapshot = new Snapshot()) {
            expectEquals(helper, "default", 30, ServerConfig.validation.maxRequestsPerSecond.getDefault());
            expectEquals(helper, "set", 1, run(helper, 4, "ebe config set " + REQUESTS + " 55"));
            expectEquals(helper, "value after set", 55, value(REQUESTS));
            expectEquals(helper, "get", 1, run(helper, 4, "ebe config get " + REQUESTS));
            expectEquals(helper, "value after get", 55, value(REQUESTS));
            expectEquals(helper, "list", ServerConfigEditor.entries().size(), run(helper, 4, "ebe config list"));
            expectEquals(helper, "switch", 1, run(helper, 4, "ebe config set Validation.allowInSurvival false"));
            expectEquals(helper, "switch value", false, value("Validation.allowInSurvival"));
            expectEquals(helper, "decimal", 1, run(helper, 4, "ebe config set SurvivalBreaking.exhaustionPerBlock 0.25"));
            expectEquals(helper, "decimal value", 0.25, value("SurvivalBreaking.exhaustionPerBlock"));
            expectEquals(helper, "list value", 1, run(helper, 4, "ebe config set Validation.whitelist Alex, Steve"));
            expectEquals(helper, "list value", List.of("Alex", "Steve"), value("Validation.whitelist"));
            expectEquals(helper, "common value", 1, run(helper, 4, "ebe config set Reach.reachLevel1 21"));
            expectEquals(helper, "common value", 21, CommonConfig.reach.level1.get());
            expectEquals(helper, "reset", 1, run(helper, 4, "ebe config reset " + REQUESTS));
            expectEquals(helper, "value after reset", 30, value(REQUESTS));
        }
        helper.succeed();
    }

    @GameTest(environment = "effortlessbuildingexpanded-gametest:config_edit_2")
    public void presetIsSetByCommandAndSwitchesTheLimits(GameTestHelper helper) {
        try (var snapshot = new Snapshot()) {
            run(helper, 4, "ebe config set Preset.preset balanced"); //other tests set it to custom while they run (the tests share one server)
            //other tests may leave the preset on custom (ConfigScope), so start from the default
            run(helper, 4, "ebe config reset Preset.preset");
            expectEquals(helper, "default preset", "balanced", value("Preset.preset"));
            expectEquals(helper, "balanced level 0 reach", 8, CommonConfig.reach.level0.get());
            expectEquals(helper, "hardcore", 1, run(helper, 4, "ebe config set Preset.preset hardcore"));
            expectEquals(helper, "hardcore level 0 reach", 0, CommonConfig.reach.level0.get());
            expectEquals(helper, "hardcore level 0 blocks", 128, CommonConfig.maxBlocksPlacedAtOnce.level0.get());
            expectEquals(helper, "hardcore durability", 3.0, ServerConfig.balancedBreaking.durabilityMultiplier.get());
            expectEquals(helper, "hardcore replace", false, ServerConfig.survivalReplace.enabled.get());
            expectEquals(helper, "casual", 1, run(helper, 4, "ebe config set Preset.preset casual"));
            expectEquals(helper, "casual level 0 reach", 48, CommonConfig.reach.level0.get());
            expectEquals(helper, "casual min food", 0, ServerConfig.balancedBreaking.minFoodLevel.get());
            expectEquals(helper, "unknown preset", 0, run(helper, 4, "ebe config set Preset.preset nightmare"));
            expectEquals(helper, "preset after the refused one", "casual", value("Preset.preset"));
            expectEquals(helper, "reset", 1, run(helper, 4, "ebe config reset Preset.preset"));
            expectEquals(helper, "reset preset", "balanced", value("Preset.preset"));
        }
        helper.succeed();
    }

    @GameTest(environment = "effortlessbuildingexpanded-gametest:config_edit_3")
    public void changingASingleOptionSwitchesToCustomAndKeepsTheOthers(GameTestHelper helper) {
        try (var snapshot = new Snapshot()) {
            expectEquals(helper, "hardcore", 1, run(helper, 4, "ebe config set Preset.preset hardcore"));
            expectEquals(helper, "one limit", 1, run(helper, 4, "ebe config set Reach.reachLevel3 40"));
            expectEquals(helper, "preset", "custom", value("Preset.preset"));
            expectEquals(helper, "the changed limit", 40, CommonConfig.reach.level3.get());
            expectEquals(helper, "an untouched limit keeps the hardcore value", 0, CommonConfig.reach.level0.get());
            expectEquals(helper, "an untouched survival value keeps it too", 3.0, ServerConfig.balancedBreaking.durabilityMultiplier.get());
            expectEquals(helper, "replace stays off", false, ServerConfig.survivalReplace.enabled.get());
        }
        helper.succeed();
    }

    @GameTest(environment = "effortlessbuildingexpanded-gametest:config_edit_4")
    public void commandRefusesBadValues(GameTestHelper helper) {
        try (var snapshot = new Snapshot()) {
            for (String bad : new String[]{"0", "1001", "-3", "abc", "1.5", "99999999999", ""}) {
                run(helper, 4, "ebe config set " + REQUESTS + " " + bad);
                expectEquals(helper, "value after '" + bad + "'", 30, value(REQUESTS));
            }
            expectEquals(helper, "unknown key", 0, run(helper, 4, "ebe config set Nope.nothing 1"));
            expectEquals(helper, "client key", 0, run(helper, 4, "ebe config set Visuals.showBlockPreviews false"));
            expectEquals(helper, "no boolean", 0, run(helper, 4, "ebe config set Validation.allowInSurvival maybe"));
            expectEquals(helper, "unchanged", true, value("Validation.allowInSurvival"));
            expectEquals(helper, "nan", 0, run(helper, 4, "ebe config set SurvivalBreaking.exhaustionPerBlock NaN"));
            expectEquals(helper, "huge text", 0, run(helper, 4, "ebe config set " + REQUESTS + " " + "9".repeat(5000)));
            expectEquals(helper, "after all", 30, value(REQUESTS));
        }
        helper.succeed();
    }

    @GameTest(environment = "effortlessbuildingexpanded-gametest:config_edit_5")
    public void permissionLevelDecidesWhoMayEdit(GameTestHelper helper) {
        try (var snapshot = new Snapshot()) {
            expectEquals(helper, "default level", 2, ServerConfig.admin.configPermissionLevel.get());
            expectEquals(helper, "level 1 has no command", -1, run(helper, 1, "ebe config get " + REQUESTS));
            expectEquals(helper, "level 1 cannot set", -1, run(helper, 1, "ebe config set " + REQUESTS + " 99"));
            expectEquals(helper, "unchanged", 30, value(REQUESTS));
            expectEquals(helper, "level 2 sets", 1, run(helper, 2, "ebe config set " + REQUESTS + " 99"));
            expectEquals(helper, "changed", 99, value(REQUESTS));
            // The permission itself needs level 4
            expectEquals(helper, "level 3 cannot change the permission", 0, run(helper, 3, "ebe config set " + PERMISSION + " 0"));
            expectEquals(helper, "level 2 cannot change the permission", 0, run(helper, 2, "ebe config reset " + PERMISSION));
            expectEquals(helper, "unchanged", 2, value(PERMISSION));
            expectEquals(helper, "console changes it", 1, run(helper, 4, "ebe config set " + PERMISSION + " 3"));
            expectEquals(helper, "level 2 is out now", -1, run(helper, 2, "ebe config get " + REQUESTS));
            expectEquals(helper, "level 3 is in", 1, run(helper, 3, "ebe config get " + REQUESTS));
            expectEquals(helper, "out of range", 0, run(helper, 4, "ebe config set " + PERMISSION + " 5"));
            expectEquals(helper, "back", 1, run(helper, 4, "ebe config set " + PERMISSION + " 2"));
        }
        helper.succeed();
    }

    @GameTest(environment = "effortlessbuildingexpanded-gametest:config_edit_6")
    public void changeIsSyncedToPlayers(GameTestHelper helper) {
        ServerPlayer player = spawnPlayer(helper, GameType.SURVIVAL);
        try (var snapshot = new Snapshot()) {
            sentPayloads(player);
            run(helper, 4, "ebe config set Reach.reachLevel1 21");
            run(helper, 4, "ebe config set " + REQUESTS + " 77");
            List<CustomPacketPayload> sent = sentPayloads(player);

            CommonConfigSyncPacket common = last(sent, CommonConfigSyncPacket.class);
            expectTrue(helper, common != null && common.values().get(2) == 21, "the power level limits were sent with the new reach: " + common);
            ServerConfigSyncPacket server = last(sent, ServerConfigSyncPacket.class);
            expectTrue(helper, server != null && server.json().contains("\"maxRequestsPerSecond\":77"), "the server config was sent: " + server);
            ServerSettingsPacket settings = last(sent, ServerSettingsPacket.class);
            expectTrue(helper, settings != null, "the settings were sent");
            // A fake player has no operator rights: nothing to edit, nothing to read
            expectEquals(helper, "may edit", false, settings.canEdit());
            expectEquals(helper, "values for a player who may not edit", 0, settings.values().size());

            // With the permission lowered to 0 the player may edit and gets the values, never the lists
            run(helper, 4, "ebe config set " + PERMISSION + " 0");
            settings = last(sentPayloads(player), ServerSettingsPacket.class);
            expectTrue(helper, settings != null && settings.canEdit(), "the player may edit with level 0: " + settings);
            expectEquals(helper, "may change the permission", false, settings.canEditPermissionLevel());
            expectTrue(helper, settings.values().contains(new ServerSettingsPacket.Value(REQUESTS, "77")), "the new value is in the settings");
            expectTrue(helper, settings.values().stream().noneMatch(v -> v.path().equals("Validation.whitelist")), "lists stay on the server");

            // The client side state takes it over and forgets it when leaving
            ServerSettingsState.apply(settings.canEdit(), settings.canEditPermissionLevel(), settings.values());
            expectEquals(helper, "client value", "77", ServerSettingsState.value(REQUESTS));
            ServerSettingsState.clear();
            expectEquals(helper, "cleared", false, ServerSettingsState.canEdit());
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    @SuppressWarnings("unchecked")
    private static <T extends CustomPacketPayload> T last(List<CustomPacketPayload> payloads, Class<T> type) {
        T found = null;
        for (CustomPacketPayload payload : payloads) {
            if (type.isInstance(payload)) found = (T) payload;
        }
        return found;
    }

    private static void send(ServerPlayer player, String key, String value) {
        SetServerConfigValuePacket.Handler.handle(new SetServerConfigValuePacket(key, value), player);
    }

    @GameTest(environment = "effortlessbuildingexpanded-gametest:config_edit_7")
    public void hostileSetValuePacketsChangeNothing(GameTestHelper helper) {
        ServerPlayer player = spawnPlayer(helper, GameType.SURVIVAL);
        try (var snapshot = new Snapshot()) {
            // No permission: a player without operator rights, config permission level 2
            send(player, REQUESTS, "999");
            expectEquals(helper, "without permission", 30, value(REQUESTS));

            // With permission: unknown keys, other files, out of range, wrong types and huge texts change nothing
            run(helper, 4, "ebe config set " + PERMISSION + " 0");
            ServerConfig.validation.maxRequestsPerSecond.set(1000);
            String[][] hostile = {
                    {"Nope.nothing", "1"}, {"Visuals.showBlockPreviews", "false"}, {"", "1"}, {"../../x", "1"},
                    {REQUESTS, "0"}, {REQUESTS, "1001"}, {REQUESTS, "-1"}, {REQUESTS, "NaN"}, {REQUESTS, "1e3"}, {REQUESTS, ""},
                    {"Validation.allowInSurvival", "2"}, {"SurvivalBreaking.exhaustionPerBlock", "Infinity"},
                    {"Validation.whitelist", "x".repeat(ConfigEditing.MAX_LIST_ENTRY_LENGTH + 1)},
                    {REQUESTS, "7".repeat(ConfigEditing.MAX_VALUE_LENGTH)},
                    {PERMISSION, "4"} // needs level 4: the player has none
            };
            for (String[] request : hostile) {
                send(player, request[0], request[1]);
            }
            expectEquals(helper, "after hostile packets", 1000, value(REQUESTS));
            expectEquals(helper, "permission level", 0, value(PERMISSION));
            expectEquals(helper, "switch", true, value("Validation.allowInSurvival"));
            expectEquals(helper, "list", ServerConfig.validation.whitelist.getDefault(), value("Validation.whitelist"));

            // The same packet with an honest value works (positive control) and is sent to everyone
            sentPayloads(player);
            send(player, "SurvivalBreaking.maxDelayTicks", "12");
            expectEquals(helper, "honest value", 12, value("SurvivalBreaking.maxDelayTicks"));
            expectTrue(helper, last(sentPayloads(player), ServerSettingsPacket.class) != null, "the change was synced");
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    @GameTest(environment = "effortlessbuildingexpanded-gametest:config_edit_8")
    public void hostileDecodingIsBounded(GameTestHelper helper) {
        for (String[] pair : new String[][]{
                {"k".repeat(ConfigEditing.MAX_KEY_LENGTH + 1), "1"},
                {REQUESTS, "1".repeat(ConfigEditing.MAX_VALUE_LENGTH + 1)},
                {REQUESTS, "1".repeat(1 << 20)}}) {
            FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
            buffer.writeUtf(pair[0], Integer.MAX_VALUE >> 2);
            buffer.writeUtf(pair[1], Integer.MAX_VALUE >> 2);
            boolean refused = false;
            try {
                SetServerConfigValuePacket.CODEC.decode(buffer);
            } catch (DecoderException e) {
                refused = true;
            }
            expectTrue(helper, refused, "a key of " + pair[0].length() + " and a value of " + pair[1].length() + " characters is refused while decoding");
        }
        FriendlyByteBuf honest = new FriendlyByteBuf(Unpooled.buffer());
        SetServerConfigValuePacket.CODEC.encode(honest, new SetServerConfigValuePacket(REQUESTS, "40"));
        expectTrue(helper, SetServerConfigValuePacket.CODEC.decode(honest).equals(new SetServerConfigValuePacket(REQUESTS, "40")), "an honest packet decodes");

        // The settings packet: a list longer than the config is refused
        FriendlyByteBuf flood = new FriendlyByteBuf(Unpooled.buffer());
        flood.writeBoolean(true);
        flood.writeBoolean(true);
        flood.writeVarInt(ServerSettingsPacket.MAX_VALUES + 1);
        boolean refused = false;
        try {
            ServerSettingsPacket.CODEC.decode(flood);
        } catch (DecoderException e) {
            refused = true;
        }
        expectTrue(helper, refused, "a settings packet with too many values is refused while decoding");
        helper.succeed();
    }

    @GameTest(environment = "effortlessbuildingexpanded-gametest:config_edit_9")
    public void requestBudgetCountsSetValuePackets(GameTestHelper helper) {
        ServerPlayer player = spawnPlayer(helper, GameType.SURVIVAL);
        try (var snapshot = new Snapshot()) {
            run(helper, 4, "ebe config set " + PERMISSION + " 0");
            run(helper, 4, "ebe config set " + REQUESTS + " 2");
            // 2 per second: the third change in the same second is dropped
            send(player, "SurvivalBreaking.maxDelayTicks", "1");
            send(player, "SurvivalBreaking.maxDelayTicks", "2");
            send(player, "SurvivalBreaking.maxDelayTicks", "3");
            expectEquals(helper, "after 3 requests with a budget of 2", 2, value("SurvivalBreaking.maxDelayTicks"));
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }
}
