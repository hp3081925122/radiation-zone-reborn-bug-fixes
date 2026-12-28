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

@Mixin(SoulBoneSpawnEntity.class)
abstract class SoulBoneSpawnBatchMixin {
    @Redirect(method = "tick", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/mayoi/radiationzonereborn/procedures/SoulBoneSpawnTickProcedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)V"))
    private void rzr$tick(LevelAccessor world, double x, double y, double z, Entity entity, Entity immediatesourceentity) {
        if (entity == null && !world.isClientSide()) {
            if (immediatesourceentity.tickCount > 20) immediatesourceentity.discard();
            return;
        }
        if (!FixConfig.ISOLATE_SUMMONS.get()) {
            SoulBoneSpawnTickProcedure.execute(world, x, y, z, entity, immediatesourceentity);
            return;
        }
        try (SpawnBatch batch = new SpawnBatch()) {
            SoulBoneSpawnTickProcedure.execute(world, x, y, z, entity, immediatesourceentity);
        }
    }
}
