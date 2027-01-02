package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.Radiationzonerebornbugfix;
import com.hp.radiationzonerebornbugfix.SummonCast;
import java.util.List;
import java.util.function.Predicate;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({
        CrimsonRapierUseProcedure.class,
        CrystallizedWarlockHeartUseProcedure.class,
        DecayedFistUseProcedure.class,
        EnrichedPureRadianceCrystalUseProcedure.class,
        FluorescentGiantStoneUseProcedure.class,
        FrostSoulBagRightClickBlockProcedure.class,
        FumeshroomSporesUseProcedure.class,
        MagicIceCrystalSwordUseProcedure.class,
        MagicRadianceCrystalSwordUseProcedure.class,
        MudBadgeUseProcedure.class,
        OverflowedGhostSproutUseProcedure.class,
        PureRadianceCrystalUseProcedure.class,
        RadiationSkullUseProcedure.class,
        RadioactiveSourceUseProcedure.class,
        SandStarHammerUseProcedure.class,
        SiltSternumUseProcedure.class,
        SoulPeatUseProcedure.class,
        WarlockBookUseProcedure.class
})
abstract class SummonResultMixin {
    // 施法者是首个 Entity，第二个是召唤结果。只观察首次赋值，避免与忆庭争用生成调用。
    @ModifyVariable(method = "execute", remap = false, at = @At(value = "STORE", ordinal = 0), ordinal = 1)
    private static Entity rzr$trackSpawn(Entity result) {
        SummonCast cast = SummonCast.CURRENT.get();
        if (cast == null) return result;
        if (result != null && result.isAddedToWorld() && !result.isRemoved()) {
            cast.spawned.add(result);
        } else {
            Radiationzonerebornbugfix.LOG.debug("Ignoring summon result that did not enter the level: {}", result);
        }
        return result;
    }

    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/level/LevelAccessor;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;"))
    private static List<Entity> rzr$select(LevelAccessor world, Class<Entity> type, AABB area, Predicate<Entity> filter) {
        SummonCast cast = SummonCast.CURRENT.get();
        return cast == null ? world.getEntitiesOfClass(type, area, filter) : cast.spawned;
    }

    @Inject(method = "execute", remap = false, cancellable = true,
            at = @At(value = "INVOKE", target = "Ljava/util/List;stream()Ljava/util/stream/Stream;"))
    private static void rzr$checkSpawn(CallbackInfo ci) {
        SummonCast cast = SummonCast.CURRENT.get();
        if (cast != null && cast.spawned.isEmpty()) {
            Radiationzonerebornbugfix.LOG.debug("No summon entered the level, skipping payment");
            ci.cancel();
        }
    }
}
