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

@Mixin(MudHelmetTickProcedure.class)
abstract class MudWearMixin {
    @Inject(method = "execute", remap = false, at = @At("HEAD"), cancellable = true)
    private static void rzr$wear(LevelAccessor world, Entity entity, ItemStack stack, CallbackInfo ci) {
        ci.cancel();
        if (!(entity instanceof Player player) || world.isClientSide() || player.getAbilities().instabuild
                || !player.isInWaterRainOrBubble() || player.getCooldowns().isOnCooldown(stack.getItem())) return;
        EquipmentSlot slot = player.getItemBySlot(EquipmentSlot.HEAD) == stack ? EquipmentSlot.HEAD : EquipmentSlot.CHEST;
        player.getCooldowns().addCooldown(stack.getItem(), 20);
        stack.hurtAndBreak(1, player, user -> user.broadcastBreakEvent(slot));
    }
}
