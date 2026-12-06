# icons2: design variants for side/option button icons and widgets (mc/1.21.1)
## Status: IN PROGRESS (first WIP commit; smoke run 1 running in the background, not yet looked at)
- Done so far: generator make_variants.py (4 variants a-d over one glyph set, volume glyphs redrawn: wall/cube fill,
  thickness, raised edge, block anchor, terrain, noise, caps), textures in gui/variants/<v>/{icons,widgets,create_icons}.png,
  selector = client config wheel.buttonIcons (a-d, also in the player settings screen), smoke check
  client.button_icon_variants + icons_<v>_widgets shots. Sheet previews sheet-<v>.png reviewed once (pass 0).
- Left: in-game critique passes 1 and 2 per variant, fabric test + runSmokeClient, neoforge build, contact sheet,
  comparison table and recommendation, gui/{icons,widgets,create_icons,building_icons}.png = recommended variant.
- Unverified: everything in game (no smoke result read yet). Background task br4sv8eba (runSmokeClient) still running.
- Pass 1 (smoke run 1, PASSED 31 checks, shots looked at): D too dull and its skeleton cube faint -> brighter base,
  bevel only on shapes >= 2 px, darker outline; hollow wall hole had inner faces that read as a dot -> clean hole;
  widget shots moved to the Mirror entry (the only place widgets.png buttons are drawn). Smoke run 2 (b8g7se6fq)
  running in the background, not yet looked at.
- Pass 2 (smoke run 2, PASSED 31 checks, shots looked at): mountain caps along the ridge read as noise in B/C/D ->
  cap only at each summit; all else clear at scale 2. gui/{icons,widgets,create_icons,building_icons}.png now = variant a.
  Final validation (bjvsldij1: fabric test + runSmokeClient, then neoforge build) running, not yet read.
