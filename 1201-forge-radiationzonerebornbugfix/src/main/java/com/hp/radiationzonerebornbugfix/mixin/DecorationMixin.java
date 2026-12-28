package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.FixConfig;
import net.mayoi.radiationzonereborn.block.entity.*;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({
        CrimsonCrystalLanternBlockEntity.class,
        DustormHeadBlockEntity.class,
        FishTrapBlockEntity.class
})
abstract class DecorationMixin {
    // 阻止无交互槽位接收漏斗输入，保留旧存档物品的取出路径。
    @Inject(method = "canPlaceItem", at = @At("HEAD"), cancellable = true)
    private void rzr$preventInsertion(int index, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (FixConfig.SPEC.isLoaded()
                && FixConfig.BLOCK_DECORATION_INPUT.get()) cir.setReturnValue(false);
    }
}
