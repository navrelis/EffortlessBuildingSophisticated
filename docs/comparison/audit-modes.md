# Build mode quality audit

Audited 2026-12-06 on `mc/1.21.1`. Paths are relative to `versions/1.21.1/common/src/main/java/sophisticated/building/buildmode/` (`M:` = `buildmodes/`).

**Method.** The shape code was ported 1:1 to Python (Java rounding, `Mth.sin` table and hash bit operations kept), run for many sizes, checked by script (symmetry, direction dependence, hollow watertightness, pillars) and rendered. Nothing was run in the game. The prototypes labelled PROPOSED are Python only; nothing in the mod was changed. The harness is in `.knowledge/sessions/2026-12-06_1137_worker-audit-modes/harness/` (`py run.py <outdir>`, `py checks.py`, `py checks2.py`; raw numbers in `checks.txt`).

**Branch drift.** All 13 shape classes are identical on all 18 branches after stripping imports. The only difference is `player.yRot` (1.16.3, 1.16.5) against `player.getYRot()` in `TerrainMound`. A fix can be written once and copied.

## 1. Verdicts

| Mode | Options | Verdict | Main problem | Fix effort |
|---|---|---|---|---|
| Terrain Mound | start, fill, noise, type (5) | **bad** | random height per column, see section 2 | M |
| Sphere | start, fill | good as a sphere, **bad** as an ellipsoid | flattened or stretched spheres come out wrong and hollow ones have holes | S |
| Cone | start, fill | ok | tip off centre for even sizes, hollow has holes when flat | S |
| Pyramid | fill | ok | hollow has holes when flat, last step is 1 layer | S |
| Circle | start, fill | good as a circle, ok as an ellipse | hollow outline breaks for long ellipses | S |
| Cylinder | start, fill | same as Circle | inherits the ellipse outline | with Circle |
| Slope Floor | raised edge | ok | picks up the Line thickness setting | S |
| Diagonal Line | thickness | ok | not rendered, read only | none |
| Diagonal Wall | fill | ok | not rendered, read only | none |
| Line, Wall, Floor, Cube | thickness / fill / cube fill | good | none found | none |
| Single, Disabled | build speed / none | good | no shape code | none |

Recommended order: Terrain Mound rewrite, then the shared hollow shell for Cone, Pyramid and Sphere, then the ellipsoid formula, then the small ones.

## 2. Terrain Mound (bad)

`M:TerrainMound.java`. Clicks: centre or corner, radius, height. For each column inside the ellipse a height factor 0 to 1 is computed per type, multiplied by the clicked height and rounded.

### Why it looks bad

![all types, current vs proposed](modes/terrain_types_41.png)
![height maps](modes/terrain_plan.png)

1. **The noise is a separate random number per column.** Every "variation" is a hash of (x, z) with no relation to the neighbouring column: `TerrainMound.java:172`, `:213`, `:306`. Natural terrain needs noise that changes slowly from block to block. The result is single-block pillars and pits instead of bumps. Measured at diameter 41, height 30, noise on: Mound 4% of columns are 1-wide pillars, Flat 16%, Mountain 20%; Mountain has 989 height jumps of 4 or more blocks between neighbours.
2. **The Noise option does the wrong things.** With noise off, Mound, Flat and Mountain still get the hash jitter from point 1 (it is inside the height functions). With noise on, Mound up to height 10 is identical to noise off (`:307` gives -1..1, scaled by at most 0.5 and rounded, `:337` only scales above 10). Above 10 the jitter grows with height, so tall shapes become spikier.
3. **Mountain and Flat cut the height into terraces** (`:251`, 6 steps; `:228`, 3 steps), so a height of 24 gives cliffs of 4 and 8 blocks, and the per-column offset makes the cliff edge ragged. Mountain adds a "ridge" term that depends only on `x + z` (`:255`), which is the same value along every diagonal.
4. **The outline is an exact ellipse and the profile is a parabola** (`:169`). The hill is flat on top and steepest at the foot, the opposite of a natural hill, and it sits on a 1-block brim (`:127`).
5. **Hollow places only the top block of each column** (`:125`). Wherever neighbours differ by more than 1 the surface has a hole and blocks float. Share of columns with a hole next to them: 30% (Mound, d=17, H=8) up to 76% (Mound, d=25, H=20).
   ![hollow](modes/terrain_hollow.png)
6. **Noise goes above the clicked height.** Height 30 produces columns up to 34 (`:113` has no upper clamp), also above the blocks-per-axis limit applied at `:62`.
7. **Slope and Wall turn with the camera.** They use the yaw of the current frame (`:70`), so while the player aims the third click the shape rotates, at any angle, which gives ragged diagonal stairs. The Slope also narrows to a spine (`:195`) and looks like a wedge.
   ![slope yaw](modes/terrain_slope_yaw.png)
8. **Clicking below the base still builds upward** (`:56`, `Math.abs`). Cone and Pyramid build downward in that case.
9. Same place, same shape: the seed is the centre position (`:75`). That is good for a stable preview, but there is no way to get another variant.

### Proposed algorithm

Prototype: `harness/proto.py`, functions `terrain_counts` and `terrain` (about 90 lines, plain math, no Minecraft classes, so the Java port is mechanical and the same on all branches).

1. **Coherent noise.** A small value noise (hash on integer lattice points, smoothstep interpolation, 3 octaves). Feature size is `max(5, 0.55 * radius)`, so a hill has a few bumps whatever its size. Own code, about 25 lines; Minecraft's noise classes change between versions and are not needed.
2. **Organic outline.** The normalised distance is divided by `0.8 + 0.2 * lowFrequencyNoise`, so the edge wobbles between 80% and 100% of the clicked ellipse and never leaves it.
3. **Profiles.** Mound: cosine bell `0.5 * (1 + cos(pi * d))`, gentle foot and round top, times `1 + 0.45 * noise`. Mountain: `(1 - d)^1.1` times ridged noise `(1 - |n|)^2`. Flat: plateau with a smooth edge whose position follows the noise, top exactly flat. Slope and Wall: facing snapped to 8 directions, smooth edge falloff.
4. **Exact height.** The result is scaled so the highest column ends exactly at the third click; nothing exceeds it.
5. **Despike pass.** A column more than 1 above all four neighbours, or more than 1 below all four, is pulled to within 1. Two passes.
6. **Hollow = closed skin.** Each column is filled from the lowest neighbour's height up to its own top. No holes, no floating blocks; the script confirms 0 leaks for all types and sizes tested, at about 15 to 35% of the filled block count.
7. **Noise off = the clean geometric shape** (no jitter at all), noise on = everything above.

![mound sizes](modes/terrain_mound_sizes.png)
![mound at three places](modes/terrain_mound_seeds.png)

Measured for the prototype (diameter 17/25/41): 0 pillars of 2 or more in every type, peak exactly at the limit, Mound cliffs of 4 or more: 0/10/8 (current with noise: 0/114/346).

Open design points for the user:
- **Slope and Wall direction.** The prototype still reads the yaw each frame, only snapped to 45 degrees. Better: store the facing at the second click. That needs one field in `TerrainMound` and is the cleaner fix.
- **Top and fill blocks (grass on dirt on stone).** A mode returns positions only; the block comes from the held item. Layering needs a per-position block choice in `BlockSet` and server validation for several items. Effort L, separate feature. The renders colour the top block green only for readability.
- **Reroll.** A key or option that adds 1 to the seed would give variants at the same place. Effort S on top of the rewrite.
- The prototype's Mountain and Wall are a first pass; they should be tuned in game.

Effort: **M** (one class, about 150 lines Java, copied to 18 branches; one unit test for "inside ellipse, not above height, hollow closed").

## 3. Cone (ok)

`M:Cone.java`. Per layer the base radius shrinks linearly to 0 (`:46`); cells within radius + 0.4 are placed.

- **Tip off centre for even diameters.** When the radius falls under 0.5 a single block is placed at `(int) centerX` (`:51-52`). With an even diameter the centre is at .5, so the tip sits on one of four centre cells. The cast also rounds toward zero, so the tip lands on the other side at negative coordinates: the same clicks give a different cone (2 blocks differ, checked at 0 and at -1000). Odd diameters are symmetric.
  ![cone tip](modes/cone_top.png)
- **Hollow has holes when the cone is flatter than 45 degrees.** Middle layers are a 1-wide ring (`:70`); when the radius shrinks by more than 1 per layer the rings do not overlap. Measured interior cells reachable from outside: 17x17 h=6: 181, 21x21 h=7: 385. Steep cones are closed.
  ![cone hollow](modes/cone_hollow.png)
- Minor: a base 1 block wide (`x2 == x1`) collapses to a single column (`:91`).
- Minor: the step-2 preview is the Circle with the fill option (`:110`), so in hollow it shows a ring while the final base is a full disc.

Fix (prototype `proto.cone`): tip of 1 block for odd and 2 blocks for even sizes per axis; hollow = shared `shell()` (every solid block with a face neighbour outside). The base layer stays identical to the Circle preview for all sizes tested. Effort **S**.
![cone full](modes/cone_full.png)

## 4. Pyramid (ok)

`M:Pyramid.java`. Per layer each side moves in by `(int)(layer / (height-1) * width / 2)` (`:40-43`). Rectangular bases end in a ridge, which is right.

- **Hollow has holes when flat**, same cause as the cone (`:57`): 21x21 h=7 leaks 597 interior cells, 17x17 h=6 308. From 45 degrees up it is closed.
  ![pyramid hollow](modes/pyramid_hollow.png)
- **Uneven steps.** The full shrink is reached only on the top layer, so a 9x9 pyramid 21 high has steps 5, 5, 5, 5 layers tall and a tip of 1. Equal steps (5, 4, 4, 4, 4) look more regular. Taste, not a bug.
  ![pyramid full](modes/pyramid_full.png)
- Minor: the step-2 preview is the Floor with the fill option (`:96`), a frame in hollow while the final base is full.
- Symmetric for all sizes and directions tested; no off-by-one.

Fix (prototype `proto.pyramid`): `shell()` for hollow; optional equal steps. Effort **S**.

## 5. Sphere (good as a sphere, bad as an ellipsoid)

`M:Sphere.java`. Radii come from the three clicks, so width and height are independent.

- **Wrong shape when height differs from width.** `calculateSpheroidRadius` (`:83-88`) takes the angle from `atan2(dy, dx)` and ignores z; the original carries the same `//TODO project x to plane` (`upstream-eb .../Sphere.java:86`). A 17x9x17 dome loses 292 of 1317 blocks (22%), 21x7x21 loses 476 of 1531; a tall 9x21x9 has 248 blocks too many. Round spheres match the true sphere exactly (17: 2517 of 2517).
- **Hollow ellipsoids have holes**: 17x7x17 leaks 441 interior cells, 21x9x21 959. Round hollow spheres are closed at every size tested.
  ![sphere](modes/sphere.png)

Fix (prototype `proto.ellipsoid`): test `(dx/rx)^2 + (dy/ry)^2 + (dz/rz)^2 < 1` with the same +0.4 on each radius, hollow = `shell()`. For round spheres the full result is block-identical to today at every size tested (2 to 32). Effort **S**.

## 6. Circle and Cylinder

`M:Circle.java`, `M:Cylinder.java`. Symmetric in x and z for all sizes 2 to 32, identical for all four click directions and at negative coordinates.

- **Hollow ellipses break.** The ring is "distance between radius - 0.6 and radius + 0.4" (`:62`). For circles that is one closed ring. For ellipses with sides up to 1:2 the outline falls apart in 57 of 426 sizes (for example 5x10, 9x16, 12x24), and for long thin ones almost always. Cylinder copies the ring upward, so the wall has slits.
  ![circle](modes/circle.png)
- Hollow circles are thicker than needed at some sizes (25: 84 blocks against 68 for a minimal ring).
- A circle 1 block wide gives 1 block instead of a line.
- Centre mode makes shapes up to twice the per-axis limit wide (`:25`); the server checks only first and last click. Same in the original; decide whether that is wanted.

Fix: hollow = cells of the filled ellipse with a side neighbour outside. Always closed. Effort **S**; it changes the look of hollow circles slightly (thinner), so check in game.

## 7. Other modes

- **Slope Floor** (`M:SlopeFloor.java:38`, `:57`): calls the `DiagonalLine` overload that reads the Line thickness option. Slope Floor has no thickness option, so a thickness of 3 or 5 chosen earlier in Line mode makes the slope 3 or 5 thick without any visible setting. `DiagonalWall` already avoids this by calling the pure overload with thickness 1. Fix: same call here. Effort **S**. Read only, not rendered.
- **Diagonal Line, Diagonal Wall, Line, Wall, Floor, Cube**: read, no problems found; loops handle both directions and size 1. Not rendered.

## 8. Preview against placed result

The placed blocks are the preview set: on the last click the client sends the `BlockSet` the preview was drawn from (`systems/BuilderChain.java:111-139`); the server validates but does not recompute shapes. So preview and result cannot differ for any mode, including the noise (seeded by position). Two things come close to a mismatch:

- The step-2 preview of Cone, Pyramid and Terrain Mound is the Circle or Floor, which in hollow shows only an outline while the final base is solid (sections 3 and 4).
- Terrain Slope and Wall depend on the yaw of the frame of the click (section 2, point 7), so the shape the player lined up changes if the camera moves before clicking.

## 9. Top fixes

1. Rewrite Terrain Mound height generation (section 2). M.
2. One shared `shell()` for hollow Cone, Pyramid, Sphere and the Circle outline. S each.
3. Real ellipsoid formula in Sphere. S.
4. Cone tip for even sizes. S.
5. Slope Floor ignores Line thickness. S.
