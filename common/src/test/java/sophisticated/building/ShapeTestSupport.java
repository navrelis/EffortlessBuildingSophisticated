package sophisticated.building;

import net.minecraft.core.BlockPos;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

final class ShapeTestSupport {

	private ShapeTestSupport() {
	}

	/**
	 * Number of cells of the filled shape that are not part of the hollow shape yet can be reached from outside
	 * through air (6-neighbour flood fill from the bounding box border). With {@code groundSolid} nothing below the
	 * lowest filled layer can be entered (terrain sits on the ground).
	 */
	static int leaks(Collection<BlockPos> full, Collection<BlockPos> hollow, boolean groundSolid) {
		return leaks(full, hollow, groundSolid, false);
	}

	/** With {@code flat} the flood stays inside the layers of the shape (one layer shapes such as circles). */
	static int leaks(Collection<BlockPos> full, Collection<BlockPos> hollow, boolean groundSolid, boolean flat) {
		Set<BlockPos> shell = new HashSet<>(hollow);
		Set<BlockPos> interior = new HashSet<>(full);
		interior.removeAll(shell);
		if (interior.isEmpty()) return 0;
		int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
		int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
		for (BlockPos p : full) {
			minX = Math.min(minX, p.getX()); maxX = Math.max(maxX, p.getX());
			minY = Math.min(minY, p.getY()); maxY = Math.max(maxY, p.getY());
			minZ = Math.min(minZ, p.getZ()); maxZ = Math.max(maxZ, p.getZ());
		}
		minX--; minZ--;
		maxX++; maxZ++;
		if (!flat) {
			minY = groundSolid ? minY : minY - 1;
			maxY++;
		}
		Set<BlockPos> seen = new HashSet<>();
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		BlockPos start = new BlockPos(minX, maxY, minZ);
		queue.add(start);
		seen.add(start);
		int reached = 0;
		while (!queue.isEmpty()) {
			BlockPos p = queue.poll();
			if (interior.contains(p)) reached++;
			for (BlockPos q : new BlockPos[]{p.above(), p.below(), p.north(), p.south(), p.east(), p.west()}) {
				if (q.getX() < minX || q.getX() > maxX || q.getY() < minY || q.getY() > maxY || q.getZ() < minZ || q.getZ() > maxZ) continue;
				if (shell.contains(q) || !seen.add(q)) continue;
				queue.add(q);
			}
		}
		return reached;
	}

	static Set<BlockPos> mirrored(Collection<BlockPos> blocks, boolean x, boolean y, boolean z) {
		int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
		int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
		for (BlockPos p : blocks) {
			minX = Math.min(minX, p.getX()); maxX = Math.max(maxX, p.getX());
			minY = Math.min(minY, p.getY()); maxY = Math.max(maxY, p.getY());
			minZ = Math.min(minZ, p.getZ()); maxZ = Math.max(maxZ, p.getZ());
		}
		Set<BlockPos> out = new HashSet<>();
		for (BlockPos p : blocks) {
			out.add(new BlockPos(x ? minX + maxX - p.getX() : p.getX(), y ? minY + maxY - p.getY() : p.getY(), z ? minZ + maxZ - p.getZ() : p.getZ()));
		}
		return out;
	}
}
