package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import java.util.Comparator;
import java.util.List;
import net.mayoi.radiationzonereborn.entity.*;
import net.mayoi.radiationzonereborn.init.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(WalkingFumeshroomRightClickProcedure.class)
abstract class WalkingGrowthMixin {
    @Inject(method = "execute", remap = false, at = @At("HEAD"), cancellable = true)
    private static void rzr$feed(LevelAccessor world, double x, double y, double z, Entity source, Entity actor,
                                 ItemStack food, CallbackInfoReturnable<InteractionResult> cir) {
        if (!FixConfig.ISOLATE_SUMMONS.get() || !(source instanceof WalkingFumeshroomEntity mushroom)
                || !(actor instanceof Player player)) return;
        boolean golden = food.is(RadiationZoneRebornModItems.GOLDEN_FUMESHROOM_PIE.get());
        boolean red = food.is(RadiationZoneRebornModItems.RED_FUMESHROOM_PIE.get());
        boolean green = food.is(RadiationZoneRebornModItems.GREEN_FUMESHROOM_PIE.get());
        boolean bone = food.is(Items.BONE_MEAL) || food.is(RadiationZoneRebornModItems.RADIATED_BONE_MEAL.get());
        if (!golden && !red && !green && !bone) return;
        cir.setReturnValue(InteractionResult.SUCCESS);
        if (!(world instanceof ServerLevel level) || !GrowthActions.begin(mushroom)) return;
        try {
            // 在扣除最后一件物品前确定食物种类，合体材料只从本次半径内的存活对象选取。
            EntityDataAccessor<Integer> key = red ? WalkingFumeshroomEntity.DATA_grow_warrior
                    : green ? WalkingFumeshroomEntity.DATA_grow_thrower : WalkingFumeshroomEntity.DATA_Grow;
            int growth = mushroom.getEntityData().get(key) + (golden ? 99 : 2 + mushroom.getRandom().nextInt(3));
            boolean mature = growth >= (red || green ? 22 : 12);
            BlockPos pos = BlockPos.containing(x, y, z);
            List<TallWalkingFumeshroomEntity> nearby = List.of();
            if (mature) {
                if (!red && !green) {
                    nearby = level.getEntitiesOfClass(TallWalkingFumeshroomEntity.class,
                            new AABB(x - 2.5, y - 2.5, z - 2.5, x + 2.5, y + 2.5, z + 2.5), Entity::isAlive);
                    if (nearby.size() >= 4) nearby.sort(Comparator.comparingDouble(e -> e.distanceToSqr(x, y, z)));
                }
                EntityType<?> type = red ? RadiationZoneRebornModEntities.FUMESHROOM_WARRIOR.get()
                        : green ? RadiationZoneRebornModEntities.FUMESHROOM_THROWER.get()
                        : nearby.size() >= 4 ? RadiationZoneRebornModEntities.TALL_TALL_TALL_TALL_TALL_WALKING_FUMESHROOM.get()
                        : RadiationZoneRebornModEntities.TALL_WALKING_FUMESHROOM.get();
                Entity next = GrowthActions.spawn(level, pos, type);
                if (next == null) return;
                if (!mushroom.isAlive() || nearby.size() >= 4 && nearby.subList(0, 4).stream().anyMatch(e -> !e.isAlive())) {
                    next.discard();
                    return;
                }
                if (nearby.size() >= 4) {
                    for (int i = 0; i < 4; i++) nearby.get(i).discard();
                    GrowthActions.award(player, "tall_tall_tall_tall_tall_fumeshroom");
                }
                if (red || green) {
                    if (next instanceof TamableAnimal pet && !pet.isTame()) pet.tame(player);
                    if (next instanceof FumeshroomWarriorEntity warrior) warrior.getEntityData().set(FumeshroomWarriorEntity.DATA_state, 2);
                    if (next instanceof FumeshroomThrowerEntity thrower) thrower.getEntityData().set(FumeshroomThrowerEntity.DATA_state, 2);
                    level.sendParticles(ParticleTypes.HEART, x, y + 0.5, z, 8, 0.4, 0.4, 0.4, 0.0);
                }
                if (mushroom.getEntityData().get(WalkingFumeshroomEntity.DATA_has_item)) {
                    ItemEntity drop = new ItemEntity(level, x, y, z, new ItemStack(RadiationZoneRebornModBlocks.FUMESHROOM.get()));
                    drop.setPickUpDelay(10);
                    level.addFreshEntity(drop);
                }
                mushroom.discard();
                GrowthActions.award(player, red || green ? "tame_fumeshroom" : "tall_fumeshroom");
            } else {
                mushroom.getEntityData().set(key, growth);
            }
            GrowthActions.pay(player, food);
            level.playSound(null, pos, bone ? SoundEvents.BONE_MEAL_USE : SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 1, 1);
            level.sendParticles(ParticleTypes.EGG_CRACK, x, y + 0.5, z, 8, 0.4, 0.4, 0.4, 0.01);
        } finally {
            GrowthActions.end(mushroom);
        }
    }
}
