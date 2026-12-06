package sophisticated.building.systems;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.ServerConfig;
import sophisticated.building.utilities.BlockSet;
import sophisticated.building.utilities.FixedStack;
import sophisticated.building.utilities.InventoryHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

//Server only
public class UndoRedo {

	public final Map<UUID, FixedStack<BlockSet>> undoStacks = new HashMap<>();
	public final Map<UUID, FixedStack<BlockSet>> redoStacks = new HashMap<>();

	public boolean isAllowedToUndo(Player player) {
		return true;
	}

	//Bytes of block entity data left for the running operation (see BlockEntityBudget); reset per build/undo (server thread only)
	private static BlockEntityBudget budget = new BlockEntityBudget();

	public static void startOperation() {
		budget = new BlockEntityBudget();
	}

	//True while a redo runs: its blocks go back on the undo stack without clearing the rest of the redo stack
	private boolean redoing;

	//Creative only: in survival breaking drops the contents, so restoring them on undo would duplicate items.
	@javax.annotation.Nullable
	public static CompoundTag captureBlockEntity(Player player, BlockPos pos) {
		if (!player.isCreative()) return null;
		var level = player.level;
		BlockEntity be = level.getBlockEntity(pos);
		if (be == null) return null;
		CompoundTag tag = be.saveWithFullMetadata();
		//Over the per-block limit or the operation budget: no data is kept, undo restores the empty block
		return budget.tryTake(sizeInBytes(tag)) ? tag : null;
	}

	//Minecraft 1.18 has no CompoundTag#sizeInBytes: the length of the tag written out
	private static int sizeInBytes(CompoundTag tag) {
		var counter = new java.io.OutputStream() {
			int size;

			@Override
			public void write(int b) {
				size++;
			}
		};
		try {
			net.minecraft.nbt.NbtIo.write(tag, new java.io.DataOutputStream(counter));
		} catch (java.io.IOException e) {
			return Integer.MAX_VALUE;
		}
		return counter.size;
	}

	public static void restoreBlockEntity(Player player, BlockPos pos, @javax.annotation.Nullable CompoundTag tag) {
		if (tag == null || !player.isCreative()) return;
		var level = player.level;
		BlockEntity be = level.getBlockEntity(pos);
		if (be == null) return;
		//Only data of the same block entity type (the block may have been replaced by something else meanwhile)
		if (!BlockEntityType.getKey(be.getType()).toString().equals(tag.getString("id"))) return;
		be.load(tag);
		be.setChanged();
		var state = level.getBlockState(pos);
		level.sendBlockUpdated(pos, state, state, 3);
	}

	public void addUndo(Player player, BlockSet blockSet) {
		if (blockSet.isEmpty() || !isAllowedToUndo(player)) return;

		//A new build starts a new history branch: what was undone before can no longer be redone
		if (!redoing) {
			var redoStack = redoStacks.get(player.getUUID());
			if (redoStack != null) redoStack.clear();
		}

		//If no stack exists, make one
		if (!undoStacks.containsKey(player.getUUID())) {
			undoStacks.put(player.getUUID(), new FixedStack<>(new BlockSet[ServerConfig.memory.undoStackSize.get()]));
		}

		undoStacks.get(player.getUUID()).push(blockSet);
	}

	public void addRedo(Player player, BlockSet blockSet) {
		if (blockSet.isEmpty() || !isAllowedToUndo(player)) return;

		//If no stack exists, make one
		if (!redoStacks.containsKey(player.getUUID())) {
			redoStacks.put(player.getUUID(), new FixedStack<>(new BlockSet[ServerConfig.memory.undoStackSize.get()]));
		}

		redoStacks.get(player.getUUID()).push(blockSet);
	}

	public boolean undo(Player player) {
		if (!isAllowedToUndo(player)) {
			SophisticatedBuilding.message(player, false, "effortlessbuildingexpanded.message.not_allowed_to_undo");
			return false;
		}

		//A running break job stops first; its broken blocks become the undo entry the next undo restores
		if (SophisticatedBuilding.SERVER_BLOCK_PLACER.progressiveBreak().cancel(player)) return true;

		if (!undoStacks.containsKey(player.getUUID())) return false;

		FixedStack<BlockSet> undoStack = undoStacks.get(player.getUUID());
		if (undoStack.isEmpty()) return false;

		BlockSet blockSet = undoStack.pop();
		BlockSet notUndone = SophisticatedBuilding.SERVER_BLOCK_PLACER.undoBlockSet(player, blockSet);
		//Entries that could not be undone (missing items, unminable block...) stay available: the next
		//undo retries them first, same as the set they came from.
		if (!notUndone.isEmpty()) {
			undoStack.push(notUndone);
		}

		return true;
	}

	public boolean redo(Player player) {
		if (!isAllowedToUndo(player)) {
			SophisticatedBuilding.message(player, false, "effortlessbuildingexpanded.message.not_allowed_to_undo");
			return false;
		}

		if (!redoStacks.containsKey(player.getUUID())) return false;

		FixedStack<BlockSet> redoStack = redoStacks.get(player.getUUID());
		if (redoStack.isEmpty()) return false;

		BlockSet blockSet = redoStack.pop();
		redoing = true;
		BlockSet notRedone;
		try {
			notRedone = SophisticatedBuilding.SERVER_BLOCK_PLACER.redoBlockSet(player, blockSet);
		} finally {
			redoing = false;
		}
		//Symmetric to undo: entries that could not be redone stay available for the next redo.
		if (!notRedone.isEmpty()) {
			redoStack.push(notRedone);
		}

		return true;
	}

	public void clear(Player player) {
		if (undoStacks.containsKey(player.getUUID())) {
			undoStacks.get(player.getUUID()).clear();
		}
		if (redoStacks.containsKey(player.getUUID())) {
			redoStacks.get(player.getUUID()).clear();
		}
	}

	private List<ItemStack> findItemStacksInInventory(Player player, List<BlockState> blockStates) {
		List<ItemStack> itemStacks = new ArrayList<>(blockStates.size());
		for (BlockState blockState : blockStates) {
			itemStacks.add(findItemStackInInventory(player, blockState));
		}
		return itemStacks;
	}

	private ItemStack findItemStackInInventory(Player player, BlockState blockState) {
		ItemStack itemStack = ItemStack.EMPTY;
		if (blockState == null) return itemStack;

		//First try previousBlockStates
		itemStack = InventoryHelper.findItemStackInInventory(player, blockState.getBlock());

		//then anything it drops
		if (itemStack.isEmpty()) {
			//Cannot check drops on clientside because loot tables are server only
			if (!player.level.isClientSide) {
				List<ItemStack> itemsDropped = Block.getDrops(blockState, (ServerLevel) player.level, BlockPos.ZERO, null);
				for (ItemStack itemStackDropped : itemsDropped) {
					if (itemStackDropped.getItem() instanceof BlockItem) {
						Block block = ((BlockItem) itemStackDropped.getItem()).getBlock();
						itemStack = InventoryHelper.findItemStackInInventory(player, block);
					}
				}
			}
		}

		return itemStack;
	}
}
