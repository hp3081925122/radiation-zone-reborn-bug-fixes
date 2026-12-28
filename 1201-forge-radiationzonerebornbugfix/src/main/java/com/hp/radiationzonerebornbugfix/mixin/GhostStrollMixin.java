package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.Landings;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(targets = {
        "net.mayoi.radiationzonereborn.entity.ActivePeatGhostEntity$1",
        "net.mayoi.radiationzonereborn.entity.GentlePeatGhostEntity$3",
        "net.mayoi.radiationzonereborn.entity.GhostEntity$1",
        "net.mayoi.radiationzonereborn.entity.PeatGhostEntity$1",
        "net.mayoi.radiationzonereborn.entity.TinyPeatGhostEntity$3"
})
abstract class GhostStrollMixin extends RandomStrollGoal {
    protected GhostStrollMixin(PathfinderMob mob, double speed, int interval) {
        super(mob, speed, interval);
    }

    // 仍由原目标抽样一次。空目标会令本轮漫游自然跳过，不重复抽样或加载区块。
    @Inject(method = "getPosition", at = @At("RETURN"), cancellable = true)
    private void rzr$validate(CallbackInfoReturnable<Vec3> cir) {
        Vec3 point = cir.getReturnValue();
        if (point != null && mob.level() instanceof ServerLevel level
                && !Landings.clear(level, mob, point.x, point.y, point.z)) cir.setReturnValue(null);
    }
}
