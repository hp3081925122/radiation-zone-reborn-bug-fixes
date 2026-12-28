package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.client.screens.SummonManaOverlay;
import net.mayoi.radiationzonereborn.procedures.SummonManaDisplayProcedure;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SummonManaOverlay.class)
abstract class SummonManaHudMixin {
    @Inject(method = "eventHandler", at = @At("HEAD"), cancellable = true, remap = false)
    private static void rzr$visible(CallbackInfo ci) {
        var player = Minecraft.getInstance().player;
        if (player == null || !SummonManaDisplayProcedure.execute(player)) ci.cancel();
    }

    // 显示条件已在修改渲染状态前执行。
    @Redirect(method = "eventHandler", remap = false, at = @At(value = "INVOKE",
            target = "Lnet/mayoi/radiationzonereborn/procedures/SummonManaDisplayProcedure;execute(Lnet/minecraft/world/entity/Entity;)Z"))
    private static boolean rzr$checked(Entity entity) {
        return true;
    }
}
