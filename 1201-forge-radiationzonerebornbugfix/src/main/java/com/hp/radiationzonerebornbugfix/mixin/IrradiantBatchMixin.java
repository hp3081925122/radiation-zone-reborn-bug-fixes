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

@Mixin(IrradiantEntity.class)
abstract class IrradiantBatchMixin {
    @Redirect(method = "baseTick", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/mayoi/radiationzonereborn/procedures/IrradiantTickProcedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V"))
    private void rzr$baseTick(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!FixConfig.ISOLATE_SUMMONS.get()) {
            IrradiantTickProcedure.execute(world, x, y, z, entity);
            return;
        }
        try (SpawnBatch batch = new SpawnBatch()) {
            IrradiantTickProcedure.execute(world, x, y, z, entity);
        }
    }

    @Redirect(method = "die", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/mayoi/radiationzonereborn/procedures/IrrdiantDeathProcedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDD)V"))
    private void rzr$die(LevelAccessor world, double x, double y, double z) {
        if (!FixConfig.ISOLATE_SUMMONS.get()) {
            IrrdiantDeathProcedure.execute(world, x, y, z);
            return;
        }
        try (SpawnBatch batch = new SpawnBatch()) {
            IrrdiantDeathProcedure.execute(world, x, y, z);
        }
    }
}
