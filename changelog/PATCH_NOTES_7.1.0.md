# 7.1.0 - Minecraft 1.18.1: build wheel redesign, build mode fixes, new art

Entries for the CHANGELOG.md section 7.1.0 ("Changes"):

* **Block limit migration on Fabric.** The old 10,000 block default no longer overwrites the migrated limit when the config is
  read before the player joins (it was migrated too late in singleplayer).
* **[Raise limit] for operators.** The "too many blocks" message offers players who may edit the server config a clickable
  [Raise limit] that prepares `/ebe config set ...` with a larger value; other players are told to ask an admin.
* **Build mode fixes.** A 1 block wide Circle or Ellipse is a line, not empty. Hollow Stairs steeper than 1:1 start on the
  ground. Slope Floor and Diagonal Wall always reach the last click. A hollow Torus is closed when the tube is thicker than the
  ring and a 1x1 Torus is one block. A click past the blocks per axis builds the shortened shape the preview showed.
* **Spiral Staircase.** The treads are rasterised per wedge, reach the centre post in one piece at every size and no longer
  leave floating blocks.
* **New build mode wheel.** The Modern look is the default, with presets (including Classic) and per-part options in the client
  config `Wheel` section and the settings screen: background, shape, icons, labels and highlight.
  The glass background has no blur on this Minecraft version (a stronger tint instead).
* **New art.** Redrawn GUI icons, widgets, modifier panels, dark randomizer bag screens and upgrade plates in the Modern style,
  four button icon variants (`Wheel.buttonIcons` a-d) and four shaded mode icon variants (`Wheel.modeIcons`), a redrawn Spiral
  Staircase icon. The randomizer bag items and compressed block textures keep their 7.0.0 art (Modern v1 bag items).
* **Building Upgrade (Forge).** The settings tab of the Building Upgrade in the Sophisticated Backpacks screen is removed (the upgrade
  itself is unchanged).
* Fixed a crash on NeoForge and Forge when starting with a config file from an older version (new wheel and icon options were missing).
