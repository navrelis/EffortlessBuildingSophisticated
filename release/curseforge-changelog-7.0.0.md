# Effortless Building Expanded 7.0.0

**Effortless Building Remastered is now Effortless Building Expanded.** It is the same mod (a fork of Effortless
Building by Requios), with five new build modes, a rewritten Terrain Mound, many shape fixes, a much tougher server
side and a cheaper preview. All files of every Minecraft version and loader are now 7.0.0.

## Changes

- **New name and mod id.** Effortless Building Remastered is now **Effortless Building Expanded**, and the mod id changed from
  `effortlessbuildingremastered` to `effortlessbuildingexpanded`. Your worlds, items, player data and configs (also from
  `sophisticatedbuilding`) are migrated automatically.
- **For pack makers and addon authors:** update recipes, tags, loot tables, datapacks, quests, KubeJS scripts and commands from
  `effortlessbuildingremastered:` (or `sophisticatedbuilding:`) to `effortlessbuildingexpanded:`.
- **New build modes**, each with a live preview:
  - **Dome** - the upper half of an ellipsoid; filled, or a hollow shell open at the bottom.
  - **Torus** - a flat ring; filled or a hollow pipe.
  - **Arch** - an upright half ellipse; the Line Thickness option sets its depth.
  - **Stairs** - a staircase between two corners up to the height you click.
  - **Spiral Staircase** - a turning staircase with an optional central pillar.
  - **Cylinder: Top and Bottom** option - a hollow cylinder can now have closed ends.
- **Terrain Mound rewritten.** Smooth, natural hills; Hollow is a closed skin without holes; the terrain never rises
  above the height you clicked; Slope and Wall take their direction from your clicks, not from the camera.
- **Shape fixes.** Hollow Cone, Pyramid, Sphere and Circle no longer leak; Sphere is a real ellipsoid; the cone tip is
  centred; Slope Floor ignores the Line Thickness option.
- **Security.** The server now checks that the placed block matches the item and that you hold it; operator-only blocks
  need operator rights; build packets are size-limited; build, break, undo and redo requests are rate limited (server
  config `maxRequestsPerSecond`, default 30); only one survival break can be pending; the modifier list from the
  client is sanitized; an overflow in the reach check is fixed.
- **Fixes.** The randomizer bag no longer charges twice; delayed builds no longer land in another dimension; breaking
  ice works; a new build clears the redo stack; creative undo keeps chest and sign contents.
- **Faster preview.** The preview is recalculated only when something changes, about twice as cheap.

## More to come in 7.0.0

Still in progress and not in the first files: a compact, secure build packet and in-game server config (`/ebr config`).

## Good to know

- **Clients and servers must both run 7.0.0 (new network protocol).**
- Jar names: `effortlessbuildingexpanded-<loader>-<minecraft>-7.0.0.jar`.
- Wiki: https://effortlessbuilding-expanded.pages.dev (the old address redirects).

Full changelog: https://github.com/navrelis/EffortlessBuildingSophisticated/blob/main/CHANGELOG.md
