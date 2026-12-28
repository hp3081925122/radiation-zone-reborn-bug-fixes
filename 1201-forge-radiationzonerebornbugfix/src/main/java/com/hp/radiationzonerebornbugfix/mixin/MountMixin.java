package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.entity.WastelandVelociraptorEntity;
import net.mayoi.radiationzonereborn.network.*;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({
        MountAttackMessage.class,
        MountSkill1Message.class,
        MountSkill2Message.class
})
abstract class MountMixin {
    @Inject(method = "pressAction", at = @At("HEAD"), cancellable = true, remap = false)
    private static void rzr$checkRider(Player player, int type, int pressedms, CallbackInfo ci) {
        if (player == null || !(player.getVehicle() instanceof WastelandVelociraptorEntity mount)
                || !mount.isAlive() || mount.getFirstPassenger() != player) ci.cancel();
    }
}
