# Effortless Building Remastered 6.0.0: core audit (bugs, performance, security, designs)

Audited 2026-12-06, read-only. `O:` = `versions/1.21.1/common/src/main/java/sophisticated/building/` (branch `mc/1.21.1`, the reference), `U:` = `local/upstream-eb/common/src/main/java/nl/requios/effortlessbuilding/` (original 4.2).

**How far this was checked.** Everything below was found by reading code. Nothing was run in game and no exploit packet was sent. "Verified" means the code path was read end to end and no check stops it; "suspected" means a step depends on behaviour I did not read or test. Each "verified" finding still needs one in-game or GameTest confirmation before a fix is released.

**Which branches.** The hot files are the same on all 18 branches apart from API renames (diff of `ServerBlockPlacer`, `BlockSet`, `UndoRedo`, `BlockPlacerHelper`, `ItemUsageTracker`, `InventoryHelper`, `BlockHelper`, `AbstractRandomizerBagItem` against `mc/1.21.1`; only mechanical changes found, see section 2). Unless a finding says otherwise it applies to every branch.

**Not covered.** Build mode shapes (the `audit-modes` session), the Sophisticated Backpacks extraction code (`fabric/`, `neoforge/` integration classes were not read, so backpack dupes are not ruled out), the render classes (`BlockPreviews`, `RenderHandler`) beyond the tick path, the Forge loader glue, and real timings or packet sizes.

## Top 10 recommendations

| # | What | Impact | Effort | Risk |
|---|---|---|---|---|
| 1 | Server must derive the block state from the item it charges (S1). Today a modified client pays 1 dirt and places any block state | Critical: survival item creation, lava/portal/spawner blocks | S | low |
| 2 | Bound packet decoding: cap the block and palette counts before allocating, cap the modifier list (S2, S4) | High: any connected player can exhaust server memory; reach check can be switched off | S | low |
| 3 | Server-side request gate per player: one pending operation, server-chosen apply time, drop on dimension change (S3, B2, B3) | High: nuker-style fast mining, unbounded queue, blocks applied in the wrong dimension | S | low |
| 4 | Fix the randomizer bag in Disabled mode: it takes two items per block and loses the item when placement fails (B1) | High: item loss in normal survival play | S | low |
| 5 | Fix `BlockSet.add` using the host's client limit on the integrated server (B4) | Medium: LAN guests and undo sets silently truncated, cross-thread access | S | low |
| 6 | Design A: compact server-authoritative build packet (section 5). Removes the whole class behind #1 and #2 and shrinks the packet to about 50 to 70 bytes | High, structural | L | medium |
| 7 | Clear the redo stack on a new build and store block entity data for creative undo (B5, B6) | Medium | S/M | low |
| 8 | Client preview: recompute only when the inputs changed, not every tick (P1) | Medium: client tick cost with large shapes | M | medium |
| 9 | Design B: `/ebr config` command plus S2C sync, screen later (section 6) | Medium: server admins | M | low |
| 10 | AE2: do not build it now (section 7). Spread large builds over ticks instead (P2) | Medium | M | medium |

If design A (#6) is built soon, #1 and the block-list half of #2 are solved by it. They are still worth a small patch release first, because A is large and they are exploitable today.

## 1. Bugs

### B1. Randomizer bag in Disabled mode charges two items per block and can lose the item (high, verified)
`O:item/AbstractRandomizerBagItem.java:355` calls `pickAndConsumeFromInventory`, which removes one item from the player (`:289-291`). It then calls `SERVER_BLOCK_PLACER.applyBlockSet` (`:366`), whose `placeIfAvailable` counts the same item again in `ItemUsageTracker` and removes it in bulk (`O:systems/ServerBlockPlacer.java:342`, `:245-248`). Result in survival, bag in hand, build mode Disabled:
- each right click costs 2 items for 1 block;
- with exactly 1 item left the first removal takes it, the tracker then finds 0, nothing is placed, and the item is gone;
- if the placement is refused (spawn protection, claim, cancelled event) the first item is gone as well.

Also `getStateForPlacement` may return null (`:363`, for example pointed dripstone or a torch without support). The entry then has a null new state, which `applyBlockEntry` treats as a break (`O:systems/ServerBlockPlacer.java:309`): a replaceable block at the clicked position (grass, snow layer) is broken instead, and the item is lost.
Fix: do not consume in `useOn`; pass the picked item to `applyBlockSet` and let the tracker charge it; return FAIL on a null state.

### B2. Delayed operations are applied in the player's current dimension (medium, verified)
`DelayedEntry` keeps the `Player` and positions only (`O:systems/ServerBlockPlacer.java:138`). `tick()` applies it in `entry.player.level()` (`:125-127`). `onPlayerChangedDimension` clears undo but not the queue (`O:CommonEvents.java:151-153`). A survival break waits up to `maxDelayTicks`; a player who enters a portal in that time mines the same coordinates in the other dimension, with reach checked only against the old position. Fix: store the dimension key in the entry and drop the entry when it differs; also drop on death.

### B3. The client chooses the apply time; the queue has no limit (medium, verified)
`ServerPlaceBlocksPacket` carries `placeTime` from the client (`O:network/message/ServerPlaceBlocksPacket.java:38`), used unchanged when survival replace does not apply (`O:systems/ServerBlockPlacer.java:46-61`). A value far in the future keeps the set (up to 10000 entries) and the player reference until logout; many packets queue many sets. There is no per-player limit on `delayedEntries`. Fix: clamp to `now .. now + 40` ticks, at most N pending entries per player.

### B4. `BlockSet.add` asks the client for the limit on the integrated server (medium, verified)
`O:utilities/BlockSet.java:61-69` uses `Services.PLATFORM.isPhysicalClient()`, which is also true for the server thread of a singleplayer or LAN world. Every server-side set (decoded packets through the list constructor `:44-48`, undo and redo sets) is then cut to `ClientSide.cachedLimit`, the limit of the host's local player (`:208`):
- a LAN guest with a higher power level, or in creative while the host is in survival, is silently cut to the host's limit, before validation and without the "capped" message;
- undo and redo sets are cut the same way, so a part of a build cannot be undone;
- the server thread reads `Minecraft.getInstance().player` and a static cache shared with the client thread.
Fix: make the cap a client-only call in `BuilderChain`, not part of `add`.

### B5. Redo stack is not cleared by a new build (low to medium, verified)
`addUndo` (`O:systems/UndoRedo.java:32-41`) never clears `redoStacks`. Build A, undo, build B, redo re-applies A on top of the changed world. Survival pays for it, so no dupe, but creative overwrites silently. Fix: clear redo in `applyBlockSet` when `restoring` is false.

### B6. Undo keeps block states only, no block entity data (medium, inherited, verified)
`BlockEntry` stores old and new state. A creative break of chests, signs or shulker boxes followed by undo restores empty blocks. The original has the same limit (`U:utilities/UndoManager.java:25-55`). Fix: keep the block entity NBT for creative breaks (memory cost, cap it).

### B7. Blocks are placed without neighbour or shape updates (medium, inherited from the Create schematic code, verified in code, effect suspected)
`world.setBlock(target, state, 18)` (`O:create/foundation/utility/BlockHelper.java:262`) is clients + known shape: no neighbour updates. Expected effects: sand and gravel placed in air do not fall until touched, redstone and observers do not react, fluids next to the build do not flow. The original uses flag 3 (`U:network/PacketHandler.java:204`). Decide on purpose: flag 3 is vanilla-correct but slower; a config option `updateNeighbours` (default on in survival) is a middle way.

### B8. Blocks whose item does custom work in `BlockItem.place` (medium, inherited, suspected)
Placement bypasses `BlockItem.place` and rebuilds its data steps by hand (`BlockHelper.applyItemData`, `:292-314`). Mods that override `place`/`placeBlock` are skipped, which is upstream issue #39 (Traveler's Backpack block entity corrupt). Ours has the same structure. A safe option: a block tag `effortlessbuildingremastered:vanilla_place_only` whose blocks are placed one by one through the real `BlockItem.useOn`, or refused.

### B9. Breaking ice returns "not broken" after giving drops and damaging the tool (low, verified)
`O:create/foundation/utility/BlockHelper.java:145-155` returns false after `mineBlock` and after drops. The entry is not added to undo and counts as failed.

### B10. Bag `use()` hands the click to the template item while the bag is in the hand (low, suspected)
`toUse.use(world, player, hand)` (`:390`, branches 1.16.3 to 1.21.1; 1.21.4 and newer call `toUse.getItem().use`). Items that act on the held stack (lily pad, frogspawn: `PlaceOnWaterBlockItem`) read the hand, which holds the bag, so the bag may be shrunk instead of the template. Test with a lily pad in a bag.

### B11. Smaller points (low)
- `isPlacingOrBreakingBlocks` and `ITEM_USAGE_TRACKER` are single global fields (`O:systems/ServerBlockPlacer.java:40`, `O:SophisticatedBuilding.java:49`). Safe while everything runs on the server thread; a place event handler that triggers another player's build inside ours would corrupt the tracker.
- `DelayedEntry` is a record in a hash set: adding it hashes the whole `BlockSet` (`:43,:61`), and two equal requests collapse into one. Use a list.
- Undo and redo maps keep an (empty) stack per UUID forever (`O:systems/UndoRedo.java:97-104`).
- Undo memory: 10000 entries x stack size 50 (up to 200) per creative player, roughly 100 bytes per entry, so about 50 MB (200 MB) worst case per player. Cap total entries per player, not only operations.

### Upstream issues checked against ours
| Issue | Ours | Status |
|---|---|---|
| #45/#27 item data lost on placement | data components applied (`BlockHelper.applyItemData`) | fixed, by reading |
| #39 Traveler's Backpack corrupt | same structure as upstream | suspected present (B8) |
| #38 crash with dripstone | exceptions caught, entry invalid (`O:utilities/BlockEntry.java:67-75`); but bag path B1 has no null check | fixed in build modes, open in bag path |
| #37 bedrock mineable | unbreakable skipped (`O:utilities/BreakToolHelper.java:179-181`) | fixed |
| #36 `Integer.MAX_VALUE` overflow in item counting | backpack counts are clamped to the upgrade limit (`O:utilities/InventoryHelper.java:158-170`) | not present, by reading; no AE2 path |
| #35 claims (OPAC) bypassed | place/break events on NeoForge/Forge, Common Protection API on Fabric (`fabric/.../FabricBlockEventHelper.java:27-45`) | handled; test with OPAC and FTB Chunks before claiming |
| #24 bag accepts non-block items | `O:gui/TemplateSlot.java:55-60` | handled, not tested |
| #42 per-dimension enable | no such option | missing, see section 8 |
| #47/#46 server settings | file config, no in-game editing | design B |
| #33 AE2 inventories | none | section 7 |
| #40 Forge 1.20.1 crash on second cube break | not reproduced, trace not matched | unverified |
| #8 sphere math, #21 vertical circles | shapes | `audit-modes` |
| #12, #15, #16, #18, #19, #22, #26, #1, #6 | no code match | unverified |
| #14 preview lock, #20 one key for undo/redo | not present | section 8 |

## 2. Cross-version

Diffed `mc/1.21.1` against the 17 other branches for the eight hot files. All differences are API renames (`player.level` vs `level()`, records vs classes on Java 8, `writeNullable` replaced by a boolean on 1.16 to 1.19.2, game rule and tooltip API on 1.21.5+/26.x). No port mistake found in these files. Points worth knowing:
- **1.16.3 to 1.19.4**: `startReach` uses a fixed 5.0/4.5 because `blockInteractionRange` does not exist (`versions/1.17.1/.../ServerBlockPlacer.java:489-493`). Reach attributes from other mods (Forge reach attribute) are ignored there; harmless, slightly stricter.
- **5.1.3 preview caching** (`BlockSet.changeCount`) exists only on `mc/1.21.1`; every other branch still rebuilds the outline and counts materials more often. Port it (S per branch).
- **B10** differs by branch (see there).
- **Forge** has `PROTOCOL_VERSION = 1` (`forge/.../ForgeNetworking.java:27`); NeoForge and Fabric were not checked for a version. Needed for design A.
- Not diffed: build modes, modifiers, GUI, loader glue, mixins. A full `diff -r common/` per branch is a cheap follow-up.

## 3. Performance

### P1. Client: the whole preview is recomputed every tick (medium, verified)
`O:systems/BuilderChain.java:236-320` runs each tick: clear, shape, modifiers, filters, world lookups, `getStateForPlacement` per block (`findNewBlockStates`), and in survival a break plan. The idle throttle is `MIN_TICKS_BETWEEN_UPDATES = 1` (`:62`), which never skips. `blocks.markChanged()` is raised unconditionally (`:237`), so the 5.1.3 outline cache is keyed on a later position comparison only. At 4096 blocks this is about 80000 placement-state calls per second.
Fix: key the result on (mode, options, modifiers, held item and count, start position, cursor block position and face, replace mode, a world-change counter for the bounding box). Recompute only when the key changes; recheck item counts every 10 ticks. Risk: stale previews if a key part is missed.

### P2. Server: a whole build is applied in one tick (medium, verified)
`applyBlockSet` (`O:systems/ServerBlockPlacer.java:216-262`) loops over up to 10000 entries in one tick. Per entry: `mayInteract`, `blockActionRestricted`, a template search that scans the whole inventory and allocates a list (`O:utilities/PlacementTemplates.java:36-45`, called once per item of an entry), on NeoForge/Forge a block snapshot capture, clone and event per block (`neoforge/.../NeoForgeBlockEventHelper.java:39-64`), then `setBlock`.
Fixes, in order of value:
1. Spread over ticks: N blocks per tick per player (config, default about 2000), keeping the entry in `delayedEntries` with a cursor. The undo set is committed when the operation ends.
2. Cache the template per item until the stack is used up.
3. NeoForge/Forge: capture once for the batch and fire `onMultiBlockPlace` in chunks (changes event semantics for claim mods: test).
4. In creative, drops are skipped already; nothing to gain there.

### P3. Survival requests are estimated twice, then selected again (low to medium, verified)
`breakBlocks` calls `estimateBreak` once, and again when balanced (`O:systems/ServerBlockPlacer.java:160-163`); each runs `selectTool` per block; `applyBlockSet` selects again. Up to 3 tool selections per block. Cache the selection per block state within one request.

### P4. Network (medium for large builds, estimate)
`BlockSet.encode` writes positions as deltas in `HashMap` order (`O:utilities/BlockSet.java:115,140-146`), and `writeVarInt` of a negative delta is 5 bytes. So a block costs up to 16 bytes, not "a few": 10000 blocks is on the order of 100 to 160 KB (estimate, not measured). Cheap fix without a redesign: sort entries by position and zig-zag encode the deltas, about 4 bytes per block. Design A removes the list.

### P5. Per-tick server work (low, verified)
Per player every 10 ticks: backpack counts, upgrade state, tool list (`O:CommonEvents.java:164-215`). Fine at normal player counts. `delayedEntries` iteration is cheap.

## 4. Security (what a modified client can do)

### S1. Any block state for the price of any item (critical, verified)
The packet carries a palette of (block state NBT, item id) pairs chosen by the client (`O:utilities/BlockSet.java:160-169`). The server charges `block.item` (`O:systems/ServerBlockPlacer.java:342`) and places `block.newBlockState` (`O:utilities/BlockPlacerHelper.java:102-103`, `BlockHelper.placeSchematicBlock`). No line checks that the state belongs to the item. In survival: send item = dirt, state = diamond block, pay one dirt, mine the diamond block. The same works for states with no item at all: lava and water sources, fire, nether and end portal blocks, spawners, bedrock, barriers, command blocks. In creative on a non-op account it places operator-only blocks.
Fix (small): on the server require `item instanceof BlockItem`, `state.getBlock() == blockItem.getBlock()` (plus the bag and merge cases the client legitimately sends), reject the request otherwise. Proper fix: design A.

### S2. Memory exhaustion from the block count field (high, verified in code; server reaction not tested)
`BlockSet.decode` reads `blockSize` and `paletteSize` as varints and allocates `new ArrayList<>(n)` (`O:utilities/BlockSet.java:160-173`) before any check. A 10 byte packet with n near 2^31 asks for a multi-gigabyte array on the network thread: an `OutOfMemoryError` at best disconnects the sender, at worst hits other threads. A packet of legal size (about 2 MB) can also carry about 500000 entries, all turned into objects before `validateBlockSet` rejects them (`O:systems/ServerBlockPlacer.java:540`). No permission is needed, only a connection. Fix: reject `n > maxBlocksPlacedAtOnce` (and palette size above a small cap) before allocating; allocate with `Math.min(n, 1024)`.

### S3. Mining delay and vanilla break checks can be bypassed (high, verified)
`breakBlocks` queues every request with its own delay (`O:systems/ServerBlockPlacer.java:166-170`); nothing checks that the player already has one pending. A single-block request is never "balanced" (`BalanceRules.applies`), so the cooldown does not apply. A modified client sends many single-block break packets per tick: each is mined after its own short delay, in parallel, anywhere within build reach, without vanilla's break-progress check. That is a nuker. Tool durability and hunger are still paid. Fix: one pending break per player (new requests rejected or queued behind it), and a per-player packet budget per second for place, break, undo and redo.

### S4. Reach check can be switched off with many modifiers (high, verified)
`ModifierSettingsPacket` stores the client's modifier list after capping each entry (`O:network/message/ModifierSettingsPacket.java:38-45`), but not the number of entries. `ModifierLimits.reach` sums all enabled entries (`O:utilities/ModifierLimits.java:35-50`) into `maxBlockDistance` (`O:utilities/BuildLimits.java`). A list of 1000 mirrors raises the allowed distance past any loaded chunk. Only the first position still has to be near the player. The same tag is written to the player's saved data and sent back at login, so it is also a way to bloat player files (up to the packet size). Fix: cap the list (the GUI's real maximum), strip unknown keys, and cap the summed reach.

### S5. Reach is checked once, at request time, against a loose bound (medium, verified)
`validateRequest` (`O:systems/ServerBlockPlacer.java:486-512`) allows build mode reach + blocks per axis + modifier reach + 3 from the player, as a cube, for any shape. It does not check that the set has the shape of the mode, so scattered single blocks anywhere in that cube pass (x-ray style sniping, or building through walls). Not re-checked at apply time (B2). Design A closes this.

### S6. Protection (good, with gaps)
Per block `mayInteract`, `blockActionRestricted`, loader events or the Common Protection API are in place (`:574-586`). Gaps: none found in the place and break paths; undo and redo run the same checks through `validateBlockEntry` (`:427`). Not tested against real claim mods.

### S7. Other C2S packets (low)
`OmegaBagWeightPacket` checks slot range and clamps weight. `IsUsingBuildMode`/`IsQuickReplacing` only flip flags; flipping them decides whether vanilla placement is cancelled, which a client could use to place with vanilla and the mod at once, with no gain. `PowerLevelPacket` is clientbound only (`O:network/PacketHandler.java:50`), so a client cannot raise its level. Undo and redo have no rate limit: spamming them on a 10000-block set is a lag source (covered by the budget in S3).

## 5. Design A: compact, server-authoritative build packet

### Goal
The client sends what the player did; the server computes the blocks with the same shared code. Nothing the client says about block states, items or counts is trusted.

### Packet `BuildRequest` (C2S), one for place and break
| Field | Bytes |
|---|---|
| protocol op: place or break, flags (skipFirst, quick replace) | 1 |
| build mode | 1 |
| mode options (fill, cube fill, raised edge, thickness, circle start, terrain noise, terrain type), packed | 2 to 3 |
| replace mode | 1 |
| anchor count + anchors: first as `long`, others as zig-zag varint deltas | 8 + up to 2 x 3..9 |
| clicked face, player facing | 1 |
| hit position inside the block, 3 x 4 bit (or 3 bytes) | 2 to 3 |
| held slot index (item is read from the server's inventory, never sent) | 1 |
| random seed for bags | 8 |
| modifier settings hash (settings are already synced by `ModifierSettingsPacket`) | 4 |
| expected block count and a 32 bit hash of the sorted positions | up to 3 + 4 |
Total about 45 to 65 bytes for any size, against up to 160 KB today. The response is the existing messages plus one new S2C `BuildResult(status, placedCount)` so the client can cancel its appear animation on a reject.

### Server steps
1. Rate and queue gate (S3), permission checks as today.
2. Read the held stack from the given slot. Not a block item or a bag: reject.
3. Check anchors: first anchor within start reach of the player, each further anchor within the mode's reach, extent within blocks per axis. This replaces the loose cube check (S5).
4. `positions = mode.getAllBlocks(anchors, options)`, then modifiers from the server's stored (capped) settings, then the filters (replace mode, world height, border). Stop and reject when the count passes the player's limit, during generation, not after.
5. Compare count and hash with the client's values. On mismatch still do nothing and answer `MISMATCH` (the client shows "preview out of date, click again" and resyncs modifiers). Do not "build what the server thinks": the player must get what the preview showed.
6. Block states: `BlockEntry.setItemAndFindNewBlockState` on the server with the sent facing, face and hit position, exactly the client's call (`O:systems/BuilderChain.java:491-497`). States that depend on neighbours can differ from the preview; the server's result wins, as in vanilla.
7. Apply as today (items, tools, protection, undo).

### What has to move or change
- **Shape code** is already coordinate-based (`getAllBlocks(player, x1..z2)`, `getFinalBlocks`, `O:buildmode/TwoClicksBuildMode.java:80`, `ThreeClicksBuildMode.java:184-187`), but reads options from static client state (`ModeOptions.getFill()` and others, `O:buildmode/ModeOptions.java:47-75`) and `buildmode/BuildModes.java`, `TwoClicks/ThreeClicksBuildMode`, `buildmodifier/Mirror.java`, `RadialMirror.java` reference client classes. Introduce an immutable `BuildParams` (mode, options, anchors, facing, face, hit, replace mode) and pass it down; the client fills it from its state, the server from the packet. Ray casts (`findSecondPos`, `findThirdPos`) stay client-only: their result is the anchor.
- **Modifiers**: make `findCoordinates` a pure function of (positions, settings). Server uses its stored copy; the hash catches an unsynced client.
- **Randomizer bags**: today the final pick is fresh client randomness (`randomizeBlockStatesFresh`, `O:systems/BuilderChain.java:482-498`) and the preview uses a per-position cache with an epoch (`O:item/AbstractRandomizerBagItem.java:175-191`). New rule: pick = `f(seed, position, bag contents, weights)` with `mixSeed(pos, seed)` and `SplittableRandom`, which already exists. The client draws a new seed per build, previews with it and sends it. The server recomputes from the bag stack in its own inventory. Availability: the client preview only offers templates the player has; the server must apply the same rule from its own counts in a fixed order (sort positions, same as the hash) so that running out of one block gives the same result on both sides. A seed chosen by the client only lets it choose among patterns it could have rolled anyway.
- **Terrain Mound**: the noise seed is already a function of the centre and base height (`O:buildmode/buildmodes/TerrainMound.java:74-75`), so the server gets the same result from the anchors and the two terrain options. Check that it uses no floating point input that differs per side (it rounds the centre; fine).
- **Replace modes and survival replace**: the replace mode is in the packet; which existing blocks are mined is decided from server world state as today.
- **Survival item selection**: unchanged, already server-side (`PlacementTemplates`, `ItemUsageTracker`).
- **Break**: same packet, no item; tool planning is already server-side.
- **Undo/redo**: unchanged (already id-less packets).

### Old clients
- Forge: raise `PROTOCOL_VERSION` (`forge/.../ForgeNetworking.java:27`); mismatching clients are refused at login with Forge's own screen.
- NeoForge 1.20.2+: `registrar.versioned("2")`, same effect.
- Fabric and NeoForge/Forge before payload versioning where needed: add the protocol number to the first S2C packet (`CommonConfigSyncPacket`) and a C2S `Hello(protocol)`; the server ignores build packets from players without a matching hello and sends one chat line ("update Effortless Building Remastered to 6.1"). Remove the old packet ids so an old client's packets are unknown and dropped.
- Release as 6.1.0 or 7.0.0 on all branches at once, "client and server must match", as 5.1.0 did.

### Risks
- Preview and server disagree in edge cases (world changed between preview and click, unsynced config, float differences). The count+hash check turns each into a visible reject, not a wrong build. Expect bug reports of "click did nothing" until the edge cases are found: log the reason on both sides.
- The refactor touches every build mode and modifier on 18 branches. The shape classes are nearly identical across branches, so do it on `mc/1.21.1`, add a unit test per mode ("client params -> same positions as before", using the existing 22 unit tests as the harness) and a GameTest for packet round trip, then port file by file.
- Rollout order suggestion: (1) small patch with S1, S2, S3, S4 fixes on all branches; (2) `BuildParams` refactor with no protocol change, shipped and tested; (3) new packet. Step 2 is safe to release alone.

Effort: L (about 2 to 3 weeks for the reference branch including tests, then roughly a day per branch family: 1.16, 1.17 to 1.19, 1.20, 1.21.x, 26.x).

## 6. Design B: in-game server config

### How the original does it
One `ServerConfig` object serialised to JSON. Clients receive it with `SyncServerConfigS2CPacket`; the screen `U:screen/ServerConfigScreen.java` edits a copy and sends `UpdateServerConfigC2SPacket(json)`; the server checks `player.hasPermissions(2)` (`U:network/PacketHandler.java:494-504`), replaces its config, saves `server_config.json` in the world folder (`U:config/ServerConfigStorage.java:12-41`) and syncs to everyone. The radial menu shows the button for ops and in singleplayer (`U:screen/RadialMenu.java:153,483`). Weak points to avoid: it accepts a whole JSON blob from the client (values must be clamped on the server), and per-world storage is what issue #47 complains about (no global default file).

### Proposal for ours
1. **Command first (S to M, all loaders, all versions):** `/ebr config list|get <key>|set <key> <value>|reset <key>`, registered in the existing `CommonEvents.registerCommands` (`O:CommonEvents.java:51`). Brigadier is the same from 1.16.3 to 26.3. Keys are the config paths; values go through `ConfigValue.set` and `IConfigHelper.save` (`O:platform/services/IConfigHelper.java`), which already exist for the Player Settings screen. Range checks come from the config spec (on Fabric's own JSON backend add min/max to `SimpleConfigValue` if it has none: check).
2. **Permission:** new server config value `configPermissionLevel` (default 2, range 0 to 4), itself only changeable at level 4 or from the console. Use `source.hasPermission(level)`.
3. **Sync:** after a change send `CommonConfigSyncPacket.fromCurrent()` to all players (already sent at login, `O:CommonEvents.java:110`). Extend it or add `ServerConfigSyncPacket` for the server values the client shows or predicts with (survival breaking and replace flags, limits, balanced breaking). Values the client never needs stay server-side.
4. **Screen later (M):** an "Server settings" button in the radial menu for players with the permission (the server tells the client in the sync packet whether it may edit; do not rely on the client's own op check). The screen lists entries from the sync packet and sends `SetConfigValue(key, value)` per change, which the server runs through the same code as the command. Reuse the vendored Catnip widgets of the Player Settings screen.
5. **Storage:** keep the loader config files (global defaults, which answers #47). NeoForge/Forge server configs are per world with a `defaultconfigs` fallback; Fabric's is our own file.

### Old versions
- 1.16.3 to 1.20.1: same command code. Forge `ForgeConfigSpec` values have `set` and `save`; check that `IConfigHelper.save` is implemented on every old branch (it is needed by the Player Settings screen, so likely yes).
- Packet registration differs per era (SimpleChannel, Fabric `PacketByteBuf` receivers, payloads from 1.20.2), but each branch already has `CommonConfigSyncPacket`, so the pattern to copy exists.
- NeoForge/Forge reload a config when its file changes; setting values in code and saving triggers a reload event. Make sure the sync is sent once, after the save.

## 7. AE2 integration

**Recommendation: no, not now.**
- Availability: the original supports AE2 on NeoForge 1.21.1 only (`ae2_version=19.2.17`; its Fabric build file notes "AE2 does not have a 1.21.1 fabric release", `local/upstream-eb/fabric/build.gradle:31`). To my knowledge AE2 has Fabric builds up to 1.20.1, Forge builds up to 1.20.1, and NeoForge builds for 1.21.1; I did not check which newer Minecraft versions have an AE2 release. So it would serve a few of our 48 jars: NeoForge 1.21.1 for certain, Forge and Fabric 1.20.1, 1.19.2, 1.18.2 if wanted, each with a different AE2 API.
- Effort: the original's integration is 447 lines (`U:compat/ae2/AE2Integration.java`) plus two packets and hooks in item counting; for us also a new optional service like `IBackpackIntegration`, a count cache for the client, and survival rules (does network extraction respect the Building Upgrade limits and power levels?). M per AE2 API generation.
- Risk: the original's open issue #36 (client crash, `Integer.MAX_VALUE` counts) and #33 come from this integration.
- Value: AE2 players are a large group in tech packs, and "build from the network" is a real feature there. But our survival design is built on the Building Upgrade in a backpack; an AE2 source skips that progression unless it is gated too.
- Better order: finish security and the packet first. If it is done later, do NeoForge 1.21.1 only, behind a generic "extra item source" service so that other storage mods can be added the same way, and clamp counts (`Math.min(count, limit)` before any addition).

## 8. Other improvements (short)
1. Per-dimension allow or deny list for the mod in survival (upstream #42): one config list, checked in `checkAndNotifyAllowedToUseMod`. S.
2. `BuildResult` feedback: when the server refuses or caps a build, say why in the action bar every time (today some paths return silently, for example `validateRequest` with `allowed <= 0`, `O:systems/ServerBlockPlacer.java:520`). S.
3. Preview lock (upstream #14): freeze the preview at a key press to walk around it before confirming. M.
4. One key for undo with Shift for redo, as an option (upstream #20). S.
5. Whitelist by UUID, not name (`O:systems/ServerBlockPlacer.java:471` compares the profile name). S.
6. Progress bar for builds spread over ticks (comes with P2).
7. Config option for neighbour updates on placement (B7).
8. Port the 5.1.3 preview caching to the other 17 branches.
9. A `/ebr undo clear` and a per-player entry cap for undo memory (B11).
10. Run the existing Fabric GameTests with a "hostile packet" suite: wrong state for item, huge counts, far positions, many modifiers. It keeps S1 to S5 fixed on every branch.
