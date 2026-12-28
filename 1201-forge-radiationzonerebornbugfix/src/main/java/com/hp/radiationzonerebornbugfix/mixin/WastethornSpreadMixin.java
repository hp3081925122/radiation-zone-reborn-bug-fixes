package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.init.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(WastethornUseBonemealProcedure.class)
abstract class WastethornSpreadMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void rzr$spread(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (world instanceof ServerLevel level) {
            PlantSpread.tryGrow(level, x, y, z, RadiationZoneRebornModBlocks.WASTETHORN.get().defaultBlockState(), false);
        }
        ci.cancel();
    }
}
