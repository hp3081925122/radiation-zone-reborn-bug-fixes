package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import java.util.Comparator;
import java.util.stream.Stream;
import net.mayoi.radiationzonereborn.entity.*;
import net.mayoi.radiationzonereborn.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin({
        VesicabugLeaderTickProcedure.class,
        GentleRadienTickProcedure.class,
        PeatVesselTickProcedure.class,
        RadiantPearlHitBlockProcedure.class,
        RadiantPearlHitEntityProcedure.class
})
abstract class OrderFreeMixin {
    @Redirect(method = "execute", remap = false, at = @At(value = "INVOKE",
            target = "Ljava/util/stream/Stream;sorted(Ljava/util/Comparator;)Ljava/util/stream/Stream;"))
    private static Stream<Entity> rzr$all(Stream<Entity> stream, Comparator<Entity> distance) {
        return stream;
    }
}
