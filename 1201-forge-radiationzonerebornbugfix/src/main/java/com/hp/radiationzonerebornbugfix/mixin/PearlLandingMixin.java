package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin({
        RadiantPearlHitEntityProcedure.class,
        RadiantPearlHitBlockProcedure.class
})
abstract class PearlLandingMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/Entity;teleportTo(DDD)V"))
    private static void rzr$land(Entity traveler, double x, double y, double z) {
        if (!FixConfig.PEARL.get()) {
            traveler.teleportTo(x, y, z);
            return;
        }
        if (!(traveler.level() instanceof ServerLevel level) || !traveler.isAlive()) return;
        for (int up = 0; up <= 2; up++) {
            if (Landings.clear(level, traveler, x, y + up, z)) {
                traveler.teleportTo(x, y + up, z);
                return;
            }
        }
        Radiationzonerebornbugfix.LOG.debug("Blocked radiant pearl landing at {}, {}, {}", x, y, z);
    }

    // 玩家本身的传送方法已同步连接，第二次强制发送会把玩家重新放进障碍物。
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;teleport(DDDFF)V"))
    private static void rzr$single(ServerGamePacketListenerImpl connection, double x, double y, double z, float yaw, float pitch) {
        if (!FixConfig.PEARL.get()) connection.teleport(x, y, z, yaw, pitch);
    }
}
