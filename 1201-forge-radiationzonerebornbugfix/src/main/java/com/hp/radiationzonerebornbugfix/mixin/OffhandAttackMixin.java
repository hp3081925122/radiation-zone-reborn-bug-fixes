package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.entity.*;
import net.mayoi.radiationzonereborn.init.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.EntityInteract;
import net.minecraftforge.eventbus.api.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(RightClickEntityProcedure.class)
abstract class OffhandAttackMixin {
    @Inject(method = "onRightClickEntity", remap = false, at = @At("HEAD"), cancellable = true)
    private static void rzr$server(EntityInteract event, CallbackInfo ci) {
        if (!FixConfig.COMBAT.get() || event.getHand() != InteractionHand.MAIN_HAND) return;
        Player player = event.getEntity();
        Item item = player.getOffhandItem().getItem();
        if (player.level().isClientSide() || player.isSpectator() || !player.isAlive() || !event.getTarget().isAlive()
                || player.getMainHandItem().getItem() != item || player.getCooldowns().isOnCooldown(item)
                || item != RadiationZoneRebornModItems.GIANTROCK_DAGGER.get() && item != RadiationZoneRebornModItems.RADIEN_JAWBONE.get()
                && item != RadiationZoneRebornModItems.SEDISILVER_DAGGER.get() && item != RadiationZoneRebornModItems.DECAYED_STONE_DAGGER.get()
                && item != RadiationZoneRebornModItems.RAT_TOOTH_DAGGER.get()) ci.cancel();
    }

    @Redirect(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/InteractionResult;", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/item/ItemStack;hurt(ILnet/minecraft/util/RandomSource;Lnet/minecraft/server/level/ServerPlayer;)Z"))
    private static boolean rzr$wear(ItemStack stack, int cost, RandomSource random, ServerPlayer ignored, Event event,
                                    LevelAccessor world, double x, double y, double z, Entity target, Entity attacker) {
        if (!FixConfig.COMBAT.get() || !(attacker instanceof Player player)) return stack.hurt(cost, random, ignored);
        stack.hurtAndBreak(cost, player, p -> p.broadcastBreakEvent(InteractionHand.OFF_HAND));
        return false;
    }

    @Redirect(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/InteractionResult;", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/item/ItemCooldowns;addCooldown(Lnet/minecraft/world/item/Item;I)V"))
    private static void rzr$cooldown(ItemCooldowns cooldowns, Item item, int ticks, Event event, LevelAccessor world,
                                    double x, double y, double z, Entity target, Entity attacker) {
        // 五个分支均要求两手同物；副手恰好破损时取仍在主手的武器。
        if (FixConfig.COMBAT.get() && item == Items.AIR && attacker instanceof Player player) item = player.getMainHandItem().getItem();
        cooldowns.addCooldown(item, ticks);
    }
}
