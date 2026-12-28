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
import net.minecraftforge.eventbus.api.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(RightClickEntityProcedure.class)
abstract class OffhandDecayMixin {
    @Redirect(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/InteractionResult;", remap = false, at = @At(value = "INVOKE",
            target = "Lnet/mayoi/radiationzonereborn/procedures/AttackEffectDecayProcedure;execute(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;ZZDDDLjava/lang/String;)V"))
    private static void rzr$attacker(Entity original, Entity victim, boolean decay, boolean effect, double amount,
                                     double amplifier, double duration, String kind, Event event, LevelAccessor world,
                                     double x, double y, double z, Entity target, Entity source) {
        AttackEffectDecayProcedure.execute(FixConfig.COMBAT.get() ? source : original, victim, decay, effect, amount, amplifier, duration, kind);
    }
}
