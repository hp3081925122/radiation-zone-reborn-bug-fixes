package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.entity.*;
import net.mayoi.radiationzonereborn.init.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.mayoi.radiationzonereborn.block.DustormEyeBlockBlock;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(DustormEyeRightClickBlockProcedure.class)
abstract class WitherAssemblyMixin {
    @Inject(method = "execute", at = @At("HEAD"), remap = false, cancellable = true)
    private static void rzr$assemble(LevelAccessor world, double x, double y, double z, BlockState state, Direction face,
                                     Entity user, ItemStack stack, CallbackInfoReturnable<InteractionResult> cir) {
        if (user == null || face == null || !FixConfig.ISOLATE_SUMMONS.get()) return;
        BlockPos center = BlockPos.containing(x, y, z);
        if (!state.is(RadiationZoneRebornModBlocks.WASTELAND_SANDSTONE.get())
                || !world.getBlockState(center.below()).is(RadiationZoneRebornModBlocks.WASTELAND_SANDSTONE.get())
                || !world.getBlockState(center.above()).is(RadiationZoneRebornModBlocks.DUSTORM_HEAD.get())) return;
        for (Direction axis : new Direction[]{Direction.EAST, Direction.SOUTH}) {
            BlockPos a = center.relative(axis), b = center.relative(axis.getOpposite());
            if (!rzr$arm(world, a) || !rzr$arm(world, b)) continue;
            cir.setReturnValue(InteractionResult.SUCCESS);
            if (!(world instanceof ServerLevel level)) return;
            SandstoneWitherEntity boss = RadiationZoneRebornModEntities.SANDSTONE_WITHER.get()
                    .spawn(level, center.below(), MobSpawnType.MOB_SUMMONED);
            if (boss == null || !boss.isAddedToWorld() || boss.isRemoved()) {
                cir.setReturnValue(InteractionResult.FAIL);
                return;
            }
            if (boss.getEntityData().get(SandstoneWitherEntity.DATA_spawn_tick) <= 0) {
                boss.getEntityData().set(SandstoneWitherEntity.DATA_in_spawn, true);
                boss.setHealth(boss.getMaxHealth() * 0.01F);
            }
            for (BlockPos pos : new BlockPos[]{a.above(), center.above(), b.above(), a, center, b, center.below()}) {
                level.destroyBlock(pos, false);
            }
            if (!(user instanceof Player player) || !player.getAbilities().instabuild) stack.shrink(1);
            return;
        }
    }

    @Unique
    private static boolean rzr$arm(LevelAccessor level, BlockPos pos) {
        return level.getBlockState(pos).is(RadiationZoneRebornModBlocks.WASTELAND_SANDSTONE.get())
                && level.getBlockState(pos.above()).is(RadiationZoneRebornModBlocks.DUSTORM_HEAD.get())
                && level.getBlockState(pos.below()).is(Blocks.AIR);
    }

    @Inject(method = "execute", remap = false, cancellable = true, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/level/LevelAccessor;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private static void rzr$placement(LevelAccessor world, double x, double y, double z, BlockState state, Direction face,
                                      Entity user, ItemStack stack, CallbackInfoReturnable<InteractionResult> cir) {
        BlockPos pos = BlockPos.containing(x, y, z).relative(face);
        if (world.isOutsideBuildHeight(pos) || !world.getWorldBorder().isWithinBounds(pos)) {
            cir.setReturnValue(InteractionResult.FAIL);
            return;
        }
        cir.setReturnValue(InteractionResult.SUCCESS);
        if (!(world instanceof ServerLevel level)) return;
        BlockState eye = RadiationZoneRebornModBlocks.DUSTORM_EYE_BLOCK.get().defaultBlockState()
                .setValue(DustormEyeBlockBlock.FACING, user.getDirection().getOpposite())
                .setValue(DustormEyeBlockBlock.WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
        if (!level.setBlock(pos, eye, 3)) {
            cir.setReturnValue(InteractionResult.FAIL);
            return;
        }
        level.playSound(null, BlockPos.containing(x, y, z), SoundEvents.STONE_PLACE, SoundSource.PLAYERS, 1.0F, 1.0F);
        if (!(user instanceof Player player) || !player.getAbilities().instabuild) stack.shrink(1);
    }
}
