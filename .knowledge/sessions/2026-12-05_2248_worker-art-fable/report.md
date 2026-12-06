# art-fable: 5 versions each of reach, building, compressed, logo

Branch `claude/art-fable` (from main 63f54ee). No push, no mod assets touched.

Changed: `docs/art-fable/` only: `items/` 60 PNGs (12 items x v1..v5), `logo/` 5x logo 400 + 5x icon 128, `preview.png`, `README.md`.

Evidence:
- Check script: `items 60 bad 0` (all 16x16, alpha 0/255, building upgrades identical to the old texture outside the 10x10 copper centre x3..12/y3..12).
- Logo sizes printed: logo_v1..5 (400, 400), icon_v1..5 (128, 128).
- Preview viewed by me: 2100x2278, old + v1..v5 per item, logos, hotbar 1x/2x.

Open points:
- Building v2 (bricks) has low contrast against the copper plate; weakest of the five.
- Reach v3 iron arc is pale on a light hotbar; v1 and v5 are both diagonal tools and look alike at 1x.
- Logo 400 is an 80px grid at 5x, icon a 64px grid at 2x (re-rendered, so block size differs slightly).
- Trailer says Opus 5.5 as the brief asked; the session model switched to Fable 5.2 midway.
- Script and old textures: shared notes folder `art-fable/` (outside the repo). No background tasks started.

# Task 2: redo from scratch on Fable 5.2 (lead's request)

First run discarded: `docs/art-fable/` emptied and refilled, old script and outputs deleted; new script `art.py`.

Changed: `docs/art-fable/` only: `items/` 60 PNGs, `logo/` 5x logo 400 + 5x icon 128, `preview.png`, `README.md`.

Evidence:
- Check script: `items 60 bad 0 logos [(128, 128), (400, 400)] 10` (16x16, alpha 0/255, plate identical outside the 10x10 copper centre).
- Preview viewed by me (2120x1928): old + v1..v5 per item, hotbar 1x/2x, logos + icons.

Open points:
- Trailer is `Claude Fable 5.2`, not the `Opus 5.5` in the brief, because this run was made by Fable; amend if a fixed trailer is wanted.
- Reach v5 hook reads a bit like an anchor at 1x; reach v1 and v3 are both diagonal tools.
- Logo v5 has no sparkle (no free spot next to the gold block); logo backgrounds differ in colour on purpose.
- Logo 400 = 80px grid at 5x, icon = 64px grid at 2x (re-rendered, block size differs slightly).
- Untracked `fabric/ forge/ forge-1.21/ neoforge/` (Gradle caches, present before this session) left uncommitted.
- No background tasks started.
