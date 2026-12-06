package sophisticated.building;

import sophisticated.building.config.ChoiceConfigValue;
import sophisticated.building.config.ConfigType;
import sophisticated.building.config.ConfigValue;
import sophisticated.building.config.IConfigBuilder;
import sophisticated.building.config.PresetValue;
import sophisticated.building.utilities.BalancePreset;
import sophisticated.building.platform.Services;

import java.util.Arrays;
import java.util.List;

public class ServerConfig {
    private static final IConfigBuilder builder = Services.CONFIG.createBuilder(ConfigType.SERVER);
    public static final Preset preset = new Preset(builder);
    public static final Validation validation = new Validation(builder);
    public static final Memory memory = new Memory(builder);
    public static final SurvivalBreaking survivalBreaking = new SurvivalBreaking(builder);
    public static final SurvivalReplace survivalReplace = new SurvivalReplace(builder);
    public static final BalancedBreaking balancedBreaking = new BalancedBreaking(builder);
    public static final Admin admin = new Admin(builder);
    // The loader's spec object (Fabric ConfigSpec, NeoForge ModConfigSpec), registered by the loader project.
    public static final Object spec = builder.build();


    /** The active preset; {@link BalancePreset#CUSTOM} lets every option count itself. */
    public static BalancePreset currentPreset() {
        return preset.current();
    }

    public static class Preset {
        public final ChoiceConfigValue preset;

        public Preset(IConfigBuilder builder) {
            builder.push("Preset");

            preset = builder
                    .comment("Balance preset: casual, balanced, hardcore or custom. A preset sets the power level limits of the common config",
                            "(reach, blocks per operation, blocks per axis, mirror radius) and the survival values: tool wear, hunger, minimum food and",
                            "survival replace. With custom every single option counts instead; changing one of them with /ebr config or the",
                            "Server Settings screen switches to custom and keeps the values you saw.",
                            "casual: every level has the limits of level 3, light wear and hunger. balanced: the defaults, level 0 builds a 16 x 16 wall.",
                            "hardcore: the limits of 6.0 (level 0 has vanilla reach and 8 blocks per axis), heavy wear and hunger, no survival replace.")
                    .defineChoice("preset", BalancePreset.DEFAULT_NAME, Arrays.stream(BalancePreset.values()).map(BalancePreset::id).toList());

            builder.pop();
        }

        public BalancePreset current() {
            return BalancePreset.byName(preset.get());
        }
    }

    public static class Validation {
        public final ConfigValue<Boolean> allowInSurvival;
        public final ConfigValue<Boolean> useWhitelist;
        public final ConfigValue<List<String>> whitelist;
        public final ConfigValue<Integer> maxBlocksPlacedAtOnce;
        public final ConfigValue<Integer> maxRequestsPerSecond;

        public Validation(IConfigBuilder builder) {
            builder.push("Validation");

            allowInSurvival = builder
                    .comment("Allow use of the mod for players that are in survival mode. Otherwise, only creative mode players can use the mod.")
                    .define("allowInSurvival", true);

            useWhitelist = builder
                    .comment("Use a whitelist to determine which players can use the mod. If false, all players can use the mod.")
                    .define("useWhitelist", false);

            whitelist = builder
                    .comment("List of player names that can use the mod.")
                    .notSynced()
                    .defineList("whitelist", Arrays.asList("Player1", "Player2"));

            maxBlocksPlacedAtOnce = builder
                    .comment("Maximum number of blocks that can be placed at once. This is a last check. If you want the player to receive visual feedback instead of an error message, change values in the common config.")
                    .defineInRange("maxBlocksPlacedAtOnce", 10000, 1, 100000);

            maxRequestsPerSecond = builder
                    .comment("Maximum number of build, break, undo and redo requests one player may send per second. More are dropped.",
                            "Normal building sends a handful per second; this only stops modified clients from flooding the server.")
                    .defineInRange("maxRequestsPerSecond", 30, 1, 1000);

            builder.pop();
        }
    }

    public static class Admin {
        public final ConfigValue<Integer> configPermissionLevel;

        public Admin(IConfigBuilder builder) {
            builder.push("Admin");

            configPermissionLevel = builder
                    .comment("Permission level (0-4, 2 = operators) a player needs to change the server config in game: with /ebr config and the Server Settings screen.",
                            "This option itself can only be changed by level 4 or from the server console.")
                    .notSynced()
                    .defineInRange("configPermissionLevel", 2, 0, 4);

            builder.pop();
        }
    }

    public static class Memory {
        public final ConfigValue<Integer> undoStackSize;

        public Memory(IConfigBuilder builder) {
            builder.push("Memory");

            undoStackSize = builder
                    .comment("How many sets of blocks are remembered for the undo functionality, per player.")
                    .worldRestart()
                    .defineInRange("undoStackSize", 50, 10, 200);

            builder.pop();
        }
    }

    public static class SurvivalBreaking {
        public final ConfigValue<Boolean> enabled;
        public final ConfigValue<Boolean> stopBeforeToolBreaks;
        public final ConfigValue<Integer> maxDelayTicks;
        public final ConfigValue<Double> exhaustionPerBlock;

        public SurvivalBreaking(IConfigBuilder builder) {
            builder.push("SurvivalBreaking");

            enabled = builder
                    .comment("Allow build-mode mass breaking for survival players (creative players can always use it).")
                    .define("enabled", true);

            stopBeforeToolBreaks = builder
                    .comment("Skip a candidate tool once it has 1 use left, so the mod never breaks your tool.")
                    .define("stopBeforeToolBreaks", true);

            maxDelayTicks = builder
                    .comment("Maximum mining delay (in ticks) for one survival break operation.")
                    .defineInRange("maxDelayTicks", 40, 0, 1200);

            exhaustionPerBlock = builder
                    .comment("Hunger exhaustion applied per block broken in survival, like vanilla mining.")
                    .defineInRange("exhaustionPerBlock", 0.005, 0.0, 1.0);

            builder.pop();
        }
    }

    public static class SurvivalReplace {
        public final ConfigValue<Boolean> enabled;

        public SurvivalReplace(IConfigBuilder builder) {
            builder.push("SurvivalReplace");

            enabled = new PresetValue<>(builder
                    .comment("Allow survival players to use the replace modes of the radial menu (replace blocks and air / only blocks / filtered by offhand) and Quick Replace. Replaced blocks are mined like survival breaking: the right tool is used and loses durability, drops go to the inventory, protected and unbreakable blocks are skipped, and the mining delay applies.")
                    .define("enabled", true), ServerConfig::currentPreset, preset -> preset.survivalReplace);

            builder.pop();
        }
    }

    public static class BalancedBreaking {
        public final ConfigValue<Boolean> enabled;
        public final ConfigValue<Double> durabilityMultiplier;
        public final ConfigValue<Double> exhaustionPerBlock;
        public final ConfigValue<Integer> minFoodLevel;
        public final ConfigValue<Integer> cooldownBaseSeconds;
        public final ConfigValue<Integer> cooldownWindowMinutes;
        public final ConfigValue<Integer> cooldownFreeUses;
        public final ConfigValue<Integer> cooldownStepSeconds;
        public final ConfigValue<Integer> cooldownMaxSeconds;
        public final ConfigValue<Integer> cooldownMillisPerBlock;
        public final ConfigValue<Integer> maxToolReductionPercent;
        public final ConfigValue<Integer> upgradeReductionPercentPerTier;

        public BalancedBreaking(IConfigBuilder builder) {
            builder.comment("Balanced survival breaking: build-mode mass breaking and the mining of survival replace cost survival players more",
                            "tool durability and hunger, and each such operation starts a cooldown that grows with the number and hardness",
                            "of the mined blocks. Better tools and the Building Upgrade shorten it a little. Operations that mine a single",
                            "block and creative players are never affected; placing is never affected.",
                            "(This section replaces the old BalancedBreaking section of 5.1, whose values are no longer read.)")
                    .push("BalancedBreaking2");

            enabled = builder
                    .comment("Balanced breaking for all players. Dedicated servers only; in singleplayer and on LAN worlds the host's client",
                            "setting (player settings, client config Gameplay.balancedBreakingEnabled) decides and this switch is ignored.")
                    .define("enabled", true);

            durabilityMultiplier = new PresetValue.Number<>(builder
                    .comment("Durability uses each mined block costs the tool (vanilla: 1). Unbreaking reduces it like vanilla.",
                            "With SurvivalBreaking.stopBeforeToolBreaks a tool is only used while it has more uses left than this.")
                    .defineInRange("durabilityMultiplier", 1.5, 1.0, 20.0), ServerConfig::currentPreset, preset -> preset.durabilityMultiplier);

            exhaustionPerBlock = new PresetValue.Number<>(builder
                    .comment("Hunger exhaustion per mined stone block, used instead of SurvivalBreaking.exhaustionPerBlock (4.0 exhaustion = 1 food point).",
                            "Scaled per block like the cooldown: softer blocks cost less, harder ones up to twice this; better tools a little less.")
                    .defineInRange("exhaustionPerBlock", 0.01, 0.0, 1.0), ServerConfig::currentPreset, preset -> preset.exhaustionPerBlock);

            minFoodLevel = new PresetValue.Number<>(builder
                    .comment("A balanced operation is refused while the player's food level (0-20, two per shank) is below this. 0 = never refused.")
                    .defineInRange("minFoodLevel", 6, 0, 20), ServerConfig::currentPreset, preset -> preset.minFoodLevel);

            cooldownBaseSeconds = builder
                    .comment("Cooldown every balanced operation starts with, in real-time seconds. Real time: it also runs while the player",
                            "is offline or the server is stopped, and survives relog, restart, death and respawn.")
                    .defineInRange("cooldownBaseSeconds", 2, 0, 3600);

            cooldownMillisPerBlock = builder
                    .comment("Milliseconds each mined block adds to the cooldown. A stone block counts 1; a block counts its hardness / 1.5,",
                            "at least 0.1 and at most 3 (dirt about 0.33, deepslate 2, obsidian 3). Example with the defaults and an iron",
                            "pickaxe: 10 stone about 2.4 s, 64 stone about 4.7 s, 2048 stone about 88 s.")
                    .defineInRange("cooldownMillisPerBlock", 43, 0, 10000);

            cooldownMaxSeconds = builder
                    .comment("Longest cooldown, in seconds (never shorter than the base cooldown).")
                    .defineInRange("cooldownMaxSeconds", 90, 0, 86400);

            maxToolReductionPercent = builder
                    .comment("Most a fast tool takes off each block's cooldown and hunger, in percent. A tool takes 5 % per doubling of",
                            "its mining speed (Efficiency included) above a stone pickaxe: iron about 3 %, diamond 5 %, netherite with Efficiency V about 15 %.")
                    .defineInRange("maxToolReductionPercent", 20, 0, 90);

            upgradeReductionPercentPerTier = builder
                    .comment("Percent the Building Upgrade of Sophisticated Backpacks takes off the cooldown per tier (tier 5 with 5: 25 % shorter).")
                    .defineInRange("upgradeReductionPercentPerTier", 5, 0, 20);

            cooldownWindowMinutes = builder
                    .comment("Rolling window, in minutes, in which the balanced operations of a player are counted for the escalation.")
                    .defineInRange("cooldownWindowMinutes", 30, 1, 1440);

            cooldownFreeUses = builder
                    .comment("Operations within the window that get no escalation.")
                    .defineInRange("cooldownFreeUses", 10, 0, 1000);

            cooldownStepSeconds = builder
                    .comment("Escalation: seconds added to the cooldown for every operation within the window beyond the free ones. 0 = off.")
                    .defineInRange("cooldownStepSeconds", 0, 0, 3600);

            builder.pop();
        }
    }
}
