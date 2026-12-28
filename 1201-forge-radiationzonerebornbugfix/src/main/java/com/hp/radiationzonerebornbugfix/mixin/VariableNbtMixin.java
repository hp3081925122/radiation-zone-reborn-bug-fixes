package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.network.RadiationZoneRebornModVariables.PlayerVariables;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerVariables.class)
abstract class VariableNbtMixin {
    @Inject(method = "deserializeNBT(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void rzr$checkTag(CompoundTag tag, CallbackInfo ci) {
        if (tag == null) ci.cancel();
    }
}
