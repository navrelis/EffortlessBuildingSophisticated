# port-g2 report (7.0.0 port, mc/1.21.1 -> mc/1.18.2 / mc/1.18.1)

## mc/1.18.2 - branch port-1.18.2b, head ae2a2ce9: DONE
- Fabric gametest/test/smoketest sources fixed; Forge smoke `server_config_command` added; Fabric outdated-client join hint added.
- Merged mc/1.21.1 (creative cap/LargeBuilds); LargeBuilds uses getLevel(); AllIcons no longer triggers SophisticatedBuilding clinit.
- Fixed 15 recipe JSONs that carried committed conflict markers.
- Forge smoke fake player overrides position()/blockPosition() (Forge 1.18 FakePlayer reports the origin).
- 6.0.0 perf restore from cbf0314a (MaterialCostOverlay cachedCosts, BlockClusterOutline reuse, 2 unit tests); BuildRequestGameTest takes its own player's delayed entry.
- Verified: build-all OK (290 unit tests); Fabric runGametest 98/98; runSmokeServer Fabric 9 checks 0 failed (1 skipped), Forge 15 checks 0 failed.
- I10 files present (LargeBuilds, ShapeList, ConfigMigration, UndoTrimTest, ConfigMigrationTest, LargeBuildGameTest, gametest fabric.mod.json); OLD_MODIDS has both ids; no ServerPlace/BreakBlocksPacket.

## mc/1.18.1 - branch port-1.18.1: DONE (head: see git log)
- Branches have diverged histories: diff(mc/1.18.2..mc/1.18.1) applied onto the port tree (LegacyIds.remap(registry,key), accesswidener, gradle, nbt); forge-1.18 folder ported; `merge -s ours mc/1.18.1` records it.
- Same perf restore carried over.
- Verified: build-all OK (fabric, forge, forge-1.18; 290 unit tests); Fabric runGametest 98/98 + 8 smoke gametests; runSmokeServer Fabric 9 checks (1 skipped), Forge 15, forge-1.18 15, 0 failed.
- Open: BuildRequestGameTest flake seen once on 1.18.2 before the fix (not seen since).
