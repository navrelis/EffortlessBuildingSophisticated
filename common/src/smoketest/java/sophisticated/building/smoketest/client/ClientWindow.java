package sophisticated.building.smoketest.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.sounds.SoundSource;
import org.lwjgl.sdl.SDLEvents;
import org.lwjgl.sdl.SDLMouse;
import org.lwjgl.sdl.SDLVideo;
import org.lwjgl.sdl.SDL_Rect;
import sophisticated.building.smoketest.SmokeTest;

import java.lang.reflect.Field;
import java.nio.IntBuffer;

/**
 * Keeps a smoke client out of the way and undisturbed: muted (master volume 0, in memory only), moved to the first
 * display that is not the primary one (left in place with a single display), deaf to real keyboard and mouse input
 * (SDL no longer queues its input events, see {@link #detachInput}), so clicking into the window cannot move the player
 * or change a selection mid-run, and never touching the user's OS cursor (see {@link #keepOffTheCursor}). The harness
 * drives the game without any of them. Must run on the client (main) thread.
 */
final class ClientWindow {

    /** Input, drop and focus events: SDL drops them instead of queueing them for the game's event loop (26.3+). */
    private static final int[] INPUT_EVENTS = {
            SDLEvents.SDL_EVENT_KEY_DOWN, SDLEvents.SDL_EVENT_KEY_UP, SDLEvents.SDL_EVENT_TEXT_EDITING,
            SDLEvents.SDL_EVENT_TEXT_INPUT, SDLEvents.SDL_EVENT_MOUSE_MOTION, SDLEvents.SDL_EVENT_MOUSE_BUTTON_DOWN,
            SDLEvents.SDL_EVENT_MOUSE_BUTTON_UP, SDLEvents.SDL_EVENT_MOUSE_WHEEL, SDLEvents.SDL_EVENT_DROP_FILE,
            SDLEvents.SDL_EVENT_DROP_TEXT, SDLEvents.SDL_EVENT_DROP_BEGIN, SDLEvents.SDL_EVENT_DROP_COMPLETE,
            SDLEvents.SDL_EVENT_DROP_POSITION, SDLEvents.SDL_EVENT_WINDOW_MOUSE_ENTER,
            SDLEvents.SDL_EVENT_WINDOW_MOUSE_LEAVE,
            // Focus changes must not reach the game: an active window grabs the mouse (below)
            SDLEvents.SDL_EVENT_WINDOW_FOCUS_GAINED, SDLEvents.SDL_EVENT_WINDOW_FOCUS_LOST};

    private ClientWindow() {
    }

    private static void detachInput() {
        for (int type : INPUT_EVENTS) {
            SDLEvents.SDL_SetEventEnabled(type, false);
        }
    }

    /**
     * The game grabs the mouse ({@code MouseHandler#grabMouse}: hidden, captured cursor warped to the window centre
     * through {@code InputConstants.grabMouse} -> {@code SDL_WarpMouseInWindow} + {@code SDL_SetWindowRelativeMouseMode})
     * whenever no screen is open and the window is active, e.g. on joining the world and after every screen closes, and
     * releases it (warping it again) when a screen opens. {@code grabMouse} does nothing while
     * {@code Minecraft#isWindowActive()} ({@code Window#isFocused()}) is false, and {@code releaseMouse} nothing while
     * the mouse is not grabbed. So: the window is marked inactive for good (its focus events are gone, see
     * {@link #detachInput}), a grab that already happened is undone without moving the cursor, and the window can no
     * longer take the focus ({@code SDL_SetWindowFocusable(false)}; on Windows {@code WS_EX_NOACTIVATE}), so neither a
     * click into it nor showing it takes the focus from the user. The harness moves the game's own pointer
     * ({@code MouseHandler#xpos/ypos}) and calls the input handlers directly, which never touches the OS cursor.
     */
    static String keepOffTheCursor(Minecraft mc) {
        long window = mc.getWindow().handle();
        setField(com.mojang.blaze3d.platform.Window.class, mc.getWindow(), "focused", false);
        if (mc.mouseHandler.isMouseGrabbed()) {
            setField(MouseHandler.class, mc.mouseHandler, "mouseGrabbed", false);
            if (window != 0) SDLMouse.SDL_SetWindowRelativeMouseMode(window, false);
        }
        if (window == 0) return "window inactive";
        if (SDLVideo.SDL_SetWindowFocusable(window, false)) {
            return "window inactive, cannot be focused, mouse never grabbed";
        }
        return "window inactive, mouse never grabbed";
    }

    private static void setField(Class<?> owner, Object target, String name, boolean value) {
        try {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            field.setBoolean(target, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(owner.getSimpleName() + "#" + name + " (the harness keeps the OS cursor free through it)", e);
        }
    }

    static String muteAndMoveAside(Minecraft mc) {
        mc.options.getSoundSourceOptionInstance(SoundSource.MASTER).set(0.0);

        long window = mc.getWindow().handle();
        detachInput();
        String cursor = keepOffTheCursor(mc);
        int primary = SDLVideo.SDL_GetPrimaryDisplay();
        IntBuffer displays = SDLVideo.SDL_GetDisplays();
        if (window == 0 || primary == 0 || displays == null) return "muted, input detached, " + cursor + "; no display information";

        try (SDL_Rect primaryBounds = SDL_Rect.malloc(); SDL_Rect bounds = SDL_Rect.malloc()) {
            SDLVideo.SDL_GetDisplayUsableBounds(primary, primaryBounds);
            for (int i = 0; i < displays.limit(); i++) {
                int display = displays.get(i);
                if (display == primary) continue;
                if (!SDLVideo.SDL_GetDisplayUsableBounds(display, bounds)) continue;
                if (bounds.x() == primaryBounds.x() && bounds.y() == primaryBounds.y()) continue;
                SDLVideo.SDL_SetWindowPosition(window, bounds.x() + 40, bounds.y() + 40);
                String result = "muted, input detached, " + cursor + "; window moved to display " + SDLVideo.SDL_GetDisplayName(display)
                        + " at " + (bounds.x() + 40) + "," + (bounds.y() + 40);
                SmokeTest.LOGGER.info("Smoke client {}", result);
                return result;
            }
        }
        String result = "muted, input detached, " + cursor + "; single display, window left in place";
        SmokeTest.LOGGER.info("Smoke client {}", result);
        return result;
    }
}
