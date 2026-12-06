# Configuration

There are three config files. Every option below lists its default and allowed range.

| File | Fabric | NeoForge / Forge | Scope |
|---|---|---|---|
| Client | `config/effortlessbuildingexpanded-client.json` | `config/effortlessbuildingexpanded-client.toml` | Your own previews (also editable in the Player Settings screen) |
| Common | `config/effortlessbuildingexpanded-common.json` | `config/effortlessbuildingexpanded-common.toml` | Power level limits |
| Server | `config/effortlessbuildingexpanded-server.json` | `<world>/serverconfig/effortlessbuildingexpanded-server.toml` | Rules the server enforces; sent to clients on join |

- **Upgrading from Sophisticated Building (5.2.0 and older):** on the first start each old `sophisticatedbuilding-<type>` config file is copied once to the new name, if no new file exists yet. The old file stays and is no longer read.
- **Fabric:** a broken or out-of-date file is corrected automatically (missing keys added, values clamped, unknown keys removed); the old file is kept as `<name>.json.bak` (then `-1`, `-2`, ...). A file that is not valid JSON is left untouched and defaults are used.
- **NeoForge:** config screen in the mod list (not on 1.20.4). **Forge:** no config screen; edit the files.
- The **common** config is read on both sides; keep the client's and server's copy the same.

### Server config

| Option | Default | Range | Meaning |
|---|---|---|---|
| `Validation.allowInSurvival` | true | | Allow the mod in Survival. If false, only Creative players can use it. |
| `Validation.useWhitelist` | false | | Only players in the whitelist may use the mod. |
| `Validation.whitelist` | `["Player1", "Player2"]` | | Player names for the whitelist (not sent to clients). |
| `Validation.maxBlocksPlacedAtOnce` | 10000 | 1 - 100000 | Final server check: larger builds are refused. |
| `Validation.maxRequestsPerSecond` | 30 | 1 - 1000 | Build, break, undo and redo requests one player may send per second; more are dropped. Normal building needs only a handful, this stops modified clients from flooding the server. |
| `Memory.undoStackSize` | 50 | 10 - 200 | Undo (and redo) steps per player. Needs a world restart. |
| `SurvivalBreaking.enabled` | true | | Mass breaking in Survival. |
| `SurvivalBreaking.stopBeforeToolBreaks` | true | | Never use a tool with only 1 use left. |
| `SurvivalBreaking.maxDelayTicks` | 40 | 0 - 1200 | Longest mining delay of one survival break or replace (20 ticks = 1 s). |
| `SurvivalBreaking.exhaustionPerBlock` | 0.005 | 0.0 - 1.0 | Hunger exhaustion per broken block. |
| `SurvivalReplace.enabled` | false | | Replace modes and Quick Replace in Survival (blocks in the way are mined like survival breaking). |
| `BalancedBreaking2.enabled` | true | | Progressive (balanced) survival breaking for all players of a dedicated server ([Survival rules](Survival-Rules)). In singleplayer and on a LAN world you host, only the Player Settings toggle decides. |
| `BalancedBreaking2.durabilityMultiplier` | 1.5 | 1 - 20 | Durability uses each mined block costs the tool. |
| `BalancedBreaking2.exhaustionPerBlock` | 0.01 | 0.0 - 1.0 | Hunger exhaustion per mined stone block (weighted by hardness and tool) instead of `SurvivalBreaking.exhaustionPerBlock`. |
| `BalancedBreaking2.minFoodLevel` | 6 | 0 - 20 | An operation is refused while the food level is below this (0 = never). |
| `BalancedBreaking2.upgradeReductionPercentPerTier` | 5 | 0 - 20 | Percent the Building Upgrade (Sophisticated Backpacks) takes off the break time per tier. |
| `BreakPacing.ticksPerUnit` | 0.6 | 0.0 - 100 | Ticks (1/20 s) each mined block adds to the time an operation takes (a stone block counts 1, a block counts its hardness / 1.5). |
| `BreakPacing.maxSeconds` | 60 | 0 - 3600 | Longest time one operation takes; larger ones break faster. |
| `BreakPacing.maxBlocksPerTickPerJob` | 32 | 1 - 4096 | Most blocks one operation breaks per tick. |
| `BreakPacing.maxBlocksPerTickServer` | 256 | 1 - 65536 | Most blocks all running operations of the server break per tick together. |
| `BreakPacing.toolReductionPercentPerDoubling` | 10 | 0 - 100 | Percent a tool takes off each block's time and hunger per doubling of its mining speed above a stone pickaxe. |
| `BreakPacing.maxToolReductionPercent` | 40 | 0 - 90 | Most a fast tool takes off, in percent. |
| `Preset.preset` | balanced | casual, balanced, hardcore, custom | Balance preset, see below. |
| `Admin.configPermissionLevel` | 2 | 0 - 4 | Permission level a player needs to change the server config in game (`/ebr config`, Server Settings screen). Only level 4 or the console can change this option. |

### Balance preset and Server Settings

`Preset.preset` sets the power level limits, durability, hunger, minimum food, survival replace and the break speed (`BreakPacing.ticksPerUnit`, `maxSeconds`) in one go:

| Preset | Power level limits | Durability / hunger / min. food | Break speed |
|---|---|---|---|
| **Casual** | every level has the limits of level 3 | 1 / 0.005 / 0 | 0.15 ticks per unit, at most 20 s |
| **Balanced** (default) | level 0: reach 8, 256 blocks, 16 per axis, mirror 32; level 3: reach 48, 2048 blocks, 64 per axis, mirror 128 | 1.5 / 0.01 / 6 | 0.6 ticks per unit, at most 60 s |
| **Hardcore** | the limits of 6.0 (table below; level 0 has vanilla reach) | 3 / 0.03 / 10, no survival replace | 1.2 ticks per unit, at most 120 s |
| **Custom** | every single option counts | | |

Players with the permission level of `Admin.configPermissionLevel` (operators by default) can change the server config in game, without a restart: the **Server Settings** button in the Player Settings screen opens the options grouped by section (Balance preset, Reach, Blocks placed at once, Blocks per axis, Mirror radius, Validation, Memory, Survival breaking, Survival replace, Balanced breaking, Admin), or use `/ebr config list`, `get <key>`, `set <key> <value>` and `reset <key>`. Changing a single option switches the preset to *Custom* and keeps the values you saw.

### Common config (power level limits)

These are the limits of the Hardcore preset. With the other presets the preset decides.

| Option | Creative | Level 0 | Level 1 | Level 2 | Level 3 | Range |
|---|---|---|---|---|---|---|
| `Reach` | 200 | 0 | 8 | 16 | 32 | 0 - 1000 |
| `MaxBlocksPlacedAtOnce` | 10000 | 128 | 256 | 512 | 2048 | 0 - 100000 |
| `MaxBlocksPerAxis` | 1000 | 8 | 16 | 24 | 32 | 0 - 1000 |
| `MaxMirrorRadius` | 200 | 16 | 32 | 48 | 64 | 0 - 1000 |

A level-0 limit of 0 for blocks placed at once or blocks per axis disables the build modes until the power level is raised.

### Client config

The eleven Player Settings above: `Visuals.showBlockPreviews`, `onlyShowBlockPreviewsWhenBuilding`, `showMiniBlockPreview`, `maxBlockPreviews`, `appearAnimationLength`, `breakAnimationLength`, `previewScale`, and `Performance.previewRenderDistance`, `enableUpdateThrottling`, `maxMiniBlockPreviews`, and `Gameplay.balancedBreakingEnabled` (default on; applies to singleplayer and LAN worlds you host).
