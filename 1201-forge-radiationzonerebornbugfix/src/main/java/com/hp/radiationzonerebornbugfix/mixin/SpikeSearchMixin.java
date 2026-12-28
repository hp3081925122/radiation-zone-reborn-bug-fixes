package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import java.util.List;
import net.mayoi.radiationzonereborn.entity.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(SoulBoneSpikeTickProcedure.class)
abstract class SpikeSearchMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/level/LevelAccessor;getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
    private static List<Entity> rzr$near(LevelAccessor level, Entity spike, AABB area) {
        if (level.isClientSide() || spike.isRemoved()) return List.of();
        // 最终中心距上限为双方半宽之和再加零点一五，候选框相交已经包含对方半宽。
        double r = 0.15 + spike.getBbWidth() * 0.5;
        AABB close = new AABB(spike.getX() - r, area.minY, spike.getZ() - r,
                spike.getX() + r, area.maxY, spike.getZ() + r);
        return level.getEntities(spike, close, e -> e instanceof LivingEntity);
    }
}
