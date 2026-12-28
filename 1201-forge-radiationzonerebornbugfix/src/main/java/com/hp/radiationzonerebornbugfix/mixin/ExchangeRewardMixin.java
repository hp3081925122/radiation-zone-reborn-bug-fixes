package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraftforge.items.ItemHandlerHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin({
        AberrantWastelandScallopClickProcedure.class,
        GhostRightClickProcedure.class,
        PeatVesselClickProcedure.class,
        GentleRadiantClickProcedure.class,
        GiantRatRightClickProcedure.class
})
abstract class ExchangeRewardMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/items/ItemHandlerHelper;giveItemToPlayer(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V"))
    private static void rzr$reward(Player player, ItemStack reward) {
        if (!FixConfig.INTERACTIONS.get() || !player.level().isClientSide()) {
            ItemHandlerHelper.giveItemToPlayer(player, reward);
        }
    }
}
