package sophisticated.building.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * A randomizer bag whose slots have weights (the diamond and omega bag): a slot with weight 3 is picked three times as
 * often as one with weight 1.
 */
public abstract class WeightedRandomizerBagItem extends AbstractRandomizerBagItem {
    protected WeightedRandomizerBagItem(Item.Properties properties) {
        super(properties);
    }

    private static final String WEIGHTS_TAG = "SlotWeights";
    private static final int DEFAULT_WEIGHT = 1;
    private static final int MIN_WEIGHT = 1;
    private static final int MAX_WEIGHT = 90; // Max 90% weight

    /**
     * Get the weight for a specific slot (1-90, default 1)
     */
    public int getSlotWeight(ItemStack bag, int slotIndex) {
        if (slotIndex < 0 || slotIndex >= getInventorySize()) return DEFAULT_WEIGHT;
        
        CustomData customData = bag.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        if (customData.isEmpty()) return DEFAULT_WEIGHT;
        
        var tag = customData.copyTag();
        if (!tag.contains(WEIGHTS_TAG)) return DEFAULT_WEIGHT;
        
        var weightsArray = tag.getIntArray(WEIGHTS_TAG).orElse(new int[0]);
        if (weightsArray.length <= slotIndex) return DEFAULT_WEIGHT;
        
        return Math.max(MIN_WEIGHT, Math.min(MAX_WEIGHT, weightsArray[slotIndex]));
    }

    /**
     * Set the weight for a specific slot
     */
    public void setSlotWeight(ItemStack bag, int slotIndex, int weight) {
        if (slotIndex < 0 || slotIndex >= getInventorySize()) return;
        weight = Math.max(MIN_WEIGHT, Math.min(MAX_WEIGHT, weight));
        
        CustomData customData = bag.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        var tag = customData.copyTag();
        
        int[] weights;
        if (tag.contains(WEIGHTS_TAG)) {
            weights = tag.getIntArray(WEIGHTS_TAG).orElse(new int[0]);
            if (weights.length < getInventorySize()) {
                // Expand array
                int[] newWeights = new int[getInventorySize()];
                System.arraycopy(weights, 0, newWeights, 0, weights.length);
                for (int i = weights.length; i < getInventorySize(); i++) {
                    newWeights[i] = DEFAULT_WEIGHT;
                }
                weights = newWeights;
            }
        } else {
            // Create new array
            weights = new int[getInventorySize()];
            for (int i = 0; i < getInventorySize(); i++) {
                weights[i] = DEFAULT_WEIGHT;
            }
        }
        
        weights[slotIndex] = weight;
        tag.putIntArray(WEIGHTS_TAG, weights);
        bag.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    /**
     * Get all slot weights as an array
     */
    public int[] getAllWeights(ItemStack bag) {
        int[] weights = new int[getInventorySize()];
        for (int i = 0; i < getInventorySize(); i++) {
            weights[i] = getSlotWeight(bag, i);
        }
        return weights;
    }

    public static int getMinWeight() {
        return MIN_WEIGHT;
    }

    public static int getMaxWeight() {
        return MAX_WEIGHT;
    }

    public static int getDefaultWeight() {
        return DEFAULT_WEIGHT;
    }

}
