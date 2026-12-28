package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.entity.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin({
        SoulBombWhenHitBlockProcedure.class,
        SoulBombWhenHitEntityProcedure.class
})
abstract class SoulBombTeamMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private static boolean rzr$team(Entity target, DamageSource source, float amount) {
        Entity caster = source.getEntity();
        if (FixConfig.COMBAT.get() && caster != null && (PetTargets.protectedTarget(caster, target)
                || caster.getTeam() != null && caster.isAlliedTo(target))) return false;
        return target.hurt(source, amount);
    }
}
