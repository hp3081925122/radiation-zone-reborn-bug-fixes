package com.hp.radiationzonerebornbugfix;

import net.mayoi.radiationzonereborn.entity.*;
import net.mayoi.radiationzonereborn.init.RadiationZoneRebornModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;

public final class HeavyGrowth {
    public static boolean convert(LevelAccessor world, double x, double y, double z, Entity source, Entity actor, ItemStack food) {
        if (!FixConfig.ISOLATE_SUMMONS.get() || !(source instanceof LivingEntity living) || !(actor instanceof Player player)) return false;
        var effect = living.getEffect(MobEffects.DAMAGE_BOOST);
        if (effect == null || effect.getAmplifier() < 1) return false;
        if (!(world instanceof ServerLevel level) || !GrowthActions.begin(source)) return true;
        try {
            BlockPos pos = BlockPos.containing(x, y, z);
            if (!(GrowthActions.spawn(level, pos, RadiationZoneRebornModEntities.HEAVY_FUMESHROOM.get()) instanceof HeavyFumeshroomEntity heavy)) return true;
            if (source instanceof TamableAnimal pet && !heavy.isTame()) {
                if (pet.getOwner() == player) heavy.tame(player);
                if (pet instanceof FumeshroomThrowerEntity thrower)
                    heavy.getEntityData().set(HeavyFumeshroomEntity.DATA_ARMOR, thrower.getEntityData().get(FumeshroomThrowerEntity.DATA_armor));
                if (pet instanceof FumeshroomWarriorEntity warrior)
                    heavy.getEntityData().set(HeavyFumeshroomEntity.DATA_ARMOR, warrior.getEntityData().get(FumeshroomWarriorEntity.DATA_armor));
            }
            GrowthActions.pay(player, food);
            level.playSound(null, pos, SoundEvents.GENERIC_EAT, SoundSource.HOSTILE, 1, 1);
            level.sendParticles(ParticleTypes.EGG_CRACK, x, y + 0.7, z, 12, 0.5, 0.5, 0.5, 0.01);
            source.discard();
            GrowthActions.award(player, "summon_heavy_fumeshroom");
            return true;
        } finally {
            GrowthActions.end(source);
        }
    }

    private HeavyGrowth() {}
}
