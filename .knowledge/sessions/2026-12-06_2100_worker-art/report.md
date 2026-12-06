# art: all GUI and item art in the Modern wheel style (mc/1.21.1)
## Style guide (derived from design-review.md, make_wheel_icons.py, WheelStyle.MODERN)
- Grid: 16x16 cell, glyph inside a 1 px margin, whole pixels, 1:1 steps / 45 degree obliques (no 2:1 isometric lines).
- No outlines on GUI glyphs; contrast comes from the dark button (#1E2634) under them. Two tones only: main #F2F5FA,
  shade = group colour mixed 30 % with white; side faces = shade at alpha 150; seams are 1 px gaps, not lines.
- Depth: front face main, pushed 2-4 px up-right; top face full shade, side face dimmed shade.
- Group colours: basic/general blue #4DA6FF, diagonal + replace modes purple #B17EE8, circular + protect green
  #7ED480, roof yellow #E1E876, terrain brown #AF8B67. Off state = dim #AEB6C2 at 67 %; on state = white glyph on
  the Modern "selected" fill (#2F86E0 at 59 %, axis colours for X/Y/Z) baked into the cell.
- Panels: base #141A24, fields/slots #0F141D, edges #2C384B / #3A485F, ink #0B0E14, accent line #2F86E0 (tier colour on bags).
- Items: 16x16 with ink outline and 3-tone shading so they read next to vanilla; upgrades are slate plates with a
  tier rim (iron, gold, diamond, emerald, omega pink), a white wheel-style glyph (cube = building, arrow = reach) and
  tier pips; bags are pouches with a tier band and cube emblem; compressed blocks are the material tied with slate straps.
## Changed
- Generator: make_art.py (reuses the wheel glyph functions), preview.py, contact_sheet.py; old/ = previous art.
- Phase 1 (commit 1): gui/icons.png (all 61 cells), modifiers.png (panels redrawn on the same field geometry),
  widgets.png (BUTTON/HOVER/DOWN, 5 indicators), create_icons.png (add, back), building_icons.png, 4 bag screens
  (dark panels; title/inventory label colour in the 4 *RandomizerBagScreen.java: 0x404040 -> 0xF2F5FA / 0xAEB6C2).
  No UV or layout change. Smoke harness: GuiScenarios.artShowcase + check client.art_showcase (art_* screenshots).
- Phase 2 (commit 2): all 16 item/*.png.
## Evidence
- fabric `gradlew test runSmokeClient` rc=0, "Smoke test finished: PASSED (30 checks, 0 failed)"; neoforge `gradlew build` rc=0.
- Screenshots old/new (854x480, GUI scale 2): screenshots/{old,new}/ - wheel with Undo hovered, mode hovered, terrain
  options, modifier screen (all 3 entry kinds), 4 bag screens, inventory + hotbar with all 16 items next to vanilla.
  contact-sheet-art.png (old left, new right). Copies in the shared notes folder art-screenshots/.
- Critique passes: 1) Show Lines backing hid the blue axis -> white axes on the selected fill; Mound and Mountain
  looked alike -> twin peak; recoloured modifier panels kept an inverted bevel -> panels redrawn flat; radius glyph
  redrawn; open-caps hole enlarged. 2) at scale 2: raised-edge icons too faint -> stronger base; rest clear.
## Open points
- Bag screens are now dark like the wheel, unlike vanilla's light containers; if the user prefers light panels only
  container() colours and the two label colours change.
- icons.png mode cells are now the Modern glyphs with baked colours, so wheel "icons = classic" (and the Classic
  preset) no longer shows the pre-7.0 mode art (old sheet kept in old/gui/icons.png).
- Unused Create leftovers in widgets.png / create_icons.png (cells the mod never draws) are untouched; building_icons.png
  is not referenced by any code. The modifier screen's add/back buttons are code-drawn BoxWidget gradients (unchanged).
- Thickness, raised-edge, cube-fill and alternate icons were checked in the sheet preview at scale 2, not in game.
- Building upgrade tier 4 rim is emerald green (was near-black). Not run: forge loaders, GUI scale 3/4.
- No background tasks left running. Not pushed.

## Task 2: classic wheel icons keep the 7.0.0 mode art
- gui/icons_classic.png = icons.png of mc/1.21.1 (16256818), AllIcons.CLASSIC_ICON_ATLAS + renderClassic; RadialMenu.drawModeIcon
  uses it for icons = classic. Side/option buttons stay new in every style. This resolves the second open point above.
- Evidence: fabric `gradlew test runSmokeClient` rc=0, "PASSED (30 checks, 0 failed)"; screenshots/new/wheel_icons-classic.png
  re-taken and looked at (old mode art in the ring). NeoForge not rebuilt (common code only, one blit added).
- Dark bag screens: unchanged, waiting for the user's decision. No background tasks running.

## Task 3: user decisions
- Kept: dark bag screens, new modifiers art. Restored from mc/1.21.1: item/randomizerbag.png, goldenrandomizerbag.png,
  diamondrandomizerbag.png, omegarandomizerbag.png (git diff mc/1.21.1 on these 4 is empty); make_art.py no longer writes them.
- gui/icons.png and gui/widgets.png not touched in this task (another worker redesigns them).
- Evidence: fabric `gradlew test` rc=0. Smoke client not rerun; screenshots/new and the contact sheet still show the
  replaced bag items (inventory, hotbar, item row). No background tasks running.
