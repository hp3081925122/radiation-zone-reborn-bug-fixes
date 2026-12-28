package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.procedures.HangingWastethornRightClickProcedure;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.ToolActions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(HangingWastethornRightClickProcedure.class)
abstract class ShearsMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/item/ItemStack;getItem()Lnet/minecraft/world/item/Item;"))
    private static Item rzr$shears(ItemStack stack) {
        // 三处读取仅用于与剪刀比较，不替换玩家实际持有的物品。
        return stack.canPerformAction(ToolActions.SHEARS_HARVEST) ? Items.SHEARS : Items.AIR;
    }
}
