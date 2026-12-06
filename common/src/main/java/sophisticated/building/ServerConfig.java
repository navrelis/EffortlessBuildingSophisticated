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
    public static final BreakPacing breakPacing = new BreakPacing(builder);
    public static final Admin admin = new Admin(builder);
    //Not an option: marks the files already migrated to the 7.0.0 defaults (ConfigMigration). A file without it is older.
    public static final ConfigValue<Integer> configVersion = defineConfigVersion(builder);
    // The loader's spec object (Fabric ConfigSpec, NeoForge ModConfigSpec), registered by the loader project.
    public static final Object spec = builder.build();

    private static ConfigValue<Integer> defineConfigVersion(IConfigBuilder builder) {
        builder.push("Version");
        ConfigValue<Integer> value = builder
                .comment("Internal: the config format version. Do not change.")
                .notSynced()
                .defineInRange("configVersion", 0, 0, 1000);
        builder.pop();
        return value;
    }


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
                            "survival replace. With custom every single option counts instead; changing one of them with /ebe config or the",
                            "Server Settings screen switches to custom and keeps the values you saw.",
                            "casual: every level has the limits of level 3, light wear and hunger. balanced: the defaults, level 0 builds a 16 x 16 wall.",
                            "hardcore: the limits of 6.0 (level 0 has vanilla reach and 8 blocks per axis), heavy wear and hunger, no survival replace.")
                    .defineChoice("preset", BalancePreset.DEFAULT_NAME, Arrays.stream(BalancePreset.values()).map(BalancePreset::id).collect(java.util.stream.Collectors.toList()));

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
                    .defineInRange("maxBlocksPlacedAtOnce", 1000000, 1, 1000000);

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
                    .comment("Permission level (0-4, 2 = operators) a player needs to change the server config in game: with /ebe config and the Server Settings screen.",
                            "This option itself can only be changed by level 4 or from the server console.")
                    .notSynced()
                    .defineInRange("configPermissionLevel", 2, 0, 4);

            builder.pop();
        }
    }

    public static class Memory {
        public final ConfigValue<Integer> undoStackSize;
        public final ConfigValue<Integer> maxBlocksPerTick;
        public final ConfigValue<Integer> maxUndoBlocks;

        public Memory(IConfigBuilder builder) {
            builder.push("Memory");

            undoStackSize = builder
                    .comment("How many sets of blocks are remembered for the undo functionality, per player.")
                    .worldRestart()
                    .defineInRange("undoStackSize", 50, 10, 200);

            maxBlocksPerTick = builder
                    .comment("Large placements and breaks are applied in chunks over several ticks. This many blocks are applied per tick on the whole server, shared equally between the running builds.",
                            "A build of at most this many blocks is applied at once.")
                    .defineInRange("maxBlocksPerTick", 2048, 64, 1000000);

            maxUndoBlocks = builder
                    .comment("How many blocks the undo and redo history of one player may hold together. The oldest entries are dropped beyond it (the newest is always kept).")
                    .defineInRange("maxUndoBlocks", 300000, 1000, 10000000);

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
                    .comment("Maximum mining delay (in ticks) for one survival break operation that is not balanced (see BalancedBreaking2).")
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
        public final ConfigValue<Integer> upgradeReductionPercentPerTier;

        public BalancedBreaking(IConfigBuilder builder) {
            builder.comment("Balanced survival breaking: build-mode mass breaking and the mining of survival replace take time while they run",
                            "(progressive breaking: the first block breaks at once, the rest follow from the top down) and cost survival players",
                            "more tool durability and hunger. The time grows with the number and hardness of the mined blocks; better tools and",
                            "the Building Upgrade shorten it. Nothing is locked afterwards. Operations that mine a single block and creative",
                            "players are never affected; placing is never affected.",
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

            upgradeReductionPercentPerTier = builder
                    .comment("Percent the Building Upgrade of Sophisticated Backpacks takes off the time per tier (tier 5 with 5: 25 % shorter).")
                    .defineInRange("upgradeReductionPercentPerTier", 5, 0, 20);

            builder.pop();
        }
    }

    public static class BreakPacing {
        public final ConfigValue<Double> ticksPerUnit;
        public final ConfigValue<Integer> maxSeconds;
        public final ConfigValue<Integer> maxBlocksPerTickPerJob;
        public final ConfigValue<Integer> maxBlocksPerTickServer;
        public final ConfigValue<Integer> toolReductionPercentPerDoubling;
        public final ConfigValue<Integer> maxToolReductionPercent;

        public BreakPacing(IConfigBuilder builder) {
            builder.comment("Progressive breaking (balanced breaking, see BalancedBreaking2): how long a mass break takes while its blocks",
                            "break, how many blocks break per tick, and how much better tools shorten it. Nothing is locked afterwards.")
                    .push("BreakPacing");

            ticksPerUnit = new PresetValue.Number<>(builder
                    .comment("Ticks (1/20 s) each mined block adds to the operation. A stone block counts 1; a block counts its hardness / 1.5,",
                            "at least 0.1 and at most 3 (dirt about 0.33, deepslate 2, obsidian 3), less the tool reduction. Example with the",
                            "defaults and an iron pickaxe: 64 stone about 1.9 s, 512 stone about 14.5 s, 2048 stone about 58 s.")
                    .defineInRange("ticksPerUnit", 0.6, 0.0, 100.0), ServerConfig::currentPreset, preset -> preset.ticksPerUnit);

            maxSeconds = new PresetValue.Number<>(builder
                    .comment("Longest time one operation takes, in seconds; larger ones break faster.")
                    .defineInRange("maxSeconds", 60, 0, 3600), ServerConfig::currentPreset, preset -> preset.maxSeconds);

            maxBlocksPerTickPerJob = new PresetValue.Number<>(builder
                    .comment("Most blocks one operation breaks per tick.")
                    .defineInRange("maxBlocksPerTickPerJob", 32, 1, 4096), ServerConfig::currentPreset, preset -> preset.maxBlocksPerTickPerJob);

            maxBlocksPerTickServer = new PresetValue.Number<>(builder
                    .comment("Most blocks all running operations of the server break per tick together, shared in turn.")
                    .defineInRange("maxBlocksPerTickServer", 256, 1, 65536), ServerConfig::currentPreset, preset -> preset.maxBlocksPerTickServer);

            toolReductionPercentPerDoubling = new PresetValue.Number<>(builder
                    .comment("Percent a tool takes off each block's time and hunger per doubling of its mining speed (Efficiency included)",
                            "above a stone pickaxe: with 10, iron about 6 %, diamond 10 %, netherite 12 %, netherite with Efficiency V about 31 %.")
                    .defineInRange("toolReductionPercentPerDoubling", 10, 0, 100), ServerConfig::currentPreset, preset -> preset.toolReductionPercentPerDoubling);

            maxToolReductionPercent = new PresetValue.Number<>(builder
                    .comment("Most a fast tool takes off each block's time and hunger, in percent.")
                    .defineInRange("maxToolReductionPercent", 40, 0, 90), ServerConfig::currentPreset, preset -> preset.maxToolReductionPercent);

            builder.pop();
        }
    }
}
