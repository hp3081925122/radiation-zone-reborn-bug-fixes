package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.potion.AberrantMobEffect;
import net.mayoi.radiationzonereborn.procedures.AberrantEndProcedure;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
abstract class EffectRemovalMixin {
    @Inject(method = "onEffectRemoved", at = @At("RETURN"))
    private void rzr$expiry(MobEffectInstance effect, CallbackInfo ci) {
        if (effect.getDuration() != 0 || !(effect.getEffect() instanceof AberrantMobEffect)) return;
        LivingEntity entity = (LivingEntity)(Object)this;
        if (!entity.level().isClientSide() && entity.isAlive() && !entity.isRemoved()) {
            AberrantEndProcedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ(), entity);
        }
    }
}
