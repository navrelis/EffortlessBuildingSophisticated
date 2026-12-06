# Worker spiral: Spiral Staircase fix (done)

## Root cause
The old code gave every column exactly one tread, chosen by the angle of the column centre. With about pi*r treads per
turn a tread is narrower than one block inside roughly half the radius, so most treads got no column there, or only
scattered single ones: treads stopped short of the post, loose blocks near the centre, slots between treads (worse
the larger the radius). Radius 1 had only 4 columns (round footprint) for 8 treads, so every second layer was empty.

## New shape
One tread per layer, 1 block thick, turn = max(8, round(pi*r)) treads, counter-clockwise (the mode has no direction
option). Tread = columns whose centre lies in its wedge, plus, where the wedge is under 1.5 blocks wide, the columns
its centre line crosses, so it runs unbroken to the centre. Near the centre a column therefore holds several
consecutive treads (a solid twisted core); further out one block per turn. Filled: full-height pillar (1, 2 or 4
columns). Hollow: centre left open. Footprint up to 3x3 / 4x4 is the whole square (classic 8-step stair).

## Changed files
- common/.../buildmodes/SpiralStaircase.java (commit a532a363)
- common/src/test/.../BuildModeShapesTest.java: exact radius 1 and 2; property test over centre radius 1-20, corner
  size 2-40, 10 heights 1-40, filled and hollow: one tread per layer in one piece, reaches the centre, inside its
  wedge or on its line, shares an edge with the next tread, everything connected, no stacking where the tread is
  >= 1.5 wide, block count bounds, pillar complete, and a walk search (max 1 up per move, 2 free above, room to
  jump) reaches every layer from the bottom.
- common/src/test/.../BuildParamsTest.java: new SPIRAL_STAIRCASE hash only, with reason.
- common/src/test/.../NewShapesTest.java: recorded count 131 -> 160 (outside the brief's list; it pinned the old shape).

## Evidence
- `cd fabric; ./gradlew test runGametest runSmokeClient`: exit 0; 323 unit tests, 0 failures; "All 98 required tests
  passed"; smoketest-result.json "passed": true, no failed check.
- Renders (smoke client, radius 5 and 15, filled and hollow, 4 angles each): `screenshots/spiral_*.png` in this
  folder. Treads are solid and run to the post, no loose blocks or slots as in spiral-bug-1/2. The temporary render
  scenario was removed again (commit after 3d4f08bd); smoketest sources equal the base branch.

## Open points
- Not walked by a real player in game; walkability is from the unit-test walk search only.
- Renders are small (854x480) and dark from below; a closer in-game look by the user is advisable.
- Hollow changed: the centre column is now empty (before: one centre block per turn). Sizes below 3x3 keep it.
- Only round footprints are property-tested; strongly elongated ellipses are not.
- Radius 15 needs 47 layers for one turn; steps-per-turn rule is unchanged.
- Forge/NeoForge runs not executed (shared common code).
- Background tasks: none running.
