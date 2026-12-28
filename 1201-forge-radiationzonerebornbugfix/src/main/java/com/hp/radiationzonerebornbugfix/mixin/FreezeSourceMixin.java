package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.entity.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin({
        GentleRimeTickProcedure.class,
        RimeTickProcedure.class,
        IceBergTickProcedure.class
})
abstract class FreezeSourceMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/level/LevelAccessor;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private static boolean rzr$freeze(LevelAccessor world, BlockPos pos, BlockState next, int flags) {
        if (!(world instanceof ServerLevel level) || !level.hasChunkAt(pos) || level.isOutsideBuildHeight(pos)
                || !level.getWorldBorder().isWithinBounds(pos)) return false;
        BlockState source = level.getBlockState(pos);
        if (!source.getFluidState().isSource() || !source.is(next.is(Blocks.OBSIDIAN) ? Blocks.LAVA : Blocks.WATER)) return false;
        return level.setBlock(pos, next, flags);
    }
}
