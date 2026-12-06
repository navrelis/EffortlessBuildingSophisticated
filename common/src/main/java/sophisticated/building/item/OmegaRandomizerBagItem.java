package sophisticated.building.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import sophisticated.building.gui.OmegaRandomizerBagContainer;

import javax.annotation.Nullable;

public class OmegaRandomizerBagItem extends WeightedRandomizerBagItem {
    public static final int INV_SIZE = 54; // Double chest size

    public OmegaRandomizerBagItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public int getInventorySize() {
        return 54;
    }

    @Override
    public MenuProvider getContainerProvider(ItemStack bag) {
        return new ContainerProvider(bag);
    }

    public static class ContainerProvider implements MenuProvider {

        private final ItemStack bag;

        public ContainerProvider(ItemStack bag) {
            this.bag = bag;
        }

        @Override
        public Component getDisplayName() {
            // The bag's name: the item name, or the name the player gave it in an anvil
            return bag.getHoverName();
        }

        @Nullable
        @Override
        public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
            return new OmegaRandomizerBagContainer(containerId, playerInventory, ((AbstractRandomizerBagItem)bag.getItem()).getBagInventory(bag));
        }
    }
}
