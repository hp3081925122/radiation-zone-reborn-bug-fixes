package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.init.*;
import net.mayoi.radiationzonereborn.item.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin({
        FrostSoulRightClickBlockProcedure.class,
        PeatSoulfireRightClickBlockProcedure.class
})
abstract class SoulItemMixin {
    @Inject(method = "execute", remap = false, at = @At("HEAD"), cancellable = true)
    private static void rzr$soul(LevelAccessor world, double x, double y, double z, Direction face, Entity user,
                                 ItemStack stack, CallbackInfo ci) {
        if (!FixConfig.ISOLATE_SUMMONS.get()) return;
        ci.cancel();
        if (!(world instanceof ServerLevel level) || face == null || !(user instanceof Player player)) return;
        boolean frost = stack.getItem() instanceof FrostSoulItem;
        EntityType<?> type = frost ? RadiationZoneRebornModEntities.GENTLE_RIME.get() : RadiationZoneRebornModEntities.GENTLE_PEAT_GHOST.get();
        Entity result = type.spawn(level, BlockPos.containing(x, y, z).relative(face), MobSpawnType.MOB_SUMMONED);
        if (!(result instanceof TamableAnimal pet) || !pet.isAddedToWorld() || pet.isRemoved()) return;
        pet.tame(player);
        if (!player.getAbilities().instabuild) stack.shrink(1);
        double spread = frost ? 0 : 0.4;
        level.sendParticles(frost ? RadiationZoneRebornModParticleTypes.FALL_SNOW.get() : RadiationZoneRebornModParticleTypes.PEAT_PARTICLE.get(),
                pet.getX(), pet.getY() + 0.5, pet.getZ(), 12, spread, spread, spread, frost ? 0.1 : 0);
    }
}
