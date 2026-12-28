package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(TeleportProcedure.class)
abstract class RadienLandingMixin {
    @Inject(method = "execute", remap = false, at = @At("HEAD"), cancellable = true)
    private static void rzr$jump(LevelAccessor world, double x, double y, double z, Entity entity, double size, CallbackInfo ci) {
        if (!FixConfig.TELEPORT.get()) return;
        ci.cancel();
        if (!(world instanceof ServerLevel level) || !(entity instanceof LivingEntity mob) || !mob.isAlive()) return;
        var random = mob.getRandom();
        for (int i = 0; i < (int)(size * 2); i++) {
            double tx = x + random.nextInt(49) - 24;
            double ty = y + random.nextInt(49) - 24;
            double tz = z + random.nextInt(49) - 24;
            if (!level.hasChunkAt(BlockPos.containing(tx, ty, tz))) continue;
            for (; ty > y - 24; ty--) {
                BlockPos at = BlockPos.containing(tx, ty, tz);
                if (!level.isInWorldBounds(at.below()) || level.isOutsideBuildHeight(at.above(2))
                        || !level.getBlockState(at).is(Blocks.AIR) || !level.getBlockState(at.above()).is(Blocks.AIR)
                        || !level.getBlockState(at.above(2)).is(Blocks.AIR)
                        || !level.getBlockState(at.below()).isFaceSturdy(level, at.below(), Direction.UP)
                        || !Landings.clear(level, mob, tx, ty, tz)) continue;
                mob.teleportTo(tx, ty, tz);
                level.sendParticles(ParticleTypes.SNEEZE, x, y + mob.getBbHeight() / 2.0, z, 12, mob.getBbWidth() / 2.7,
                        mob.getBbHeight() / 2.7, mob.getBbWidth() / 2.7, 0.04);
                level.playSound(null, BlockPos.containing(x, y, z), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1, 1);
                return;
            }
        }
    }
}
