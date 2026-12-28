package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(ManaHealProcedure.class)
abstract class CandyManaMixin {
    @Inject(method = "execute", remap = false, at = @At("HEAD"), cancellable = true)
    private static void rzr$server(LevelAccessor world, double x, double y, double z, Entity entity,
                                    double cooldown, double value, CallbackInfo ci) {
        if (FixConfig.INTERACTIONS.get() && world.isClientSide()) ci.cancel();
    }
}
