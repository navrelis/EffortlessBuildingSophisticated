<p style="text-align: center;"><img src="IMAGE: title.png" alt="Effortless Building Expanded" width="832"></p>
<p style="text-align: center;"><a href="https://discord.gg/VtxfC6mAq9"><img src="IMAGE: button-discord.png" alt="Discord" width="256"></a> <a href="https://effortlessbuilding-expanded.pages.dev"><img src="IMAGE: button-wiki.png" alt="Wiki Page" width="256"></a></p>

![Effortless Building Expanded 7.0.0 for Fabric, NeoForge and Forge, Minecraft 1.16.3 to 26.3](IMAGE: out/01-hero.png)

![Why Expanded is better: measured against the original Effortless Building](IMAGE: out/13-why-expanded.png)

**A building QoL mod that makes building faster and easier: 20 build modes, mirror, array and radial copies, undo/redo, survival mass breaking and Sophisticated Backpacks support.**

Based on [Effortless Building](https://www.curseforge.com/minecraft/mc-mods/effortless-building) by Requios. Formerly Effortless Building Remastered and Sophisticated Building; mod id is now `effortlessbuildingexpanded` (from `effortlessbuildingremastered` and `sophisticatedbuilding`); worlds, items, player data and configs carry over automatically.

**For pack makers and addon authors:** the mod id changed to `effortlessbuildingexpanded`. Update recipes, tags, loot tables, datapacks, quests, KubeJS scripts and commands that use `effortlessbuildingremastered:` (or the older `sophisticatedbuilding:`).

Pick a build mode, click two or three points, check the live preview, and a whole line, wall, floor, cube, circle, sphere, pyramid, cone or natural-looking hill is placed at once. Mirror, radial-mirror and array your builds, swap blocks with replace modes, and undo anything with Ctrl+Z.

![Quick start in 5 steps, the radial menu and the live preview](IMAGE: out/02-quick-start.png)

To get back to plain vanilla placing and mining, choose **Disable** in the radial menu. The game always starts in Disable mode. With a build mode active, **left-clicks break in the same shape**: set the points with left-clicks, the last one breaks everything in the outline, right-click cancels.

![The 15 build modes](IMAGE: out/03-build-modes.png)

- **One click:** Disable and Single. **Two clicks:** Line, Wall, Floor, Circle. **Three clicks:** the rest: start, a point at the same height (the base), then the height.
- **Filling:** Filled or Hollow for Wall, Floor, Diagonal Wall, Circle, Cylinder, Sphere, Pyramid, Cone and Terrain Mound; the Cube also has Skeleton (twelve edges).
- **Line Thickness** 1, 3 or 5 for Line and Diagonal Line. **Start Point** Corner or Middle for Circle, Cylinder, Sphere, Cone and Terrain Mound. **Raised Edge** Short or Long for Slope Floor.

![Terrain Mound: Mound, Slope, Flat, Mountain and Wall](IMAGE: out/04-terrain.png)

![Modifiers: Mirror, Array and Radial Mirror](IMAGE: out/05-modifiers.png)

Copies count towards *max blocks placed at once*, and in Survival every copy costs its item. Mirror and Radial Mirror only copy blocks within their **radius** (default 10 and 20).

![Replace modes and Quick Replace](IMAGE: out/06-replace.png)

When a build places one of these onto the same block, it **merges** one step for one item instead of being skipped: slab to double slab, one more candle, sea pickle, turtle egg, snow layer or pink petal.

![Survival rules and balanced survival breaking](IMAGE: out/07-survival.png)

- **Which items are used:** first your backpacks (with an enabled Building Upgrade, up to its tier), then the stack in your hand, then the rest of your inventory.
- **Mass breaking** (on by default): the first effective tool from your main hand, hotbar, inventory, offhand or a Tool Swapper backpack. Protected and unbreakable blocks are skipped. The mining delay is at most 2 seconds by default.
- **Survival replace** is off by default (`SurvivalReplace.enabled`).
- **Balanced breaking:** every mined block costs 2 durability instead of 1 and more hunger; an operation is refused while your food level is below 7. The cooldown is 2 s plus 43 ms per counted block, at most 90 s, in real time. On a dedicated server `BalancedBreaking2.enabled` decides; in singleplayer and on a LAN world you host, your **Balanced Breaking** toggle in the Player Settings decides.
- **Undo and redo:** the server keeps the last 50 actions per player. Undoing a build mines the blocks and gives you their drops; undoing a break places them back and costs their items.

![Items: Randomizer Bags, Reach Upgrades with the power levels, compressed blocks](IMAGE: out/08-items.png)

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

![Sophisticated Backpacks integration: Building Upgrade tiers and the upgrade tab](IMAGE: out/09-backpacks.png)

| Building Upgrade | Recipe |
|---|---|
| Tier 1 | 8 Compressed Dirt around a Sophisticated Backpacks Upgrade Base |
| Tier 2 | 8 Compressed Cobblestone around Tier 1 |
| Tier 3 | 8 Compressed Sand around Tier 2 |
| Tier 4 | 8 Compressed Cobbled Deepslate around Tier 3 |
| Omega | 7 netherite blocks, Tier 4 in the centre, a nether star bottom-centre |

One Building Upgrade per backpack. With several backpacks, the limit is the highest tier among them. The tier does not raise your power-level limits. The recipes only exist when [Sophisticated Backpacks](https://www.curseforge.com/minecraft/mc-mods/sophisticated-backpacks) is installed; without it the five items are inert placeholders.

![Player Settings and HUD](IMAGE: out/10-settings.png)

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
| `Memory.undoStackSize` | 50 | Undo and redo steps per player (10 - 200). |
| `SurvivalBreaking.enabled` | true | Mass breaking in Survival. |
| `SurvivalBreaking.maxDelayTicks` | 40 | Longest mining delay (20 ticks = 1 s). |
| `SurvivalReplace.enabled` | false | Replace modes and Quick Replace in Survival. |
| `BalancedBreaking2.enabled` | true | Balanced survival breaking on a dedicated server. |
| `BalancedBreaking2.durabilityMultiplier` | 2 | Durability uses per mined block (1 - 20). |
| `BalancedBreaking2.minFoodLevel` | 7 | Refused while the food level is below this (0 = never). |
| `BalancedBreaking2.cooldownBaseSeconds` / `cooldownMillisPerBlock` / `cooldownMaxSeconds` | 2 / 43 / 90 | The cooldown formula. |

The common config holds `Reach`, `MaxBlocksPlacedAtOnce`, `MaxBlocksPerAxis` and `MaxMirrorRadius` for Creative and levels 0 to 3; keep the client's and the server's copy the same. **Upgrading from Sophisticated Building (5.2.0 and older):** each old `sophisticatedbuilding-<type>` config file is copied once to the new name on the first start.

![Supported versions: Minecraft 1.16.3 to 26.3 on Fabric, NeoForge and Forge](IMAGE: out/11-versions.png)

One jar per Minecraft version and loader: `effortlessbuildingexpanded-<loader>-<minecraft>-7.0.0.jar`. Install it on the client **and** the server. Remove the old `effortlessbuildingremastered` or `sophisticatedbuilding` jar when you install 7.0.0.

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

![Credits: based on Effortless Building by Requios](IMAGE: out/12-credits.png)

Original mod: <https://www.curseforge.com/minecraft/mc-mods/effortless-building> (CurseForge project ID 302113). Source code of this fork (LGPL-3.0-only): <https://github.com/navrelis/EffortlessBuildingSophisticated>

[![BisectHosting Game Server](https://media.forgecdn.net/attachments/2340/970/spec_nytheria_promobanner-png.png)](https://www.bisecthosting.com/OBCR)
