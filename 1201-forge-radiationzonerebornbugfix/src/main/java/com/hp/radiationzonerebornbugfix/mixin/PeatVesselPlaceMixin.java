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

@Mixin(PeatVesselItemRightClickBlockProcedure.class)
abstract class PeatVesselPlaceMixin {
    @Inject(method = "execute", remap = false, at = @At("HEAD"), cancellable = true)
    private static void rzr$place(LevelAccessor world, double x, double y, double z, Direction side, Entity actor, ItemStack item, CallbackInfo ci) {
        if (!FixConfig.ISOLATE_SUMMONS.get() || !(actor instanceof Player player) || side == null) return;
        ci.cancel();
        if (!(world instanceof ServerLevel level) || item.isEmpty()) return;
        BlockPos pos = BlockPos.containing(x, y, z).relative(side);
        if (level.isInWorldBounds(pos) && level.getWorldBorder().isWithinBounds(pos) && level.hasChunkAt(pos)
                && GrowthActions.spawn(level, pos, RadiationZoneRebornModEntities.PEAT_VESSEL.get()) != null) GrowthActions.pay(player, item);
    }
}
