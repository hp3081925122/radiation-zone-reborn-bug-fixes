# Radiation Zone: Reborn Bug Fixes

适配《辐射荒原：再行》**1.4.1.4**，Minecraft **1.20.1**，Forge **47.x**，Java **17**。开发基线为 Forge 47.4.23。

将原模组和本附属一起放进游戏实例的 `mods/`。联机时客户端和服务端都安装，客户端负责模型、地图色和界面，服务端负责生成、战斗、物品和传送。原模组版本依赖下限为 1.4.1.4。

补丁修复召唤归属、武器返还、驯服目标、状态效果和容器结算，补齐方块标签与战利品，减少空闲调度、重复同步和模型烘焙。

## 配置

附属使用 `config/radiationzonerebornbugfix-common.toml`。客户端和服务端分别读取本机文件。原模组的 `Tameable Mob Can Attack Other Players` 等选项位于 `config/radiation_zone_reborn.toml`。

| 配置项 | 默认值 | 取值 | 作用 |
| --- | --- | --- | --- |
| `mapColors` | `true` | 布尔 | 补齐原模组缺色方块的地图颜色，已生成的地图需重新探索更新。 |
| `trackingRangeChunks` | `0` | 0–64 | 本模组实体追踪上限，单位为区块。0 保留原范围，调低会影响远处实体显示，重新追踪时生效。 |
| `summonLimit` | `0` | 0–256 | 冰山召唤冰晶人及荧烁召唤荧光人时，周围 16 格同类上限。0 保留原技能数量。 |
| `naturalSpawnLimit` | `0` | 0–256 | 自然生成时周围 32 格同种生物上限。0 保留原刷怪密度，开启会增加局部查询。 |
| `projectileLifetimeTicks` | `0` | 0–72000 | 原模组箭类投射物最长存活刻数。0 保留原时长，过小会截断飞行。 |
| `completeMirrors` | `true` | 布尔 | 允许随机镜像的晶簇模板选中第三种镜像方向，只影响新生成区块。 |
| `localOreFeatures` | `true` | 布尔 | 四种矿石与泥炭只挂载到 #radiation_zone_reborn:is_radiation_zone 群系。重启后对新区块生效。 |
| `cacheArmorModels` | `true` | 布尔 | 客户端按装备复用盔甲模型，资源重载时自动刷新。 |
| `blockDecorationInput` | `true` | 布尔 | 阻止向无操作界面的鱼笼、头颅和灯笼插入物品，已存物品仍可取出。 |
| `isolateSummons` | `true` | 布尔 | 按实际生成结果结算召唤，隔离同刻玩家，失败不扣费。 |
| `idleBlockTicks` | `true` | 布尔 | 蓝门与未通电的沙暴头颅改由邻居更新唤醒，传送门粒子计数仅在服务端推进。 |
| `bossCombatRules` | `true` | 布尔 | 按原免疫和射程规则判定暴君转阶段，限制砂岩凋灵反弹对象为弹射物，遵守生物破坏规则。 |
| `pickaxeHits` | `true` | 布尔 | 石质生物按镐标签或标准挖掘动作承认工具的战斗加成，保留原镐类。 |
| `combatCorrections` | `true` | 布尔 | 修正间接衰变的敌我判定、攻击来源、召唤物友伤和副手武器结算。 |
| `waitForWeaponOwner` | `true` | 布尔 | 活化武器到期后等主人回到同一维度再返还。离线期间实体保留在存档中。 |
| `safeRadienTeleport` | `true` | 布尔 | 放射人传送仅选择已加载、边界内且可容纳自身的落点。 |
| `evenBoneRing` | `true` | 布尔 | 淤泥巨像环形重砸按本圈数量均匀分布骨刺，保留抖动、半径和数量。需同时启用 isolateSummons。 |
| `soulSpikeLimit` | `0` | 0–1024 | 每个生成点周围 16 格的骨刺上限。0 保留原数量，开启后每次生成前查询附近实体。 |
| `safePortals` | `true` | 布尔 | 跨维先寻找同列可用门或空位，避免清空玩家建筑。无安全位置时不传送。首次传送可能加载目标区块。 |
| `safeRadiantPearl` | `true` | 布尔 | 放射珍珠遇墙体或越界时检查命中点附近的安全位置，保留原冲击范围和伤害。 |
| `interactionChecks` | `true` | 布尔 | 检查放置、取液和切分结果，避免交互失败后扣物或重复产出。 |

## 本地离线编译

准备 JDK 17、已缓存的 Gradle 8.8、ForgeGradle、Mixin 和 Forge 依赖。将原包放到 `D:\AI临时文件\辐射荒原再行\1201\libs\radiation_zone_reborn-1.4.1.4.jar`，或调整 `build.gradle` 的本地依赖目录。在工程根目录执行

```powershell
.\gradlew.bat --offline compileJava processResources
```
