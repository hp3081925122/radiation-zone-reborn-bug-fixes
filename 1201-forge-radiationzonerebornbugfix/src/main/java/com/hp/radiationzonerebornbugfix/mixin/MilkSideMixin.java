package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.entity.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.EntityInteract;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(GiantRatMilkWhenUseProcedure.class)
abstract class MilkSideMixin {
    @Inject(method = "onRightClickEntity", remap = false, at = @At("HEAD"), cancellable = true)
    private static void rzr$milk(EntityInteract event, CallbackInfo ci) {
        if (event.getLevel().isClientSide() || event.getEntity().isSpectator() || !(event.getTarget() instanceof LivingEntity)) ci.cancel();
    }
}
