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

@Mixin(DecayingWasteLiquidBucketRightClickBlockProcedure.class)
abstract class LiquidEmptyMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/LivingEntity;setItemInHand(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/ItemStack;)V"))
    private static void rzr$empty(LivingEntity holder, InteractionHand hand, ItemStack replacement, LevelAccessor world, double x,
                                  double y, double z, Direction side, Entity actor, ItemStack used) {
        if (FixConfig.INTERACTIONS.get()) {
            if (world.isClientSide() || !world.getBlockState(BlockPos.containing(x, y, z).relative(side))
                    .is(RadiationZoneRebornModBlocks.DECAYING_WASTE_LIQUID.get())) return;
            if (holder.getOffhandItem() == used) hand = InteractionHand.OFF_HAND;
            else if (holder.getMainHandItem() == used) hand = InteractionHand.MAIN_HAND;
            else return;
        }
        holder.setItemInHand(hand, replacement);
    }
}
