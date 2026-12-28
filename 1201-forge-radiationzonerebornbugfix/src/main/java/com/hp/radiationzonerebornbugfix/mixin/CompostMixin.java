package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.init.RadiationZoneRebornModCompostableItems;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RadiationZoneRebornModCompostableItems.class)
abstract class CompostMixin {
    @Inject(method = "addComposterItems", at = @At("HEAD"), cancellable = true, remap = false)
    private static void rzr$onMainThread(FMLCommonSetupEvent event, CallbackInfo ci) {
        // 原方法只写入堆肥表，不读取事件。空参数仅用于执行排队后的原逻辑。
        if (event != null) {
            event.enqueueWork(() -> RadiationZoneRebornModCompostableItems.addComposterItems(null));
            ci.cancel();
        }
    }
}
