package sophisticated.building.systems;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import sophisticated.building.create.foundation.utility.Components;
import sophisticated.building.building.SophisticatedBuilding;
import sophisticated.building.ServerConfig;
import sophisticated.building.attachment.AttachmentHandler;
import sophisticated.building.config.ConfigValue;
import sophisticated.building.config.NumberConfigValue;
import sophisticated.building.config.ServerConfigEditor;
import sophisticated.building.inventory.ItemHandlerHelper;
import sophisticated.building.network.message.BreakCountdownPacket;
import sophisticated.building.network.message.ModifierSettingsPacket;
import sophisticated.building.utilities.BlockEntry;
import sophisticated.building.utilities.BlockPlacerHelper;
import sophisticated.building.utilities.BlockSet;
import sophisticated.building.utilities.BlockUtilities;
import sophisticated.building.utilities.BreakToolHelper;
import sophisticated.building.utilities.BuildLimits;
import sophisticated.building.utilities.InventoryHelper;
import sophisticated.building.utilities.ModifierLimits;
import sophisticated.building.utilities.PlacementTemplates;
import sophisticated.building.utilities.RequestBudget;
import sophisticated.building.utilities.ReplaceRules;
import sophisticated.building.utilities.ToolSelector;
import sophisticated.building.platform.Services;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

// Receives block placement requests from the client and places them
public class ServerBlockPlacer {
    private boolean isPlacingOrBreakingBlocks = false;
    private final ProgressiveBreak progressiveBreak = new ProgressiveBreak(this);
    private final LargeBuilds largeBuilds = new LargeBuilds(this);

    public ProgressiveBreak progressiveBreak() {
        return progressiveBreak;
    }

    public LargeBuilds largeBuilds() {
        return largeBuilds;
    }

//region Delays
    private final Set<DelayedEntry> delayedEntries = ConcurrentHashMap.newKeySet();
    private final Set<DelayedEntry> delayedEntriesView = Collections.unmodifiableSet(delayedEntries);

    //The client chooses when a request is applied (its appear animation): never later than this many ticks from now
    public static final int MAX_APPLY_DELAY_TICKS = 40;
    //Requests of one player waiting in the queue; more are refused
    public static final int MAX_PENDING_PER_PLAYER = 16;
    private final RequestBudget requestBudget = new RequestBudget();

    //Counts a place, break, undo or redo request of the player against the per-second budget (maxRequestsPerSecond);
    //false: over the budget, drop the request
    public boolean acquireRequest(Player player) {
        int result = requestBudget.tryAcquire(player.getUUID(), player.level.getGameTime(), ServerConfig.validation.maxRequestsPerSecond.get());
        if (result == RequestBudget.REFUSED) {
            SophisticatedBuilding.message(player, true, "effortlessbuildingexpanded.message.request_rate_limited");
        }
        return result == RequestBudget.ALLOWED;
    }

    public void forgetPlayer(Player player) {
        requestBudget.forget(player.getUUID());
        BuildRequests.forget(player);
        progressiveBreak.stop(player);
        largeBuilds.stop(player);
        delayedEntries.removeIf(entry -> entry.player.getUUID().equals(player.getUUID()));
    }

    //A player has one large build at a time (running, or waiting to start): more would hold millions of entries
    private boolean refuseWhileLargeBuild(Player player) {
        boolean large = largeBuilds.isRunning(player);
        int budget = ServerConfig.memory.maxBlocksPerTick.get();
        for (DelayedEntry entry : delayedEntries) {
            if (entry.player == player && entry.blocks.size() > budget) large = true;
        }
        if (large) SophisticatedBuilding.message(player, true, "effortlessbuildingexpanded.message.request_large_build_pending");
        return large;
    }

    //Pending survival breaks: a running break job counts as one
    private int pendingCount(Player player, boolean breaking) {
        int count = breaking && progressiveBreak.isRunning(player) ? 1 : 0;
        for (DelayedEntry entry : delayedEntries) {
            if (entry.player == player && (!breaking || entry.breaking)) count++;
        }
        return count;
    }

    public void placeBlocksDelayed(Player player, BlockSet blocks, long placeTime) {

        if (refuseWhileLargeBuild(player)) return;
        resolveSkipFirst(player, blocks);
        if (!checkAndNotifyAllowedToUseMod(player)) return;
        if (!validateBlockSet(player, blocks)) return;
        String rejected = RequestChecks.rejectPlacement(player, blocks);
        if (rejected != null) {
            SophisticatedBuilding.message(player, true, rejected);
            return;
        }
        if (!validateRequest(player, blocks)) return;
        if (pendingCount(player, false) >= MAX_PENDING_PER_PLAYER) {
            SophisticatedBuilding.message(player, true, "effortlessbuildingexpanded.message.request_queue_full");
            return;
        }
        long now = player.level.getGameTime();
        placeTime = Math.max(now, Math.min(placeTime, now + MAX_APPLY_DELAY_TICKS));

        if (!player.isCreative() && ServerConfig.survivalReplace.enabled.get()) {
            Long minedPlaceTime = scheduleReplaceMining(player, blocks, placeTime);
            if (minedPlaceTime == null) return;
            placeTime = minedPlaceTime;
        }

        delayedEntries.add(new DelayedEntry(player, blocks, placeTime, player.level.dimension(), false));
    }

    //Survival replace: the blocks in the way are mined, so wait for the mining delay like survival breaking.
    //Mining 2+ blocks is a balanced operation when balanced breaking is on: it runs as a break job (ProgressiveBreak)
    //that mines and places each block in its turn. Null when the placement was refused (hunger, a break still
    //running) or handed to a job.
    @Nullable
    private Long scheduleReplaceMining(Player player, BlockSet blocks, long clientPlaceTime) {
        MiningEstimate estimate = estimateReplaceMining(player, blocks);
        if (estimate.blocks() > 0 && pendingCount(player, true) > 0) {
            SophisticatedBuilding.message(player, true, "effortlessbuildingexpanded.message.request_break_pending");
            return null;
        }
        if (BalancedBreaking.appliesTo(player, estimate.blocks())) {
            if (BalancedBreaking.tryStart(player, true)) {
                progressiveBreak.start(player, blocks, true, maxRequestDistance(player));
            }
            return null;
        }
        if (estimate.blocks() == 0) return clientPlaceTime;

        long now = player.level.getGameTime();
        long placeTime = ReplaceRules.placeTime(clientPlaceTime, now, estimate.ticks(), ServerConfig.survivalBreaking.maxDelayTicks.get());
        if (player instanceof ServerPlayer) {
        	ServerPlayer serverPlayer = (ServerPlayer) player;
            Services.NETWORK.sendToPlayer(serverPlayer, new BreakCountdownPacket((int) Math.max(0, placeTime - now), estimate.blocks(), true));
        }
        return placeTime;
    }

    //blocks: the blocks a tool can mine; ticks: their estimated mining time
    private static final class MiningEstimate {
    	private final int blocks;
    	private final int ticks;

    	public MiningEstimate(int blocks, int ticks) {
    		this.blocks = blocks;
    		this.ticks = ticks;
    	}

    	public int blocks() {
    		return blocks;
    	}

    	public int ticks() {
    		return ticks;
    	}

    	@Override
    	public boolean equals(Object other) {
    		if (this == other) return true;
    		if (!(other instanceof MiningEstimate)) return false;
    		MiningEstimate o = (MiningEstimate) other;
    		return blocks == o.blocks && ticks == o.ticks;
    	}

    	@Override
    	public int hashCode() {
    		return java.util.Objects.hash(blocks, ticks);
    	}

    	@Override
    	public String toString() {
    		return "MiningEstimate[blocks=" + blocks + ", ticks=" + ticks + "]";
    	}
}

    //The blocks a survival placement has to mine first, with the tool rule of one durability use per block
    private static MiningEstimate estimateReplaceMining(Player player, BlockSet blocks) {
        Level level = player.level;
        List<BreakToolHelper.ToolSlot> candidates = BreakToolHelper.collectCandidates(player);
        int totalTicks = 0;
        int replaceCount = 0;
        for (BlockEntry block : blocks) {
            if (blocks.isSkipped(block)) continue;
            if (BlockUtilities.isNullOrAir(block.newBlockState)) continue;

            BlockState state = level.getBlockState(block.blockPos);
            if (!BlockUtilities.needsMining(state) || state.is(block.newBlockState.getBlock())) continue;

            BreakToolHelper.ToolSlot selected = BreakToolHelper.selectTool(player, level, block.blockPos, state, candidates, 1);
            if (BreakToolHelper.isImpossible(selected)) continue;

            replaceCount++;
            ItemStack tool = selected == null ? ItemStack.EMPTY : selected.get();
            totalTicks += BreakToolHelper.estimateBreakTicks(level, block.blockPos, state, tool);
        }
        return new MiningEstimate(replaceCount, totalTicks);
    }
    
    public void tick() {

        //Iterator to prevent concurrent modification exception
        for (Iterator<DelayedEntry> iterator = delayedEntries.iterator(); iterator.hasNext(); ) {
            DelayedEntry entry = iterator.next();
            // Check if player is still valid/online to avoid crashes
            if (entry.player.removed || !entry.player.isAlive()) {
                iterator.remove();
                continue;
            }
            //The player changed dimension while the request waited: its positions are not meant for this world
            if (entry.player.level.dimension() != entry.dimension) {
                iterator.remove();
                continue;
            }
            
            long gameTime = entry.player.level.getGameTime();
            if (gameTime >= entry.placeTime) {
                applyBlockSet(entry.player, entry.blocks, false);
                iterator.remove();
            }
        }
        largeBuilds.tick();
        progressiveBreak.tick();
    }

    public Set<DelayedEntry> getDelayedEntries() {
        return delayedEntriesView;
    }

    //dimension: where the request was made; breaking: a survival break (a player has at most one pending). Compared by
    //identity: two equal requests are two entries, and the block set is not hashed. Balanced operations run as break
    //jobs instead (ProgressiveBreak).
    public static final class DelayedEntry {
    	private final Player player;
    	private final BlockSet blocks;
    	private final long placeTime;
    	private final ResourceKey<Level> dimension;
    	private final boolean breaking;

    	public DelayedEntry(Player player, BlockSet blocks, long placeTime, ResourceKey<Level> dimension, boolean breaking) {
    		this.player = player;
    		this.blocks = blocks;
    		this.placeTime = placeTime;
    		this.dimension = dimension;
    		this.breaking = breaking;
    	}

    	public Player player() {
    		return player;
    	}

    	public BlockSet blocks() {
    		return blocks;
    	}

    	public long placeTime() {
    		return placeTime;
    	}

    	public ResourceKey<Level> dimension() {
    		return dimension;
    	}

    	public boolean breaking() {
    		return breaking;
    	}

    	@Override
    	public boolean equals(Object other) {
    		return this == other;
    	}

    	@Override
    	public int hashCode() {
    		return System.identityHashCode(this);
    	}

    	@Override
    	public String toString() {
    		return "DelayedEntry[player=" + player + ", blocks=" + blocks + ", placeTime=" + placeTime + ", dimension=" + dimension + ", breaking=" + breaking + "]";
    	}
    }
//endregion

    public void breakBlocks(Player player, BlockSet blocks) {
        if (refuseWhileLargeBuild(player)) return;
        resolveSkipFirst(player, blocks);
        //A break request has no blocks to place: whatever states the client sent with it are dropped, so it cannot place
        for (BlockEntry block : blocks) {
            block.newBlockState = null;
            block.item = null;
        }
        if (player.isCreative()) {
            if (blocks.isEmpty()) {
                SophisticatedBuilding.message(player, false, "effortlessbuildingexpanded.message.no_blocks");
                return;
            }
            if (!validateRequest(player, blocks)) return;
            applyBlockSet(player, blocks);
            return;
        }

        if (!ServerConfig.survivalBreaking.enabled.get()) {
            SophisticatedBuilding.message(player, true, "effortlessbuildingexpanded.message.survival_breaking_disabled");
            return;
        }

        if (!checkAndNotifyAllowedToUseMod(player)) return;
        if (!validateBlockSet(player, blocks)) return;
        if (!validateRequest(player, blocks)) return;
        //One survival break at a time: a client could otherwise start many in parallel, each with its own short delay
        if (pendingCount(player, true) > 0) {
            SophisticatedBuilding.message(player, true, "effortlessbuildingexpanded.message.request_break_pending");
            return;
        }

        //Breaking 2+ blocks is a balanced operation when balanced breaking is on: checked (hunger), then run as a
        //break job that takes its time while the blocks break (ProgressiveBreak)
        BreakEstimate estimate = estimateBreak(player, blocks);
        if (BalancedBreaking.appliesTo(player, estimate.breakable())) {
            if (BalancedBreaking.tryStart(player, false)) {
                progressiveBreak.start(player, blocks, false, maxRequestDistance(player));
            }
            return;
        }
        int delay = ToolSelector.capDelay(estimate.ticks(), ServerConfig.survivalBreaking.maxDelayTicks.get());

        // Tools are not pre-damaged here; selection (and the actual durability cost) happens again
        // at apply time in applyBlockSet, against the live stacks.
        delayedEntries.add(new DelayedEntry(player, blocks, player.level.getGameTime() + delay, player.level.dimension(), true));

        if (player instanceof ServerPlayer) {
        	ServerPlayer serverPlayer = (ServerPlayer) player;
            Services.NETWORK.sendToPlayer(serverPlayer, new BreakCountdownPacket(delay, estimate.blockCount(), false));
        }
    }

    //blockCount: the blocks of the request; breakable: those a tool (or the hand) can break; ticks: their mining time
    private static final class BreakEstimate {
    	private final int blockCount;
    	private final int breakable;
    	private final int ticks;

    	public BreakEstimate(int blockCount, int breakable, int ticks) {
    		this.blockCount = blockCount;
    		this.breakable = breakable;
    		this.ticks = ticks;
    	}

    	public int blockCount() {
    		return blockCount;
    	}

    	public int breakable() {
    		return breakable;
    	}

    	public int ticks() {
    		return ticks;
    	}

    	@Override
    	public boolean equals(Object other) {
    		if (this == other) return true;
    		if (!(other instanceof BreakEstimate)) return false;
    		BreakEstimate o = (BreakEstimate) other;
    		return blockCount == o.blockCount && breakable == o.breakable && ticks == o.ticks;
    	}

    	@Override
    	public int hashCode() {
    		return java.util.Objects.hash(blockCount, breakable, ticks);
    	}

    	@Override
    	public String toString() {
    		return "BreakEstimate[blockCount=" + blockCount + ", breakable=" + breakable + ", ticks=" + ticks + "]";
    	}
}

    //A survival break request, with the tool rule of one durability use per block
    private static BreakEstimate estimateBreak(Player player, BlockSet blocks) {
        List<BreakToolHelper.ToolSlot> candidates = BreakToolHelper.collectCandidates(player);
        int totalTicks = 0;
        int blockCount = 0;
        int breakable = 0;
        for (BlockEntry block : blocks) {
            if (blocks.isSkipped(block)) continue;
            blockCount++;

            BlockState state = player.level.getBlockState(block.blockPos);
            BreakToolHelper.ToolSlot selected = BreakToolHelper.selectTool(player, player.level, block.blockPos, state, candidates, 1);
            if (BreakToolHelper.isImpossible(selected)) continue;
            if (!state.isAir()) breakable++;

            ItemStack tool = selected == null ? net.minecraft.world.item.ItemStack.EMPTY : selected.get();
            totalTicks += BreakToolHelper.estimateBreakTicks(player.level, block.blockPos, state, tool);
        }
        return new BreakEstimate(blockCount, breakable, totalTicks);
    }

    public void applyBlockSet(Player player, BlockSet blocks) {
        applyBlockSet(player, blocks, false);
    }

    /**
     * One tick of a break job ({@link ProgressiveBreak}): its blocks are applied one by one like the entries of
     * {@link #applyBlockSet}, with the tools and templates read once, and the items used are taken from the inventory
     * at {@link #finish}.
     */
    final class Batch {
        private final Player player;
        @Nullable
        private final List<BreakToolHelper.ToolSlot> candidates;
        private final PlacementTemplates templates;

        Batch(Player player) {
            this.player = player;
            SophisticatedBuilding.ITEM_USAGE_TRACKER.initialize();
            UndoRedo.startOperation();
            candidates = player.isCreative() ? null : BreakToolHelper.collectCandidates(player);
            templates = new PlacementTemplates(player);
        }

        /** Whether no tool (nor the hand) can mine this block now. */
        boolean noTool(BlockPos pos, BlockState state, boolean balanced) {
            return candidates != null && BreakToolHelper.isImpossible(BreakToolHelper.selectTool(player, player.level, pos, state,
                    candidates, BalancedBreaking.usesPerBlock(balanced)));
        }

        boolean apply(BlockEntry block, boolean balanced) {
            return applyBlockEntry(player, block, candidates, templates, false, balanced);
        }

        boolean undo(BlockEntry block) {
            return undoBlockEntry(player, block, candidates, templates);
        }

        boolean redo(BlockEntry block) {
            return applyBlockEntry(player, block, candidates, templates, true, false);
        }

        void finish() {
            SophisticatedBuilding.ITEM_USAGE_TRACKER.calculateMissingItems(player);
            if (!player.isCreative()) {
                InventoryHelper.removeFromInventory(player, SophisticatedBuilding.ITEM_USAGE_TRACKER.getBulkRemovalCounts());
            }
        }
    }

    //Redo restores whole states, so multi-item states (double slabs, candles...) cost all their items
    //Returns the entries that could not be redone (missing items, unminable block...), for the caller to keep
    //on the redo stack
    public BlockSet redoBlockSet(Player player, BlockSet blocks) {
        return applyBlockSet(player, blocks, true);
    }

    //Returns the entries that were not applied (empty unless restoring, see redoBlockSet)
    private BlockSet applyBlockSet(Player player, BlockSet blocks, boolean restoring) {

        if (!checkAndNotifyAllowedToUseMod(player)) return blocks;
        if (!validateBlockSet(player, blocks)) return blocks;
        //A large build is applied in chunks over several ticks (LargeBuilds), as one undo entry
        if (blocks.size() > ServerConfig.memory.maxBlocksPerTick.get()) {
            largeBuilds.start(player, blocks, restoring ? LargeBuilds.Kind.REDO : LargeBuilds.Kind.PLACE);
            return new BlockSet();
        }

        SophisticatedBuilding.ITEM_USAGE_TRACKER.initialize();
        UndoRedo.startOperation();
        List<BreakToolHelper.ToolSlot> candidates = player.isCreative() ? null : BreakToolHelper.collectCandidates(player);
        PlacementTemplates templates = new PlacementTemplates(player);
        //Only the blocks the mod itself changed (never the skipped first block, which vanilla handled)
        BlockSet undoSet = new BlockSet();
        BlockSet notAppliedSet = new BlockSet();
        int survivalBreaksAttempted = 0;
        int survivalBreaksSucceeded = 0;
        for (BlockEntry block : blocks) {
            if (blocks.isSkipped(block)) continue;

            boolean breaking = BlockUtilities.isNullOrAir(block.newBlockState);
            if (breaking && candidates != null) survivalBreaksAttempted++;

            if (applyBlockEntry(player, block, candidates, templates, restoring, false)) {
                undoSet.add(block);
                if (breaking && candidates != null) survivalBreaksSucceeded++;
            } else {
                notAppliedSet.add(block);
            }
        }

        //Remove items from inventory, except those already consumed individually during placement
        //(Adding items is done during BlockPlacerHelper.breakBlock)
        SophisticatedBuilding.ITEM_USAGE_TRACKER.calculateMissingItems(player);
        if (!player.isCreative()) {
            InventoryHelper.removeFromInventory(player, SophisticatedBuilding.ITEM_USAGE_TRACKER.getBulkRemovalCounts());
        }

        if (survivalBreaksAttempted > 0 && survivalBreaksSucceeded == 0) {
            SophisticatedBuilding.logTranslate(player, "", "effortlessbuildingexpanded.message.survival_break_nothing", "", true);
        }

        SophisticatedBuilding.UNDO_REDO.addUndo(player, undoSet);

        //Redo: nothing at all could be restored (as opposed to a partial success)
        if (restoring && undoSet.isEmpty() && !notAppliedSet.isEmpty()) {
            SophisticatedBuilding.logTranslate(player, "", "effortlessbuildingexpanded.message.redo_nothing", "", true);
        }

        return notAppliedSet;
    }

    //Returns the entries that could not be undone (missing items, unminable block...), for the caller to keep
    //on the undo stack
    public BlockSet undoBlockSet(Player player, BlockSet blocks) {

        if (!SophisticatedBuilding.UNDO_REDO.isAllowedToUndo(player)) return blocks;
        if (blocks.size() > ServerConfig.memory.maxBlocksPerTick.get()) {
            largeBuilds.start(player, blocks, LargeBuilds.Kind.UNDO);
            return new BlockSet();
        }

        SophisticatedBuilding.ITEM_USAGE_TRACKER.initialize();
        UndoRedo.startOperation();
        List<BreakToolHelper.ToolSlot> candidates = player.isCreative() ? null : BreakToolHelper.collectCandidates(player);
        PlacementTemplates templates = new PlacementTemplates(player);
        BlockSet redoSet = new BlockSet();
        BlockSet notUndoneSet = new BlockSet();
        for (BlockEntry block : blocks) {
            if (blocks.isSkipped(block)) continue;

            if (undoBlockEntry(player, block, candidates, templates)) {
                redoSet.add(block);
            } else {
                notUndoneSet.add(block);
            }
        }

        //Remove items from inventory
        //(Adding items is done during BlockPlacerHelper.breakBlock)
        SophisticatedBuilding.ITEM_USAGE_TRACKER.calculateMissingItems(player);
        if (!player.isCreative()) {
            InventoryHelper.removeFromInventory(player, SophisticatedBuilding.ITEM_USAGE_TRACKER.getBulkRemovalCounts());
        }

        SophisticatedBuilding.UNDO_REDO.addRedo(player, redoSet);

        //Nothing at all could be undone (as opposed to a partial success)
        if (redoSet.isEmpty() && !notUndoneSet.isEmpty()) {
            SophisticatedBuilding.logTranslate(player, "", "effortlessbuildingexpanded.message.undo_nothing", "", true);
        }

        return notUndoneSet;
    }

    //Build and redo charge the whole state (see restoreCost): a merge one item, three candles onto air three candles
    //restoring: redo, where a state that is already there counts as redone (nothing to place or charge)
    private boolean applyBlockEntry(Player player, BlockEntry block, @Nullable List<BreakToolHelper.ToolSlot> candidates,
                                    PlacementTemplates templates, boolean restoring, boolean balanced) {

        block.existingBlockState = player.level.getBlockState(block.blockPos);
        if (restoring && isAlreadyThere(block.existingBlockState, block.newBlockState)) return true;
        boolean breaking = BlockUtilities.isNullOrAir(block.newBlockState);
        //Survival may only overwrite a real block by mining it, and only with survival replace enabled (merges excepted)
        ReplaceRules.Action action = breaking ? ReplaceRules.Action.BREAK : ReplaceRules.forPlacement(candidates != null,
                BlockUtilities.needsMining(block.existingBlockState), block.existingBlockState.is(block.newBlockState.getBlock()),
                BlockUtilities.isOneStepMerge(block.existingBlockState, block.newBlockState),
                ServerConfig.survivalReplace.enabled.get());
        if (action == ReplaceRules.Action.SKIP) return false;
        if (!validateBlockEntry(player, block, action != ReplaceRules.Action.PLACE)) return false;

        int count = breaking ? 1 : restoreCost(action, block.existingBlockState, block.newBlockState);

        if (!restoring) block.oldBlockEntityTag = UndoRedo.captureBlockEntity(player, block.blockPos);

        isPlacingOrBreakingBlocks = true;
        try {
            boolean done;
            switch (action) {
            	case BREAK:
            		done = BlockPlacerHelper.breakBlock(player, block, candidates, balanced); break;
            	case REPLACE:
            		done = mineAndPlace(player, block, candidates, templates, count, balanced); break;
            	default:
            		done = placeIfAvailable(player, block, templates, count); break;
            }
            //Redo: the data the block had when it was undone
            if (done && restoring) UndoRedo.restoreBlockEntity(player, block.blockPos, block.newBlockEntityTag);
            return done;
        } finally {
            isPlacingOrBreakingBlocks = false;
        }
    }

    //A placed state costs all its items: a double slab two slabs, three candles three candles. The same block placed
    //over without mining (a merge, snow layers) keeps its items, so only the difference is charged.
    private static int restoreCost(ReplaceRules.Action action, BlockState current, BlockState target) {
        boolean kept = action == ReplaceRules.Action.PLACE && current.is(target.getBlock());
        return ReplaceRules.restoreCost(BlockUtilities.itemCountForState(target), kept ? BlockUtilities.itemCountForState(current) : 0);
    }

    //count: items the entry costs, all or nothing
    private boolean placeIfAvailable(Player player, BlockEntry block, PlacementTemplates templates, int count) {
        //If we have the items in our inventory, place it
        if (SophisticatedBuilding.ITEM_USAGE_TRACKER.tryIncreaseUsageCount(block.item, count, player)) {
            return placeWithTemplate(player, block, templates, count);
        }
        //Not having the item at this point would be a bit weird
        //It could mean the client/server are out of sync, or the inventory changed during the short delay period
        //HUD already shows inventory counts visually, no need to spam chat
        return false;
    }

    //Survival replace: the items are checked first, then the block in the way is mined like a survival break
    //(tool durability, drops to the inventory, exhaustion). Nothing is mined or charged if either fails.
    private boolean mineAndPlace(Player player, BlockEntry block, List<BreakToolHelper.ToolSlot> candidates,
                                 PlacementTemplates templates, int count, boolean balanced) {
        ItemUsageTracker tracker = SophisticatedBuilding.ITEM_USAGE_TRACKER;
        if (!tracker.tryIncreaseUsageCount(block.item, count, player)) return false;
        if (!BlockPlacerHelper.breakBlock(player, block, candidates, balanced)) {
            tracker.decreaseUsageCount(block.item, count);
            return false;
        }
        return placeWithTemplate(player, block, templates, count);
    }

    //Places the entry with the data of a real inventory stack; a stack with data is consumed right here in survival.
    //Only a block that was really placed is charged: a placement the server refused (a cancelled place event, water in
    //the nether, nothing changed) is taken back from the usage count.
    private boolean placeWithTemplate(Player player, BlockEntry block, PlacementTemplates templates, int count) {
        ItemUsageTracker tracker = SophisticatedBuilding.ITEM_USAGE_TRACKER;
        PlacementTemplates.Template template = block.item == null ? null : templates.find(block.item);
        if (!BlockPlacerHelper.placeBlock(player, block, template == null ? ItemStack.EMPTY : template.stack())) {
            tracker.decreaseUsageCount(block.item, count);
            return false;
        }
        //Each counted item comes from a template; the first one gives the placed block its data
        for (int i = 0; i < count && template != null; i++) {
            if (i > 0) template = templates.find(block.item);
            if (template.individual()) {
                //Taken from the exact stack and left out of the bulk removal
                tracker.addConsumedIndividually(block.item, 1);
                template.stack().shrink(1);
            }
        }
        return true;
    }

    //Undo of a merge: the block gets its old state back without mining, and survival gets back exactly the item the
    //merge charged (a turtle egg mined would drop nothing, and mining needs survival replace and a tool)
    private boolean unmerge(Player player, BlockEntry block, BlockState merged, boolean survival) {
        if (!BlockPlacerHelper.placeBlock(player, block)) return false;
        if (survival) {
            int refund = ReplaceRules.unmergeRefund(BlockUtilities.itemCountForState(merged), BlockUtilities.itemCountForState(block.newBlockState));
            Item item = merged.getBlock().asItem();
            if (refund > 0 && item != Items.AIR) {
                ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(item, refund));
            }
        }
        return true;
    }

    private boolean undoBlockEntry(Player player, BlockEntry block, @Nullable List<BreakToolHelper.ToolSlot> candidates,
                                   PlacementTemplates templates) {

        boolean breaking = BlockUtilities.isNullOrAir(block.existingBlockState);

        BlockEntry tempBlockEntry = new BlockEntry(block.blockPos);
        BlockState temp = block.existingBlockState;
        tempBlockEntry.existingBlockState = block.newBlockState;
        tempBlockEntry.newBlockState = temp;
        if (!breaking) {
            //Re-placing a broken block costs its items like any placement; blocks without an item stay free
            Item item = temp.getBlock().asItem();
            tempBlockEntry.item = item == Items.AIR ? null : item;
        }

        //Survival: a real block in the way is mined (replace), never overwritten
        BlockState current = player.level.getBlockState(block.blockPos);
        //Already back in the old state (e.g. someone mined the placed block): done, instead of failing on every undo
        if (isAlreadyThere(current, temp)) {
            block.newBlockState = current;
            return true;
        }
        ReplaceRules.Action action = ReplaceRules.forUndo(candidates != null, breaking, tempBlockEntry.item != null,
                BlockUtilities.needsMining(current), current == temp, ServerConfig.survivalReplace.enabled.get(),
                !breaking && BlockUtilities.isOneStepMerge(temp, current));
        if (action == ReplaceRules.Action.SKIP) return false;
        boolean mining = action == ReplaceRules.Action.BREAK || action == ReplaceRules.Action.REPLACE;
        if (!validateBlockEntry(player, tempBlockEntry, mining)) return false;

        //Update newBlockState for future redo's
        block.newBlockState = current;

        int count = breaking ? 1 : restoreCost(action, current, temp);

        block.newBlockEntityTag = UndoRedo.captureBlockEntity(player, block.blockPos);

        isPlacingOrBreakingBlocks = true;
        try {
            boolean done;
            switch (action) {
            	case BREAK:
            		done = BlockPlacerHelper.breakBlock(player, tempBlockEntry, candidates); break;
            	case UNMERGE:
            		done = unmerge(player, tempBlockEntry, current, candidates != null); break;
            	case REPLACE:
            		done = mineAndPlace(player, tempBlockEntry, candidates, templates, count, false); break;
            	default:
            		done = placeIfAvailable(player, tempBlockEntry, templates, count); break;
            }
            if (done) UndoRedo.restoreBlockEntity(player, block.blockPos, block.oldBlockEntityTag);
            return done;
        } finally {
            isPlacingOrBreakingBlocks = false;
        }
    }

    //The block already has the state an undo or redo would restore (a break restores air)
    private static boolean isAlreadyThere(BlockState current, @Nullable BlockState target) {
        return BlockUtilities.isNullOrAir(target) ? current.isAir() : current == target;
    }

    private boolean checkAndNotifyAllowedToUseMod(Player player) {

        if (!player.abilities.mayBuild) {
            SophisticatedBuilding.message(player, false, "effortlessbuildingexpanded.message.not_allowed_to_build");
            return false;
        }

        if (!isAllowedToUseMod(player)) {
            SophisticatedBuilding.message(player, false, "effortlessbuildingexpanded.message.not_allowed_to_use_mod");
            return false;
        }
        return true;
    }

    private boolean isAllowedToUseMod(Player player) {

        if (!ServerConfig.validation.allowInSurvival.get() && !player.isCreative()) return false;

        if (ServerConfig.validation.useWhitelist.get()) {
            return ServerConfig.validation.whitelist.get().contains(player.getGameProfile().getName());
        }

        return true;
    }

    //The client's skipFirst is decided when the click arrives: vanilla handled the first block only if it was not cancelled
    private static void resolveSkipFirst(Player player, BlockSet blocks) {
        blocks.skipFirst = ReplaceRules.shouldSkipFirst(blocks.skipFirst, ServerBuildState.isLikeVanilla(player));
    }

    //A build or break request from a client: the limits of the player's power level apply here too, since a modified
    //client could send anything (see BuildLimits). An out-of-reach start, an extent over the blocks per axis or a block
    //farther than the build mode and the player's modifiers reach reject the request; more blocks than may be placed at
    //once are cut to that limit.
    private boolean validateRequest(Player player, BlockSet blocks) {
        if (blocks.firstPos == null) return false;
        int maxPerAxis = AttachmentHandler.getMaxBlocksPerAxis(player, false);
        // Player#blockInteractionRange is 1.20.5+: vanilla 1.16 reaches 4.5 blocks in survival, 5 in creative
        double startReach = BuildLimits.startReach(AttachmentHandler.getPlacementReach(player, false), player.isCreative() ? 5.0 : 4.5);
        BlockPos center = player.blockPosition();
        if (!BuildLimits.startWithinReach(center.distSqr(blocks.firstPos), startReach)) {
            SophisticatedBuilding.message(player, true, "effortlessbuildingexpanded.message.request_out_of_reach");
            return false;
        }
        BlockPos last = blocks.lastPos != null ? blocks.lastPos : blocks.firstPos;
        if (!BuildLimits.extentWithinAxisLimit(last.getX() - blocks.firstPos.getX(), last.getY() - blocks.firstPos.getY(),
                last.getZ() - blocks.firstPos.getZ(), maxPerAxis)) {
            SophisticatedBuilding.message(player, true, "effortlessbuildingexpanded.message.request_over_axis_limit", maxPerAxis);
            return false;
        }
        int maxDistance = maxRequestDistance(player);
        for (BlockEntry block : blocks) {
            BlockPos pos = block.blockPos;
            //long: positions near the int limits would overflow the difference to a small or negative number
            long distance = Math.max(Math.abs((long) pos.getX() - center.getX()),
                    Math.max(Math.abs((long) pos.getY() - center.getY()), Math.abs((long) pos.getZ() - center.getZ())));
            if (distance > maxDistance) {
                SophisticatedBuilding.message(player, true, "effortlessbuildingexpanded.message.request_out_of_reach");
                return false;
            }
        }

        int maxAtOnce = AttachmentHandler.getMaxBlocksPlacedAtOnce(player, false);
        List<BlockEntry> unskipped = new ArrayList<>();
        for (BlockEntry block : blocks) {
            if (!blocks.isSkipped(block)) unskipped.add(block);
        }
        int allowed = BuildLimits.allowedCount(unskipped.size(), maxAtOnce);
        if (allowed <= 0) {
            SophisticatedBuilding.message(player, true, "effortlessbuildingexpanded.message.request_capped", maxAtOnce);
            return false;
        }
        if (allowed < unskipped.size()) {
            //The start stays, the rest is cut
            unskipped.sort((a, b) -> Boolean.compare(!a.blockPos.equals(blocks.firstPos), !b.blockPos.equals(blocks.firstPos)));
            for (BlockEntry block : unskipped.subList(allowed, unskipped.size())) {
                blocks.remove(block.blockPos);
            }
            SophisticatedBuilding.message(player, true, "effortlessbuildingexpanded.message.request_capped", maxAtOnce);
        }
        return true;
    }

    //Farthest a block of a request may be from the player (largest axis distance): the build mode's reach and the
    //player's modifiers, within the limits of the power level
    static int maxRequestDistance(Player player) {
        int maxPerAxis = AttachmentHandler.getMaxBlocksPerAxis(player, false);
        double startReach = BuildLimits.startReach(AttachmentHandler.getPlacementReach(player, false), (player.isCreative() ? 5.0 : 4.5));
        int maxMirrorRadius = AttachmentHandler.getMaxMirrorRadius(player, false);
        CompoundTag modifiers = ModifierLimits.sanitize(Services.PLATFORM.getPersistentData(player).getCompound(ModifierSettingsPacket.DATA_KEY),
                maxPerAxis, maxMirrorRadius);
        int modifierReach = ModifierLimits.reach(modifiers, maxPerAxis, maxMirrorRadius);
        return BuildLimits.maxBlockDistance(AttachmentHandler.getBuildModeReach(player), startReach, maxPerAxis, modifierReach);
    }

    //The red message; players who may change the server config get a click-to-prepare command to raise the limit, others are told to ask
    private static void tooManyBlocks(Player player, int size) {
        ConfigValue<Integer> option = ServerConfig.validation.maxBlocksPlacedAtOnce;
        int current = option.get();
        MutableComponent message = Components.translatable("effortlessbuildingexpanded.message.too_many_blocks", current).withStyle(ChatFormatting.RED);
        if (!ServerConfigEditor.canEdit(player::hasPermissions)) {
            message.append(Components.literal("\n")).append(Components.translatable("effortlessbuildingexpanded.message.too_many_blocks.ask_admin").withStyle(ChatFormatting.GRAY));
        } else if (option instanceof NumberConfigValue<?>) {
            NumberConfigValue<?> number = (NumberConfigValue<?>) option;
            int target = BuildLimits.raisedLimit(current, size, number.getMax().intValue());
            if (target > current) {
                String command = "/ebe config set " + option.getPath() + " " + target;
                message.append(Components.literal(" ")).append(Components.translatable("effortlessbuildingexpanded.message.too_many_blocks.raise")
                        .withStyle(Style.EMPTY.withColor(ChatFormatting.GREEN).withUnderlined(true)
                                .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, command))
                                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                                        Components.translatable("effortlessbuildingexpanded.message.too_many_blocks.raise_hover", target, command)))));
            }
        }
        player.displayClientMessage(message, false);
    }

    private boolean validateBlockSet(Player player, BlockSet blocks) {

        if (blocks.isEmpty()) {
            SophisticatedBuilding.message(player, false, "effortlessbuildingexpanded.message.no_blocks");
            return false;
        }
        //Vanilla already handled the only block
        if (!blocks.hasUnskippedEntries()) return false;
        if (blocks.size() > ServerConfig.validation.maxBlocksPlacedAtOnce.get()) {
            tooManyBlocks(player, blocks.size());
            return false;
        }

        //Dont allow mixing breaking and placing blocks
        if (isMixedPlacingAndBreaking(blocks)) {
            SophisticatedBuilding.message(player, false, "effortlessbuildingexpanded.message.mixed_place_break");
            return false;
        }

        return true;
    }

    private boolean isMixedPlacingAndBreaking(BlockSet blocks) {

        //The first entry that is not skipped determines if we are breaking or placing
        Boolean breaking = null;
        for (BlockEntry block : blocks) {
            if (blocks.isSkipped(block)) continue;

            boolean blockBreaking = BlockUtilities.isNullOrAir(block.newBlockState);
            if (breaking == null) {
                breaking = blockBreaking;
            } else if (breaking != blockBreaking) {
                return true;
            }
        }

        return false;
    }

    private boolean validateBlockEntry(Player player, BlockEntry block, boolean breaking) {

        if (!player.level.isLoaded(block.blockPos)) return false;

        if (breaking && BlockUtilities.isNullOrAir(block.existingBlockState)) return false;

        //Like vanilla for every block use and break, in any game mode: spawn protection and world border
        //(operators bypass spawn protection) and adventure mode restrictions
        if (!player.level.mayInteract(player, block.blockPos)) return false;
        if (player instanceof ServerPlayer
                && ((ServerPlayer) player).blockActionRestricted(player.level, block.blockPos, ((ServerPlayer) player).gameMode.getGameModeForPlayer())) {
            return false;
        }

        return true;
    }
    
    public boolean isPlacingOrBreakingBlocks() {
        return isPlacingOrBreakingBlocks;
    }
}
