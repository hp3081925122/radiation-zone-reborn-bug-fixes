package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.init.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
        DecayingWasteLiquidBucketRightClickBlockProcedure.class,
        FluorescentGelRightClickBlockProcedure.class,
        SewageCheeseWheelRightClickBlockProcedure.class,
        RadioactiveFlameRightClickProcedure.class
})
abstract class PlacementBoundsMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/level/LevelAccessor;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private static boolean rzr$place(LevelAccessor world, BlockPos pos, BlockState state, int flags) {
        if (!FixConfig.INTERACTIONS.get()) return world.setBlock(pos, state, flags);
        if (!(world instanceof ServerLevel level) || !level.isInWorldBounds(pos) || !level.hasChunkAt(pos)
                || !level.getWorldBorder().isWithinBounds(pos)) return false;
        BlockState old = level.getBlockState(pos);
        if (old.hasBlockEntity() || old.getDestroySpeed(level, pos) < 0 && !(old.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock)) return false;
        return level.setBlock(pos, state, flags);
    }
}
