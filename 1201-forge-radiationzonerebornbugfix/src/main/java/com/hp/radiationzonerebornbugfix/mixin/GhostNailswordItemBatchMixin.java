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

@Mixin(GhostNailswordItem.class)
abstract class GhostNailswordItemBatchMixin {
    @Redirect(method = "hurtEnemy", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/mayoi/radiationzonereborn/procedures/GhostNailswordUseProcedure;execute(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V"))
    private void rzr$hurtEnemy(LevelAccessor world, Entity entity, Entity sourceentity, ItemStack itemstack) {
        if (!FixConfig.ISOLATE_SUMMONS.get()) {
            GhostNailswordUseProcedure.execute(world, entity, sourceentity, itemstack);
            return;
        }
        try (SpawnBatch batch = new SpawnBatch()) {
            GhostNailswordUseProcedure.execute(world, entity, sourceentity, itemstack);
        }
    }
}
