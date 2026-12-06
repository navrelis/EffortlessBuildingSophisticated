package sophisticated.building.create.catnip.outliner;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

/** Reusing a slot's finished cluster for an equal selection must draw exactly what a fresh build draws. */
class BlockClusterOutlineReuseTest {

	private static Set<BlockPos> shape() {
		Set<BlockPos> positions = new HashSet<>();
		for (int x = 0; x < 4; x++)
			for (int y = 0; y < 3; y++)
				positions.add(new BlockPos(10 + x, 64 + y, -5));
		positions.add(new BlockPos(10, 64, -4));
		positions.add(new BlockPos(13, 66, -6));
		return positions;
	}

	private static Object field(Object owner, String name) throws ReflectiveOperationException {
		Field field = owner.getClass().getDeclaredField(name);
		field.setAccessible(true);
		return field.get(owner);
	}

	private static Object cluster(Outline outline) throws ReflectiveOperationException {
		return field(outline, "cluster");
	}

	/** Visible faces and edges in world coordinates (the anchor depends on the iteration order, the drawing does not). */
	private static Set<String> geometry(Outline outline) throws ReflectiveOperationException {
		Object cluster = cluster(outline);
		BlockPos anchor = (BlockPos) field(cluster, "anchor");
		Set<String> result = new TreeSet<>();
		for (Map.Entry<?, ?> face : ((Map<?, ?>) field(cluster, "visibleFaces")).entrySet())
			result.add("face " + field(face.getKey(), "axis") + " " + ((BlockPos) field(face.getKey(), "pos")).offset(anchor) + " " + face.getValue());
		for (Object edge : (Set<?>) field(cluster, "visibleEdges"))
			result.add("edge " + field(edge, "axis") + " " + ((BlockPos) field(edge, "pos")).offset(anchor));
		return result;
	}

	private static Outline shown(Outliner outliner, Object slot) {
		return outliner.getOutlines().get(slot).getOutline();
	}

	@Test
	void equalSelectionReusesClusterAndDrawsTheSame() throws ReflectiveOperationException {
		Outliner outliner = new Outliner();
		Set<BlockPos> first = shape();
		Outline.OutlineParams firstParams = outliner.showCluster("slot", first);
		Outline before = shown(outliner, "slot");

		List<BlockPos> reversed = new ArrayList<>(first);
		java.util.Collections.reverse(reversed);
		Set<BlockPos> equal = new LinkedHashSet<>(reversed);
		Outline.OutlineParams secondParams = outliner.showCluster("slot", equal);
		Outline after = shown(outliner, "slot");

		assertNotSame(before, after);
		assertNotSame(firstParams, secondParams);
		assertSame(cluster(before), cluster(after));
		assertEquals(geometry(new BlockClusterOutline(equal)), geometry(after));
	}

	@Test
	void changedSelectionIsBuiltAgain() throws ReflectiveOperationException {
		Outliner outliner = new Outliner();
		Set<BlockPos> selection = shape();
		outliner.showCluster("slot", selection);
		Outline before = shown(outliner, "slot");

		//The outline keeps its own copy: changing the caller's set afterwards must not count as "equal"
		selection.add(new BlockPos(14, 64, -5));
		outliner.showCluster("slot", selection);
		Outline after = shown(outliner, "slot");

		assertNotSame(cluster(before), cluster(after));
		assertEquals(geometry(new BlockClusterOutline(selection)), geometry(after));
	}

	@Test
	void otherSlotIsBuiltOnItsOwn() throws ReflectiveOperationException {
		Outliner outliner = new Outliner();
		outliner.showCluster("a", shape());
		outliner.showCluster("b", shape());
		assertNotSame(cluster(shown(outliner, "a")), cluster(shown(outliner, "b")));
		assertEquals(geometry(shown(outliner, "a")), geometry(shown(outliner, "b")));
	}

	@Test
	void selectionThatIsNotASetIsAlwaysBuilt() throws ReflectiveOperationException {
		Outliner outliner = new Outliner();
		List<BlockPos> list = new ArrayList<>(shape());
		outliner.showCluster("slot", list);
		Outline before = shown(outliner, "slot");
		outliner.showCluster("slot", list);
		Outline after = shown(outliner, "slot");
		assertNotSame(cluster(before), cluster(after));
		assertEquals(geometry(before), geometry(after));
	}
}
