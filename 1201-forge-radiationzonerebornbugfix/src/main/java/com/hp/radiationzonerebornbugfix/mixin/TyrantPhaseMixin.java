package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.FixConfig;
import net.mayoi.radiationzonereborn.entity.WastelandsTyrantEntity;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Monster;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// 修正荒原暴君按未结算伤害提前转阶段及三阶段被触发死亡后倒退复活的问题。
@Mixin(WastelandsTyrantEntity.class)
abstract class TyrantPhaseMixin extends Monster {
    protected TyrantPhaseMixin() {
        super(null, null);
    }

    // 无视无敌的强制处决伤害直接绕过睡眠与转阶段无敌拦截，避免无法清理实体。
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void rzr$bypassInvulnerableHurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (!FixConfig.BOSS_RULES.get()) {
            return;
        }
        if (source != null && source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            cir.setReturnValue(super.hurt(source, Math.max(0.0F, amount)));
        }
    }

    // 取消受击开头基于未结算原始伤害的提前致死判断，改由完整增减伤结算后的死亡流程统一接管。
    @Redirect(
            method = "hurt",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/mayoi/radiationzonereborn/entity/WastelandsTyrantEntity;getHealth()F"
            )
    )
    private float rzr$deferPhaseCheckToActualDeath(WastelandsTyrantEntity self) {
        return FixConfig.BOSS_RULES.get() ? Float.POSITIVE_INFINITY : self.getHealth();
    }

    // 统一在最终结算致死时推进阶段，补发击杀进度，并禁止三阶段演出期间倒退回二阶段复活。
    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void rzr$handlePhaseDeath(DamageSource source, CallbackInfo ci) {
        if (!FixConfig.BOSS_RULES.get()) {
            return;
        }
        WastelandsTyrantEntity boss = (WastelandsTyrantEntity) (Object) this;
        if (boss.level().isClientSide()) {
            return;
        }
        if (source != null && source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            boss.getEntityData().set(WastelandsTyrantEntity.DATA_in_phase, false);
            boss.getEntityData().set(WastelandsTyrantEntity.DATA_phase, 3);
            super.die(source);
            ci.cancel();
            return;
        }

        int phase = boss.getEntityData().get(WastelandsTyrantEntity.DATA_phase);
        boolean inPhase = boss.getEntityData().get(WastelandsTyrantEntity.DATA_in_phase);
        int phaseTick = boss.getEntityData().get(WastelandsTyrantEntity.DATA_phase_tick);

        if (phase <= 1) {
            boss.getEntityData().set(WastelandsTyrantEntity.DATA_phase, 2);
            boss.getEntityData().set(WastelandsTyrantEntity.DATA_in_phase, true);
            boss.getEntityData().set(WastelandsTyrantEntity.DATA_phase_tick, 0);
            boss.setHealth(1.0F);
            ci.cancel();
            return;
        }

        if (phase == 2) {
            if (inPhase) {
                // 一转二演出保护期内保持锁血与当前计数，不提前跳入三阶段。
                boss.setHealth(1.0F);
                ci.cancel();
                return;
            }
            rzr$grantKillAdvancement(source);
            boss.getEntityData().set(WastelandsTyrantEntity.DATA_phase, 3);
            boss.getEntityData().set(WastelandsTyrantEntity.DATA_in_phase, true);
            boss.getEntityData().set(WastelandsTyrantEntity.DATA_phase_tick, 0);
            boss.setHealth(1.0F);
            ci.cancel();
            return;
        }

        // 三阶段演出尚未到达第 80 刻结算前继续锁血完成演出，绝不退回二阶段复活。
        if (phaseTick < 80) {
            boss.getEntityData().set(WastelandsTyrantEntity.DATA_in_phase, true);
            boss.setHealth(1.0F);
            ci.cancel();
            return;
        }

        boss.getEntityData().set(WastelandsTyrantEntity.DATA_in_phase, false);
        super.die(source);
        ci.cancel();
    }

    @Unique
    private static void rzr$grantKillAdvancement(DamageSource source) {
        if (source == null) {
            return;
        }
        Entity attacker = source.getEntity();
        ServerPlayer player = null;
        if (attacker instanceof ServerPlayer sp) {
            player = sp;
        } else if (attacker instanceof TamableAnimal pet && pet.getOwner() instanceof ServerPlayer owner) {
            player = owner;
        }
        if (player == null || player.server == null) {
            return;
        }
        Advancement adv = player.server.getAdvancements().getAdvancement(
                ResourceLocation.tryBuild("radiation_zone_reborn", "kill_wastelands_tyrant"));
        if (adv == null) {
            return;
        }
        AdvancementProgress progress = player.getAdvancements().getOrStartProgress(adv);
        if (!progress.isDone()) {
            for (String criteria : progress.getRemainingCriteria()) {
                player.getAdvancements().award(adv, criteria);
            }
        }
    }
}
