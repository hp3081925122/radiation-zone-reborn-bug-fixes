package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.init.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(AttackEffectDecayProcedure.class)
abstract class DecayHitMixin {
    @Inject(method = "execute", remap = false, at = @At("HEAD"), cancellable = true)
    private static void rzr$protect(Entity attacker, Entity target, boolean decay, boolean effect, double amount,
                                    double amplifier, double duration, String kind, CallbackInfo ci) {
        if (target == null || target.level().isClientSide() || !Double.isFinite(amount)) {
            ci.cancel();
        } else if (FixConfig.COMBAT.get() && ("Attack".equals(kind) || "IndirectAttack".equals(kind))
                && PetTargets.protectedTarget(attacker, target)) {
            ci.cancel();
        }
    }

    // 间接攻击的跳转方向与直接攻击相反，原判断会只伤同队。
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", ordinal = 3, target = "Ljava/lang/String;equals(Ljava/lang/Object;)Z"))
    private static boolean rzr$indirect(String team, Object other) {
        return FixConfig.COMBAT.get() != team.equals(other);
    }

    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/ai/attributes/AttributeInstance;getValue()D"))
    private static double rzr$base(AttributeInstance value) {
        return value.getAttribute() == RadiationZoneRebornModAttributes.DECAY.get() ? value.getBaseValue() : value.getValue();
    }
}
