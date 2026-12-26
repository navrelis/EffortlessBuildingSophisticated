# Changelog

One section per mod version. Every version before 5.0.0 shipped only for Minecraft 1.21.1
(NeoForge + Fabric); full unabridged patch notes for those live in `docs/history/PATCH_NOTES_*.md`.
Starting with 5.0.0, the mod is multi-version: each Minecraft version lives on its own `mc/<version>`
branch with its own `changelog/PATCH_NOTES_<mod version>.md`, which lists what differs on that Minecraft
version. This file summarises them; `README.md`'s support matrix lists every jar with its Minecraft
range, minimum loader version and Sophisticated Backpacks support. (4.3.0 was the working name of this
release while it was built; it was never published, so everything since 4.2.1 is 5.0.0.)

## 7.1.2 — Minecraft 26.4.1

* New: Minecraft 26.4.1 (Fabric, NeoForge, Forge), branch `mc/26.4.1`, with the Sophisticated Backpacks integration on NeoForge.
  It includes the fixes of 7.1.1.
* Every other Minecraft version: version number only, no gameplay changes.

## 7.1.1 — Panes, fences and walls connect

### Fixes

* Glass panes, iron bars, fences and walls placed with a build mode now connect to each other and to their neighbours, in the world and in the placement preview (issue #8).

## 7.1.0 — New build mode wheel, new art, build mode fixes

Every jar of every Minecraft version and loader is now 7.1.0.

Also new: Minecraft 26.4 (Fabric, NeoForge, Forge), branch `mc/26.4`, for now without the Sophisticated Backpacks
integration (Backpacks has no 26.4 build yet).

### Changes

* **New build mode wheel ("Modern").** The radial wheel has a new default look with category colours, segment hairlines
  and hover highlights, plus Modern variants (flat, soft, compact), further presets and the old Classic look, chosen with
  `Wheel.preset` in the client config. Every part (background, ring, buttons, icons, text, palette) can also be set on its
  own, in the client config and in the settings screen. No action bar text is shown behind the wheel, and the outside
  label sits on a dark backing clear of the ring.
* **New GUI art.** New icons, widgets, modifier panels and dark randomizer bag screens in the Modern style. The 7.0.0 mode
  art is kept as the Classic wheel icon style, the compressed block textures are the 7.0.0 art again, and the
  randomizer bag items have a new look.
* **Icon variants.** Four button icon variants A-D (`Wheel.buttonIcons`, default A) and four shaded wheel mode icon
  variants A-D (`Wheel.modeIcons`, default A Colour, or `glyphs`); the Spiral Staircase icon is redrawn as wedge steps
  around a post.
* **Config migration before the join.** The block limit migration of 7.0.0 now also runs before the first player joins on
  Fabric, so a stale 10,000 limit no longer overwrites the new default in singleplayer. A player who may edit the server
  config gets a clickable **[Raise limit]** in the "too many blocks" message; other players are told to ask an admin.
* **Build mode fixes.** A 1 block wide Circle or Ellipse is a line instead of empty. Hollow Stairs steeper than 1:1 start
  on the ground. Slope Floor and Diagonal Wall always reach the last click. A hollow Torus is closed when the tube is
  thicker than the ring, and a 1x1 Torus is one block. A click past the blocks per axis builds the shortened shape shown
  in the preview.
* **Spiral Staircase.** The treads are rasterised per wedge, reach the centre post in one piece at every size and no
  longer leave floating blocks.
* **Sophisticated Backpacks.** The Building Upgrade no longer adds its own settings tab to the backpack screen (the upgrade
  itself is unchanged). Versions and loaders without Sophisticated Backpacks support have nothing to remove.
* Fixed a crash on NeoForge and Forge when starting with a config file from an older version (new wheel and icon options were missing).

### Per Minecraft version

* **Before 1.20.5** (1.16.3 to 1.20.4): the glass wheel background has no blur on these versions; it gets a stronger tint
  instead. Everything else is the same.
* **1.16.3 to 1.18.2:** the Building Upgrade settings tab is removed on Forge, the only loader of these versions with
  Sophisticated Backpacks support.
* Full per-version lists are in each branch's `changelog/PATCH_NOTES_7.1.0.md`.

## 7.0.0 — Renamed to Effortless Building Expanded, five new build modes, security hardening

**Clients and servers must both run 7.0.0 (new network protocol).**

Effortless Building Remastered is now **Effortless Building Expanded**. The mod id changes from `effortlessbuildingremastered` to
`effortlessbuildingexpanded` (jars and config files are named after it); worlds, items, player data and configs of
6.x and of 5.2.0 and older (`sophisticatedbuilding`) are migrated automatically. Every jar of
every Minecraft version and loader is now 7.0.0. Install it on the client and the server.

### New

* **Build modes** Dome, Torus, Arch, Stairs and Spiral Staircase, and a Cylinder *Top and Bottom* (Open/Closed) option
  for hollow cylinders.

### Changes

* **For pack makers.** Addons, datapacks, recipes, tags, loot tables, quests and KubeJS scripts that use
  `effortlessbuildingremastered:` (or `sophisticatedbuilding:`) must be updated to `effortlessbuildingexpanded:`.
* **Balance presets.** Server config `Preset.preset`: `casual`, `balanced` (default), `hardcore` or `custom`. A preset sets
  the survival limits per Building Upgrade level (reach, blocks at once, blocks per axis, mirror radius), tool wear,
  hunger and the break speed together; only `custom` reads the single options. Balanced: reach 8 / 16 / 32 / 48, blocks
  at once 256 / 512 / 1,024 / 2,048, tool wear x1.5, hunger 0.01 per block, no breaking below 6 food. Survival replace is
  on by default. Reach Upgrade 1 and 3 and the Omega Randomizer Bag have new recipes.
* **Progressive breaking.** Survival breaking is a job: blocks are broken block by block, paced by hardness and tool
  (`BreakPacing`: 0.6 ticks per hardness unit, at most 60 s, 32 blocks per tick per job, 256 per tick on the server;
  every tool doubling of speed shortens it by 10 %, up to 40 %), with a progress bar on the HUD. It stops at the tool's
  last durability point, when hungry, on logout, death, dimension change and protection denial; undo restores what was
  broken. The old breaking cooldown is gone.
* **Break preview through terrain.** The outline of the blocks to break is also drawn dimly through terrain (x-ray).
* **Compact, server-checked build packet.** The client sends one small `BuildRequest` (mode, anchors, settings, seed;
  47 bytes for a 30,000 block build) instead of block lists; the server computes the positions itself, checks the count and
  hash, filters protected blocks and sets the states. Randomizer bag picks come from a seed, so both sides agree. A
  handshake (network protocol 2) refuses mismatched clients and servers; the server sends back its capped modifier
  settings, so the client shows what is really applied.
* **In-game server config.** `/ebe config list|get|set|reset` for the server config (permission level
  `Admin.configPermissionLevel`, default 2) and a Server Settings screen opened from Player Settings; changes are synced to
  the clients at once.
* **Creative builds up to 100,000 blocks.** The creative blocks-at-once and per-axis limits are 100,000 by default (config
  range up to 1,000,000), the server hard cap `Validation.maxBlocksPlacedAtOnce` 1,000,000. Survival limits are unchanged.
  Config files that still hold the old defaults (10,000 blocks, 1,000 per axis, server cap 10,000) are moved to the new
  ones once, when the first player joins (`Version.configVersion = 7`); a value you set yourself stays.
* **Large builds no longer lag the server.** A place, break, undo or redo of more blocks than `Memory.maxBlocksPerTick`
  (default 2048, shared between running builds) is applied over several ticks, still as one undo entry. A player has one
  large build at a time; the undo key stops it and keeps what was done.
* **Undo memory is bounded.** `Memory.maxUndoBlocks` (default 300,000 per player, undo and redo together): the oldest
  entries are dropped beyond it, the newest is always kept.
* **Preview cap.** Ghost blocks and animations stop at 4,096 blocks, the cluster outline at 16,384; larger builds show the
  outline of their bounding box (red when breaking). Very large volume shapes are bounded when generated.


* **Terrain Mound rewritten.** Smooth, natural hills; Hollow is a closed skin; never above the clicked height; the
  direction of Slope and Wall comes from the clicks, not from the camera.
* **Shapes.** Hollow Cone, Pyramid, Sphere and Circle no longer leak; Sphere and Dome are real ellipsoids; the cone tip
  is centred; Slope Floor ignores Line Thickness.
* **Security.** The server checks that the placed block matches the item and that it is held; operator-only blocks
  need operator rights; packets are size-bounded; a request rate limit (server config
  `Validation.maxRequestsPerSecond`, default 30); one pending survival break; the modifier list is sanitized; the reach
  check overflow is fixed.
* **Preview.** Recomputed only on change, about twice as cheap.

### Fixes

* Randomizer bag charged twice. Delayed builds could land in another dimension. Ice breaking. A new build now clears
  redo. Creative undo keeps chest and sign data.

## 6.0.0 — Renamed to Effortless Building Remastered, new textures and logo

Every jar of every Minecraft version and loader is now 6.0.0. Sophisticated Building is renamed to **Effortless
Building Remastered**; the mod id changes from `sophisticatedbuilding` to `effortlessbuildingremastered` and the jars
are now `effortlessbuildingremastered-<loader>-<minecraft>-6.0.0.jar`. Gameplay is unchanged. Worlds of 5.2.0 and
older load with their content: old ids are mapped to the new ones automatically. Install 6.0.0 on the client and the
server. Full notes are in `changelog/PATCH_NOTES_6.0.0.md`.

### Changes

* **Registry names.** Every name keeps its path; only the namespace changes. Items in the world, in containers, in
  player inventories and in backpacks are mapped to the new id (NeoForge registry aliases, Forge missing mappings plus
  aliases, Fabric a mixin on `MappedRegistry`).
* **Player data.** At login the persistent data keys `sophisticatedbuilding:<name>` (such as the balanced breaking
  cooldown) are renamed to the new id; the power level (and with it the reach) is migrated on every loader.
* **Config files.** The old `sophisticatedbuilding-<type>` config files are copied once to the new names, if no new
  file exists yet; the old files stay.
* **Keybinds.** The keybind ids (`key.sophisticatedbuilding.*`) are unchanged, so bindings are kept.
* **Textures and logo.** New item textures for the reach upgrades, Building Upgrades, compressed blocks and randomizer
  bags, and a new mod logo (Fabric `icon`, Forge/NeoForge `logoFile`).
* **Modpacks, addons, datapacks.** References to `sophisticatedbuilding:` must be changed to
  `effortlessbuildingremastered:`.

## 5.2.0 — Block-based balanced breaking, on by default

Every jar of every Minecraft version and loader is now 5.2.0 (all 17 `mc/*` branches, 48 jars). Balanced survival
breaking is reworked: in 5.1 every balanced operation started the same 15 s cooldown, whether it mined 2 blocks or
2000. The cooldown and the hunger now follow what was actually mined, the costs are gentler, and balanced breaking is
on by default. Breaking a single block, Creative players and placing are still never affected. Worlds of 5.1.x load
unchanged; the balanced breaking settings move to a new config section (below). Install 5.2.0 on the client and the
server. Full notes are in each branch's `changelog/PATCH_NOTES_5.2.0.md`.

Also new: Minecraft 26.3 (Fabric, NeoForge, Forge), branch `mc/26.3`.

### Changes

* **Cooldown by blocks and hardness.** Each mined block counts its hardness / 1.5 (stone 1, dirt about 0.33,
  deepslate 2, obsidian and harder 3, at least 0.1). The cooldown is 2 s (`cooldownBaseSeconds`) plus 43 ms
  (`cooldownMillisPerBlock`) per counted block, at most 90 s (`cooldownMaxSeconds`). With an iron pickaxe: 10 stone
  2.4 s, 64 stone 4.7 s, 2048 stone 87.5 s, 2048 deepslate 90 s. It stays real time (kept over relog, restart, death
  and respawn) and is checked when the request arrives.
* **Hunger weighted the same way.** `exhaustionPerBlock` (now 0.02) per stone block, scaled like the cooldown (softer
  blocks less, harder ones up to twice): 2048 stone with an iron pickaxe cost about 10 food points. The food check
  (`minFoodLevel` 7) is unchanged.
* **Better tools.** A tool takes 5 % off each block's cooldown and hunger per doubling of its mining speed (Efficiency
  included) above a stone pickaxe, at most 20 % (`maxToolReductionPercent`): iron about 3 %, diamond 5 %, netherite
  with Efficiency V about 15 %.
* **Building Upgrade.** With Sophisticated Backpacks each tier of the Building Upgrade takes 5 %
  (`upgradeReductionPercentPerTier`) off the cooldown, so tier 5 gives a 25 % shorter one.
* **Durability.** `durabilityMultiplier` is now 2 (was 5).
* **Escalation off.** The extra seconds for many operations in a row are off by default (`cooldownStepSeconds` 0); the
  window and free uses still apply when a server sets a step.
* **On by default, and who decides.** On a dedicated server only the server config's `enabled` (default true) counts.
  In singleplayer and on a LAN world you host, only the host's Balanced Breaking toggle in the Player Settings
  (client config `Gameplay.balancedBreakingEnabled`, default on) counts and the server config's `enabled` is ignored,
  so a singleplayer player can always switch it off. In 5.1 either one switched it on.

### Config

The server config section is now `BalancedBreaking2`, so every world picks up the new defaults; the old
`BalancedBreaking` section of 5.1 is no longer read (it causes no error; on Fabric the file is rewritten without it).
New entries: `cooldownMillisPerBlock`, `maxToolReductionPercent`, `upgradeReductionPercentPerTier`. The client toggle
is renamed from `Gameplay.balancedBreaking` to `Gameplay.balancedBreakingEnabled`, so it starts on again.

### Tests

New unit tests for the cost, hunger and tool rules and the config, and a Fabric GameTest that checks the cooldown
table above on every branch. On 1.16.x, which has no deepslate, the hard-block row uses end stone (hardness 3, the
same weight as deepslate).

## 5.1.3 — Less repeated work on 1.21.1, Fabric releases the old client world

Only the Minecraft 1.21.1 jars change (Fabric, NeoForge and Forge for 1.21.1, plus the Forge jar for 1.21); every
other Minecraft version stays on 5.1.2. The mod does less repeated work for the block preview, the material list and
the server's Building Upgrade check. What you see, what gets placed or broken and what the server sends stay the same
as in 5.1.2. No speed gain was measured. Nothing to migrate: worlds and configs of 5.1.2 load unchanged and no config
entries were added or changed. Nothing network-related changed, so 5.1.2 and 5.1.3 jars of 1.21.1 can be mixed between
client and server. Full notes are in `mc/1.21.1`'s `changelog/PATCH_NOTES_5.1.3.md`.

### Changes

* **Block preview outline.** The preview is still worked out again every tick. The outline around the previewed
  blocks is now built again only when the previewed positions changed; while they stay the same, the finished outline
  is reused. The list of previewed positions is also copied fewer times per tick.
* **Material list on the HUD.** The list of needed items is now counted at most once per tick (and once per click),
  instead of on every frame.
* **Building Upgrade check (server, with Sophisticated Backpacks).** The check every 10 ticks now looks through the
  player's backpacks once instead of twice to get the upgrade's tier and block limit. It runs as often as before and
  sends the same values at the same time.
* **Fabric: old client world released after leaving.** After you leave a world or server, the mod no longer keeps a
  reference to the client's copy of that world until you join the next one; it lets go of it on the next client tick.

## 5.1.2 — One version for every jar, Forge 1.19.4 data pack fix

Every jar of every Minecraft version and loader is now 5.1.2, so all files of the mod share one version number (before,
the jars were on 5.1.0, except 1.16.5 and 1.16.4 on 5.1.1). File names keep their loader and Minecraft version, only the
version part becomes `5.1.2`; nothing to migrate, worlds and configs of 5.1.0 load unchanged and no config entries were
added. For every branch except Forge 1.19.4 the only change is the version number. Nothing network-related changed, so
5.1.0 and 5.1.2 jars of the same branch can be mixed between client and server. Full per-branch notes are in the
branch's `changelog/PATCH_NOTES_5.1.2.md`.

### Fixes

* **Forge 1.19.4 flagged the built-in data pack as made for a newer Minecraft version.** The `pack.mcmeta` of this jar
  declared the format keys `forge:resource_pack_format` and `forge:data_pack_format`. Forge 45 (1.19.4) reads
  `forge:client_resources_pack_format` and `forge:server_data_pack_format` instead (since 1.19.3 the keys are built
  from the pack type name), so it ignored ours and judged the mod's built-in data pack by the vanilla `pack_format` 13.
  The data pack is for pack format 12, so Forge showed it as made for a newer Minecraft version ("too new") in the data
  pack screen and the pack list. The world still loaded and
  building worked; the pack was only shown as incompatible. `pack.mcmeta` now declares
  `forge:client_resources_pack_format` 13 and `forge:server_data_pack_format` 12, and the data pack is reported
  compatible. Only the Forge 1.19.4 jar was affected: Forge for older versions reads the old keys and 1.20 and newer
  use other keys.
* **1.16.5 and 1.16.4:** these jars carry the 5.1.1 fix (the server's power level limits reach the client again, no
  more error on join); details in the 5.1.1 section below.

## 5.1.1 — Server limits sync fix on 1.16.5 and 1.16.4

A hotfix for the 3 jars of Minecraft 1.16.5 and 1.16.4: Fabric (1.16.4 and 1.16.5), Forge 1.16.5 and Forge 1.16.4. Same
file names with `5.1.1` in place of `5.1.0`; nothing to migrate, worlds and configs of 5.1.0 load unchanged. The other
16 branches (every other Minecraft version, 1.16.3 to 26.2, all their jars) stay on 5.1.0 and are not affected. Full per-branch notes are in
the branch's `changelog/PATCH_NOTES_5.1.1.md`.

### Fixes

* **The server's power level limits were not sent to the client (1.16.5 and 1.16.4).** The packet that sends the
  server's limits (reach, blocks at once, blocks per axis, mirror radius of every level) to the client on join was
  never registered on the client of this branch, so it was dropped (Forge logged `Unknown payload
  sophisticatedbuilding:common_config_sync` on every join, Fabric a warning). The client kept using its own common
  config for reach and the build limits of previews and build modes, while the server enforced its own. On a server
  whose limits differ from the client's, the two disagreed: the server refused or cut what went over its limits, and the
  client did not offer what only the server's higher limits allowed. The packet is now registered like on every other
  branch. With identical limits (the defaults) nothing was visible.
* **Fabric and Forge:** all 3 jars are rebuilt because the shared `common` module changed.

## 5.1.0 — Balanced survival breaking, reach upgrades after respawn

A feature release for the jars of all 17 branches, Minecraft 1.16.3 to 26.2 (all their loaders, every jar). Same file
names with `5.1.0` in place of the previous version. The 8 branches 1.21.1 to 26.2 come from 5.0.2; the 9 branches
1.16.3 to 1.20.4 jump from 5.0.1 directly (5.0.2 was a NeoForge-only fix for 1.21.1 and newer and never applied to
them). Nothing to migrate: worlds and configs of 5.0.x load unchanged, new config entries are added with their
defaults. Client and server need 5.1.0 together (new network packet). Full per-branch notes are in each branch's
`changelog/PATCH_NOTES_5.1.0.md`.

### New: balanced survival breaking (optional, off by default)

With it off nothing changes. With it on, mass breaking costs a survival player more, so it is no longer a shortcut past
mining.

* **What it covers:** build-mode mass breaking in survival and the mining done by survival replace. Operations that
  mine a single block, creative players and placing are never affected.
* **Where it is switched on:** on a dedicated server only the server config decides (`BalancedBreaking.enabled`,
  forces it for all players). In singleplayer and on a LAN world you host, the player switches it on with the new
  **Balanced Breaking** toggle in the player settings (client config `Gameplay.balancedBreaking`); the server config
  counts there too.
* **Durability:** each block costs the tool `durabilityMultiplier` uses (default 5, range 1 - 20); Unbreaking applies
  like in vanilla; with `SurvivalBreaking.stopBeforeToolBreaks` a tool is only used while it has more uses left than
  that.
* **Hunger:** `exhaustionPerBlock` 0.075 per block instead of the normal 0.005; an operation is refused while the food
  level is below `minFoodLevel` (default 7, i.e. at 6 or lower).
* **Cooldown:** after each operation, base 15 s. The operations of the last 30 minutes of real time are counted: the
  first 10 keep 15 s, every further one adds 5 s, up to 120 s; old operations drop out of the window, so the cooldown
  goes back down by itself. Configurable with `cooldownBaseSeconds`, `cooldownWindowMinutes`, `cooldownFreeUses`,
  `cooldownStepSeconds` and `cooldownMaxSeconds`. Real time: it keeps running while the player is offline and survives
  relog, restart and death.
* **Feedback:** an action-bar message when an operation is refused (cooldown seconds left, or too hungry); a HUD line
  with the remaining cooldown below the break countdown.

### Fixes

* **Reach upgrades looked lost after dying.** After death and respawn the client forgot the power level until the next
  relog or dimension change (shorter reach and smaller limits); the server always kept it. The client now gets it
  again right after the respawn. Reach upgrades are permanent: once used they are saved with the player and kept
  through death, relog and restart.

## 5.0.2 — NeoForge crash fix on 8 branches

A hotfix for the jars of Minecraft 1.21.1, 1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11, 26.1.2 and 26.2 (all their
loaders: 26 jars, including both NeoForge jars of 26.1.2). Same file names with `5.0.2` in place of `5.0.1`; nothing to
migrate, worlds and configs of 5.0.1 load unchanged. The other branches (1.16.3 to 1.20.4, including NeoForge 1.20.4,
which has no such event) stay on 5.0.1 and are not affected. Full per-branch notes are in each branch's
`changelog/PATCH_NOTES_5.0.2.md`.

### Fixes

* **NeoForge: crash when another mod adds drops.** When the mod broke blocks for a player (survival breaking with a
  build mode, survival replace, undo that mines blocks back), it posted NeoForge's block drops event
  (`BlockDropsEvent`) with a read-only empty list. A mod that adds drops in that event crashed the server or
  singleplayer world with `java.lang.UnsupportedOperationException`; it was reported with the Boon enchantment of
  Apothic Enchanting (Apotheosis modpacks). The event now carries the real drops in a changeable list, and the player
  receives exactly the drops that remain after the other mods ran, delivered where the mod's drops always went
  (inventory or backpack). Mods and enchantments that change drops (extra drops, auto-smelt, telekinesis-like, drop
  removal) now also work on blocks the mod breaks; before, they never saw the real drops. If a mod cancels the event,
  the block still breaks but drops no items and no experience, the same as NeoForge's own block breaking.
* **Fabric and Forge:** no change in behaviour. These jars are rebuilt only because shared code changed.

## 5.0.1 — bug fixes on top of 5.0.0

A bug-fix release for all 48 jars of 5.0.0 (1.16.3 to 26.2, Fabric/NeoForge/Forge): nothing to migrate, worlds and
configs of 5.0.0 load unchanged. Same file names with `5.0.1` in place of `5.0.0`; full per-branch notes are in
each branch's `changelog/PATCH_NOTES_5.0.1.md`.

### Fixes

* **Server checks of build requests:** the server now checks what a client asks it to build against the player's
  power level (start within reach, extent within the blocks-per-axis limit, every block within the build mode's
  reach plus the player's modifiers, more blocks than may be placed at once cut to that limit). A modified client
  could build anywhere and any amount before.
* **Common config synced:** the server's power level limits (reach, blocks at once, blocks per axis, mirror radius)
  are sent to the client on join, so previews and the modifier screen use the server's limits instead of the
  client's own config file.
* **Array limit:** the Array modifier builds at most as many copies as the blocks-per-axis limit allows (before,
  too many copies were only shown in red in the modifier screen); stored array counts and mirror radii are capped
  to the limits too.
* **Offhand bag filter:** "filtered by offhand" with a Randomizer Bag in the offhand accepted every block (and air)
  as soon as the bag held any block; it now accepts only the bag's blocks.
* **Material cost list:** the HUD list counted a double slab, three candles or four sea pickles as one item; it now
  counts every item of a block, as the server charges, and so does the red missing-item marking.
* **"Activate Previous Build Mode"** now returns to the mode actually used before (also modes picked in the radial
  menu), and "Toggle Disabled / Previous Build Mode" returns to the mode that was active before Disable.
* **Translations:** the remaining hard-coded English (Reach Upgrade and Randomizer Bag tooltips, Omega bag screen,
  modifier screen, build hints, radial menu power level, selection size, server messages) is translation keys now.
  The power level hint no longer tells you to loot power items from dungeons (there are none): it names the Reach
  Upgrades 1, 2 and 3 and `/powerlevel`. Unused texts, models and textures of items that never existed are removed.
* **Fabric: player data kept in the world save.** The power level and the mod's per-player data (modifier settings,
  build state) were kept in memory by UUID on every Fabric branch: lost when the server restarted and carried over
  from one singleplayer world into the next. They are now saved with the player, like on NeoForge and Forge, and
  follow the player on respawn.
* **Fabric: claim and protection mods.** Blocks the mod breaks now fire Fabric API's player block break events on
  every Fabric branch, so a claim mod listening to them can refuse a break.

### Per-branch differences

* **Common Protection API (optional, Fabric only):** on Fabric 1.18 and newer, placements and breaks also ask an
  installed mod that provides the Common Protection API before going through, so a claim mod that registers a
  provider can refuse a placement too (refused placements are not charged). The API needs Java 17, so on the
  1.16.3, 1.16.4/1.16.5 (Java 8) and 1.17.1 (Java 16) branches only the Fabric API break event applies; placements
  are not checked against claims on Fabric there (NeoForge and Forge already cover placements through their own
  place event).

## 5.0.0 — every Minecraft version from 1.16.3 to 26.2

Sophisticated Building now runs on every Minecraft version that has a Sophisticated Backpacks release, from
1.16.3 to 26.2, on Fabric, NeoForge and Forge wherever that loader exists for the version: 48 jars. Pick the jar
for your Minecraft version and loader (the file name says both, e.g. `sophisticatedbuilding-neoforge-1.21.1-5.0.0.jar`).
All building features of 4.2.1 are there on every version, plus a real Player Settings screen and a long list of
fixes. Sophisticated Backpacks stays optional: where it is installed and exists for your loader and version, the
Building Upgrade feeds your builds from your backpacks.

### Supported versions and loaders

| Minecraft | Fabric | NeoForge | Forge | Sophisticated Backpacks integration |
|---|---|---|---|---|
| 26.2 | yes | yes | yes | NeoForge |
| 26.1.2 | yes (one jar for 26.1-26.1.2) | yes | yes (one jar for 26.1-26.1.2) | NeoForge |
| 26.1, 26.1.1 | yes (the 26.1-26.1.2 jar) | yes (own jar, for the NeoForge beta builds) | yes (the 26.1-26.1.2 jar) | NeoForge |
| 1.21.11, 1.21.10, 1.21.8, 1.21.5, 1.21.4 | yes | yes | yes | NeoForge |
| 1.21.1 | yes (one jar for 1.21-1.21.1) | yes (one jar for 1.21-1.21.1) | yes | Fabric and NeoForge |
| 1.21 | yes (the 1.21-1.21.1 jar) | yes (the 1.21-1.21.1 jar) | yes (own jar) | NeoForge |
| 1.20.4 | yes | yes | yes | Fabric and NeoForge |
| 1.20.1 | yes | the Forge jar | yes | Fabric, Forge and NeoForge |
| 1.19.4 | yes | - | yes | Fabric |
| 1.19.2 | yes (one jar for 1.19-1.19.2) | - | yes | Fabric and Forge |
| 1.19, 1.19.1 | yes (the 1.19-1.19.2 jar) | - | yes (one jar for 1.19-1.19.1) | Forge |
| 1.18.2 | yes | - | yes | Forge |
| 1.18.1, 1.18 | yes (one jar for both) | - | yes (one jar each) | Forge |
| 1.17.1 | yes | - | yes | Forge |
| 1.16.5, 1.16.4 | yes (one jar for both) | - | yes (one jar each) | Forge |
| 1.16.3 | yes | - | yes | Forge |

Where Sophisticated Backpacks has no build for a loader and version (for example Fabric 1.21.4 or any Forge
version from 1.20.4 on), the mod works as usual without it; the Building Upgrade items are then placeholders
without recipes. The "Fabric" integration uses the unofficial Fabric port of Sophisticated Backpacks; worn
backpacks are found in Curios slots (Forge, NeoForge) and Trinkets slots (Fabric) as well.

### New

* **Player Settings screen.** It was an unfinished screen with controls that did nothing; it is now an editor of
  your client settings:
  * Visuals: block previews on/off, previews only while building, mini block preview, max block previews, appear
    and break animation length, preview scale.
  * Performance: preview distance, update throttling, max mini previews.

  Switches are ON/OFF buttons, numbers are sliders over the allowed range (whole-number settings move in whole
  steps; the two block limits use a curve so the common values of a few thousand are easy to hit). Every setting
  has a tooltip; changes apply at once, *Reset to Defaults* restores them, *Done* (or Escape) saves them to your
  client config file (`config/sophisticatedbuilding-client.json` on Fabric, `config/sophisticatedbuilding-client.toml`
  on NeoForge and Forge).
* **A way to open it:** a new button in the radial menu (above Modifier Settings) and a new key,
  *Open Player Settings* (unbound by default; set it in Controls, category Sophisticated Building).
* **Terrain Mound options have icons.** The Natural Variation and Terrain Shape buttons of the Terrain Mound mode
  were blank; they now have icons, and the active variation and shape are highlighted like every other option.
* **Randomizer bag windows show the bag's own name,** so a bag renamed in an anvil shows its new name.
* **Forge** is supported on every version (before 5.0.0 the mod was NeoForge and Fabric only), and so are all the
  Minecraft versions in the table above (before: 1.21.1 only).

### Fixes

* **Survival, undo of a merge:** undoing a merge (one more snow layer, a slab made double, one more candle, sea
  pickle, turtle egg or pink petal) now takes that one item off the block again and gives it back; redo charges it
  again. Before, undoing a snow-layer merge lost the layer, and the other merges could not be undone at all (with
  survival replace on they were mined instead, and turtle eggs mined that way dropped nothing).
* **Survival, failed placements:** a block the server does not place is no longer charged: a placement a
  protection mod refuses (a cancelled place event on NeoForge and Forge), water plants in the Nether, or a block
  that is already there. Water plants refused in the Nether are no longer dropped as items either.
* **Survival, multi-item blocks:** a build now charges every item of the block it places, like undo and redo
  already did (three candles cost three, a double slab two). Before, such a block cost one item, which could
  duplicate items when the block the preview merged with was gone by the time the build arrived.
* **Undo stack:** undoing a build whose blocks were already removed (e.g. mined by another player) no longer fails
  every time and blocks all older undos; blocks that are already back in their old state count as undone.
* **Disable mode + Quick Replace:** the block that a single click replaces now shows its preview and outline, as in
  the other modes (plain Disable mode still places like vanilla, without a preview).
* **Fabric:** holding exactly the blocks a build needs (e.g. one stone with the rest in a backpack) no longer loses
  the held block on the client when a build-mode click replaces the vanilla placement; the server now resends the
  slot, as on NeoForge and Forge.
* **Mini Block Preview toggle is saved:** the radial menu's toggle now changes the `showMiniBlockPreview` client
  setting (before, the toggle was forgotten on restart and a value changed in the config file was only read at
  start-up).
* **Radial menu at small window sizes:** the side buttons stay inside the window at every window size and GUI scale
  (on small windows the Terrain Shape and tile-entity protection buttons were partly off screen); the power level
  summary no longer pops up on top of a button's tooltip.
* **Randomizer bag titles** no longer run past the edge of the bag window: a long title is drawn smaller, and a very
  long one (e.g. a renamed bag) is cut with "..." and shown in full when you point at it.
* **Modifier settings:** very long numbers (e.g. coordinates far from spawn) are drawn smaller instead of past the
  edges of their field.
* **Omega Randomizer Bag screen** no longer allocates a new native buffer for every weight badge on every frame.
* **Sophisticated Backpacks scan:** when the installed Sophisticated Backpacks build cannot be linked, the warning
  now names the cause instead of only saying that the scan is disabled.

Found and fixed while bringing the mod to the other versions, before any of those jars was published:

* NeoForge 1.20.4: in singleplayer, multi-block builds placed nothing.
* Fabric 1.19.2 and 1.19.4: the client crashed at start without Sophisticated Backpacks installed
  (`IllegalAccessError`).
* Forge: the mod's data pack was listed as incompatible on several versions (its `pack.mcmeta` now declares the
  pack formats of each Minecraft version).
* Forge 26.1 and 26.1.1: `AbstractMethodError` at the first rendered frame; the 26.1.2 Forge jar now runs on all
  three.

### Compatibility notes

* **Sophisticated Backpacks versions:** each jar accepts the Sophisticated Backpacks/Core builds it was tested with
  and newer ones of the same Minecraft version (per-jar minimums below). An older build stops the game at loading
  with a message naming the version.
* **NeoForge 26.1 and 26.1.1:** NeoForge only ever published beta builds for these versions; the
  `neoforge-26.1` jar needs NeoForge 26.1.0.19-beta or newer (tested on 26.1.0.19-beta and 26.1.1.15-beta). With
  Sophisticated Backpacks use Backpacks 26.1-3.25.48 and **Core 26.1-1.4.26**: Backpacks 3.25.49 to 3.25.51 need a
  Core 1.4.28 that was never released, and Core 1.4.27 needs NeoForge 26.1.2 (it crashes the server on the beta
  builds when a backpack is opened, with or without this mod). The jar refuses Core 1.4.27 at loading with a clear
  message instead.
* **Minecraft 1.16.3 (Forge):** the Sophisticated Backpacks build for 1.16.3 (1.16.4-1.0.0.94) has no Tool Swapper,
  so mass breaking never takes tools from backpacks, and no upgrade slot checks (a backpack can hold more than one
  Building Upgrade; it counts once, with its highest enabled tier).
* **Minecraft 1.16.x to 1.18.x (Forge):** Sophisticated Backpacks has no upgrade count limits there; the Building
  Upgrade itself allows one per backpack (on 1.18.x the installed one has to be taken out to change the tier).
* **Minecraft 1.19.4 (Fabric):** the Sophisticated Backpacks Fabric port's 1.19.4 files are beta builds (tested with
  Backpacks 3.19.5 build 105 and Core 0.5.109); one Building Upgrade per backpack.
* **Minecraft 1.21 (Fabric):** the Sophisticated Backpacks Fabric port has no 1.21 build; the integration works on
  1.21.1.
* **Minecraft 1.20.1 on NeoForge:** use the Forge jar (NeoForge 1.20.1 loads Forge mods; tested on
  NeoForge 1.20.1-47.1.106).
* **Forge 1.16.3 and 1.16.4 servers:** Forge 34 and 35 do not start at all on Java 8u321 or newer (their
  modlauncher fails with `NoSuchMethodError: sun.security.util.ManifestEntryVerifier.<init>`, with or without this
  mod); a dedicated server needs an older Java 8 (the Minecraft launcher's own Java 8 is fine). Forge 1.16.5 is not
  affected.
* **Recipes on 1.16.x:** there is no deepslate or amethyst, so Compressed Cobbled Deepslate is made from blackstone
  and the Diamond and Omega Randomizer Bags use prismarine crystals.
* **Config screens:** Forge (every version) and NeoForge 1.20.4 have no in-game config screen for the mod's config
  files; the Player Settings screen covers the client settings everywhere.
* **Where previews are drawn:** on Forge 1.21.4 to 26.1.2 the block previews and outlines are drawn after the rest
  of the world (after particles and weather); on Fabric 1.21.10 to 26.1.2 at the end of the main world pass (before
  particles and weather); on 26.2 by the game itself together with the world's other translucent objects (tinted
  behind water or stained glass). They look the same otherwise.
* **Key category:** since Minecraft 1.21.9 the mod's key category is `key.category.sophisticatedbuilding.main`
  (was `key.sophisticatedbuilding.category`); custom language packs need the new key. Key bindings are kept.
* **Fabric 1.21.1:** Fabric API 0.108.0 or newer is required (older builds crashed the client at start).
* **Known issue (Forge):** loading an existing singleplayer world directly with `--quickPlaySingleplayer` can crash
  with "Can not retrieve LootModifierManager until resources have loaded once"; this is a Forge bug that also
  happens with Forge's example mod alone.
* **Known issue (Fabric):** the unofficial Sophisticated Backpacks Fabric port logs a harmless
  `No data fixer registered for` error at start-up.

### Technical details

**Jars.** File names now include the Minecraft version: `sophisticatedbuilding-<loader>-<minecraft>-5.0.0.jar`
(before: `sophisticatedbuilding-<loader>-<version>.jar`). A folder `<loader>-<mc>` on a branch builds a second jar of
one loader for another Minecraft version (`forge-1.21`, `forge-1.19`, `forge-1.18`, `forge-1.16.4`,
`neoforge-26.1`). Every declared minimum (loader, Fabric API, Sophisticated Backpacks/Core) is the version the jar
was run with, not a wildcard:

| Jar | Minecraft | Loader | Requires | Java | Sophisticated Backpacks |
|---|---|---|---|---|---|
| `sophisticatedbuilding-fabric-26.2-5.0.0.jar` | 26.2 | Fabric | Fabric Loader 0.19.5, Fabric API 0.161.0 | Java 25 | - |
| `sophisticatedbuilding-forge-26.2-5.0.0.jar` | 26.2 | Forge | Forge 65.1.3 | Java 25 | - |
| `sophisticatedbuilding-neoforge-26.2-5.0.0.jar` | 26.2 | NeoForge | NeoForge 26.2.0.88 | Java 25 | yes (Backpacks [3.26.2,), Core [1.5.0,)) |
| `sophisticatedbuilding-neoforge-26.1.2-5.0.0.jar` | 26.1.2 | NeoForge | NeoForge 26.1.2.109 | Java 25 | yes (Backpacks [3.26.2,), Core [1.5.0,)) |
| `sophisticatedbuilding-fabric-26.1.2-5.0.0.jar` | 26.1, 26.1.1, 26.1.2 | Fabric | Fabric Loader 0.19.5, Fabric API 0.155.3 | Java 25 | - |
| `sophisticatedbuilding-forge-26.1.2-5.0.0.jar` | 26.1, 26.1.1, 26.1.2 | Forge | Forge 62.0.9 | Java 25 | - |
| `sophisticatedbuilding-neoforge-26.1-5.0.0.jar` | 26.1, 26.1.1 | NeoForge | NeoForge 26.1.0.19-beta | Java 25 | yes (Backpacks [3.25.48,), Core [1.4.26,1.4.27)) |
| `sophisticatedbuilding-fabric-1.21.11-5.0.0.jar` | 1.21.11 | Fabric | Fabric Loader 0.19.5, Fabric API 0.141.6 | Java 21 | - |
| `sophisticatedbuilding-forge-1.21.11-5.0.0.jar` | 1.21.11 | Forge | Forge 61.2.1 | Java 21 | - |
| `sophisticatedbuilding-neoforge-1.21.11-5.0.0.jar` | 1.21.11 | NeoForge | NeoForge 21.11.45 | Java 21 | yes (Backpacks [3.26.2,), Core [1.5.0,)) |
| `sophisticatedbuilding-fabric-1.21.10-5.0.0.jar` | 1.21.10 | Fabric | Fabric Loader 0.19.5, Fabric API 0.138.4 | Java 21 | - |
| `sophisticatedbuilding-forge-1.21.10-5.0.0.jar` | 1.21.10 | Forge | Forge 60.1.15 | Java 21 | - |
| `sophisticatedbuilding-neoforge-1.21.10-5.0.0.jar` | 1.21.10 | NeoForge | NeoForge 21.10.64 | Java 21 | yes (Backpacks [3.26.2,), Core [1.5.0,)) |
| `sophisticatedbuilding-fabric-1.21.8-5.0.0.jar` | 1.21.8 | Fabric | Fabric Loader 0.19.5, Fabric API 0.136.1 | Java 21 | - |
| `sophisticatedbuilding-forge-1.21.8-5.0.0.jar` | 1.21.8 | Forge | Forge 58.1.22 | Java 21 | - |
| `sophisticatedbuilding-neoforge-1.21.8-5.0.0.jar` | 1.21.8 | NeoForge | NeoForge 21.8.54 | Java 21 | yes (Backpacks [3.26.2,), Core [1.5.0,)) |
| `sophisticatedbuilding-fabric-1.21.5-5.0.0.jar` | 1.21.5 | Fabric | Fabric Loader 0.19.5, Fabric API 0.128.2 | Java 21 | - |
| `sophisticatedbuilding-forge-1.21.5-5.0.0.jar` | 1.21.5 | Forge | Forge 55.0.24 | Java 21 | - |
| `sophisticatedbuilding-neoforge-1.21.5-5.0.0.jar` | 1.21.5 | NeoForge | NeoForge 21.5.98 | Java 21 | yes (Backpacks [3.27.2,), Core [1.5.0,)) |
| `sophisticatedbuilding-fabric-1.21.4-5.0.0.jar` | 1.21.4 | Fabric | Fabric Loader 0.19.5, Fabric API 0.119.4 | Java 21 | - |
| `sophisticatedbuilding-forge-1.21.4-5.0.0.jar` | 1.21.4 | Forge | Forge 54.1.5 | Java 21 | - |
| `sophisticatedbuilding-neoforge-1.21.4-5.0.0.jar` | 1.21.4 | NeoForge | NeoForge 21.4.157 | Java 21 | yes (Backpacks [3.27.2,), Core [1.5.0,)) |
| `sophisticatedbuilding-forge-1.21.1-5.0.0.jar` | 1.21.1 | Forge | Forge 52.1.2 | Java 21 | - |
| `sophisticatedbuilding-fabric-1.21.1-5.0.0.jar` | 1.21, 1.21.1 | Fabric | Fabric Loader 0.18.6, Fabric API 0.108.0 | Java 21 | yes (unofficial Fabric port) |
| `sophisticatedbuilding-forge-1.21-5.0.0.jar` | 1.21 | Forge | Forge 51.0.33 | Java 21 | - |
| `sophisticatedbuilding-neoforge-1.21.1-5.0.0.jar` | 1.21, 1.21.1 | NeoForge | NeoForge 21.0.167 | Java 21 | yes (Backpacks [3.20.26,), Core [0.7.13,)) |
| `sophisticatedbuilding-fabric-1.20.4-5.0.0.jar` | 1.20.4 | Fabric | Fabric Loader 0.19.5, Fabric API 0.97.3 | Java 17 | yes (unofficial Fabric port) |
| `sophisticatedbuilding-forge-1.20.4-5.0.0.jar` | 1.20.4 | Forge | Forge 49.2.9 | Java 17 | - |
| `sophisticatedbuilding-neoforge-1.20.4-5.0.0.jar` | 1.20.4 | NeoForge | NeoForge 20.4.251 | Java 17 | yes (Backpacks [3.20.6,), Core [0.6.21,)) |
| `sophisticatedbuilding-fabric-1.20.1-5.0.0.jar` | 1.20.1 | Fabric | Fabric Loader 0.19.5, Fabric API 0.92.12 | Java 17 | yes (unofficial Fabric port) |
| `sophisticatedbuilding-forge-1.20.1-5.0.0.jar` | 1.20.1 | Forge + NeoForge | Forge 47.1.3 | Java 17 | yes (Backpacks [3.26.3,), Core [1.5.1,)) |
| `sophisticatedbuilding-fabric-1.19.4-5.0.0.jar` | 1.19.4 | Fabric | Fabric Loader 0.19.5, Fabric API 0.87.2 | Java 17 | yes (unofficial Fabric port) |
| `sophisticatedbuilding-forge-1.19.4-5.0.0.jar` | 1.19.4 | Forge | Forge 45.4.5 | Java 17 | - |
| `sophisticatedbuilding-forge-1.19.2-5.0.0.jar` | 1.19.2 | Forge | Forge 43.5.2 | Java 17 | yes (Backpacks [1.19.2-3.20.2.1035,), Core [1.19.2-0.6.4.730,)) |
| `sophisticatedbuilding-fabric-1.19.2-5.0.0.jar` | 1.19, 1.19.1, 1.19.2 | Fabric | Fabric Loader 0.19.5, Fabric API 0.58.0 | Java 17 | yes (unofficial Fabric port) |
| `sophisticatedbuilding-forge-1.19-5.0.0.jar` | 1.19, 1.19.1 | Forge | Forge 41.1.0 | Java 17 | yes (Backpacks [1.19-3.18.9.661,1.19.2), Core [1.19-0.4.10.87,1.19.2)) |
| `sophisticatedbuilding-fabric-1.18.2-5.0.0.jar` | 1.18.2 | Fabric | Fabric Loader 0.19.5, Fabric API 0.77.0 | Java 17 | - |
| `sophisticatedbuilding-forge-1.18.2-5.0.0.jar` | 1.18.2 | Forge | Forge 40.3.12 | Java 17 | yes (Backpacks [1.18.2-3.20.3,), Core [1.18.2-0.6.4,)) |
| `sophisticatedbuilding-forge-1.18.1-5.0.0.jar` | 1.18.1 | Forge | Forge 39.1.2 | Java 17 | yes (Backpacks [1.18.1-3.15.15,), Core [1.18.1-3.15.15,)) |
| `sophisticatedbuilding-fabric-1.18.1-5.0.0.jar` | 1.18, 1.18.1 | Fabric | Fabric Loader 0.19.5, Fabric API 0.44.0 | Java 17 | - |
| `sophisticatedbuilding-forge-1.18-5.0.0.jar` | 1.18 | Forge | Forge 38.0.17 | Java 17 | yes (Backpacks [1.18-3.12.1,)) |
| `sophisticatedbuilding-fabric-1.17.1-5.0.0.jar` | 1.17.1 | Fabric | Fabric Loader 0.19.5, Fabric API 0.46.1 | Java 16 | - |
| `sophisticatedbuilding-forge-1.17.1-5.0.0.jar` | 1.17.1 | Forge | Forge 37.1.1 | Java 16 | yes (Backpacks [1.17.1-3.12.3,)) |
| `sophisticatedbuilding-forge-1.16.5-5.0.0.jar` | 1.16.5 | Forge | Forge 36.2.42 | Java 8 | yes (Backpacks [1.16.5-3.15.20,)) |
| `sophisticatedbuilding-fabric-1.16.5-5.0.0.jar` | 1.16.4, 1.16.5 | Fabric | Fabric Loader 0.19.5, Fabric API 0.42.0 | Java 8 | - |
| `sophisticatedbuilding-forge-1.16.4-5.0.0.jar` | 1.16.4 | Forge | Forge 35.1.37 | Java 8 | yes (Backpacks [1.16.4-3.0.0.289,1.16.5)) |
| `sophisticatedbuilding-fabric-1.16.3-5.0.0.jar` | 1.16.3 | Fabric | Fabric Loader 0.19.5, Fabric API 0.25.0 | Java 8 | - |
| `sophisticatedbuilding-forge-1.16.3-5.0.0.jar` | 1.16.3 | Forge | Forge 34.1.42 | Java 8 | yes (Backpacks [1.16.4-1.0.0.94,)) |

**Code structure.** Loader-neutral code and assets are compiled once from a shared `common/` source tree into every
loader's jar (jars are about 0.9 MB instead of about 3 MB). The mod no longer bundles Flywheel/Ponder: the rendering
helpers for ghost block previews and outlines are included directly (Catnip, MIT, attribution in the jar); there is
no dependency on Flywheel, Ponder, Catnip or Create any more. `main` is the hub (docs, this changelog, the
upstream-jar manifest, scripts, `templates/branch/`); game code lives on the `mc/<version>` branches, each with one
standalone Gradle build per loader folder (`docs/ARCHITECTURE.md`, `docs/PORTING.md`). Where a Minecraft version
lacks an API or content, the branch uses the closest equivalent and its patch notes say so (item data in NBT before
1.20.5, vanilla tool classes instead of tool item tags on 1.19, the 1.21.6 GUI render states, the 1.21.9 input
events, 26.1's unobfuscated render-state GUI, 26.2's submitted world geometry).

**Changes on Minecraft 1.21.1 compared with 4.2.1** (the only version 4.2.1 shipped for):

* Fabric: the four decompress recipes use the ids `decompress_compressed_*` (a recipe book unlock of the old ids is
  reset; the recipes craft the same).
* NeoForge: the Building Upgrade state and the backpack tool list are re-sent to the client every 10 ticks, not
  only while holding a building block or a Building Upgrade backpack. The Omega bag and randomizer bag menus close
  as soon as the bag leaves both hands, as on Fabric.
* Backpack count packets ignore unknown items instead of failing, on both loaders.
* Fabric: Minecraft 1.21 or 1.21.1 (4.2.1 declared 1.21.1 and every later 1.21.x, never tested there); Fabric API
  0.108.0 or newer; Fabric Loader 0.18.6 or newer.
* NeoForge: Minecraft 1.21 or 1.21.1, NeoForge 21.0.167 or newer; Sophisticated Backpacks 3.20.26 / Core 0.7.13 or
  newer (the last 1.21 builds) are accepted.

**Server rules (all versions).** `ServerBlockPlacer` charges the item count of every placed state
(`ReplaceRules.restoreCost`: a merge costs one item, three candles onto air three), and only for blocks really set
(`BlockHelper.placeSchematicBlock` reports it; the loader's place event can refuse it). Undo of a merge
(`ReplaceRules.Action.UNMERGE`) puts the old state back without mining and gives the merged item back; undo/redo of
a block already in the target state counts as done. Merge kinds exist where Minecraft has them (candles from 1.17,
pink petals from 1.20).

**Client config API.** Config values can be set and saved from code on every loader (`ConfigValue#set`,
`IConfigHelper#save`: Fabric's own JSON backend, NeoForge `ModConfigSpec`, Forge `ForgeConfigSpec`); the Player
Settings screen and the radial menu's Mini Block Preview toggle use it.

**Fixes found while porting (details).** NeoForge 20.2-20.4 passes payload objects through the in-memory
connection without encoding them, so the server received the client's live block set, which the client cleared on
its next tick; the mod now sends a decoded copy. The Fabric 1.19.2/1.19.4 crash without Sophisticated Backpacks
came from access wideners that only the Sophisticated Backpacks dev environment applied (`RenderType.create`,
`Screen#font`); the jars now open them themselves or use accessors. Forge 64 added a `PassDefinition#extracts`
overload that Forge 62/63 do not have; the mod overrides the two-argument method, which works on Forge 62 to 64.

**Build, CI and testing.**

* Every branch has the same CI workflow (GitHub Actions: build, unit tests, Fabric GameTests, headless smoke
  server), `build-all.ps1` (always `--no-daemon`) and `release.ps1`, synced from `templates/branch/`.
* Tests on every branch and loader: unit tests (Fabric 104, NeoForge/Forge 90), 24 Fabric GameTests (server rules:
  storage data, survival replace, merges, merge undo refunds, charging, undo stack, skipFirst, world border,
  adventure mode) and an in-game smoke harness (`runSmokeServer`, `runSmokeClient`): building, undo/redo, survival
  rules, the mod's screens (randomizer bags, Player Settings, modifier widgets, radial menu icons and layout) and,
  where Sophisticated Backpacks exists, `sb.*` checks with real backpacks (supply from the Building Upgrade, disabled
  upgrade, tier cap, HUD count sync, Tool Swapper, worn backpack, upgrade settings tab). Dev-only; never in the
  release jars. The smoke client never touches the OS mouse cursor or takes the focus.
* `scripts/test-all-versions.ps1` runs build, unit tests, GameTests, servers and the smoke harness for every branch
  and loader, several instances in parallel (per-version locks, one shared game window lock); `docs/TESTING.md`.
* Release tooling on `main`: `scripts/bump-version.ps1` (mod version on every branch, release jars rebuilt) and
  `scripts/curseforge-upload.ps1` (CurseForge upload plan from each jar's own metadata; `docs/RELEASING.md`).
* ModDevGradle Legacy builds (Forge 1.17.1-1.20.1) always recompile Minecraft, also on CI (otherwise unit tests
  failed on CI only with a signature error for Forge's signed classes).

## 4.2.1

* Undo/redo now costs and restores the real number of items a block is made of (double slabs,
  stacked candles/sea pickles/turtle eggs/snow layers/pink petals) instead of always charging one
  item, which previously let undo duplicate items.
* Failed undo/redo entries stay on the stack instead of being dropped, and are retried on the next
  undo/redo.
* Same-block merges (slab → double slab, stacking candles/etc.) are limited to blocks that are
  actually meant to stack that way; blocks with other state (crop growth, composter fill,
  respawn-anchor charge, ...) can no longer be advanced for free by building over them.
* Disable mode no longer double-processes a normal vanilla click; mirror/array copies and Quick
  Replace still go through the mod as before.
* Build-mode placing/breaking (including mirror/array copies) now respects spawn protection, the
  world border, and adventure-mode rules in every game mode.
* NeoForge: the Building Upgrade now caps supply per build at its tier's block count (matching
  Fabric) and keeps the last block in hand instead of consuming it while the backpack still has
  more; the tooltip explaining the cap is back.
* Fabric: a broken config file (out-of-range value, wrong type, unknown key) is now corrected
  automatically, with the original kept as a `.bak` file, instead of re-warning on every startup.
* Randomizer bag builds no longer strip the name/custom data from the remaining stack in your
  inventory.

## 4.2.0

* **Survival replace** (off by default, `SurvivalReplace.enabled`): the radial-menu replace modes
  and Quick Replace now work in Survival, using the same survival-breaking rules as mass breaking
  (best available tool, durability, drops, hunger, protected/unbreakable-block skipping, mining
  delay). Undo/redo of a survival replace never creates blocks or items for free.
* **Real, file-backed config on Fabric** (`config/sophisticatedbuilding-{common,server,client}.json`),
  matching the NeoForge config's option names/ranges; missing keys are backfilled, out-of-range
  values clamped, and a broken file is left untouched with defaults used instead.
* Storage blocks (shulker boxes, Supplementaries sacks, ...) placed via a build mode now keep their
  contents and custom name instead of being placed empty (fix for #4).
* Build-mode placement preview is hardened against other mods' `getStateForPlacement` throwing for
  reasons other than a null player: that one block is skipped in the preview instead of crashing.
* Building Upgrade clarified (only an *enabled Building Upgrade* feeds a build, not Refill) and
  follow-up fixes: a Fabric bug where the last block of a held item could get stuck un-placeable;
  a NeoForge bug double-counting backpacks worn in Curios slots; a misleading NeoForge tooltip
  promising a per-use cap it doesn't enforce.
* The survival server now refuses to silently overwrite a non-replaceable block without mining it
  first. Undoing a survival break no longer throws and correctly refunds the block's item.

## 4.1.1 (hotfix)

Fixed a NeoForge server crash on login (`NoSuchMethodError` in
`PlayerInventoryProvider.runOnBackpacks`) when running against Sophisticated Backpacks 3.26.0+,
which changed that method's return type from `void` to `boolean` — a binary-incompatible change.
The mod now calls it through a reflection/`MethodHandle` shim (`BackpackScanCompat`) that works
against both old and new signatures, and every Sophisticated Backpacks/Core call site now catches
`LinkageError` in addition to `Exception`, so a future upstream break degrades to "no Building
Upgrade found" instead of crashing the server. Also removed a noisy harmless NeoForge startup
warning about a missing mixin refmap, and stale loot-modifier data for items that don't exist in
this fork. See `docs/history/PATCH_NOTES_4.1.1.md` and `docs/history/ANALYSIS_AND_INSTRUCTIONS/10_UPSTREAM_API_BREAK_4.1.1.md`
for the full root-cause record.

## 4.1.0

* **Survival mass breaking** (Fabric + NeoForge): bulk breaking now works in Survival, not just
  Creative, using vanilla-matching rules — a suitable tool (main hand, hotbar, inventory, offhand,
  or an enabled Tool Swapper/Advanced Tool Swapper backpack upgrade), vanilla durability/drops/
  hunger cost, correct-tool-for-drops enforcement, tools never broken by the mod, unbreakable
  blocks always skipped, hardness-0 blocks broken free-handed, and a scaling mining delay with an
  on-screen countdown/HUD. Switch to Disable mode for plain vanilla mining/placing.
* Disable mode now re-syncs to the server on every world join, fixing it getting stuck blocking
  vanilla placing/breaking after a rejoin.
* **The Building Upgrade actually works now**: worn backpacks (Trinkets/Accessories/Curios) are
  found via `PlayerInventoryProvider.runOnBackpacks`; the server is now authoritative for upgrade
  state and backpack counts via a new `BuildingUpgradeStatePacket` instead of the client
  inspecting backpack inventories directly; `BuildingUpgradeWrapper` now extends Sophisticated
  Core's `UpgradeWrapperBase` so enabling/disabling the upgrade is reliable (migration note: a
  previously-disabled Building Upgrade comes back enabled after this update).
* Radial build menu: a rebound menu key now works (no more hard-coded Left Alt fallback), and
  opening the menu no longer discards an in-progress multi-click build.
* Line Thickness (1/3/5 blocks) for Line/Diagonal Line, and Diagonal Wall Hollow/Filled, are now
  implemented (previously advertised with UI/icons but no effect).
* Fabric now compiles against the correct CurseMaven coordinates for all three Sophisticated
  1.21.1 ports, fixing a dev-runtime `NoClassDefFoundError` for porting_lib classes.
* New server config keys under `ServerConfig.survivalBreaking` (`enabled`, `stopBeforeToolBreaks`,
  `maxDelayTicks`, `exhaustionPerBlock`); NeoForge only — Fabric config loading wasn't implemented
  yet at this version, so these were in-memory defaults there.

## 4.0.0

* Fixed a `BlockPlaceContext.getPlayer()` null crash during client-side placement preview (some
  mods, e.g. Create Simulated's redstone magnet, assume a non-null player in
  `getStateForPlacement`); `MyPlaceContext` now carries the real player through.
* Fixed the radial build menu (Alt key) treating the cursor as stuck at the screen center after
  opening; it now seeds from the first frame's mouse position and accumulates movement deltas.
