package com.hp.radiationzonerebornbugfix.mixin;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.mayoi.radiationzonereborn.RadiationZoneRebornMod;
import net.mayoi.radiationzonereborn.network.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkEvent.Context;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({
        MenuStateUpdateMessage.class,
        MountAttackMessage.class,
        MountSkill1Message.class,
        MountSkill2Message.class,
        RecyclingMagicSwordsMessage.class
})
abstract class DeferredPacketsMixin {
    @Redirect(method = "registerMessage", remap = false, at = @At(value = "INVOKE",
            target = "Lnet/mayoi/radiationzonereborn/RadiationZoneRebornMod;addNetworkMessage(Ljava/lang/Class;Ljava/util/function/BiConsumer;Ljava/util/function/Function;Ljava/util/function/BiConsumer;)V"))
    private static <T> void rzr$register(Class<T> type, BiConsumer<T, FriendlyByteBuf> encoder,
                                         Function<FriendlyByteBuf, T> decoder, BiConsumer<T, Supplier<Context>> handler,
                                         FMLCommonSetupEvent event) {
        event.enqueueWork(() -> RadiationZoneRebornMod.addNetworkMessage(type, encoder, decoder, handler));
    }
}
