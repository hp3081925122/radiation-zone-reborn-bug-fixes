package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.block.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(RadiationZonePortalTickProcedure.class)
abstract class PortalCounterMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/level/LevelAccessor;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private static boolean rzr$counter(LevelAccessor level, BlockPos pos, BlockState next, int flags) {
        // 只有粒子过程读取此属性，保留原计数和框架判定，略过邻居与客户端广播。
        return level.setBlock(pos, next, FixConfig.IDLE_TICKS.get() ? Block.UPDATE_KNOWN_SHAPE : flags);
    }
}
