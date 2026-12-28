package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.procedures.GiantRatSpawnProcedure;
import net.mayoi.radiationzonereborn.procedures.WastelandVelociraptorSpawnProcedure;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({
        GiantRatSpawnProcedure.class,
        WastelandVelociraptorSpawnProcedure.class
})
abstract class SpawnCheckMixin {
    @Inject(method = "execute", at = @At("HEAD"), remap = false, cancellable = true)
    private static void rzr$height(LevelAccessor world, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        // 原条件把高度判断放在大范围搜索之后。
        if (y < 62.0) cir.setReturnValue(false);
    }
}
