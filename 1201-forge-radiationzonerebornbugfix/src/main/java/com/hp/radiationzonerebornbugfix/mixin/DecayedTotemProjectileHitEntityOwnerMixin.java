package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(DecayedTotemProjectileHitEntityProcedure.class)
abstract class DecayedTotemProjectileHitEntityOwnerMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE",
            target = "Lnet/mayoi/radiationzonereborn/procedures/AttackEffectDecayProcedure;execute(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;ZZDDDLjava/lang/String;)V"))
    private static void rzr$source(Entity original, Entity target, boolean decay, boolean effect, double amount, double amplifier,
                                  double duration, String kind, LevelAccessor world, Entity hit, Entity shot) {
        Entity owner = shot instanceof Projectile projectile ? projectile.getOwner() : null;
        AttackEffectDecayProcedure.execute(FixConfig.COMBAT.get() && owner != null ? owner : original,
                target, decay, effect, amount, amplifier, duration, kind);
    }
}
