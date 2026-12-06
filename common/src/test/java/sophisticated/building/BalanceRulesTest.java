package sophisticated.building;

import org.junit.jupiter.api.Test;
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

	private static final double PER_DOUBLING = 0.10;
	private static final double MAX_TOOL = 0.40;
	private static final float IRON_PICKAXE = 6f;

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
		assertEquals(0.0, BalanceRules.toolReduction(1, PER_DOUBLING, MAX_TOOL), 1e-9); // hand
		assertEquals(0.0, BalanceRules.toolReduction(4, PER_DOUBLING, MAX_TOOL), 1e-9); // stone pickaxe
		assertEquals(0.10, BalanceRules.toolReduction(8, PER_DOUBLING, MAX_TOOL), 1e-9); // diamond
		assertEquals(0.20, BalanceRules.toolReduction(16, PER_DOUBLING, MAX_TOOL), 1e-9);
		assertEquals(0.05, BalanceRules.toolReduction(8, 0.05, MAX_TOOL), 1e-9); // the 6.0 rule
	}

	@Test
	void toolReductionMatchesTheDecidedNumbers() {
		assertEquals(0.059, BalanceRules.toolReduction(BalanceRules.toolSpeed(IRON_PICKAXE, 0), PER_DOUBLING, MAX_TOOL), 0.001); // iron 5.9 %
		assertEquals(0.117, BalanceRules.toolReduction(BalanceRules.toolSpeed(9f, 0), PER_DOUBLING, MAX_TOOL), 0.001); // netherite 11.7 %
		assertEquals(0.313, BalanceRules.toolReduction(BalanceRules.toolSpeed(9f, 5), PER_DOUBLING, MAX_TOOL), 0.001); // netherite Eff V 31.3 %
	}

	@Test
	void toolReductionIsCapped() {
		assertEquals(0.40, BalanceRules.toolReduction(10_000, PER_DOUBLING, MAX_TOOL), 1e-9);
		assertEquals(0.20, BalanceRules.toolReduction(10_000, PER_DOUBLING, 0.20), 1e-9);
		assertEquals(0.0, BalanceRules.toolReduction(10_000, PER_DOUBLING, 0), 1e-9);
		assertEquals(0.0, BalanceRules.toolReduction(10_000, 0, MAX_TOOL), 1e-9);
		assertEquals(0.0, BalanceRules.toolReduction(10_000, PER_DOUBLING, -1), 1e-9);
	}

	@Test
	void upgradeFactorPerTier() {
		assertEquals(1.0, BalanceRules.upgradeFactor(0, 0.05), 1e-9);
		assertEquals(0.75, BalanceRules.upgradeFactor(5, 0.05), 1e-9);
		assertEquals(0.0, BalanceRules.upgradeFactor(30, 0.05), 1e-9);
		assertEquals(1.0, BalanceRules.upgradeFactor(-1, 0.05), 1e-9);
	}

	@Test
	void hungerWeightsHardnessUpToTwo() {
		double ironReduction = BalanceRules.toolReduction(6, PER_DOUBLING, MAX_TOOL);
		double exhaustion = 0;
		for (int i = 0; i < 2048; i++) {
			exhaustion += 0.01 * BalanceRules.hungerFactor(BalanceRules.blockWeight(1.5f), ironReduction);
		}
		assertEquals(19.28, exhaustion, 0.01); // 2048 stone at 0.01: about 5 food points
		assertEquals(2.0, BalanceRules.hungerFactor(BalanceRules.blockWeight(50f), 0), 1e-9); // obsidian: capped at 2
		assertEquals(1.0 * 0.8, BalanceRules.hungerFactor(1.0, 0.2), 1e-9);
	}
}
