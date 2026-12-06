# Worker spiral: Spiral Staircase fix (interim, task still running)

Status: steps 1-4 done and committed (bf: see `git log`), step 5 (smoke client render) running, final test run and screenshots still open.

## Root cause
The old code gave every column exactly one tread, chosen by the angle of the column centre. With about pi*r treads per
turn a tread is narrower than one block inside roughly half the radius, so most treads got no column there, or only
scattered single ones: treads stopped short of the post, loose blocks near the centre, slots between treads. Radius 1
had only 4 columns (round footprint) for 8 treads, so every second layer was empty.

## Changed files
- common/src/main/java/sophisticated/building/buildmode/buildmodes/SpiralStaircase.java: tread = wedge by angle plus,
  where the wedge is under 1.5 blocks wide, the columns its centre line crosses; square footprint up to 3x3/4x4;
  hollow leaves the centre open.
- common/src/test/java/sophisticated/building/BuildModeShapesTest.java: exact radius 1 and 2, property test (sizes 1-20
  centre, 2-40 corner, heights 1-40, filled and hollow).
- common/src/test/java/sophisticated/building/BuildParamsTest.java: new hash for SPIRAL_STAIRCASE only, with reason.
- common/src/test/java/sophisticated/building/NewShapesTest.java: block count 131 -> 160 (outside the brief's file
  list, but it records the old shape's count).
- common/src/smoketest/.../ClientScenarios.java: TEMPORARY render scenario `spiralRender` that skips all other
  scenarios; committed only because the stop check asked, must be reverted before the task ends.

## Evidence
- `gradlew test --tests *BuildModeShapesTest* --tests *NewShapesTest* --tests *BuildParamsTest*`: exit 0 before the hash update was the only failure; full run still open (unverified).

## Open points
- Full `test runGametest runSmokeClient` not run yet; screenshots not checked yet.
- Background task bkfgp90pa (runSmokeClient) still running.
