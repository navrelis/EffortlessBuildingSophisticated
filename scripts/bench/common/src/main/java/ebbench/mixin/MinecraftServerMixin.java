package ebbench.mixin;

import ebbench.server.BenchServer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

/** Tick and task timing of the server (see BenchServer). */
@Mixin(MinecraftServer.class)
abstract class MinecraftServerMixin {
    @Unique
    private long ebbench$taskStart;

    @Inject(method = "tickServer", at = @At("HEAD"))
    private void ebbench$tickStart(BooleanSupplier hasTimeLeft, CallbackInfo ci) {
        BenchServer.onTickStart((MinecraftServer) (Object) this);
    }

    @Inject(method = "tickServer", at = @At("RETURN"))
    private void ebbench$tickEnd(BooleanSupplier hasTimeLeft, CallbackInfo ci) {
        BenchServer.onTickEnd();
    }

    @Inject(method = "doRunTask(Lnet/minecraft/server/TickTask;)V", at = @At("HEAD"))
    private void ebbench$taskStart(TickTask task, CallbackInfo ci) {
        ebbench$taskStart = System.nanoTime();
    }

    @Inject(method = "doRunTask(Lnet/minecraft/server/TickTask;)V", at = @At("RETURN"))
    private void ebbench$taskEnd(TickTask task, CallbackInfo ci) {
        BenchServer.onTaskTime(System.nanoTime() - ebbench$taskStart);
    }
}
