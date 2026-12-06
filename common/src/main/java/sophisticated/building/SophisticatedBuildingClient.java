package sophisticated.building;

import sophisticated.building.buildmode.BuildModes;
import sophisticated.building.buildmodifier.BuildModifiers;
import sophisticated.building.render.BlockPreviews;
import sophisticated.building.systems.BuildSettings;
import sophisticated.building.systems.BuilderChain;
import sophisticated.building.systems.BuilderFilter;
import sophisticated.building.systems.ItemUsageTracker;

public class SophisticatedBuildingClient {

    //Typed as Player so shared classes calling it (build modes, modifiers) never make a dedicated server load LocalPlayer
    public static net.minecraft.world.entity.player.Player clientPlayer() {
        return net.minecraft.client.Minecraft.getInstance().player;
    }

    public static final BuilderChain BUILDER_CHAIN = new BuilderChain();
    public static final BuildModes BUILD_MODES = new BuildModes();
    public static final BuildModifiers BUILD_MODIFIERS = new BuildModifiers();
    public static final BuildSettings BUILD_SETTINGS = new BuildSettings();
    public static final BlockPreviews BLOCK_PREVIEWS = new BlockPreviews();
    public static final BuilderFilter BUILDER_FILTER = new BuilderFilter();
    public static final ItemUsageTracker ITEM_USAGE_TRACKER = new ItemUsageTracker();
}
