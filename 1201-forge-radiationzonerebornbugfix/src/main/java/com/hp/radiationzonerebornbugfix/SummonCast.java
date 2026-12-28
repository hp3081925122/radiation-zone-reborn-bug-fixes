package com.hp.radiationzonerebornbugfix;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.Entity;

public final class SummonCast {
    // 仅在物品调用原过程期间持有引用，嵌套施法在退出时恢复上一层。
    public static final ThreadLocal<SummonCast> CURRENT = new ThreadLocal<>();
    public final List<Entity> spawned = new ArrayList<>();
    public boolean wear;
}
