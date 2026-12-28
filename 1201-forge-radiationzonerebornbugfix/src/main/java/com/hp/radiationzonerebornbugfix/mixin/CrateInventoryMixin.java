package com.hp.radiationzonerebornbugfix.mixin;

import java.util.stream.IntStream;
import net.mayoi.radiationzonereborn.block.entity.*;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({
        OldCrateBlockEntity.class,
        BigOldCrateBlockEntity.class,
        SnowyOldCrateBlockEntity.class
})
abstract class CrateInventoryMixin {
    @Unique private int[] rzr$slots;

    @Inject(method = "isEmpty", at = @At("HEAD"))
    private void rzr$unpack(CallbackInfoReturnable<Boolean> cir) {
        var box = (RandomizableContainerBlockEntity)(Object)this;
        if (box.getLevel() != null && !box.getLevel().isClientSide()) box.unpackLootTable(null);
    }

    @Inject(method = "getSlotsForFace", at = @At("HEAD"), cancellable = true)
    private void rzr$faces(Direction side, CallbackInfoReturnable<int[]> cir) {
        int size = ((RandomizableContainerBlockEntity)(Object)this).getContainerSize();
        if (rzr$slots == null || rzr$slots.length != size) rzr$slots = IntStream.range(0, size).toArray();
        cir.setReturnValue(rzr$slots);
    }
}
