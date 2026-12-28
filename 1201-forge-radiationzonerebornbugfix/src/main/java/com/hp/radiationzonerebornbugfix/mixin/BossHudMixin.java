package com.hp.radiationzonerebornbugfix.mixin;

import java.util.HashMap;
import java.util.Map;
import net.mayoi.radiationzonereborn.ClientEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent.BossEventProgress;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(ClientEvent.class)
abstract class BossHudMixin {
    @Shadow(remap = false) private static int shakeDuration;
    @Shadow(remap = false) private static float shakeMagnitude;
    @Unique private static final Map<String, ResourceLocation> rzr$textures = new HashMap<>();

    @Inject(method = "onClientTick", at = @At("HEAD"), remap = false)
    private static void rzr$clear(ClientTickEvent event, CallbackInfo ci) {
        if (Minecraft.getInstance().level == null) {
            shakeDuration = 0;
            shakeMagnitude = 0;
            ClientEvent.BOSSES.clear();
        }
    }

    @Inject(method = "onRenderBossBar", at = @At("HEAD"), cancellable = true, remap = false)
    private static void rzr$match(BossEventProgress event, CallbackInfo ci) {
        var level = Minecraft.getInstance().level;
        for (var it = ClientEvent.BOSSES.iterator(); it.hasNext();) {
            Mob boss = it.next();
            if (boss.isRemoved() || boss.level() != level) it.remove();
        }
        for (Mob boss : ClientEvent.BOSSES) {
            if (boss.getUUID().equals(event.getBossEvent().getId())) return;
        }
        ci.cancel();
    }

    @Redirect(method = "onRenderBossBar", remap = false, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/resources/ResourceLocation;fromNamespaceAndPath(Ljava/lang/String;Ljava/lang/String;)Lnet/minecraft/resources/ResourceLocation;"))
    private static ResourceLocation rzr$texture(String namespace, String path) {
        ResourceLocation texture = rzr$textures.get(path);
        if (texture == null) {
            texture = ResourceLocation.fromNamespaceAndPath(namespace, path);
            rzr$textures.put(path, texture);
        }
        return texture;
    }
}
