package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(SandstoneWitherTickProcedure.class)
abstract class WitherMotionMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/nbt/CompoundTag;putDouble(Ljava/lang/String;D)V"))
    private static void rzr$rush(CompoundTag tag, String key, double value) {
        tag.putDouble(key, Double.isFinite(value) ? value : 0.0);
    }

    // 第四处为贴身击退，第五处为配置控制的反弹。两者均可能与中心重合。
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true, ordinal = 4,
            target = "Lnet/minecraft/world/entity/Entity;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
    private static void rzr$bounce(Entity target, Vec3 movement) {
        if (FixConfig.BOSS_RULES.get() && !(target instanceof Projectile)) return;
        if (Double.isFinite(movement.lengthSqr())) target.setDeltaMovement(movement);
        else Radiationzonerebornbugfix.LOG.debug("Ignored invalid sandstone wither reflection for {}", target.getUUID());
    }

    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true, ordinal = 3,
            target = "Lnet/minecraft/world/entity/Entity;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
    private static void rzr$repel(Entity target, Vec3 movement) {
        if (Double.isFinite(movement.lengthSqr())) target.setDeltaMovement(movement);
    }
}
