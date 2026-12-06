## Task: finish 1.19.4 port (port-f2), branch port-1.19.4b, HEAD 9bfde54b
- Fixed 2 Fabric GameTests (GameTestSupport.sentPayloads decodes ServerConfigSyncPacket; BuildRequestGameTest picks own queue entry), Forge ForgeLegacyIds oldIds.
- Merged mc/1.21.1 718928f7 via 3-way patch (39 files); LargeBuilds player.level().
- Evidence: build-all.ps1 green (283 unit tests, 0 failed); fabric runGametest 98/98; runSmokeServer fabric 15/15, forge 9/9.
- Open: Forge only smoke-tested (no client). Not ported: 1.21-only tests MaterialCostOverlayCacheTest, BlockClusterOutlineReuseTest, VanillaFakePlayers.
- Details in port-f-report.md. No background tasks running.
