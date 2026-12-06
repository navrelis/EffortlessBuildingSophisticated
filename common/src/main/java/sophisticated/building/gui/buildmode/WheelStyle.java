package sophisticated.building.gui.buildmode;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The look of the build mode wheel ({@link RadialMenu}): five parts the player picks in the client config, and presets
 * that set all of them. A part set to {@link #FROM_PRESET} takes the preset's choice. Pure data, no Minecraft classes.
 *
 * @param preset the preset; its {@link Palette} always applies
 */
public record WheelStyle(Preset preset, Background background, Shape shape, Icons icons, Labels labels, Highlight highlight) {

    /** Config value of a part that follows the preset. */
    public static final String FROM_PRESET = "preset";

    /** What is drawn behind the wheel. */
    public enum Background {NONE, DIM, GLASS, SOLID, VANILLA}

    /** Shape of a mode's button. Side buttons use the same shape (a soft square with {@link #SEGMENTS}). */
    public enum Shape {SEGMENTS, CIRCLES, ROUNDED, HEXAGONS, MINIMAL}

    /** How the mode icons are drawn; all but {@link #CLASSIC} use the wheel's own glyphs. */
    public enum Icons {FLAT, OUTLINED, FILLED, MONOCHROME, CLASSIC}

    /** Where the hovered mode's name is shown. */
    public enum Labels {CENTER, OUTSIDE, TOOLTIP, NONE}

    /** How the hovered mode or button is marked. */
    public enum Highlight {GLOW, FILL, RING, POP, UNDERLINE}

    /**
     * Colours of a preset. {@code base} and {@code side} are ARGB, the others RGB.
     *
     * @param base     fill of a mode's button
     * @param side     fill of a side button
     * @param accent   highlight colour
     * @param selected marks the active mode and active options
     * @param text     hovered mode name
     * @param dimText  active mode name while nothing is hovered
     * @param icon     main colour of the wheel glyphs
     * @param outline  outline of {@link Icons#OUTLINED} glyphs
     */
    public record Palette(int base, int side, int accent, int selected, int text, int dimText, int icon, int outline) {
    }

    /**
     * Geometry and category marking of a preset's ring (GUI pixels at full size).
     *
     * @param inner          inner radius of the ring
     * @param outer          outer radius of the ring
     * @param categoryArc    draw the thin category coloured arc inside the ring
     * @param categoryTint   how much of the category colour is mixed into a mode's button (0-1)
     * @param categoryAccent highlight a mode in its category colour instead of the accent colour
     * @param track          draw a faint ring behind mode buttons that are not segments
     * @param hub            draw a disc behind the mode name in the middle
     */
    public record Ring(double inner, double outer, boolean categoryArc, float categoryTint, boolean categoryAccent, boolean track, boolean hub) {
    }

    private static final Ring STANDARD_RING = new Ring(48, 88, true, 0, false, false, true);

    public enum Preset {
        MODERN(Background.DIM, Shape.SEGMENTS, Icons.FLAT, Labels.CENTER, Highlight.GLOW, STANDARD_RING,
                new Palette(0xB4141A24, 0x9C1E2634, 0xBFE6FF, 0x2F86E0, 0xFFFFFF, 0xAEB6C2, 0xF2F5FA, 0x0B0E14)),
        // Flat: one grey band, no arc and no hub; the icon shades alone show the category
        MODERN_FLAT(Background.DIM, Shape.SEGMENTS, Icons.FLAT, Labels.CENTER, Highlight.FILL,
                new Ring(50, 88, false, 0, false, false, false),
                new Palette(0xC41F2125, 0xB01F2125, 0x3D8BFF, 0x8E98A6, 0xFFFFFF, 0xB8BCC4, 0xFFFFFF, 0x0B0E14)),
        // Soft: rounded buttons on a faint track around a large hub
        MODERN_SOFT(Background.DIM, Shape.ROUNDED, Icons.FLAT, Labels.CENTER, Highlight.GLOW,
                new Ring(58, 88, true, 0, false, true, true),
                new Palette(0xB8232A3A, 0xA8232A3A, 0x9FDCFF, 0x3F8FE8, 0xFFFFFF, 0xB4BCCB, 0xF2F5FA, 0x0B0E14)),
        // Compact: a smaller ring whose segments carry their category colour
        MODERN_COMPACT(Background.DIM, Shape.SEGMENTS, Icons.MONOCHROME, Labels.CENTER, Highlight.UNDERLINE,
                new Ring(44, 76, false, 0.3f, true, false, true),
                new Palette(0xC0161A22, 0xA01E2634, 0xFFFFFF, 0xFFFFFF, 0xFFFFFF, 0xAEB6C2, 0xFFFFFF, 0x0B0E14)),
        CLASSIC(Background.DIM, Shape.SEGMENTS, Icons.CLASSIC, Labels.OUTSIDE, Highlight.FILL, STANDARD_RING,
                new Palette(0x80000000, 0x80808080, 0x99CCFF, 0x0080FF, 0xFFFFFF, 0xCCCCCC, 0xFFFFFF, 0x000000)),
        MINIMAL(Background.NONE, Shape.MINIMAL, Icons.OUTLINED, Labels.CENTER, Highlight.UNDERLINE, STANDARD_RING,
                new Palette(0x66000000, 0x66000000, 0xFFFFFF, 0xFFFFFF, 0xFFFFFF, 0xC0C0C0, 0xFFFFFF, 0x000000)),
        GLASS(Background.GLASS, Shape.CIRCLES, Icons.OUTLINED, Labels.CENTER, Highlight.RING, STANDARD_RING,
                new Palette(0x48FFFFFF, 0x40FFFFFF, 0xFFFFFF, 0x9FD8FF, 0xFFFFFF, 0xDDE6F0, 0xFFFFFF, 0x1A2230)),
        HIGH_CONTRAST(Background.SOLID, Shape.ROUNDED, Icons.MONOCHROME, Labels.CENTER, Highlight.RING, STANDARD_RING,
                new Palette(0xFF000000, 0xFF000000, 0xFFE000, 0x00E5FF, 0xFFFFFF, 0xFFFFFF, 0xFFFFFF, 0x000000));

        public final Background background;
        public final Shape shape;
        public final Icons icons;
        public final Labels labels;
        public final Highlight highlight;
        public final Ring ring;
        public final Palette palette;

        Preset(Background background, Shape shape, Icons icons, Labels labels, Highlight highlight, Ring ring, Palette palette) {
            this.background = background;
            this.shape = shape;
            this.icons = icons;
            this.labels = labels;
            this.highlight = highlight;
            this.ring = ring;
            this.palette = palette;
        }
    }

    public Palette palette() {
        return preset.palette;
    }

    public Ring ring() {
        return preset.ring;
    }

    /** Config id of a choice (lower case enum name). */
    public static String id(Enum<?> choice) {
        return choice.name().toLowerCase(Locale.ROOT);
    }

    /** Config choices of a part: {@link #FROM_PRESET} first when {@code withPreset}, then every constant's id. */
    public static <E extends Enum<E>> List<String> choices(Class<E> type, boolean withPreset) {
        List<String> choices = new ArrayList<>();
        if (withPreset) choices.add(FROM_PRESET);
        for (E choice : type.getEnumConstants()) choices.add(id(choice));
        return choices;
    }

    /** The constant with this id, or {@code fallback} for {@link #FROM_PRESET} and unknown values. */
    public static <E extends Enum<E>> E parse(Class<E> type, String value, E fallback) {
        for (E choice : type.getEnumConstants()) {
            if (id(choice).equals(value)) return choice;
        }
        return fallback;
    }

    /** The style for these config values: the preset's parts, each replaced by the part's own choice if it has one. */
    public static WheelStyle of(String preset, String background, String shape, String icons, String labels, String highlight) {
        Preset p = parse(Preset.class, preset, Preset.MODERN);
        return new WheelStyle(p,
                parse(Background.class, background, p.background),
                parse(Shape.class, shape, p.shape),
                parse(Icons.class, icons, p.icons),
                parse(Labels.class, labels, p.labels),
                parse(Highlight.class, highlight, p.highlight));
    }
}
