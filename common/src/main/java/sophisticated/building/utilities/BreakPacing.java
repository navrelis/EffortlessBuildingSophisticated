package sophisticated.building.utilities;

/**
 * Pure rules of progressive breaking (server config section {@code BalancedBreaking2}): how long a balanced break job
 * takes, its pace, and the order its blocks break in. A job's blocks each have a work ({@link BalanceRules#blockCost});
 * the job takes {@link #durationTicks} ticks for all of it, so it gains {@link #rate} work per tick and breaks a block
 * as soon as its credit covers the block's work ({@link Pacer}). No Minecraft imports and no config access so this
 * class is directly unit-testable (see {@code BreakPacingTest}); the server glue is {@code ProgressiveBreak}.
 * Keep Java 8 compatible.
 */
public final class BreakPacing {

	/** A running job stops when the player's food level falls to this (0..20). */
	public static final int STOP_FOOD_LEVEL = 2;
	/** Extra blocks beyond the request's reach before a job pauses. */
	public static final int PAUSE_EXTRA_DISTANCE = 8;
	/** Ticks a job may stay paused (player too far) before it stops. */
	public static final int MAX_PAUSED_TICKS = 100;
	/** A running job tells its player its progress every this many ticks. */
	public static final int PROGRESS_INTERVAL_TICKS = 10;

	//Rounding slack, so that a credit summed from many rates still pays a block of exactly that work
	private static final double EPSILON = 1e-9;

	private BreakPacing() {
	}

	/**
	 * Ticks a job of {@code totalWork} takes: {@code ceil(totalWork * ticksPerUnit)}, at most {@code maxSeconds}, then
	 * times the Building Upgrade factor ({@link BalanceRules#upgradeFactor}), at least 1.
	 */
	public static int durationTicks(double totalWork, double ticksPerUnit, int maxSeconds, double upgradeFactor) {
		long ticks = (long) Math.ceil(Math.max(0.0, totalWork) * Math.max(0.0, ticksPerUnit) - EPSILON);
		ticks = Math.min(ticks, Math.max(0, maxSeconds) * 20L);
		return (int) Math.max(1L, Math.round(ticks * Math.max(0.0, upgradeFactor)));
	}

	/** Work a job gains per tick to finish {@code totalWork} in {@code ticks}. */
	public static double rate(double totalWork, int ticks) {
		return Math.max(0.0, totalWork) / Math.max(1, ticks);
	}

	/** Whole seconds shown for ticks left, rounded up. */
	public static int displaySeconds(int ticksLeft) {
		return ticksLeft <= 0 ? 0 : (ticksLeft + 19) / 20;
	}

	/** Ticks until work {@code remainingWork} is paid with {@code credit} at hand, at {@code rate} per tick. */
	public static int ticksLeft(double remainingWork, double credit, double rate) {
		double missing = remainingWork - credit;
		if (missing <= EPSILON || rate <= 0) {
			return 0;
		}
		return (int) Math.ceil(missing / rate - EPSILON);
	}

	/** Whether a job pauses: the next block is farther (largest axis distance) than the request's reach plus {@link #PAUSE_EXTRA_DISTANCE}. */
	public static boolean tooFar(long distance, int maxDistance) {
		return distance > (long) maxDistance + PAUSE_EXTRA_DISTANCE;
	}

	/** Whether a running job stops for hunger. */
	public static boolean tooHungryToGoOn(int foodLevel) {
		return foodLevel <= STOP_FOOD_LEVEL;
	}

	/**
	 * Order of a job's blocks: highest y first, then nearer to the first click (squared distance), then the packed
	 * position. Top-down keeps sand and gravel from falling into the cleared space and never removes the floor under
	 * the player first. Depends only on the block set, so a client can compute the same order.
	 */
	public static int compare(int yA, long distanceSqA, long packedA, int yB, long distanceSqB, long packedB) {
		if (yA != yB) {
			return yA > yB ? -1 : 1;
		}
		if (distanceSqA != distanceSqB) {
			return distanceSqA < distanceSqB ? -1 : 1;
		}
		return Long.compare(packedA, packedB);
	}

	/**
	 * The credit of one job: it starts with the work of the first block (which so breaks at once), gains the rate each
	 * tick, and pays each block that breaks. A block that is skipped costs nothing; credit a tick could not use (per-tick
	 * limits) is kept.
	 */
	public static final class Pacer {
		private final double rate;
		private double credit;

		public Pacer(double rate, double firstWork) {
			this.rate = rate;
			this.credit = Math.max(0.0, firstWork);
		}

		/** One more tick of work. */
		public void tick() {
			credit += rate;
		}

		/** Whether the credit covers a block of this work. */
		public boolean canPay(double work) {
			return credit + EPSILON >= work;
		}

		/** A block of this work broke. */
		public void pay(double work) {
			credit = Math.max(0.0, credit - work);
		}

		public double credit() {
			return credit;
		}

		public double rate() {
			return rate;
		}
	}
}
