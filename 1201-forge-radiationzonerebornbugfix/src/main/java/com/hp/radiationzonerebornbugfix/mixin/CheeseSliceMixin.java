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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(SewageCheeseWheelBlockStage0RightClickProcedure.class)
abstract class CheeseSliceMixin {
    @Inject(method = "execute", remap = false, at = @At("HEAD"), cancellable = true)
    private static void rzr$slice(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!FixConfig.INTERACTIONS.get()) return;
        ci.cancel();
        if (!(world instanceof ServerLevel level)) return;
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockState before = level.getBlockState(pos);
        Block next;
        if (before.is(RadiationZoneRebornModBlocks.SEWAGE_CHEESE_WHEEL_BLOCK_STAGE_0.get())) next = RadiationZoneRebornModBlocks.SEWAGE_CHEESE_WHEEL_BLOCK_STAGE_1.get();
        else if (before.is(RadiationZoneRebornModBlocks.SEWAGE_CHEESE_WHEEL_BLOCK_STAGE_1.get())) next = RadiationZoneRebornModBlocks.SEWAGE_CHEESE_WHEEL_BLOCK_STAGE_2.get();
        else if (before.is(RadiationZoneRebornModBlocks.SEWAGE_CHEESE_WHEEL_BLOCK_STAGE_2.get())) next = RadiationZoneRebornModBlocks.SEWAGE_CHEESE_WHEEL_BLOCK_STAGE_3.get();
        else if (before.is(RadiationZoneRebornModBlocks.SEWAGE_CHEESE_WHEEL_BLOCK_STAGE_3.get())) next = Blocks.AIR;
        else return;
        if (!level.setBlock(pos, next.withPropertiesOf(before), 3)) return;
        ItemEntity slice = new ItemEntity(level, x + 0.5, y + 0.5, z + 0.5, new ItemStack(RadiationZoneRebornModItems.SEWAGE_CHEESE.get()));
        slice.setPickUpDelay(10);
        if (!level.addFreshEntity(slice)) {
            if (level.getBlockState(pos).is(next)) level.setBlock(pos, before, 3);
            return;
        }
        level.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.BLOCKS, 1, 1);
    }
}
