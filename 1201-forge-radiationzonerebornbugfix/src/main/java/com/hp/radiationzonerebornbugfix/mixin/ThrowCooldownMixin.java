package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin({
        DustBallRightClickProcedure.class,
        RadiantPearlRightClickProcedure.class,
        AberrantPotionRightClickProcedure.class
})
abstract class ThrowCooldownMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private static void rzr$deferShrink(ItemStack stack, int count, LevelAccessor world,
                                          double x, double y, double z, Entity user, ItemStack held) {
        if (!(user instanceof Player)) stack.shrink(count);
        // 三个过程都在投掷完成后紧接着结算冷却，统一在下方扣除。
    }

    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/item/ItemCooldowns;addCooldown(Lnet/minecraft/world/item/Item;I)V"))
    private static void rzr$consume(ItemCooldowns cooldowns, Item item, int ticks, LevelAccessor world,
                                    double x, double y, double z, Entity user, ItemStack stack) {
        cooldowns.addCooldown(item, ticks);
        if (user instanceof Player player && !player.getAbilities().instabuild) stack.shrink(1);
    }
}
