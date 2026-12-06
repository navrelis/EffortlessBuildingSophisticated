package sophisticated.building.systems;

import java.util.Arrays;

/**
 * Decides whether the client preview has to be recomputed: only when one of its inputs changed (compared with
 * equals), when something asked for it (invalidate), or when the result is older than {@link #MAX_AGE_TICKS}
 * (inventory counts and other things that are not part of the inputs). Pure logic, no Minecraft classes.
 */
public final class PreviewCache {
    //Item counts in the inventory are not an input; they are rechecked this often
    public static final int MAX_AGE_TICKS = 10;

    private Object[] lastInputs;
    private int age;
    private boolean invalid = true;

    public void invalidate() {
        invalid = true;
    }

    /** Called once per tick with the current inputs; true when the preview must be recomputed (and remembers them). */
    public boolean shouldRecompute(Object... inputs) {
        age++;
        if (invalid || age >= MAX_AGE_TICKS || lastInputs == null || !Arrays.equals(lastInputs, inputs)) {
            lastInputs = inputs.clone();
            age = 0;
            invalid = false;
            return true;
        }
        return false;
    }
}
