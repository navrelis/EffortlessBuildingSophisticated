package sophisticated.building;

import org.junit.jupiter.api.Test;
import sophisticated.building.utilities.RequestBudget;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RequestBudgetTest {

	private final UUID alice = UUID.randomUUID();
	private final UUID bob = UUID.randomUUID();

	@Test
	void allowsTheLimitPerSecondThenRefuses() {
		RequestBudget budget = new RequestBudget();
		for (int i = 0; i < 5; i++) assertEquals(RequestBudget.ALLOWED, budget.tryAcquire(alice, 100, 5));
		assertEquals(RequestBudget.REFUSED, budget.tryAcquire(alice, 100, 5));
		//Only the first refusal of a window is reported, the rest of a flood is dropped silently
		assertEquals(RequestBudget.REFUSED_SILENT, budget.tryAcquire(alice, 101, 5));
		assertEquals(RequestBudget.REFUSED_SILENT, budget.tryAcquire(alice, 119, 5));
	}

	@Test
	void aNewSecondStartsANewWindow() {
		RequestBudget budget = new RequestBudget();
		for (int i = 0; i < 6; i++) budget.tryAcquire(alice, 100, 5);
		assertEquals(RequestBudget.ALLOWED, budget.tryAcquire(alice, 120, 5));
	}

	@Test
	void playersHaveTheirOwnBudget() {
		RequestBudget budget = new RequestBudget();
		for (int i = 0; i < 6; i++) budget.tryAcquire(alice, 100, 5);
		assertEquals(RequestBudget.ALLOWED, budget.tryAcquire(bob, 100, 5));
	}

	@Test
	void legitFastBuildingStaysUnderTheDefault() {
		//One request every 2 ticks (10 per second) for a minute never hits the default of 30
		RequestBudget budget = new RequestBudget();
		for (long tick = 0; tick < 1200; tick += 2) assertEquals(RequestBudget.ALLOWED, budget.tryAcquire(alice, tick, 30));
	}

	@Test
	void forgetStartsOver() {
		RequestBudget budget = new RequestBudget();
		for (int i = 0; i < 6; i++) budget.tryAcquire(alice, 100, 5);
		budget.forget(alice);
		assertEquals(RequestBudget.ALLOWED, budget.tryAcquire(alice, 100, 5));
	}
}
