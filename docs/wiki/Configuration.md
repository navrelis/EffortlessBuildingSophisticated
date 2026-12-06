# Configuration

There are three config files. Every option below lists its default and allowed range.

| File | Fabric | NeoForge / Forge | Scope |
|---|---|---|---|
| Client | `config/effortlessbuildingremastered-client.json` | `config/effortlessbuildingremastered-client.toml` | Your own previews (also editable in the Player Settings screen) |
| Common | `config/effortlessbuildingremastered-common.json` | `config/effortlessbuildingremastered-common.toml` | Power level limits |
| Server | `config/effortlessbuildingremastered-server.json` | `<world>/serverconfig/effortlessbuildingremastered-server.toml` | Rules the server enforces; sent to clients on join |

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
| `BalancedBreaking2.enabled` | true | | Balanced survival breaking for all players of a dedicated server ([Survival rules](Survival-Rules)). In singleplayer and on a LAN world you host, only the Player Settings toggle decides. |
| `BalancedBreaking2.durabilityMultiplier` | 2 | 1 - 20 | Durability uses each mined block costs the tool. |
| `BalancedBreaking2.exhaustionPerBlock` | 0.02 | 0.0 - 1.0 | Hunger exhaustion per mined stone block (weighted by hardness and tool) instead of `SurvivalBreaking.exhaustionPerBlock`. |
| `BalancedBreaking2.minFoodLevel` | 7 | 0 - 20 | An operation is refused while the food level is below this (0 = never). |
| `BalancedBreaking2.cooldownBaseSeconds` | 2 | 0 - 3600 | Cooldown every operation starts with, in real-time seconds. |
| `BalancedBreaking2.cooldownMillisPerBlock` | 43 | 0 - 10000 | Milliseconds each mined block adds (a stone block counts 1, a block counts its hardness / 1.5). |
| `BalancedBreaking2.cooldownMaxSeconds` | 90 | 0 - 86400 | Longest cooldown (never shorter than the base). |
| `BalancedBreaking2.maxToolReductionPercent` | 20 | 0 - 90 | Most a fast tool takes off each block's cooldown and hunger, in percent. |
| `BalancedBreaking2.upgradeReductionPercentPerTier` | 5 | 0 - 20 | Percent the Building Upgrade (Sophisticated Backpacks) takes off the cooldown per tier. |
| `BalancedBreaking2.cooldownWindowMinutes` | 30 | 1 - 1440 | Window in which a player's operations are counted for the escalation. |
| `BalancedBreaking2.cooldownFreeUses` | 10 | 0 - 1000 | Operations in the window that get no escalation. |
| `BalancedBreaking2.cooldownStepSeconds` | 0 | 0 - 3600 | Escalation: seconds added for every operation in the window beyond the free ones (0 = off). |

### Common config (power level limits)

| Option | Creative | Level 0 | Level 1 | Level 2 | Level 3 | Range |
|---|---|---|---|---|---|---|
| `Reach` | 200 | 0 | 8 | 16 | 32 | 0 - 1000 |
| `MaxBlocksPlacedAtOnce` | 10000 | 128 | 256 | 512 | 2048 | 0 - 100000 |
| `MaxBlocksPerAxis` | 1000 | 8 | 16 | 24 | 32 | 0 - 1000 |
| `MaxMirrorRadius` | 200 | 16 | 32 | 48 | 64 | 0 - 1000 |

A level-0 limit of 0 for blocks placed at once or blocks per axis disables the build modes until the power level is raised.

### Client config

The eleven Player Settings above: `Visuals.showBlockPreviews`, `onlyShowBlockPreviewsWhenBuilding`, `showMiniBlockPreview`, `maxBlockPreviews`, `appearAnimationLength`, `breakAnimationLength`, `previewScale`, and `Performance.previewRenderDistance`, `enableUpdateThrottling`, `maxMiniBlockPreviews`, and `Gameplay.balancedBreakingEnabled` (default on; applies to singleplayer and LAN worlds you host).
