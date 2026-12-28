package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.entity.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin({
        WarlockSoulEntity.class,
        GentleWarlockSoulEntity.class
})
abstract class WarlockThornsMixin {
    // 两种术灵在进入原版受伤判定前就能再次反伤，反弹本身仍按原倍率受伤。
    @Redirect(method = "hurt", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/mayoi/radiationzonereborn/procedures/WarlockSoulHurtProcedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;D)V"))
    private void rzr$once(LevelAccessor level, double x, double y, double z, Entity soul, Entity attacker,
                          double damage, DamageSource source, float amount) {
        if (!source.is(DamageTypes.THORNS)) WarlockSoulHurtProcedure.execute(level, x, y, z, soul, attacker, damage);
    }
}
