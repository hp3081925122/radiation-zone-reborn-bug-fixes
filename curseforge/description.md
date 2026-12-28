> This non-invasive addon fixes known bugs, crashes, and performance bottlenecks—especially common issues stemming from MCreator-generated boilerplate and template limitations—alongside gameplay, datapack, and asset fixes, without modifying the original mod.

**Radiation Zone: Reborn Bug Fixes** is a lightweight bug-fix and performance addon for **Radiation Zone: Reborn**, resolving boss phase glitches, multiplayer summon conflicts, worldgen leaks, container exploits, and rendering overhead while keeping the original gameplay intact.

## What It Fixes
- **Bosses & Combat**: Fixes Wastelands Tyrant phase transitions under external damage boosts/reductions and prevents Phase 3 from reverting to Phase 2; fixes Sandstorm Wither zero-distance projectile reflection NaN motion and mobGriefing checks, fixes indirect decay targeting, pet/summon friendly fire, offhand attacks, and Soul Warlock reflection loops.
- **Multiplayer Summons & Stability**: Isolates simultaneous summons so nearby players do not steal each other's summoned creatures or attributes; holds expired Living Weapons until their owner returns to the same dimension; fixes delayed-task leaks, network/menu sync crashes, packet checks, and safe cross-dimension portals.
- **Worldgen, Ores & Performance**: Restricts Radiation Zone ores and peat to Radiation Zone biomes instead of all dimensions (fixes AWI/worldgen display in the End/Overworld), completes geode mirrors, stops idle block ticks and redundant syncs, caches armor models, and adds optional caps for spawns, summons, bone spikes, and tracking range.
- **Containers, Items & Interactions**: Fixes structure loot chests, menu distance validation, item stacking, and last-use durability/cooldown bugs; blocks hoppers/pipes from inserting into decoration containers (Fish Traps, Skulls, Lanterns); fixes cheese/liquid/placement checks and bone-meal infinite loops.
- **Maps, Tools & Visuals**: Adds map colors to 17 missing blocks for Xaero's and vanilla maps, adds standard mining tags and pickaxe/shears compatibility for modular tools, fixes Fish Trap textures, boss bar spacing, lingering screen shake, and missing container/pet localization keys.

Options are configurable in `config/radiationzonerebornbugfix-common.toml`.

---

> 本模组为非侵入式外部修复补丁，旨在解决原模组运行时的各类 Bug、崩溃与性能瓶颈（尤其是 MCreator 自动生成模板代码所带来的固有通病），同时涵盖玩法漏洞、数据包与资源修复，不修改原模组本体。

**Radiation Zone: Reborn Bug Fixes（辐射荒原：再行 Bug 修复）** 是面向 **辐射荒原：再行（Radiation Zone: Reborn）** 的轻量级修复与性能优化附属，在保留原模组玩法与美术的前提下集中解决 Boss 转阶段异常、多人召唤串扰、矿物全维度挂载、容器漏洞与渲染开销。

## 修复内容
- **Boss 与战斗修复**：修正荒原暴君在外部增减伤下的转阶段误判并阻止三阶段倒退回二阶段复活，修复砂岩凋灵零距离反弹异常速度与破坏权限，修正间接衰变敌我判定、驯服生物离线友伤、副手攻击与术灵反伤递归。
- **多人召唤与稳定性**：按实际生成结果隔离多人同刻召唤归属，活化武器到期后等待主人回到同维度再返还；修复延迟任务积压、网络与菜单同步空指针、按键与坐骑校验，以及跨维传送破坏玩家建筑的问题。
- **世界生成、矿物与性能**：将四种矿石与泥炭收紧到辐射荒原群系（解决全维度挂载及信息模组误显），补全晶簇镜像，减少空闲方块调度与冗余同步，缓存盔甲模型，并可选配置刷怪、召唤、骨刺与追踪上限。
- **容器、物品与交互**：修复结构箱战利品、菜单距离校验、物品合并、末次耐久与冷却异常；阻止漏斗/管道向鱼笼、头颅、灯笼等无界面装饰容器塞入物品；修正流体/放置/奶酪掉落与骨粉死循环。
- **地图、工具与视效**：为 17 种缺色方块补齐地图色（适配 Xaero 与原版地图），补全矿石挖掘标签与标准镐/剪刀动作兼容，修复鱼笼模型纹理、Boss 血条间距、震屏残留及容器与宠物提示本地化键。

相关选项可在 `config/radiationzonerebornbugfix-common.toml` 中调整。
