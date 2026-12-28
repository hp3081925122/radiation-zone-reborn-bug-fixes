package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.ClientPackets;
import java.util.function.Supplier;
import net.mayoi.radiationzonereborn.network.MenuStateUpdateMessage;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent.Context;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MenuStateUpdateMessage.class)
abstract class MenuPacketMixin {
    @Shadow(remap = false) @Final private int elementType;
    @Shadow(remap = false) @Final private String name;
    @Shadow(remap = false) @Final private Object elementState;

    @Inject(method = "handler", at = @At("HEAD"), cancellable = true, remap = false)
    private static void rzr$handle(MenuStateUpdateMessage message, Supplier<Context> supplier, CallbackInfo ci) {
        ci.cancel();
        Context context = supplier.get();
        context.setPacketHandled(true);
        // 两个箱子界面都没有可由客户端编辑的状态字段。
        if (context.getDirection() != NetworkDirection.PLAY_TO_CLIENT) return;
        MenuPacketMixin packet = (MenuPacketMixin)(Object) message;
        int kind = packet.elementType;
        String key = packet.name;
        Object value = packet.elementState;
        if (key == null || key.length() > 256) return;
        if (!(kind == 0 && value instanceof String text && text.length() <= 8192
                || kind == 1 && value instanceof Boolean
                || kind == 2 && value instanceof Double number && Double.isFinite(number))) return;
        context.enqueueWork(() -> ClientPackets.menu(context, kind, key, value));
    }
}
