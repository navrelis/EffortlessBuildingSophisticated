![Effortless Building Expanded](https://media.forgecdn.net/attachments/description/1414718/description_507b21fe-da8e-413a-a403-c92a6c2e8b1e.png)

[![Discord](https://media.forgecdn.net/attachments/description/1414718/description_4081a245-0df1-4077-bbdd-3400db069c57.png)](https://discord.gg/VtxfC6mAq9) [![Wiki Page](https://media.forgecdn.net/attachments/description/1414718/description_cf24d1e5-e80b-4505-9143-a22c2886f179.png)](https://effortlessbuilding-expanded.pages.dev/)

[![BisectHosting Game Server](https://media.forgecdn.net/attachments/2340/970/spec_nytheria_promobanner-png.png)](https://www.bisecthosting.com/OBCR)

![Effortless Building Expanded 7.0.0 for Fabric, NeoForge and Forge, Minecraft 1.16.3 to 26.4.1](https://media.forgecdn.net/attachments/2344/42/01-hero-png.png)

![Why Expanded is better: measured against the original Effortless Building](IMAGE: out/13-why-expanded.png)

**A building QoL mod that makes building faster and easier: 20 build modes, mirror, array and radial copies, undo/redo, survival mass breaking and Sophisticated Backpacks support.**

Based on [Effortless Building](https://www.curseforge.com/minecraft/mc-mods/effortless-building) by Requios. Formerly Effortless Building Remastered and Sophisticated Building; mod id is now `effortlessbuildingexpanded` (from `effortlessbuildingremastered` and `sophisticatedbuilding`); worlds, items, player data and configs carry over automatically.

**For pack makers and addon authors:** the mod id changed to `effortlessbuildingexpanded`. Update recipes, tags, loot tables, datapacks, quests, KubeJS scripts and commands that use `effortlessbuildingremastered:` (or the older `sophisticatedbuilding:`).

Pick a build mode, click two or three points, check the live preview, and a whole line, wall, floor, cube, circle, sphere, dome, torus, pyramid, cone, arch, staircase or natural-looking hill is placed at once. Mirror, radial-mirror and array your builds, swap blocks with replace modes, and undo anything with Ctrl+Z.

**Full wiki:** [effortlessbuilding-expanded.pages.dev](https://effortlessbuilding-expanded.pages.dev/)

![Quick start in 5 steps, the radial menu and the live preview](https://media.forgecdn.net/attachments/2344/44/02-quick-start-png.png)

To get back to plain vanilla placing and mining, choose **Disable** in the radial menu. The game always starts in Disable mode. With a build mode active, **left-clicks break in the same shape**: set the points with left-clicks, the last one breaks everything in the outline, right-click cancels.

![The 20 build modes](https://media.forgecdn.net/attachments/2344/46/03-build-modes-png.png)

- **One click:** Disable and Single. **Two clicks:** Line, Wall, Floor, Circle. **Three clicks:** the rest: start, a point at the same height (the base), then the height.
- **Filling:** Filled or Hollow for Wall, Floor, Diagonal Wall, Circle, Cylinder, Sphere, Pyramid, Cone and Terrain Mound; the Cube also has Skeleton (twelve edges).
- **Line Thickness** 1, 3 or 5 for Line and Diagonal Line. **Start Point** Corner or Middle for Circle, Cylinder, Sphere, Cone and Terrain Mound. **Raised Edge** Short or Long for Slope Floor.

![Terrain Mound: Mound, Slope, Flat, Mountain and Wall](https://media.forgecdn.net/attachments/2344/48/04-terrain-png.png)

![Modifiers: Mirror, Array and Radial Mirror](https://media.forgecdn.net/attachments/2344/50/05-modifiers-png.png)

Copies count towards *max blocks placed at once*, and in Survival every copy costs its item. Mirror and Radial Mirror only copy blocks within their **radius** (default 10 and 20).

![Replace modes and Quick Replace](https://media.forgecdn.net/attachments/2344/52/06-replace-png.png)

When a build places one of these onto the same block, it **merges** one step for one item instead of being skipped: slab to double slab, one more candle, sea pickle, turtle egg, snow layer or pink petal.

![Survival rules and balanced survival breaking](https://media.forgecdn.net/attachments/2344/53/07-survival-png.png)

- **Which items are used:** first your backpacks (with an enabled Building Upgrade, up to its tier), then the stack in your hand, then the rest of your inventory.
- **Mass breaking** (on by default): the first effective tool from your main hand, hotbar, inventory, offhand or a Tool Swapper backpack. Protected and unbreakable blocks are skipped. The mining delay is at most 2 seconds by default.
- **Survival replace** is off by default (`SurvivalReplace.enabled`).
- **Balanced breaking:** every mined block costs 2 durability instead of 1 and more hunger; an operation is refused while your food level is below 7. The cooldown is 2 s plus 43 ms per counted block, at most 90 s, in real time. On a dedicated server `BalancedBreaking2.enabled` decides; in singleplayer and on a LAN world you host, your **Balanced Breaking** toggle in the Player Settings decides.
- **Undo and redo:** the server keeps the last 50 actions per player. Undoing a build mines the blocks and gives you their drops; undoing a break places them back and costs their items.

![Items: Randomizer Bags, Reach Upgrades with the power levels, compressed blocks](https://media.forgecdn.net/attachments/2344/40/08-items-png.png)

| Item | Recipe |
|---|---|
| Sophisticated Leather Randomizer Bag | any planks in the centre, leather above, below, left and right |
| Sophisticated Golden Randomizer Bag | leather in the centre, gold ingots on the sides, quartz in the corners |
| Sophisticated Diamond Randomizer Bag | leather in the centre, diamonds on the sides, amethyst shards in the corners |
| Omega Randomizer Bag | leather in the centre, netherite ingots on the sides, amethyst shards in the corners |
| Reach Upgrade 1 | 4 slime balls around an ender pearl (plus shape) |
| Reach Upgrade 2 | 4 blaze powder around an ender pearl (plus shape) |
| Reach Upgrade 3 | end crystal in the centre, chorus fruit on the sides, ghast tears in the corners |
| Compressed Dirt, Cobblestone, Sand, Cobbled Deepslate | 9 blocks in a 3x3 (and back into 9) |

**Sneak + right-click** opens a bag. The blocks are taken from your inventory, not from the bag. In the **Omega** bag, scroll the mouse wheel over a slot to change its weight. On Minecraft 1.16.x the Diamond and Omega bags use prismarine crystals instead of amethyst shards, and Compressed Cobbled Deepslate uses blackstone. In Creative the limits are: reach 200, 1000 blocks per axis, 10000 blocks at once, mirror radius 200.

![Sophisticated Backpacks integration: Building Upgrade tiers and the upgrade tab](https://media.forgecdn.net/attachments/2344/41/09-backpacks-png.png)

| Building Upgrade | Recipe |
|---|---|
| Tier 1 | 8 Compressed Dirt around a Sophisticated Backpacks Upgrade Base |
| Tier 2 | 8 Compressed Cobblestone around Tier 1 |
| Tier 3 | 8 Compressed Sand around Tier 2 |
| Tier 4 | 8 Compressed Cobbled Deepslate around Tier 3 |
| Omega | 7 netherite blocks, Tier 4 in the centre, a nether star bottom-centre |

One Building Upgrade per backpack. With several backpacks, the limit is the highest tier among them. The tier does not raise your power-level limits. The recipes only exist when [Sophisticated Backpacks](https://www.curseforge.com/minecraft/mc-mods/sophisticated-backpacks) is installed; without it the five items are inert placeholders.

![Player Settings and HUD](https://media.forgecdn.net/attachments/2344/55/10-settings-png.png)

## Controls and commands

All keys are in Options > Controls, category **Effortless Building Expanded**.

| Key | Default | Action |
|---|---|---|
| Radial Menu | Left Alt (hold) | Choose build modes, options and actions |
| Modifier Menu | Numpad + | Open or close the Modifier Settings |
| Undo / Redo | Ctrl + Z / Ctrl + Y | Undo or redo the last build or break |
| Activate Previous Build Mode | not bound | Switch back to the previous build mode |
| Toggle Disabled <> Previous Build Mode | not bound | Switch between Disable and your last build mode |
| Open Player Settings | not bound | Open the Player Settings screen |

**Commands** (operator permission level 2): `/powerlevel query [player]` shows a power level, `/powerlevel set <player> <0-3>` sets it.

## Configuration

| File | Fabric | NeoForge / Forge | Scope |
|---|---|---|---|
| Client | `config/effortlessbuildingexpanded-client.json` | `config/effortlessbuildingexpanded-client.toml` | Your own previews (also in the Player Settings screen) |
| Common | `config/effortlessbuildingexpanded-common.json` | `config/effortlessbuildingexpanded-common.toml` | Power level limits |
| Server | `config/effortlessbuildingexpanded-server.json` | `<world>/serverconfig/effortlessbuildingexpanded-server.toml` | Rules the server enforces |

| Server option | Default | Meaning |
|---|---|---|
| `Validation.allowInSurvival` | true | Allow the mod in Survival. |
| `Validation.useWhitelist` / `whitelist` | false | Only listed players may use the mod. |
| `Validation.maxBlocksPlacedAtOnce` | 10000 | Larger builds are refused. |
| `Validation.maxRequestsPerSecond` | 30 | 1 - 1000 | Build, break, undo and redo requests one player may send per second; more are dropped. Normal building needs only a handful, this stops modified clients from flooding the server. |
| `Memory.undoStackSize` | 50 | Undo and redo steps per player (10 - 200). |
| `SurvivalBreaking.enabled` | true | Mass breaking in Survival. |
| `SurvivalBreaking.maxDelayTicks` | 40 | Longest mining delay (20 ticks = 1 s). |
| `SurvivalReplace.enabled` | false | Replace modes and Quick Replace in Survival. |
| `BalancedBreaking2.enabled` | true | Balanced survival breaking on a dedicated server. |
| `BalancedBreaking2.durabilityMultiplier` | 2 | Durability uses per mined block (1 - 20). |
| `BalancedBreaking2.minFoodLevel` | 7 | Refused while the food level is below this (0 = never). |
| `BalancedBreaking2.cooldownBaseSeconds` / `cooldownMillisPerBlock` / `cooldownMaxSeconds` | 2 / 43 / 90 | The cooldown formula. |

The common config holds `Reach`, `MaxBlocksPlacedAtOnce`, `MaxBlocksPerAxis` and `MaxMirrorRadius` for Creative and levels 0 to 3; keep the client's and the server's copy the same. **Upgrading from Sophisticated Building (5.2.0 and older):** each old `sophisticatedbuilding-<type>` config file is copied once to the new name on the first start.

![Supported versions: Minecraft 1.16.3 to 26.4.1 on Fabric, NeoForge and Forge](https://media.forgecdn.net/attachments/2344/56/11-versions-png.png)

One jar per Minecraft version and loader: `effortlessbuildingexpanded-<loader>-<minecraft>-7.0.0.jar`. Install it on the client **and** the server. Remove the old `effortlessbuildingremastered` and `sophisticatedbuilding` jars when you install 7.0.0.

- **Minecraft 26.4:** Sophisticated Backpacks: not yet, on any loader (Backpacks has no 26.4 build).
- **Minecraft 26.4.1:** Sophisticated Backpacks: not yet, on any loader.
- **NeoForge 26.1 / 26.1.1:** needs NeoForge 26.1.0.19-beta or newer; with Sophisticated Backpacks use Backpacks 26.1-3.25.48 with Core 26.1-1.4.26.
- **Forge 1.16.3 and 1.16.4 servers:** Forge 34 and 35 do not start on Java 8u321 or newer; use an older Java 8 for the dedicated server.
- **Minecraft 1.19.4 (Fabric):** the Sophisticated Backpacks Fabric port only has beta builds. **Minecraft 1.21 (Fabric):** the integration works on 1.21.1.
- **Protection and claim mods** can refuse placed and broken blocks (refused blocks are not charged); spawn protection, the world border and adventure-mode rules are always respected.

## FAQ

**Blocks are not taken from my backpack.** Check that the backpack has a Building Upgrade, that it is **Enabled** in its tab, and that the blocks are exactly the same item. A Tier 1 upgrade supplies at most 32 blocks per build.

**The preview does not show.** Make sure you are in a build mode (not Disable) and hold a block or a Randomizer Bag. Check *Block Previews* in the Player Settings. In Survival at power level 0 you have vanilla reach, so aim at a nearby block.

**Mass breaking does nothing or skips blocks.** You need an effective tool; tools with 1 use left are not used; protected, unbreakable and tile-entity blocks are skipped. Use Disable mode for normal mining.

**"Balanced breaking: cooldown X s" or "too hungry".** Wait for the cooldown or eat until your food level is above 7. The server owner can set `BalancedBreaking2.enabled = false`; in singleplayer, switch off the toggle in the Player Settings.

**I cannot replace blocks in Survival.** Ask the server owner to set `SurvivalReplace.enabled = true`.

**Undo gave me cobblestone instead of stone.** In Survival, undo mines the blocks like normal mining, so you get their normal drops.

**Bug reports:** Minecraft version, loader, the jar name, Sophisticated Backpacks/Core versions and `logs/latest.log`, at <https://github.com/navrelis/EffortlessBuildingSophisticated/issues>.

## Dependencies

- **Required:** Fabric API on Fabric. Nothing else on NeoForge or Forge.
- **Optional:** [Sophisticated Backpacks](https://www.curseforge.com/minecraft/mc-mods/sophisticated-backpacks) (with Sophisticated Core); on Fabric the unofficial Fabric port. Curios, Trinkets or Accessories for worn backpacks.

![Credits: based on Effortless Building by Requios](https://media.forgecdn.net/attachments/2344/54/12-credits-png.png)

Original mod: <https://www.curseforge.com/minecraft/mc-mods/effortless-building> (CurseForge project ID 302113). Source code of this fork (LGPL-3.0-only): <https://github.com/navrelis/EffortlessBuildingSophisticated>

## Full reference

The complete text of every section is below and on the [wiki](https://effortlessbuilding-expanded.pages.dev/).

### Features at a glance

<div class="spoiler">

- **20 build modes:** Disable, Single, Line, Wall, Floor, Cube, Diagonal Line, Diagonal Wall, Slope Floor, Circle, Cylinder, Sphere, Dome, Torus, Pyramid, Cone, Arch, Stairs, Spiral Staircase and Terrain Mound, each with its own options (filled, hollow, skeleton, line thickness 1/3/5, corner or middle start, short or long raised edge, open or closed cylinder ends, five terrain shapes with optional natural variation).
- **3 modifiers that stack:** Mirror (X, Y and Z planes), Radial Mirror (3 to 1000 slices) and Array (up to 100 copies). Add as many as you like; they apply in list order.
- **Replace modes:** Only Air, Blocks And Air, Only Blocks and Filter By Offhand, plus Quick Replace and tile entity protection.
- **Live preview:** ghost blocks, outline, block count and size, a list of the blocks needed, and counts of what you have and what is missing. Blocks you cannot pay for or cannot break are marked and skipped, never faked.
- **Fair Survival:** exact item costs (also for double slabs, candles and other multi-item blocks), items with data (named blocks, filled shulker boxes) keep their data, failed placements are not charged, mass breaking with the right tool, durability, drops, hunger and a short mining delay, tools are never broken, optional survival replace.
- **Balanced survival breaking (on by default):** mass breaking costs 2 times the tool durability, more hunger and a real-time cooldown that grows with the number and hardness of the mined blocks (2 s to at most 90 s); switch it off in singleplayer with one toggle, on a server with one config switch.
- **Undo and redo** (50 steps by default) that follow the same survival rules.
- **Randomizer Bags** (5, 9, 27 and 54 slots) that place a random block from your templates; the Omega bag has a weight per slot.
- **Power levels:** Reach Upgrades 1 to 3 raise your reach and your build limits in Survival. They are permanent: once used they stay with you through death, relog and restart.
- **Sophisticated Backpacks integration:** Building Upgrade tiers 1 to 4 and Omega let a build take blocks from your backpacks (worn ones too), and mass breaking uses tools from Tool Swapper backpacks.
- **Player Settings screen** for all preview, performance and gameplay settings, no config file editing needed.
- **Works without Sophisticated Backpacks:** everything except the backpack features works on its own; the Building Upgrade items then stay as inert placeholders without recipes.

</div>

### Getting started

<div class="spoiler">

#### Quick start in 5 steps

1. **Hold a block** (for example a stack of stone) in your main hand.
2. **Hold Left Alt** to open the radial menu, point at **Line** and release the key (or click).
3. **Right-click** the block where the line should start. Move the crosshair: a white outline and ghost blocks show the line.
4. **Right-click again** to place the whole line. Left-click instead cancels it.
5. Made a mistake? **Ctrl+Z** undoes the last build, **Ctrl+Y** redoes it.

To get back to plain vanilla placing and mining, choose **Disable** in the radial menu. The game always starts in Disable mode.

#### The radial menu

Hold **Left Alt** (key *Radial Menu*) to open it; it stays open while you hold the key and does not pause the game. Point at an entry and click it or release the key. A soft click confirms the choice, and the new mode's name appears above the hotbar.

- **The ring:** the 20 build modes, grouped by colour (basic, diagonal, circular, roof, terrain). Pointing at a mode shows its name and, where it has one, a description.
- **Left side, top:** *Open Player Settings*.
- **Left side, middle row:** *Redo*, *Undo*, *Open Modifier Settings*, *Mini Block Preview* (on/off) and, when you may replace blocks, *Protect Tile Entities* (on/off).
- **Left side, bottom row** (only when you may replace blocks): *Replace Only Air*, *Replace Blocks And Air*, *Replace Only Blocks*, *Filter By Offhand*.
- **Right side:** the options of the current build mode, one labelled row per option; the active choice is highlighted.
- **Bottom right:** your **Power Level** (or *Creative*). Point at it to see your current limits and those of the next level.

You "may replace blocks" in Creative, and in Survival only when the server has enabled survival replace (off by default). Opening the menu does not cancel a build you have started; choosing a different mode does.

#### Placing

Hold a **block** or a **Randomizer Bag** in your main hand, pick a build mode and right-click the points. While you build you see:

- a white **outline** and semi-transparent **ghost blocks**,
- the **block count and size** above the hotbar, for example `5 blocks (5x1x1)` (width x depth x height),
- the hint *Left-click to cancel, Right-click to place*,
- a list of the blocks needed at the left edge of the screen (for example `5x Stone`).

The first click must hit a block; clicking into the air starts nothing. Holding the right mouse button repeats the click every 4 ticks (every tick with the *Fast* build speed).

#### Breaking

With a build mode active, **left-clicks** break in the same shape: set the points with left-clicks, the last one breaks everything in the outline, right-click cancels. In Creative this is instant; in Survival it follows the survival rules in Survival rules. While a build mode is active, the mod handles mining instead of vanilla (in Creative, and in Survival while survival breaking is enabled). Switch to **Disable** for normal mining.

#### Cancelling

A build or break in progress is cancelled when you left-click while placing (or right-click while breaking), right-click an interactive block such as a chest or door without sneaking, open any screen other than the radial menu, or choose another build mode. A short sound confirms it.

#### Previews

- Blocks that cannot be placed (missing items, a block in the way in Survival) or broken (no suitable tool, unbreakable, protected) get a grey checkered outline and are skipped.
- The **mini block preview** draws a small block inside each ghost block so you can see its rotation (radial menu or Player Settings).
- For performance, ghost blocks are drawn only up to *Max Block Previews* (4096) and within *Preview Distance* (64 blocks); the outline is always drawn.

</div>

### Power level and reach

<div class="spoiler">

In Survival your building power depends on your **power level** (0 to 3); Creative has its own, higher limits. Each level raises four limits (defaults, configurable in the common config):

| Limit | Level 0 | Level 1 | Level 2 | Level 3 | Creative |
|---|---|---|---|---|---|
| Placement reach (blocks) | 0 (vanilla reach) | 8 | 16 | 32 | 200 |
| Max blocks per axis | 8 | 16 | 24 | 32 | 1000 |
| Max blocks placed at once | 128 | 256 | 512 | 2048 | 10000 |
| Max (radial) mirror radius | 16 | 32 | 48 | 64 | 200 |

- **Placement reach:** how far away the first click can be. At level 0 you build within vanilla reach. The second and third click can be 6 blocks further than your placement reach.
- **Max blocks per axis:** the longest side a shape can have.
- **Max blocks placed at once:** the size of one build (copies from modifiers included); a larger preview is cut off.
- **Max mirror radius:** how far Mirror and Radial Mirror reach.

You raise your power level by using **Reach Upgrade 1, 2 and 3** in that order (Items and recipes); operators can set it with `/powerlevel` (Controls and commands). The server checks every build and break request against these limits itself (reach, blocks per axis, blocks placed at once, and what the modifiers add on top), using its own common config, not the client's; a request outside them is refused or cut down with a message. The server additionally rejects any single build larger than `Validation.maxBlocksPlacedAtOnce` (10000 blocks) for everyone.

**Reach upgrades are permanent.** Once used, a Reach Upgrade is saved with your player and is never lost: it stays through death and respawn, relog and server restarts. (Before 5.1.0 the game could show the old, lower limits after a respawn until you relogged; the server always kept them.)

</div>

### Build modes

<div class="spoiler">

#### How the clicks work

- **One click:** Disable and Single.
- **Two clicks:** Line, Wall, Floor, Circle. Click 1 sets the start, click 2 places.
- **Three clicks:** Cube, Diagonal Line, Diagonal Wall, Slope Floor, Cylinder, Sphere, Dome, Torus, Pyramid, Cone, Arch, Stairs, Spiral Staircase, Terrain Mound. Click 1 sets the start, click 2 a point at the **same height** (the base), click 3 the **height** (look up or down along the vertical line above the second point) and places.

Right-clicks place, left-clicks break the same shape. Options are shared between modes (for example *Filling* is one setting for all modes that have it) and go back to their defaults when you restart the game.

#### Options

| Option | Choices | Default | Modes |
|---|---|---|---|
| Build Speed | Normal, Fast | Normal | Single |
| Filling | Filled, Hollow | Filled | Wall, Floor, Diagonal Wall, Circle, Cylinder, Sphere, Dome, Torus, Pyramid, Cone, Arch, Stairs, Spiral Staircase, Terrain Mound |
| Filling (cube) | Filled, Hollow, Skeleton | Filled | Cube |
| Line Thickness | 1, 3 or 5 Blocks Thick | 1 | Line, Diagonal Line, Arch (depth) |
| Raised Edge | Short Edge, Long Edge | Short Edge | Slope Floor |
| Start Point | Corner, Middle | Corner | Circle, Cylinder, Sphere, Dome, Torus, Cone, Spiral Staircase, Terrain Mound |
| Top and Bottom | Open, Closed | Open | Cylinder (only when Hollow) |
| Natural Variation | Smooth, Natural | Natural | Terrain Mound |
| Terrain Shape | Mound, Slope, Flat, Mountain, Wall | Mound | Terrain Mound |

**Start Point:** with *Corner* your first click is a corner of the shape's bounding box and the second click the opposite corner; with *Middle* the first click is the centre and the second sets the radius.

#### Basic modes

- **Disable** - *"Disable mod and use vanilla placement rules."* Your modifiers and Quick Replace still apply to blocks you place by hand.
- **Single** - *"Like vanilla, but with increased reach and placement preview."* One block per click at your placement reach. *Build Speed:* Normal repeats every 4 ticks while holding the button, Fast every tick.
- **Line** (2 clicks) - a straight line along X, Y or Z (the axis that best matches where you look). *Line Thickness* 1, 3 or 5 gives a square cross-section.
- **Wall** (2 clicks) - a vertical wall along X or Z. *Filled* or *Hollow* (outer frame only).
- **Floor** (2 clicks) - a horizontal rectangle at the height of click 1. *Filled* or *Hollow* (outline only).
- **Cube** (3 clicks) - floor corners, then height. *Filled*, *Hollow* (six faces, empty inside) or *Skeleton* (twelve edges).

#### Diagonal modes

- **Diagonal Line** (3 clicks) - a straight line in any direction, from click 1 to the point set by clicks 2 and 3. Line Thickness 1, 3 or 5.
- **Diagonal Wall** (3 clicks) - a diagonal line on the floor (clicks 1 and 2) raised to the height of click 3. *Filled*, or *Hollow* (bottom and top line plus both end columns). Always one block thick.
- **Slope Floor** (3 clicks) - a ramp: clicks 1 and 2 set the rectangle, click 3 the height of the raised side. *Raised Edge*: slope along the *Short Edge* or the *Long Edge*. Line Thickness does not affect it.

#### Circular modes

- **Circle** (2 clicks) - a flat circle or ellipse. Start Point; *Filled* disc or *Hollow* ring (closed, no gaps).
- **Cylinder** (3 clicks) - a circle extruded to a height. Start Point; filled or hollow tube. *Top and Bottom* (hollow only): **Open** leaves the tube open, **Closed** adds a floor and a ceiling.
- **Sphere** (3 clicks) - size on the floor, then height: spheres and real ellipsoids. Start Point; *Filled* ball or *Hollow* shell (closed, no gaps).
- **Dome** (3 clicks) - the upper half of an ellipsoid standing on the base ellipse (clicks 1 and 2), as high as click 3 (below the base if click 3 is lower). Start Point; *Filled*, or *Hollow*: a shell that is closed on the sides and top and open at the bottom.
- **Torus** (3 clicks) - a ring lying flat. Clicks 1 and 2 give the outer ellipse, click 3 the thickness of the tube. Start Point; *Filled* or *Hollow* (a pipe).

#### Roof modes

- **Pyramid** (3 clicks) - a rectangular base shrinking layer by layer up (or down) to the height. *Hollow* is a closed shell with no gaps.
- **Cone** (3 clicks) - a round base narrowing to a point, with the tip in the centre. Start Point; *Filled* or *Hollow* (closed outer surface, no gaps).

#### Arch, stairs and spiral

- **Arch** (3 clicks) - a half ellipse standing upright. Clicks 1 and 2 give the span (along the longer horizontal side), click 3 the height at the crown. *Line Thickness* (1, 3 or 5) sets the depth of the arch, centred on the first click. *Filled* is the whole half ellipse (a gate wall), *Hollow* only the curve.
- **Stairs** (3 clicks) - a staircase over the rectangle of clicks 1 and 2, rising along its longer side from the first click up to the height of click 3 (going down if click 3 is lower). Every column is one tread. *Filled* also fills the support below, *Hollow* places only the tread and the riser up to it.
- **Spiral Staircase** (3 clicks) - clicks 1 and 2 give the centre and the radius, click 3 the height. One step per layer, turning counter-clockwise, with a full turn every few steps (always enough for headroom). Start Point; *Filled* adds a central pillar, *Hollow* leaves only the steps.

#### Terrain Mound

**Terrain Mound** (3 clicks) - *"Build natural-looking terrain shapes."* Click 1 sets the centre (or corner), click 2 the radius (at least 1), click 3 the maximum height (up to your max blocks per axis).

- *Filling:* **Filled** fills from the base up to the surface, **Hollow** is a closed skin (no holes) with an empty inside.
- *Natural Variation:* **Natural** (default) shapes smooth, natural-looking hills, **Smooth** keeps the shape clean. The shape is the same every time, so the preview does not flicker and you get exactly what you saw.
- The terrain never rises above the height you clicked. The direction of Slope and Wall comes from your clicks (towards the second click), not from where the camera looks.
- *Terrain Shape:*
  - **Mound** - a rounded hill.
  - **Slope** - a ramp, highest at the first click and running down towards the second click.
  - **Flat** - a plateau with stepped, irregular edges.
  - **Mountain** - a sharp, terraced peak.
  - **Wall** - a cliff that rises gently from the first click and drops off steeply at the far side.

</div>

### Modifiers

<div class="spoiler">

Modifiers copy everything you place or break, in every build mode (Single and Disable included).

#### Modifier Settings screen

Open it with **Numpad +** (key *Modifier Menu*) or the radial menu button; press the key again, Escape or the **«** button to close it (your settings are saved on the server then, so they are back when you join).

- The three **+** buttons (top right) add an Array, a Mirror or a Radial Mirror.
- Each modifier panel has a checkbox (enable/disable), a trash can (remove) and up/down arrows (order).
- You can add as many as you like, several of the same kind too. **They are applied from top to bottom, and each one copies everything produced above it:** an array followed by a mirror mirrors the whole array.
- Number fields: mouse wheel over the field (Shift faster, Ctrl slower), arrow keys, or +/-.

Copies count towards *max blocks placed at once*, and in Survival every copy costs its item.

#### Mirror

| Setting | Default | Notes |
|---|---|---|
| Position X/Y/Z | Your position when you add it | Half-block steps; *Set to player position* button |
| Block corner / centre | Corner | *"Set position to center of block, for uneven numbered builds"* (or corner, for even ones) |
| Axes X, Y, Z | X on | Combine them: X+Z gives 4 copies, X+Y+Z gives 8 |
| Radius | 10 | Only blocks within this distance (a cube) are mirrored; 0 to your max mirror radius; set to the maximum when your power level changes |
| Show mirror lines / areas | On / On | Draws the axis lines and planes in the world |

Mirrored blocks are flipped too, so stairs and other directional blocks face the mirrored way.

#### Array

| Setting | Default | Range |
|---|---|---|
| Offset X/Y/Z | 0, 0, 0 | Any whole number (an offset of 0, 0, 0 does nothing) |
| Count | 5 | 1 to 100 copies, added to the original |

The panel shows the array's length (largest offset x count) against your max blocks per axis, for example `0/32`; it turns red when the array is longer. The server caps the count to fit the limit, so only the copies that fit are built (the *max blocks placed at once* limit still applies on top of that).

#### Radial Mirror

Copies blocks around a vertical axis, like slices of a cake - for round towers, fountains, rose windows.

| Setting | Default | Range / notes |
|---|---|---|
| Position X/Y/Z | Your position | Same controls as Mirror |
| Slices | 4 | 3 to 1000 |
| Alternate | Off | Every second slice is mirrored instead of only rotated, for symmetric patterns |
| Radius | 20 | Only blocks within this distance (a sphere); 0 to your max mirror radius |
| Show lines / areas | On / Off | |

Copied blocks are rotated with their slice.

</div>

### Replace modes and protection

<div class="spoiler">

#### Replace modes

| Mode | What it does |
|---|---|
| **Replace Only Air** (default) | Normal building: blocks go into air and replaceable blocks (tall grass, water, snow layers). |
| **Replace Blocks And Air** | Fills the whole shape and overwrites what is there. |
| **Replace Only Blocks** | Only overwrites existing blocks; air stays air. Great for re-skinning a wall or floor. |
| **Filter By Offhand** | Only blocks of the type in your offhand are replaced; with nothing in the offhand, only air is filled. It also filters **breaking**: a mass break only removes blocks of the offhand type. |

The replace modes are available in Creative and, in Survival, only when the server enables survival replace.

#### Quick Replace

Every replace mode except *Replace Only Air* is **Quick Replace**: your click targets the block you look at instead of the space in front of it. It also works in **Disable** mode, where each right-click replaces the block you look at, with a preview of that block.

#### Protect Tile Entities

On by default. Blocks that hold data (chests, furnaces, hoppers, barrels, signs, ...) are never replaced by a build and are skipped by mass breaking. The toggle is shown next to the replace modes; when those are hidden (Survival without survival replace) the protection stays on, so mine such blocks in Disable mode.

#### Merges

When a build places one of these onto the same block, it merges one step for one item instead of being skipped: slab to double slab, one more candle, sea pickle, turtle egg, snow layer or pink petal (candles from Minecraft 1.17, pink petals from 1.20). Other blocks with states (crops, composters, respawn anchors) are never advanced by building over them.

</div>

### Survival rules

<div class="spoiler">

Nothing is free in Survival, and the server checks everything. Players who may not build (for example in Adventure mode) cannot use the mod; a server can also disable it in Survival or limit it to a whitelist (Configuration).

#### Which items are used

- **Every block costs its item.** Blocks you cannot pay for are marked and skipped; the rest is placed.
- **Multi-item blocks cost all their items:** a double slab costs two slabs, three candles three candles; a merge costs only the item it adds.
- **Order:** first your backpacks (with an enabled Building Upgrade, up to its tier), then the stack in your hand, then the rest of your inventory.
- **Items with data keep it:** a named block, a filled shulker box or a Supplementaries sack is placed from that exact stack with its name and contents (main hand first, then offhand, then inventory).
- **Failed placements are not charged:** if the server does not place a block (a protection mod cancels it on NeoForge or Forge, a claim mod refuses it through the Common Protection API on Fabric, water plants in the Nether, the block is already there), you keep the item.
- With a Building Upgrade active and the same block in your backpack, the **last block in your hand stays**, so your hand never runs empty while the backpack still has more.

#### Mass breaking

On by default (`SurvivalBreaking.enabled`).

- **Tool choice:** main hand, rest of the hotbar, inventory, offhand, then the tools in a backpack with an enabled Tool Swapper or Advanced Tool Swapper. The **first effective tool** for each block is used (pickaxe, axe, shovel, hoe, shears). Blocks that need the correct tool for drops (stone, ores) only accept the correct tool.
- Blocks that break instantly (flowers, torches, grass) need no tool. A block without an effective tool that does not require one can be broken with the tool in your main hand; with no tool at all, such blocks are skipped (no bare-hand mass mining).
- **Unbreakable blocks** are always skipped. **Tools never break:** a tool with 1 use left is not used.
- **Durability, drops, hunger:** one use per block (Unbreaking, Fortune and Silk Touch work as in vanilla), drops go straight into your inventory, 0.005 exhaustion per block like vanilla mining. With balanced breaking on (below), mass breaking costs more.
- **Protected blocks are skipped:** spawn protection (operators excepted), world border, adventure-mode rules and, on NeoForge and Forge, protection mods that cancel the break event; on Fabric, the mod fires Fabric API's player block break events and, where installed, asks the Common Protection API too, so claim mods that use either are respected.
- **Mining delay:** the mod adds up the vanilla mining time of every block with its tool and waits that long, at most 2 seconds by default (`maxDelayTicks` = 40). A countdown shows *"Breaking N blocks in X s"* with a progress bar. Before you click, the HUD shows the tools that will be used (with a count each), a barrier icon with the number of blocks that cannot be broken, and the estimated time (`~X s`).
- If nothing can be broken: *"No suitable tool for the selected blocks (switch to Disable mode for vanilla mining)"*; if some are skipped: *"N Block(s) skipped: no suitable tool"*.

In Creative, mass breaking is instant, needs no tools and drops nothing.

#### Survival replace

Off by default (`SurvivalReplace.enabled`). When on, the replace modes and Quick Replace work in Survival: each block in the way is **mined** with the rules above (tool, durability, drops into your inventory, hunger, skipping, delay shown as *"Replacing N blocks in X s"*), then the new block is placed and paid for. The item is checked first; without the item or a tool, nothing is mined or charged at that spot.

#### Balanced survival breaking

**On by default** since 5.2.0; with it off nothing changes. When it is on, build-mode mass breaking and the mining done by survival replace cost survival players more, so they are no longer a shortcut past mining. Breaking a **single block**, **Creative** players and **placing** are never affected.

- **Who decides:** on a dedicated server only the server config decides: `BalancedBreaking2.enabled` (default true) applies to all players. In singleplayer, and on a LAN world you host, only your **Balanced Breaking** toggle in the Player Settings decides (client config `Gameplay.balancedBreakingEnabled`, default on); the server config's `enabled` is ignored there, so you can always switch it off.
- **Durability:** every mined block costs the tool `durabilityMultiplier` uses (default 2, 1 - 20) instead of 1. Unbreaking applies like in vanilla. With `SurvivalBreaking.stopBeforeToolBreaks` a tool is only used while it has more uses left than that.
- **Hunger:** `exhaustionPerBlock` 0.02 per stone block instead of 0.005, weighted like the cooldown (softer blocks less, harder ones up to twice, better tools a little less): 2048 stone with an iron pickaxe cost about 10 food points. An operation is refused while your food level is below `minFoodLevel` (default 7, so at 6 or lower).
- **Cooldown:** each mined block counts its hardness / 1.5 (stone 1, dirt about 0.33, deepslate 2, obsidian and harder 3, at least 0.1). The cooldown is 2 s plus 43 ms per counted block, at most 90 s. With an iron pickaxe: 10 stone 2.4 s, 64 stone 4.7 s, 2048 stone 87.5 s, 2048 deepslate 90 s. It is real time: it keeps running while you are offline and survives relog, restart, death and respawn.
- **Tools and Building Upgrade:** a faster tool takes 5 % off each block's cooldown and hunger per doubling of its mining speed (Efficiency included) above a stone pickaxe, at most 20 % (diamond 5 %, netherite with Efficiency V about 15 %). With Sophisticated Backpacks each tier of the Building Upgrade makes the cooldown 5 % shorter (tier 5: 25 %).
- **Escalation (off by default):** a server can set `cooldownStepSeconds` to add seconds for every operation within the last `cooldownWindowMinutes` beyond the first `cooldownFreeUses`.
- **Feedback:** if an operation is refused, a message above the hotbar tells you why (cooldown seconds left, or too hungry); the HUD shows the remaining cooldown below the break countdown.
- **Settings:** all numbers are in the server config, section `BalancedBreaking2` (Configuration; the 5.1 section `BalancedBreaking` is no longer read). Client and server both need 5.2.0 for this behaviour.

#### Undo and redo

**Ctrl+Z** / **Ctrl+Y** (or the radial menu buttons). The server keeps the last **50** actions per player (`Memory.undoStackSize`, 10 to 200), with a separate redo list. The lists are cleared when you log out or change dimension and are not kept over a server restart. Undo and redo happen immediately (no delay).

In Survival they follow the same rules as building and breaking:

- **Undoing a build** mines the placed blocks with your tools and gives you their **drops** (placed stone mined with a normal pickaxe gives cobblestone). Blocks you cannot mine stay.
- **Undoing a break** places the blocks back and **costs their items** (all items of multi-item blocks).
- **Undoing a merge** takes exactly the added item off the block without mining and gives it back.
- **Undoing a replace** mines the new block and restores the old one (needs survival replace and the old block's item).
- **Redo** works the same way in the other direction.
- Entries that fail **stay in the list** and are retried first next time; if nothing at all worked you get *"Nothing could be undone (missing items or blocks you can't mine)"*. A block already back in its old state counts as undone.

In Creative, undo and redo are instant and free.

</div>

### Items and recipes

<div class="spoiler">

#### Randomizer Bags

Put blocks in the bag as **templates**; building with the bag places a **random block from the templates** at every position. The blocks themselves are taken from your **inventory** (and from backpacks with a Building Upgrade), not from the bag, and only templates you actually have are picked (in Creative all of them).

- **Sneak + right-click** opens the bag. Each slot holds one item, and each block type fits only once.
- **Right-click** in Disable mode places one random block. In a build mode, hold the bag like a block: every block of the shape is a random pick (the preview shows the picks).
- With nothing left of any template: *"Missing blocks in inventory for randomizer bag!"*
- Renamed bags show their own name in the bag window.

| Bag | Slots | Recipe |
|---|---|---|
| Sophisticated Leather Randomizer Bag | 5 | any planks in the centre, leather above, below, left and right |
| Sophisticated Golden Randomizer Bag | 9 | leather in the centre, gold ingots on the sides, quartz in the corners |
| Sophisticated Diamond Randomizer Bag | 27 | leather in the centre, diamonds on the sides, amethyst shards in the corners |
| Omega Randomizer Bag | 54 | leather in the centre, netherite ingots on the sides, amethyst shards in the corners |

On Minecraft 1.16.x (no amethyst) the Diamond and Omega bags use prismarine crystals instead of amethyst shards.

**Omega weights:** in the Omega bag, **scroll the mouse wheel over a slot** to change its weight (1, 2, 3, 4, 5, 7, 10, 15, 20, 30, 40, 50, 65, 80, 90; default 1). A badge shows each weight; pointing at a slot shows *Weight* and the resulting *Chance* in percent. **Reset** sets all weights back to 1. The weights are stored on the bag.

#### Reach Upgrades

Right-click to consume. Each one raises your power level by one (Power level and reach) and must be used in order.

| Item | Needs power level | Gives | Recipe |
|---|---|---|---|
| Reach Upgrade 1 | 0 | level 1 | 4 slime balls around an ender pearl (plus shape) |
| Reach Upgrade 2 | 1 | level 2 | 4 blaze powder around an ender pearl (plus shape) |
| Reach Upgrade 3 | 2 | level 3 | end crystal in the centre, chorus fruit on the sides, ghast tears in the corners |

Using one out of order says *"Use Reach Upgrade N first."*; using one you already have says *"Already used this upgrade!"*. Reach upgrades are permanent: your power level is saved with you and kept through death, relog and server restarts.

#### Compressed blocks

Crafting materials for the Building Upgrades: 9 blocks in a 3x3 give 1 compressed block, and 1 compressed block crafts back into 9.

| Item | Made from |
|---|---|
| Compressed Dirt | 9 dirt |
| Compressed Cobblestone | 9 cobblestone |
| Compressed Sand | 9 sand |
| Compressed Cobbled Deepslate | 9 cobbled deepslate (9 blackstone on Minecraft 1.16.x) |

#### Building Upgrades

Backpack upgrades for Sophisticated Backpacks (Sophisticated Backpacks integration). Each tier is crafted from the previous one:

| Item | Blocks per build from backpacks | Recipe |
|---|---|---|
| Building Upgrade Tier 1 | 32 | 8 Compressed Dirt around a Sophisticated Backpacks Upgrade Base |
| Building Upgrade Tier 2 | 64 | 8 Compressed Cobblestone around Tier 1 |
| Building Upgrade Tier 3 | 128 | 8 Compressed Sand around Tier 2 |
| Building Upgrade Tier 4 | 256 | 8 Compressed Cobbled Deepslate around Tier 3 |
| Omega Building Upgrade | 2048 | 7 netherite blocks, Tier 4 in the centre, a nether star bottom-centre |

The recipes only exist when Sophisticated Backpacks is installed.

</div>

### Sophisticated Backpacks integration

<div class="spoiler">

#### Building Upgrade

Put a **Building Upgrade** into a backpack's upgrade slot. While it is **enabled**, builds take blocks from that backpack before your inventory. The tier sets **how many blocks one build may take from your backpacks**: 32, 64, 128, 256 or 2048 (Omega). It does **not** raise your power-level limits (reach, blocks per axis, blocks placed at once); those still apply. Anything above the tier limit comes from your inventory.

- **One per backpack** (*"Only one building upgrade can be installed per backpack"*); you can swap it for another tier directly.
- **Several backpacks:** all backpacks you carry with an enabled upgrade supply blocks; the limit is the highest tier among them.
- **Where backpacks count:** main inventory, offhand, the chest slot, and worn backpacks in **Curios** (Forge, NeoForge), **Trinkets** or **Accessories** slots, as far as Sophisticated Backpacks itself supports them.
- **Matching:** a backpack stack must be the same item with the same data as the block you build with.
- **Settings tab:** the upgrade has a tab in the backpack window with an **Enabled / Disabled** button and *"Tier N - up to M blocks"*. A disabled upgrade supplies nothing.
- **HUD:** the block counts on screen include the blocks in your backpacks (Player Settings and HUD).
- **Tooltip:** *"Place up to N blocks at once from backpack inventory"*.

#### Tool Swapper

Survival mass breaking also uses the tools stored in a backpack that has an **enabled Tool Swapper or Advanced Tool Swapper** upgrade (not set to "no swap"). The Advanced Tool Swapper's filter is respected. Durability is taken from the tool in the backpack.

#### Where the integration exists

| Loader | Minecraft versions with integration |
|---|---|
| NeoForge | every NeoForge version up to 26.3 (not yet 26.4 or 26.4.1): 1.20.4, 1.21/1.21.1, 1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11, 26.1/26.1.1, 26.1.2, 26.2, 26.3, and 1.20.1 through the Forge jar |
| Forge | 1.16.3, 1.16.4, 1.16.5, 1.17.1, 1.18, 1.18.1, 1.18.2, 1.19/1.19.1, 1.19.2, 1.20.1 |
| Fabric (unofficial Fabric port of Sophisticated Backpacks) | 1.19.2, 1.19.4 (beta builds), 1.20.1, 1.20.4, 1.21.1 |

Everywhere else (for example Fabric 1.21.4 or Forge 1.20.4 and newer) there is no Sophisticated Backpacks build for that loader, and the mod runs **standalone**. Minecraft 26.4 and 26.4.1: not yet, on any loader, because Sophisticated Backpacks has no 26.4 build.

#### Without Sophisticated Backpacks

Everything else works. The five Building Upgrade items still exist (so worlds and item lists stay intact) but are inert placeholders without recipes and without any effect. Nothing is read from backpacks and mass breaking only uses your own tools.

</div>

### Player Settings and HUD

<div class="spoiler">

#### Player Settings screen

Open it with the button at the top left of the radial menu or the key *Open Player Settings* (unbound by default). Switches are ON/OFF buttons, numbers are sliders (arrow keys move one step). Changes apply at once; **Done** or Escape saves them to your client config; **Reset to Defaults** restores all values. Every setting has a tooltip.

| Setting | Default | Range | What it does |
|---|---|---|---|
| **Visuals** | | | |
| Block Previews | ON | | Show ghost blocks while building. |
| Previews Only When Building | ON | | Only show previews while you use a build mode. |
| Mini Block Preview | ON | | Small block inside each preview to show its rotation (same as the radial toggle). |
| Max Block Previews | 4096 blocks | 0 - 100000 (0 = outline only) | Above this many blocks only the outline is drawn. |
| Appear Animation | 5 ticks | 0 - 100 (0 = off) | How long a placed block takes to appear. |
| Break Animation | 10 ticks | 0 - 100 (0 = off) | Length of the break animation. |
| Preview Scale | 25% | 5% - 100% | Size of the ghost blocks. |
| **Performance** | | | |
| Preview Distance | 64 blocks | 16 - 256 | No individual previews beyond this distance. |
| Update Throttling | ON | | Skip preview calculations while you do not move. |
| Max Mini Previews | 4096 blocks | 0 - 100000 (0 = no limit) | Maximum number of mini block previews. |
| **Gameplay** | | | |
| Balanced Breaking | ON | | Singleplayer and LAN worlds you host: mass breaking and survival replace cost more durability and hunger and have a cooldown that grows with the mined blocks (Survival rules). In these worlds this toggle alone decides; on a dedicated server only the server config decides. |

#### HUD

- **While building:** outline and ghost blocks; `N blocks (W x D x H)` above the hotbar; the hint *Left-click to cancel, Right-click to place* (or *Left-click to break, Right-click to cancel*); the list of needed blocks at the left edge (`5x Stone`).
- **Next to the crosshair (placing):** the blocks the build uses with their counts; **red counts** for missing blocks. In Creative only when a build uses more than one block type.
- **Next to the crosshair (Survival breaking):** the tools that will be used with how many blocks each, a barrier icon with the number of blocks that cannot be broken, and the estimated time `~X s`.
- **Below the crosshair:** the mining countdown *"Breaking N blocks in X s"* / *"Replacing N blocks in X s"* with a red progress bar.
- **Below the break countdown (balanced breaking):** *"Balanced breaking: cooldown X s"* while the cooldown runs. If an operation is refused, the same text (or *"too hungry"*) appears above the hotbar.
- **Bottom right (Survival):** how many of the held block (or of each template of a held Randomizer Bag) you have in your inventory and backpacks, shortened like `11.2k`.
- **Radial menu, bottom right:** your power level; point at it for all current and next-level limits.

</div>

### Configuration

<div class="spoiler">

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

#### Server config

| Option | Default | Range | Meaning |
|---|---|---|---|
| `Validation.allowInSurvival` | true | | Allow the mod in Survival. If false, only Creative players can use it. |
| `Validation.useWhitelist` | false | | Only players in the whitelist may use the mod. |
| `Validation.whitelist` | `["Player1", "Player2"]` | | Player names for the whitelist (not sent to clients). |
| `Validation.maxBlocksPlacedAtOnce` | 10000 | 1 - 100000 | Final server check: larger builds are refused. |
| `Memory.undoStackSize` | 50 | 10 - 200 | Undo (and redo) steps per player. Needs a world restart. |
| `SurvivalBreaking.enabled` | true | | Mass breaking in Survival. |
| `SurvivalBreaking.stopBeforeToolBreaks` | true | | Never use a tool with only 1 use left. |
| `SurvivalBreaking.maxDelayTicks` | 40 | 0 - 1200 | Longest mining delay of one survival break or replace (20 ticks = 1 s). |
| `SurvivalBreaking.exhaustionPerBlock` | 0.005 | 0.0 - 1.0 | Hunger exhaustion per broken block. |
| `SurvivalReplace.enabled` | false | | Replace modes and Quick Replace in Survival (blocks in the way are mined like survival breaking). |
| `BalancedBreaking2.enabled` | true | | Balanced survival breaking for all players of a dedicated server (Survival rules). In singleplayer and on a LAN world you host, only the Player Settings toggle decides. |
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

#### Common config (power level limits)

| Option | Creative | Level 0 | Level 1 | Level 2 | Level 3 | Range |
|---|---|---|---|---|---|---|
| `Reach` | 200 | 0 | 8 | 16 | 32 | 0 - 1000 |
| `MaxBlocksPlacedAtOnce` | 10000 | 128 | 256 | 512 | 2048 | 0 - 100000 |
| `MaxBlocksPerAxis` | 1000 | 8 | 16 | 24 | 32 | 0 - 1000 |
| `MaxMirrorRadius` | 200 | 16 | 32 | 48 | 64 | 0 - 1000 |

A level-0 limit of 0 for blocks placed at once or blocks per axis disables the build modes until the power level is raised.

#### Client config

The eleven Player Settings above: `Visuals.showBlockPreviews`, `onlyShowBlockPreviewsWhenBuilding`, `showMiniBlockPreview`, `maxBlockPreviews`, `appearAnimationLength`, `breakAnimationLength`, `previewScale`, and `Performance.previewRenderDistance`, `enableUpdateThrottling`, `maxMiniBlockPreviews`, and `Gameplay.balancedBreakingEnabled` (default on; applies to singleplayer and LAN worlds you host).

</div>

### Controls and commands

<div class="spoiler">

All keys are in Options > Controls, category **Effortless Building Expanded**.

| Key | Default | Action |
|---|---|---|
| Radial Menu | Left Alt (hold) | Choose build modes, options and actions |
| Modifier Menu | Numpad + | Open or close the Modifier Settings |
| Undo | Ctrl + Z | Undo the last build or break |
| Redo | Ctrl + Y | Redo |
| Activate Previous Build Mode | not bound | Switch back to the previous build mode |
| Toggle Disabled <> Previous Build Mode | not bound | Switch between Disable and your last build mode |
| Open Player Settings | not bound | Open the Player Settings screen |

Mouse: **right-click** places / sets points, **left-click** breaks / cancels a placement, **sneak + right-click** a Randomizer Bag opens it, **mouse wheel** over an Omega bag slot changes its weight.

**Commands** (operator permission level 2):

- `/powerlevel query` - show your power level. `/powerlevel query <player>` - show a player's.
- `/powerlevel set <player> <0-3>` - set a player's power level.

</div>

### Supported versions and compatibility

<div class="spoiler">

One jar per Minecraft version and loader; the file name says both: `effortlessbuildingexpanded-<loader>-<minecraft>-<version>.jar`, where the version is 7.0.0 for every jar of every Minecraft version and loader. Install it on the client **and** the server; since 5.1.0 they need the same version. Up to 5.2.0 the mod was called Sophisticated Building, with mod id `sophisticatedbuilding` and jars named `sophisticatedbuilding-<loader>-<minecraft>-<version>.jar`; remove the old jar when you install 6.0.0. Worlds, player data and configs of older versions are migrated automatically (see Configuration).

| Minecraft | Fabric | NeoForge | Forge | Backpacks integration | Java |
|---|---|---|---|---|---|
| 26.4.1 | yes | yes | yes | not yet | 25 |
| 26.4 | yes | yes | yes | not yet | 25 |
| 26.3 | yes | yes | yes | NeoForge | 25 |
| 26.2 | yes | yes | yes | NeoForge | 25 |
| 26.1.2 | yes (jar for 26.1 - 26.1.2) | yes | yes (jar for 26.1 - 26.1.2) | NeoForge | 25 |
| 26.1, 26.1.1 | the 26.1.2 jar | own jar (NeoForge beta builds) | the 26.1.2 jar | NeoForge | 25 |
| 1.21.11, 1.21.10, 1.21.8, 1.21.5, 1.21.4 | yes | yes | yes | NeoForge | 21 |
| 1.21.1 | yes (jar for 1.21 - 1.21.1) | yes (jar for 1.21 - 1.21.1) | yes | Fabric, NeoForge | 21 |
| 1.21 | the 1.21.1 jar | the 1.21.1 jar | own jar | NeoForge | 21 |
| 1.20.4 | yes | yes | yes | Fabric, NeoForge | 17 |
| 1.20.1 | yes | the Forge jar | yes | Fabric, Forge, NeoForge | 17 |
| 1.19.4 | yes | - | yes | Fabric (beta port) | 17 |
| 1.19.2 | yes (jar for 1.19 - 1.19.2) | - | yes | Fabric, Forge | 17 |
| 1.19, 1.19.1 | the 1.19.2 jar | - | own jar for both | Forge | 17 |
| 1.18.2 | yes | - | yes | Forge | 17 |
| 1.18.1, 1.18 | one jar for both | - | one jar each | Forge | 17 |
| 1.17.1 | yes | - | yes | Forge | 16 |
| 1.16.5, 1.16.4 | one jar for both | - | one jar each | Forge | 8 |
| 1.16.3 | yes | - | yes | Forge | 8 |

**Fabric** needs Fabric API. Minimum loader versions are in each file's details; the jar refuses older Sophisticated Backpacks/Core builds at loading with a message naming the version.

#### Version notes

- **NeoForge 26.1 / 26.1.1:** NeoForge only released beta builds; the `neoforge-26.1` jar needs 26.1.0.19-beta or newer. With Sophisticated Backpacks use **Backpacks 26.1-3.25.48 with Core 26.1-1.4.26**: Core 1.4.27 needs NeoForge 26.1.2 and crashes the beta builds when a backpack is opened, so the jar refuses it.
- **Minecraft 1.20.1 on NeoForge:** use the Forge jar (tested on NeoForge 1.20.1-47.1.106).
- **Forge 1.16.3 and 1.16.4 servers:** Forge 34 and 35 do not start on Java 8u321 or newer (with or without this mod); use an older Java 8 for the dedicated server. The Minecraft launcher's own Java 8 is fine.
- **Minecraft 1.16.3 (Forge):** the Sophisticated Backpacks build for 1.16.3 has no Tool Swapper and no upgrade slot checks (a backpack can hold more than one Building Upgrade; it counts once, with its highest enabled tier).
- **Minecraft 1.16.x - 1.18.x (Forge):** one Building Upgrade per backpack is enforced by the upgrade itself; on 1.18.x take the installed one out to change the tier.
- **Minecraft 1.19.4 (Fabric):** the Sophisticated Backpacks Fabric port only has beta builds for 1.19.4 (tested with Backpacks 3.19.5 build 105 and Core 0.5.109).
- **Minecraft 1.21 (Fabric):** the Fabric port has no 1.21 build; the integration works on 1.21.1.
- **Recipes on 1.16.x:** no deepslate or amethyst, so Compressed Cobbled Deepslate uses blackstone and the Diamond and Omega bags use prismarine crystals.
- **Key category:** since Minecraft 1.21.9 the key category id is `key.category.sophisticatedbuilding.main` (custom language packs need the new key; your bindings are kept).

#### Other mods

- **Protection and claim mods:** on NeoForge and Forge every block the mod places or breaks fires the normal place and break events, so claims and protection mods can refuse them (refused blocks are not charged). On Fabric, breaks fire Fabric API's player block break events, so a claim mod listening to them can refuse a break; on Minecraft 1.18 and newer, placements and breaks also ask an installed mod that provides the Common Protection API, so a claim mod that registers a provider is asked for placements too. The Common Protection API needs Java 17, so on the 1.16.x (Java 8) and 1.17.1 (Java 16) Fabric jars only the break event applies; spawn protection, the world border and adventure-mode rules are always respected everywhere.
- **Storage blocks** (shulker boxes, Supplementaries sacks, ...) keep their contents and name when placed by a build.
- **Items that use right-click while you hold them** (for example a wrench) are not blocked: the mod only takes over placement while you hold a block item.
- The mod does not need Create, Flywheel or Ponder; the preview rendering is built in.

#### Known issues

- **Forge:** loading a singleplayer world directly with `--quickPlaySingleplayer` can crash with "Can not retrieve LootModifierManager until resources have loaded once" - a Forge bug that also happens without this mod.
- **Fabric:** the unofficial Sophisticated Backpacks Fabric port logs a harmless `No data fixer registered for` error at start-up.

</div>

### FAQ and troubleshooting

<div class="spoiler">

**Blocks are not taken from my backpack.** Check that the backpack has a Building Upgrade, that it is **Enabled** in its tab, that the blocks in the backpack are exactly the same item with the same data as the ones you build with, and that Sophisticated Backpacks exists for your loader and version (Sophisticated Backpacks integration). Remember the tier limit: a Tier 1 upgrade supplies at most 32 blocks per build.

**The preview does not show.** Make sure you are in a build mode (not Disable) and hold a block or a Randomizer Bag. Check *Block Previews* in the Player Settings. Big builds show only the outline above *Max Block Previews*, and nothing beyond *Preview Distance*. In Survival at power level 0 you have vanilla reach, so aim at a nearby block.

**The radial menu says build modes are disabled.** Your power level allows 0 blocks (a server setting). Use a Reach Upgrade or ask an operator.

**Mass breaking does nothing or skips blocks.** You need an effective tool (in your inventory or a Tool Swapper backpack); tools with 1 use left are not used; protected, unbreakable and tile-entity blocks are skipped; the server may have disabled survival breaking. Use Disable mode for normal mining.

**Mass breaking says "Balanced breaking: cooldown X s" or "too hungry".** Balanced survival breaking is on (on by default since 5.2.0: the server config on a dedicated server, the Balanced Breaking toggle in singleplayer). Wait for the cooldown (it also runs while you are offline) or eat until your food level is above the server's `BalancedBreaking2.minFoodLevel` (7 by default). The server owner can switch it off with `BalancedBreaking2.enabled = false`; in singleplayer, switch off the toggle in the Player Settings. Breaking a single block is never limited.

**My reach upgrades seemed gone after I died.** They are permanent and were never lost; before 5.1.0 the game only showed the old limits until you relogged. Update to 5.1.0 on the client and the server.

**I cannot replace blocks in Survival.** Survival replace is off by default. Ask the server owner to set `SurvivalReplace.enabled = true`.

**Undo did not give my stone back, I got cobblestone.** In Survival, undo mines the blocks like normal mining, so you get their normal drops.

**My config was reset / there is a `.bak` file.** On Fabric a config file with wrong values or unknown keys is corrected automatically and the old version is kept as `effortlessbuildingexpanded-<name>.json.bak`. Compare the two and copy your values back into the valid range.

**What should I send with a bug report?** Minecraft version, loader and its version, the Effortless Building Expanded jar name, Sophisticated Backpacks/Core versions if installed, `logs/latest.log` (and the crash report from `crash-reports/` if the game crashed), and the steps to reproduce. Report issues at <https://github.com/navrelis/EffortlessBuildingSophisticated/issues>.

</div>
