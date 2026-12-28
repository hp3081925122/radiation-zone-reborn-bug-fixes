package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.block.entity.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin({
        BigOldCrateBlockEntity.class,
        OldCrateBlockEntity.class,
        SnowyOldCrateBlockEntity.class,
        CrimsonCrystalLanternBlockEntity.class,
        DustormHeadBlockEntity.class,
        FishTrapBlockEntity.class
})
abstract class ContainerNameMixin {
    @Inject(method = "getDefaultName", at = @At("HEAD"), cancellable = true)
    private void rzr$defaultName(CallbackInfoReturnable<Component> cir) {
        BaseContainerBlockEntity box = (BaseContainerBlockEntity)(Object)this;
        cir.setReturnValue(box.getBlockState().getBlock().getName());
    }

    @Inject(method = "getDisplayName", at = @At("HEAD"), cancellable = true)
    private void rzr$displayName(CallbackInfoReturnable<Component> cir) {
        cir.setReturnValue(((BaseContainerBlockEntity)(Object)this).getName());
    }
}
