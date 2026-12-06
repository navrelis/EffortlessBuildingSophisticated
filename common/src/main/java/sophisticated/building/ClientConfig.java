package sophisticated.building;

import sophisticated.building.config.ChoiceConfigValue;
import sophisticated.building.config.ConfigType;
import sophisticated.building.config.ConfigValue;
import sophisticated.building.config.IConfigBuilder;
import sophisticated.building.config.NumberConfigValue;
import sophisticated.building.gui.buildmode.WheelStyle;
import sophisticated.building.platform.Services;

/**
 * Client-side configuration for Effortless Building Expanded.
 * These settings affect only the visual appearance and client-side behavior, except {@link Gameplay}, which applies to
 * the worlds this client hosts (singleplayer, LAN).
 */
public class ClientConfig {
    private static final IConfigBuilder builder = Services.CONFIG.createBuilder(ConfigType.CLIENT);
    public static final Visuals visuals = new Visuals(builder);
    public static final Performance performance = new Performance(builder);
    public static final Gameplay gameplay = new Gameplay(builder);
    public static final Wheel wheel = new Wheel(builder);
    // The loader's spec object (Fabric ConfigSpec, NeoForge ModConfigSpec), registered by the loader project.
    public static final Object spec = builder.build();

    /** Writes the current client values (changed through {@link ConfigValue#set}) to the loader's config file. */
    public static void save() {
        Services.CONFIG.save(spec);
    }

    public static class Visuals {
        public final ConfigValue<Boolean> showBlockPreviews;
        public final ConfigValue<Boolean> onlyShowBlockPreviewsWhenBuilding;
        public final ConfigValue<Boolean> showMiniBlockPreview;
        public final NumberConfigValue<Integer> maxBlockPreviews;
        public final NumberConfigValue<Integer> appearAnimationLength;
        public final NumberConfigValue<Integer> breakAnimationLength;
        public final NumberConfigValue<Double> previewScale;

        public Visuals(IConfigBuilder builder) {
            builder.push("Visuals");

            showBlockPreviews = builder
                    .comment("Show previews of the blocks while placing them.",
                            "Disable for better performance on low-end systems.")
                    .define("showBlockPreviews", true);

            onlyShowBlockPreviewsWhenBuilding = builder
                    .comment("Show block previews only when actively using a build mode.",
                            "Reduces visual clutter when not building.")
                    .define("onlyShowBlockPreviewsWhenBuilding", true);

            showMiniBlockPreview = builder
                    .comment("Show a small transparent block inside each preview to highlight block rotation.",
                            "Disable if you prefer the classic outline-only preview or want to reduce on-screen effects.")
                    .define("showMiniBlockPreview", true);

            maxBlockPreviews = builder
                    .comment("Don't show individual block previews when placing more than this many blocks.",
                            "The outline will always be rendered regardless of this setting.",
                            "Lower values improve performance for large builds.")
                    .defineInRange("maxBlockPreviews", 4096, 0, 100000);

            appearAnimationLength = builder
                    .comment("How long it takes for a block to appear when placed in ticks.",
                            "Set to 0 to disable animation for better performance.",
                            "20 ticks = 1 second")
                    .defineInRange("appearAnimationLength", 5, 0, 100);

            breakAnimationLength = builder
                    .comment("How long the break animation is in ticks.",
                            "Set to 0 to disable animation for better performance.",
                            "20 ticks = 1 second")
                    .defineInRange("breakAnimationLength", 10, 0, 100);

            previewScale = builder
                    .comment("The scale of the ghost block previews.",
                            "1.0 is full size, 0.5 is half size, etc.",
                            "Smaller values reduce visual clutter.")
                    .defineInRange("previewScale", 0.25, 0.05, 1.0);

            builder.pop();
        }
    }

    public static class Performance {
        public final NumberConfigValue<Integer> previewRenderDistance;
        public final ConfigValue<Boolean> enableUpdateThrottling;
        public final NumberConfigValue<Integer> maxMiniBlockPreviews;

        public Performance(IConfigBuilder builder) {
            builder.comment("Performance settings for Effortless Building Expanded.",
                           "Adjust these if experiencing lag or frame drops.")
                   .push("Performance");

            previewRenderDistance = builder
                    .comment("Maximum distance in blocks to render block previews.",
                            "Blocks beyond this distance won't show individual previews.",
                            "Lower values improve performance for large builds.")
                    .defineInRange("previewRenderDistance", 64, 16, 256);

            enableUpdateThrottling = builder
                    .comment("Enable update throttling to reduce CPU usage when idle.",
                            "When enabled, calculations are skipped if the player hasn't moved.",
                            "Disable if experiencing issues with preview updates.")
                    .define("enableUpdateThrottling", true);

            maxMiniBlockPreviews = builder
                    .comment("Maximum number of mini block previews to render.",
                            "Mini previews show block rotation inside the ghost outline.",
                            "Set to 0 to always show mini previews regardless of count (no limit).")
                    .defineInRange("maxMiniBlockPreviews", 4096, 0, 100000);

            builder.pop();
        }
    }

    public static class Gameplay {
        public final ConfigValue<Boolean> balancedBreaking;

        public Gameplay(IConfigBuilder builder) {
            builder.comment("Gameplay settings for the worlds this client hosts (singleplayer and LAN worlds).")
                   .push("Gameplay");

            balancedBreaking = builder
                    .comment("Use balanced survival breaking in singleplayer (and on a LAN world you host): build-mode mass breaking",
                            "and survival replace take time while they run and cost more tool durability and hunger, growing with the mined blocks,",
                            "tuned in the server config (section BalancedBreaking2). In those worlds this setting alone decides (the server config's",
                            "switch is ignored); on a dedicated server only the server's config decides.")
                    .define("balancedBreakingEnabled", true);

            builder.pop();
        }
    }

    /** Look of the build mode wheel, see {@link WheelStyle}. */
    public static class Wheel {
        public final ChoiceConfigValue preset;
        public final ChoiceConfigValue background;
        public final ChoiceConfigValue shape;
        public final ChoiceConfigValue icons;
        public final ChoiceConfigValue labels;
        public final ChoiceConfigValue highlight;
        public final ChoiceConfigValue buttonIcons;
        public final ChoiceConfigValue modeIcons;

        public Wheel(IConfigBuilder builder) {
            builder.comment("Look of the build mode wheel (the radial menu).",
                            "The preset sets every part; a part set to anything but \"preset\" overrides it.")
                   .push("Wheel");

            preset = builder
                    .comment("Theme of the wheel: colours and the default of every part below.")
                    .defineChoice("preset", WheelStyle.id(WheelStyle.Preset.MODERN), WheelStyle.choices(WheelStyle.Preset.class, false));

            background = builder
                    .comment("What is drawn behind the wheel: nothing, a dark gradient, the blurred world, a solid colour or the vanilla menu background.")
                    .defineChoice("background", WheelStyle.FROM_PRESET, WheelStyle.choices(WheelStyle.Background.class, true));

            shape = builder
                    .comment("Shape of the mode buttons: ring segments, circles, rounded squares, hexagons or no shape at all.")
                    .defineChoice("shape", WheelStyle.FROM_PRESET, WheelStyle.choices(WheelStyle.Shape.class, true));

            icons = builder
                    .comment("Style of the mode icons: flat with a category coloured shade, outlined, on a category coloured disc,",
                            "one colour, or the classic shaded icons.")
                    .defineChoice("icons", WheelStyle.FROM_PRESET, WheelStyle.choices(WheelStyle.Icons.class, true));

            labels = builder
                    .comment("Where the hovered mode's name is shown: in the middle of the wheel, outside the ring, as a tooltip or not at all.")
                    .defineChoice("labels", WheelStyle.FROM_PRESET, WheelStyle.choices(WheelStyle.Labels.class, true));

            highlight = builder
                    .comment("How the hovered mode or button is marked: glow, fill, outline ring, pop out or underline.")
                    .defineChoice("highlight", WheelStyle.FROM_PRESET, WheelStyle.choices(WheelStyle.Highlight.class, true));

            buttonIcons = builder
                    .comment("Art of the side and option buttons and of the modifier screen's buttons, to compare the candidates:",
                            "a = shaded faces with an ink outline, b = soft gradient, c = flat with a drop shadow, d = pixel bevel.")
                    .defineChoice("buttonIcons", "a", java.util.Arrays.asList("a", "b", "c", "d"));

            modeIcons = builder
                    .comment("Art of the mode icons in the wheel while icons = flat, to compare the candidates: glyphs = the flat two-tone glyphs,",
                            "shaded with an ink outline: a = all in the category colour, b = white front and coloured top,",
                            "c = steel with a coloured lit face, d = white top and coloured body.")
                    .defineChoice("modeIcons", "a", java.util.Arrays.asList("glyphs", "a", "b", "c", "d"));

            builder.pop();
        }

        /** The style these values give. */
        public WheelStyle style() {
            return WheelStyle.of(preset.get(), background.get(), shape.get(), icons.get(), labels.get(), highlight.get());
        }
    }
}
