# FAQ and troubleshooting

**Blocks are not taken from my backpack.** Check that the backpack has a Building Upgrade, that it is enabled (Sophisticated Backpacks' own switch for upgrades; the Building Upgrade has no settings tab of its own), that the blocks in the backpack are exactly the same item with the same data as the ones you build with, and that Sophisticated Backpacks exists for your loader and version ([Sophisticated Backpacks integration](Sophisticated-Backpacks)). Remember the tier limit: a Tier 1 upgrade supplies at most 32 blocks per build.

**The preview does not show.** Make sure you are in a build mode (not Disable) and hold a block or a Randomizer Bag. Check *Block Previews* in the Player Settings. Big builds show only the outline above *Max Block Previews*, and nothing beyond *Preview Distance*. In Survival at power level 0 you have vanilla reach, so aim at a nearby block.

**The radial menu says build modes are disabled.** Your power level allows 0 blocks (a server setting). Use a Reach Upgrade or ask an operator.

**Mass breaking does nothing or skips blocks.** You need an effective tool (in your inventory or a Tool Swapper backpack); tools with 1 use left are not used; protected, unbreakable and tile-entity blocks are skipped; the server may have disabled survival breaking. Use Disable mode for normal mining.

**Mass breaking takes a while, or stops with "too hungry".** Balanced survival breaking is on (the server config on a dedicated server, the Balanced Breaking toggle in singleplayer). The blocks break over time, shown as a progress bar (*"Breaking 120 / 512 · 9 s"*); left-click (the break key) cancels it. It is refused or stops when your food level is below the server's `BalancedBreaking2.minFoodLevel` (6 by default): eat and start again. The server owner can switch it off with `BalancedBreaking2.enabled = false` or pick the Casual preset; in singleplayer, switch off the toggle in the Player Settings. Breaking a single block is never limited.

**My reach upgrades seemed gone after I died.** They are permanent and were never lost; before 5.1.0 the game only showed the old limits until you relogged. Update to 5.1.0 on the client and the server.

**I cannot replace blocks in Survival.** Survival replace is on by default, but the Hardcore balance preset and some servers turn it off. Ask the server owner to set `SurvivalReplace.enabled = true`.

**Undo did not give my stone back, I got cobblestone.** In Survival, undo mines the blocks like normal mining, so you get their normal drops.

**My config was reset / there is a `.bak` file.** On Fabric a config file with wrong values or unknown keys is corrected automatically and the old version is kept as `effortlessbuildingexpanded-<name>.json.bak`. Compare the two and copy your values back into the valid range.

**What should I send with a bug report?** Minecraft version, loader and its version, the Effortless Building Expanded jar name, Sophisticated Backpacks/Core versions if installed, `logs/latest.log` (and the crash report from `crash-reports/` if the game crashed), and the steps to reproduce. Report issues at <https://github.com/navrelis/EffortlessBuildingSophisticated/issues>.
