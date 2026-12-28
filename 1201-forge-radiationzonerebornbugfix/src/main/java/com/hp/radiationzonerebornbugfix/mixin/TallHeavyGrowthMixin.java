package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.entity.*;
import net.mayoi.radiationzonereborn.init.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(TallWalkingFumeshroomRightClickProcedure.class)
abstract class TallHeavyGrowthMixin {
    @Inject(method = "execute", remap = false, cancellable = true, at = @At(value = "INVOKE", ordinal = 0, remap = true,
            target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private static void rzr$heavy(LevelAccessor world, double x, double y, double z, Entity source, Entity actor,
                                  ItemStack food, CallbackInfo cir) {
        if (HeavyGrowth.convert(world, x, y, z, source, actor, food)) cir.cancel();
    }
}
