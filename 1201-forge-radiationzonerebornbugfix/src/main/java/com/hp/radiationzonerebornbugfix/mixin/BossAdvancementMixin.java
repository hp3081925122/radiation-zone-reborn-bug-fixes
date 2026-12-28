package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.entity.*;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.server.PlayerAdvancements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({
        SandstoneWitherEntity.class,
        WastelandsTyrantEntity.class
})
abstract class BossAdvancementMixin {
    @Redirect(method = "hurt", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/server/PlayerAdvancements;getOrStartProgress(Lnet/minecraft/advancements/Advancement;)Lnet/minecraft/advancements/AdvancementProgress;"))
    private AdvancementProgress rzr$progress(PlayerAdvancements owner, Advancement advancement) {
        // 原循环仅遍历剩余条件，空进度会跳过该条并保留后续结算。
        return advancement == null ? new AdvancementProgress() : owner.getOrStartProgress(advancement);
    }
}
