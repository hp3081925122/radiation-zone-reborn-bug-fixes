package com.hp.radiationzonerebornbugfix.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mayoi.radiationzonereborn.block.entity.CrimsonCrystalLanternBlockEntity;
import net.mayoi.radiationzonereborn.client.renderer.block.CrimsonCrystalLanternRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(CrimsonCrystalLanternRenderer.class)
abstract class LanternRenderMixin {
    @Inject(method = "render(Lnet/mayoi/radiationzonereborn/block/entity/CrimsonCrystalLanternBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void rzr$requireWorld(CrimsonCrystalLanternBlockEntity lantern, float partialTick, PoseStack pose,
                                  MultiBufferSource buffers, int light, int overlay, CallbackInfo ci) {
        if (lantern.getLevel() == null) ci.cancel();
    }
}
