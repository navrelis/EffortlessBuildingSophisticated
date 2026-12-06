package sophisticated.building.buildmode;

import net.minecraft.core.BlockPos;

import java.util.List;

/**
 * Pure shape helpers shared by the build modes (no Minecraft world access, no options, so they are unit tested).
 */
public final class ShapeMath {

	private ShapeMath() {
	}

	/** Implicit solid: true where the shape has a block. */
	public interface Solid {
		boolean at(int x, int y, int z);
	}

	/**
	 * Hollow = every solid block that has a face neighbour outside the solid. Closed (watertight) by construction.
	 * With {@code flat} only the four horizontal neighbours count (a one layer shape such as a circle outline).
	 * The solid must be empty outside the given bounds.
	 */
	public static void shell(List<BlockPos> out, int minX, int maxX, int minY, int maxY, int minZ, int maxZ, boolean flat, Solid solid) {
		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				for (int y = minY; y <= maxY; y++) {
					if (!solid.at(x, y, z)) continue;
					if (!solid.at(x + 1, y, z) || !solid.at(x - 1, y, z) || !solid.at(x, y, z + 1) || !solid.at(x, y, z - 1)
							|| (!flat && (!solid.at(x, y + 1, z) || !solid.at(x, y - 1, z)))) {
						out.add(new BlockPos(x, y, z));
					}
				}
			}
		}
	}

	/** Solid cells of the bounds, in the same x, z, y order as {@link #shell}. */
	public static void fill(List<BlockPos> out, int minX, int maxX, int minY, int maxY, int minZ, int maxZ, Solid solid) {
		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				for (int y = minY; y <= maxY; y++) {
					if (solid.at(x, y, z)) out.add(new BlockPos(x, y, z));
				}
			}
		}
	}

	/** Ellipse test used by Circle, Cylinder, Cone and Sphere: radii get the usual +0.4 before this is called. */
	public static boolean inEllipse(double dx, double dz, double rx, double rz) {
		double a = dx / rx;
		double b = dz / rz;
		return a * a + b * b < 1;
	}
}
