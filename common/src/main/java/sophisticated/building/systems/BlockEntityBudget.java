package sophisticated.building.systems;

/**
 * Total bytes of block entity NBT one undo set may keep. Once spent, further entries keep no block entity data
 * (their undo restores the empty block, as before). Bounds the memory: without it 10000 blocks x 16 KB x the undo stack
 * would be gigabytes. Pure logic, no Minecraft classes.
 */
public final class BlockEntityBudget {
    public static final int MAX_BYTES_PER_BLOCK = 16384;
    public static final int MAX_BYTES_PER_OPERATION = 1024 * 1024;

    private int left = MAX_BYTES_PER_OPERATION;

    /** Takes {@code bytes} from the budget; false (and nothing taken) if the block is too big or the budget is spent. */
    public boolean tryTake(int bytes) {
        if (bytes > MAX_BYTES_PER_BLOCK || bytes > left) return false;
        left -= bytes;
        return true;
    }
}
