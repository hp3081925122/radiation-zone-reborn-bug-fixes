package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin({
        DecayedStoneCreeperRenderer.class,
        DecayedTotemRenderer.class,
        DustWhirlwindRenderer.class,
        FluorescenceRenderer.class,
        GentleIrradiantRenderer.class,
        GiantrockGolemRenderer.class,
        IrradiantRenderer.class,
        LittleFluorescenceRenderer.class,
        RadienBruteRenderer.class,
        SandstoneWitherRenderer.class,
        SilverCalamityRenderer.class,
        VesicabombRenderer.class,
        VesicabugLeaderRenderer.class,
        VesicabugRenderer.class,
        WastelandsTyrantRenderer.class
})
abstract class RendererTextureMixin {
    @Unique private ResourceLocation rzr$texture;

    @Redirect(method = "getTextureLocation", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/resources/ResourceLocation;parse(Ljava/lang/String;)Lnet/minecraft/resources/ResourceLocation;"))
    private ResourceLocation rzr$location(String path) {
        if (rzr$texture == null) rzr$texture = ResourceLocation.parse(path);
        return rzr$texture;
    }
}
