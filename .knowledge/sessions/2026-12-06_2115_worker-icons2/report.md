# icons2: design variants for side/option button icons and widgets (mc/1.21.1)
## Status: IN PROGRESS (first WIP commit; smoke run 1 running in the background, not yet looked at)
- Done so far: generator make_variants.py (4 variants a-d over one glyph set, volume glyphs redrawn: wall/cube fill,
  thickness, raised edge, block anchor, terrain, noise, caps), textures in gui/variants/<v>/{icons,widgets,create_icons}.png,
  selector = client config wheel.buttonIcons (a-d, also in the player settings screen), smoke check
  client.button_icon_variants + icons_<v>_widgets shots. Sheet previews sheet-<v>.png reviewed once (pass 0).
- Left: in-game critique passes 1 and 2 per variant, fabric test + runSmokeClient, neoforge build, contact sheet,
  comparison table and recommendation, gui/{icons,widgets,create_icons,building_icons}.png = recommended variant.
- Unverified: everything in game (no smoke result read yet). Background task br4sv8eba (runSmokeClient) still running.
