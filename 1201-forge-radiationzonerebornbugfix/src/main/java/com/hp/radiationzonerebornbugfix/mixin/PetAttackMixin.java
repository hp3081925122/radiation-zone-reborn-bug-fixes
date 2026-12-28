package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(TameableHurtProcedure.class)
abstract class PetAttackMixin {
    @Inject(method = "onEntityAttacked", at = @At("HEAD"), remap = false, cancellable = true)
    private static void rzr$preventFriendlyFire(LivingAttackEvent event, CallbackInfo ci) {
        if (PetTargets.protectedTarget(event.getSource().getEntity(), event.getEntity())) {
            event.setCanceled(true);
            ci.cancel();
        }
    }

    // 仅替换第一段主人比较，后续弹体免疫、阵营与装备效果照常判定。
    @Redirect(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)V",
            remap = false, at = @At(value = "INVOKE", ordinal = 0, remap = true,
            target = "Lnet/minecraft/world/entity/EntityType;is(Lnet/minecraft/tags/TagKey;)Z"))
    private static boolean rzr$skipReferenceComparison(EntityType<?> type, TagKey<EntityType<?>> tag) {
        return false;
    }
}
