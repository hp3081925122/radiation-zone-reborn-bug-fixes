package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.procedures.WalkingFumeshroomTickProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WalkingFumeshroomTickProcedure.class)
abstract class PlantingMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void rzr$server(LevelAccessor world, double x, double y, double z, Entity entity, CallbackInfo ci) {
        if (world.isClientSide()) ci.cancel();
    }
}
