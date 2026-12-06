# port-a report (7.0.0 port mc/1.21.1 -> 1.21.4, 1.21.5)

## 1.21.4: DONE, branch claude/inspiring-lumiere-a1896c, commit bc9e12d7 (merge of mc/1.21.1 @ 718928f7)
- Direct merge with the real merge base (56a1ceeb) gave 255 conflicts (renames). Instead: `git merge -s ours 3ae47c20`
  (mc/1.21.1 "6.0.0 jars", treated as already ported), then `git merge mc/1.21.1`: 36 conflicts, resolved by hand.
- Because 1.21.4 lagged mc/1.21.1 6.0.0 in some features (B5 perf: BlockSet.markChanged/changeCount, MaterialCostOverlay cache,
  BlockClusterOutline reuse, 2 unit tests) the "-s ours" base dropped them; restored from mc/1.21.1. Check the same on future ports.
- Adapted: recipes (7.0.0 ingredients converted to 1.21.4 string format), OutlineRenderTypes xray (TriState, no CULL shader),
  IBackpackIntegration tier API (getBuildingUpgradeTier), WeightedRandomizerBagItem ctor(Item.Properties), ServerSettingsGui
  (scrollAmount/scrollBarX), gametests (recipeAccess, CompoundTag import), ClientScenarios imports, LegacyRegistryNamesMixin
  (Forge: registry get), NeoForge registerItem keeps Function<Properties,T> + LegacyIds.oldIds aliases. Fabric SB files stay deleted
  (no SB on Fabric 1.21.4), forge-1.21/ (1.21.1-only module) removed. mod_version 7.0.0.
- Verified: build-all.ps1 green (fabric/neoforge/forge); unit tests fabric 290 / neoforge 268 / forge 268, 0 failures;
  Fabric runGametest 98/98; runSmokeServer Fabric 9 checks (1 skip, as on 1.21.1), NeoForge 18/18, Forge 9/9 (checked before merging
  the I10 creativecap commits; after them: Fabric+NeoForge smoke + gametest re-run green, Forge build only).
- Not done: runSmokeClient (not requested); README/TESTING taken from mc/1.21.1 with version strings sed-replaced (still mention
  1.21.1 specifics such as forge-1.21, Fabric SB).

## 1.21.5: NOT FINISHED. Branch port-1.21.5 (cut from mc/1.21.5), WIP merge commit, DOES NOT COMPILE
- Method that works: `git merge -s ours mc/1.21.4` then `git merge claude/inspiring-lumiere-a1896c` (port-1.21.4) -> only 28 conflicts.
- Conflict hunks were taken from the 1.21.4 port ("theirs") in common/gametest/smoketest, `ours` (+remastered->expanded sed) in
  forge/build.gradle, pack.mcmeta, SmokeWindowMixin, ForgeSmokeTest, SmokeTestNeoForge, BuildingUpgradeItem; OutlineRenderTypes xray
  rewritten with RenderPipeline (DepthTestFunction.NO_DEPTH_TEST; not visually checked). *SmokeServerTests loader files deleted
  (1.21.5 uses common SmokeServerTests).
- Left to do (compile-driven, `./build-all.ps1`): 1.21.5 API on hunks that came from the 1.21.4 side:
  NBT getters (getCompound->getCompoundOrEmpty, getLongArray().orElse, getInt->getIntOr, getAllKeys->keySet),
  appendHoverText(TooltipDisplay, Consumer) in AbstractRandomizerBagItem/ReachUpgrade1-3/WeightedRandomizerBagItem,
  `remastered`->`expanded` in changed strings, GameTestHelper API in fabric gametests (`@GameTest` from fabric v1, no FabricGameTest,
  `helper.assertTrue(c,"m")` -> expectTrue, `batch=`/`timeoutTicks=` -> test_environment JSON `effortlessbuildingexpanded-gametest:<name>`
  + data/*/test_environment/*.json for new batches (balanced_progress, balanced_undo_cancel, ... see BalancedBreakingGameTest), player.moveTo->snapTo,
  inventory.selected->get/setSelectedSlot), recipes/items/assets duplicated dirs `effortlessbuildingremastered` vs `expanded`
  (AU/UA leftovers: assets/.../items/*.json still under effortlessbuildingremastered; recipes need the 1.21.5 format),
  README/TESTING version strings, then Fabric test+runGametest+runSmokeServer, NeoForge/Forge runSmokeServer.
- Also re-check the "-s ours base drops lagging features" issue as for 1.21.4.
