package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.entity.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(WastelandsTyrantEntity.class)
abstract class TyrantImmunityMixin {
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void rzr$beforePhase(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (!FixConfig.BOSS_RULES.get()) return;
        var boss = (WastelandsTyrantEntity)(Object)this;
        if (source.is(DamageTypes.FALL) || source.is(DamageTypes.DROWN)
                || boss.getEntityData().get(WastelandsTyrantEntity.DATA_phase) == 2
                && (source.is(DamageTypes.IN_FIRE) || source.is(DamageTypes.ON_FIRE)
                || source.getEntity() != null && boss.distanceToSqr(source.getEntity()) > 400.0)) {
            cir.setReturnValue(false);
        }
    }
}
