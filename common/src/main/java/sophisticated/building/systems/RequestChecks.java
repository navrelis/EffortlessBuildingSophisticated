package sophisticated.building.systems;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CommandBlock;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.StructureBlock;
import net.minecraft.world.level.block.state.BlockState;
import sophisticated.building.inventory.IItemHandler;
import sophisticated.building.item.AbstractRandomizerBagItem;
import sophisticated.building.utilities.BlockEntry;
import sophisticated.building.utilities.BlockSet;
import sophisticated.building.utilities.BlockUtilities;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;

/**
 * What the server checks about the blocks of a place request, since a modified client chooses the block states and
 * items itself: every state must belong to the item it is charged to, that item must be in the player's hands (or in the
 * randomizer bag held), and blocks only operators can place stay with operators in creative.
 */
public final class RequestChecks {

    public static final String BLOCK_MISMATCH = "effortlessbuildingexpanded.message.request_block_mismatch";
    public static final String BLOCK_NOT_HELD = "effortlessbuildingexpanded.message.request_block_not_held";
    public static final String BLOCK_OPERATOR_ONLY = "effortlessbuildingexpanded.message.request_operator_block";

    private RequestChecks() {
    }

    //asItem: wall torches, wall signs, banners, heads and coral fans are placed by the item of their standing block; fluids and fire have no item (AIR)
    /** The translation key of why the place request is refused, or null when every block passes. */
    @Nullable
    public static String rejectPlacement(Player player, BlockSet blocks) {
        Set<Item> held = null;
        boolean operator = isCreativeOperator(player);
        for (BlockEntry entry : blocks) {
            if (blocks.isSkipped(entry)) continue;
            BlockState state = entry.newBlockState;
            if (BlockUtilities.isNullOrAir(state) || !(entry.item instanceof BlockItem blockItem)
                    || state.getBlock().asItem() != blockItem) {
                return BLOCK_MISMATCH;
            }
            if (!operator && isOperatorBlock(state.getBlock())) return BLOCK_OPERATOR_ONLY;
            if (held == null) held = heldBlockItems(player);
            if (!held.contains(entry.item)) return BLOCK_NOT_HELD;
        }
        return null;
    }

    private static boolean isCreativeOperator(Player player) {
        return player.isCreative() && player instanceof ServerPlayer serverPlayer && serverPlayer.permissions().hasPermission(new net.minecraft.server.permissions.Permission.HasCommandLevel(net.minecraft.server.permissions.PermissionLevel.GAMEMASTERS));
    }

    /** Blocks that vanilla only lets operators (game master blocks) or nobody place; the list differs per Minecraft version. */
    public static boolean isOperatorBlock(Block block) {
        return block instanceof CommandBlock || block instanceof StructureBlock || block instanceof JigsawBlock
                || block == Blocks.SPAWNER || block == Blocks.BARRIER || block == Blocks.LIGHT || block == Blocks.STRUCTURE_VOID
                || block == Blocks.BEDROCK || block == Blocks.REINFORCED_DEEPSLATE || block == Blocks.END_PORTAL_FRAME
                || block == Blocks.TRIAL_SPAWNER || block == Blocks.VAULT;
    }

    //The block items of both hands, and the templates of a randomizer bag in either hand
    private static Set<Item> heldBlockItems(Player player) {
        Set<Item> items = new HashSet<>();
        for (ItemStack stack : new ItemStack[]{player.getMainHandItem(), player.getOffhandItem()}) {
            if (stack.getItem() instanceof BlockItem) {
                items.add(stack.getItem());
            } else if (stack.getItem() instanceof AbstractRandomizerBagItem bag) {
                IItemHandler inventory = bag.getBagInventory(stack);
                for (int i = 0; inventory != null && i < inventory.getSlots(); i++) {
                    ItemStack template = inventory.getStackInSlot(i);
                    if (template.getItem() instanceof BlockItem) items.add(template.getItem());
                }
            }
        }
        return items;
    }
}
