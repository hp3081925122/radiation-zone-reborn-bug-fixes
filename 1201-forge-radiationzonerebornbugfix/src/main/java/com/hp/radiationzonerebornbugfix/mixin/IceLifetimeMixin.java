package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.entity.*;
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
        IcebergBombTickProcedure.class,
        RimeRodTickProcedure.class
})
abstract class IceLifetimeMixin {
    @Inject(method = "execute", remap = false, at = @At("HEAD"))
    private static void rzr$expire(LevelAccessor world, double x, double y, double z, Entity owner, Entity shot, CallbackInfo ci) {
        if (owner == null && shot != null && shot.tickCount > 100 && !world.isClientSide()) shot.discard();
    }
}
