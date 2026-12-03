# Changelog

## [0.3.0-1.19.2] - 2026-12-04

- 1.19.2 版本线（Forge 43.3.x）
- `MobSpawnEvent.FinalizeSpawn` → `LivingSpawnEvent.SpecialSpawn`
- `SoundEvents` 在 1.19.2 是 `SoundEvent`，去掉 `.value()`
- `CommandSourceStack#sendSuccess` 只接受 `Component`（无 Supplier 重载）
- `ForgeConfigSpec#defineListAllowEmpty` → `defineList`
- `ServerPlayer#serverLevel()` → `(ServerLevel) player.getLevel()`
- `EntityType#spawn` 三参重载不存在 → `create` + `moveTo` + `addFreshEntity`
- `renameJar` 固定 Java 17 并继承 `-Dsun.jnu.encoding=UTF-8`

所有版本按里程碑递进；jar 产物归档在 `RuleRoulette（Libs）/`。

## [0.3.0] - 2026-12-04

### 新增

- `/roulette reset`：清空历史与轮次，换新种子
- `/roulette seed <long>`：固定种子，便于复刻节目
- `/roulette list` 标记被配置禁用的规则（`[disabled]`）
- 被禁用规则无法通过 `spin <id>` 强制抽取
- `TpsGuard` / `SpawnBudget` 抽成纯函数并接入运行时

### 测试

- 单测 6 条：权重抽取 3 条 + TPS 守卫/实体预算 3 条

### 修复

- `renameJar` 固定使用 Java 17，避免中文路径下被 JDK 8 弄坏映射文件

## [0.2.0] - 2026-12-04

### 新增

- 规则池扩到 **35 条**：BUFF 12 / DEBUFF 13 / NEUTRAL 10
- 难度分级：EASY 8 / NORMAL 13 / HARD 9 / CHAOS 5
- 预设权重：casual / standard / chaos / hardcore
- `/roulette spin [ruleId]`、`skip`、`lock <rule> [秒]`、`unlock`
- `/roulette interval <秒>`：运行时调整轮盘间隔
- 自动轮转、actionbar 倒计时、标题/副标题公告、原版音效
- 状态持久化（停服重启后继续）

## [0.1.0] - 2026-12-04

### 新增

- Forge 1.20.1 工程骨架、配置、命令注册
- `/roulette status|start|stop|list|history`
- 状态机与 `SavedData` 持久化
- 首批 6 条规则
- 权重抽取单测
