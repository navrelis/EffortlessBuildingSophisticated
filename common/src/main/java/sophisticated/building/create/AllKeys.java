package sophisticated.building.create;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import org.lwjgl.sdl.SDLMouse;

public class AllKeys {

	public static boolean isKeyDown(int key) {
		return InputConstants.isKeyDown(key);
	}

	public static boolean isMouseButtonDown(int button) {
		// SDL buttons are numbered from 1 (left); the mouse state is a bit mask with bit (button - 1) per button
		return (SDLMouse.SDL_GetMouseState(null, null) & (1 << (button - 1))) != 0;
	}

	public static boolean ctrlDown() {
		return Minecraft.getInstance().hasControlDown();
	}

	public static boolean shiftDown() {
		return Minecraft.getInstance().hasShiftDown();
	}

	public static boolean altDown() {
		return Minecraft.getInstance().hasAltDown();
	}

}
