package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.BuffBlocker;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(BuffBlocker.class)
abstract class SoulFractureMixin {
    @Unique private static final ResourceLocation rzr$fracture = ResourceLocation.fromNamespaceAndPath("legendary_monsters", "soul_fracture");

    @Inject(method = "onEffectApplicable", at = @At("HEAD"), remap = false, cancellable = true)
    private static void rzr$check(MobEffectEvent.Applicable event, CallbackInfo ci) {
        ci.cancel();
        if (event.getEffectInstance() != null && event.getEntity().getType().is(BuffBlocker.ModTags.RADIATION_ZONE_MOB)
                && rzr$fracture.equals(ForgeRegistries.MOB_EFFECTS.getKey(event.getEffectInstance().getEffect()))) {
            event.setResult(Event.Result.DENY);
        }
    }

    // 添加事件早于效果表写入，在此移除会误删未受保护实体的旧实例。
    @Inject(method = "onEffectAdded", at = @At("HEAD"), remap = false, cancellable = true)
    private static void rzr$preventRemoval(CallbackInfo ci) {
        ci.cancel();
    }
}
