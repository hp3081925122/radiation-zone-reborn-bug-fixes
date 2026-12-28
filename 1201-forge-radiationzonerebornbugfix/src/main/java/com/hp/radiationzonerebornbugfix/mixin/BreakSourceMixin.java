package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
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
        WastelandsTyrantTickProcedure.class,
        SedisilverCalamityTickProcedure.class
})
abstract class BreakSourceMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE",
            target = "Lnet/mayoi/radiationzonereborn/procedures/WastelandsTyrantBreakProcedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDD)V"))
    private static void rzr$source(LevelAccessor world, double x, double y, double z,
                                    LevelAccessor level, double sx, double sy, double sz, Entity actor) {
        Entity previous = BossBlocks.SOURCE.get();
        BossBlocks.SOURCE.set(actor);
        try {
            WastelandsTyrantBreakProcedure.execute(world, x, y, z);
        } finally {
            if (previous == null) BossBlocks.SOURCE.remove();
            else BossBlocks.SOURCE.set(previous);
        }
    }
}
