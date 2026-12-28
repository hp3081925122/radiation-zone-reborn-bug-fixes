package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import java.util.List;
import net.mayoi.radiationzonereborn.entity.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin({
        SiltBulletWhenHitBlockProcedure.class,
        SiltBulletWhenHitEntityProcedure.class
})
abstract class SiltSplashMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/level/LevelAccessor;getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
    private static List<Entity> rzr$targets(LevelAccessor world, Entity shooter, AABB box) {
        if (world.isClientSide()) return List.of();
        if (!FixConfig.COMBAT.get()) return world.getEntities(shooter, box);
        return world.getEntities(shooter, box, e -> e instanceof LivingEntity && !PetTargets.protectedTarget(shooter, e)
                && (shooter.getTeam() == null || !shooter.isAlliedTo(e)));
    }
}
