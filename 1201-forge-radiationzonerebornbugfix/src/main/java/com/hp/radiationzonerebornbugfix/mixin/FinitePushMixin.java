package com.hp.radiationzonerebornbugfix.mixin;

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

@Mixin({
        MagicSwordMeleeAttackProcedure.class,
        DecayedStoneHammerHitProcedure.class,
        DecayedTotemTickProcedure.class,
        MeleeAttackProcedure.class,
        WastelandsTyrantTickProcedure.class,
        GiantrockGolemTickProcedure.class,
        SedisilverGolemTickProcedure.class,
        HardrockBeastTickProcedure.class
})
abstract class FinitePushMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/Entity;push(DDD)V"))
    private static void rzr$push(Entity target, double x, double y, double z) {
        if (Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z)) target.push(x, y, z);
    }
}
