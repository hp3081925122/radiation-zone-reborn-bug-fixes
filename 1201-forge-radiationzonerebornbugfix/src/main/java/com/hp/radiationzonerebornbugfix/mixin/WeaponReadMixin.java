package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({
        CrimsonRapierUseProcedure.class,
        DecayedFistUseProcedure.class,
        MagicIceCrystalSwordUseProcedure.class,
        MagicRadianceCrystalSwordUseProcedure.class,
        MagicWeaponTooltipsProcedure.class,
        SandStarHammerUseProcedure.class,
        WarlockBookUseProcedure.class
})
abstract class WeaponReadMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", ordinal = 0, remap = true,
            target = "Lnet/minecraft/world/item/ItemStack;getOrCreateTag()Lnet/minecraft/nbt/CompoundTag;"))
    private static CompoundTag rzr$read(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? new CompoundTag() : tag;
    }
}
