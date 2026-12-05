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
