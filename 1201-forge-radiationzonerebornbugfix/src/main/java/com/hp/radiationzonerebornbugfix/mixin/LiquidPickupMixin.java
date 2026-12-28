package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.block.DecayingWasteLiquidBlock;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.items.ItemHandlerHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(DecayingWasteLiquidBlock.class)
abstract class LiquidPickupMixin {
    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void rzr$fill(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit,
                          CallbackInfoReturnable<InteractionResult> cir) {
        if (!FixConfig.INTERACTIONS.get()) return;
        ItemStack bucket = player.getItemInHand(hand);
        if (!bucket.is(Items.BUCKET)) {
            cir.setReturnValue(InteractionResult.PASS);
            return;
        }
        cir.setReturnValue(InteractionResult.SUCCESS);
        if (world.isClientSide() || world.getBlockState(pos) != state || !world.setBlock(pos, Blocks.AIR.defaultBlockState(), 3)) return;
        world.playSound(null, pos, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.PLAYERS, 1, 1);
        if (player.getAbilities().instabuild) return;
        ItemStack full = new ItemStack(RadiationZoneRebornModItems.DECAYING_WASTE_LIQUID_BUCKET.get());
        if (bucket.getCount() == 1) player.setItemInHand(hand, full);
        else {
            bucket.shrink(1);
            ItemHandlerHelper.giveItemToPlayer(player, full);
        }
    }
}
