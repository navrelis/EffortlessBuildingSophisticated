# port-b report (1.21.8 / 1.21.10) - UNFINISHED, context limit reached
Branch claude/fervent-cray-850d0e (cut from mc/1.21.8). Nothing pushed.
## Done (1.21.8, committed as WIP, not release-ready)
- Merged mc/1.21.1 (tip 718928f7) into 1.21.8. IMPORTANT: plain `git merge` has 268 conflicts (old merge-base 56a1ceeb). I used a fake base: commit with HEAD's tree and parents (HEAD, 3ae47c20=1.21.1 6.0.0), then merge. This LOSES 1.21.1 features absent on 1.21.8 (B3/B5 perf etc.): I re-added BlockSet.markChanged/getChangeCount, MaterialCostOverlay cache, BlockClusterOutline reuse (+tests), IBackpackIntegration.getBuildingUpgradeState (default combines tier+max). Check other 7.0.0-vs-6.0.0 losses with `git diff mc/1.21.1 -- common/src/main/java` (look at '-' lines that are not API changes).
- Renamed all remastered ids/paths to effortlessbuildingexpanded (resources, smoketest json, gametest env dir), mod_version 7.0.0 (gradle/shared.properties).
- Adapted: OutlineRenderTypes x-ray (RenderPipeline with DepthTestFunction.NO_DEPTH_TEST), BagWeights (Matrix3x2fStack/nextStratum tooltip), ServerSettingsGui (scrollAmount/scrollBarX/setTooltipForNextFrame), ModifierLimits/WeightedRandomizerBagItem/UndoRedo (new NBT API), selected -> getSelectedSlot(), FabricPlayerData OLD_MODIDS loop, NeoForge registerItem alias loop.
- Gametests (fabric): converted theirs' tests to 1.21.8 style via script (environment json per batch, expectTrue/expectFalse helpers added to GameTestSupport).
- `fabric: gradlew compileJava` GREEN (exit 0).
## Left
- Fabric: compileTestJava (LegacyIdsTest line ~58 getLongArray; ModifierLimitsTest getList/getCompound/getString -> *OrEmpty/*Or APIs), compileGametestJava (LargeBuildGameTest still old API: run gt.js-like edits; then fix remaining errors), compileSmoketestJava (ServerScenarios taken from theirs, needs 1.21.8 API: TagValueOutput, ItemStack.CODEC; ClientScenarios took 1.21.8 side only; smoketest test_instance json for server_config_command missing).
- Then `gradlew test runGametest runSmokeServer` fabric; neoforge + forge compile/build (neoforge BackpackIntegration: getBuildingUpgradeState/createBuildingUpgrade not ported), build-all.ps1, SHA256SUMS/release jars still old 6.0.0 names.
- Removed old release jars? No: release/*.jar of 6.0.0 untouched.
- 1.21.10 port not started.
