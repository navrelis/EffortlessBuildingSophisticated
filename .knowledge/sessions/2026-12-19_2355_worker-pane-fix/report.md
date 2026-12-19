# pane-fix: issue 8, batch-placed panes/fences/walls connect (commit aa780cda)

Changed: new common/.../utilities/ConnectingBlocks.java; BlockHelper.placeSchematicBlock (state from neighbours);
BlockPlacerHelper.placeBlock (neighbour updates after the place events); BlockPreviews (joined ghost state);
new fabric gametest ConnectingBlocksGameTest (+ fabric.mod.json entry).

Evidence:
- Red before fix: runGametest, 5 required tests failed (row, corner, full block later, fence, 2-high wall).
- Green after: runGametest "All 106 required tests passed" (corner/replace/undo/redo, gap, removal, stairs, preview).
- ./build-all.ps1 exit 0 (fabric, forge, forge-1.21, neoforge); gradlew test --rerun green on fabric, forge, neoforge.
- Break path needed no change (setBlockAndUpdate already updates shapes). Undo/redo use placeSchematicBlock too.

Not checked: nothing tried in a running client (preview rendering only via the state function in a GameTest);
NeoForge/Forge placement not run in-world; forge-1.21 unit tests not rerun separately.

Open points / assumptions:
- Connecting neighbours are updated after any placement (also e.g. stone next to a pane), no other neighbour is.
- Preview: existing world panes are not redrawn; a wall's post/tall look ignores a planned wall above it.
- A connecting block already in the world in exactly the connected state now counts as "already there".
- Port note: BlockState.updateShape / updateFromNeighbourShapes signatures differ on newer MC versions.
- No separate unit test: updateShape needs a level.
- No sub-loader forge-1.21 change needed (common/ only).
