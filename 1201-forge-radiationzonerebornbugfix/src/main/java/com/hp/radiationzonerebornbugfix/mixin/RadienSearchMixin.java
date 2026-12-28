package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import java.util.List;
import java.util.function.Predicate;
import net.mayoi.radiationzonereborn.entity.*;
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
        RadienTickProcedure.class,
        RadienBruteTickProcedure.class
})
abstract class RadienSearchMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE", remap = true, ordinal = 1,
            target = "Lnet/minecraft/world/level/LevelAccessor;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;"))
    private static List<? extends Entity> rzr$typed(LevelAccessor level, Class<Entity> type, AABB box, Predicate<Entity> filter) {
        return level.getEntitiesOfClass(Player.class, box, filter);
    }
}
