package com.hp.radiationzonerebornbugfix.mixin;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.mayoi.radiationzonereborn.CameraShakePacket;
import net.mayoi.radiationzonereborn.RadiationZoneRebornMod;
import net.mayoi.radiationzonereborn.network.*;
import net.mayoi.radiationzonereborn.network.RadiationZoneRebornModVariables.PlayerVariablesSyncMessage;
import net.mayoi.radiationzonereborn.network.RadiationZoneRebornModVariables.SavedDataSyncMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent.Context;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RadiationZoneRebornMod.class)
abstract class NetworkMixin {
    @Shadow(remap = false) private static int messageID;

    @Inject(method = "addNetworkMessage", at = @At("HEAD"), cancellable = true, remap = false)
    private static <T> void rzr$direction(Class<T> type, BiConsumer<T, FriendlyByteBuf> encoder,
                                          Function<FriendlyByteBuf, T> decoder, BiConsumer<T, Supplier<Context>> handler,
                                          CallbackInfo ci) {
        // 原频道与编号保持不变，仅约束已核对的单向消息。
        NetworkDirection direction;
        if (type == CameraShakePacket.class || type == PlayerVariablesSyncMessage.class || type == SavedDataSyncMessage.class) {
            direction = NetworkDirection.PLAY_TO_CLIENT;
        } else if (type == MountAttackMessage.class || type == MountSkill1Message.class
                || type == MountSkill2Message.class || type == RecyclingMagicSwordsMessage.class) {
            direction = NetworkDirection.PLAY_TO_SERVER;
        } else return;
        RadiationZoneRebornMod.PACKET_HANDLER.registerMessage(messageID++, type, encoder, decoder, handler, Optional.of(direction));
        ci.cancel();
    }
}
