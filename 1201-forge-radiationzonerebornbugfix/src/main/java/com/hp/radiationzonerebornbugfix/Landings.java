package com.hp.radiationzonerebornbugfix;

import net.mayoi.radiationzonereborn.init.RadiationZoneRebornModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class Landings {
    private Landings() {}

    public static boolean clear(ServerLevel level, Entity entity, double x, double y, double z) {
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) return false;
        AABB box = entity.getBoundingBox().move(x - entity.getX(), y - entity.getY(), z - entity.getZ());
        var border = level.getWorldBorder();
        return box.minY >= level.getMinBuildHeight() && box.maxY <= level.getMaxBuildHeight()
                && box.minX >= border.getMinX() && box.maxX <= border.getMaxX()
                && box.minZ >= border.getMinZ() && box.maxZ <= border.getMaxZ()
                && level.hasChunksAt(BlockPos.containing(box.minX, box.minY, box.minZ), BlockPos.containing(box.maxX, box.maxY, box.maxZ))
                && level.noCollision(entity, box);
    }

    private static boolean valid(ServerLevel level, BlockPos pos, boolean existing, int height) {
        if (!level.isInWorldBounds(pos) || level.isOutsideBuildHeight(pos.above(height))) return false;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos base = pos.offset(dx, 0, dz);
                var state = level.getBlockState(base);
                if (existing) {
                    if (!state.is(dx == 0 && dz == 0 ? RadiationZoneRebornModBlocks.RADIATION_ZONE_PORTAL_BLOCK.get()
                            : RadiationZoneRebornModBlocks.DECAYED_STONE.get())) return false;
                } else if (!state.isAir() || level.getBlockEntity(base) != null) return false;
                for (int h = 1; h <= height; h++) if (!level.getBlockState(base.above(h)).isAir()) return false;
            }
        }
        return true;
    }

    private static BlockPos destination(ServerLevel level, BlockPos origin, int height) {
        var border = level.getWorldBorder();
        if (!level.isInWorldBounds(origin) || origin.getX() - 1 < border.getMinX() || origin.getX() + 2 > border.getMaxX()
                || origin.getZ() - 1 < border.getMinZ() || origin.getZ() + 2 > border.getMaxZ()) return null;
        // 优先找回程门，避免落脚点与门心相差一格时逐次平移、重复造门。
        for (int dy = 0; dy >= -3; dy--) {
            for (int dx = 0; dx >= -1; dx--) {
                for (int dz = 0; dz >= -1; dz--) {
                    BlockPos pos = origin.offset(dx, dy, dz);
                    if (level.getBlockState(pos).is(RadiationZoneRebornModBlocks.RADIATION_ZONE_PORTAL_BLOCK.get())
                            && border.isWithinBounds(pos.offset(-1, 0, -1)) && valid(level, pos, true, height)) return pos;
                }
            }
        }
        // 两端地形高差较大时，先复用同列的门，避免每次往返都新建平台。
        int distance = Math.max(origin.getY() - level.getMinBuildHeight(), level.getMaxBuildHeight() - 1 - origin.getY());
        for (int i = 1; i <= distance; i++) {
            BlockPos up = origin.above(i);
            if (up.getY() < level.getMaxBuildHeight() && level.getBlockState(up).is(RadiationZoneRebornModBlocks.RADIATION_ZONE_PORTAL_BLOCK.get())
                    && valid(level, up, true, height)) return up;
            BlockPos down = origin.below(i);
            if (i > 3 && down.getY() >= level.getMinBuildHeight() && level.getBlockState(down).is(RadiationZoneRebornModBlocks.RADIATION_ZONE_PORTAL_BLOCK.get())
                    && valid(level, down, true, height)) return down;
        }
        for (int i = 0; i < level.getMaxBuildHeight() - level.getMinBuildHeight(); i++) {
            if (valid(level, origin.above(i), false, height)) return origin.above(i);
            if (i > 0 && valid(level, origin.below(i), false, height)) return origin.below(i);
        }
        return null;
    }

    public static void travel(ServerPlayer player, ServerLevel level, double x, double y, double z, float yaw, float pitch) {
        if (!FixConfig.SAFE_PORTAL.get()) {
            player.teleportTo(level, x, y, z, yaw, pitch);
            return;
        }
        player.getPersistentData().remove("IsPortal");
        int height = Math.max(2, (int)Math.ceil(player.getBbHeight()));
        int baseY = Math.max(level.getMinBuildHeight(), Math.min((int)Math.floor(y), level.getMaxBuildHeight() - height - 1));
        BlockPos pos = destination(level, BlockPos.containing(x, baseY, z), height);
        if (pos == null) {
            Radiationzonerebornbugfix.LOG.debug("No empty portal site near {}, {}, {}", x, y, z);
            return;
        }
        boolean existing = level.getBlockState(pos).is(RadiationZoneRebornModBlocks.RADIATION_ZONE_PORTAL_BLOCK.get());
        if (existing) {
            player.teleportTo(level, pos.getX() + 1.5, pos.getY() + 1, pos.getZ() + 1.5, yaw, pitch);
            return;
        }
        // 先确认平台完整，再让玩家跨维。放置失败或传送取消时仅恢复本次仍未变化的方块。
        BlockPos[] cells = new BlockPos[9];
        BlockState[] before = new BlockState[9];
        BlockState stone = RadiationZoneRebornModBlocks.DECAYED_STONE.get().defaultBlockState();
        BlockState portal = RadiationZoneRebornModBlocks.RADIATION_ZONE_PORTAL_BLOCK.get().defaultBlockState();
        int index = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx != 0 || dz != 0) cells[index++] = pos.offset(dx, 0, dz);
            }
        }
        cells[8] = pos;
        int placed = 0;
        try {
            for (int i = 0; i < cells.length; i++) {
                BlockPos cell = cells[i];
                before[i] = level.getBlockState(cell);
                if (!before[i].isAir() || level.getBlockEntity(cell) != null
                        || !level.setBlock(cell, i == 8 ? portal : stone, 3)) return;
                placed++;
            }
            if (!valid(level, pos, true, height)) return;
            player.teleportTo(level, pos.getX() + 1.5, pos.getY() + 1, pos.getZ() + 1.5, yaw, pitch);
        } finally {
            if (player.level() != level) {
                for (int i = placed - 1; i >= 0; i--) {
                    if (level.getBlockState(cells[i]) == (i == 8 ? portal : stone)) {
                        level.setBlock(cells[i], before[i], 3);
                    }
                }
            }
        }
    }
}
