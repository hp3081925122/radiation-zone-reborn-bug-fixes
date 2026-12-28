package com.hp.radiationzonerebornbugfix;

import net.minecraftforge.common.ForgeConfigSpec;


public final class FixConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue MAP_COLORS;
    public static final ForgeConfigSpec.IntValue TRACKING;
    public static final ForgeConfigSpec.IntValue SUMMON_CAP;
    public static final ForgeConfigSpec.IntValue NATURAL_CAP;
    public static final ForgeConfigSpec.IntValue PROJECTILE_LIFETIME;
    public static final ForgeConfigSpec.BooleanValue MIRROR;

    public static final ForgeConfigSpec.BooleanValue LOCAL_ORES;
    public static final ForgeConfigSpec.BooleanValue ARMOR_CACHE;
    public static final ForgeConfigSpec.BooleanValue BLOCK_DECORATION_INPUT;

    public static final ForgeConfigSpec.BooleanValue ISOLATE_SUMMONS;
    public static final ForgeConfigSpec.BooleanValue IDLE_TICKS;
    public static final ForgeConfigSpec.BooleanValue BOSS_RULES;
    public static final ForgeConfigSpec.BooleanValue PICKAXE_HITS;
    public static final ForgeConfigSpec.BooleanValue COMBAT;
    public static final ForgeConfigSpec.BooleanValue WEAPON_RETURN;
    public static final ForgeConfigSpec.BooleanValue TELEPORT;
    public static final ForgeConfigSpec.BooleanValue BONE_RING;
    public static final ForgeConfigSpec.IntValue SPIKE_LIMIT;
    public static final ForgeConfigSpec.BooleanValue SAFE_PORTAL;
    public static final ForgeConfigSpec.BooleanValue PEARL;
    public static final ForgeConfigSpec.BooleanValue INTERACTIONS;
    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        MAP_COLORS = builder.comment("补齐原模组缺色方块的地图颜色，已生成的地图需重新探索更新。").define("mapColors", true);
        TRACKING = builder.comment("本模组实体追踪上限，单位为区块。0 保留原范围，调低会影响远处实体显示，重新追踪时生效。")
                .defineInRange("trackingRangeChunks", 0, 0, 64);
        SUMMON_CAP = builder.comment("冰山召唤冰晶人及荧烁召唤荧光人时，周围 16 格同类上限。0 保留原技能数量。")
                .defineInRange("summonLimit", 0, 0, 256);
        NATURAL_CAP = builder.comment("自然生成时周围 32 格同种生物上限。0 保留原刷怪密度，开启会增加局部查询。")
                .defineInRange("naturalSpawnLimit", 0, 0, 256);
        PROJECTILE_LIFETIME = builder.comment("原模组箭类投射物最长存活刻数。0 保留原时长，过小会截断飞行。")
                .defineInRange("projectileLifetimeTicks", 0, 0, 72000);
        MIRROR = builder.comment("允许随机镜像的晶簇模板选中第三种镜像方向，只影响新生成区块。").define("completeMirrors", true);
        LOCAL_ORES = builder.comment("将四种矿石和泥炭限制在荒原群系标签中。重启后生效，使用自定义基岩层的整合包可关闭。")
                .define("localOreFeatures", true);
        ARMOR_CACHE = builder.comment("客户端按装备复用盔甲模型，资源重载时自动刷新。").define("cacheArmorModels", true);
        BLOCK_DECORATION_INPUT = builder.comment("阻止向无操作界面的鱼笼、头颅和灯笼插入物品，已存物品仍可取出。")
                .define("blockDecorationInput", true);
        ISOLATE_SUMMONS = builder.comment("按实际生成结果结算召唤，隔离同刻玩家，失败不扣费。").define("isolateSummons", true);
        IDLE_TICKS = builder.comment("蓝门与未通电的沙暴头颅改由邻居更新唤醒，传送门粒子计数仅在服务端推进。").define("idleBlockTicks", true);
        BOSS_RULES = builder.comment("按原免疫和射程规则判定暴君转阶段，限制砂岩凋灵反弹对象为弹射物，遵守生物破坏规则。").define("bossCombatRules", true);
        PICKAXE_HITS = builder.comment("石质生物按镐标签或标准挖掘动作承认工具的战斗加成，保留原镐类。").define("pickaxeHits", true);
        COMBAT = builder.comment("修正间接衰变的敌我判定、攻击来源、召唤物友伤和副手武器结算。").define("combatCorrections", true);
        WEAPON_RETURN = builder.comment("活化武器到期后等主人回到同一维度再返还。离线期间实体保留在存档中。").define("waitForWeaponOwner", true);
        TELEPORT = builder.comment("放射人传送仅选择已加载、边界内且可容纳自身的落点。").define("safeRadienTeleport", true);
        BONE_RING = builder.comment("淤泥巨像环形重砸按本圈数量均匀分布骨刺，保留抖动、半径和数量。").define("evenBoneRing", true);
        SPIKE_LIMIT = builder.comment("淤泥巨像重砸中心周围十六格的骨刺数量上限。零保留原数量，启用后每次尝试生成骨刺都会查询附近实体。")
                .defineInRange("soulSpikeLimit", 0, 0, 1024);
        SAFE_PORTAL = builder.comment("跨维先寻找同列可用门或空位，避免清空玩家建筑。无安全位置时不传送。").define("safePortals", true);
        PEARL = builder.comment("放射珍珠遇墙体或越界时检查命中点附近的安全位置，保留原冲击范围和伤害。").define("safeRadiantPearl", true);
        INTERACTIONS = builder.comment("检查放置、取液和切分结果，避免交互失败后扣物或重复产出。").define("interactionChecks", true);
        SPEC = builder.build();
    }

    private FixConfig() {}
}
