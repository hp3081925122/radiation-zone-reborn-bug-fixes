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
        SandstoneGolemTickProcedure.class,
        SandstoneWitherTickProcedure.class
})
abstract class SandGroupMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/EntityType;spawn(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/MobSpawnType;)Lnet/minecraft/world/entity/Entity;"))
    private static Entity rzr$record(EntityType<?> type, ServerLevel level, BlockPos pos, MobSpawnType reason,
                                      LevelAccessor world, double x, double y, double z, Entity caster) {
        Entity result = type.spawn(level, pos, reason);
        if (FixConfig.ISOLATE_SUMMONS.get() && caster instanceof SandSummons holder
                && result != null && result.isAddedToWorld() && !result.isRemoved()) holder.rzr$remember(result);
        return result;
    }

    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/level/LevelAccessor;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;"))
    private static List<Entity> rzr$current(LevelAccessor level, Class<Entity> type, AABB area, Predicate<Entity> predicate,
                                             LevelAccessor world, double x, double y, double z, Entity caster) {
        if (FixConfig.ISOLATE_SUMMONS.get() && caster instanceof SandSummons holder) return holder.rzr$takeSummons();
        return level.getEntitiesOfClass(type, area, predicate);
    }

    @Inject(method = "execute", remap = false, at = @At("RETURN"))
    private static void rzr$end(LevelAccessor world, double x, double y, double z, Entity caster, CallbackInfo ci) {
        if (caster instanceof SandSummons holder) holder.rzr$takeSummons();
    }
}
