package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.entity.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(SoulBoneSpawnTickProcedure.class)
abstract class BoneRingMixin {
    // 仅调整环形分支，直线重砸仍使用原角度和随机偏移。
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", ordinal = 0, target = "Ljava/lang/Math;cos(D)D"))
    private static double rzr$x(double angle, LevelAccessor level, double x, double y, double z, Entity giant, Entity shot) {
        return Math.cos(SpawnBatch.ringAngle(angle, shot, false));
    }

    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", ordinal = 0, target = "Ljava/lang/Math;sin(D)D"))
    private static double rzr$z(double angle, LevelAccessor level, double x, double y, double z, Entity giant, Entity shot) {
        return Math.sin(SpawnBatch.ringAngle(angle, shot, true));
    }
}
