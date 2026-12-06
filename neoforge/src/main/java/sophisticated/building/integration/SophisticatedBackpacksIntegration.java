package sophisticated.building.integration;

import net.minecraft.world.item.Item;
import sophisticated.building.item.upgrade.BuildingUpgradeItem;

public class SophisticatedBackpacksIntegration {

    private SophisticatedBackpacksIntegration() {
    }

    public static Item createBuildingUpgrade(Item.Properties properties, int tier, int maxBlocks) {
        return new BuildingUpgradeItem(properties, tier, maxBlocks);
    }
}
