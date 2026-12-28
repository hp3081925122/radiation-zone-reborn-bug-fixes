package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import java.util.List;
import java.util.function.Predicate;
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
        TallTallTallTallTallWalkingFumeshroomTickProcedure.class,
        GhostNailswordUseProcedure.class,
        PeatVesselDeathProcedure.class,
        IrrdiantDeathProcedure.class,
        HeadBoneWhenSpawnProcedure.class,
        IcebergBombHitBlockProcedure.class,
        IcebergBombHitEntityProcedure.class,
        RimeRodHitBlockProcedure.class,
        RimeRodHitEntityProcedure.class,
        SoulBoneSpawnTickProcedure.class
})
abstract class SpawnBatchMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/EntityType;spawn(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/MobSpawnType;)Lnet/minecraft/world/entity/Entity;"))
    private static Entity rzr$track(EntityType<?> type, ServerLevel level, BlockPos pos, MobSpawnType reason) {
        if (type == net.mayoi.radiationzonereborn.init.RadiationZoneRebornModEntities.SOUL_BONE_SPIKE.get()) {
            int limit = FixConfig.SPIKE_LIMIT.get();
            if (limit > 0 && SpawnLimits.full(level, type, pos, 16, limit)) return null;
        }
        return SpawnBatch.record(type.spawn(level, pos, reason));
    }

    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true, 
            target = "Lnet/minecraft/world/level/LevelAccessor;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;"))
    private static List<Entity> rzr$batch(LevelAccessor world, Class<Entity> type, AABB area, Predicate<Entity> filter) {
        return SpawnBatch.take(world, type, area, filter);
    }
}
