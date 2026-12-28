package com.hp.radiationzonerebornbugfix;

import java.util.List;
import net.minecraft.world.entity.Entity;

public interface SandSummons {
    void rzr$remember(Entity spawned);
    List<Entity> rzr$takeSummons();
}
