# Effortless Building Remastered vs. Effortless Building (Requios), source comparison

Compared 2026-12-06. Every claim below was read in code; refs are `file:line`.
**Paths:** `U:` = `local/upstream-eb/common/src/main/java/nl/requios/effortlessbuilding/` (original), `O:` = `versions/1.21.1/common/src/main/java/sophisticated/building/` (ours, branch `mc/1.21.1`). Ours is hard-forked from original 4.x and has since diverged; the original's 1.21.1 branch was rewritten in 4.0 (a pipeline architecture), so this is not a comparison against the old Effortless Building 2.x/3.x.

## 0. The original, as compared

| Fact | Value | Source |
|---|---|---|
| Branch used | `1.21.1` (newest of 1.21.1 / 1.21.5 / 1.21.11 / 26.1 / 26.1.2 / 26.2 / 26.3 / feature/randomizer-tool) | `git ls-remote` |
| Mod version | 4.2 (MC 1.21.1, Java 21) | `gradle.properties:5,10` |
| Last commit | 2026-07-31 "Removed forge settings" (`5e38603`); CF 4.2 file uploaded 2026-07-26 | git log, CF search |
| Loaders | Fabric + NeoForge only (no Forge); NeoForge 21.1.80, Fabric loader 0.16.9 | `gradle.properties:27-35` |
| MC versions | one jar line per branch: 1.21.1, 1.21.5, 1.21.11, 26.1, 26.1.2, 26.2, 26.3 (CF also lists 4.3 for 1.21.11/26.x). Nothing below 1.21.1 | branches |
| License | LGPLv3 (`LICENSE`), active upstream (48 commits by main author in shallow history) | |
| CurseForge | ~13M total downloads (project), 4.2 file ~227K downloads. Page itself not loadable here (WebFetch unavailable); numbers are from search snippets, snippets were internally inconsistent, **treat as unverified** | WebSearch |
| Open issues | 47 numbered, ~30 open | `gh issue list` |

Ours: 6.0.0, MC 1.16.3 to 26.2 on 17 `mc/*` branches, Fabric/NeoForge/Forge where the loader exists (CHANGELOG.md:11,251-290). On `mc/1.21.1`: Fabric + NeoForge (jar covers 1.21 and 1.21.1) + Forge 52 and a separate Forge 1.21 jar (`versions/1.21.1/README.md:3-6`). Java 264 files in `common/` vs 104 upstream.

## 1. Summary table

| Area | Original (4.2) | Ours (6.0.0) | Verdict |
|---|---|---|---|
| MC versions / loaders | 1.21.1 to 26.3, Fabric+NeoForge | 1.16.3 to 26.2, + Forge, 17 branches (no 26.3 in the 6.0.0 notes; 5.2.0 added 26.3) | ours better (breadth); original has 26.3 current line |
| Build modes | 12 (Pyramid/Cone/Dome commented out) | 15 (+Pyramid, Cone, Terrain Mound; Line thickness works) | ours better |
| Modifiers | Mirror, Array, Radial Mirror | same three | same |
| Survival rules | optional tool/durability flags, "only placed blocks", max hardness | tool pick from inventory/backpack, durability, hunger, mining delay, balanced-breaking cooldown, survival replace, power levels | different (ours is a much larger system, original simpler) |
| Server trust model | server recomputes block set from 3 positions | client sends block set, server validates reach/axis/count/per-block | original better (smaller, authoritative) |
| Network per build | 1 packet, ~60-100 bytes, independent of block count | 1 packet, palette + varint deltas per block, grows with count | original better |
| Protection (spawn, adventure, claims) | none found in server path | `mayInteract`, `blockActionRestricted`, cancellable place/break events | ours better |
| Undo/redo | 50 ops/player, in memory, pos->(old,new) state | 50 default (10-200 config), item-accurate refunds, merge undo, retry on failure | ours better (correctness); same capacity |
| Items | 1 item (Randomizer Tool) | 4 randomizer bags, 3 reach upgrades, 5 building upgrades, 4 compressed blocks | ours better (more content), original simpler |
| Inventory sources | inventory + AE2 network (NeoForge) | inventory + Sophisticated Backpacks (Fabric, NeoForge) incl. tool swapper | different |
| Preview | recomputes pipeline each frame; renders up to 1000 models per frame (default) | computed on tick, reuses outline/copies (5.1.3), distance culling, mini preview, caps 4096 | ours likely better, **needs measurement** |
| Config | server config editable in-game; JSON | NeoForge/Forge toml, Fabric JSON; power-level tables; Player Settings screen | different |
| Per-tick/batch limits | none (all blocks in one tick, `setBlock(...,3)`) | none (all in one tick) except survival mining delay | same |
| Tests | 0 test files | 22 unit tests + 18 Fabric GameTests | ours better |
| Maintenance | active, author-driven | active, 6.0.0 | same |

## 2. Areas

### 2.1 Build modes
- **Original** (`U:buildmode/BuildModeEnum.java:7-18`): Disabled, Single, Line, Wall, Floor, Cube, Diagonal Line, Diagonal Wall, Slope Floor, Circle, Cylinder, Sphere. Pyramid/Cone/Dome are commented out (`:19-21`), class files `Pyramid/Cone/Dome.java` exist but are not registered. Line thickness commented out (`:9,13`).
- **Ours** (`O:buildmode/BuildModeEnum.java:22-36`): same 12 + Pyramid, Cone, Terrain Mound (own category, noise + shape options). Line thickness 1/3/5 for Line and Diagonal Line is enabled (`:24,28`, `ModeOptions.OptionEnum.LINE_THICKNESS`; CHANGELOG 4.1.0). No Dome.
- Verdict: ours better (+3 modes, thickness).

### 2.2 Modifiers
Both: Mirror, Array, Radial Mirror (`U:modifier/{Mirror,Array,RadialMirror}Modifier.java`; `O:buildmodifier/{Mirror,Array,RadialMirror}.java`). Limits: original `survivalMaxMirrorSize 256 / MaxArrayCount 64 / MaxArrayOffset 64`, creative 256/256/256 (`U:config/ServerConfig.java:23-25,42-44`); ours mirror radius by power level 16/32/48/64, creative 200 (`O:CommonConfig.java:157-171`) and array count capped so extent fits blocks-per-axis (`O:utilities/BuildLimits.java:50-53`). Verdict: same feature set; defaults differ.

### 2.3 Placement and breaking pipeline
- **Original server** (`U:network/PacketHandler.java:119-376`): runs `BuildPipeline.SERVER` (BuildMode -> Modifier -> Randomizer -> Constraint, `U:buildpipeline/BuildPipeline.java:46-53`), sorts by distance, checks affordability up front, `level.setBlock(pos,state,3)` per block (`:204,:277`), one bulk `consumeItems`. Constraints (`U:buildpipeline/ConstraintSystem.java:56-137`): world border/height, max blocks, protect tile entities for everyone; survival: optional "only blocks you placed" tracker, max hardness, require tool. Config defaults all off for tools/durability (`U:config/ServerConfig.java:27-30`).
- **No server-side reach check** of the click positions in the original: `getReach` is used only in build-mode shape code and client ray casts (grep: `Floor/Line/Wall/ThreeClicksBuildMode`, client files). **No spawn-protection / `mayInteract` / block-event calls** anywhere in `common/`, `fabric/`, `neoforge/` (grep returned nothing).
- **Ours server** (`O:systems/ServerBlockPlacer.java`): `validateRequest` rejects out-of-reach start, per-axis extent, any block beyond mode+modifier reach, caps count (`:486-530`); per entry `mayInteract` + `blockActionRestricted` (`:580-584`); `mayBuild` and whitelist/allowInSurvival (`:452-476`); loader place/break events via `IBlockEventHelper` (CHANGELOG 5.0.0: cancelled events are not charged). Items consumed in bulk by `ItemUsageTracker` (`:236-243`).
- **Survival breaking (ours only)**: tool search in hotbar/inventory/backpack (`O:utilities/BreakToolHelper.java`), unbreakable skipped (`:179-181`), durability multiplier, hunger, mining delay (`systems/ServerBlockPlacer.java:79`), balanced cooldown (`O:systems/BalancedBreaking.java`, `O:utilities/BalanceRules.java`, `BalanceCooldown.java`; defaults `O:ServerConfig.java:134-184`: 2 s + 43 ms/block, max 90 s, durability x2, min food 7). Survival replace off by default (`:103`).
- **Original survival breaking** has no hunger, cooldown or delay; durability and tool requirement are opt-in flags (`U:PacketHandler.java:185,415-424`).
- Verdicts: protection/anti-grief ours better; server-authoritative geometry original better; survival balance: different design (ours stricter, original more permissive). Do not market "balanced" as a perf feature.

### 2.4 Undo / redo
- Original: `MAX_STACK_SIZE = 50` per player, `ArrayDeque`, per-op map pos -> (old,new) (`U:utilities/UndoManager.java:25-55`). Memory only.
- Ours: `FixedStack<BlockSet>` sized `undoStackSize` default 50, range 10-200 (`O:ServerConfig.java:60`, `O:systems/UndoRedo.java:25-51`). Item-accurate: multi-item blocks (double slab, candles) refunded/charged correctly, failed entries kept for retry, merge undo (CHANGELOG 4.2.1, 5.0.0 fixes), survival undo never creates blocks/items free.
- Verdict: ours better on correctness, same capacity.

### 2.5 Items
- Original: `randomizer_tool` only (`neoforge/.../EffortlessBuilding.java:46-47`), plus a `RandomizerMenu`.
- Ours: `randomizer_bag`, golden, diamond, omega bags (`O:SophisticatedBuilding.java:51-54`), `reach_upgrade1-3` (`:55-57`, permanent power levels), `building_upgrade_1-4,omega` (Sophisticated Backpacks upgrades, tier caps 32/64/128/256/2048, `:68-72`), 4 compressed blocks (`:60-63`). Slot validation for bags in `O:gui/TemplateSlot.java:55-60`.
- Verdict: ours better in content; original better in simplicity (no progression items needed).

### 2.6 Network protocol
- Original C2S: `PlaceBuildModePacket` (mode, 2-3 positions as longs, hit face/location, 4 option enums, replace mode, flag) `U:network/PlaceBuildModePacket.java:43-82`; `BreakBuildModePacket`, `UndoPacket`, `RedoPacket`, `UpdateModifiersC2S`, `UpdateServerConfigC2S`, `BuildModeHintC2S`, `QueryAE2CountC2S`. S2C: `SyncModifiers`, `SyncServerConfig`, `SyncAE2Count`. Size independent of block count.
- Ours: `ServerPlaceBlocksPacket(BlockSet, placeTime)` / `ServerBreakBlocksPacket` (`O:network/message/ServerPlaceBlocksPacket.java:16-30`). `BlockSet.encode` writes a (BlockState NBT, item) palette then varint dx/dy/dz deltas per block (`O:utilities/BlockSet.java:114-157`): size grows linearly with block count (a few bytes per block + palette). 16 packet types in total (`O:network/message/`), incl. power level, balance state, break countdown, backpack counts.
- Verdict: **original better**. Both are 1 packet per build (no per-block packets in either); the original's is constant-size. At 10000 blocks ours is roughly tens of KB (estimate, **measure**).

### 2.7 Server performance code
- Neither batches across ticks or limits blocks per tick; both apply a whole build synchronously in the packet handler (`U:PacketHandler.java:204-277`; `O:ServerBlockPlacer.java:216-245`). Block-count caps: original `survivalMaxBlocksPlaced 2000 / creative 50000` (`U:ServerConfig.java:21,40`) enforced in `ConstraintSystem:67-75`; ours 128/256/512/2048 by level, creative 10000 (`O:CommonConfig.java:91-106`) plus hard `maxBlocksPlacedAtOnce 10000` (`O:ServerConfig.java:45`).
- Ours does extra per-block work: `mayInteract`, `blockActionRestricted`, tool selection, event firing. Original does extra: recompute shape server-side (cheap integer math) and `Block.getDrops` per displaced block.
- Verdict: **no verified server-side perf win**; the only honest claim is "same". Our CHANGELOG 5.1.3 itself says "No speed gain was measured".

### 2.8 Client preview / rendering
- Original: `BlockPreviewRenderer` calls `BuildPipelineClient.getPreviewBlocks` **in the render path** (`U:render/BlockPreviewRenderer.java:65`), which runs mode + modifiers + constraints and sorts (`U:buildpipeline/BuildPipelineClient.java:268-298`), then `renderSingleBlock` per block up to `maxBlockPreviews` default 1000, range 50-10000 (`U:render/BlockPreviewRenderer.java:104,129-146`, `U:ClientConfig.java:27,34-35`) and recomputes border edges every frame (`:190-200`).
- Ours: recompute in client tick (`O:systems/BuilderChain.java:240-300`); idle throttle exists but `MIN_TICKS_BETWEEN_UPDATES = 1` (`:62`), i.e. a gate of 1 tick only while the player is still. 5.1.3: outline rebuilt only when positions change, material list counted once per tick (CHANGELOG:81-101). Preview distance cull `previewRenderDistance` 64 (`O:ClientConfig.java:96`), `maxBlockPreviews` 4096 (`:58`), mini-preview cap 4096. Catnip outliner vendored.
- Verdict: ours likely better on per-frame cost for large shapes, but not measured; ours also allows 4x more previews by default, which could be slower. Candidate for the benchmark.

### 2.9 Config
- Original: single `ServerConfig` instance with JSON (de)serialization, editable via in-game screen and synced (`U:ServerConfig.java:119-172`, `UpdateServerConfigC2SPacket`, `ServerConfigScreen`), client JSON (`U:ClientConfig.java`, 4 options). Open issue #47 asks for a default config file.
- Ours: NeoForge/Forge `ModConfigSpec` toml, Fabric file-backed JSON (CHANGELOG 4.2.0), Common/Server/Client split with 30+ options incl. power-level tables, balanced breaking, survival replace, whitelist; Player Settings screen (CHANGELOG 5.0.0). Power-level limits synced (`CommonConfigSyncPacket`).
- Verdict: different. Original has in-game server editing; ours has far more options.

### 2.10 Loaders and MC versions
See sections 0 and 1. Fabric/NeoForge in both; **Forge only ours**; MC 1.16.3 to 1.20.4 only ours (CHANGELOG:260-278). Original newer: 26.3 as native line (ours added 26.3 in 5.2.0, `CHANGELOG:34-38`).

### 2.11 Integrations
- Original: Applied Energistics 2 (NeoForge): item counts from linked terminal, extraction, restock (`U:compat/ae2/AE2Integration.java`, `U:InventoryHelper.java`, packets `QueryAE2Count/SyncAE2Count`; CF notes AE2 is NeoForge only). Issue #33 says external linked inventories don't otherwise work.
- Ours: Sophisticated Backpacks (Building Upgrade feeds builds, Tool Swapper tools; Fabric via unofficial port, NeoForge official) with Curios/Trinkets worn-backpack scan (`O:integration/*`, CHANGELOG 4.1.0). **No AE2 integration** (grep of ours: no AE2 code). Neither mentions Create etc.
- Verdict: different; original better for AE2 users, ours better for backpack users.

### 2.12 Upstream issues vs our code
Only matched where code on both sides confirms it. "Open" = open on GitHub at check time.
| Upstream issue | Original code | Ours | Verdict |
|---|---|---|---|
| #37 mine bedrock with max hardness 5 (open) | `hardness > max` with bedrock -1 never true (`U:ConstraintSystem.java:127-130`) | unbreakable = destroySpeed < 0 always skipped (`O:BreakToolHelper.java:179-181`) | ours fixes it |
| #24 Randomizer bag accepts non-block items, freezes (open) | menu slots `BlockItem` check exists in `U:menu/RandomizerMenu.java:168-184` for NeoForge menu; issue is tagged `[1.20]` | slot validation `O:gui/TemplateSlot.java:55-60` | not verifiable on 1.21.1; do not claim |
| #45 blocks lose item NBT/components when placed (open) | 4.2 code transfers components for single stacks (`U:PacketHandler.java:149-157,335-352`) | storage blocks keep contents and name (CHANGELOG 4.2.0) | likely already fixed upstream on this branch; do not claim |
| #11 can only replace blocks placed this session (closed) | "only placed blocks" default true (`U:ServerConfig.java:27`), in-memory tracker (`PlacedBlockTracker`) | feature absent, any block can be mined with a tool | different by design |
| #1, #6, #22, #26, #39, #38, #36, #15, #8 | not reproduced or not matched in code | n/a | **unverified, do not claim** |
Our fixes vs *older* upstream/our own earlier builds (survival merge undo, double-charge of multi-item blocks, undo-stack blocking, Fabric held-block loss: CHANGELOG 5.0.0 "Fixes") are real but are fixes of our own regressions, not of the current 4.2 original.

### 2.13 License, maintenance
Both LGPLv3 forks of the same project (`U:LICENSE`; ours `versions/1.21.1/LICENSE.txt`, Catnip/Ponder parts MIT, `README:Layout`). Both active. Ours renamed to "Effortless Building Remastered", mod id `effortlessbuildingremastered`.

## 3. Benchmark candidates

Triggers: original radial menu Alt, modifiers `+` (keypad), undo `Z` / redo (`U:utilities/KeyBindings.java:17-40`); ours Alt radial, `+` HUD, Z/Y (third arg `true`, probably Ctrl-modified, not verified) (`O:ClientEvents.java:41-47`). Build mode via radial menu; Creative needs no items. Server limits: set original `creativeMaxBlocksPlaced` via its server config screen, ours `maxBlocksPlacedAtOnce`/`...Creative` in common/server config.

1. **Large cube fill, creative (10-50k blocks)**: Cube mode, two clicks on opposite corners, server `/tick` or timings around the packet handler (`PacketHandler.handlePlaceBuildMode` / `ServerBlockPlacer.applyBlockSet`). Compare tick time, packet bytes (original constant vs ours linear). Expected: original smaller packet; place time comparable.
2. **Packet size scaling**: 100 / 1000 / 10000 blocks; log payload size (netty / `read_network_requests` equivalent). Expected: original flat, ours linear.
3. **Same fill in survival with items**: Cube 32x32x1 with a stack of 64 + chest/backpack. Original: inventory + AE2; ours: inventory + backpack Building Upgrade. Measure server tick spike.
4. **Mass break survival**: Wall/Cube break (left click sequence) 2000 stone with iron pickaxe. Original: instant w/o cost; ours: delay + cooldown + hunger. Functional, not perf.
5. **Preview frame cost**: Cube 40x40x40 hollow second click held (preview of ~5-10k blocks), compare FPS and `maxBlockPreviews` (orig 1000, ours 4096) with same cap set on both. Expected: ours better only if its caching works; record both default and equalised caps.
6. **Preview CPU while idle in build mode** holding a block and looking at terrain: client tick/frame time (original recomputes each frame, ours per tick).
7. **Undo of a 10k build** and redo: time and item correctness in survival (double slabs, candles).
8. **Protection**: build mode fill across spawn protection / with a cancelling place-event mod: original places, ours refuses.
9. **Bedrock with max hardness**: set `survivalMaxHardness` 5 on original, try Wall break across a bedrock floor: original breaks bedrock (code-predicted, `ConstraintSystem:127-130`).
10. **Feature checks**: Pyramid, Cone, Terrain Mound, line thickness (ours only); AE2 linked terminal builds (original only).
11. **Multi-version/loader**: just a matrix, no in-game perf.

## 4. Where the original is better or we lost something

- **Server-authoritative shape**: server regenerates blocks from 2-3 positions (`U:PacketHandler.java:122-127`, AGENTS.md "never trusts the client"); ours trusts the client block set and validates (`O:ServerBlockPlacer.java:486-530`). Ours has a larger attack surface.
- **Smaller network payload**, constant per build (2.6).
- **Applied Energistics 2 integration** (NeoForge) is absent in ours.
- **Newer MC lines natively**: 26.3 and 4.3 builds on 1.21.11 / 26.x; ours added later and one release behind in numbering.
- **In-game server config editing** (`UpdateServerConfigC2SPacket`, `ServerConfigScreen`); ours uses files/loader config screens.
- **"Only blocks you placed" survival rule** (`survivalOnlyPlacedBlocks`, `PlacedBlockTracker`): no equivalent in ours.
- **Simpler survival**: no cooldowns/hunger/progression items; our balanced breaking and low level-0 limits (reach 0, 128 blocks, 8 per axis, `O:CommonConfig.java:64-139`) are a design choice many players find restrictive (original survival defaults: reach 32, 2000 blocks, 64 per axis).
- **Smaller codebase** (104 vs 264 Java files, 0 vendored GUI library).
- Dome is absent in both; the original's Pyramid/Cone/Dome code is unregistered, so no loss, but nothing to market against.
- Our preview cap default is 4096 vs 1000, and the idle throttle is effectively 1 tick: avoid claiming "faster previews" without measurements.

## 5. Not verified
CF stats; issues #1, #6, #8, #15, #22, #26, #36, #38, #39; real timings and packet sizes (all numbers marked "estimate"); upstream behaviour on Fabric vs NeoForge differences; our 6.0.0 on Forge; the original's 4.3 branches (only 1.21.1 read).
