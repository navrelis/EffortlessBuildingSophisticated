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
## Result: 4 complete variants + the current glyphs, selectable, 2 in-game passes each. Recommendation: A, runner-up D.
| | A Colour | B White front | C Steel | D White top |
|---|---|---|---|---|
| Colours | whole solid in the category colour (light top, mid front, dark side) | white front, coloured top, dark coloured side (closest to the current glyphs) | grey/slate body as button variant A, only the lit face coloured | white lit top, coloured front, dark side |
| Category readable | best | good on boxes, weak on round shapes | weakest | good |
| Shape reading at scale 2 | best, even contrast on all 20 | good; white fronts glare, grids lose seams | good but dull on the dark wheel | good; white tops merge on disc/cylinder |
| Match to button variant A | same lighting and outline, more colour | same | exact (neutral faces) | same |
- All variants: ink outline, lit top / mid front / dark side on flat-faced solids, 4-step lighting on round ones (sphere,
  dome, cylinder, cone, torus, mound). Redrawn shapes: stairs = three steps from the front; diagonal line = three
  separate cubes; spiral = treads fanning around a pole, lighter as they rise; circle = lying disc; mound = round hill.
## Selector
- Client config `wheel.modeIcons` = glyphs|a|b|c|d (default a), "Mode Icons" in the player settings. Applies while the
  wheel's icon style is flat (the Modern default); outlined/filled/monochrome/classic draw as before. Textures
  gui/mode_icons/<v>.png (512x16, baked colours); wheel_icons.png, icons_classic.png, button icons, layout untouched.
  Code: RadialMenu.drawModeIcon (one blit), ClientConfig, PlayerSettingsGui, en_us.json.
## Changed files
- This folder: make_mode_icons.py, contact_sheet_modes.py, review_modes.py, modes-<v>.png (4x rows of the 20 glyphs),
  screenshots/modes_<v>_{hover,scale4,small}.png, contact-sheet-mode-icons.png. Copies: shared notes icons2-mode-icons/.
- common: files above, textures gui/mode_icons/*, smoke GuiScenarios.modeIconVariants + check client.mode_icon_variants.
## Evidence
- fabric `gradlew test runSmokeClient` rc=0, "PASSED (32 checks, 0 failed)" (smoke6.log, final art); neoforge `gradlew build` rc=0 (neoforge2.log).
- Pass 0 (sheet): stairs read as a wedge, diagonal line as a bar -> redrawn. Pass 1 (smoke 4, scale 2): diagonal line
  cubes too small, spiral unreadable, mound a peak -> redrawn. Pass 2 (smoke 5: scale 2, scale 4, 640x480 looked at for
  all four): mound still a peak -> round hill. Final (smoke 6): contact sheet row A looked at; B-D not re-inspected
  after the mound change (one cell).
## Open points
- The spiral staircase is the weakest glyph (reads as a fan); a side view was tried and was worse at 16 px.
- Mound and dome have similar outlines; they differ by colour (brown/green), flatter profile and lit cap.
- With modeIcons != glyphs the "flat" icon style no longer takes the palette's icon colour (baked colours), so the
  Classic/High contrast presets that use flat icons show the same baked art. Not checked per preset.
- GUI scale 3, forge loaders: not run. lang: en_us only. No background tasks running. Not pushed.

# Task 3: detail pass on mode icons A (default, variants b-d and the glyph sheet untouched)
## Changed icons (12 of 20) and why
- disabled: ring had single-pixel nubs at the four sides and lit pixels scattered over ring and slash -> clean circle,
  lit upper outer rim, shaded lower outer rim (light from the top left like the solids).
- cube: front and top had block seams, the side face none -> side seams added.
- diagonal line: blocks overlapped into a ragged bar -> three 4 px blocks, each outlined against the one behind.
- stairs: what showed of the farther steps below their riser was drawn as front face (two stray dark pixels beside
  the lowest step) -> one shaded side wall.
- spiral staircase: read as a fan -> side view, twelve striped treads winding 1.5 turns around a centre post, the half
  behind the post shaded. Tried and rejected on 8x/hub views: stepped ribbon (read as a sign), fan with rising treads
  (read as an arrow in the hub), six thick slabs (zigzag).
- sphere, dome: nubs at the outline (radius just over a half pixel) -> round outline; dome one row lower/wider.
- arch: checkered top where the curve alternated top/side tones -> lit outer top, shaded underside and right leg.
- terrain mound: shaded flank was a vertical block -> follows the slope.
- floor, slope floor, circle (and the ones above): moved 1 px so every glyph is centred in its cell (sizes and
  baselines now agree around the ring).
- Unchanged after inspection: single, line, wall, diagonal wall, cylinder, torus, pyramid, cone (light, outline, colour consistent).
## Files
- make_mode_icons.py (a_* glyphs, A_GLYPHS, centred(); used for variant a only), gui/mode_icons/a.png, modes-a.png,
  mode-icons-a-before.png, before_after_modes.py, before-after-mode-icons-a.png (changed icons before|after at 8x and
  the full A row at 4x), screenshots/modes_a_detail_{spiral-hub,torus-hub,scale4}.png. Copies in shared notes icons2-mode-icons/.
## Evidence
- `git diff --stat` on gui/mode_icons: only a.png changed. fabric `gradlew test runSmokeClient` rc=0, "PASSED (32
  checks, 0 failed)" (smoke9.log, final art). Wheel at scale 2 with spiral and torus in the hub looked at after the last change.
## Open points
- Spiral staircase is now a pictogram (post with alternating treads); clearer than the fan but still the least literal glyph.
- Diagonal line blocks are small at scale 2. Scale 4 shot taken, not re-inspected after the last change. NeoForge not rebuilt (texture only).
- No background tasks running. Not pushed.
