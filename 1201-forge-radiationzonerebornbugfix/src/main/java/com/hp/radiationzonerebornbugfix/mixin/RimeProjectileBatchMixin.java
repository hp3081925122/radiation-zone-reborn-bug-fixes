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

@Mixin(RimeProjectileEntity.class)
abstract class RimeProjectileBatchMixin {
    @Redirect(method = "onHitBlock", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/mayoi/radiationzonereborn/procedures/RimeRodHitBlockProcedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)V"))
    private void rzr$onHitBlock(LevelAccessor world, double x, double y, double z, Entity entity, Entity immediatesourceentity) {
        if (!FixConfig.ISOLATE_SUMMONS.get()) {
            RimeRodHitBlockProcedure.execute(world, x, y, z, entity, immediatesourceentity);
            return;
        }
        try (SpawnBatch batch = new SpawnBatch()) {
            RimeRodHitBlockProcedure.execute(world, x, y, z, entity, immediatesourceentity);
        }
    }

    @Redirect(method = "onHitEntity", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/mayoi/radiationzonereborn/procedures/RimeRodHitEntityProcedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)V"))
    private void rzr$onHitEntity(LevelAccessor world, double x, double y, double z, Entity entity, Entity immediatesourceentity, Entity sourceentity) {
        if (!FixConfig.ISOLATE_SUMMONS.get()) {
            RimeRodHitEntityProcedure.execute(world, x, y, z, entity, immediatesourceentity, sourceentity);
            return;
        }
        try (SpawnBatch batch = new SpawnBatch()) {
            RimeRodHitEntityProcedure.execute(world, x, y, z, entity, immediatesourceentity, sourceentity);
        }
    }
}
