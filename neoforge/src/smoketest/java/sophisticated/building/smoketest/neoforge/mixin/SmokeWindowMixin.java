package sophisticated.building.smoketest.neoforge.mixin;

import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sophisticated.building.smoketest.client.SmokeWindowHints;

/**
 * Smoke client only (harness mod, never in the release jar): the game window is created without taking the focus from
 * the user ({@link SmokeWindowHints}, set right before {@code Window#createWindow} creates the SDL window). The smoke client
 * task turns FML's early loading window off (config/fml.toml earlyWindowControl = false, ../gradle/smoketest.gradle):
 * FML then has no EarlyLoadingScreenController window to take over, and the vanilla {@code Window#createWindow}
 * creates the window (26.3+; the static {@code Window#createGlfwWindow} on 26.1 to 26.2).
 */
@Mixin(Window.class)
abstract class SmokeWindowMixin {

    @Inject(method = "createWindow", at = @At("HEAD"))
    private void effortlessbuildingremastered_smoketest$createWithoutFocus(CallbackInfoReturnable<Long> cir) {
        SmokeWindowHints.beforeWindowCreation();
    }
}
