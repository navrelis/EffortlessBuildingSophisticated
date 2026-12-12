**Minecraft 26.4 is now supported on Fabric, NeoForge and Forge, for now without the Sophisticated Backpacks integration (Backpacks has no 26.4 build yet).**

# Effortless Building Expanded 7.1.0

**A new build mode wheel, new GUI art and a round of build mode fixes.** All files of every Minecraft version and loader
are now 7.1.0.

## Changes

- **New build mode wheel ("Modern").** The radial wheel has a new default look with category colours, segment hairlines
  and hover highlights, plus Modern variants (flat, soft, compact), further presets and the old Classic look, chosen with
  `Wheel.preset` in the client config. Every part (background, ring, buttons, icons, text, palette) can also be set on its
  own, in the client config and in the settings screen. No action bar text is shown behind the wheel, and the outside
  label sits on a dark backing clear of the ring.
- **New GUI art.** New icons, widgets, modifier panels and dark randomizer bag screens in the Modern style. The 7.0.0 mode
  art is kept as the Classic wheel icon style, the compressed block textures are the 7.0.0 art again, and the
  randomizer bag items have a new look.
- **Icon variants.** Four button icon variants A-D (`Wheel.buttonIcons`, default A) and four shaded wheel mode icon
  variants A-D (`Wheel.modeIcons`, default A Colour, or `glyphs`). The Spiral Staircase icon is redrawn as wedge steps
  around a post.
- **Block limit migration before the join.** The 7.0.0 migration of the old 10,000 block limit now also runs before the
  first player joins on Fabric, so a stale limit no longer overwrites the new default in singleplayer. Players who may
  edit the server config get a clickable **[Raise limit]** in the "too many blocks" message; other players are told to
  ask an admin.
- **Build mode fixes.**
  - A 1 block wide Circle or Ellipse is a line instead of empty.
  - Hollow Stairs steeper than 1:1 start on the ground.
  - Slope Floor and Diagonal Wall always reach the last click.
  - A hollow Torus is closed when the tube is thicker than the ring, and a 1x1 Torus is one block.
  - A click past the blocks per axis builds the shortened shape shown in the preview.
- **Spiral Staircase.** The treads are rasterised per wedge, reach the centre post in one piece at every size and no
  longer leave floating blocks.
- **Sophisticated Backpacks.** The Building Upgrade no longer adds its own settings tab to the backpack screen (the upgrade
  itself is unchanged).
- Fixed a crash on NeoForge and Forge when starting with a config file from an older version (new wheel and icon options were missing).

## Good to know

- **Minecraft versions before 1.20.5** (1.16.3 to 1.20.4): the glass wheel background has no blur there; it gets a stronger
  tint instead. Everything else is the same.
- **1.16.3 to 1.18.2:** the Building Upgrade settings tab is removed on Forge, the only loader there with Sophisticated
  Backpacks support. Versions and loaders without Sophisticated Backpacks support have nothing to remove.
- Jar names: `effortlessbuildingexpanded-<loader>-<minecraft>-7.1.0.jar`.
- Wiki: https://effortlessbuilding-expanded.pages.dev

Full changelog: https://github.com/navrelis/EffortlessBuildingSophisticated/blob/main/CHANGELOG.md
