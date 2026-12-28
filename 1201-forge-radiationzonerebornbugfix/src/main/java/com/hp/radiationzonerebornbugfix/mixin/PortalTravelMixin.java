package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(RadiationZonePortalInsideProcedure.class)
abstract class PortalTravelMixin {
    @Inject(method = "execute", remap = false, at = @At("HEAD"), cancellable = true)
    private static void rzr$gate(LevelAccessor world, Entity entity, CallbackInfo ci) {
        if (entity == null || !FixConfig.SAFE_PORTAL.get()) return;
        if (!(world instanceof ServerLevel level) || entity.isRemoved()) {
            ci.cancel();
        } else if (!(entity instanceof LivingEntity)) {
            // 非生物没有生命更新事件，原来的冷却永远不会递减。
            var tag = entity.getPersistentData();
            long now = level.getGameTime();
            if (tag.getLong("rzrbugfixPortalUntil") > now) {
                ci.cancel();
                return;
            }
            tag.remove("PortalCD");
            tag.putLong("rzrbugfixPortalUntil", now + 140);
        }
    }

    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/server/level/ServerPlayer;teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDFF)V"))
    private static void rzr$travel(ServerPlayer player, ServerLevel destination, double x, double y, double z, float yaw, float pitch) {
        Landings.travel(player, destination, x, y, z, yaw, pitch);
    }

    @Inject(method = "execute", remap = false, at = @At("RETURN"))
    private static void rzr$finish(LevelAccessor world, Entity entity, CallbackInfo ci) {
        if (entity instanceof ServerPlayer && FixConfig.SAFE_PORTAL.get()) entity.getPersistentData().remove("IsPortal");
    }
}
