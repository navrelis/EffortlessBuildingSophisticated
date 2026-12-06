# 1.19.2 port of 7.0.0 (port-f2), branch port-1.19.2
Method: `git merge -s ours 653b1e79`, then `git merge mc/1.19.4` (14 conflicts), resolved to 1.19.4's 7.0.0 code adapted to 1.19.2.
- Conflicts: forge/gradle.properties + smoketest pack.mcmeta kept 1.19.2 (Forge 43.5.2, pack_format 9, Curios/Backpacks); forge/build.gradle
  kept 1.19.2 (smoketest mod id renamed); README/TESTING merged (1.19.2 notes, Expanded names); tests/smoketest took 1.19.4 + API fixes.
- Renamed remaining `effortlessbuildingremastered` -> `effortlessbuildingexpanded` in forge/ (lang keys, mixin accessor), forge-1.19/ (smoketest mod, props).
- 1.19.2 API adaptations: Button constructor (no builder/Tooltip: hoveredTooltip drawn in render, as PlayerSettingsGui), AbstractWidget x/y fields,
  BagWeights drawInBatch(boolean) + Button ctor, Vector4f x()/y()/z()/w(), UndoRedo own sizeInBytes (no CompoundTag#sizeInBytes),
  gametests: static GameTestSupport.assertTrue (no helper.assertTrue), ServerPlayer(..., null), Registry.ITEM, Recipe#assemble(input),
  OAK_SIGN instead of hanging sign, CommonConfigSyncPacket.values() is a List on 1.19.2.
## Evidence (HEAD d01b42b7)
- `pwsh ./build-all.ps1` (fabric, forge, forge-1.19): all BUILD SUCCESSFUL, exit 0 (unit tests run in build).
- fabric `runGametest`: All 98 required tests passed.
- `runSmokeServer`: fabric PASSED 15/15, forge PASSED 9/9, forge-1.19 PASSED 9/9.
- File-list check vs mc/1.19.4 (common/src/main/java, common/src/test, fabric/src/gametest/java, fabric/src/test): identical lists;
  72 files differ by 1.19.2 API only. Has LargeBuilds, ConfigMigration, MaterialCostOverlayCacheTest, BlockClusterOutlineReuseTest,
  LargeBuildGameTest; OLD_MODIDS = sophisticatedbuilding + effortlessbuildingremastered; no ServerPlaceBlocksPacket/ServerBreakBlocksPacket.
## Open points
- Release jars under */release still 6.0.0; Forge only smoke-server tested (no client run). Unit test count not summed (build green).
