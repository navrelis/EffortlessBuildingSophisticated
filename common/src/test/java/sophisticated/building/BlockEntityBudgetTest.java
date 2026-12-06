package sophisticated.building;

import org.junit.jupiter.api.Test;
import sophisticated.building.systems.BlockEntityBudget;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BlockEntityBudgetTest {

    @Test
    void blockAboveThePerBlockLimitIsRefusedWithoutSpendingBudget() {
        BlockEntityBudget budget = new BlockEntityBudget();
        assertFalse(budget.tryTake(BlockEntityBudget.MAX_BYTES_PER_BLOCK + 1));
        assertTrue(budget.tryTake(BlockEntityBudget.MAX_BYTES_PER_BLOCK));
    }

    @Test
    void operationBudgetRunsOut() {
        BlockEntityBudget budget = new BlockEntityBudget();
        int blocks = BlockEntityBudget.MAX_BYTES_PER_OPERATION / BlockEntityBudget.MAX_BYTES_PER_BLOCK;
        for (int i = 0; i < blocks; i++) assertTrue(budget.tryTake(BlockEntityBudget.MAX_BYTES_PER_BLOCK), "block " + i);
        assertFalse(budget.tryTake(1), "budget spent");
    }

    @Test
    void smallBlocksFitUntilTheBudgetIsSpent() {
        BlockEntityBudget budget = new BlockEntityBudget();
        int taken = 0;
        while (budget.tryTake(1000)) taken++;
        assertTrue(taken == BlockEntityBudget.MAX_BYTES_PER_OPERATION / 1000);
    }
}
