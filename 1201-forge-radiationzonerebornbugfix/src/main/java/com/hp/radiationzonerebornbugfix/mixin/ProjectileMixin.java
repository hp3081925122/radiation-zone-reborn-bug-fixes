package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.FixConfig;
import net.mayoi.radiationzonereborn.entity.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.injection.Redirect;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({
        AberrantPotionProjectileEntity.class,
        DecayedTotemProjectileEntity.class,
        IcebergBombEntity.class,
        LittleDecayedStoneEntity.class,
        LittleFumeshroomEntity.class,
        PlayerSandBombEntity.class,
        RadianceCrystalProjectileEntity.class,
        RadiantPearlProjectileEntity.class,
        RadienBruteProjectileEntity.class,
        RimeProjectileEntity.class,
        SandBallEntity.class,
        SandBombEntity.class,
        SiltBallProjectileEntity.class,
        SiltBulletEntity.class,
        SoulBombEntity.class,
        SoulBoneSpawnEntity.class,
        SoulWaveEntity.class,
        TyrantEyeProjectiveEntity.class,
        VesicabugLeaderBulletEntity.class
})
abstract class ProjectileMixin {
    @Inject(method = "getPickupItem", at = @At("RETURN"), cancellable = true)
    private void rzr$pickup(CallbackInfoReturnable<ItemStack> cir) {
        cir.setReturnValue(cir.getReturnValue().copy());
    }

    @Redirect(method = "doPostHurtEffects", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;setArrowCount(I)V"))
    private void rzr$unstick(LivingEntity target, int remaining) {
        // 原版仅在服务端非穿透命中时增加插箭数。
        AbstractArrow arrow = (AbstractArrow)(Object)this;
        if (!arrow.level().isClientSide() && arrow.getPierceLevel() <= 0) target.setArrowCount(Math.max(0, remaining));
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void rzr$expire(CallbackInfo ci) {
        if (!FixConfig.SPEC.isLoaded()) return;
        int lifetime = FixConfig.PROJECTILE_LIFETIME.get();
        Entity projectile = (Entity)(Object)this;
        if (lifetime > 0 && projectile.tickCount >= lifetime && !projectile.level().isClientSide()) {
            projectile.discard();
            ci.cancel();
        }
    }
}
