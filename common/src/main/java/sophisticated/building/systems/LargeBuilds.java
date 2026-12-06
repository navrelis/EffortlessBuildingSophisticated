package sophisticated.building.systems;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import sophisticated.building.ServerConfig;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.utilities.BlockEntry;
import sophisticated.building.utilities.BlockSet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Large placements, breaks, undos and redos (more blocks than {@code Memory.maxBlocksPerTick}) are applied in chunks over several
 * ticks instead of in one: the server shares {@code maxBlocksPerTick} blocks per tick between all running jobs, each
 * getting an equal part. The blocks a placement applied form one undo entry, added when it ends (finished, undo key,
 * logout, dimension change); an undo or redo hands its result to the other stack then, and what it did not reach
 * stays on its own stack. Jobs live in memory only. Server thread only.
 */
public class LargeBuilds {

    private final ServerBlockPlacer placer;
    private final List<Job> jobs = new ArrayList<>();
    //Which job goes first this tick (remainders of the shares go to it)
    private int turn = 0;

    LargeBuilds(ServerBlockPlacer placer) {
        this.placer = placer;
    }

    public enum Kind { PLACE, UNDO, REDO }

    private static final class Job {
        final Kind kind;
        final Player player;
        final ResourceKey<Level> dimension;
        final BlockSet blocks;
        final Iterator<BlockEntry> iterator;
        //What the job did (the new undo entry of a placement, the redo entry of an undo...) and what it could not do
        final BlockSet undoSet = new BlockSet();
        final BlockSet failed = new BlockSet();

        Job(Player player, BlockSet blocks, Kind kind) {
            this.kind = kind;
            this.player = player;
            this.dimension = player.level.dimension();
            this.blocks = blocks;
            this.iterator = blocks.iterator();
        }
    }

    /** Whether the player has a running job. */
    public boolean isRunning(Player player) {
        for (Job job : jobs) if (job.player == player) return true;
        return false;
    }

    public int runningCount() {
        return jobs.size();
    }

    void start(Player player, BlockSet blocks, Kind kind) {
        jobs.add(new Job(player, blocks, kind));
    }

    /** Once per server tick. */
    public void tick() {
        if (jobs.isEmpty()) return;
        int budget = Math.max(1, ServerConfig.memory.maxBlocksPerTick.get());
        List<Job> order = new ArrayList<>(jobs);
        Collections.rotate(order, -(turn++ % order.size()));
        int share = Math.max(1, budget / order.size());
        int extra = Math.max(0, budget - share * order.size());
        for (Job job : order) {
            if (job.player.isRemoved() || !job.player.isAlive() || job.player.level.dimension() != job.dimension) {
                end(job);
                continue;
            }
            int limit = share + (extra > 0 ? 1 : 0);
            if (extra > 0) extra--;
            if (step(job, limit)) end(job);
        }
    }

    //Applies up to limit blocks; true: the job has no blocks left
    private boolean step(Job job, int limit) {
        ServerBlockPlacer.Batch batch = placer.new Batch(job.player);
        try {
            for (int done = 0; done < limit && job.iterator.hasNext(); ) {
                BlockEntry block = job.iterator.next();
                if (job.blocks.isSkipped(block)) continue;
                done++;
                boolean ok;
                switch (job.kind) {
                	case PLACE:
                		ok = batch.apply(block, false); break;
                	case UNDO:
                		ok = batch.undo(block); break;
                	case REDO:
                		ok = batch.redo(block); break;
                		default:
                			throw new IllegalStateException(String.valueOf(job.kind));
                }
                (ok ? job.undoSet : job.failed).add(block);
            }
        } finally {
            batch.finish();
        }
        return !job.iterator.hasNext();
    }

    /** Undo key while a job runs: it stops, its blocks so far stay as one undo entry. False: no job. */
    public boolean cancel(Player player) {
        boolean any = false;
        for (Job job : new ArrayList<>(jobs)) {
            if (job.player == player) {
                end(job);
                any = true;
            }
        }
        return any;
    }

    /** Logout or dimension change: the jobs stop at once, before the undo history of the player is cleared. */
    public void stop(Player player) {
        cancel(player);
    }

    /** Server stop: jobs are not saved. */
    public void clear() {
        jobs.clear();
    }

    private void end(Job job) {
        jobs.remove(job);
        UndoRedo history = SophisticatedBuilding.UNDO_REDO;
        if (job.kind == Kind.PLACE) {
            history.addUndo(job.player, job.undoSet);
            return;
        }
        //Undo and redo: the entries not reached yet or not possible stay where they came from
        while (job.iterator.hasNext()) {
            BlockEntry block = job.iterator.next();
            if (!job.blocks.isSkipped(block)) job.failed.add(block);
        }
        if (job.kind == Kind.UNDO) {
            history.addRedo(job.player, job.undoSet);
            history.returnToUndo(job.player, job.failed);
        } else {
            history.addUndoKeepingRedo(job.player, job.undoSet);
            history.returnToRedo(job.player, job.failed);
        }
    }
}
