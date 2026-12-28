package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.entity.*;
import net.mayoi.radiationzonereborn.init.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(AberrantEndProcedure.class)
abstract class ScallopChangeMixin {
    @Inject(method = "execute", remap = false, at = @At("HEAD"), cancellable = true)
    private static void rzr$change(LevelAccessor world, double x, double y, double z, Entity source, CallbackInfo ci) {
        if (!FixConfig.ISOLATE_SUMMONS.get() || !(source instanceof WastelandScallopEntity)) return;
        ci.cancel();
        if (!(world instanceof ServerLevel level) || !GrowthActions.begin(source)) return;
        try {
            var team = level.getScoreboard().getPlayersTeam(source.getStringUUID());
            Entity next = GrowthActions.spawn(level, BlockPos.containing(x, y, z), RadiationZoneRebornModEntities.ABERRANT_WASTELAND_SCALLOP.get());
            if (next == null) return;
            next.setYRot(level.getRandom().nextFloat() * 360);
            if (team != null) level.getScoreboard().addPlayerToTeam(next.getStringUUID(), team);
            level.sendParticles(ParticleTypes.EXPLOSION, source.getX(), source.getY() + source.getBbHeight() * 0.5, source.getZ(), 1, 0, 0, 0, 0);
            source.discard();
        } finally {
            GrowthActions.end(source);
        }
    }
}
