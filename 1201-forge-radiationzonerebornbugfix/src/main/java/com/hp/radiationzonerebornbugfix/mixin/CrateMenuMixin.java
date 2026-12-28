package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.world.inventory.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({
        BigCrateGUIMenu.class,
        CrateGUIMenu.class
})
abstract class CrateMenuMixin {
    @Shadow(remap = false) private BlockEntity boundBlockEntity;

    @Redirect(method = "moveItemStackTo", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/world/inventory/Slot;mayPlace(Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean rzr$merge(Slot slot, ItemStack current, ItemStack source, int start, int end, boolean reverse) {
        return !current.isEmpty() && slot.mayPlace(source);
    }

    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true)
    private void rzr$valid(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (boundBlockEntity != null && (boundBlockEntity.isRemoved() || boundBlockEntity.getLevel() != player.level()
                || player.level().getBlockEntity(boundBlockEntity.getBlockPos()) != boundBlockEntity)) cir.setReturnValue(false);
    }
}
