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

## 1.21.5: branch port-1.21.5b (from port-1.21.5 WIP fd87ab18); builds green, smoke partly verified
- Compile fixes (30a4c3c2): NBT Optional getters, appendHoverText(TooltipDisplay, Consumer), selected-slot API, fabric gametests on @GameTest v1 with test_environment JSON (effortlessbuildingexpanded-gametest), expectTrue/expectFalse helpers, UndoRedo block-entity id compare (was silently always false).
- 969cbcd3: leftover effortlessbuildingremastered assets/items, shaders, smoketest data moved to effortlessbuildingexpanded (fixed the Fabric smoke watchdog hang).
- Verified: build-all (fabric, forge, neoforge) green; Fabric test 290 unit tests, runGametest 99 passed, runSmokeServer PASSED (8 checks).
- Present in tree: LargeBuilds, ShapeList, ConfigMigration, UndoTrimTest, ConfigMigrationTest, LargeBuildGameTest (+large_build.json), MaterialCostOverlay cachedCosts, MaterialCostOverlayCacheTest, BlockClusterOutlineReuseTest; OLD_MODIDS has both old ids; no ServerPlaceBlocksPacket/ServerBreakBlocksPacket.
- NOT verified: NeoForge/Forge runSmokeServer (run blocked by permission), x-ray RenderPipeline outline visual check, BagWeights depth-test calls removed (RenderSystem gone in 1.21.5).
