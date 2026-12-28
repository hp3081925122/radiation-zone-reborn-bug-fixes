package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.network.RadiationZoneRebornModVariables;
import net.mayoi.radiationzonereborn.procedures.WastelandVelociraptorSpawnProcedure;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WastelandVelociraptorSpawnProcedure.class)
abstract class RaptorSpawnMixin {
    @Inject(method = "execute", at = @At("HEAD"), remap = false, cancellable = true)
    private static void rzr$progress(LevelAccessor world, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        if (!RadiationZoneRebornModVariables.WorldVariables.get(world).WastelandsTyrantDeath) cir.setReturnValue(false);
    }
}
