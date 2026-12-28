package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.init.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.eventbus.api.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(MakeSedisilverGolemProcedure.class)
abstract class GolemAssemblyMixin {
    // 六个原分支的首个写操作。保留原结构校验、消耗顺序和进度发放。
    @Inject(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/Entity;)V",
            cancellable = true, remap = false, at = @At(value = "INVOKE", remap = true, ordinal = 0,
            target = "Lnet/minecraft/world/level/LevelAccessor;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private static void rzr$calamity(Event event, LevelAccessor world, double x, double y, double z,
                                   BlockState state, Entity user, CallbackInfo ci) {
        rzr$assemble(world, x, y, z, RadiationZoneRebornModEntities.SILVER_CALAMITY.get(), ci);
    }

    @Inject(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/Entity;)V",
            cancellable = true, remap = false, at = @At(value = "INVOKE", remap = true, ordinal = 1,
            target = "Lnet/minecraft/world/level/LevelAccessor;destroyBlock(Lnet/minecraft/core/BlockPos;Z)Z"))
    private static void rzr$silverX(Event event, LevelAccessor world, double x, double y, double z,
                                   BlockState state, Entity user, CallbackInfo ci) {
        rzr$assemble(world, x, y, z, RadiationZoneRebornModEntities.SEDISILVER_GOLEM.get(), ci);
    }

    @Inject(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/Entity;)V",
            cancellable = true, remap = false, at = @At(value = "INVOKE", remap = true, ordinal = 6,
            target = "Lnet/minecraft/world/level/LevelAccessor;destroyBlock(Lnet/minecraft/core/BlockPos;Z)Z"))
    private static void rzr$silverZ(Event event, LevelAccessor world, double x, double y, double z,
                                   BlockState state, Entity user, CallbackInfo ci) {
        rzr$assemble(world, x, y, z, RadiationZoneRebornModEntities.SEDISILVER_GOLEM.get(), ci);
    }

    @Inject(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/Entity;)V",
            cancellable = true, remap = false, at = @At(value = "INVOKE", remap = true, ordinal = 11,
            target = "Lnet/minecraft/world/level/LevelAccessor;destroyBlock(Lnet/minecraft/core/BlockPos;Z)Z"))
    private static void rzr$rockX(Event event, LevelAccessor world, double x, double y, double z,
                                   BlockState state, Entity user, CallbackInfo ci) {
        rzr$assemble(world, x, y, z, RadiationZoneRebornModEntities.GIANTROCK_GOLEM.get(), ci);
    }

    @Inject(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/Entity;)V",
            cancellable = true, remap = false, at = @At(value = "INVOKE", remap = true, ordinal = 16,
            target = "Lnet/minecraft/world/level/LevelAccessor;destroyBlock(Lnet/minecraft/core/BlockPos;Z)Z"))
    private static void rzr$rockZ(Event event, LevelAccessor world, double x, double y, double z,
                                   BlockState state, Entity user, CallbackInfo ci) {
        rzr$assemble(world, x, y, z, RadiationZoneRebornModEntities.GIANTROCK_GOLEM.get(), ci);
    }

    @Inject(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/Entity;)V",
            cancellable = true, remap = false, at = @At(value = "INVOKE", remap = true, ordinal = 21,
            target = "Lnet/minecraft/world/level/LevelAccessor;destroyBlock(Lnet/minecraft/core/BlockPos;Z)Z"))
    private static void rzr$sand(Event event, LevelAccessor world, double x, double y, double z,
                                   BlockState state, Entity user, CallbackInfo ci) {
        rzr$assemble(world, x, y, z, RadiationZoneRebornModEntities.SANDSTONE_GOLEM.get(), ci);
    }

    @Unique
    private static void rzr$assemble(LevelAccessor world, double x, double y, double z, EntityType<?> type, CallbackInfo ci) {
        if (!FixConfig.ISOLATE_SUMMONS.get()) return;
        if (!(world instanceof ServerLevel level)) {
            ci.cancel();
            return;
        }
        Entity golem = type.spawn(level, BlockPos.containing(x, y - 2.0, z), MobSpawnType.MOB_SUMMONED);
        if (golem == null || golem.isRemoved() || !golem.isAddedToWorld()) {
            Radiationzonerebornbugfix.LOG.debug("Golem assembly rejected at {}, {}, {}", x, y, z);
            ci.cancel();
        }
    }

    // 原生成返回值仅用于空判断，成功分支为空。
    @Redirect(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/Entity;)V", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/EntityType;spawn(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/MobSpawnType;)Lnet/minecraft/world/entity/Entity;"))
    private static Entity rzr$once(EntityType<?> type, ServerLevel level, BlockPos pos, MobSpawnType reason) {
        return FixConfig.ISOLATE_SUMMONS.get() ? null : type.spawn(level, pos, reason);
    }
}
