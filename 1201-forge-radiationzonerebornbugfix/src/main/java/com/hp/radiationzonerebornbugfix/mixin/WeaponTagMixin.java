package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.item.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({
        CrimsonRapierItem.class,
        DecayedFistItem.class,
        MagicRadianceCrystalSwordItem.class,
        SandStarHammerItem.class,
        WarlockBookItem.class
})
abstract class WeaponTagMixin {
    @Redirect(method = "use", at = @At(value = "INVOKE", ordinal = 0, remap = true,
            target = "Lnet/minecraft/world/item/ItemStack;getOrCreateTag()Lnet/minecraft/nbt/CompoundTag;"))
    private CompoundTag rzr$read(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? new CompoundTag() : tag;
    }
}
