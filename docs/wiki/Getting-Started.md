# Getting started

### Quick start in 5 steps

1. **Hold a block** (for example a stack of stone) in your main hand.
2. **Hold Left Alt** to open the radial menu, point at **Line** and release the key (or click).
3. **Right-click** the block where the line should start. Move the crosshair: a white outline and ghost blocks show the line.
4. **Right-click again** to place the whole line. Left-click instead cancels it.
5. Made a mistake? **Ctrl+Z** undoes the last build, **Ctrl+Y** redoes it.

To get back to plain vanilla placing and mining, choose **Disable** in the radial menu. The game always starts in Disable mode.

### The radial menu

Hold **Left Alt** (key *Radial Menu*) to open it; it stays open while you hold the key and does not pause the game. Point at an entry and click it or release the key. A soft click confirms the choice, and the new mode's name appears above the hotbar.

- **The ring:** the 20 build modes, grouped by colour (basic, diagonal, circular, roof, terrain). Pointing at a mode shows its name (by default in the middle of the wheel, with a large icon and its category) and, where it has one, a description. Since 7.1.0 the wheel looks different by default (the *Modern* theme); theme, background, button shape, icons, name position and highlight are settings, see [The build mode wheel](Player-Settings-and-HUD#the-build-mode-wheel).
- **Left side, top:** *Open Player Settings*.
- **Left side, middle row:** *Redo*, *Undo*, *Open Modifier Settings*, *Mini Block Preview* (on/off) and, when you may replace blocks, *Protect Tile Entities* (on/off).
- **Left side, bottom row** (only when you may replace blocks): *Replace Only Air*, *Replace Blocks And Air*, *Replace Only Blocks*, *Filter By Offhand*.
- **Right side:** the options of the current build mode, one labelled row per option; the active choice is highlighted.
- **Bottom right:** your **Power Level** (or *Creative*). Point at it to see your current limits and those of the next level.

You "may replace blocks" in Creative, and in Survival only when the server has enabled survival replace (on by default; the Hardcore preset turns it off). Opening the menu does not cancel a build you have started; choosing a different mode does.

### Placing

Hold a **block** or a **Randomizer Bag** in your main hand, pick a build mode and right-click the points. While you build you see:

- a white **outline** and semi-transparent **ghost blocks**,
- the **block count and size** above the hotbar, for example `5 blocks (5x1x1)` (width x depth x height),
- the hint *Left-click to cancel, Right-click to place*,
- a list of the blocks needed at the left edge of the screen (for example `5x Stone`).

![Line preview with outline, ghost blocks and block count](https://media.forgecdn.net/attachments/2343/777/02-line-preview-png.png)

The first click must hit a block; clicking into the air starts nothing. Holding the right mouse button repeats the click every 4 ticks (every tick with the *Fast* build speed).

### Breaking

With a build mode active, **left-clicks** break in the same shape: set the points with left-clicks, the last one breaks everything in the outline, right-click cancels. In Creative this is instant; in Survival it follows the survival rules in [Survival rules](Survival-Rules). While a build mode is active, the mod handles mining instead of vanilla (in Creative, and in Survival while survival breaking is enabled). Switch to **Disable** for normal mining.

### Cancelling

A build or break in progress is cancelled when you left-click while placing (or right-click while breaking), right-click an interactive block such as a chest or door without sneaking, open any screen other than the radial menu, or choose another build mode. A short sound confirms it.

### Previews

- Blocks that cannot be placed (missing items, a block in the way in Survival) or broken (no suitable tool, unbreakable, protected) get a grey checkered outline and are skipped.
- The **mini block preview** draws a small block inside each ghost block so you can see its rotation (radial menu or Player Settings).
- For performance, ghost blocks are drawn only up to *Max Block Previews* (4096) and within *Preview Distance* (64 blocks); the outline is always drawn.
