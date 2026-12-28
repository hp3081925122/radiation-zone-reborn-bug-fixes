package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.ClientPackets;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({
        DecayingWasteLiquidBucketRightClickBlockProcedure.class,
        DustormEyeRightClickBlockProcedure.class,
        FluorescentGelRightClickBlockProcedure.class,
        MagicSwordTick2Procedure.class,
        RadienBruteTickProcedure.class,
        RadienTickProcedure.class,
        SewageCheeseWheelRightClickBlockProcedure.class
})
abstract class GameModeMixin {
    @Inject(method = "getEntityGameType", at = @At("HEAD"), cancellable = true, remap = false)
    private static void rzr$mode(Entity entity, CallbackInfoReturnable<GameType> cir) {
        if (entity instanceof ServerPlayer server) cir.setReturnValue(server.gameMode.getGameModeForPlayer());
        else if (entity instanceof Player player && player.level().isClientSide()) cir.setReturnValue(ClientPackets.mode(player));
        else cir.setReturnValue(null);
    }
}
