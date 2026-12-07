# Rule Roulette

A server-side Minecraft mod that draws a random world rule every few minutes and
reverts it when the next rule starts. No GUI, no client mod required, fully
server-authoritative.

- Minecraft **1.20.1** / Forge **47.4.29** / Java **17**
- mod id: `ruleroulette`

## Features

- **35 built-in rules** across four difficulty tiers: EASY 8 / NORMAL 13 / HARD 9 / CHAOS 5
- **Four presets** (`casual`, `standard`, `chaos`, `hardcore`) controlling weights and pacing
- **Three modes**: `interval` (timed), `manual` (command-driven), `escalation` (debuffs grow every round)
- Weighted draws with a three-round cooldown and conflict rules
- Announcements use only vanilla title / subtitle / action bar / sound events
- State is stored in `SavedData` and survives server restarts
- Reproducible seeds, rule locking, forced draws and per-rule disabling
- TPS guard and entity budget to keep the server stable
- Optional **visual roulette screen** (client mod): press **R** or run `/roulette ui`; animated reel, current rule,
  countdown and recent history, opened with `/roulette ui`

## Requirements

| Component | Version |
| --- | --- |
| Minecraft | 1.20.1 |
| Forge | 47.4.29 |
| Java | 17 |

Clients do not need this mod. A Forge client without it can join the server.

## Commands

| Command | Description |
| --- | --- |
| `/roulette status` | Current rule, remaining time, seed and round |
| `/roulette start [preset]` | Start the roulette |
| `/roulette stop` | Stop and revert the current rule |
| `/roulette spin [ruleId]` | Draw a rule now (optionally forced) |
| `/roulette skip` | Skip the current rule |
| `/roulette lock <ruleId> [seconds]` | Force the next draw |
| `/roulette unlock` | Clear the lock |
| `/roulette interval <seconds>` | Change the interval (10-3600) |
| `/roulette reset` | Clear history and round counter |
| `/roulette seed <long>` | Fix the random seed |
| `/roulette ui` | Open the visual roulette screen (client mod required) |
| `/roulette list` | List the rule pool |
| `/roulette history` | Show recent rules |

`status` is available to everyone; the other commands require permission level 2.

## Configuration

`config/ruleroulette-common.toml`

```toml
[general]
enabled = true
mode = "INTERVAL"
preset = "STANDARD"
intervalSeconds = 300
disabledRules = []

[limits]
maxConcurrentRules = 1
maxSpawnedEntities = 200
tpsGuardMspt = 40.0
```

## Rule pool

| Category | Count | Examples |
| --- | --- | --- |
| Buff | 12 | 2x/5x drops, 2x/5x XP, haste, night vision, item rain |
| Debuff | 13 | hunger drain, no regen, blindness, eternal night, stronger mobs, lava rise |
| Neutral | 10 | time warp, storm, random teleport, world shrink, inventory shuffle |

Use `/roulette list` in game for the full pool, weights and durations.

## Build

```bash
./gradlew build
```

The output jar is written to `build/libs/`.

## License

MIT