package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraftforge.eventbus.api.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(DecayTickProcedure.class)
abstract class DecayBoundsMixin {
    // 同步属性只在服务端修改。客户端原有的传送门冷却计数继续执行。
    @Redirect(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/Entity;)V",
            remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/ai/attributes/AttributeInstance;setBaseValue(D)V"))
    private static void rzr$clamp(AttributeInstance value, double next, Event event, LevelAccessor world, Entity entity) {
        if (!world.isClientSide()) value.setBaseValue(Double.isFinite(next) ? Math.max(0, Math.min(180, next)) : 0);
    }
}
