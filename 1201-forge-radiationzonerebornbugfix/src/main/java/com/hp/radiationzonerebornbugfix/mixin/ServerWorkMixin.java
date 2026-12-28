package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.QueueLifecycle;
import com.hp.radiationzonerebornbugfix.Radiationzonerebornbugfix;
import it.unimi.dsi.fastutil.ints.IntObjectPair;
import java.util.PriorityQueue;
import java.util.Queue;
import net.mayoi.radiationzonereborn.RadiationZoneRebornMod;
import net.minecraft.server.TickTask;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RadiationZoneRebornMod.class)
abstract class ServerWorkMixin {
    @Shadow(remap = false) @Final private static Queue<IntObjectPair<Runnable>> workToBeScheduled;
    @Shadow(remap = false) @Final private static PriorityQueue<TickTask> workQueue;

    @Inject(method = "queueServerWork", at = @At("HEAD"), remap = false, cancellable = true)
    private static void rzr$requireServer(int delay, Runnable task, CallbackInfo ci) {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || !server.isSameThread() || task == null) ci.cancel();
    }

    @Inject(method = "<clinit>", at = @At("TAIL"), remap = false)
    private static void rzr$bind(CallbackInfo ci) {
        QueueLifecycle.bind(workToBeScheduled, workQueue);
    }

    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/TickTask;run()V"), remap = false)
    private void rzr$runTask(TickTask task) {
        try {
            task.run();
        } catch (RuntimeException error) {
            Radiationzonerebornbugfix.LOG.error("Radiation Zone delayed task failed", error);
        }
    }
}
