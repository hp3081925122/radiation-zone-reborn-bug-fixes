package com.hp.radiationzonerebornbugfix;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import net.mayoi.radiationzonereborn.entity.SandstoneWitherEntity;
import net.mayoi.radiationzonereborn.entity.WastelandsTyrantEntity;
import net.mayoi.radiationzonereborn.init.RadiationZoneRebornModBlocks;
import net.mayoi.radiationzonereborn.init.RadiationZoneRebornModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import org.spongepowered.asm.mixin.MixinEnvironment;

// 服务端回归与 Mixin 全量字节码审计用例。
@GameTestHolder(Radiationzonerebornbugfix.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BugfixGameTests {
    private BugfixGameTests() {
    }

    // 强制触发全量 Mixin 织入字节码审计，确认 0 注入错误与 0 映射缺失。
    @GameTest(template = "empty")
    public static void mixinAudit(GameTestHelper test) {
        MixinEnvironment.getCurrentEnvironment().audit();
        test.succeed();
    }

    // 验证荒原暴君在外部减伤不误转、外部增伤正常转阶段、三阶段不倒退复活且强制处决可放行。
    @GameTest(template = "empty")
    public static void tyrantHurtBonusAndPhaseLock(GameTestHelper test) {
        ServerLevel level = test.getLevel();
        WastelandsTyrantEntity boss = RadiationZoneRebornModEntities.WASTELANDS_TYRANT.get().create(level);
        test.assertTrue(boss != null, "未能创建荒原暴君实体");
        Vec3 pos = test.absoluteVec(new Vec3(1.5, 2.0, 1.5));
        boss.moveTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
        boss.getEntityData().set(WastelandsTyrantEntity.DATA_sleep, false);
        boss.getEntityData().set(WastelandsTyrantEntity.DATA_in_sleep_getup, false);
        boss.getEntityData().set(WastelandsTyrantEntity.DATA_phase, 1);
        boss.getEntityData().set(WastelandsTyrantEntity.DATA_in_phase, false);
        boss.getEntityData().set(WastelandsTyrantEntity.DATA_can_jumpback, false);
        boss.setHealth(25.0F);
        level.addFreshEntity(boss);

        AtomicReference<Float> hurtScale = new AtomicReference<>(1.0F);
        Consumer<LivingHurtEvent> listener = event -> {
            if (event.getEntity() == boss) {
                event.setAmount(event.getAmount() * hurtScale.get());
            }
        };
        MinecraftForge.EVENT_BUS.addListener(listener);
        try {
            DamageSource generic = level.damageSources().generic();

            // 1. 原始伤害 30 高于 25 血，但经外部减伤后仅 6 点，不应提前误触发二阶段。
            hurtScale.set(0.2F);
            boss.invulnerableTime = 0;
            boss.hurt(generic, 30.0F);
            test.assertTrue(boss.getEntityData().get(WastelandsTyrantEntity.DATA_phase) == 1,
                    "减伤后非致命伤害错误提前切入二阶段");
            test.assertTrue(!boss.getEntityData().get(WastelandsTyrantEntity.DATA_in_phase),
                    "减伤后非致命伤害错误置位 in_phase");
            test.assertTrue(boss.getHealth() > 10.0F, "减伤后血量扣减异常");

            // 2. 原始伤害 8 低于当前血量，但经外部 6 倍增伤后致死，应正常转入二阶段。
            hurtScale.set(6.0F);
            boss.invulnerableTime = 0;
            boss.hurt(generic, 8.0F);
            test.assertTrue(boss.getEntityData().get(WastelandsTyrantEntity.DATA_phase) == 2,
                    "增伤致死后未能切入二阶段");
            test.assertTrue(boss.getEntityData().get(WastelandsTyrantEntity.DATA_in_phase),
                    "切入二阶段后未开启 in_phase");
            test.assertTrue(boss.getHealth() == 1.0F, "切入二阶段后未锁血 1.0F");

            // 3. 一转二演出保护期内被外部直接调用 die，不应提前跳入三阶段。
            boss.die(generic);
            test.assertTrue(boss.getEntityData().get(WastelandsTyrantEntity.DATA_phase) == 2,
                    "一转二演出期间被 die 误跳入三阶段");
            test.assertTrue(boss.getHealth() == 1.0F, "一转二演出期间未维持锁血");

            // 4. 模拟进入二阶段实战（含 phase_tick = 0 边界；非生物源会先乘 0.25，再经 20 倍外部增伤致死），应正常转入三阶段。
            boss.getEntityData().set(WastelandsTyrantEntity.DATA_in_phase, false);
            boss.getEntityData().set(WastelandsTyrantEntity.DATA_phase_tick, 0);
            boss.setHealth(25.0F);
            hurtScale.set(20.0F);
            boss.invulnerableTime = 0;
            boss.hurt(generic, 8.0F);
            test.assertTrue(boss.getEntityData().get(WastelandsTyrantEntity.DATA_phase) == 3,
                    "二阶段经外部增伤击杀后未能切入三阶段");
            test.assertTrue(boss.getEntityData().get(WastelandsTyrantEntity.DATA_in_phase),
                    "切入三阶段后未保持 in_phase");
            test.assertTrue(boss.getHealth() == 1.0F, "切入三阶段后未锁血 1.0F");

            // 5. 三阶段濒死演出未满 80 刻时若外部触发 die，绝不能倒退回二阶段复活。
            boss.getEntityData().set(WastelandsTyrantEntity.DATA_phase_tick, 20);
            boss.die(generic);
            test.assertTrue(boss.getEntityData().get(WastelandsTyrantEntity.DATA_phase) == 3,
                    "三阶段演出期间被 die 倒退回二阶段复活");
            test.assertTrue(boss.getEntityData().get(WastelandsTyrantEntity.DATA_in_phase),
                    "三阶段演出期间 in_phase 被错误清除");
            test.assertTrue(boss.getHealth() == 1.0F, "三阶段演出期间血量未保持 1.0F");

            // 6. 无视无敌的强制处决伤害（如 /kill）必须可放行真正击杀 Boss。
            hurtScale.set(1.0F);
            boss.invulnerableTime = 0;
            boss.hurt(level.damageSources().genericKill(), Float.MAX_VALUE);
            test.assertTrue(boss.isDeadOrDying(), "强制处决伤害未能击杀三阶段暴君");
        } finally {
            MinecraftForge.EVENT_BUS.unregister(listener);
            if (!boss.isRemoved()) {
                boss.discard();
            }
        }
        test.succeed();
    }

    // 验证地图色补齐、标准挖掘标签与矿石 TOP 数据包已生效。
    @GameTest(template = "empty")
    public static void mapColorsTagsAndOrePack(GameTestHelper test) {
        ServerLevel level = test.getLevel();
        BlockPos pos = test.absolutePos(new BlockPos(1, 2, 1));
        MapColor oreColor = RadiationZoneRebornModBlocks.SEDISILVER_ORE.get()
                .defaultBlockState().getMapColor(level, pos);
        MapColor fishTrapColor = RadiationZoneRebornModBlocks.FISH_TRAP.get()
                .defaultBlockState().getMapColor(level, pos);
        test.assertTrue(oreColor != MapColor.NONE, "沉银矿地图色仍为空");
        test.assertTrue(fishTrapColor != MapColor.NONE, "鱼笼地图色仍为空");
        test.assertTrue(RadiationZoneRebornModBlocks.SEDISILVER_ORE.get()
                .defaultBlockState().is(BlockTags.MINEABLE_WITH_PICKAXE), "沉银矿缺失镐挖掘标签");

        boolean orePackLoaded = level.getServer().getPackRepository().getSelectedIds()
                .contains(Radiationzonerebornbugfix.MOD_ID + "_ores");
        test.assertTrue(orePackLoaded, "服务端矿石群系限制 TOP 数据包未启用");
        test.succeed();
    }

    // 验证鱼笼等无操作界面装饰容器阻止管道自动化写入。
    @GameTest(template = "empty")
    public static void decorationContainerBlocksInsert(GameTestHelper test) {
        BlockPos rel = new BlockPos(1, 2, 1);
        test.setBlock(rel, RadiationZoneRebornModBlocks.FISH_TRAP.get());
        BlockEntity be = test.getBlockEntity(rel);
        test.assertTrue(be != null, "鱼笼未创建方块实体");
        var cap = be.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.UP).resolve();
        test.assertTrue(cap.isPresent(), "鱼笼缺失物品能力句柄");
        ItemStack remain = cap.get().insertItem(0, new ItemStack(Items.DIAMOND, 4), false);
        test.assertTrue(remain.getCount() == 4, "自动化仍可向鱼笼非法写入物品");
        test.succeed();
    }

    // 验证砂岩凋灵在零距离受弹射物击中后不会产生 NaN 速度。
    @GameTest(template = "empty")
    public static void sandstoneWitherZeroDistanceReflect(GameTestHelper test) {
        ServerLevel level = test.getLevel();
        SandstoneWitherEntity wither = RadiationZoneRebornModEntities.SANDSTONE_WITHER.get().create(level);
        test.assertTrue(wither != null, "未能创建砂岩凋灵实体");
        Vec3 pos = test.absoluteVec(new Vec3(2.5, 2.0, 2.5));
        wither.moveTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
        level.addFreshEntity(wither);

        Arrow arrow = new Arrow(level, pos.x, pos.y, pos.z);
        arrow.setDeltaMovement(0.0, 0.0, 0.0);
        level.addFreshEntity(arrow);
        try {
            wither.hurt(level.damageSources().arrow(arrow, null), 5.0F);
            Vec3 vel = arrow.getDeltaMovement();
            test.assertTrue(Double.isFinite(vel.x) && Double.isFinite(vel.y) && Double.isFinite(vel.z),
                    "零距离反弹产生了非有限速度: " + vel);
        } finally {
            arrow.discard();
            wither.discard();
        }
        test.succeed();
    }
}
