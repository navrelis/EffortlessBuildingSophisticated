package sophisticated.building;

import sophisticated.building.config.ConfigType;
import sophisticated.building.config.ConfigValue;
import sophisticated.building.config.IConfigBuilder;
import sophisticated.building.config.NumberConfigValue;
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
}
