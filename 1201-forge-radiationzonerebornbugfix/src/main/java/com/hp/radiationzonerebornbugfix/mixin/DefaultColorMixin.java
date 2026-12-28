package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.MapTint;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.class)
abstract class DefaultColorMixin {
    @Inject(method = "defaultMapColor", at = @At("RETURN"), cancellable = true)
    private void rzr$defaultColor(CallbackInfoReturnable<MapColor> cir) {
        if ((Object)this instanceof MapTint tint) cir.setReturnValue(tint.rzr$tint(cir.getReturnValue()));
    }
}
