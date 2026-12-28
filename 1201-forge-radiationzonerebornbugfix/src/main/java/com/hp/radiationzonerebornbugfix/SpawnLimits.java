package com.hp.radiationzonerebornbugfix;

import java.util.ArrayList;
import net.mayoi.radiationzonereborn.init.RadiationZoneRebornModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.registries.ForgeRegistries;


public final class SpawnLimits {
    private SpawnLimits() {}

    public static boolean full(ServerLevel level, EntityType<?> type, BlockPos pos, int radius, int limit) {
        var found = new ArrayList<Entity>(Math.min(limit, 16));
        level.getEntities(type, new AABB(pos).inflate(radius), Entity::isAlive, found, limit);
        return found.size() >= limit;
    }

    public static void naturalSpawn(MobSpawnEvent.SpawnPlacementCheck event) {
        if (event.getSpawnType() != MobSpawnType.NATURAL || !event.getDefaultResult()
                || event.getResult() != Event.Result.DEFAULT || !FixConfig.SPEC.isLoaded()) return;
        int limit = FixConfig.NATURAL_CAP.get();
        if (limit == 0 || !(event.getLevel() instanceof ServerLevel level)) return;
        EntityType<?> type = event.getEntityType();
        var id = ForgeRegistries.ENTITY_TYPES.getKey(type);
        if (id == null || !"radiation_zone_reborn".equals(id.getNamespace())) return;
        // 自然生成代理会立即变为真正的巨鼠或迅猛龙，数量以转化后的实体为准。
        if (type == RadiationZoneRebornModEntities.GIANT_RAT_SPAWN_ENTITY.get()) type = RadiationZoneRebornModEntities.GIANT_RAT.get();
        if (type == RadiationZoneRebornModEntities.WASTELAND_VELOCIRAPTOR_SPAWN_ENTITY.get()) type = RadiationZoneRebornModEntities.WASTELAND_VELOCIRAPTOR.get();
        if (full(level, type, event.getPos(), 32, limit)) event.setResult(Event.Result.DENY);
    }
}
