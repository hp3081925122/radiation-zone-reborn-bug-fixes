package com.hp.radiationzonerebornbugfix;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;

public final class SpawnBatch implements AutoCloseable {
    private static final ThreadLocal<SpawnBatch> ACTIVE = new ThreadLocal<>();
    private final SpawnBatch parent;
    private List<Entity> pending;
    private int ringIndex;
    private double step;

    public static double ringAngle(double fallback, Entity projectile, boolean advance) {
        SpawnBatch batch = ACTIVE.get();
        if (batch == null || batch.step == 0 || !FixConfig.BONE_RING.get()) return fallback;
        double start = projectile.getPersistentData().getDouble("boneangle") + 90.0;
        double angle = Math.toRadians(start) + batch.step * batch.ringIndex;
        if (advance) batch.ringIndex++;
        return angle;
    }

    // 每次过程调用独立收集，嵌套事件返回或异常退出时恢复上一层。
    public SpawnBatch() {
        parent = ACTIVE.get();
        ACTIVE.set(this);
    }

    public static Entity record(Entity result) {
        SpawnBatch batch = ACTIVE.get();
        if (batch != null && result != null && result.isAddedToWorld() && !result.isRemoved()) {
            if (batch.pending == null) batch.pending = new ArrayList<>();
            batch.pending.add(result);
        }
        return result;
    }

    public static List<Entity> take(LevelAccessor world, Class<Entity> type, AABB area, Predicate<Entity> filter) {
        SpawnBatch batch = ACTIVE.get();
        if (batch == null) return world.getEntitiesOfClass(type, area, filter);
        List<Entity> group = batch.pending;
        batch.pending = null;
        if (group == null) return List.of();
        group.removeIf(e -> e.level() != world || e.isRemoved() || !e.isAddedToWorld() || !type.isInstance(e) || !filter.test(e));
        if (!group.isEmpty() && group.get(0) instanceof net.mayoi.radiationzonereborn.entity.SoulBoneSpikeEntity) {
            batch.ringIndex = 0;
            batch.step = Math.PI * 2 / group.size();
        }
        return group;
    }

    @Override
    public void close() {
        if (parent == null) ACTIVE.remove();
        else ACTIVE.set(parent);
    }
}
