package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.entity.*;
import net.mayoi.radiationzonereborn.init.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin({
        AberrantWastelandScallopClickProcedure.class,
        GhostRightClickProcedure.class,
        PeatVesselClickProcedure.class,
        GentleRadiantClickProcedure.class
})
abstract class ExchangeCostMixin {
    @Inject(method = "execute", remap = false, at = @At("HEAD"), cancellable = true)
    private static void rzr$valid(LevelAccessor world, double x, double y, double z, Entity target, Entity actor,
                                  ItemStack stack, CallbackInfoReturnable<InteractionResult> cir) {
        if (FixConfig.INTERACTIONS.get() && (target == null || !target.isAlive() || !(actor instanceof Player player)
                || player.isSpectator() || player.level() != target.level())) cir.setReturnValue(InteractionResult.PASS);
    }

    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private static void rzr$pay(ItemStack stack, int count, LevelAccessor world, double x, double y, double z,
                                Entity target, Entity actor, ItemStack held) {
        if (FixConfig.INTERACTIONS.get()) {
            if (world.isClientSide()) return;
            // 补盾判断应读取交互者的创造能力，保留结晶兑换分支原有代价。
            if (target instanceof GentleIrradiantEntity && actor instanceof Player player && player.getAbilities().instabuild
                    && held.is(RadiationZoneRebornModBlocks.RADIANCE_CRYSTAL_BLOCK.get().asItem())) return;
        }
        stack.shrink(count);
    }
}
