# creativecap (I10) report, branch creativecap (from mc/1.21.1 29deba8b)
Commits: config 100k; tick-spread + bounded shapes; preview + undo bound; undo/redo chunked + 100k gametest.
## Changed
- Config: creative blocks-at-once 100,000 (range to 1M), creative per-axis 100,000 (to 1M), server hard cap 1,000,000. Survival unchanged. BalancePreset does not cover creative.
- New ServerConfig Memory.maxBlocksPerTick (2048, 64..1M) and Memory.maxUndoBlocks (300,000 per player, undo+redo together).
- systems/LargeBuilds: any place/break/undo/redo with more blocks than maxBlocksPerTick runs in chunks; server-wide budget split equally between running jobs; one undo entry per operation; undo key cancels a running job (partial result kept); logout/dimension change/server stop handled. ProgressiveBreak untouched.
- buildmode/ShapeList: shape generators stop at 1.2M positions (same on client and server); volume-scanning modes (cube, sphere, dome, ...) refuse a click box over 16M blocks (only first block). Line/wall/floor/circle/stairs-type modes exempt (work follows their blocks).
- Preview: ghosts/animations only up to 4096 blocks (PreviewRules.ghostsAllowed), cluster outline up to 16384, above that the bounding box (red when breaking, x-ray cluster outline kept below).
- Undo memory: UndoRedo.trim drops oldest entries beyond maxUndoBlocks; newest entry of a stack always kept.
- Tests: UndoTrimTest, PreviewRulesTest, ServerConfigEditorTest (46 entries, defaults), gametest LargeBuildGameTest.
## Measurements (LargeBuildGameTest, 99,452 stone blocks, creative, headless Fabric gametest server, 98 tests running together)
- 4096/tick: 26 ticks, max tick 52-84 ms. 2048/tick (chosen default): 50 ticks, max tick 48-69 ms over 2 runs; heap delta ~1 MB after GC (BlockEntry objects are held by the test too, so this is the extra state).
- Undo of the same build: before chunking 274 ms in one tick; chunked 15-60 ms max tick.
- Tick time includes the test harness and parallel gametests, so it is an upper bound; ~12 us per block is setBlock itself. Lower maxBlocksPerTick to trade speed for smoother ticks.
## Verified
build-all.ps1 all four loaders OK; fabric `gradlew test` OK; `runGametest` 98/98 pass; runSmokeServer fabric and neoforge exit 0.
## Review fixes
- One large build per player (running job or waiting entry): new place/break/redo refused with action bar message request_large_build_pending; undo key still cancels. Gametest checks the second 100k place is refused (waiting and running), one job.
- config/ConfigMigration: creative blocks 10000, per-axis 1000, server cap 10000 equal to the old default are set to the new default once on first player login, only for files with Version.configVersion < 7 (missing key = 0); then 7 is written, so a later hand-set 10000 stays. ConfigMigrationTest covers both.
- Notes: changelog/PATCH_NOTES_7.0.0.md (CHANGELOG.md exists only on main; entries ready to copy). Re-run: build-all, fabric test, runGametest 98/98, runSmokeServer fabric+neoforge all green. Max tick in the latest gametest run 99 ms includes the test building a second 100k set itself.

## Open points
- The request itself (BuildRequests.positions/BlockSet of 100k) is still built in one tick on the server; not measured separately (first-tick part of the 48-69 ms).
- Client preview recompute of a huge shape is bounded at 1.2M list entries, not by the player's limit.
- Batch.finish/startOperation run per tick: the block-entity undo budget is per tick, not per operation, for chunked builds.
- Survival builds above maxBlocksPerTick (only if survival limits are raised) are also chunked; the "nothing broken" message is skipped for them.
- Not run: runSmokeClient, forge/forge-1.21 smoke.
