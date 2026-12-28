package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.FixConfig;
import com.hp.radiationzonerebornbugfix.SpawnLimits;
import net.mayoi.radiationzonereborn.init.RadiationZoneRebornModEntities;
import net.mayoi.radiationzonereborn.procedures.IceBergTickProcedure;
import net.mayoi.radiationzonereborn.procedures.IrradiantTickProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({
        IceBergTickProcedure.class,
        IrradiantTickProcedure.class
})
abstract class SummonMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/EntityType;spawn(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/MobSpawnType;)Lnet/minecraft/world/entity/Entity;"))
    private static Entity rzr$spawn(EntityType<?> type, ServerLevel world, BlockPos pos, MobSpawnType reason) {
        if (FixConfig.SPEC.isLoaded() && (type == RadiationZoneRebornModEntities.RIME.get()
                || type == RadiationZoneRebornModEntities.FLUORESCENCE.get())) {
            int limit = FixConfig.SUMMON_CAP.get();
            if (limit > 0 && SpawnLimits.full(world, type, pos, 16, limit)) return null;
        }
        return com.hp.radiationzonerebornbugfix.SpawnBatch.record(type.spawn(world, pos, reason));
    }
}
