# art-final report

Task: assemble the user's art picks into `docs/art-final/` (no mod code touched).

Changed files: `docs/art-final/item/*.png` (16), `docs/art-final/logo/{logo_400,icon_128,icon_64}.png`, `docs/art-final/preview.png`, `docs/art-final/README.md`.

Logo recolour method: not a pixel swap. The art-fable generator (`local_edf52716.../art-fable/art.py`, shared notes) draws v1 and v4 with the same `backdrop()`; I ran its logo code with `LOGOS[4]` tone changed from `pine` to `plum`. Reason: the cyan preview blocks are translucent (alpha 75-175) over the backdrop, so a pure pine->plum palette swap would have left green-tinted ghost pixels.
- Check 1: unchanged generator reproduces committed `logo_v4_400.png` and `icon_v4_128.png` pixel-exactly (True/True).
- Check 2: every pixel that is backdrop in both v1 and v4 equals v1 exactly (0 mismatches at 400 and 128); every opaque stone/gold/outline pixel equals v4 (0 changes).
- Sizes: logo_400 400x400 RGBA (80px x5 nearest), icon_128 128x128 (64px x2 nearest), icon_64 64x64 (the native 64px drawing = exact nearest-downscale of icon_128).
Script: shared notes `art-final.py` (needs `lib.py` = art.py minus its output section; scratchpad copy only).

Items: byte copies (`shutil.copyfile`); `cmp` identical for 6 spot-checked; all 16 opened as (16,16) RGBA.
Preview: looked at it; items, gate logo on plum, icons look right.

Open points:
- README keeps `<modid>` literally since the mod id after the rename is not fixed here.
- `icon_64.png` is extra; mods normally reference only one icon (icon_128).
No background tasks started.
