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

@Mixin(HeadBoneEntity.class)
abstract class HeadBoneBatchMixin {
    @Redirect(method = "finalizeSpawn", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/mayoi/radiationzonereborn/procedures/HeadBoneWhenSpawnProcedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V"))
    private void rzr$finalizeSpawn(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!FixConfig.ISOLATE_SUMMONS.get()) {
            HeadBoneWhenSpawnProcedure.execute(world, x, y, z, entity);
            return;
        }
        try (SpawnBatch batch = new SpawnBatch()) {
            HeadBoneWhenSpawnProcedure.execute(world, x, y, z, entity);
        }
    }
}
