package ebbench.client;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * One measured operation: a build mode, a box that it fills (place) or empties (break), and where the player hovers.
 * The ground of the default superflat world is the grass at y -61, so builds start at y -60. Click targets are chosen
 * so that both mods' shared plane-intersection maths (BuildModes#findYBound / findXBound) land in the middle of the
 * intended block: the corner block's top face, then the opposite corner on the base plane, then the height.
 */
record Scenario(String name, String mode, boolean place, boolean survival, BlockPos min, BlockPos max, Vec3 feet, Kind kind) {

    /**
     * NORMAL: one click sequence, measured. UNDO: the box is built first (place, not measured), then the mod's own undo
     * action is run and measured (the box has to become empty again). OURS_ONLY: normal, but beyond the original's
     * limits: the original is run with a short timeout to show that it builds nothing.
     */
    enum Kind { NORMAL, UNDO, OURS_ONLY }

    Scenario(String name, String mode, boolean place, boolean survival, BlockPos min, BlockPos max, Vec3 feet) {
        this(name, mode, place, survival, min, max, feet, Kind.NORMAL);
    }

    static final List<Scenario> ALL = List.of(
            new Scenario("floor_1k_place", "FLOOR", true, false, new BlockPos(0, -60, 0), new BlockPos(31, -60, 31), new Vec3(16, -46, 16)),
            new Scenario("floor_1k_break", "FLOOR", false, false, new BlockPos(0, -60, 0), new BlockPos(31, -60, 31), new Vec3(16, -46, 16)),
            new Scenario("cube_8k_place", "CUBE", true, false, new BlockPos(0, -60, 0), new BlockPos(19, -41, 19), new Vec3(10, -29, 10)),
            new Scenario("cube_8k_break", "CUBE", false, false, new BlockPos(0, -60, 0), new BlockPos(19, -41, 19), new Vec3(10, -29, 10)),
            new Scenario("cube_30k_place", "CUBE", true, false, new BlockPos(0, -60, 0), new BlockPos(30, -30, 30), new Vec3(15.5, -18, 15.5)),
            new Scenario("cube_30k_break", "CUBE", false, false, new BlockPos(0, -60, 0), new BlockPos(30, -30, 30), new Vec3(15.5, -18, 15.5)),
            new Scenario("floor_1k_place_survival", "FLOOR", true, true, new BlockPos(0, -60, 0), new BlockPos(31, -60, 31), new Vec3(16, -46, 16)),
            // 47^3 = 103,823 blocks: over the original's hard cap of 100,000 (ServerConfig clamps creativeMaxBlocksPlaced), inside ours when raised
            new Scenario("cube_100k_place", "CUBE", true, false, new BlockPos(0, -60, 0), new BlockPos(46, -14, 46), new Vec3(23.5, -7, 23.5), Kind.OURS_ONLY),
            new Scenario("cube_100k_break", "CUBE", false, false, new BlockPos(0, -60, 0), new BlockPos(46, -14, 46), new Vec3(23.5, -7, 23.5), Kind.OURS_ONLY),
            new Scenario("cube_30k_undo", "CUBE", true, false, new BlockPos(0, -60, 0), new BlockPos(30, -30, 30), new Vec3(15.5, -18, 15.5), Kind.UNDO));

    /** "normal" (1k floors, 8k cube) or "extreme" (30k and 100k cubes, 30k undo). */
    String suite() {
        return name.startsWith("cube_30k") || name.startsWith("cube_100k") ? "extreme" : "normal";
    }

    int total() {
        return (max.getX() - min.getX() + 1) * (max.getY() - min.getY() + 1) * (max.getZ() - min.getZ() + 1);
    }

    boolean threeClicks() {
        return mode.equals("CUBE");
    }

    /** Points to aim at for click 1, 2 (and 3). */
    List<Vec3> targets() {
        double topOfFirst = place ? min.getY() - 0.05 : max.getY() + 1 - 0.05;
        Vec3 first = new Vec3(min.getX() + 0.5, topOfFirst, min.getZ() + 0.5);
        Vec3 second = new Vec3(max.getX() + 0.5, place ? min.getY() : max.getY(), max.getZ() + 0.5);
        if (!threeClicks()) return List.of(first, second);
        Vec3 third = new Vec3(max.getX(), (place ? max.getY() : min.getY()) + 0.5, max.getZ());
        return List.of(first, second, third);
    }

    String beginCommand(String id) {
        return beginCommand(id, place, "none", 0);
    }

    /** flags: "none", "protect" or "keep" (leave the area and the player as they are); timeoutTicks 0 = default */
    String beginCommand(String id, boolean placeNotBreak, String flags, int timeoutTicks) {
        return "ebbench begin " + id + " " + (placeNotBreak ? "place" : "break") + " " + min.getX() + " " + min.getY() + " " + min.getZ()
                + " " + max.getX() + " " + max.getY() + " " + max.getZ() + " " + (survival ? "survival" : "creative")
                + " " + feet.x + " " + feet.y + " " + feet.z
                + (timeoutTicks > 0 || !flags.equals("none") ? " " + flags + " " + (timeoutTicks > 0 ? timeoutTicks : 1200) : "");
    }
}
