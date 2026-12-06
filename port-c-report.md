# port-c report (INCOMPLETE - context limit reached)

Branch claude/affectionate-leakey-3e49d2 (cut from mc/1.21.11): merge of mc/1.21.1 @ 29deba8b (NOT the later 718928f7) in progress state, committed WIP.
Method: plain `git merge` gives 270 conflicts (rename-modid on both sides). Instead `git merge-tree --write-tree --merge-base=3ae47c20 HEAD mc/1.21.1`
(3ae47c20 = 6.0.0 state on mc/1.21.1) -> 65 conflicts, resolved mostly "theirs" + 1.21.11 API fixes.

## Done
- modid dir renames (assets/items/shaders/lang, recipes with 1.21.2 string syntax), fabric/forge/neoforge build files, README/TESTING, forge-1.21 dir + Fabric SB files removed.
- 1.21.11 API fixes: Identifier, permissions (ServerConfigEditor.levelCheck(PermissionSet)), NBT Optional getters, TagValueInput, BagWeights/ServerSettingsGui GUI rewrite, OutlineRenderTypes x-ray pipeline (DepthTestFunction.NO_DEPTH_TEST), tooltips Consumer, BlockSet.markChanged re-added, LegacyIds OLD_MODIDS in Fabric/Forge/NeoForge.
- `fabric ./gradlew compileJava` GREEN. Gametest classes converted to 1.21.5+ @GameTest(environment=..) style (env JSONs created under data/effortlessbuildingexpanded-gametest).

## Left (not verified)
1. Fabric test sources: compileTestJava/compileGametestJava/compileSmoketestJava still red: ModifierLimitsTest/LegacyIdsTest (Optional NBT getters, Tag import), BalancedBreakingGameTest (check), UndoHistory/Hostile fixes just applied (unchecked), common/src/smoketest ClientScenarios+ServerScenarios (lost 1.21.11 API: GameRules typed, getCompoundOrEmpty, permissions, ValueOutput; merged "theirs" - redo with 3-way vs HEAD), ServerScenarios needs server_config_command test registered in SmokeServerTests + test_instance json (loader SmokeServerTests were deleted on 1.21.11).
2. forge/ and neoforge/ never compiled. Their conflicts were taken "theirs": check NeoForgeNetworking (BuildRequest payload registration, ClientPacketDistributor/playBidirectional), NeoForgeConfigHelper, NeoForgePlatformHelper, BuildingUpgradeHelper/Item, ForgeCommonEvents, Forge networking; SmokeTest* in neoforge/forge.
3. Merge the newer mc/1.21.1 (718928f7: creative cap 100k, LargeBuilds, LargeBuildGameTest, ConfigMigration): `git merge mc/1.21.1` now has a proper base.
4. mod.json gametest entrypoints: add LargeBuildGameTest after (3). UndoHistoryGameTest/RequestChecksGameTest are not registered on 1.21.1 either.
5. Run build-all.ps1, `fabric gradlew test runGametest`, runSmokeServer fabric+neoforge. Then second branch mc/26.1.2 (not started).
Helper scripts (resolvers/err parser) were in the scratchpad $TMP/s (not kept).
