package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import java.util.List;
import java.util.function.Predicate;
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

@Mixin(PeatVesselTickProcedure.class)
abstract class VesselHealingMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/level/LevelAccessor;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;"))
    private static List<Entity> rzr$allies(LevelAccessor level, Class<Entity> type, AABB box, Predicate<Entity> filter,
                                          LevelAccessor world, double x, double y, double z, Entity vessel) {
        if (!FixConfig.COMBAT.get()) return level.getEntitiesOfClass(type, box, filter);
        if (level.isClientSide()) return List.of();
        var owner = vessel instanceof TamableAnimal pet ? pet.getOwnerUUID() : null;
        var team = vessel.level().getScoreboard().getPlayersTeam(vessel.getStringUUID());
        return level.getEntitiesOfClass(type, box, e -> e != vessel && e instanceof LivingEntity living && living.isAlive()
                && living.getHealth() < living.getMaxHealth() && filter.test(e)
                && (owner != null && (owner.equals(e.getUUID()) || e instanceof TamableAnimal ally && owner.equals(ally.getOwnerUUID()))
                || team != null && team == vessel.level().getScoreboard().getPlayersTeam(e.getScoreboardName())));
    }
}
