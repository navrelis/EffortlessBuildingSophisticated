# What's new in 7.1.0

Every jar of every Minecraft version and loader is now 7.1.0. It is a client-side and build-mode update: the new wheel, new art and fixes. Install it on the client and the server like every version.

### New build mode wheel

- The radial wheel has a new default look, **Modern**, with category colours, segment hairlines and hover highlights.
- Themes: Modern, Modern Flat, Modern Soft, Modern Compact, Classic (the 7.0.0 look), Minimal, Glass and High Contrast (`Wheel.preset`).
- Every part (background, button shape, icons, mode name, highlight) can be set on its own, in the client config and in the Player Settings screen.
- Button icon variants A to D (`Wheel.buttonIcons`, default A) and mode icon variants Glyphs and A to D (`Wheel.modeIcons`, default A).
- No action bar text is shown behind the wheel, and the label outside the ring sits on a dark backing.
- All options, defaults and the themes: [The build mode wheel](Player-Settings-and-HUD#the-build-mode-wheel) and [Configuration](Configuration#client-config).

### New art

New icons, widgets, modifier panels and dark Randomizer Bag screens in the Modern style, and a new look for the Randomizer Bag items ([Items and recipes](Items-and-Recipes)). The 7.0.0 mode art stays as the Classic icon style; the compressed block textures are the 7.0.0 art again.

### Build mode fixes

- A 1 block wide Circle or Ellipse is a line instead of empty.
- Hollow Stairs steeper than 1:1 start on the ground.
- Slope Floor and Diagonal Wall always reach the last click.
- A hollow Torus is closed when the tube is thicker than the ring; a 1x1 Torus is one block.
- A click past the blocks per axis builds the shortened shape shown in the preview.
- **Spiral Staircase:** the icon is redrawn, and the treads are rasterised per wedge, reach the centre post in one piece at every size and leave no floating blocks ([Build modes](Build-Modes)).

### Block limit

The block limit migration of 7.0.0 now also runs before the first player joins on Fabric, so a stale 10,000 limit no longer overwrites the new default in singleplayer. When a build is over the limit, a player who may edit the server config gets a clickable **[Raise limit]** in the message (it prepares the `/ebe config set` command), other players are told to ask an admin ([Configuration](Configuration), [Power level and reach](Power-Level-and-Reach)).

### Sophisticated Backpacks

The Building Upgrade no longer adds its own settings tab to the backpack screen; the upgrade itself is unchanged ([Sophisticated Backpacks integration](Sophisticated-Backpacks)). Versions and loaders without Sophisticated Backpacks support have nothing to remove.

### Per Minecraft version

- **1.16.3 to 1.20.4:** the glass wheel background has no blur there; it gets a stronger tint instead. Everything else is the same.
- **1.16.3 to 1.18.2:** the settings tab is removed on Forge, the only loader of these versions with Sophisticated Backpacks support.

The full list of every version is in the changelog on [CurseForge](https://www.curseforge.com/minecraft/mc-mods/effortlessbuilding-expanded).
