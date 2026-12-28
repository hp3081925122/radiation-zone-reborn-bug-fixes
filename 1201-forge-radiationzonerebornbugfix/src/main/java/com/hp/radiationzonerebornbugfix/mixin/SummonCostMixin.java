package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin({
        CrystallizedWarlockHeartUseProcedure.class,
        EnrichedPureRadianceCrystalUseProcedure.class,
        FluorescentGiantStoneUseProcedure.class,
        FrostSoulBagRightClickBlockProcedure.class,
        FumeshroomSporesUseProcedure.class,
        MudBadgeUseProcedure.class,
        OverflowedGhostSproutUseProcedure.class,
        PureRadianceCrystalUseProcedure.class,
        RadiationSkullUseProcedure.class,
        RadioactiveSourceUseProcedure.class,
        SiltSternumUseProcedure.class,
        SoulPeatUseProcedure.class
})
abstract class SummonCostMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/item/ItemStack;hurt(ILnet/minecraft/util/RandomSource;Lnet/minecraft/server/level/ServerPlayer;)Z"))
    private static boolean rzr$defer(ItemStack stack, int amount, RandomSource random, ServerPlayer player) {
        SummonCast cast = SummonCast.CURRENT.get();
        if (cast == null) return stack.hurt(amount, random, player);
        cast.wear = true;
        return false;
    }

    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/item/ItemCooldowns;addCooldown(Lnet/minecraft/world/item/Item;I)V"))
    private static void rzr$cooldown(ItemCooldowns cooldowns, Item item, int ticks) {
        SummonCast cast = SummonCast.CURRENT.get();
        if (cast == null || !cast.spawned.isEmpty()) cooldowns.addCooldown(item, ticks);
    }
}
