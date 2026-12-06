package sophisticated.building;

import org.junit.jupiter.api.Test;
import sophisticated.building.utilities.ToolWear;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ToolWearTest {

    private static int sum(UUID player, int blocks, double multiplier) {
        int total = 0;
        for (int i = 0; i < blocks; i++) total += ToolWear.next(player, multiplier);
        return total;
    }

    @Test
    void oneAndAHalfAlternatesBetweenOneAndTwoUses() {
        UUID player = UUID.randomUUID();
        assertEquals(1, ToolWear.next(player, 1.5));
        assertEquals(2, ToolWear.next(player, 1.5));
        assertEquals(1, ToolWear.next(player, 1.5));
        assertEquals(2, ToolWear.next(player, 1.5));
    }

    @Test
    void nBlocksCostTheFlooredProduct() {
        for (int blocks : new int[]{1, 2, 3, 7, 100, 2048}) {
            assertEquals((int) Math.floor(blocks * 1.5), sum(UUID.randomUUID(), blocks, 1.5), blocks + " blocks");
            assertEquals(ToolWear.total(blocks, 1.5), sum(UUID.randomUUID(), blocks, 1.5));
        }
    }

    @Test
    void wholeMultipliersCostTheSameEveryBlock() {
        UUID player = UUID.randomUUID();
        assertEquals(1, sum(player, 1, 1.0));
        assertEquals(30, sum(player, 10, 3.0));
        assertEquals(20, sum(player, 10, 2.0));
    }

    @Test
    void neverBelowOneUse() {
        assertEquals(5, sum(UUID.randomUUID(), 5, 0.2));
    }

    @Test
    void playersDoNotShareTheirRemainder() {
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        assertEquals(1, ToolWear.next(a, 1.5));
        assertEquals(1, ToolWear.next(b, 1.5));
        assertEquals(2, ToolWear.next(a, 1.5));
        ToolWear.reset(b);
        assertEquals(1, ToolWear.next(b, 1.5));
    }

    @Test
    void maxUsesRoundsUp() {
        assertEquals(1, ToolWear.maxUses(1.0));
        assertEquals(2, ToolWear.maxUses(1.5));
        assertEquals(3, ToolWear.maxUses(3.0));
        assertEquals(1, ToolWear.maxUses(0.0));
    }
}
