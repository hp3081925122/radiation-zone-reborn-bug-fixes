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

@Mixin(FluorescentGelRightClickBlockProcedure.class)
abstract class GelPaymentMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true, ordinal = 0,
            target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private static void rzr$payment0(ItemStack stack, int amount, LevelAccessor world, double x, double y, double z,
                                      Direction side, Entity user, ItemStack used) {
        if (!FixConfig.INTERACTIONS.get() || !world.isClientSide() && world.getBlockState(BlockPos.containing(x, y, z).relative(side))
                .is(RadiationZoneRebornModBlocks.FLUORESCENT_GEL_BLOCK_STAGE_0.get())) stack.shrink(amount);
    }

    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true, ordinal = 1,
            target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private static void rzr$payment1(ItemStack stack, int amount, LevelAccessor world, double x, double y, double z,
                                      Direction side, Entity user, ItemStack used) {
        if (!FixConfig.INTERACTIONS.get() || !world.isClientSide() && world.getBlockState(BlockPos.containing(x, y, z))
                .is(RadiationZoneRebornModBlocks.FLUORESCENT_GEL_BLOCK_STAGE_1.get())) stack.shrink(amount);
    }
}
