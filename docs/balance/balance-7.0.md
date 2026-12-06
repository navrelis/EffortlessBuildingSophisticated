# Balance review for 7.0.0

Goal (user): not too restrictive, not overpowered, and still "the best quality-of-life building tool ever".

Source: `versions/1.21.1` on `mc/1.21.1`, package `sophisticated.building` (paths below are relative to it), `.knowledge/decisions.md` "5.2.0 balance rework", `docs/comparison/differences.md`. Nothing here is implemented; no code was changed.

Short version: make **time while breaking** the one visible price of mass breaking, drop the lockout and the hidden taxes, open up level 0, and make the last power level reachable before the dragon.

---

## 1. Current state

### 1.1 Power levels (`CommonConfig.java`, `attachment/PowerLevel.java`)

| | Level 0 | Level 1 | Level 2 | Level 3 | Creative | Original mod (survival) |
|---|---|---|---|---|---|---|
| Placement reach | 0 (vanilla reach) | 8 | 16 | 32 | 200 | 32 |
| Build-mode reach (reach + 6) | 6 | 14 | 22 | 38 | 206 | 32 |
| Blocks per operation | 128 | 256 | 512 | 2048 | 10000 | 2000 |
| Blocks per axis | 8 | 16 | 24 | 32 | 1000 | 64 (array) |
| Mirror radius | 16 | 32 | 48 | 64 | 200 | 256 |

Reach upgrades (permanent, used in order, one item each):

| Upgrade | Recipe | When a player can make it |
|---|---|---|
| 1 | ender pearl + 4 slime balls | early, but needs luck (endermen, a swamp or slime chunk) |
| 2 | ender pearl + 4 blaze powder | after a Nether fortress |
| 3 | end crystal + 4 chorus fruit + 4 ghast tears (5 tears in total with the crystal) | only after the dragon (chorus fruit grows in the outer End) |

### 1.2 Survival breaking (`ServerConfig.java`, `systems/ServerBlockPlacer.java`, `systems/BalancedBreaking.java`, `utilities/BalanceRules.java`, `utilities/BalanceCooldown.java`)

| Rule | Value today |
|---|---|
| Survival breaking | on |
| Survival replace | **off** |
| Mining delay before the blocks vanish | sum of vanilla break ticks, capped at `maxDelayTicks` = 40 (2 s); then all blocks break in one tick |
| Pending breaks per player | 1 (`pendingCount(player, true) > 0` refuses) |
| Requests per second | 30 (`validation.maxRequestsPerSecond`) |
| Balanced breaking (2+ blocks, not creative) | on (dedicated server: server config; singleplayer/LAN: host's client toggle) |
| Block weight | `w = clamp(hardness / 1.5, 0.1, 3)`: stone 1, deepslate 2, obsidian 3 |
| Tool reduction | `r = clamp(0.05 * log2(speed / 4), 0, 0.20)`, speed = tool speed + Efficiency bonus (`level² + 1`): iron 2.9 %, netherite 5.9 %, netherite + Eff V 15.6 % |
| Cooldown after the operation | `min(90 s, 2 s + 43 ms * sum(w * (1 - r))) * (1 - 0.05 * upgradeTier)`; saved per player, survives relog |
| Escalation per use | in code, off (step 0) |
| Hunger | need 7 food to start; `0.02 * min(w, 2) * (1 - r)` exhaustion per block (vanilla hand mining: 0.005) |
| Durability | 2 uses per block (`durabilityMultiplier`), stops before the tool breaks |

Cooldown today, in seconds (the blocks themselves vanish after at most 2 s):

| Blocks | Stone, iron | Stone, netherite | Deepslate, iron | Deepslate, netherite | Obsidian, netherite |
|---|---|---|---|---|---|
| 10 | 2.4 | 2.4 | 2.8 | 2.8 | 3.2 |
| 64 | 4.7 | 4.6 | 7.3 | 7.2 | 9.8 |
| 512 | 23.4 | 22.7 | 44.8 | 43.5 | 64.2 |
| 2048 | 87.5 | 84.9 | 90 (cap) | 90 (cap) | 90 (cap) |

Iron pickaxes cannot mine obsidian, so those blocks are skipped. An iron pickaxe (250 uses) lasts 125 blocks at 2 uses per block; a netherite one (2031) lasts 1015, less than one 2048-block operation.

### 1.3 Items

| Item | Today |
|---|---|
| Randomizer bags | basic 5 slots (4 leather + planks), golden 9 (4 gold, 4 quartz, leather), diamond 27 (4 diamonds, 4 amethyst, leather), omega 54 with slot weights (4 netherite ingots, 4 amethyst, leather) |
| Building Upgrade (Sophisticated Backpacks) | tiers 1-4 and omega; blocks pulled from backpacks per operation: 32 / 64 / 128 / 256 / 2048 (`differences.md:66`); each tier takes 5 % off the cooldown |
| Building Upgrade recipes | tier 1: upgrade base + 8 compressed dirt; tier 2: + 8 compressed cobblestone; tier 3: + 8 compressed sand; tier 4: + 8 compressed cobbled deepslate; omega: tier 4 + nether star + **7 netherite blocks** (63 ingots, 252 ancient debris) |
| Compressed blocks | cobblestone, dirt, sand, cobbled deepslate, 9 : 1 both ways; only a storage and recipe item |

### 1.4 How other mods price the same thing

| Mod | Price of mass building | Price of mass breaking |
|---|---|---|
| Effortless Building (original) | none beyond the items; survival limits 2000 blocks, reach 32 | instant, no cooldown, no hunger; durability and tool rules are opt-in flags |
| Construction Wand | wand durability; blocks per use 9 / 27 / 128 by tier (a port adds netherite 512) | destroy limit 9 (iron) / 25 (diamond), instant |
| Building Gadgets | energy: 50 FE per block, 500,000 FE buffer (10,000 blocks per charge) | Destruction Gadget: 16 x 16 x 16 at once, 200 FE per block, instant |

None of them locks the player out after an action, and none makes the player wait. They price by a resource (durability, energy) and by a size limit. Our time-while-breaking idea is new; it works if the wait is short for normal sizes and the player can keep doing other things meanwhile.

Sources: [Construction Wand (Modrinth)](https://modrinth.com/project/bV2crgLh), [RE:Constructed Wands](https://www.curseforge.com/minecraft/mc-mods/re-constructed-wands), [Building Gadgets config (gist)](https://gist.github.com/NielsPilgaard/52616759984fa9bd99bfe3ec612a4e8d), [Destruction Gadget wiki](https://github-wiki-see.page/m/Direwolf20-MC/BuildingGadgets/wiki/Destruction-Gadget), [Building Gadgets guide](https://www.minecraft-guides.com/mod/building-gadgets/).

---

## 2. Problems, from the player's side

1. **The cooldown is a lockout.** After a big break the tool refuses every break of 2+ blocks, and every replace placement, for up to 90 s. The player stands still and waits. It also survives a relog.
2. **The blocks pop, then the wait starts.** 2048 blocks vanish in one tick after at most 2 s (a lag spike on the server), and the 88 s that follow feel like punishment, not like work.
3. **Level 0 feels crippled.** 8 blocks per axis and vanilla reach against the original's 64 and 32. A new player's first wall is 8 x 8. This is the first impression of the mod.
4. **Level 3 is post-dragon.** Chorus fruit and 5 ghast tears arrive when the base is already built.
5. **Hidden taxes.** Double durability and 4x hunger are not shown anywhere; players only see "my pickaxe is gone".
6. **Good tools barely matter.** Netherite with Efficiency V saves 16 %.
7. **Survival replace is off.** One of the strongest features is hidden by default.
8. **Building Upgrade tier 1 pulls 32 blocks**, less than one stack. The omega tier costs 252 ancient debris.
9. **Slot weights only in the netherite bag.** A pure comfort feature is locked behind the most expensive recipe.
10. **Twelve balance keys, no preset.** A server owner cannot say "casual" or "hardcore" in one line.

---

## 3. Proposals, ranked

Effort: S = under a day, M = a few days, L = a week or more. Files are relative to `common/src/main/java/sophisticated/building/` unless a full path is given.

### P1. Progressive breaking replaces delay and cooldown (L)

Big breaks take time while they run; nothing is locked afterwards. Full design in section 4.

- Work of a block: `work = w * (1 - r)`, `w = clamp(hardness / 1.5, 0.1, 3)` (unchanged).
- Duration: `ticks = min(1200, ceil(0.6 * sum(work))) * (1 - 0.05 * upgradeTier)`. 0.6 ticks = 30 ms per stone block, cap 60 s.
- No lockout afterwards (`restTicks` = 0 by default).
- The player may place blocks, walk around nearby and use chests while the break runs.

Files: `systems/ServerBlockPlacer.java`, new `systems/ProgressiveBreak.java` and `utilities/BreakPacing.java`, `systems/BalancedBreaking.java`, `utilities/BalanceRules.java`, `utilities/BalanceCooldown.java` (removed), `ServerConfig.java`, `network/message/BreakCountdownPacket.java`, `network/message/BalanceStatePacket.java`, `client/ClientBalanceState.java`, `render/BlockPreviews.java`, lang files, tests.

### P2. Tools matter twice as much (S, with P1)

`r = clamp(0.10 * log2(speed / 4), 0, 0.40)`: iron 5.9 %, diamond 10 %, netherite 11.7 %, netherite + Eff V 31.3 %. Config `maxToolReductionPercent` 20 -> 40, and a new `toolReductionPercentPerDoubling` = 10.

This goes beyond the user's earlier "only a little"; with time as the only price a visibly faster netherite pickaxe is the reward players expect. Keep 5 % / 20 % if the user disagrees; the examples then run about 6 % (netherite) to 23 % (netherite + Eff V) longer.

Files: `utilities/BalanceRules.java` (`toolReduction`), `utilities/BreakToolHelper.java` (`balanceToolReduction`), `ServerConfig.java`.

Worked examples with P1 + P2 (time until the last block is gone; no wait afterwards):

| Blocks | Stone, iron | Stone, netherite | Stone, netherite Eff V | Deepslate, iron | Deepslate, netherite | Deepslate, netherite Eff V | Obsidian, netherite | Obsidian, netherite Eff V |
|---|---|---|---|---|---|---|---|---|
| 10 | 0.3 s | 0.3 s | 0.25 s | 0.6 s | 0.55 s | 0.45 s | 0.8 s | 0.65 s |
| 64 | 1.9 s | 1.7 s | 1.4 s | 3.7 s | 3.4 s | 2.7 s | 5.1 s | 4.0 s |
| 512 | 14.5 s | 13.6 s | 10.6 s | 29.0 s | 27.2 s | 21.2 s | 40.7 s | 31.7 s |
| 2048 | 57.9 s | 54.3 s | 42.3 s | 60 s (cap) | 60 s (cap) | 60 s (cap) | 60 s (cap) | 60 s (cap) |

Obsidian with an iron pickaxe: not minable, skipped (as today). Against today: 64 stone took 2 s + 4.7 s of lockout, now 1.9 s in total; 2048 stone took 2 s + 87.5 s of lockout, now 58 s of visible work with nothing after it. For scale: a player with a netherite Eff V pickaxe mines about 3 stone per second by hand, so 2048 stone is over 11 minutes; the mod does it in 42 s. That is a large gift already, so the time price is fair.

### P3. Open up level 0, smooth the levels (S)

| | Level 0 | Level 1 | Level 2 | Level 3 |
|---|---|---|---|---|
| Placement reach | 8 | 16 | 32 | 48 |
| Blocks per operation | 256 | 512 | 1024 | 2048 |
| Blocks per axis | 16 | 32 | 48 | 64 |
| Mirror radius | 32 | 64 | 96 | 128 |

Level 0 can then build a 16 x 16 wall or floor on the first day, which is enough to feel the mod; the levels still double what you can do. Level 3 matches the original's survival defaults (2000 blocks, 64 per axis). Larger sizes are safe once P1 spreads breaking over time.

Files: `CommonConfig.java` (defaults only). Saved config files keep old values, so new key names or a new section are needed, as in the 5.2.0 rework.

### P4. Reach upgrades follow the normal game progress (S)

| Upgrade | New recipe | Reached |
|---|---|---|
| 1 | spyglass in the middle, 4 iron ingots around (plus shape) | first hour or two (iron, copper, one amethyst geode) |
| 2 | ender pearl + 4 blaze powder (unchanged) | after the first Nether fortress |
| 3 | eye of ender in the middle, 4 diamonds on the sides, 4 amethyst shards in the corners | diamond age, before the dragon |

Intended pace: level 1 on day one, level 2 mid-game, level 3 when the player starts the big base. No End trip, no ghast farming.

Files: `common/src/main/resources/data/<modid>/recipe/reach_upgrade1.json`, `reach_upgrade3.json`.

### P5. One visible price: durability 1x, hunger halved (S)

- `durabilityMultiplier` 2 -> 1. An iron pickaxe then breaks 250 blocks, netherite 2031. Time is the price players see; a second, invisible one reads as a bug.
- `exhaustionPerBlock` 0.02 -> 0.01 (twice vanilla). 2048 stone costs about 19 exhaustion (5 food points, 2.5 shanks); 2048 deepslate about 10 food points.
- `minFoodLevel` 7 -> 6 (the vanilla sprint line, a number players know). A running break stops when food falls to 2.

Files: `ServerConfig.java` (defaults, new key names), `systems/BalancedBreaking.java`, `utilities/BalanceRules.java`.

### P6. Presets: casual / balanced / hardcore (M)

New server config key `preset = balanced` (`casual`, `balanced`, `hardcore`, `custom`). A preset supplies every value below; the single keys only count with `custom`. Presets also solve the "saved file keeps old defaults" problem for future retuning.

| Value | casual | balanced (default) | hardcore |
|---|---|---|---|
| Power levels | every level has the level 3 limits (reach 48, 2048 blocks, 64 per axis); upgrades not needed | P3 table | today's table (reach 0, 128 blocks, 8 per axis at level 0) |
| Ticks per work unit | 0.15 | 0.6 | 1.2 |
| Duration cap | 20 s | 60 s | 120 s |
| 2048 stone, iron | 14.5 s | 57.9 s | 115.7 s |
| Rest after a break | 0 | 0 | 5 s |
| Durability multiplier | 1 | 1 | 3 |
| Exhaustion per block | 0.005 (vanilla) | 0.01 | 0.03 |
| Min food to start | 0 | 6 | 10 |
| Survival replace | on | on | off |

Singleplayer and LAN keep the host's client toggle (off = no time cost at all), so the host can always switch balance off.

Files: `ServerConfig.java`, `CommonConfig.java` (getters read the preset), `network/message/CommonConfigSyncPacket.java`, the loader config helpers (`forge/`, `neoforge/`, `fabric/.../config/`), the in-game config screen. Coordinate with the `config` worker, who is changing the same files.

### P7. Survival replace on by default (S, after P1)

Replacing is mining plus placing, so it runs through the same progressive job: each block is mined and its replacement placed in the same step. The time price makes it safe to enable.

Files: `ServerConfig.java` (`SurvivalReplace.enabled` default), `systems/ServerBlockPlacer.java` (`scheduleReplaceMining`).

### P8. Building Upgrade tiers worth carrying (S)

- Blocks pulled from backpacks per operation: 32 / 64 / 128 / 256 / 2048 -> **128 / 256 / 512 / 1024 / no limit** (the power level still limits the operation).
- Each tier still takes 5 % off the break duration (omega 25 %: 2048 stone with iron in 43 s).
- Omega recipe: tier 4 in the middle, nether star below, 3 netherite ingots (top, left, right), 4 diamonds in the corners. 12 ancient debris instead of 252.

Files: `SophisticatedBuilding.java` (tier caps at the upgrade registration), `recipe/building_upgrade_omega.json`.

### P9. Bags (S to M)

- Slot weights also in the diamond bag (M: `item/DiamondRandomizerBagItem.java`, `gui/DiamondRandomizerBagScreen.java`, `gui/DiamondRandomizerBagContainer.java`, reuse `OmegaBagWeightPacket`). The omega bag keeps its 54 slots as its reason to exist.
- Omega bag recipe: 1 netherite ingot + 3 diamonds instead of 4 netherite ingots (S: `recipe/omega_randomizer_bag.json`).
- Golden bag: amethyst shards instead of quartz, so 9 slots do not need the Nether (S: `recipe/golden_randomizer_bag.json`).

### P10. Compressed blocks as building material (M, optional)

Building with cobblestone, dirt, sand or cobbled deepslate may take one compressed block from the inventory as 9 blocks and return the rest. One stack then carries 576 blocks, which fits the larger limits of P3. Without this the compressed blocks stay a recipe ingredient only.

Files: `utilities/InventoryHelper.java`, `systems/ItemUsageTracker.java`. Not checked: how the material count and the preview read the inventory.

### P11. Hard-block weight cap 3 -> 6 (S, optional)

With cap 3, 64 obsidian take 5 s with netherite; by hand it is about 9 minutes. With cap 6 (obsidian `w` = 6, everything up to hardness 4.5 unchanged) 64 obsidian take 10 s and 512 hit the 60 s cap. Only if obsidian or ancient-debris mining through the mod looks too cheap in play tests; the 5.2.0 decision was that obsidian must not be punishing.

Files: `utilities/BalanceRules.java` (`blockWeight`).

### Not changed

- Creative: no limits beyond the creative table, no time, no hunger, no durability.
- Operations of one block: a vanilla break, exempt from everything (`BalanceRules.MIN_BLOCKS` = 2).
- `stopBeforeToolBreaks` = true, `undoStackSize` = 50, `maxRequestsPerSecond` = 30.
- Placing stays instant (section 4.9).

---

## 4. Progressive breaking: design

### 4.1 Player's view

The player selects an area and clicks. The first block breaks at once, the rest follow in a sweep from the top down, each with its normal sound, particles and drops. A bar above the hotbar shows `Breaking 312 / 2048 · 41 s`. The player can walk around nearby, place blocks or sort a chest meanwhile. Pressing the break key again, or undo, stops the sweep; what is gone stays gone and is one undo step. When the bar is full the tool is ready again at once.

### 4.2 Duration and pace (new pure class `utilities/BreakPacing.java`, unit-testable like `BalanceRules`)

```
work(block)   = blockWeight(hardness) * (1 - toolReduction)      // existing BalanceRules.blockCost
W             = sum of work over the breakable blocks            // existing estimateBreak().cost()
ticks         = ceil(W * ticksPerUnit)                           // ticksPerUnit = 0.6
ticks         = min(ticks, maxSeconds * 20)                      // maxSeconds = 60
ticks         = max(1, round(ticks * upgradeFactor))             // 1 - 0.05 * tier
rate          = W / ticks                                        // work units per tick
```

Each server tick the job gets `credit += rate`. While `credit >= work(next block)`: break it and subtract its work. The job starts with `credit = work(first block)`, so the first block breaks in the tick the request arrives. Blocks that turn out to be unbreakable at their turn (changed, protected, no tool) are skipped and cost nothing.

Below the cap this is a steady 33 stone blocks per second. At the cap the rate rises: 2048 deepslate run at 34 blocks per second instead of 17.

Per-tick limits: at most 32 blocks per job per tick (this beats the 60 s cap, which only matters above 38,400 blocks, so never in survival with default limits) and at most 256 progressive blocks per tick for the whole server, shared in turn; a job that gets less keeps its credit. A level 3 job needs 1.7 blocks per tick, so 30 players breaking at once stay far below the server limit. This is also a real performance gain over today's "2048 blocks in one tick".

### 4.3 Order

Sorted once when the job starts: highest Y first, then distance to the first-click position, then the packed position as tie-break. Top-down keeps sand and gravel from falling into the cleared space and never removes the floor under the player first. The order depends only on the block set, so the client computes the same order for its outline without extra data.

### 4.4 Costs spread over the job

Everything is paid per block at the moment it breaks, with the code `applyBlockSet` already uses for one entry:

- Tool: chosen again per block from the live inventory and backpack (`BreakToolHelper.selectTool`), `durabilityMultiplier` uses per block, `stopBeforeToolBreaks` respected. No tool left for a block: it is skipped, the job goes on (other blocks may need another tool).
- Hunger: `exhaustionPerBlock * hungerFactor` per block. Start needs `minFoodLevel`. When the food level drops to 2 the job stops with a message.
- Drops: per block, where they go today.
- Protection: `mayInteract`, `blockActionRestricted` and the loader's break event per block at its turn, not only at the start.
- Sound and particles: the vanilla break event, at most 4 per tick per job.

### 4.5 Stop, pause, cancel

| Event | Result |
|---|---|
| Break key again, undo key, or the cancel packet | job stops; broken blocks stay; one undo entry for them. A second undo press undoes it |
| Player farther from the next block than the request-time limit (`BuildLimits.maxBlockDistance`) + 8 | job pauses, bar shows "too far"; back in range it continues; after 100 paused ticks it stops |
| Logout, death, dimension change | job stops at once; the undo entry for the broken part is kept |
| Switch to creative | the rest breaks in the next tick (creative has no pacing) |
| Chunk of the next block not loaded | block skipped |
| Food level 2, or no usable tool for all remaining blocks | job stops with a message |
| Server stop | job dropped; jobs are not saved |
| Balanced breaking switched off while a job runs | the rest breaks in the next tick |

Nothing is saved per player any more: the key `<modid>:balanceCooldown` in the player data and `copyData` on respawn go away.

### 4.6 Requests and the request budget

- Starting a job costs one request from `validation.maxRequestsPerSecond`, exactly like a break request today. The per-tick work of a job costs none. The cancel packet costs one.
- One job per player, as today (`pendingCount(player, true)`). A second break request, or a replace placement that has to mine, while a job runs is refused with the existing "break pending" message and changes nothing. Plain placements are not blocked by a running job.
- All request-time checks stay: allowed to use the mod, block set validation, reach, per-axis extent, block count. The estimate loop that already runs once per request supplies `W`; no second scan.
- `MAX_PENDING_PER_PLAYER` = 16 keeps counting queued placements only.
- `restTicks` (default 0; hardcore preset 100): time after a finished job in which a new job is refused. This is the "tiny lockout" switch; off by default.

### 4.7 HUD and feedback

- New `BreakProgressPacket(total, done, ticksLeft, state)` replaces `BreakCountdownPacket`. Sent at the start, every 10 ticks, and at the end; states: running, paused, finished, cancelled, stopped (hunger, tool). The client interpolates between packets.
- Bar above the hotbar: fill = done / total, text `Breaking 312 / 2048 · 41 s`; "paused, too far" in the pause state. It replaces the cooldown display in `ClientBalanceState`.
- The pending-break outline (`render/BlockPreviews.drawPendingBreaks`) shrinks as blocks go, using the order of 4.3. Optional polish: crack overlay on the next few blocks.
- `BalanceStatePacket` loses the cooldown fields and keeps "enabled" and the refusal reason (hunger).

### 4.8 Server pieces

- `systems/ProgressiveBreak.java`: one `Job` per player UUID: dimension, ordered entries with the block state expected at request time, their work, credit, rate, index, the undo set collected so far, paused ticks. `tick(server)` is called where `delayedEntries` are processed today.
- `systems/ServerBlockPlacer.java`: the break request creates a job instead of a `DelayedEntry` when balanced; the per-entry part of `applyBlockSet` becomes a method the job calls for one block. Unbalanced breaks (balance off, creative, one block) keep today's path.
- `systems/UndoRedo.java`: `startOperation()` today spans one call; a job needs an operation that stays open over many ticks and is closed at the end or on cancel. This is the riskiest part and needs its own tests.
- `utilities/BalanceRules.java`: `Refusal.COOLDOWN`, `settings(...)` and `displaySeconds` go; weights, tool reduction, hunger factor stay.
- `utilities/BalanceCooldown.java` and its test: removed (`restTicks` is one timestamp per job owner in memory).
- `ServerConfig.java`: new section `BalancedBreaking3` (so defaults reach existing installs): `enabled`, `ticksPerUnit` 0.6, `maxSeconds` 60, `restTicks` 0, `maxBlocksPerTickPerJob` 32, `maxBlocksPerTickServer` 256, `toolReductionPercentPerDoubling` 10, `maxToolReductionPercent` 40, `upgradeReductionPercentPerTier` 5, `durabilityMultiplier` 1, `exhaustionPerBlock` 0.01, `minFoodLevel` 6. `SurvivalBreaking.maxDelayTicks` is no longer read for balanced breaks.
- Tests: `BreakPacingTest` (duration, cap, rate, credit carry-over, first block at tick 0, upgrade factor), job tests for cancel, pause, logout, skipped blocks and the single undo entry.

Effort: L. Server pacing and undo about half of it, HUD and outline a quarter, config, lang, tests and wiki the rest. It changes the packet set, so it belongs in 7.0.0 with the other protocol changes, not in a later minor release.

### 4.9 Should big placements take time too?

No. Placing already has a price (the blocks), every comparable mod places at once, and instant placement is the moment that makes the mod feel great. A wait there would cost the "wow" and buy no balance.

Two things do make sense:

- Survival replace uses the breaking job (P7), because it mines.
- For server health only, placements above 512 blocks could be applied at 128 blocks per tick (2048 blocks in 0.8 s, which the existing appear animation hides). Optional, effort M, only if the benchmark shows a tick spike for large placements.

---

## 5. Open points and assumptions

- The numbers are computed from the formulas; nothing was play-tested. `ticksPerUnit` 0.6 is the value to tune first.
- P2 doubles the tool effect against the user's earlier wish; P5 lowers the durability multiplier the user set to 2 on 2026-12-05. Both are the user's call.
- Not checked in code: whether Unbreaking applies to mod-driven breaks, whether bags consume blocks from the bag or the inventory, how the tier caps are passed at registration.
- Mod id in the recipe paths changes to `effortlessbuildingexpanded` in 7.0.0.
- Mining Fatigue and Haste do not enter the tool speed today; left as is.
