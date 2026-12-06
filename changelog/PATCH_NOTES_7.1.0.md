# 7.1.0 - Minecraft 1.21.11

Entries for the CHANGELOG.md section 7.1.0 ("Changes"):

* **New build mode wheel ("Modern").** The radial wheel has a new default look with category colours, segment hairlines and
  hover highlights, plus Modern variants (flat, soft, compact), further presets and the old Classic look, chosen with
  `Wheel.preset` in the client config. Every part (background, ring, buttons, icons, text, palette) can also be set on its own.
  No action bar text is shown behind the wheel, and the outside label sits on a dark backing clear of the ring.
* **New GUI art.** New icons, widgets, modifier panels and dark randomizer bag screens in the Modern style. The 7.0.0 mode art is
  kept as the Classic wheel icon style, the compressed block textures are the 7.0.0 art again, and the randomizer bag items
  have a new look.
* **Four button icon variants (A-D)** (`Wheel.buttonIcons`, default A) and **four shaded wheel mode icon variants (A-D)**
  (`Wheel.modeIcons`, default A Colour, or `glyphs`); the spiral staircase icon is redrawn as wedge steps around a post.
* **Config migration before the join.** The block limit migration of 7.0.0 now also runs before the first player joins on
  Fabric, so a stale 10,000 limit no longer overwrites the new default in singleplayer. A player who is an operator gets a
  clickable **[Raise limit]** in the message when a build has too many blocks.
* **Build mode fixes.** A 1 block wide circle or ellipse is a line instead of empty. Hollow stairs steeper than 1:1 start on the
  ground. Slope floor and diagonal wall always reach the last click. A hollow torus is closed when the tube is thicker than the
  ring, and a 1x1 torus is one block. A click past the blocks per axis builds the shortened shape shown in the preview.
* **Spiral Staircase.** The treads are rasterised per wedge, reach the centre post in one piece at every size and no longer
  leave floating blocks.
* **Sophisticated Backpacks.** The Building Upgrade no longer adds its own settings tab to the backpack screen.
* Fixed a crash on NeoForge and Forge when starting with a config file from an older version (new wheel and icon options were missing).
