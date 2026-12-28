package com.hp.radiationzonerebornbugfix;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.event.ForgeEventFactory;

public final class BossBlocks {
    // 暴君和灾厄共用的破坏过程只带坐标，调用期间保留真实来源。
    public static final ThreadLocal<Entity> SOURCE = new ThreadLocal<>();

    public static boolean destroy(LevelAccessor world, BlockPos pos, boolean drops, Entity actor) {
        if (!FixConfig.BOSS_RULES.get()) return world.destroyBlock(pos, drops);
        if (!(world instanceof ServerLevel level) || !level.isInWorldBounds(pos) || !level.hasChunkAt(pos)
                || !level.getWorldBorder().isWithinBounds(pos)) return false;
        var state = level.getBlockState(pos);
        if (state.isAir() || !ForgeEventFactory.getMobGriefingEvent(level, actor)) return false;
        if (actor instanceof LivingEntity living && (!state.canEntityDestroy(level, pos, living)
                || !ForgeEventFactory.onEntityDestroyBlock(living, pos, state))) return false;
        return level.destroyBlock(pos, true, actor);
    }
}
