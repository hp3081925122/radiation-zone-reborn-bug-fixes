package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.procedures.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin({
        SummonManaBar2SpriteProcedure.class,
        SummonManaBar3SpriteProcedure.class
})
abstract class ManaSpriteMixin {
    @Inject(method = "execute", remap = false, at = @At("RETURN"), cancellable = true)
    private static void rzr$frame(CallbackInfoReturnable<Double> cir) {
        double frame = cir.getReturnValue();
        if (!Double.isFinite(frame) || frame < 0) cir.setReturnValue(0.0);
        else if (frame > 91) cir.setReturnValue(91.0);
    }
}
