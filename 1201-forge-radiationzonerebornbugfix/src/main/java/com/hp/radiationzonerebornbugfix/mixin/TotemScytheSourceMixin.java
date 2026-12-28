package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.entity.*;
import net.mayoi.radiationzonereborn.item.*;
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

@Mixin(TotemScytheItem.class)
abstract class TotemScytheSourceMixin {
    @Redirect(method = "hurtEnemy", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/mayoi/radiationzonereborn/procedures/TotemScytheHitProcedure;execute(Lnet/minecraft/world/entity/Entity;)V"))
    private void rzr$owner(Entity victim, ItemStack stack, LivingEntity target, LivingEntity source) {
        if (FixConfig.COMBAT.get() && source != null) AttackEffectDecayProcedure.execute(source, victim, false, true, 0, 1, 120, "Attack");
        else TotemScytheHitProcedure.execute(victim);
    }
}
