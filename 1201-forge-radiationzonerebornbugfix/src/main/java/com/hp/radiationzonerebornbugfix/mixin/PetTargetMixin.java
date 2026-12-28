package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(TameableTargetProcedure.class)
abstract class PetTargetMixin {
    @Inject(method = "onEntityTick", at = @At("HEAD"), remap = false, cancellable = true)
    private static void rzr$target(LivingTickEvent event, CallbackInfo ci) {
        ci.cancel();
        if (event.getEntity() instanceof TamableAnimal pet && !pet.level().isClientSide()
                && PetTargets.protectedTarget(pet, pet.getTarget())) pet.setTarget(null);
    }
}
