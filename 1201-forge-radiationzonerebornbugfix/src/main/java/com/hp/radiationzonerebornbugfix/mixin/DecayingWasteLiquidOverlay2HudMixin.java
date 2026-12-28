package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.client.screens.DecayingWasteLiquidOverlay2Overlay;
import net.mayoi.radiationzonereborn.procedures.DecayingWasteLiquidOverlay2DisplayProcedure;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DecayingWasteLiquidOverlay2Overlay.class)
abstract class DecayingWasteLiquidOverlay2HudMixin {
    @Inject(method = "eventHandler", at = @At("HEAD"), cancellable = true, remap = false)
    private static void rzr$visible(CallbackInfo ci) {
        var player = Minecraft.getInstance().player;
        if (player == null || !DecayingWasteLiquidOverlay2DisplayProcedure.execute(player.level(), player.getX(), player.getY(), player.getZ(), player)) ci.cancel();
    }

    // 显示条件已在修改渲染状态前执行。
    @Redirect(method = "eventHandler", remap = false, at = @At(value = "INVOKE",
            target = "Lnet/mayoi/radiationzonereborn/procedures/DecayingWasteLiquidOverlay2DisplayProcedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)Z"))
    private static boolean rzr$checked(LevelAccessor level, double x, double y, double z, Entity entity) {
        return true;
    }
}
