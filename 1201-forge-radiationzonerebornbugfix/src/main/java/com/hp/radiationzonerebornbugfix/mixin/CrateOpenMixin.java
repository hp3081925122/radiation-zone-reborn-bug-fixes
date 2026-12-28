package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.block.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({
        OldCrateBlock.class,
        BigOldCrateBlock.class,
        SnowyOldCrateBlock.class
})
abstract class CrateOpenMixin {
    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void rzr$open(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                          BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
        if (!(player instanceof ServerPlayer server)) return;
        if (!(level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity box) || !box.canOpen(server)) {
            cir.setReturnValue(InteractionResult.CONSUME);
            return;
        }
        // 由箱子按原版开箱流程解包战利品并提供可翻译或自定义的标题。
        NetworkHooks.openScreen(server, box, pos);
        cir.setReturnValue(InteractionResult.SUCCESS);
    }
}
