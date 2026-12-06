package sophisticated.building;

import org.junit.jupiter.api.Test;
import sophisticated.building.gui.buildmode.RadialButtonLayout;
import sophisticated.building.gui.buildmode.RadialButtonLayout.Cell;
import sophisticated.building.gui.buildmode.RadialButtonLayout.Sector;
import sophisticated.building.gui.buildmode.WheelStyle;

import java.util.Collections;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RadialButtonLayoutTest {

    // RadialMenu's values at full ring size: ring outer edge 88, side buttons 26 from it (at least 14), option rows 39
    // apart from y -13 with a 14 px label above and 14 px kept free at the bottom right; action rows 24 apart from y -36
    private static final double PREFERRED = 114;
    private static final double MIN_INNER = 102;

    /** Option button counts per row of every build mode (BuildModeEnum options: speed 2, thickness 3, fill 2, ...). */
    private static final List<int[]> MODE_OPTION_COUNTS = Arrays.asList(
            new int[]{2}, new int[]{3}, new int[]{2}, new int[]{2}, new int[]{3}, new int[]{3}, new int[]{2}, new int[]{2},
            new int[]{2, 2}, new int[]{2, 2}, new int[]{2, 2}, new int[]{2}, new int[]{2, 2}, new int[]{2, 2, 2, 5});

    /** GUI sizes: the smallest Minecraft allows (320x240), the smoke window, 1920x1080 at GUI scale 4, 3 and 2, 1280x720 at 2. */
    private static final double[][] SIZES = {{320, 240}, {427, 240}, {480, 270}, {640, 360}, {960, 540}, {640, 360}, {341, 256}};

    private static List<int[]> rows(int... counts) {
        List<int[]> rows = new ArrayList<>();
        for (int count : counts) {
            int[] columns = new int[count];
            for (int i = 0; i < count; i++) columns[i] = i;
            rows.add(columns);
        }
        return rows;
    }

    private static List<int[]> leftRows(boolean canReplace) {
        List<int[]> rows = new ArrayList<>();
        rows.add(new int[]{2});
        rows.addAll(canReplace ? rows(5, 4) : rows(4));
        return rows;
    }

    private static RadialButtonLayout.Result right(int[] counts, double w, double h) {
        return RadialButtonLayout.layout(true, rows(counts), w, h, PREFERRED, MIN_INNER, -13, 39, 14, 14);
    }

    private static RadialButtonLayout.Result left(boolean canReplace, double w, double h) {
        return RadialButtonLayout.layout(false, leftRows(canReplace), w, h, PREFERRED, MIN_INNER, -36, RadialButtonLayout.PITCH, 0, 0);
    }

    private static void assertFits(List<Cell> cells, double w, double h, double bottomReserve, String what) {
        for (Cell c : cells) {
            assertTrue(c.left() >= -w / 2 && c.right() <= w / 2 && c.top() >= -h / 2 && c.bottom() <= h / 2 - bottomReserve,
                    what + " " + w + "x" + h + ": " + c + " outside the screen");
            assertTrue(Math.min(Math.abs(c.left()), Math.abs(c.right())) >= MIN_INNER - RadialButtonLayout.HALF,
                    what + " " + w + "x" + h + ": " + c + " reaches into the ring");
            for (Cell o : cells) {
                boolean overlap = o != c && c.left() < o.right() && o.left() < c.right() && c.top() < o.bottom() && o.top() < c.bottom();
                assertTrue(!overlap, what + " " + w + "x" + h + ": " + c + " overlaps " + o);
            }
        }
    }

    @Test
    void everyModesOptionsAndBothActionSetsFitEveryScreenSize() {
        for (double[] size : SIZES) {
            for (int[] counts : MODE_OPTION_COUNTS) {
                assertFits(right(counts, size[0], size[1]).cells(), size[0], size[1], 14, "options " + counts.length + " rows");
            }
            assertFits(left(true, size[0], size[1]).cells(), size[0], size[1], 0, "actions (replace)");
            assertFits(left(false, size[0], size[1]).cells(), size[0], size[1], 0, "actions");
        }
    }

    @Test
    void wideScreensKeepTheOriginalPositions() {
        List<Cell> options = right(new int[]{2, 2, 2, 5}, 960, 540).cells();
        for (Cell c : options) {
            assertEquals(PREFERRED + c.column() * RadialButtonLayout.PITCH, c.x());
            assertEquals(-13 + c.row() * 39, c.y());
        }
        List<Cell> actions = left(true, 960, 540).cells();
        assertEquals(-(PREFERRED + 2 * RadialButtonLayout.PITCH), actions.get(0).x()); // player settings above modifier settings
        assertEquals(-36, actions.get(0).y());
        for (Cell c : actions.subList(1, actions.size())) {
            assertEquals(-(PREFERRED + c.column() * RadialButtonLayout.PITCH), c.x());
            assertEquals(c.row() == 1 ? -12 : 12, c.y());
        }
    }

    @Test
    void theSmokeWindowShiftsTheTerrainRowInsteadOfCuttingIt() {
        // 854x480 at GUI scale 2: the 5 terrain shapes ended 5 px past the right edge at the preferred position
        RadialButtonLayout.Result result = right(new int[]{2, 2, 2, 5}, 427, 240);
        assertTrue(result.inner() < PREFERRED && result.inner() >= MIN_INNER, "inner " + result.inner());
        double rightmost = result.cells().stream().mapToDouble(Cell::right).max().getAsDouble();
        assertTrue(rightmost <= 427 / 2.0 - RadialButtonLayout.MARGIN, "rightmost " + rightmost);
    }

    @Test
    void theSmallestScreenWrapsLongRowsIntoExtraLines() {
        RadialButtonLayout.Result result = right(new int[]{2, 2, 2, 5}, 320, 240);
        long terrainLines = result.cells().stream().filter(c -> c.row() == 3).mapToDouble(Cell::y).distinct().count();
        // 2 columns fit beside the ring: 5 buttons take 3 lines
        assertEquals(3, terrainLines);
        long actionLines = left(true, 320, 240).cells().stream().filter(c -> c.row() == 1).mapToDouble(Cell::y).distinct().count();
        assertEquals(3, actionLines);
    }

    // BuildModeEnum's categories in ring order: 6 basic, 5 diagonal, 5 circular, 3 roof, 1 terrain
    private static final int[] MODE_GROUPS = {0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 3, 3, 3, 4};
    private static final double GAP = 0.05;

    @Test
    void sectorsShareTheRingEvenlyWithAGapBetweenCategories() {
        List<Sector> sectors = RadialButtonLayout.sectors(MODE_GROUPS, GAP);
        assertEquals(20, sectors.size());
        double each = (2 * Math.PI - 5 * GAP) / 20;
        for (int i = 0; i < 20; i++) {
            Sector s = sectors.get(i);
            Sector next = sectors.get((i + 1) % 20);
            assertEquals(each, s.end() - s.begin(), 1e-9);
            double nextBegin = next.begin() + (i == 19 ? 2 * Math.PI : 0);
            assertEquals(MODE_GROUPS[i] != MODE_GROUPS[(i + 1) % 20] ? GAP : 0, nextBegin - s.end(), 1e-9, "after mode " + i);
        }
        // The gap between the last and the first mode is centred on the top
        assertEquals(-Math.PI / 2 + GAP / 2, sectors.get(0).begin(), 1e-9);
        assertEquals(1.5 * Math.PI - GAP / 2, sectors.get(19).end(), 1e-9);
    }

    @Test
    void sectorsWithoutGroupsStartAtTheTop() {
        List<Sector> sectors = RadialButtonLayout.sectors(new int[]{0, 0, 0, 0}, GAP);
        assertEquals(-Math.PI / 2, sectors.get(0).begin(), 1e-9);
        assertEquals(0, sectors.get(0).end(), 1e-9);
        assertEquals(1.5 * Math.PI, sectors.get(3).end(), 1e-9);
    }

    @Test
    void a16PixelIconFitsEverySectorAtFullRingSize() {
        Sector s = RadialButtonLayout.sectors(MODE_GROUPS, GAP).get(0);
        double iconRadius = (48 + 88) / 2.0;
        assertTrue((s.end() - s.begin()) * iconRadius >= 16 + 4, "arc " + (s.end() - s.begin()) * iconRadius);
    }

    @Test
    void a16PixelIconFitsEverySectorOfEveryPresetsRing() {
        Sector s = RadialButtonLayout.sectors(MODE_GROUPS, GAP).get(0);
        for (WheelStyle.Preset preset : WheelStyle.Preset.values()) {
            double arc = (s.end() - s.begin()) * (preset.ring.inner() + preset.ring.outer()) / 2;
            assertTrue(arc >= 16 + 2, preset + " arc " + arc);
            assertTrue(preset.ring.outer() <= 88, preset + " leaves room for 5 side button columns on the default window");
        }
    }

    @Test
    void theRingShrinksOnlyOnScreensTooSmallForIt() {
        // 1920x1080 at GUI scale 4, 3 and 2: full size
        for (double[] size : new double[][]{{480, 270}, {640, 360}, {960, 540}}) {
            assertEquals(1, RadialButtonLayout.ringScale(size[0], size[1], 88), size[0] + "x" + size[1]);
        }
        // 240 high (default window, smallest GUI): the ring ends above the hotbar and the health bar
        assertEquals((120 - RadialButtonLayout.HOTBAR_RESERVE) / 88, RadialButtonLayout.ringScale(427, 240, 88), 1e-9);
        assertEquals(1, RadialButtonLayout.ringScale(427, 240, 76));
        assertEquals((140 / 2.0 - RadialButtonLayout.MARGIN) / 88, RadialButtonLayout.ringScale(140, 400, 88), 1e-9);
        assertEquals(0.6, RadialButtonLayout.ringScale(320, 180, 88));
    }

    @Test
    void aStyleTakesThePresetsPartsUnlessAPartHasItsOwnChoice() {
        for (WheelStyle.Preset preset : WheelStyle.Preset.values()) {
            String p = WheelStyle.FROM_PRESET;
            WheelStyle style = WheelStyle.of(WheelStyle.id(preset), p, p, p, p, p);
            assertEquals(new WheelStyle(preset, preset.background, preset.shape, preset.icons, preset.labels, preset.highlight), style);
        }
        WheelStyle mixed = WheelStyle.of("classic", "glass", "preset", "flat", "nonsense", "pop");
        assertEquals(new WheelStyle(WheelStyle.Preset.CLASSIC, WheelStyle.Background.GLASS, WheelStyle.Shape.SEGMENTS, WheelStyle.Icons.FLAT,
                WheelStyle.Labels.OUTSIDE, WheelStyle.Highlight.POP), mixed);
        assertEquals(Arrays.asList("preset", "glow", "fill", "ring", "pop", "underline"), WheelStyle.choices(WheelStyle.Highlight.class, true));
        assertEquals(Arrays.asList("modern", "modern_flat", "modern_soft", "modern_compact", "classic", "minimal", "glass", "high_contrast"),
                WheelStyle.choices(WheelStyle.Preset.class, false));
    }
}
