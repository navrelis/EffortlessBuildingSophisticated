# worker audit-modes: build mode quality audit

Task: judge every build mode, focus Cone / Pyramid / Terrain Mound; propose better algorithms. No mod code changed.

## Changed files
- docs/comparison/audit-modes.md (report: verdict per mode, file:line, fix, effort)
- docs/comparison/modes/*.png (14 sheets, 552 KB)
- .knowledge/sessions/2026-12-06_1137_worker-audit-modes/harness/ (Python ports, prototypes, renderer, checks.txt)

## Verdicts
Terrain Mound bad; Sphere good round / bad as ellipsoid; Cone ok; Pyramid ok; Circle+Cylinder good round / ok as ellipse; Slope Floor ok (bug); Diagonal Line/Wall ok; Line, Wall, Floor, Cube, Single, Disabled good.

## Evidence
- `py checks.py`, `py checks2.py` -> harness/checks.txt (symmetry, direction, leaks, pillars; current and prototype)
- `py run.py docs/comparison/modes` -> the PNGs
- Branch drift: md5 of the 13 shape classes without imports, 18 branches identical except yRot/getYRot in TerrainMound (1.16.x)
- Preview = placed: read systems/BuilderChain.java:111-139

## Open points
- The harness could not be written to `F:/Coding/EffortlessBuildingRemastered/local/audit-modes/` (main checkout is write-protected for workers); it is in the session folder instead.
- Shapes are Python ports, not the Java classes run directly; nothing was verified in game.
- Diagonal Line/Wall, Line, Wall, Floor, Cube, Slope Floor were read only, not rendered.
- Prototype Mountain and Wall are a first pass and need in-game tuning; top/fill block layering needs a new feature (L).
- User decisions: store Slope/Wall facing at click 2; reroll option; equal pyramid steps; thinner hollow circle ring; centre mode exceeding the axis limit.
- No background tasks were started.
