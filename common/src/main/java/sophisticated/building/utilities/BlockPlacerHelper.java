package sophisticated.building.utilities;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import sophisticated.building.create.foundation.utility.BlockHelper;
import sophisticated.building.inventory.ItemHandlerHelper;
import sophisticated.building.platform.Services;
import sophisticated.building.systems.BalancedBreaking;

import javax.annotation.Nullable;
import java.util.List;

//Server only
public class BlockPlacerHelper {

    public static boolean breakBlock(Player player, BlockEntry blockEntry) {
        return breakBlock(player, blockEntry, null);
    }

    /**
     * @param candidates survival tool candidates (see {@link BreakToolHelper#collectCandidates}),
     *                    or {@code null} for creative behaviour (always breaks with the empty hand).
     */
    public static boolean breakBlock(Player player, BlockEntry blockEntry, @Nullable List<BreakToolHelper.ToolSlot> candidates) {
        return breakBlock(player, blockEntry, candidates, false);
    }

    /**
     * @param balanced part of a balanced operation ({@link BalancedBreaking}): the block costs the tool the durability
     *                 multiplier in uses (the vanilla {@code mineBlock} use plus the rest through the vanilla damage
     *                 API, so Unbreaking and tool breaking behave like vanilla) and the balanced exhaustion, scaled by
     *                 the block's hardness and the tool ({@link BreakToolHelper#balanceHungerFactor}).
     */
    public static boolean breakBlock(Player player, BlockEntry blockEntry, @Nullable List<BreakToolHelper.ToolSlot> candidates, boolean balanced) {
        if (candidates == null || player.isCreative()) {
            // In Creative mode, use empty hand (no tool needed)
            ItemStack usedTool = ItemStack.EMPTY;

            return BlockHelper.destroyBlockAs(player.level, blockEntry.blockPos, player, usedTool, 0f, stack -> {
                if (!player.isCreative()) {
                    ItemHandlerHelper.giveItemToPlayer(player, stack);
                }
            });
        }

        Level level = player.level;
        BlockState state = level.getBlockState(blockEntry.blockPos);
        int usesNeeded = BalancedBreaking.usesPerBlock(balanced);
        BreakToolHelper.ToolSlot selectedSlot = BreakToolHelper.selectTool(player, level, blockEntry.blockPos, state, candidates, usesNeeded);
        if (BreakToolHelper.isImpossible(selectedSlot)) {
            return false;
        }

        ItemStack tool = selectedSlot == null ? ItemStack.EMPTY : selectedSlot.get().copy();
        //Balanced hunger scales with the block's hardness and the tool, read before the block is gone
        double hungerFactor = balanced ? BreakToolHelper.balanceHungerFactor(level, blockEntry.blockPos, state, tool) : 1.0;

        boolean brokeBlock = BlockHelper.destroyBlockAs(level, blockEntry.blockPos, player, tool, 0f,
                stack -> ItemHandlerHelper.giveItemToPlayer(player, stack));

        if (brokeBlock) {
            if (selectedSlot != null) {
                //mineBlock took the first use (if the tool did not break); the rest like vanilla mining damage
                int charged = BalancedBreaking.usesToCharge(player, balanced);
                if (charged > 1 && !tool.isEmpty() && tool.isDamageableItem()) {
                    tool.hurtAndBreak(charged - 1, player, p -> p.broadcastBreakEvent(EquipmentSlot.MAINHAND));
                }
                selectedSlot.set(tool);
            }
            player.causeFoodExhaustion((float) (BalancedBreaking.exhaustionPerBlock(balanced) * hungerFactor));
        }

        return brokeBlock;
    }

    public static boolean placeBlock(Player player, BlockEntry blockEntry) {
        return placeBlock(player, blockEntry, ItemStack.EMPTY);
    }

    //ForgeHooks::onPlaceItemIntoWorld, removed itemstack usage (consumption is up to the caller)
    //The template's data components are applied to the placed block; an empty template means a plain stack.
    public static boolean placeBlock(Player player, BlockEntry blockEntry, ItemStack template) {

        Level level = player.level;
        ItemStack itemStack;
        if (!template.isEmpty()) {
            itemStack = template.copy();
            itemStack.setCount(1);
        } else {
            //Undo re-placements have no item
            Item item = blockEntry.item != null ? blockEntry.item : blockEntry.newBlockState.getBlock().asItem();
            itemStack = new ItemStack(item);
        }

        // The loader fires its block place events around the placement (Forge/NeoForge revert a cancelled placement).
        // Placed = the block was set (not refused, not the same state already) and no place event cancelled it.
        boolean[] placed = {false};
        boolean allowed = Services.BLOCK_EVENTS.placeBlock(player, level, blockEntry.blockPos,
                () -> placed[0] = BlockHelper.placeSchematicBlock(level, blockEntry.newBlockState, blockEntry.blockPos, itemStack, null, player));
        if (!allowed || !placed[0]) return false;
        //After the place events: the neighbours are not part of the placement
        ConnectingBlocks.updateNeighbours(level, blockEntry.blockPos);
        return true;
    }
}
