package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import java.util.UUID;
import net.mayoi.radiationzonereborn.entity.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin({
        BoneMonsterTickProcedure.class,
        IceSpikeShieldTickProcedure.class,
        IceSpikeTickProcedure.class,
        SoulBoneSpikeTickProcedure.class,
        DustWhirlwindTickProcedure.class,
        EntityTickProcedure.class,
        TameableHurtProcedure.class
})
abstract class OwnerLookupMixin {
    // 只复用最近一次文本解析；实体是否在本维度仍由本次查询决定。
    @Unique private static final ThreadLocal<String> rzr$key = new ThreadLocal<>();
    @Unique private static final ThreadLocal<UUID> rzr$id = new ThreadLocal<>();

    @Inject(method = "getEntityFromUUID", remap = false, at = @At("HEAD"), cancellable = true)
    private static void rzr$lookup(ServerLevel level, String text, CallbackInfoReturnable<Entity> cir) {
        if (text == null || text.isEmpty()) {
            cir.setReturnValue(null);
            return;
        }
        if (!text.equals(rzr$key.get())) {
            try {
                rzr$id.set(UUID.fromString(text));
            } catch (IllegalArgumentException invalid) {
                rzr$id.remove();
            }
            if (text.length() <= 36) rzr$key.set(text);
            else rzr$key.remove();
        }
        UUID id = rzr$id.get();
        cir.setReturnValue(id == null ? null : level.getEntity(id));
    }
}
