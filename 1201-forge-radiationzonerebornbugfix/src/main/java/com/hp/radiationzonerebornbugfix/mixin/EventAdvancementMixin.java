package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.procedures.HitCancelProcedure;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.server.PlayerAdvancements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// 保护 HitCancelProcedure 的缺失进度读取，精确绑定私有事件 execute 重载。
@Mixin(HitCancelProcedure.class)
abstract class EventAdvancementMixin {
    @Redirect(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;DDLnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)V",
            remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/server/PlayerAdvancements;getOrStartProgress(Lnet/minecraft/advancements/Advancement;)Lnet/minecraft/advancements/AdvancementProgress;"))
    private static AdvancementProgress rzr$progress(PlayerAdvancements owner, Advancement advancement) {
        return advancement == null ? new AdvancementProgress() : owner.getOrStartProgress(advancement);
    }
}
