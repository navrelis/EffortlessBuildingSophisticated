package sophisticated.building;

import org.junit.jupiter.api.Test;
import sophisticated.building.utilities.BalanceRules;
import sophisticated.building.utilities.BreakPacing;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BreakPacingTest {

	// The 7.0 defaults: 0.6 ticks per work unit, 60 s cap, 10 % per tool doubling up to 40 %, 5 % per upgrade tier
	private static final double TICKS_PER_UNIT = 0.6;
	private static final int MAX_SECONDS = 60;
	private static final double PER_DOUBLING = 0.10;
	private static final double MAX_TOOL = 0.40;

	private static final float STONE = 1.5f;
	private static final float DEEPSLATE = 3f;
	private static final float OBSIDIAN = 50f;
	private static final float IRON = 6f;
	private static final float NETHERITE = 9f;

	/** Work of n blocks of one hardness mined with one tool, summed per block like the server does. */
	private static double work(int blocks, float hardness, float toolSpeed, int efficiency) {
		double reduction = BalanceRules.toolReduction(BalanceRules.toolSpeed(toolSpeed, efficiency), PER_DOUBLING, MAX_TOOL);
		double sum = 0;
		for (int i = 0; i < blocks; i++) {
			sum += BalanceRules.blockCost(BalanceRules.blockWeight(hardness), reduction);
		}
		return sum;
	}

	private static double seconds(int blocks, float hardness, float toolSpeed, int efficiency) {
		return BreakPacing.durationTicks(work(blocks, hardness, toolSpeed, efficiency), TICKS_PER_UNIT, MAX_SECONDS, 1.0) / 20.0;
	}

	@Test
	void durationMatchesTheWorkedExamples() {
		// docs/balance/balance-7.0.md, P2 table (seconds, rounded there to 0.1 or 0.05)
		double[][] expected = {
				// stone iron, stone netherite, stone netherite Eff V, deepslate iron, deepslate netherite, deepslate netherite Eff V, obsidian netherite, obsidian netherite Eff V
				{0.3, 0.3, 0.25, 0.6, 0.55, 0.45, 0.8, 0.65},
				{1.9, 1.7, 1.4, 3.7, 3.4, 2.7, 5.1, 4.0},
				{14.5, 13.6, 10.6, 29.0, 27.2, 21.2, 40.7, 31.7},
				{57.9, 54.3, 42.3, 60, 60, 60, 60, 60},
		};
		int[] counts = {10, 64, 512, 2048};
		for (int row = 0; row < counts.length; row++) {
			int n = counts[row];
			double[] actual = {
					seconds(n, STONE, IRON, 0), seconds(n, STONE, NETHERITE, 0), seconds(n, STONE, NETHERITE, 5),
					seconds(n, DEEPSLATE, IRON, 0), seconds(n, DEEPSLATE, NETHERITE, 0), seconds(n, DEEPSLATE, NETHERITE, 5),
					seconds(n, OBSIDIAN, NETHERITE, 0), seconds(n, OBSIDIAN, NETHERITE, 5),
			};
			for (int column = 0; column < actual.length; column++) {
				assertEquals(expected[row][column], actual[column], 0.06, n + " blocks, column " + column + ": " + Arrays.toString(actual));
			}
		}
	}

	@Test
	void durationIsCappedAtSixtySeconds() {
		assertEquals(1200, BreakPacing.durationTicks(1e9, TICKS_PER_UNIT, MAX_SECONDS, 1.0));
		assertEquals(600, BreakPacing.durationTicks(1e9, TICKS_PER_UNIT, 30, 1.0));
		assertEquals(1200, BreakPacing.durationTicks(2000, TICKS_PER_UNIT, MAX_SECONDS, 1.0)); // exactly at the cap
	}

	@Test
	void upgradeShortensAfterTheCap() {
		double upgrade = BalanceRules.upgradeFactor(5, 0.05);
		assertEquals(900, BreakPacing.durationTicks(1e9, TICKS_PER_UNIT, MAX_SECONDS, upgrade));
		assertEquals(Math.round(290 * 0.75), BreakPacing.durationTicks(work(512, STONE, IRON, 0), TICKS_PER_UNIT, MAX_SECONDS, upgrade));
	}

	@Test
	void durationIsAtLeastOneTick() {
		assertEquals(1, BreakPacing.durationTicks(0, TICKS_PER_UNIT, MAX_SECONDS, 1.0));
		assertEquals(1, BreakPacing.durationTicks(0.1, TICKS_PER_UNIT, MAX_SECONDS, 1.0));
		assertEquals(1, BreakPacing.durationTicks(100, TICKS_PER_UNIT, MAX_SECONDS, 0.0));
		assertEquals(1, BreakPacing.durationTicks(100, 0, MAX_SECONDS, 1.0));
	}

	@Test
	void rateSpreadsTheWorkOverTheDuration() {
		assertEquals(64 / 37.0, BreakPacing.rate(64, 37), 1e-9);
		assertEquals(5.0, BreakPacing.rate(5, 0), 1e-9);
		assertEquals(0.0, BreakPacing.rate(-1, 10), 1e-9);
	}

	/**
	 * Runs a job like the server does: tick 0 is the request (no rate yet), each later tick adds the rate, then blocks
	 * break while the credit covers them, at most maxPerTick per tick. A negative work marks a skipped block (costs
	 * nothing). Returns the tick each block broke (-1: skipped).
	 */
	private static int[] simulate(double[] works, double rate, int maxPerTick) {
		int[] brokeAt = new int[works.length];
		BreakPacing.Pacer pacer = new BreakPacing.Pacer(rate, Math.abs(works[0]));
		int index = 0;
		for (int tick = 0; index < works.length; tick++) {
			if (tick > 0) pacer.tick();
			int broken = 0;
			while (index < works.length && broken < maxPerTick) {
				if (works[index] < 0) {
					brokeAt[index++] = -1;
					continue;
				}
				if (!pacer.canPay(works[index])) break;
				pacer.pay(works[index]);
				brokeAt[index++] = tick;
				broken++;
			}
			if (tick > 100_000) throw new AssertionError("job never ends");
		}
		return brokeAt;
	}

	private static double[] same(int n, double work) {
		double[] works = new double[n];
		Arrays.fill(works, work);
		return works;
	}

	@Test
	void firstBlockBreaksAtOnceAndTheLastWithinTheDuration() {
		double perBlock = work(1, STONE, IRON, 0);
		int ticks = BreakPacing.durationTicks(perBlock * 64, TICKS_PER_UNIT, MAX_SECONDS, 1.0);
		int[] brokeAt = simulate(same(64, perBlock), BreakPacing.rate(perBlock * 64, ticks), 32);
		assertEquals(0, brokeAt[0], "the first block breaks in the tick of the request");
		assertTrue(brokeAt[1] > 0, "the second waits for its work");
		assertTrue(brokeAt[63] <= ticks && brokeAt[63] >= ticks - 1, "last block at " + brokeAt[63] + ", duration " + ticks);
		for (int i = 1; i < 64; i++) {
			assertTrue(brokeAt[i] >= brokeAt[i - 1], "in order");
		}
	}

	@Test
	void perTickLimitKeepsTheCredit() {
		// 100 blocks of work 1 in one tick: 32 per tick, the rest follows in the next ticks without new rate
		double[] works = same(100, 1.0);
		int[] brokeAt = simulate(works, 99.0, 32);
		assertEquals(0, brokeAt[0]);
		assertEquals(1, brokeAt[1]);
		assertEquals(1, brokeAt[32]);
		assertEquals(2, brokeAt[33]);
		assertEquals(4, brokeAt[99]);
	}

	@Test
	void skippedBlocksCostNothing() {
		double[] works = {1, -1, -1, 1, 1};
		int[] brokeAt = simulate(works, 1.0, 32);
		assertEquals(Arrays.toString(new int[]{0, -1, -1, 1, 2}), Arrays.toString(brokeAt));
	}

	@Test
	void pacerPaysAndKeepsTheRest() {
		BreakPacing.Pacer pacer = new BreakPacing.Pacer(0.5, 2.0);
		assertTrue(pacer.canPay(2.0));
		pacer.pay(2.0);
		assertFalse(pacer.canPay(0.6));
		pacer.tick();
		assertTrue(pacer.canPay(0.5));
		pacer.tick();
		pacer.tick();
		pacer.pay(1.0);
		assertEquals(0.5, pacer.credit(), 1e-9);
	}

	@Test
	void ticksLeftAndSeconds() {
		assertEquals(0, BreakPacing.ticksLeft(1.0, 1.0, 0.5));
		assertEquals(4, BreakPacing.ticksLeft(3.0, 1.0, 0.5));
		assertEquals(5, BreakPacing.ticksLeft(3.1, 1.0, 0.5));
		assertEquals(0, BreakPacing.displaySeconds(0));
		assertEquals(1, BreakPacing.displaySeconds(1));
		assertEquals(41, BreakPacing.displaySeconds(801));
	}

	@Test
	void pauseAndHungerLimits() {
		assertFalse(BreakPacing.tooFar(40, 32));
		assertTrue(BreakPacing.tooFar(41, 32));
		assertTrue(BreakPacing.tooHungryToGoOn(2));
		assertFalse(BreakPacing.tooHungryToGoOn(3));
	}

	@Test
	void orderIsTopDownThenNearestThenPosition() {
		// {y, distanceSq, packed}
		long[][] blocks = {{60, 4, 7}, {64, 9, 1}, {60, 1, 9}, {64, 1, 5}, {60, 1, 3}};
		List<long[]> sorted = new ArrayList<>(Arrays.asList(blocks));
		sorted.sort((a, b) -> BreakPacing.compare((int) a[0], a[1], a[2], (int) b[0], b[1], b[2]));
		StringBuilder order = new StringBuilder();
		for (long[] block : sorted) order.append(block[2]).append(' ');
		assertEquals("5 1 3 9 7 ", order.toString());
	}
}
