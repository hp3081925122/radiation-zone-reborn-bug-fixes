package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import java.util.ArrayList;
import java.util.List;
import net.mayoi.radiationzonereborn.entity.*;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin({
        SandstoneGolemEntity.class,
        SandstoneWitherEntity.class
})
abstract class SandOwnerMixin implements SandSummons {
    @Unique private List<Entity> rzr$spawned;

    public void rzr$remember(Entity spawned) {
        if (rzr$spawned == null) rzr$spawned = new ArrayList<>();
        rzr$spawned.add(spawned);
    }

    public List<Entity> rzr$takeSummons() {
        List<Entity> group = rzr$spawned;
        rzr$spawned = null;
        return group == null ? List.of() : group;
    }
}
