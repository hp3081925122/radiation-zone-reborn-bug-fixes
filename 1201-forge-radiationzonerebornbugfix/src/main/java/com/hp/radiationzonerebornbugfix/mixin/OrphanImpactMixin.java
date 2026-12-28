package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.Radiationzonerebornbugfix;
import net.mayoi.radiationzonereborn.entity.*;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin({
        IcebergBombEntity.class,
        PlayerSandBombEntity.class,
        RadiantPearlProjectileEntity.class,
        RimeProjectileEntity.class,
        SandBombEntity.class,
        SiltBulletEntity.class,
        SoulBombEntity.class
})
abstract class OrphanImpactMixin {
    // 命中过程依赖发射者。失主且被盾牌或免疫目标弹回时，仍按原规则结束本次飞行。
    @Inject(method = "onHitEntity", at = @At("RETURN"))
    private void rzr$finishImpact(CallbackInfo ci) {
        AbstractArrow shot = (AbstractArrow)(Object)this;
        if (!shot.level().isClientSide() && !shot.isRemoved() && shot.getOwner() == null) {
            Radiationzonerebornbugfix.LOG.debug("Discarded ownerless projectile {} after entity impact", shot.getUUID());
            shot.discard();
        }
    }
}
