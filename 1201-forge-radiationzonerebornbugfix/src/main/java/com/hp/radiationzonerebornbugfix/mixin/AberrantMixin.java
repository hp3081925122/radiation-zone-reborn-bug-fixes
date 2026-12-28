package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.potion.AberrantMobEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AberrantMobEffect.class)
abstract class AberrantMixin {
    @Inject(method = "removeAttributeModifiers", cancellable = true, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/mayoi/radiationzonereborn/procedures/AberrantEndProcedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V"))
    private void rzr$separateExpiry(CallbackInfo ci) {
        // 父类已完成属性清理，到期结算改在仍能取得本次效果时长的位置处理。
        ci.cancel();
    }
}
