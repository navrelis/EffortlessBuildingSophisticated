package sophisticated.building.systems;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import sophisticated.building.ServerConfig;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.network.message.BreakProgressPacket;
import sophisticated.building.platform.Services;
import sophisticated.building.utilities.BlockEntry;
import sophisticated.building.utilities.BlockSet;
import sophisticated.building.utilities.BlockUtilities;
import sophisticated.building.utilities.BreakPacing;
import sophisticated.building.utilities.BreakToolHelper;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Progressive breaking: a balanced survival break (or survival replace that mines) runs as one job over many ticks
 * instead of breaking everything at once. The first block breaks in the tick of the request, the rest follow from the
 * top down at the pace of {@link BreakPacing}; each block pays its own drops, durability and hunger, and is checked
 * (protection, changed block, tool) at its turn. One job per player; all blocks the job broke form one undo entry,
 * added when the job ends (finished, cancelled, stopped). Jobs live in memory only. Server thread only.
 */
public class ProgressiveBreak {

    private final ServerBlockPlacer placer;
    private final Map<UUID, Job> jobs = new LinkedHashMap<>();
    //Which job goes first this tick, so the server-wide limit is shared in turn
    private int turn = 0;

    ProgressiveBreak(ServerBlockPlacer placer) {
        this.placer = placer;
    }

    private static final class Job {
        final Player player;
        final ResourceKey<Level> dimension;
        final boolean placing;
        final List<BlockEntry> entries;
        //The state each block had at the request: a block that changed meanwhile is skipped
        final List<BlockState> expected;
        final double[] work;
        //The request's reach (largest axis distance); the job pauses beyond it plus BreakPacing.PAUSE_EXTRA_DISTANCE
        final int maxDistance;
        final BreakPacing.Pacer pacer;
        final BlockSet undoSet = new BlockSet();
        int index = 0;
        int done = 0;
        int pausedTicks = 0;
        boolean paused = false;
        int age = 0;

        Job(Player player, boolean placing, List<BlockEntry> entries, List<BlockState> expected, double[] work, int maxDistance, double rate) {
            this.player = player;
            this.dimension = player.level.dimension();
            this.placing = placing;
            this.entries = entries;
            this.expected = expected;
            this.work = work;
            this.maxDistance = maxDistance;
            this.pacer = new BreakPacing.Pacer(rate, work.length > 0 ? work[0] : 0);
        }
    }

    public boolean isRunning(Player player) {
        return jobs.containsKey(player.getUUID());
    }

    /** Number of running jobs (tests). */
    public int runningCount() {
        return jobs.size();
    }

    /**
     * Starts a job for the unskipped entries of {@code blocks} (a break request, or a survival placement that mines:
     * {@code placing}). Blocks that cannot be mined now (air for a break, no usable tool) are left out. Breaks the first
     * block at once.
     */
    void start(Player player, BlockSet blocks, boolean placing, int maxDistance) {
        Level level = player.level;
        List<BreakToolHelper.ToolSlot> candidates = BreakToolHelper.collectCandidates(player);
        int uses = BalancedBreaking.usesPerBlock(true);
        BlockPos first = blocks.firstPos;
        List<BlockEntry> entries = new ArrayList<>();
        for (BlockEntry block : blocks) {
            if (blocks.isSkipped(block)) continue;
            BlockState state = level.getBlockState(block.blockPos);
            if (placing ? !mines(block, state) : state.isAir()) {
                //A placement into air or over a replaceable block: placed in its turn, no mining
                if (placing) entries.add(block);
                continue;
            }
            if (BreakToolHelper.isImpossible(BreakToolHelper.selectTool(player, level, block.blockPos, state, candidates, uses))) continue;
            entries.add(block);
        }
        if (entries.isEmpty()) {
            if (!placing) SophisticatedBuilding.logTranslate(player, "", "effortlessbuildingexpanded.message.survival_break_nothing", "", true);
            return;
        }

        //Top-down, then nearest to the first click (BreakPacing.compare)
        BlockPos origin = first != null ? first : entries.get(0).blockPos;
        entries.sort((a, b) -> BreakPacing.compare(
                a.blockPos.getY(), (long) a.blockPos.distSqr(origin), a.blockPos.asLong(),
                b.blockPos.getY(), (long) b.blockPos.distSqr(origin), b.blockPos.asLong()));

        List<BlockState> expected = new ArrayList<>(entries.size());
        double[] work = new double[entries.size()];
        double total = 0;
        for (int i = 0; i < entries.size(); i++) {
            BlockEntry entry = entries.get(i);
            BlockState state = level.getBlockState(entry.blockPos);
            expected.add(state);
            if (!placing || mines(entry, state)) {
                BreakToolHelper.ToolSlot selected = BreakToolHelper.selectTool(player, level, entry.blockPos, state, candidates, uses);
                ItemStack tool = selected == null ? ItemStack.EMPTY : selected.get();
                work[i] = BreakToolHelper.balanceCost(level, entry.blockPos, state, tool);
            }
            total += work[i];
        }
        ServerConfig.BreakPacing config = ServerConfig.breakPacing;
        int ticks = BreakPacing.durationTicks(total, config.ticksPerUnit.get(), config.maxSeconds.get(), BalancedBreaking.upgradeFactor(player));
        Job job = new Job(player, placing, entries, expected, work, maxDistance, BreakPacing.rate(total, ticks));
        jobs.put(player.getUUID(), job);

        step(job, config.maxBlocksPerTickPerJob.get(), false);
        if (!jobs.containsKey(player.getUUID())) return;
        if (job.index >= job.entries.size()) {
            end(job, BreakProgressPacket.FINISHED, null);
        } else {
            sendProgress(job, BreakProgressPacket.RUNNING);
        }
    }

    //A placement entry has to mine the block in its way first (survival replace)
    private static boolean mines(BlockEntry entry, BlockState state) {
        return BlockUtilities.needsMining(state) && (entry.newBlockState == null || !state.is(entry.newBlockState.getBlock()));
    }

    /** Once per server tick. */
    public void tick() {
        if (jobs.isEmpty()) return;
        ServerConfig.BreakPacing config = ServerConfig.breakPacing;
        int serverLeft = config.maxBlocksPerTickServer.get();
        List<Job> order = new ArrayList<>(jobs.values());
        Collections.rotate(order, -(turn++ % order.size()));
        for (Job job : order) {
            Player player = job.player;
            if (player.isRemoved() || !player.isAlive() || player.level.dimension() != job.dimension) {
                end(job, BreakProgressPacket.STOPPED, null);
                continue;
            }
            //Creative or balanced breaking switched off: the rest breaks now, without pacing
            boolean flush = player.isCreative() || !BalancedBreaking.isEnabled(player.getServer());
            if (!flush) {
                BlockPos next = job.entries.get(job.index).blockPos;
                BlockPos center = player.blockPosition();
                long distance = Math.max(Math.abs((long) next.getX() - center.getX()),
                        Math.max(Math.abs((long) next.getY() - center.getY()), Math.abs((long) next.getZ() - center.getZ())));
                if (BreakPacing.tooFar(distance, job.maxDistance)) {
                    if (!job.paused) {
                        job.paused = true;
                        sendProgress(job, BreakProgressPacket.PAUSED);
                    }
                    if (++job.pausedTicks > BreakPacing.MAX_PAUSED_TICKS) {
                        end(job, BreakProgressPacket.STOPPED, "effortlessbuildingexpanded.message.balanced_stopped_too_far");
                    }
                    continue;
                }
                if (job.paused) {
                    job.paused = false;
                    job.pausedTicks = 0;
                    sendProgress(job, BreakProgressPacket.RUNNING);
                }
                job.pacer.tick();
            }

            int limit = flush ? Integer.MAX_VALUE : Math.min(config.maxBlocksPerTickPerJob.get(), serverLeft);
            int broken = step(job, limit, flush);
            if (!flush) serverLeft = Math.max(0, serverLeft - broken);
            if (!jobs.containsKey(player.getUUID())) continue;
            if (job.index >= job.entries.size()) {
                end(job, BreakProgressPacket.FINISHED, null);
            } else if (++job.age % BreakPacing.PROGRESS_INTERVAL_TICKS == 0) {
                sendProgress(job, BreakProgressPacket.RUNNING);
            }
        }
    }

    /** Breaks the blocks the job's credit covers, at most {@code limit}; all remaining ones when {@code flush}. Returns the blocks broken. */
    private int step(Job job, int limit, boolean flush) {
        Player player = job.player;
        Level level = player.level;
        boolean balanced = !flush;
        String stop = null;
        int broken = 0;
        ServerBlockPlacer.Batch batch = placer.new Batch(player);
        try {
            while (job.index < job.entries.size() && broken < limit) {
                int i = job.index;
                if (!flush && !job.pacer.canPay(job.work[i])) break;
                if (balanced && BreakPacing.tooHungryToGoOn(player.getFoodData().getFoodLevel())) {
                    stop = "effortlessbuildingexpanded.message.balanced_stopped_hunger";
                    break;
                }
                job.index++;
                BlockEntry entry = job.entries.get(i);
                if (!level.isLoaded(entry.blockPos)) continue;
                BlockState state = level.getBlockState(entry.blockPos);
                if (state != job.expected.get(i)) continue;
                if (!player.isCreative() && (job.placing ? mines(entry, state) : !state.isAir()) && batch.noTool(entry.blockPos, state, balanced)) {
                    //No tool left for this block: skip ahead to the next one that has one, or stop
                    int next = nextWithTool(job, batch, i + 1, balanced);
                    if (next < 0) {
                        stop = "effortlessbuildingexpanded.message.balanced_stopped_no_tool";
                        break;
                    }
                    job.index = next;
                    continue;
                }
                if (batch.apply(entry, balanced)) {
                    job.undoSet.add(entry);
                    job.done++;
                    broken++;
                    if (!flush) job.pacer.pay(job.work[i]);
                }
            }
        } finally {
            batch.finish();
        }
        if (stop != null) end(job, BreakProgressPacket.STOPPED, stop);
        return broken;
    }

    //The first entry from {@code from} that is no longer what the request saw or still has a usable tool; -1: none
    private static int nextWithTool(Job job, ServerBlockPlacer.Batch batch, int from, boolean balanced) {
        Level level = job.player.level;
        for (int i = from; i < job.entries.size(); i++) {
            BlockEntry entry = job.entries.get(i);
            if (!level.isLoaded(entry.blockPos)) continue;
            BlockState state = level.getBlockState(entry.blockPos);
            if (state != job.expected.get(i)) continue;
            if (job.placing && !mines(entry, state)) return i;
            if (!batch.noTool(entry.blockPos, state, balanced)) return i;
        }
        return -1;
    }

    /** Break key or undo key while a job runs: it stops, its broken blocks stay as one undo entry. False: no job. */
    public boolean cancel(Player player) {
        Job job = jobs.get(player.getUUID());
        if (job == null) return false;
        end(job, BreakProgressPacket.CANCELLED, "effortlessbuildingexpanded.message.balanced_cancelled");
        return true;
    }

    /** Logout or dimension change: the job stops at once, before the undo history of the player is cleared. */
    public void stop(Player player) {
        Job job = jobs.get(player.getUUID());
        if (job != null) end(job, BreakProgressPacket.STOPPED, null);
    }

    /** Server stop: jobs are not saved. */
    public void clear() {
        jobs.clear();
    }

    private void end(Job job, int state, @Nullable String messageKey) {
        jobs.remove(job.player.getUUID());
        SophisticatedBuilding.UNDO_REDO.addUndo(job.player, job.undoSet);
        if (job.player.isRemoved()) return;
        if (messageKey != null) {
            SophisticatedBuilding.message(job.player, true, messageKey, job.done, job.entries.size());
        } else if (state == BreakProgressPacket.FINISHED && job.done == 0 && !job.placing) {
            SophisticatedBuilding.logTranslate(job.player, "", "effortlessbuildingexpanded.message.survival_break_nothing", "", true);
        }
        sendProgress(job, state);
    }

    private static void sendProgress(Job job, int state) {
        if (!(job.player instanceof ServerPlayer)) return;
        ServerPlayer serverPlayer = (ServerPlayer) job.player;
        int ticksLeft = 0;
        if (state == BreakProgressPacket.RUNNING || state == BreakProgressPacket.PAUSED) {
            double remaining = 0;
            for (int i = job.index; i < job.work.length; i++) remaining += job.work[i];
            ticksLeft = BreakPacing.ticksLeft(remaining, job.pacer.credit(), job.pacer.rate());
        }
        Services.NETWORK.sendToPlayer(serverPlayer, new BreakProgressPacket(job.entries.size(), job.done, ticksLeft, state, job.placing));
    }
}
