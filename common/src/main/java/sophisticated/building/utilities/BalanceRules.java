package sophisticated.building.utilities;

/**
 * Pure rules of balanced survival breaking (server config section {@code BalancedBreaking2}, client toggle
 * {@code Gameplay.balancedBreakingEnabled}): when it is on, who it applies to, what one mined block costs and why a request is
 * refused. No Minecraft imports and no config access so this class is directly unit-testable (see
 * {@code BalanceRulesTest}); the server glue is {@code BalancedBreaking}. Keep Java 8 compatible.
 */
public final class BalanceRules {

	/** Operations that mine fewer blocks are exempt from every balance rule: they equal a vanilla break. */
	public static final int MIN_BLOCKS = 2;

	/** Why a balanced operation was refused when the request arrived. */
	public enum Refusal {
		NONE, COOLDOWN, HUNGER
	}

	private BalanceRules() {
	}

	/**
	 * Whether balanced breaking is on for the players of a server. A dedicated server only follows its server config;
	 * an integrated server (singleplayer, a LAN world) only follows the host's client toggle, its server config is
	 * ignored there, so the host can always switch it off.
	 */
	public static boolean isEnabled(boolean serverConfigEnabled, boolean dedicatedServer, boolean hostClientSetting) {
		return dedicatedServer ? serverConfigEnabled : hostClientSetting;
	}

	/** Whether an operation that mines {@code minedBlocks} blocks is balanced: never in creative, never for one block. */
	public static boolean applies(boolean enabled, boolean creative, int minedBlocks) {
		return enabled && !creative && minedBlocks >= MIN_BLOCKS;
	}

	/** Durability uses one mined block costs a tool at most (selection): the multiplier rounded up when balanced, else 1; see {@link ToolWear} for the uses actually charged. */
	public static int usesPerBlock(boolean balanced, double durabilityMultiplier) {
		return balanced ? ToolWear.maxUses(durabilityMultiplier) : 1;
	}

	/** A balanced operation needs at least {@code minFoodLevel} food (0..20, two per shank). */
	public static boolean tooHungry(int foodLevel, int minFoodLevel) {
		return foodLevel < minFoodLevel;
	}

	/** The request-time check: a running cooldown first, then hunger. */
	public static Refusal check(long cooldownRemainingMillis, int foodLevel, int minFoodLevel) {
		if (cooldownRemainingMillis > 0) {
			return Refusal.COOLDOWN;
		}
		if (tooHungry(foodLevel, minFoodLevel)) {
			return Refusal.HUNGER;
		}
		return Refusal.NONE;
	}

	/** Whole seconds shown for a remaining cooldown, rounded up so that 0.2 s left still shows 1 s. */
	public static long displaySeconds(long remainingMillis) {
		return remainingMillis <= 0 ? 0 : (remainingMillis + 999) / 1000;
	}

	/**
	 * The cooldown settings from the config's units (seconds, minutes, milliseconds per block). The maximum is never
	 * below the base, so a maximum configured lower than the base cannot cut a cooldown short.
	 */
	public static BalanceCooldown.Settings settings(int baseSeconds, int windowMinutes, int freeUses, int stepSeconds, int maxSeconds,
			int millisPerBlock) {
		long base = Math.max(0, baseSeconds) * 1000L;
		long max = Math.max(base, Math.max(0, maxSeconds) * 1000L);
		return new BalanceCooldown.Settings(base, Math.max(0, windowMinutes) * 60_000L, Math.max(0, freeUses),
				Math.max(0, stepSeconds) * 1000L, max, Math.max(0, millisPerBlock));
	}

	/**
	 * Weight of a mined block from its hardness: hardness / 1.5 (stone = 1), between 0.1 and 3. Unbreakable blocks
	 * (negative hardness, bedrock is -1) weigh nothing; they are never mined.
	 */
	public static double blockWeight(float hardness) {
		if (hardness < 0) {
			return 0.0;
		}
		return clamp(hardness / 1.5, 0.1, 3.0);
	}

	/** Mining speed of a tool: its speed on the block (1 for the hand) plus vanilla's Efficiency bonus (level² + 1). */
	public static double toolSpeed(float destroySpeed, int efficiency) {
		return destroySpeed + (efficiency > 0 ? efficiency * efficiency + 1 : 0);
	}

	/**
	 * Share a better tool takes off a block's cost: 5 % per doubling of the speed above 4 (a stone pickaxe), between 0
	 * and {@code maxReduction} (0..1).
	 */
	public static double toolReduction(double toolSpeed, double maxReduction) {
		if (toolSpeed <= 4.0) {
			return 0.0;
		}
		return clamp(0.05 * Math.log(toolSpeed / 4.0) / Math.log(2.0), 0.0, Math.max(0.0, maxReduction));
	}

	/** Cooldown cost of one mined block: its weight less the tool reduction. */
	public static double blockCost(double weight, double toolReduction) {
		return weight * (1.0 - toolReduction);
	}

	/** Hunger of one mined block, as a factor on the configured exhaustion per block: weight up to 2, less the tool reduction. */
	public static double hungerFactor(double weight, double toolReduction) {
		return Math.min(weight, 2.0) * (1.0 - toolReduction);
	}

	/** Factor on the cooldown for a Building Upgrade tier (0 = none): {@code reductionPerTier} (0..1) less per tier, never below 0. */
	public static double upgradeFactor(int tier, double reductionPerTier) {
		return Math.max(0.0, 1.0 - Math.max(0.0, reductionPerTier) * Math.max(0, tier));
	}

	private static double clamp(double value, double min, double max) {
		return Math.max(min, Math.min(max, value));
	}
}
