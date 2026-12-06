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
