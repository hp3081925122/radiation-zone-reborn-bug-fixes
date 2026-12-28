package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin({
        GiantRatTick2Procedure.class,
        HeavyFumeshroomTickProcedure.class,
        VesicabombTickProcedure.class,
        VesicabugLeaderTickProcedure.class,
        WalkingFumeshroomTickProcedure.class,
        WastelandVelociraptorTickProcedure.class,
        AberrantWastelandScallopTickProcedure.class,
        ActivePeatGhostTickProcedure.class,
        GentlePeatGhostTickProcedure.class,
        GentleSiltGiantTickProcedure.class,
        GhostTickProcedure.class,
        MudArmorTickProcedure.class,
        MuddyTickProcedure.class,
        PeatGhostTickProcedure.class,
        PeatVesselTickProcedure.class,
        SiltGiantTickProcedure.class,
        StonecrawCrabTickProcedure.class,
        DecayedGiantTickProcedure.class,
        DecayedStoneCreeperTickProcedure.class,
        DecayedTotemTickProcedure.class,
        FluorescenceTickProcedure.class,
        GentleDecayedGiantTickProcedure.class,
        GentleFluorescenceTickProcedure.class,
        GentleRadiantTickProcedure.class,
        GentleRadienTickProcedure.class,
        IrradiantTickProcedure.class,
        LittleFluorescenceTickProcedure.class,
        LivingDecayedFistTickProcedure.class,
        LivingRadianceCrystalSwordTickProcedure.class,
        RadienBruteTickProcedure.class,
        RadienTickProcedure.class,
        GentleRimeTickProcedure.class,
        GentleWarlockSoulTickProcedure.class,
        IceBergTickProcedure.class,
        IceSpikeShieldTickProcedure.class,
        IceSpikeTickProcedure.class,
        LivingIceCrystalSwordTickProcedure.class,
        LivingWarlockBookTickProcedure.class,
        MinotaurSkeletonCrossbowerTickProcedure.class,
        MinotaurSkeletonTickProcedure.class,
        RadiationSkeletonTickProcedure.class,
        RimeTickProcedure.class,
        SoulBoneSpawnTickProcedure.class,
        SoulBoneSpikeTickProcedure.class,
        WarlockSoulTickProcedure.class,
        AberrantTickProcedure.class,
        FishTrapTickProcedure.class,
        InsaneTickProcedure.class,
        LivingCrimsonRapierTickProcedure.class,
        RadiationZonePortalTickProcedure.class,
        SneezeParticleSpawnProcedure.class,
        TeleportProcedure.class,
        DustormEyeBlockTickProcedure.class,
        DustormTickProcedure.class,
        GiantrockGolemTickProcedure.class,
        GreaterDustormTickProcedure.class,
        HardrockBeastTickProcedure.class,
        LivingSandStarHammerTickProcedure.class,
        IrrdiantDeathProcedure.class,
        SandBallTickProcedure.class,
        SandBombTickProcedure.class,
        SandstoneWitherTickProcedure.class,
        SedisilverGolemTickProcedure.class,
        TyrantEyeTickProcedure.class,
        WastelandsTyrantTickProcedure.class
})
abstract class TickRandomMixin {
    // 所有调用只取一次随机数，不改变世界随机序列、概率或粒子数量。
    @Unique private static final ThreadLocal<RandomSource> rzr$random = ThreadLocal.withInitial(RandomSource::create);

    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/util/RandomSource;create()Lnet/minecraft/util/RandomSource;"))
    private static RandomSource rzr$source() {
        return rzr$random.get();
    }
}
