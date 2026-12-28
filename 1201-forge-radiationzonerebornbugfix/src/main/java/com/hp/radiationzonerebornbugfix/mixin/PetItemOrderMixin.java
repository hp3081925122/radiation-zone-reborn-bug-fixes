package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin({
        AberrantWastelandScallopClickProcedure.class,
        FumeshroomThrowerClickProcedure.class,
        FumeshroomWarriorClickProcedure.class,
        GentleRadiantClickProcedure.class,
        HeavyFumeshroomClickProcedure.class,
        LittleFluorescenceClickProcedure.class,
        PeatVesselClickProcedure.class
})
abstract class PetItemOrderMixin {
    // 沿用原动作栏分支和接收者，把名称与状态交给接收端翻译。
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", ordinal = 0, remap = true,
            target = "Lnet/minecraft/world/entity/player/Player;displayClientMessage(Lnet/minecraft/network/chat/Component;Z)V"))
    private static void rzr$sit(Player player, Component previous, boolean overlay,
                                 LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity, ItemStack itemstack) {
        player.displayClientMessage(Component.empty().append(entity.getDisplayName())
                .append(Component.translatable("entity.radiation_zone_reborn.sitting")), overlay);
    }

    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", ordinal = 1, remap = true,
            target = "Lnet/minecraft/world/entity/player/Player;displayClientMessage(Lnet/minecraft/network/chat/Component;Z)V"))
    private static void rzr$follow(Player player, Component previous, boolean overlay,
                                 LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity, ItemStack itemstack) {
        player.displayClientMessage(Component.empty().append(entity.getDisplayName())
                .append(Component.translatable("entity.radiation_zone_reborn.following")), overlay);
    }

    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", ordinal = 2, remap = true,
            target = "Lnet/minecraft/world/entity/player/Player;displayClientMessage(Lnet/minecraft/network/chat/Component;Z)V"))
    private static void rzr$wander(Player player, Component previous, boolean overlay,
                                 LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity, ItemStack itemstack) {
        player.displayClientMessage(Component.empty().append(entity.getDisplayName())
                .append(Component.translatable("entity.radiation_zone_reborn.wandering_around")), overlay);
    }
}
