package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.entity.*;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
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
abstract class ProjectileDisplayMixin {
    @Inject(method = "getItem", at = @At("RETURN"), cancellable = true)
    private void rzr$display(CallbackInfoReturnable<ItemStack> cir) {
        cir.setReturnValue(cir.getReturnValue().copy());
    }
}
