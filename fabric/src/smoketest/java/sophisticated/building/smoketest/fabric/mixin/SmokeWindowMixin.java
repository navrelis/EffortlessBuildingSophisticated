package sophisticated.building.smoketest.fabric.mixin;

import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sophisticated.building.smoketest.client.SmokeWindowHints;

/**
 * Smoke client only (harness mod, never in the release jar): the game window is created without taking the focus from
 * the user ({@link SmokeWindowHints}, set right before {@code Window#createWindow}
 * creates the SDL window; 26.3+, the static {@code Window#createGlfwWindow} until 26.2).
 */
@Mixin(Window.class)
abstract class SmokeWindowMixin {

    @Inject(method = "createWindow", at = @At("HEAD"))
    private void effortlessbuildingremastered_smoketest$createWithoutFocus(CallbackInfoReturnable<Long> cir) {
        SmokeWindowHints.beforeWindowCreation();
    }
}
