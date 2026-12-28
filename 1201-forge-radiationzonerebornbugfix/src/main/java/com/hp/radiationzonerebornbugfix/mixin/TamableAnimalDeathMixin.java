package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.entity.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin({
        AberrantWastelandScallopEntity.class,
        FumeshroomThrowerEntity.class,
        FumeshroomWarriorEntity.class,
        GentleDecayedGiantEntity.class,
        GentleSiltGiantEntity.class,
        HeavyFumeshroomEntity.class,
        PeatVesselEntity.class,
        SandstoneGolemEntity.class,
        WastelandVelociraptorEntity.class
})
abstract class TamableAnimalDeathMixin extends LivingEntity {
    @Unique private boolean rzr$deathHandled;

    protected TamableAnimalDeathMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void rzr$beginDeath(CallbackInfo ci) {
        if (dead || isRemoved()) ci.cancel();
        else rzr$deathHandled = false;
    }

    // 父类在死亡事件被取消时直接返回。只允许实际死亡的首次回调结算。
    @Inject(method = "die", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/world/entity/TamableAnimal;die(Lnet/minecraft/world/damagesource/DamageSource;)V"), cancellable = true)
    private void rzr$checkDeath(CallbackInfo ci) {
        if (!dead || rzr$deathHandled) {
            com.hp.radiationzonerebornbugfix.Radiationzonerebornbugfix.LOG.debug("Skipped unconfirmed or duplicate death for {}", getUUID());
            ci.cancel();
        } else rzr$deathHandled = true;
    }
}
