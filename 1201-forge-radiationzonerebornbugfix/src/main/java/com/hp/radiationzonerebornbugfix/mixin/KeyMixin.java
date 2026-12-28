package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.network.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({
        MountAttackMessage.class,
        MountSkill1Message.class,
        MountSkill2Message.class,
        RecyclingMagicSwordsMessage.class
})
abstract class KeyMixin {
    @Inject(method = "pressAction", at = @At("HEAD"), cancellable = true, remap = false)
    private static void rzr$checkPlayer(Player player, int type, int pressedms, CallbackInfo ci) {
        if (player == null || type != 0 || pressedms != 0 || !player.isAlive() || player.isSpectator()
                || player instanceof ServerPlayer server && (server.connection == null || !server.connection.connection.isConnected())) ci.cancel();
    }
}
