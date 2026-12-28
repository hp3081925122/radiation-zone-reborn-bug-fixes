package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.init.RadiationZoneRebornModAttributes;
import net.mayoi.radiationzonereborn.network.RadiationZoneRebornModVariables;
import net.mayoi.radiationzonereborn.procedures.PlayerManaTickProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.eventbus.api.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerManaTickProcedure.class)
abstract class ManaMixin {
    @Inject(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private static void rzr$update(Event event, Entity entity, CallbackInfo ci) {
        ci.cancel();
        if (!(entity instanceof LivingEntity living)) return;
        var cap = living.getCapability(RadiationZoneRebornModVariables.PLAYER_VARIABLES).orElse(null);
        if (cap == null) return;
        var maxAttr = living.getAttribute(RadiationZoneRebornModAttributes.MAX_SUMMON_MANA.get());
        double max = maxAttr == null ? 0 : maxAttr.getValue();
        double mana = cap.Mana;
        double overlay = cap.ManaOverlay;
        if (mana < max) {
            var regen = living.getAttribute(RadiationZoneRebornModAttributes.MANA_REGENERATION.get());
            if (regen != null) mana += regen.getValue() * 0.05;
        }
        // 保留原顺序，先插值，再限制范围，最后处理满值吸附。
        if (mana != overlay) overlay += (mana - overlay) * 0.2;
        mana = Math.max(0, Math.min(mana, max));
        overlay = Math.max(0, Math.min(overlay, max));
        if (mana == max && overlay >= max - max * 0.005) overlay = mana;
        if (mana != cap.Mana || overlay != cap.ManaOverlay) {
            cap.Mana = mana;
            cap.ManaOverlay = overlay;
            cap.markSyncDirty();
        }
    }
}
