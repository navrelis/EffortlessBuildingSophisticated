package sophisticated.building.utilities;

/**
 * Pure rules of balanced survival breaking (server config section {@code BalancedBreaking2}, client toggle
 * {@code Gameplay.balancedBreakingEnabled}): when it is on, who it applies to and what one mined block costs (its pace
 * is in {@link BreakPacing}). No Minecraft imports and no config access so this class is directly unit-testable (see
 * {@code BalanceRulesTest}); the server glue is {@code BalancedBreaking}. Keep Java 8 compatible.
 */
public final class BalanceRules {

	/** Operations that mine fewer blocks are exempt from every balance rule: they equal a vanilla break. */
	public static final int MIN_BLOCKS = 2;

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

	/** A balanced operation needs at least {@code minFoodLevel} food (0..20, two per shank) to start. */
	public static boolean tooHungry(int foodLevel, int minFoodLevel) {
		return foodLevel < minFoodLevel;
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
	 * Share a better tool takes off a block's work: {@code perDoubling} (0..1) per doubling of the speed above 4 (a
	 * stone pickaxe), between 0 and {@code maxReduction} (0..1).
	 */
	public static double toolReduction(double toolSpeed, double perDoubling, double maxReduction) {
		if (toolSpeed <= 4.0) {
			return 0.0;
		}
		return clamp(Math.max(0.0, perDoubling) * Math.log(toolSpeed / 4.0) / Math.log(2.0), 0.0, Math.max(0.0, maxReduction));
	}

	/** Work of one mined block (see {@link BreakPacing}): its weight less the tool reduction. */
	public static double blockCost(double weight, double toolReduction) {
		return weight * (1.0 - toolReduction);
	}

	/** Hunger of one mined block, as a factor on the configured exhaustion per block: weight up to 2, less the tool reduction. */
	public static double hungerFactor(double weight, double toolReduction) {
		return Math.min(weight, 2.0) * (1.0 - toolReduction);
	}

	/** Factor on a break job's duration for a Building Upgrade tier (0 = none): {@code reductionPerTier} (0..1) less per tier, never below 0. */
	public static double upgradeFactor(int tier, double reductionPerTier) {
		return Math.max(0.0, 1.0 - Math.max(0.0, reductionPerTier) * Math.max(0, tier));
	}

	private static double clamp(double value, double min, double max) {
		return Math.max(min, Math.min(max, value));
	}
}
