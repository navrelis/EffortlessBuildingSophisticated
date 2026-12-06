package ebbench.mixin;

import ebbench.Bench;
import ebbench.client.BenchClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.main.GameConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void ebbench$start(GameConfig config, CallbackInfo ci) {
        if (Bench.isClientMode()) BenchClient.start();
    }

    @Inject(method = "runTick", at = @At("HEAD"))
    private void ebbench$frame(boolean renderLevel, CallbackInfo ci) {
        BenchClient.onFrame();
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void ebbench$tick(CallbackInfo ci) {
        BenchClient.onClientTick();
    }
}
