package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.configuration.RadiationZoneRebornCommonConfiguration;
import net.mayoi.radiationzonereborn.item.*;
import net.mayoi.radiationzonereborn.network.RadiationZoneRebornModVariables;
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
        CrimsonRapierItem.class,
        CrystallizedWarlockHeartItem.class,
        DecayedFistItem.class,
        EnrichedPureRadianceCrystalItem.class,
        FluorescentGiantStoneItem.class,
        FrostSoulBagItem.class,
        FumeshroomSporesItem.class,
        MagicIceCrystalSwordItem.class,
        MagicRadianceCrystalSwordItem.class,
        MudBadgeItem.class,
        OverflowedGhostSproutItem.class,
        PureRadianceCrystalItem.class,
        RadiationSkullItem.class,
        RadioactiveSourceItem.class,
        SandStarHammerItem.class,
        SiltSternumItem.class,
        SoulPeatItem.class,
        WarlockBookItem.class
})
abstract class SummonItemMixin {
    @Inject(method = "finishUsingItem", at = @At("HEAD"), cancellable = true)
    private void rzr$cast(ItemStack stack, Level world, LivingEntity entity, CallbackInfoReturnable<ItemStack> cir) {
        if (!FixConfig.ISOLATE_SUMMONS.get()) return;
        if (world.isClientSide()) {
            cir.setReturnValue(stack);
            return;
        }
        double x = entity.getX(), y = entity.getY(), z = entity.getZ();
        double cost;
        Runnable invoke;
        if (stack.getItem() instanceof CrimsonRapierItem) {
            cost = RadiationZoneRebornCommonConfiguration.CRIMSON_RAPIER_NEED_MANA.get();
            invoke = () -> CrimsonRapierUseProcedure.execute(world, x, y, z, entity, stack);
        } else if (stack.getItem() instanceof CrystallizedWarlockHeartItem) {
            cost = RadiationZoneRebornCommonConfiguration.CRYSTALLIZED_WARLOCK_HEART_NEED_MANA.get();
            invoke = () -> CrystallizedWarlockHeartUseProcedure.execute(world, x, y, z, entity, stack);
        } else if (stack.getItem() instanceof DecayedFistItem) {
            cost = RadiationZoneRebornCommonConfiguration.DECAYED_FIST_NEED_MANA.get();
            invoke = () -> DecayedFistUseProcedure.execute(world, x, y, z, entity, stack);
        } else if (stack.getItem() instanceof EnrichedPureRadianceCrystalItem) {
            cost = RadiationZoneRebornCommonConfiguration.ENRICHED_PURE_RADIANCE_CRYSTAL_NEED_MANA.get();
            invoke = () -> EnrichedPureRadianceCrystalUseProcedure.execute(world, x, y, z, entity, stack);
        } else if (stack.getItem() instanceof FluorescentGiantStoneItem) {
            cost = RadiationZoneRebornCommonConfiguration.FLUORESCENT_GIANT_STONE_NEED_MANA.get();
            invoke = () -> FluorescentGiantStoneUseProcedure.execute(world, x, y, z, entity, stack);
        } else if (stack.getItem() instanceof FrostSoulBagItem) {
            cost = RadiationZoneRebornCommonConfiguration.FROST_SOUL_BAG_NEED_MANA.get();
            invoke = () -> FrostSoulBagRightClickBlockProcedure.execute(world, x, y, z, entity, stack);
        } else if (stack.getItem() instanceof FumeshroomSporesItem) {
            cost = RadiationZoneRebornCommonConfiguration.FUMESHROOM_SPORES_NEED_MANA.get();
            invoke = () -> FumeshroomSporesUseProcedure.execute(world, x, y, z, entity, stack);
        } else if (stack.getItem() instanceof MagicIceCrystalSwordItem) {
            cost = RadiationZoneRebornCommonConfiguration.MAGIC_ICE_CRYSTAL_SWORD_NEED_MANA.get();
            invoke = () -> MagicIceCrystalSwordUseProcedure.execute(world, x, y, z, entity, stack);
        } else if (stack.getItem() instanceof MagicRadianceCrystalSwordItem) {
            cost = RadiationZoneRebornCommonConfiguration.MAGIC_RADIANCE_CRYSTAL_SWORD_NEED_MANA.get();
            invoke = () -> MagicRadianceCrystalSwordUseProcedure.execute(world, x, y, z, entity, stack);
        } else if (stack.getItem() instanceof MudBadgeItem) {
            cost = RadiationZoneRebornCommonConfiguration.MUD_BADGE_NEED_MANA.get();
            invoke = () -> MudBadgeUseProcedure.execute(world, x, y, z, entity, stack);
        } else if (stack.getItem() instanceof OverflowedGhostSproutItem) {
            cost = RadiationZoneRebornCommonConfiguration.OVERFLOWED_GHOST_SPROUT_NEED_MANA.get();
            invoke = () -> OverflowedGhostSproutUseProcedure.execute(world, entity, stack);
        } else if (stack.getItem() instanceof PureRadianceCrystalItem) {
            cost = RadiationZoneRebornCommonConfiguration.PURE_RADIANCE_CRYSTAL_NEED_MANA.get();
            invoke = () -> PureRadianceCrystalUseProcedure.execute(world, x, y, z, entity, stack);
        } else if (stack.getItem() instanceof RadiationSkullItem) {
            cost = RadiationZoneRebornCommonConfiguration.RADIATION_SKULL_NEED_MANA.get();
            invoke = () -> RadiationSkullUseProcedure.execute(world, x, y, z, entity, stack);
        } else if (stack.getItem() instanceof RadioactiveSourceItem) {
            cost = RadiationZoneRebornCommonConfiguration.RADIOACTIVE_SOURCE_NEED_MANA.get();
            invoke = () -> RadioactiveSourceUseProcedure.execute(world, x, y, z, entity, stack);
        } else if (stack.getItem() instanceof SandStarHammerItem) {
            cost = RadiationZoneRebornCommonConfiguration.SAND_STAR_HAMMER_NEED_MANA.get();
            invoke = () -> SandStarHammerUseProcedure.execute(world, x, y, z, entity, stack);
        } else if (stack.getItem() instanceof SiltSternumItem) {
            cost = RadiationZoneRebornCommonConfiguration.SILT_STERNUM_NEED_MANA.get();
            invoke = () -> SiltSternumUseProcedure.execute(world, x, y, z, entity, stack);
        } else if (stack.getItem() instanceof SoulPeatItem) {
            cost = RadiationZoneRebornCommonConfiguration.SOUL_PEAT_NEED_MANA.get();
            invoke = () -> SoulPeatUseProcedure.execute(world, x, y, z, entity, stack);
        } else if (stack.getItem() instanceof WarlockBookItem) {
            cost = RadiationZoneRebornCommonConfiguration.WARLOCK_BOOK_NEED_MANA.get();
            invoke = () -> WarlockBookUseProcedure.execute(world, x, y, z, entity, stack);
        } else return;

        cir.setReturnValue(stack);
        // 鞘内武器只执行取回分支。蓄力结束时重新校验当前法力。
        boolean recall = stack.getTag() != null && stack.getTag().getBoolean("canUseElse")
                && (stack.getItem() instanceof CrimsonRapierItem ||
                    stack.getItem() instanceof DecayedFistItem ||
                    stack.getItem() instanceof MagicIceCrystalSwordItem ||
                    stack.getItem() instanceof MagicRadianceCrystalSwordItem ||
                    stack.getItem() instanceof SandStarHammerItem ||
                    stack.getItem() instanceof WarlockBookItem);
        if (!recall && !entity.getCapability(RadiationZoneRebornModVariables.PLAYER_VARIABLES)
                .map(v -> v.Mana >= cost).orElse(false)) return;

        SummonCast previous = SummonCast.CURRENT.get();
        SummonCast cast = new SummonCast();
        SummonCast.CURRENT.set(cast);
        try {
            invoke.run();
        } finally {
            if (previous == null) SummonCast.CURRENT.remove();
            else SummonCast.CURRENT.set(previous);
        }
        // 等属性与冷却都读取原栈后才扣耐久，保留最后一次施法的附魔。
        if (cast.wear && !cast.spawned.isEmpty()) {
            var hand = entity.getUsedItemHand();
            stack.hurtAndBreak(1, entity, user -> user.broadcastBreakEvent(hand));
        }
    }
}
