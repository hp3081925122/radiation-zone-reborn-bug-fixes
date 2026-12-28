package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.block.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin({
        DustormHeadBlock.class,
        BlueDoorBlock.class
})
abstract class IdleBlockMixin extends Block {
    protected IdleBlockMixin(Properties properties) {
        super(properties);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos neighbor, boolean moving) {
        super.neighborChanged(state, level, pos, block, neighbor, moving);
        if (!level.isClientSide() && FixConfig.IDLE_TICKS.get()) level.scheduleTick(pos, this, 1);
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void rzr$idle(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (!FixConfig.IDLE_TICKS.get()) return;
        if (state.getBlock() instanceof BlueDoorBlock) {
            BlueDoorTickProcedure.execute(level, pos.getX(), pos.getY(), pos.getZ());
            ci.cancel();
        } else if (!level.hasNeighborSignal(pos)) ci.cancel();
    }
}
