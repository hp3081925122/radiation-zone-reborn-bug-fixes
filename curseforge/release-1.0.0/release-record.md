# Radiation Zone: Reborn Bug Fixes 1.0.0 发布记录

## 项目信息
- **Project Name**: `Radiation Zone: Reborn Bug Fixes`
- **CurseForge Project ID**: `1911273`（主账号 `hp12138` / `primary`）
- **CurseForge Slug**: `radiation-zone-reborn-bug-fixes`
- **项目页面**: https://www.curseforge.com/minecraft/mc-mods/radiation-zone-reborn-bug-fixes
- **Authors Console 管理页**: https://authors.curseforge.com/#/projects/1911273/general
- **GitHub 源码（Source）**: https://github.com/hp3081925122/radiation-zone-reborn-bug-fixes
- **GitHub 反馈（Issues）**: https://github.com/hp3081925122/radiation-zone-reborn-bug-fixes/issues
- **分类**: `Mods` / 主分类 `Bug Fixes` / 附加分类 `Addons`, `Performance`, `Server Utility`
- **许可证与分发**: `All Rights Reserved` / `Allow distribution to 3rd party` / 允许评论

## 文件上传记录
| 版本 | 目标环境 | 显示名 | File ID | SHA-256 | 状态 | 链接 |
| :--- | :--- | :--- | :---: | :--- | :--- | :--- |
| `1.0.0` | `1.20.1` Forge（Client & Server，Java 17） | `1.20.1-Forge-Radiation Zone: Reborn Bug Fixes-1.0.0` | `10668741` | `b7771b18a63fa6146b8a34a976bf8395e04ca76f4f7330d500c49daa62c58ea0` | `accepted`（审核中，以 CF 页面核查状态为准） | https://www.curseforge.com/minecraft/mc-mods/radiation-zone-reborn-bug-fixes/files/10668741 |

- **必选依赖（`requiredDependency`）**: `radiation-zone-reborn`（Radiation Zone: Reborn `1.4.1.4`）
- **离线校验**: `check_refmap.py` 通过（Mixin 配置 1 份，refmap `radiationzonerebornbugfix.refmap.json`）
- **双端验收**: `runGameTestServer` 5/5（152/152 通用 Mixin 全量强制审计 0 错）+ 物理客户端 `runClient` `mctest` 14 步 PASS（12/12 客户端 Mixin 全织入、TOP 客户端覆盖包生效、0 ERROR）
