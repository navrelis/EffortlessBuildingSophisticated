# port-f report (7.0.0 port, mc/1.21.1 -> mc/1.19.4 -> mc/1.19.2)
Status: 1.19.4 DONE (port-f2, branch port-1.19.4b); 1.19.2 NOT started.

## mc/1.19.4 (branch port-1.19.4b, from claude/intelligent-chatterjee-e7af83)
- Method: `git merge` has 287 conflicts (merge base is 4.3.0), so the 7.0.0 range was applied as a 3-way patch:
  `git diff --binary -M release-600-1.21.1 mc/1.21.1 | git apply --3way --index` (excluding neoforge/, forge-1.21/,
  deleted packets, recipes, lang), conflicts by hand. Same for 718928f7: `git diff --binary -M 29deba8b mc/1.21.1 -- . ':!neoforge' ':!forge-1.21' | git apply --3way --index`
  (39 files, no conflicts; only `player.level()` -> `player.level` in LargeBuilds). Recommended for 1.19.2 too.
- Done: all 7.0.0 features incl. 718928f7 (creative cap 100k, LargeBuilds chunking, one large build per player, preview cap,
  bounded undo, ConfigMigration). Packets as ModPayload, HelloPacket protocol 2, recipes in 1.19.4 "recipes/" format.
- Fixes in port-f2: GameTestSupport.sentPayloads also decodes Fabric-only ServerConfigSyncPacket (not in CLIENTBOUND);
  BuildRequestGameTest picks the queue entry of its own player (the queue is global, leftovers broke it flakily);
  ForgeLegacyIds used removed `LegacyIds.oldId` -> loops `oldIds`.
- Feature check vs mc/1.21.1: no main source class or data file (20 recipes) missing. Not ported (1.21-only tests/helpers):
  MaterialCostOverlayCacheTest, BlockClusterOutlineReuseTest, VanillaFakePlayers, smoketest_empty.nbt. ClientScenarios 5.1.0 skipped (absent before).
## Evidence (HEAD, all run on this branch)
- `pwsh ./build-all.ps1`: fabric + forge BUILD SUCCESSFUL, exit 0. Fabric unit tests: 283 tests, 0 failures.
- `fabric gradlew runGametest`: All 98 required tests passed.
- `fabric gradlew runSmokeServer`: PASSED (15 checks, 0 failed; 14 gametests passed).
- `forge gradlew runSmokeServer`: PASSED (9 checks, 0 failed).
## Open points
- Forge networking/mods.toml verified only by smoke server (no Forge client run).
- Forge has no GameTests.
## mc/1.19.2: not started.
