package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.procedures.HitCancelProcedure;
import net.mayoi.radiationzonereborn.procedures.TameableHurtProcedure;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(HitCancelProcedure.class)
abstract class ExplosionMixin {
    // 仅匹配事件过程类带 Event 参数的私有 execute 重载，避免命中仅转发的公有重载。
    @Redirect(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;DDLnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)V",
            remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/damagesource/DamageSource;is(Lnet/minecraft/resources/ResourceKey;)Z"))
    private static boolean rzr$explosion(DamageSource source, ResourceKey<DamageType> type) {
        return type == DamageTypes.EXPLOSION ? source.is(DamageTypeTags.IS_EXPLOSION) : source.is(type);
    }
}
