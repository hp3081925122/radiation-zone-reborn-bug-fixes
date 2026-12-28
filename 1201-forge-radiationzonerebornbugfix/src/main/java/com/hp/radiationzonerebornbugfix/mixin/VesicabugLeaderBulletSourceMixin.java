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
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(VesicabugLeaderBulletEntity.class)
abstract class VesicabugLeaderBulletSourceMixin {
    @Redirect(method = "onHitEntity", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/mayoi/radiationzonereborn/procedures/VesicabugLeaderBulletHitProcedure;execute(Lnet/minecraft/world/entity/Entity;)V"))
    private void rzr$owner(Entity victim, EntityHitResult hit) {
        Entity source = ((VesicabugLeaderBulletEntity)(Object)this).getOwner();
        if (FixConfig.COMBAT.get() && source != null) AttackEffectDecayProcedure.execute(source, victim, true, true, 6, 1, 60, "Attack");
        else VesicabugLeaderBulletHitProcedure.execute(victim);
    }
}
