package sophisticated.building.client.gui;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import org.junit.jupiter.api.Test;
import sophisticated.building.utilities.BlockEntry;
import sophisticated.building.utilities.BlockSet;
import sophisticated.building.utilities.MaterialCost;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

/** The HUD tally is reused only while the same block set reports no change. */
class MaterialCostOverlayCacheTest {

	private static BlockSet setWith(BlockPos... positions) {
		BlockSet blocks = new BlockSet();
		for (BlockPos pos : positions) {
			blocks.put(pos, new BlockEntry(pos));
		}
		return blocks;
	}

	@Test
	void unchangedSetReusesTheTally() {
		MaterialCostOverlay overlay = new MaterialCostOverlay();
		BlockSet blocks = setWith(new BlockPos(0, 64, 0), new BlockPos(1, 64, 0));
		Map<Item, Integer> first = overlay.costs(blocks);
		assertSame(first, overlay.costs(blocks));
		assertEquals(MaterialCost.tally(blocks), first);
	}

	@Test
	void changeCounterRecountsTheSameSet() {
		MaterialCostOverlay overlay = new MaterialCostOverlay();
		BlockSet blocks = setWith(new BlockPos(0, 64, 0));
		Map<Item, Integer> first = overlay.costs(blocks);
		blocks.put(new BlockPos(1, 64, 0), new BlockEntry(new BlockPos(1, 64, 0)));
		blocks.markChanged();
		Map<Item, Integer> second = overlay.costs(blocks);
		assertNotSame(first, second);
		assertEquals(MaterialCost.tally(blocks), second);
	}

	@Test
	void otherSetIsCountedOnItsOwn() {
		MaterialCostOverlay overlay = new MaterialCostOverlay();
		BlockSet a = setWith(new BlockPos(0, 64, 0));
		BlockSet b = setWith(new BlockPos(0, 64, 0));
		Map<Item, Integer> first = overlay.costs(a);
		assertNotSame(first, overlay.costs(b));
	}
}
