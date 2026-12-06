# icons2: design variants for side/option button icons and widgets (mc/1.21.1)
## Result: 4 complete variants, selectable, each reviewed on smoke shots twice. Recommendation: A, runner-up C.
| | A Iso ink | B Soft gradient | C Flat shadow | D Pixel bevel |
|---|---|---|---|---|
| Shading | neutral 3-face blocks (white top, grey front, slate side), ink outline | white fronts with top-to-bottom gradient, highlight edge, soft shadow | flat white + category colour, hard drop shadow | bevel (light top/left, dark bottom/right), tinted dark outline |
| Colour | accent only on the marked part | category colour on top/side faces | as the wheel (closest match) | category colour on top/side faces |
| Readable at scale 2 | best: outline holds on world and on the blue selected fill | good; gradient hardly visible at 16 px | good, boldest; flat faces again on thin shapes | fair: bevel is busy on small grids/letters |
| Widgets button | raised key, ink rim, blue hover rim | gradient pill, rounded | flat tile with shadow, solid blue hover | vanilla-like bevel, white hover rim |
| Match to Modern wheel | good (same white, less colour) | good | best | weakest (vanilla-like) |
- Shared by all variants (new glyphs): wall fill = 3x3 block grid vs ring of 8 with a see-through hole; cube fill = solid
  cube vs open-top box with dark inside vs wireframe; thickness = frames 1/3/5 px; raised edge = wedges with the high
  edge in accent; start point = cube with a blue cross at centre/corner; terrain shapes with lit top and shaded flank;
  noise = smooth vs jagged ground; caps = cylinder with lid vs open rim. Flat glyphs (arrows, replace, letters, axes,
  player, sliders) keep the art worker's geometry and get the variant's shading.
## Selector
- Client config `wheel.buttonIcons` = a|b|c|d (default a), also "Button Icons" in the player settings screen. Textures:
  gui/variants/<v>/{icons,widgets,create_icons}.png; gui/{icons,widgets,create_icons,building_icons}.png = variant a.
  Code: AllIcons.variant(file) used by AllIcons, create AllIcons and AllGuiTextures.render; ClientConfig, PlayerSettingsGui,
  en_us.json. After the user picks: delete the other variant folders and the config entry (or keep as an option).
## Changed files
- .knowledge/sessions/2026-12-06_2115_worker-icons2/: make_variants.py (generator), contact_sheet.py, review.py, sheets.py,
  sheet-<v>.png (4x sheets), screenshots/icons_<v>_{undo,terrain,cylinder,widgets}.png, contact-sheet-variants.png.
- common: the java/lang files above, textures gui/variants/**, the 4 base gui textures, smoke: GuiScenarios
  (buttonIconVariants + widget shots in artShowcase), ClientScenarios (check client.button_icon_variants).
- Copies of the contact sheet, sheets and shots: shared notes folder icons2-variants/.
## Evidence
- fabric `gradlew test runSmokeClient` rc=0, "Smoke test finished: PASSED (31 checks, 0 failed)" (smoke3.log, final art).
- neoforge `gradlew build` rc=0 (neoforge.log).
- Pass 0 (sheets): hollow wall/cube unclear, start point marker read as a hole, terrain wall like a boot -> redrawn.
- Pass 1 (smoke 1, in game): D dull, skeleton faint -> brighter base, bevel only on >= 2 px, darker outline; hollow
  wall hole cleaned; widget shots moved to the Mirror entry. Pass 2 (smoke 2): mountain ridge caps noisy -> summit caps.
  Final shots (smoke 3) taken; contact sheet row A looked at after the last fix, B-D rows not re-inspected (texture-only change in one cell).
## Open points
- widgets.png buttons are drawn only in the Mirror / Radial Mirror entries (18 px behind the icons); the big + and <<
  buttons of the modifier screen are code-drawn BoxWidget gradients, not widgets.png. If those are what the user
  dislikes, that is a code change outside this task. Indicators, hotslot and tooltip cells are never drawn by the mod.
- Mode cells of icons.png (rows 1, 5) are untouched: modes are drawn from wheel_icons.png / icons_classic.png.
- Icons not shown in the smoke shots (replace modes, thickness, raised edge, speed, X/Y/Z off, alternate, mini preview,
  sliders) were reviewed on the sheets only, not in game. GUI scale 3/4, forge loaders: not run.
- lang: only en_us got the new key. No background tasks running. Not pushed.

# Task 2: shaded wheel mode icons (20 glyphs), variants a-d
## Status: IN PROGRESS (pass 1 done and committed; smoke run 5 = b8cjv6ihf running in the background, not yet read)
- Done: make_mode_icons.py (3-face / curved shading, ink outline, 4 colour schemes), gui/mode_icons/<v>.png, selector
  client config wheel.modeIcons = glyphs|a|b|c|d (applies while wheel icons = flat; also in player settings), smoke
  check client.mode_icon_variants (modes_<v>_{hover,scale4,small}). Smoke 4 PASSED (32 checks); pass 1 on its shots:
  diagonal line cubes too small, spiral unreadable, mound read as a peak, stairs read as a wedge -> redrawn.
- Left: pass 2 on smoke 5 (incl. scale 4 and small window), neoforge build, contact-sheet-mode-icons.png, recommendation.
- Pass 2 (smoke 5, PASSED 32 checks; hover, scale 4 and small-window shots looked at): all read at scale 2 and 4;
  mound still read as a peak -> rounder profile. Final validation bcufq1ehk (fabric test + smoke, neoforge build) running, not yet read.
