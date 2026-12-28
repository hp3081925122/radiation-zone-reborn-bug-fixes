package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.entity.*;
import net.mayoi.radiationzonereborn.procedures.*;
import java.util.function.Predicate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin({
        LivingCrimsonRapierTickProcedure.class,
        LivingDecayedFistTickProcedure.class,
        LivingIceCrystalSwordTickProcedure.class,
        LivingRadianceCrystalSwordTickProcedure.class,
        LivingSandStarHammerTickProcedure.class,
        LivingWarlockBookTickProcedure.class
})
abstract class WeaponReturnMixin {
    @Inject(method = "execute", remap = false, at = @At("HEAD"), cancellable = true)
    private static void rzr$wait(LevelAccessor world, double x, double y, double z, Entity entity, CallbackInfo ci) {
        if (!(entity instanceof TamableAnimal weapon) || !weapon.isTame() || !world.isClientSide() && !FixConfig.WEAPON_RETURN.get()) return;
        LivingEntity owner = weapon.getOwner();
        boolean unavailable = owner == null || owner.isRemoved() || !owner.isAlive();
        if ((unavailable || owner.isSpectator()) && weapon.getTarget() != null && !world.isClientSide()) weapon.setTarget(null);
        if (!unavailable && !world.isClientSide()) return;
        // 只阻止到期清空主手。计时、召回和主人在线时的剑鞘交换仍走原过程。
        boolean expired = weapon instanceof LivingCrimsonRapierEntity w0 && w0.getEntityData().get(LivingCrimsonRapierEntity.DATA_IS_SPAWN)
                && w0.getEntityData().get(LivingCrimsonRapierEntity.DATA_AGE) <= 0
                || weapon instanceof LivingDecayedFistEntity w1 && w1.getEntityData().get(LivingDecayedFistEntity.DATA_IS_SPAWN)
                && w1.getEntityData().get(LivingDecayedFistEntity.DATA_AGE) <= 0
                || weapon instanceof LivingIceCrystalSwordEntity w2 && w2.getEntityData().get(LivingIceCrystalSwordEntity.DATA_IS_SPAWN)
                && w2.getEntityData().get(LivingIceCrystalSwordEntity.DATA_AGE) <= 0
                || weapon instanceof LivingRadianceCrystalSwordEntity w3 && w3.getEntityData().get(LivingRadianceCrystalSwordEntity.DATA_IS_SPAWN)
                && w3.getEntityData().get(LivingRadianceCrystalSwordEntity.DATA_AGE) <= 0
                || weapon instanceof LivingSandStarHammerEntity w4 && w4.getEntityData().get(LivingSandStarHammerEntity.DATA_IS_SPAWN)
                && w4.getEntityData().get(LivingSandStarHammerEntity.DATA_AGE) <= 0
                || weapon instanceof LivingWarlockBookEntity w5 && w5.getEntityData().get(LivingWarlockBookEntity.DATA_IS_SPAWN)
                && w5.getEntityData().get(LivingWarlockBookEntity.DATA_AGE) <= 0;
        if (expired && (world.isClientSide() || !weapon.getMainHandItem().isEmpty())) {
            if (!world.isClientSide()) weapon.setDeltaMovement(Vec3.ZERO);
            ci.cancel();
        }
    }

    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/LivingEntity;removeAllEffects()Z"))
    private static boolean rzr$clear(LivingEntity weapon) {
        return !weapon.level().isClientSide() && !weapon.getActiveEffects().isEmpty() && weapon.removeAllEffects();
    }

    // 空气栈复制后是全局空栈，清空主手时不得再写数量或标签。
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/item/ItemStack;setCount(I)V"))
    private static void rzr$stackSize(ItemStack stack, int count) {
        if (!stack.isEmpty()) stack.setCount(count);
    }

    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/item/ItemStack;getOrCreateTag()Lnet/minecraft/nbt/CompoundTag;"))
    private static CompoundTag rzr$weaponTag(ItemStack stack) {
        return stack.isEmpty() ? new CompoundTag() : stack.getOrCreateTag();
    }

    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/player/Inventory;clearOrCountMatchingItems(Ljava/util/function/Predicate;ILnet/minecraft/world/Container;)I"))
    private static int rzr$scabbard(Inventory inventory, Predicate<ItemStack> matches, int count, Container grid,
                                    LevelAccessor world, double x, double y, double z, Entity weapon) {
        if (world.isClientSide() || !(weapon instanceof LivingEntity living) || living.getMainHandItem().isEmpty()) {
            if (!world.isClientSide()) Radiationzonerebornbugfix.LOG.debug("Skipped empty weapon exchange for {}", weapon.getUUID());
            return 0;
        }
        return inventory.clearOrCountMatchingItems(matches, count, grid);
    }
}
