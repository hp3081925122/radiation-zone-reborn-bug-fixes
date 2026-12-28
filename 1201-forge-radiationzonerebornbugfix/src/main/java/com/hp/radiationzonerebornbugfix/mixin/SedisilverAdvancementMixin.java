package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.procedures.MakeSedisilverGolemProcedure;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.server.PlayerAdvancements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// 保护沉银傀儡建造过程的缺失进度读取，精确绑定私有事件 execute 重载。
@Mixin(MakeSedisilverGolemProcedure.class)
abstract class SedisilverAdvancementMixin {
    @Redirect(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/Entity;)V",
            remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/server/PlayerAdvancements;getOrStartProgress(Lnet/minecraft/advancements/Advancement;)Lnet/minecraft/advancements/AdvancementProgress;"))
    private static AdvancementProgress rzr$progress(PlayerAdvancements owner, Advancement advancement) {
        return advancement == null ? new AdvancementProgress() : owner.getOrStartProgress(advancement);
    }
}
