package sophisticated.building.smoketest.client;

import org.lwjgl.sdl.SDLHints;
import sophisticated.building.smoketest.SmokeTest;

/**
 * SDL hints for the smoke client's game window, set by each loader's harness mixin (SmokeWindowMixin) right before the
 * window is created: the window does not take the focus when shown or raised, so a smoke run never takes the keyboard
 * focus from the user. An unfocused window never grabs the mouse; {@link ClientWindow} keeps it that way for the rest
 * of the run.
 */
public final class SmokeWindowHints {

    private SmokeWindowHints() {
    }

    public static void beforeWindowCreation() {
        if (!SmokeTest.isClientMode()) return;
        SDLHints.SDL_SetHint(SDLHints.SDL_HINT_WINDOW_ACTIVATE_WHEN_SHOWN, "0");
        SDLHints.SDL_SetHint(SDLHints.SDL_HINT_WINDOW_ACTIVATE_WHEN_RAISED, "0");
    }
}
