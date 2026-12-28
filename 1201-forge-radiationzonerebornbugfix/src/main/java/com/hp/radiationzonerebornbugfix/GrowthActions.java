package com.hp.radiationzonerebornbugfix;

import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import java.util.HashSet;
import java.util.Set;

public final class GrowthActions {
    private static final ThreadLocal<Set<Entity>> ACTIVE = ThreadLocal.withInitial(HashSet::new);

    public static boolean begin(Entity source) {
        return !source.isRemoved() && source.isAlive() && ACTIVE.get().add(source);
    }

    public static void end(Entity source) {
        Set<Entity> active = ACTIVE.get();
        active.remove(source);
        if (active.isEmpty()) ACTIVE.remove();
    }

    public static Entity spawn(ServerLevel level, BlockPos pos, EntityType<?> type) {
        Entity result = type.spawn(level, pos, MobSpawnType.MOB_SUMMONED);
        if (result != null && result.isAddedToWorld() && !result.isRemoved()) return result;
        Radiationzonerebornbugfix.LOG.debug("Transformation rejected at {}", pos);
        return null;
    }

    public static void pay(Player player, ItemStack stack) {
        if (!player.getAbilities().instabuild) stack.shrink(1);
    }

    public static void award(Player user, String path) {
        if (!(user instanceof ServerPlayer player)) return;
        Advancement goal = player.server.getAdvancements().getAdvancement(ResourceLocation.fromNamespaceAndPath("radiation_zone_reborn", path));
        if (goal == null) return;
        for (String key : player.getAdvancements().getOrStartProgress(goal).getRemainingCriteria()) {
            player.getAdvancements().award(goal, key);
        }
    }

    private GrowthActions() {}
}
