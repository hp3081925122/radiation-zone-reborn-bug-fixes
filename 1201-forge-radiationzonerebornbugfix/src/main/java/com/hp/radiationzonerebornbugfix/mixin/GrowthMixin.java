package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({
        FumeshroomBonemealUseProcedure.class,
        GhostFlowerUpdateProcedure.class,
        HangingWastethornUseProcedure.class,
        WalkingFumeshroomTickProcedure.class,
        FumeshroomTickProcedure.class,
        HangingWastethornPlantTickProcedure.class,
        FishTrapTickProcedure.class,
        GhostFlowerTickProcedure.class
})
abstract class GrowthMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/level/Level;sendBlockUpdated(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;I)V"))
    private static void rzr$counter(Level level, BlockPos pos, BlockState oldState, BlockState newState, int flags) {
        // 这些计数器只服务于服务端生长和渔获逻辑。
        var blockEntity = level.getBlockEntity(pos);
        if (blockEntity != null) blockEntity.setChanged();
        if (oldState != newState) level.sendBlockUpdated(pos, oldState, newState, flags);
    }
}
