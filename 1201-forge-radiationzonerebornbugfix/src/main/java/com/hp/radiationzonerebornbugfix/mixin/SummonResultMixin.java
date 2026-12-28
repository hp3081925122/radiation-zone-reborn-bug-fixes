package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import java.util.List;
import java.util.function.Predicate;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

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
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/EntityType;spawn(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/MobSpawnType;)Lnet/minecraft/world/entity/Entity;"))
    private static Entity rzr$spawn(EntityType<?> type, ServerLevel level, BlockPos pos, MobSpawnType reason) {
        Entity result = type.spawn(level, pos, reason);
        SummonCast cast = SummonCast.CURRENT.get();
        if (cast != null && result != null && result.isAddedToWorld() && !result.isRemoved()) cast.spawned.add(result);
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
