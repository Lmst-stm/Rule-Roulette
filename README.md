# Rule Roulette

**规则轮盘** —— 每 N 分钟，服务器随机换一条世界规则：掉落×10、永夜、尸潮、禁合成、岩浆上涨……
到下一条时自动撤销。零 UI、零客户端依赖、纯服务端权威。

> A server-side Minecraft mod that draws a random world rule every N minutes and
> reverts it when the next one starts. No GUI, no client mod, no assets.

- Minecraft **1.18.2** / Forge **40.3.x** / Java **17**（FG5 + Gradle 7.6）
- modid: `ruleroulette`

## Features

- **35 条内置规则**，按难度分四级：EASY 8 / NORMAL 13 / HARD 9 / CHAOS 5
- **4 个预设**：`casual` / `standard` / `chaos` / `hardcore`，决定权重与节奏
- **3 种模式**：`interval` 定时 / `manual` 手动 / `escalation` 难度递增
- 抽取带权重、最近 3 轮冷却、冲突互斥
- 公告只用原版 title / subtitle / actionbar / 音效
- 状态存 `SavedData`，停服重启后继续
- 种子可复现，支持锁下一条、强制抽取、禁用规则
- TPS 守卫与实体预算，防止规则把服务器拖垮

## Requirements

| 项 | 版本 |
| --- | --- |
| Minecraft | 1.18.2 |
| Forge | 40.3.x |
| Java | 17 |

客户端**不需要**安装本模组；只要装了 Forge 即可进入带本模组的服务器。

## Commands

| 命令 | 说明 |
| --- | --- |
| `/roulette status` | 当前规则、剩余时间、种子与轮次 |
| `/roulette start [preset]` | 开始轮盘 |
| `/roulette stop` | 停止并撤销当前规则 |
| `/roulette spin [ruleId]` | 立刻抽一条（可指定） |
| `/roulette skip` | 跳过当前规则 |
| `/roulette lock <ruleId> [秒]` | 锁定下一条 |
| `/roulette unlock` | 解除锁定 |
| `/roulette interval <秒>` | 调整间隔（10–3600） |
| `/roulette reset` | 清空历史与轮次 |
| `/roulette seed <long>` | 固定种子 |
| `/roulette list` | 规则池（禁用的标 `[disabled]`） |
| `/roulette history` | 最近规则 |

`status` 所有人可用，其余需要权限等级 2。

## Configuration

`config/ruleroulette-common.toml`

```toml
[general]
enabled = true
mode = "INTERVAL"          # INTERVAL / MANUAL / ESCALATION
preset = "STANDARD"        # CASUAL / STANDARD / CHAOS / HARDCORE
intervalSeconds = 300
disabledRules = []         # e.g. ["ruleroulette:lava_rise"]

[limits]
maxConcurrentRules = 1
maxSpawnedEntities = 200
tpsGuardMspt = 40.0
```

## Rule pool

| 类别 | 数量 | 例子 |
| --- | --- | --- |
| BUFF | 12 | 掉落×2/×5、经验×2/×5、疾行、夜视、天降物资 |
| DEBUFF | 13 | 饥饿加速、禁疗、失明、永夜、怪物强化、岩浆上涨 |
| NEUTRAL | 10 | 时间加速、雷暴、随机传送、世界收缩、背包洗牌 |

完整清单、权重与时长在游戏内用 `/roulette list` 查看。

## Build

```bash
./gradlew build          # build/libs/ruleroulette-1.20.1-<version>.jar
./gradlew runServer      # dev server
./gradlew runClient      # dev client
```

## License

MIT
