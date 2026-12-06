# Worker modes: build mode audit, mc/1.21.1 (branch claude/modes-audit-1-21-1-ef5377)

## Task 1: every build mode previews and builds what it should

Preview and server use the same code (`IBuildMode.getBlocks` from the anchors, then the modifiers), so a wrong shape is wrong on both sides; the server only differed in fix 5.

| Mode (options) | Status | Finding |
|---|---|---|
| Disabled, Single | ok | one block |
| Line (thickness 1/3/5) | ok | |
| Wall, Floor (full/hollow) | ok | hollow lists corners twice, the block set removes them |
| Cube (full/hollow/skeleton) | ok | |
| Diagonal Line (thickness) | ok | |
| Diagonal Wall (full/hollow) | fixed 2ed2fecb | last column at the second click was missing for many sizes |
| Slope Floor (short/long edge) | fixed 2ed2fecb | raised edge row missing (136 of 625 sizes probed) |
| Stairs (full/hollow) | fixed 3e8598c6 | hollow, steeper than 1:1: first step floated |
| Spiral Staircase (corner/centre, full/hollow) | ok | always turns the same way, by design |
| Circle (corner/centre, full/hollow) | fixed 31abeb0b | 1x1 gave no blocks, 1xN gave one block |
| Cylinder (+caps) | fixed 31abeb0b | same (uses Circle); 1x1xN was empty |
| Dome, Sphere, Cone | ok | their preview after click 2 is the Circle, now also right for 1 wide |
| Torus (corner/centre, full/hollow) | fixed c934e5a0 | hollow open at the sides when tube thicker than ring; 1x1 empty |
| Arch (full/hollow, thickness), Pyramid | ok | |
| Terrain (5 types, noise, corner/centre, full/hollow) | ok | deterministic, closed skin, nothing floats |
| All modes: click past blocks per axis | fixed 36d0545e | preview showed the shortened shape, server refused "over axis limit" |

Changed: `buildmodes/Circle.java`, `Stairs.java`, `DiagonalLine.java`, `Torus.java`, `BaseBuildMode.java` (limitToAxis public), `systems/BuildRequests.java` (lastPos limited; validateBlockSet untouched), tests `BuildModeShapesTest.java` (new, 21 tests: every mode, exact small sets, negative directions, 1 block, axis limit, world position), `BuildParamsTest.java` (3 recorded hashes: Diagonal Wall, Slope Floor, Torus; Circle/Cylinder hashes unchanged, so normal sizes are block-identical).

Evidence: `cd fabric; ./gradlew build --offline` -> BUILD SUCCESSFUL, 312 tests, 0 failed. `./gradlew runGametest --offline` -> "All 98 required tests passed", BUILD SUCCESSFUL.

Open points
- Even-width narrow round shapes do not reach the click: 2x5 ellipse is 3 long, a 2 wide arch/dome is 1 lower than clicked (+0.4 radius rule; same in preview and build). Not changed: would alter all round shapes.
- Centre start: round shapes reach up to 2x blocks-per-axis wide (limit applies to the radius). Old behaviour, left.
- Three-click modes: second click with no valid position (looking at the sky) leaves the mode stuck until the third click, which sends nothing. Client only, not changed.
- Diagonal Line/Wall are not exact mirror images west vs east (half blocks round one way). Cosmetic.
- "Too many blocks to place. Max: 10000" in the screenshot comes from `validateBlockSet` (server config), the limit worker's method.
- Fix 36d0545e has no automated test (needs a player); unit test covers `limitToAxis` only. Unverified in game.

Manual checklist (rendering, Fabric 1.21.1, creative and survival)
1. Each mode: preview outline = placed blocks after the last click, also building downward and toward -x/-z.
2. Circle/Cylinder: click the same block twice -> 1 block (was nothing); 1 wide ellipse -> a line.
3. Slope Floor 5x9 rise 8, both edge options: top row present. Diagonal Wall 7 by 4: last column present.
4. Hollow Stairs 2 long, 6 high: no floating step. Hollow Torus 3 wide, 7 high: no holes.
5. Survival level 0: Line 20 blocks away -> 16 blocks placed, no "over axis limit" message.
6. With Mirror, Array, Radial Mirror on: preview and result identical, count in the action bar equals placed blocks.
7. At y 319 / -64: blocks outside the world are neither previewed nor placed.

Background tasks: gametest run finished, none running.
