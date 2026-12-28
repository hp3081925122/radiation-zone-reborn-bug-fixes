package com.hp.radiationzonerebornbugfix;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class PlantSpread {
    private PlantSpread() {}

    public static void tryGrow(ServerLevel level, double x, double y, double z, BlockState state, boolean checkSurvival) {
        // 对原九格无放回随机抽取，预检查后场地若发生变化也能结束。
        int[] remaining = {0, 1, 2, 3, 4, 5, 6, 7, 8};
        for (int count = remaining.length; count > 0; count--) {
            int index = level.getRandom().nextInt(count);
            int cell = remaining[index];
            remaining[index] = remaining[count - 1];
            BlockPos pos = BlockPos.containing(x + cell % 3 - 1, y, z + cell / 3 - 1);
            if (!level.isInWorldBounds(pos) || !level.getWorldBorder().isWithinBounds(pos)
                    || !level.hasChunkAt(pos) || !level.getBlockState(pos).is(Blocks.AIR)) continue;
            BlockPos floor = pos.below();
            if (!level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP)
                    || checkSurvival && !state.canSurvive(level, pos)) continue;
            level.setBlock(pos, state, 3);
            return;
        }
    }
}
