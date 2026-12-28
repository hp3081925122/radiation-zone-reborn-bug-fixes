package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.FixConfig;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityType.class)
abstract class TrackingMixin {
    // 返回点已执行加载器的供应器，原版默认供应器在同一条路径中读取原版字段。
    @Inject(method = "clientTrackingRange", at = @At("RETURN"), cancellable = true)
    private void rzr$cap(CallbackInfoReturnable<Integer> cir) {
        if (!FixConfig.SPEC.isLoaded()) return;
        int limit = FixConfig.TRACKING.get();
        if (limit == 0 || cir.getReturnValueI() <= limit) return;
        var id = ForgeRegistries.ENTITY_TYPES.getKey((EntityType<?>)(Object)this);
        if (id != null && "radiation_zone_reborn".equals(id.getNamespace())) cir.setReturnValue(limit);
    }
}
