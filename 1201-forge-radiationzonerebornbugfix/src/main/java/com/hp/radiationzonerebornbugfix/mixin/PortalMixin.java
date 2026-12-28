package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.procedures.RadiationZonePortalInsideProcedure;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(RadiationZonePortalInsideProcedure.class)
abstract class PortalMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;send(Lnet/minecraft/network/protocol/Packet;)V"))
    private static void rzr$skipWin(ServerGamePacketListenerImpl connection, Packet<?> packet) {
        // 保留传送、能力、效果和音效同步，只移除要求客户端重生的通关包。
        if (packet instanceof ClientboundGameEventPacket game && game.getEvent() == ClientboundGameEventPacket.WIN_GAME) return;
        connection.send(packet);
    }
}
