package sophisticated.building;

import org.junit.jupiter.api.Test;
import sophisticated.building.systems.PreviewCache;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PreviewCacheTest {

    //Inputs in the order BuilderChain.previewInputs uses (position, look, item, count, hit, mode, options, settings, modifiers)
    private static Object[] inputs() {
        return new Object[]{"pos", "look", "stone", 64, "hitPos", "UP", "LINE", "options", "replace", "modifiers"};
    }

    @Test
    void firstCallComputes() {
        assertTrue(new PreviewCache().shouldRecompute(inputs()));
    }

    @Test
    void sameInputsDoNotRecompute() {
        PreviewCache cache = new PreviewCache();
        cache.shouldRecompute(inputs());
        assertFalse(cache.shouldRecompute(inputs()));
        assertFalse(cache.shouldRecompute(inputs()));
    }

    @Test
    void everySingleInputChangeRecomputes() {
        for (int i = 0; i < inputs().length; i++) {
            PreviewCache cache = new PreviewCache();
            cache.shouldRecompute(inputs());
            Object[] changed = inputs();
            changed[i] = "changed";
            assertTrue(cache.shouldRecompute(changed), "input " + i);
            assertFalse(cache.shouldRecompute(changed), "input " + i + " is remembered");
        }
    }

    @Test
    void nullInputsAreCompared() {
        PreviewCache cache = new PreviewCache();
        cache.shouldRecompute((Object) null);
        assertFalse(cache.shouldRecompute((Object) null));
        assertTrue(cache.shouldRecompute("hit"));
    }

    @Test
    void invalidateRecomputes() {
        PreviewCache cache = new PreviewCache();
        cache.shouldRecompute(inputs());
        cache.invalidate();
        assertTrue(cache.shouldRecompute(inputs()));
        assertFalse(cache.shouldRecompute(inputs()));
    }

    @Test
    void oldResultIsRecomputedForInventoryCounts() {
        PreviewCache cache = new PreviewCache();
        cache.shouldRecompute(inputs());
        for (int i = 1; i < PreviewCache.MAX_AGE_TICKS; i++) assertFalse(cache.shouldRecompute(inputs()), "tick " + i);
        assertTrue(cache.shouldRecompute(inputs()));
    }
}
