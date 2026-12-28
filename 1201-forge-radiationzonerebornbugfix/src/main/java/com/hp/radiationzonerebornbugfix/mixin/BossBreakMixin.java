package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.ForgeEventFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin({
        SandstoneWitherHurtProcedure.class,
        SandstoneWitherTickProcedure.class,
        SedisilverCalamityBreakProcedure.class,
        WastelandsTyrantBreakProcedure.class
})
abstract class BossBreakMixin {
    // 旧过程先用空方块实体掉落，再无掉落破坏。改为由世界从同一位置读取真实方块实体。
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/level/block/Block;dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;)V"))
    private static void rzr$defer(BlockState state, LevelAccessor world, BlockPos pos, BlockEntity blockEntity) {
        if (!FixConfig.BOSS_RULES.get()) Block.dropResources(state, world, pos, blockEntity);
    }

}
