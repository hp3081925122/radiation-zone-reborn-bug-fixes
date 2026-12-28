package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.ArmorGeneration;
import net.minecraft.client.model.geom.EntityModelSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityModelSet.class)
abstract class ModelReloadMixin {
    @Inject(method = "onResourceManagerReload", at = @At("RETURN"))
    private void rzr$invalidate(CallbackInfo ci) {
        ArmorGeneration.current++;
    }
}
