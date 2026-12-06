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
		net.minecraft.world.level.Level level = player.level;
		BlockEntity be = level.getBlockEntity(pos);
		if (be == null) return null;
		CompoundTag tag = be.save(new CompoundTag());
		//Over the per-block limit or the operation budget: no data is kept, undo restores the empty block
		return budget.tryTake(sizeOf(tag)) ? tag : null;
	}

	private static int sizeOf(CompoundTag tag) {
		try {
			java.io.DataOutputStream out = new java.io.DataOutputStream(new java.io.OutputStream() {
				@Override
				public void write(int b) {
				}
			});
			net.minecraft.nbt.NbtIo.write(tag, out);
			return out.size();
		} catch (java.io.IOException e) {
			return Integer.MAX_VALUE;
		}
	}

	public static void restoreBlockEntity(Player player, BlockPos pos, @javax.annotation.Nullable CompoundTag tag) {
		if (tag == null || !player.isCreative()) return;
		net.minecraft.world.level.Level level = player.level;
		BlockEntity be = level.getBlockEntity(pos);
		if (be == null) return;
		//Only data of the same block entity type (the block may have been replaced by something else meanwhile)
		if (!BlockEntityType.getKey(be.getType()).toString().equals(tag.getString("id"))) return;
		be.load(level.getBlockState(pos), tag);
		be.setChanged();
		BlockState state = level.getBlockState(pos);
		level.sendBlockUpdated(pos, state, state, 3);
	}

	public void addUndo(Player player, BlockSet blockSet) {
		if (blockSet.isEmpty() || !isAllowedToUndo(player)) return;

		//A new build starts a new history branch: what was undone before can no longer be redone
		if (!redoing) {
			FixedStack<BlockSet> redoStack = redoStacks.get(player.getUUID());
			if (redoStack != null) redoStack.clear();
		}

		//If no stack exists, make one
		if (!undoStacks.containsKey(player.getUUID())) {
			undoStacks.put(player.getUUID(), new FixedStack<>(new BlockSet[ServerConfig.memory.undoStackSize.get()]));
		}

		undoStacks.get(player.getUUID()).push(blockSet);
		trim(player);
	}

	//The blocks of a redo go back on the undo stack without clearing the rest of the redo stack
	public void addUndoKeepingRedo(Player player, BlockSet blockSet) {
		redoing = true;
		try {
			addUndo(player, blockSet);
		} finally {
			redoing = false;
		}
	}

	//Entries a large undo or redo did not do stay on the stack they came from
	public void returnToUndo(Player player, BlockSet blockSet) {
		if (blockSet.isEmpty()) return;
		FixedStack<BlockSet> stack = undoStacks.get(player.getUUID());
		if (stack == null) addUndoKeepingRedo(player, blockSet);
		else {
			stack.push(blockSet);
			trim(player);
		}
	}

	public void returnToRedo(Player player, BlockSet blockSet) {
		addRedo(player, blockSet);
	}

	public void addRedo(Player player, BlockSet blockSet) {
		if (blockSet.isEmpty() || !isAllowedToUndo(player)) return;

		//If no stack exists, make one
		if (!redoStacks.containsKey(player.getUUID())) {
			redoStacks.put(player.getUUID(), new FixedStack<>(new BlockSet[ServerConfig.memory.undoStackSize.get()]));
		}

		redoStacks.get(player.getUUID()).push(blockSet);
		trim(player);
	}

	//Keeps the blocks remembered for a player (undo and redo together) within maxUndoBlocks: the oldest entries go
	//first, the undo stack before the redo stack; the newest entry of a stack always stays, however large
	private void trim(Player player) {
		FixedStack<BlockSet> undo = undoStacks.get(player.getUUID());
		FixedStack<BlockSet> redo = redoStacks.get(player.getUUID());
		trim(undo, redo, ServerConfig.memory.maxUndoBlocks.get());
	}

	public static void trim(FixedStack<BlockSet> undo, FixedStack<BlockSet> redo, long maxBlocks) {
		long total = blocks(undo) + blocks(redo);
		for (FixedStack<BlockSet> stack : java.util.Arrays.asList(undo, redo)) {
			if (stack == null) continue;
			while (total > maxBlocks && stack.elements().size() > 1) {
				total -= stack.removeOldest().size();
			}
		}
	}

	private static long blocks(FixedStack<BlockSet> stack) {
		long total = 0;
		if (stack != null) for (BlockSet set : stack.elements()) total += set.size();
		return total;
	}

	public boolean undo(Player player) {
		if (!isAllowedToUndo(player)) {
			SophisticatedBuilding.message(player, false, "effortlessbuildingexpanded.message.not_allowed_to_undo");
			return false;
		}

		//A running break job stops first; its broken blocks become the undo entry the next undo restores
		if (SophisticatedBuilding.SERVER_BLOCK_PLACER.progressiveBreak().cancel(player)) return true;
		if (SophisticatedBuilding.SERVER_BLOCK_PLACER.largeBuilds().cancel(player)) return true;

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

		if (SophisticatedBuilding.SERVER_BLOCK_PLACER.largeBuilds().isRunning(player)) {
			SophisticatedBuilding.message(player, true, "effortlessbuildingexpanded.message.request_large_build_pending");
			return true;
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
