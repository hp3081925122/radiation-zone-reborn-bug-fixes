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

@Mixin(LittleFluorescenceClickProcedure.class)
abstract class FluorescenceGrowthMixin {
    @Inject(method = "execute", remap = false, cancellable = true, at = @At("HEAD"))
    private static void rzr$grow(LevelAccessor world, double x, double y, double z, Entity source, Entity actor,
                                ItemStack stack, CallbackInfoReturnable<InteractionResult> cir) {
        if (!FixConfig.ISOLATE_SUMMONS.get() || !(source instanceof LittleFluorescenceEntity little)
                || !(actor instanceof Player player) || little.getOwner() != player
                || little.getEntityData().get(LittleFluorescenceEntity.DATA_is_angry)
                || little.getEntityData().get(LittleFluorescenceEntity.DATA_size) < 20
                || !stack.is(RadiationZoneRebornModBlocks.GLOWING_CHISELED_DECAYED_STONE.get().asItem())) return;
        cir.setReturnValue(InteractionResult.SUCCESS);
        if (!(world instanceof ServerLevel level) || !GrowthActions.begin(little)) return;
        try {
            if (!(GrowthActions.spawn(level, BlockPos.containing(x, y, z),
                    RadiationZoneRebornModEntities.GENTLE_IRRADIANT.get()) instanceof GentleIrradiantEntity next)) return;
            next.tame(player);
            next.getEntityData().set(GentleIrradiantEntity.DATA_state, little.getEntityData().get(LittleFluorescenceEntity.DATA_state));
            GrowthActions.pay(player, stack);
            little.discard();
            GrowthActions.award(player, "craft_gentle_irradiant");
            level.sendParticles(ParticleTypes.HEART, x, y + next.getBbHeight(), z, 1, 0, 0, 0, 0);
        } finally {
            GrowthActions.end(little);
        }
    }

    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", ordinal = 0, remap = true,
            target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private static void rzr$feed(ItemStack stack, int cost, LevelAccessor world, double x, double y, double z,
                                 Entity source, Entity actor, ItemStack food) {
        if (!FixConfig.ISOLATE_SUMMONS.get() || !(actor instanceof Player player) || !player.getAbilities().instabuild) stack.shrink(cost);
    }
}
