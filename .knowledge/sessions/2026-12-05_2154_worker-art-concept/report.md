# art-concept report (2026-12-05)

Task: pixel-art concept (logo + item textures), no mod assets replaced.

Changed files (all new): docs/art-concept/CONCEPT.md, docs/art-concept/preview.png (1700x1406),
docs/art-concept/items/*.png (16 items, 16x16), docs/art-concept/logo/*.png (logo A/B 400x400, named + nameless, icons 128x128).

Evidence:
- Generator: scratch script art.py (not committed), run `py art.py <old_dir> docs/art-concept` -> "ok 16 items (1700, 1406)".
- Old textures read from mc/1.21.1 via git show; preview shows old vs new side by side (checked visually).
- `git status` shows only docs/art-concept/** and this folder added.

Findings: "upgrade template" = the building_upgrade_* plates themselves (flat grass block on a copper plate, tier only in
the dashed border). No mod icon (logoFile commented, no fabric icon) and no CurseForge logo exist in the repo.

Open points:
- SB upgrade style described from memory, not compared pixel by pixel with SB's textures (unverified).
- Not checked in-game; compressed blocks are block textures (cube_all), only judged as flat 16x16.
- Bag GUIs left unchanged (optional tier line proposed).
- Untracked fabric/ forge/ neoforge/ dirs in the worktree predate this task; not touched.
No background tasks started.

# Round 2 (lead feedback)
Changed: docs/art-concept/CONCEPT.md, preview.png (1760x1516), items/building_upgrade_* (original plate, new centre),
items/*randomizerbag_{A,B}.png, items/reachupgrade{1,2,3}_{A,B}.png, logo/logo_A_400, logo_A_named_400, icon_A_128.
Removed: logo B files, the round-1 bag/reach PNGs. The compressed blocks are unchanged (approved).
Evidence: scratch art2.py -> "ok (1760, 1516)"; checked visually at 8x; `git status` shows only docs/art-concept + this report.
Open: not checked in-game; the choices between A and B are listed in CONCEPT.md.

# Round 3 (user feedback in this session)
User: building upgrades OK, compressed OK, bags design A approved; logo idea liked but needs more quality, cursor did
not read as an arrow; reach upgrades (both) ugly.
Changed: logo/logo_A_400, logo_A_named_400, icon_A_128 (64x64 grid redraw, real mouse pointer), items/reachupgrade{1,2,3}_{A,B}
(A = original plate + block + arrow, B = blueprint), preview.png (1760x1268), CONCEPT.md.
Evidence: scratch art3.py -> "ok (1760, 1268)"; checked visually at 8x and 1x. Not checked in-game.
- Round 3b: cursor redrawn rounded/softer (user feedback); logo PNGs + preview regenerated.
- Round 4: chibi 45-degree cursor, round-1 lettering back, reach options C/D (A/B removed). Script art4.py -> ok (1760, 1268).
- Round 5: cursor removed, nameless logo only, reach options E/F/G without plate (C/D removed). art5.py -> ok (1760, 1268).
