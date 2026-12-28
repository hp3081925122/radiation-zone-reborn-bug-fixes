package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.entity.*;
import net.mayoi.radiationzonereborn.init.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(TyrantEyeRightClickProcedure.class)
abstract class TyrantEyeMixin {
    @Inject(method = "execute", at = @At("HEAD"), remap = false, cancellable = true)
    private static void rzr$locate(LevelAccessor world, double x, double y, double z, Entity user, ItemStack stack, CallbackInfo ci) {
        ci.cancel();
        if (!(world instanceof ServerLevel level) || user == null || stack.isEmpty()) return;
        var key = ResourceKey.create(Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath("radiation_zone_reborn", "wastelands_tyrant_nest"));
        var nest = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolder(key);
        if (nest.isEmpty()) return;
        // 使用原定位命令的半径与未探索参数，不解析本地化文本。
        var found = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(nest.get()),
                BlockPos.containing(x, y, z), 100, false);
        if (found == null) {
            Radiationzonerebornbugfix.LOG.debug("Tyrant nest not found in {}", level.dimension().location());
            return;
        }
        var eye = new TyrantEyeProjectiveEntity(RadiationZoneRebornModEntities.TYRANT_EYE_PROJECTIVE.get(), x, y + 1, z, level);
        eye.setOwner(user);
        eye.setKnockback(1);
        eye.setBaseDamage(5.0);
        eye.setSilent(true);
        eye.pickup = AbstractArrow.Pickup.DISALLOWED;
        eye.shoot(1, 1, 1, 0, 0);
        eye.setNoGravity(true);
        BlockPos target = found.getFirst();
        eye.lookAt(Anchor.EYES, new Vec3(target.getX(), target.getY(), target.getZ()));
        eye.getPersistentData().putDouble("Xx", eye.getLookAngle().x * 0.15);
        eye.getPersistentData().putDouble("Zz", eye.getLookAngle().z * 0.15);
        eye.getPersistentData().putDouble("livetime", 0.0);
        if (!level.addFreshEntity(eye)) return;
        if (user instanceof LivingEntity living) {
            living.swing(living.getMainHandItem() == stack ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND, true);
        }
        if (!(user instanceof Player player) || !player.getAbilities().instabuild) stack.shrink(1);
    }
}
