package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.client.screens.DecayBarOverlay;
import net.mayoi.radiationzonereborn.procedures.DecayBarDisplayProcedure;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DecayBarOverlay.class)
abstract class DecayBarHudMixin {
    @Inject(method = "eventHandler", at = @At("HEAD"), cancellable = true, remap = false)
    private static void rzr$visible(CallbackInfo ci) {
        var player = Minecraft.getInstance().player;
        if (player == null || !DecayBarDisplayProcedure.execute(player.level(), player)) ci.cancel();
    }

    // 显示条件已在修改渲染状态前执行。
    @Redirect(method = "eventHandler", remap = false, at = @At(value = "INVOKE",
            target = "Lnet/mayoi/radiationzonereborn/procedures/DecayBarDisplayProcedure;execute(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/Entity;)Z"))
    private static boolean rzr$checked(LevelAccessor level, Entity entity) {
        return true;
    }
}
