# wheel: redesign of the build mode wheel (mc/1.21.1, Fabric + NeoForge)
- Findings (step 1): design-review.md, before.png (b0a5a0f1). Main causes: 20 modes in a ring made for fewer (16 px icons in
  15.4 px sectors, so they touch/overlap), no grouping, three icon art styles, hover colour close to the selected colour.
- New default (Modern): ring 48-88 px (20.5 px per icon), 0.05 rad gaps between the 5 categories + hairlines between
  segments, category arc inside the ring, hub shows the hovered (else active, dimmed) mode as 2x icon + name + category,
  redrawn two-layer glyphs (textures/gui/wheel_icons.png, generator make_wheel_icons.py in this folder), hover fades in,
  icons rounded to whole pixels, watermark text removed, ring shrinks on small screens (RadialButtonLayout.ringScale).
- Options: client config section Wheel = preset (modern, classic, minimal, glass, high_contrast) + background (none, dim,
  glass, solid, vanilla), shape (segments, circles, rounded, hexagons, minimal), icons (flat, outlined, filled,
  monochrome, classic), labels (center, outside, tooltip, none), highlight (glow, fill, ring, pop, underline); each
  part defaults to "preset" and overrides the preset otherwise. Shown in PlayerSettingsGui under "Build Mode Wheel"
  (ChoiceEntry, lang keys player_settings.wheel*).
- Changed: RadialMenu, RadialButtonLayout (PITCH 26->24, sectors, ringScale), WheelStyle (new), ClientConfig (Wheel),
  PlayerSettingsGui, en_us.json, wheel_icons.png, RadialButtonLayoutTest (+5 tests), RadialMenuDriver (hovers via
  RadialMenu.modeSpots()), GuiScenarios.wheelStyles + its check line in ClientScenarios (needed for the screenshots).
- Evidence: fabric `gradlew test runSmokeClient` rc=0, "Smoke test finished: PASSED (28 checks, 0 failed)" (new check
  client.wheel_styles); neoforge `gradlew build` rc=0 (before the last two small edits: segment hairline, Minimal icons).
  Screenshots of all 5 presets (mode hovered + side button hovered) and 5 mixes that together use every choice of every
  part: screenshots/ here and in the shared notes folder wheel-screenshots/; all reviewed by me (854x480, GUI scale 2).
- Open points / assumptions:
  - Labels has 4 choices (no "always": 20 names do not fit around the ring). Icon style applies to mode icons only;
    side buttons keep the icons.png art. No preset uses hexagons or filled; they are part choices only.
  - 320x240 GUI (smallest): 5-button rows now wrap into 3 lines instead of 2 (bigger ring); still inside the screen.
  - Glass/vanilla blur follows the vanilla Menu Background Blur setting (0 = no blur). GUI scale 3/4 and forge loaders
    not run in game (unit tests cover the layout at those sizes); NeoForge compiled, not smoke-run.
  - Removed the "Effortless Building Expanded" watermark in the wheel (clutter) - say if it should stay.
  - HUD text/world previews show through the hub (base alpha 70 %), e.g. the mode message under the ring.
  - Not pushed, other mc/* branches not ported. No background tasks left running.

## Task 2: screenshots for picking the look
- screenshots/: 29 full-window PNGs (854x480, GUI scale 2, Spiral Staircase hovered, Cylinder active), preset-<id>.png
  for the 5 presets and <part>-<choice>.png for every choice of background, shape, icons, labels, highlight (each on
  the Modern preset with the other parts at "preset"), plus contact-sheet.png (2400 px wide, labelled, wheel cropped).
  The old wheel_mix_* / *_button shots were replaced. Same files copied to the shared notes folder wheel-screenshots/.
- GuiScenarios.wheelStyles now makes exactly these shots; fabric runSmokeClient "PASSED (28 checks, 0 failed)".
- Everything renders and hit-tests. Weak spots seen: background solid on the Modern palette leaves the dark segments
  barely visible (High Contrast uses black buttons on it instead); the outside label of a bottom mode sits over the
  hotbar; minimal shape + flat icons has little contrast on a bright sky (the Minimal preset uses outlined icons).

## Task 3: stray "Cylinder" text under the hub, outside label
- The text was not a wheel label: it was the vanilla action bar message of the last mode change, showing through the
  ring. RadialMenu.tick now clears the action bar message while the wheel is open (so a click-selected mode's message
  is also not shown while the wheel stays open; the hub shows the mode).
- labels=outside: text 12 px outside the ring (clear of glow/pop), kept inside the screen, on a dark backing.
- Evidence: fabric `gradlew test runSmokeClient` rc=0, "PASSED (28 checks, 0 failed)"; all 29 screenshots and the
  contact sheet re-taken (screenshots/preset-modern.png, labels-outside.png checked: no text over the segments).
- Open: NeoForge not rebuilt after this change (same common code, no loader-specific calls added).

## Task 4: four Modern variants (presets modern, modern_flat, modern_soft, modern_compact; modern stays default)
- Implemented as WheelStyle.Preset values with a Ring record (radii, category arc / tint / accent, track, hub); lang
  names "Modern", "Modern Flat", "Modern Soft", "Modern Compact". Commits 984c3db8 (pass 1) + the final commit.
- Passes: 1) shots at 427x240 s2, 480x270 s4 (1920x1080), 320x240 (640x480). Findings: ring bottom and hover glow
  ran 7 px into the health bar on 240-high GUIs (all); B without hub let the world show through under the name;
  D hover (white underline) and selected (weak tint) hard to tell apart; D white "selected" fill hid white icons.
  Fixes: ringScale keeps 40 px clear above the screen bottom (RadialButtonLayout.HOTBAR_RESERVE, ring 0.91x on
  240-high GUIs, full size from 270), A accent pale (hover) vs saturated blue (selected), B got a hub, D selected =
  category colour at 85 %, hover = glow. 2) re-shot, checked overlap, contrast, hover vs selected, clipping, hotbar:
  no icon overlap, no clipped label, ring clear of the health bar; last fix D active side buttons blue instead of white.
- Validation: fabric `gradlew test runSmokeClient` rc=0 "PASSED (29 checks, 0 failed)" (new check
  client.wheel_modern_variants); neoforge `gradlew build` rc=0 on the final code. No per-frame allocations added
  (variants only read constants of the preset).
- Screenshots: screenshots/variant-<a-d>-{hover,button,scale4,small}.png + contact-sheet-modern.png (all other
  shots and contact-sheet.png re-taken too; 3 new preset-modern_* shots).

| Variant | Strengths | Weaknesses |
|---|---|---|
| A Modern | clearest grouping (gaps + category arc + icon shades); hover (pale glow) and active (blue) easy to tell apart | most elements; long names wrap to 2 lines and drop the category line |
| B Modern Flat | calmest; strong blue hover fill | categories only by icon shade; grey "active" is weak, esp. on side buttons; names wrap on 240-high GUIs |
| C Modern Soft | largest hub: name + category on one line; buttons read as separate targets, soft glow | faint track; rounded squares nearly touch (1 px gap) on 240-high GUIs |
| D Modern Compact | smallest ring (76 px), more room for side buttons, categories obvious at a glance | most colourful; one-colour icons lose depth (Cylinder is a blob in the hub); names wrap |

- Recommendation: keep A as default; C is the best alternative (pick it if a larger, quieter hub is preferred).
- Open: all presets now shrink to 0.91x on 240-high GUIs (default 854x480 window) to stay clear of the hotbar.
  Forge loaders not built. Not pushed. No background tasks running.
