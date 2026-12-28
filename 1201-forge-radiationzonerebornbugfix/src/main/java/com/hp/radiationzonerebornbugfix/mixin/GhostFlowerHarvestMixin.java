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
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(GhostFlowerRightClickProcedure.class)
abstract class GhostFlowerHarvestMixin {
    @Inject(method = "execute", remap = false, at = @At("HEAD"), cancellable = true)
    private static void rzr$harvest(LevelAccessor world, double x, double y, double z, BlockState state, Entity actor,
                                     CallbackInfoReturnable<InteractionResult> cir) {
        if (!FixConfig.ISOLATE_SUMMONS.get() || !(actor instanceof Player player)
                || !state.is(RadiationZoneRebornModBlocks.GHOST_FLOWER.get()) || state.getValue(DoublePlantBlock.HALF) != DoubleBlockHalf.UPPER) return;
        cir.setReturnValue(InteractionResult.SUCCESS);
        if (!(world instanceof ServerLevel level)) return;
        BlockPos top = BlockPos.containing(x, y, z);
        BlockPos root = top.below();
        BlockState lower = level.getBlockState(root);
        if (level.getBlockState(top) != state || !lower.is(state.getBlock()) || lower.getValue(DoublePlantBlock.HALF) != DoubleBlockHalf.LOWER) return;
        var flower = RadiationZoneRebornModBlocks.GHOST_FLOWER_NO_SOUL.get().defaultBlockState();
        // 两半都切换后再通知邻居，避免中途失去另一半而掉落原花。
        if (!level.setBlock(root, flower.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER), 18)) return;
        if (!level.setBlock(top, flower.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER), 18)
                || GrowthActions.spawn(level, top, RadiationZoneRebornModEntities.GHOST.get()) == null) {
            if (level.getBlockState(root).is(flower.getBlock())) level.setBlock(root, lower, 18);
            if (level.getBlockState(top).is(flower.getBlock())) level.setBlock(top, state, 18);
            return;
        }
        level.updateNeighborsAt(root, flower.getBlock());
        level.updateNeighborsAt(top, flower.getBlock());
        GrowthActions.award(player, "summon_ghost");
        level.sendParticles(RadiationZoneRebornModParticleTypes.GHOST_SIMPLE.get(), x + 0.5, y + 0.7, z + 0.5, 12, 0, 0, 0, 0.07);
    }
}
