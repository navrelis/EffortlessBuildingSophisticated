package sophisticated.building;

import org.junit.jupiter.api.Test;
import sophisticated.building.utilities.BalanceCooldown;
import sophisticated.building.utilities.BalanceRules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BalanceRulesTest {

	@Test
	void dedicatedServerOnlyFollowsItsServerConfig() {
		assertFalse(BalanceRules.isEnabled(false, true, false));
		assertFalse(BalanceRules.isEnabled(false, true, true), "a host toggle never reaches a dedicated server");
		assertTrue(BalanceRules.isEnabled(true, true, false));
		assertTrue(BalanceRules.isEnabled(true, true, true));
	}

	@Test
	void integratedServerOnlyFollowsTheHostToggle() {
		assertFalse(BalanceRules.isEnabled(false, false, false));
		assertTrue(BalanceRules.isEnabled(false, false, true));
		assertFalse(BalanceRules.isEnabled(true, false, false), "the host's toggle off wins over the server config");
		assertTrue(BalanceRules.isEnabled(true, false, true));
	}

	@Test
	void oneBlockOperationsAreExempt() {
		assertFalse(BalanceRules.applies(true, false, 0));
		assertFalse(BalanceRules.applies(true, false, 1));
		assertTrue(BalanceRules.applies(true, false, 2));
		assertTrue(BalanceRules.applies(true, false, 500));
	}

	@Test
	void creativeAndOffAreExempt() {
		assertFalse(BalanceRules.applies(true, true, 10));
		assertFalse(BalanceRules.applies(false, false, 10));
	}

	@Test
	void usesPerBlockIsTheMultiplierOnlyWhenBalanced() {
		assertEquals(1, BalanceRules.usesPerBlock(false, 5));
		assertEquals(5, BalanceRules.usesPerBlock(true, 5));
		assertEquals(20, BalanceRules.usesPerBlock(true, 20));
		assertEquals(1, BalanceRules.usesPerBlock(true, 0), "never below one use");
	}

	@Test
	void hungerRefusesBelowTheMinimumFoodLevel() {
		assertTrue(BalanceRules.tooHungry(6, 7));
		assertFalse(BalanceRules.tooHungry(7, 7));
		assertFalse(BalanceRules.tooHungry(0, 0), "0 never refuses");
	}

	@Test
	void cooldownIsCheckedBeforeHunger() {
		assertEquals(BalanceRules.Refusal.COOLDOWN, BalanceRules.check(1, 0, 7));
		assertEquals(BalanceRules.Refusal.HUNGER, BalanceRules.check(0, 6, 7));
		assertEquals(BalanceRules.Refusal.NONE, BalanceRules.check(0, 20, 7));
	}

	@Test
	void displaySecondsRoundsUp() {
		assertEquals(0, BalanceRules.displaySeconds(0));
		assertEquals(0, BalanceRules.displaySeconds(-50));
		assertEquals(1, BalanceRules.displaySeconds(1));
		assertEquals(1, BalanceRules.displaySeconds(1000));
		assertEquals(42, BalanceRules.displaySeconds(41_200));
	}

	@Test
	void settingsConvertConfigUnits() {
		BalanceCooldown.Settings settings = BalanceRules.settings(15, 30, 10, 5, 120, 0);
		assertEquals(15_000L, settings.baseMillis);
		assertEquals(30 * 60_000L, settings.windowMillis);
		assertEquals(10, settings.freeUses);
		assertEquals(5_000L, settings.stepMillis);
		assertEquals(120_000L, settings.maxMillis);
	}

	@Test
	void maximumIsNeverBelowTheBase() {
		BalanceCooldown.Settings settings = BalanceRules.settings(60, 30, 10, 5, 10, 0);
		assertEquals(60_000L, settings.maxMillis);
		BalanceCooldown cooldown = new BalanceCooldown();
		cooldown.recordUse(1_000_000L, settings);
		assertEquals(60_000L, cooldown.remainingMillis(1_000_000L, settings));
	}

	// The 5.2.0 defaults: base 2 s, window 30 min, 10 free uses, step 0 (off), max 90 s, 43 ms per block
	private static final BalanceCooldown.Settings NEW_DEFAULTS = BalanceRules.settings(2, 30, 10, 0, 90, 43);
	private static final double MAX_TOOL = 0.20;
	private static final double PER_TIER = 0.05;
	private static final float IRON_PICKAXE = 6f;

	/** Cost of n blocks of one hardness mined with one tool, summed per block like the server does. */
	private static double cost(int blocks, float hardness, float toolSpeed, int efficiency) {
		double reduction = BalanceRules.toolReduction(BalanceRules.toolSpeed(toolSpeed, efficiency), MAX_TOOL);
		double sum = 0;
		for (int i = 0; i < blocks; i++) {
			sum += BalanceRules.blockCost(BalanceRules.blockWeight(hardness), reduction);
		}
		return sum;
	}

	private static long cooldown(double cost, int tier) {
		return BalanceCooldown.cooldownFor(1, cost, BalanceRules.upgradeFactor(tier, PER_TIER), NEW_DEFAULTS);
	}

	@Test
	void blockWeightFollowsHardness() {
		assertEquals(1.0, BalanceRules.blockWeight(1.5f), 1e-9); // stone
		assertEquals(2.0, BalanceRules.blockWeight(3f), 1e-9); // deepslate
		assertEquals(0.4, BalanceRules.blockWeight(0.6f), 1e-6); // dirt-like
		assertEquals(3.0, BalanceRules.blockWeight(50f), 1e-9); // obsidian: capped
		assertEquals(0.1, BalanceRules.blockWeight(0f), 1e-9); // instant blocks: minimum
		assertEquals(0.0, BalanceRules.blockWeight(-1f), 1e-9); // unbreakable: excluded
	}

	@Test
	void toolSpeedAddsEfficiency() {
		assertEquals(1.0, BalanceRules.toolSpeed(1f, 0), 1e-9); // hand
		assertEquals(6.0, BalanceRules.toolSpeed(IRON_PICKAXE, 0), 1e-9);
		assertEquals(6.0 + 2, BalanceRules.toolSpeed(IRON_PICKAXE, 1), 1e-9);
		assertEquals(9.0 + 26, BalanceRules.toolSpeed(9f, 5), 1e-9); // netherite, Efficiency V
	}

	@Test
	void toolReductionPerDoublingAboveStoneTools() {
		assertEquals(0.0, BalanceRules.toolReduction(1, MAX_TOOL), 1e-9); // hand
		assertEquals(0.0, BalanceRules.toolReduction(4, MAX_TOOL), 1e-9); // stone pickaxe
		assertEquals(0.05, BalanceRules.toolReduction(8, MAX_TOOL), 1e-9);
		assertEquals(0.05 * Math.log(1.5) / Math.log(2), BalanceRules.toolReduction(6, MAX_TOOL), 1e-9);
		assertEquals(0.20, BalanceRules.toolReduction(10_000, MAX_TOOL), 1e-9); // capped
		assertEquals(0.0, BalanceRules.toolReduction(10_000, 0), 1e-9);
	}

	@Test
	void stoneWithIronPickaxeMatchesTheDecidedNumbers() {
		assertEquals(2_417L, cooldown(cost(10, 1.5f, IRON_PICKAXE, 0), 0)); // about 2.4 s
		assertEquals(4_672L, cooldown(cost(64, 1.5f, IRON_PICKAXE, 0), 0)); // about 4.7 s
		assertEquals(87_488L, cooldown(cost(2048, 1.5f, IRON_PICKAXE, 0), 0)); // about 88 s
	}

	@Test
	void cooldownIsCapped() {
		assertEquals(90_000L, cooldown(cost(2048, 3f, IRON_PICKAXE, 0), 0)); // deepslate
		assertEquals(90_000L, cooldown(1e9, 0));
	}

	@Test
	void upgradeTierShortensTheCooldown() {
		double stone = cost(2048, 1.5f, IRON_PICKAXE, 0);
		long full = cooldown(stone, 0);
		for (int tier = 0; tier <= 5; tier++) {
			assertEquals(Math.round(full * (1 - PER_TIER * tier)), cooldown(stone, tier), "tier " + tier);
		}
		assertEquals(Math.round(87_488 * 0.75), cooldown(stone, 5));
		assertEquals(67_500L, cooldown(1e9, 5)); // the cap is applied before the tier
		assertEquals(0.0, BalanceRules.upgradeFactor(30, PER_TIER), 1e-9);
		assertEquals(1.0, BalanceRules.upgradeFactor(-1, PER_TIER), 1e-9);
	}

	@Test
	void stepZeroMeansNoEscalation() {
		double stone = cost(10, 1.5f, IRON_PICKAXE, 0);
		assertEquals(cooldown(stone, 0), BalanceCooldown.cooldownFor(200, stone, 1.0, NEW_DEFAULTS));
	}

	@Test
	void hungerWeightsHardnessUpToTwo() {
		double ironReduction = BalanceRules.toolReduction(6, MAX_TOOL);
		double exhaustion = 0;
		for (int i = 0; i < 2048; i++) {
			exhaustion += 0.02 * BalanceRules.hungerFactor(BalanceRules.blockWeight(1.5f), ironReduction);
		}
		assertEquals(39.76, exhaustion, 0.01); // 2048 stone: about 10 food points
		assertEquals(2.0, BalanceRules.hungerFactor(BalanceRules.blockWeight(50f), 0), 1e-9); // obsidian: capped at 2
		assertEquals(1.0 * 0.8, BalanceRules.hungerFactor(1.0, 0.2), 1e-9);
	}
}
