<p style="text-align:center"><img src="https://media.forgecdn.net/attachments/2347/50/title-png.png" alt="Effortless Building Expanded"></p>
<p style="text-align:center"><a href="https://discord.gg/VtxfC6mAq9"><img src="https://media.forgecdn.net/attachments/2347/51/button-discord-png.png" alt="Discord"></a> <a href="https://effortlessbuilding-expanded.pages.dev/"><img src="https://media.forgecdn.net/attachments/2347/49/button-wiki-png.png" alt="Wiki Page"></a></p>

![Effortless Building Expanded 7.1.0 for Fabric, NeoForge and Forge, Minecraft 1.16.3 to 26.4.1](https://media.forgecdn.net/attachments/2385/938/01-hero-png.png)

![Why Expanded is better: measured on 7.1.0, Minecraft 1.21.1, against the original Effortless Building](https://media.forgecdn.net/attachments/2385/940/13-why-expanded-png.png)

[![BisectHosting Game Server](https://media.forgecdn.net/attachments/2353/226/promo-png.png)](https://www.bisecthosting.com/OBCR)

**A building QoL mod that makes building faster and easier: 20 build modes, mirror, array and radial copies, undo/redo, survival mass breaking and Sophisticated Backpacks support.**

Based on [Effortless Building](https://www.curseforge.com/minecraft/mc-mods/effortless-building) by Requios. Formerly Effortless Building Remastered and Sophisticated Building; mod id is now `effortlessbuildingexpanded` (from `effortlessbuildingremastered` and `sophisticatedbuilding`); worlds, items, player data and configs carry over automatically.

**For pack makers and addon authors:** the mod id changed to `effortlessbuildingexpanded`. Update recipes, tags, loot tables, datapacks, quests, KubeJS scripts and commands that use `effortlessbuildingremastered:` (or the older `sophisticatedbuilding:`).

Pick a build mode, click two or three points, check the live preview, and a whole line, wall, floor, cube, circle, sphere, pyramid, cone or natural-looking hill is placed at once. Mirror, radial-mirror and array your builds, swap blocks with replace modes, and undo anything with Ctrl+Z.

**New in 7.1.0:** the build mode wheel has a new "Modern" look with category colours, segment hairlines and hover highlights, plus Modern variants (flat, soft, compact), further presets and the old Classic look (`Wheel.preset` in the client config). Background, ring, buttons, icons, text and palette can each be set on their own, in the client config and in the Player Settings; four button icon variants (A-D) and four shaded wheel mode icon variants are included. New icons, widgets, modifier panels and dark Randomizer Bag screens, a redrawn Spiral Staircase and a round of build mode fixes. See the changelog.

![Quick start in 5 steps, the radial menu and the live preview](https://media.forgecdn.net/attachments/2353/181/02-quick-start-png.png)

To get back to plain vanilla placing and mining, choose **Disable** in the radial menu. The game always starts in Disable mode. With a build mode active, **left-clicks break in the same shape**: set the points with left-clicks, the last one breaks everything in the outline, right-click cancels.

![The 20 build modes](https://media.forgecdn.net/attachments/2353/182/03-build-modes-png.png)

**Build modes: clicks and options**

<div class="spoiler">

- **One click:** Disable and Single. **Two clicks:** Line, Wall, Floor, Circle. **Three clicks:** the rest: start, a point at the same height (the base), then the height.
- **Filling:** Filled or Hollow for Wall, Floor, Diagonal Wall, Circle, Cylinder, Sphere, Pyramid, Cone and Terrain Mound; the Cube also has Skeleton (twelve edges).
- **Line Thickness** 1, 3 or 5 for Line and Diagonal Line. **Start Point** Corner or Middle for Circle, Cylinder, Sphere, Cone and Terrain Mound. **Raised Edge** Short or Long for Slope Floor.

</div>

![Terrain Mound: Mound, Slope, Flat, Mountain and Wall](https://media.forgecdn.net/attachments/2353/183/04-terrain-png.png)

![Modifiers: Mirror, Array and Radial Mirror](https://media.forgecdn.net/attachments/2353/184/05-modifiers-png.png)

Copies count towards *max blocks placed at once*, and in Survival every copy costs its item. Mirror and Radial Mirror only copy blocks within their **radius** (default 10 and 20).

![Replace modes and Quick Replace](https://media.forgecdn.net/attachments/2353/185/06-replace-png.png)

When a build places one of these onto the same block, it **merges** one step for one item instead of being skipped: slab to double slab, one more candle, sea pickle, turtle egg, snow layer or pink petal.

![Survival rules and balanced survival breaking](https://media.forgecdn.net/attachments/2353/186/07-survival-png.png)

- **Which items are used:** first your backpacks (with an enabled Building Upgrade, up to its tier), then the stack in your hand, then the rest of your inventory.
- **Mass breaking** (on by default): the first effective tool from your main hand, hotbar, inventory, offhand or a Tool Swapper backpack. Protected and unbreakable blocks are skipped.
- **Progressive breaking:** survival breaking is a job. Blocks are broken one after another, paced by hardness and tool (at most 60 s on Balanced), with a progress bar on the HUD. It stops at the tool's last durability point, when you are hungry, on logout, death, dimension change and protection denial; undo restores what was broken.
- **Balance presets:** the server config `Preset.preset` is `casual`, `balanced` (default), `hardcore` or `custom` and sets the survival limits per level, tool wear, hunger and break speed together. Balanced: reach 8 / 16 / 32 / 48, blocks at once 256 / 512 / 1,024 / 2,048, tool wear x1.5, hunger 0.01 per block, no breaking below 6 food. **Survival replace** is on by default.
- **Undo and redo:** the server keeps the last 50 actions per player. Undoing a build mines the blocks and gives you their drops; undoing a break places them back and costs their items.

![Items: Randomizer Bags, Reach Upgrades with the power levels, compressed blocks](https://media.forgecdn.net/attachments/2353/187/08-items-png.png)

**Items and recipes**

<div class="spoiler">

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

**Sneak + right-click** opens a bag. The blocks are taken from your inventory, not from the bag. In the **Omega** bag, scroll the mouse wheel over a slot to change its weight. On Minecraft 1.16.x the Diamond and Omega bags use prismarine crystals instead of amethyst shards, and Compressed Cobbled Deepslate uses blackstone. In Creative the limits are: reach 200, 100,000 blocks per axis and at once (config range up to 1,000,000), mirror radius 200.

</div>

![Sophisticated Backpacks integration: the Building Upgrade tiers](https://media.forgecdn.net/attachments/2353/188/09-backpacks-png.png)

**Building Upgrade recipes**

<div class="spoiler">

| Building Upgrade | Recipe |
|---|---|
| Tier 1 | 8 Compressed Dirt around a Sophisticated Backpacks Upgrade Base |
| Tier 2 | 8 Compressed Cobblestone around Tier 1 |
| Tier 3 | 8 Compressed Sand around Tier 2 |
| Tier 4 | 8 Compressed Cobbled Deepslate around Tier 3 |
| Omega | 7 netherite blocks, Tier 4 in the centre, a nether star bottom-centre |

One Building Upgrade per backpack. With several backpacks, the limit is the highest tier among them. The recipes only exist when [Sophisticated Backpacks](https://www.curseforge.com/minecraft/mc-mods/sophisticated-backpacks) is installed; without it the five items are inert placeholders.

</div>

![Player Settings and HUD](https://media.forgecdn.net/attachments/2353/190/10-settings-png.png)

**Controls, commands and configuration**

<div class="spoiler">

**Controls and commands**

All keys are in Options, Controls, category **Effortless Building Expanded**.

| Key | Default | Action |
|---|---|---|
| Radial Menu | Left Alt (hold) | Choose build modes, options and actions |
| Modifier Menu | Numpad + | Open or close the Modifier Settings |
| Undo / Redo | Ctrl + Z / Ctrl + Y | Undo or redo the last build or break |
| Activate Previous Build Mode | not bound | Switch back to the previous build mode |
| Toggle Disabled / Previous Build Mode | not bound | Switch between Disable and your last build mode |
| Open Player Settings | not bound | Open the Player Settings screen (also with the wheel button), with the wheel options |

**Commands** (operator permission level 2): `/powerlevel query [player]` shows a power level, `/powerlevel set player level` (level 0 to 3) sets it. `/ebe config list|get|set|reset` edits the server config in game (permission level `Admin.configPermissionLevel`, default 2); a Server Settings screen opens from the Player Settings.

**Configuration**

Config files: `WORLD_FOLDER` is the folder of the world (the server's world folder on a dedicated server). The Client options are also in the Player Settings screen.

- **Client** (your own previews and wheel look):
  - Fabric: `config/effortlessbuildingexpanded-client.json`
  - NeoForge / Forge: `config/effortlessbuildingexpanded-client.toml`
- **Common** (power level limits):
  - Fabric: `config/effortlessbuildingexpanded-common.json`
  - NeoForge / Forge: `config/effortlessbuildingexpanded-common.toml`
- **Server** (rules the server enforces):
  - Fabric: `config/effortlessbuildingexpanded-server.json`
  - NeoForge / Forge: `WORLD_FOLDER/serverconfig/effortlessbuildingexpanded-server.toml`

| Server option | Default | Meaning |
|---|---|---|
| `Validation.allowInSurvival` | true | Allow the mod in Survival. |
| `Validation.useWhitelist` / `whitelist` | false | Only listed players may use the mod. |
| `Preset.preset` | balanced | `casual`, `balanced`, `hardcore` or `custom`; only `custom` reads the single survival options. |
| `Validation.maxBlocksPlacedAtOnce` | 1000000 | Server hard cap; larger builds are refused. |
| `Validation.maxRequestsPerSecond` | 30 | Request rate limit per player. |
| `Memory.undoStackSize` | 50 | Undo and redo steps per player (10 - 200). |
| `Memory.maxBlocksPerTick` | 2048 | Larger place, break, undo and redo operations are applied over several ticks. |
| `Memory.maxUndoBlocks` | 300000 | Undo memory per player; the oldest entries are dropped beyond it. |
| `SurvivalBreaking.enabled` | true | Mass breaking in Survival. |
| `SurvivalReplace.enabled` | true (preset) | Replace modes and Quick Replace in Survival. |
| `Admin.configPermissionLevel` | 2 | Permission level for `/ebe config`. |

| Client option | Default | Meaning |
|---|---|---|
| `Wheel.preset` | modern | The look of the radial wheel: Modern and its variants, further presets, or Classic. |
| `Wheel.background` / `shape` / `icons` / `labels` / `highlight` | from preset | Set one part of the wheel on its own. |
| `Wheel.buttonIcons` | a | Button icon variant A-D. |
| `Wheel.modeIcons` | a | Wheel mode icon variant A-D (or `glyphs`). |

The common config holds `Reach`, `MaxBlocksPlacedAtOnce`, `MaxBlocksPerAxis` and `MaxMirrorRadius` for Creative and levels 0 to 3; keep the client's and the server's copy the same. Worlds, items, player data and configs of 6.x are migrated automatically. **Upgrading from Sophisticated Building (5.2.0 and older):** each old `sophisticatedbuilding-*` config file is copied once to the new name on the first start.

</div>

![Supported versions: Minecraft 1.16.3 to 26.4.1 on Fabric, NeoForge and Forge](https://media.forgecdn.net/attachments/2385/939/11-versions-png.png)

**Version and install notes**

<div class="spoiler">

One jar per Minecraft version and loader: `effortlessbuildingexpanded-LOADER-MCVERSION-7.1.0.jar`. Install it on the client **and** the server (7.x clients and servers must match). Remove the old `effortlessbuildingremastered` or `sophisticatedbuilding` jar when you install 7.1.0.

- **Minecraft 26.4:** Sophisticated Backpacks: not yet, on any loader (Backpacks has no 26.4 build).
- **Minecraft 26.4.1:** Sophisticated Backpacks: not yet, on any loader.
- **NeoForge 26.1 / 26.1.1:** needs NeoForge 26.1.0.19-beta or newer; with Sophisticated Backpacks use Backpacks 26.1-3.25.48 with Core 26.1-1.4.26.
- **Forge 1.16.3 and 1.16.4 servers:** Forge 34 and 35 do not start on Java 8u321 or newer; use an older Java 8 for the dedicated server.
- **Minecraft 1.19.4 (Fabric):** the Sophisticated Backpacks Fabric port only has beta builds. **Minecraft 1.21 (Fabric):** the integration works on 1.21.1.
- **Minecraft 1.16.3 to 1.20.4:** the glass wheel background has no blur there; it gets a stronger tint instead.
- **Protection and claim mods** can refuse placed and broken blocks (refused blocks are not charged); spawn protection, the world border and adventure-mode rules are always respected.

</div>

**FAQ and troubleshooting**

<div class="spoiler">

**Blocks are not taken from my backpack.** Check that the backpack has an enabled Building Upgrade and that the blocks are exactly the same item. A Tier 1 upgrade supplies at most 32 blocks per build.

**The preview does not show.** Make sure you are in a build mode (not Disable) and hold a block or a Randomizer Bag. Check *Block Previews* in the Player Settings. In Survival your reach depends on your power level (8 blocks at level 0 on Balanced), so aim at a nearby block.

**Mass breaking does nothing or skips blocks.** You need an effective tool; tools with 1 use left are not used; protected, unbreakable and tile-entity blocks are skipped. Use Disable mode for normal mining.

**Breaking stops or is refused ("too hungry").** Breaking is paced and stops when your food level is low (below 6 on Balanced) or the tool is at its last durability point. Eat, or ask the server owner to pick another `Preset.preset`; in singleplayer, switch off Balanced Breaking in the Player Settings.

**I cannot replace blocks in Survival.** Replace is on by default; ask the server owner to check `SurvivalReplace.enabled`.

**Undo gave me cobblestone instead of stone.** In Survival, undo mines the blocks like normal mining, so you get their normal drops.

**Bug reports:** Minecraft version, loader, the jar name, Sophisticated Backpacks/Core versions and `logs/latest.log`, at [github.com/navrelis/EffortlessBuildingSophisticated/issues](https://github.com/navrelis/EffortlessBuildingSophisticated/issues).

</div>

## Dependencies

- **Required:** Fabric API on Fabric. Nothing else on NeoForge or Forge.
- **Optional:** [Sophisticated Backpacks](https://www.curseforge.com/minecraft/mc-mods/sophisticated-backpacks) (with Sophisticated Core); on Fabric the unofficial Fabric port. Curios, Trinkets or Accessories for worn backpacks.

![Credits: based on Effortless Building by Requios](https://media.forgecdn.net/attachments/2353/192/12-credits-png.png)

Original mod: [Effortless Building on CurseForge](https://www.curseforge.com/minecraft/mc-mods/effortless-building) (project ID 302113). Source code of this fork (LGPL-3.0-only): [github.com/navrelis/EffortlessBuildingSophisticated](https://github.com/navrelis/EffortlessBuildingSophisticated)
