package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.ClientPackets;
import java.util.function.Supplier;
import net.mayoi.radiationzonereborn.network.RadiationZoneRebornModVariables.PlayerVariablesSyncMessage;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent.Context;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerVariablesSyncMessage.class)
abstract class VariablePacketMixin {
    @Inject(method = "handleData", at = @At("HEAD"), cancellable = true, remap = false)
    private static void rzr$sync(PlayerVariablesSyncMessage packet, Supplier<Context> supplier, CallbackInfo ci) {
        ci.cancel();
        Context context = supplier.get();
        context.setPacketHandled(true);
        if (context.getDirection() == NetworkDirection.PLAY_TO_CLIENT && packet.data() != null) {
            context.enqueueWork(() -> ClientPackets.sync(context, packet.data()));
        }
    }
}
