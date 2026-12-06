package sophisticated.building;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;
import sophisticated.building.systems.UndoRedo;
import sophisticated.building.utilities.BlockEntry;
import sophisticated.building.utilities.BlockSet;
import sophisticated.building.utilities.FixedStack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UndoTrimTest {

	private static BlockSet set(int size) {
		BlockSet set = new BlockSet();
		for (int i = 0; i < size; i++) set.add(new BlockEntry(new BlockPos(i, 0, 0)));
		return set;
	}

	@Test
	void dropsTheOldestEntriesAndKeepsTheOrder() {
		FixedStack<BlockSet> undo = new FixedStack<>(new BlockSet[10]);
		BlockSet a = set(100), b = set(200), c = set(300);
		undo.push(a);
		undo.push(b);
		undo.push(c);
		UndoRedo.trim(undo, null, 550);
		assertEquals(java.util.Arrays.asList(b, c), undo.elements());
		assertEquals(c, undo.pop());
		assertEquals(b, undo.pop());
		assertTrue(undo.isEmpty());
	}

	@Test
	void theNewestEntryStaysEvenWhenLargerThanTheCap() {
		FixedStack<BlockSet> undo = new FixedStack<>(new BlockSet[10]);
		undo.push(set(50));
		undo.push(set(500));
		UndoRedo.trim(undo, null, 100);
		assertEquals(1, undo.elements().size());
		assertEquals(500, undo.pop().size());
	}

	@Test
	void undoAndRedoShareTheCapUndoFirst() {
		FixedStack<BlockSet> undo = new FixedStack<>(new BlockSet[10]);
		FixedStack<BlockSet> redo = new FixedStack<>(new BlockSet[10]);
		undo.push(set(100));
		undo.push(set(100));
		redo.push(set(100));
		UndoRedo.trim(undo, redo, 200);
		assertEquals(1, undo.elements().size());
		assertEquals(1, redo.elements().size());
	}

	@Test
	void wrappedStackKeepsItsOrder() {
		FixedStack<BlockSet> undo = new FixedStack<>(new BlockSet[3]);
		BlockSet[] sets = {set(1), set(2), set(3), set(4), set(5)};
		for (BlockSet s : sets) undo.push(s);
		assertEquals(java.util.Arrays.asList(sets[2], sets[3], sets[4]), undo.elements());
		UndoRedo.trim(undo, null, 9);
		assertEquals(java.util.Arrays.asList(sets[3], sets[4]), undo.elements());
		assertEquals(sets[4], undo.pop());
	}
}
