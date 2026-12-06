# port-b3 report: Effortless Building Expanded 7.0.0 on mc/1.21.10
Branch claude/lucid-goldberg-41a70c (worktree nifty-lederberg-d3aca0), cut from mc/1.21.10 (16ceb4f1). Nothing pushed.
Method: `git merge -s ours 3ae47c20`, then `git merge mc/1.21.1` (718928f7): 60 conflicts, resolved. Real 3-way merge, so no 7.0.0 features lost (unlike the 1.21.8 fake base).
## Results (all green)
- `./build-all.ps1` (fabric, forge, neoforge `build`): BUILD SUCCESSFUL for all three.
- Fabric `gradlew test runGametest runSmokeServer`: 283 unit tests pass, 99 gametests pass, smoke server 9 checks pass (1 skipped: refused_place_not_charged, by design on Fabric).
- NeoForge `runSmokeServer`: 18 checks, 0 failed, 1 skipped (no Curios back slot).
## Adaptations
- Ids: effortlessbuildingremastered -> effortlessbuildingexpanded everywhere (files, dirs, resources, test envs), except legacy-id lists; mod_version 7.0.0.
- Deleted-on-1.21.10 files (fabric backpack integration, forge-1.21, per-loader SmokeServerTests) stay deleted.
- Recipes: 7.0.0 content in 1.21.2+ ingredient syntax. OutlineRenderTypes: x-ray via RenderPipeline (DepthTestFunction.NO_DEPTH_TEST).
- 1.21.1 API adaptations taken from port-b (1.21.8) as patches: Optional NBT getters, Matrix3x2fStack/nextStratum, selected slot, loadWithComponents, ValueInput/Output.
- 1.21.9 input rework in ServerSettingsGui (renderContent, KeyEvent). BlockSet.markChanged/getChangeCount re-added (1.21.10 had dropped them). BalancedBreaking uses getBuildingUpgradeTier.
- Fabric PlayerData load/save reads every old mod id; NeoForge registerItem aliases all old ids.
- Gametests: 7.0.0 tests converted to environment-json style (one env per old batch, `expectFalse` helper); smoke test_instance json + registration for server_config_command.
## Open points
- ServerConfigEditGameTest preset test sets the preset to `balanced` first: another test leaves `custom` behind (batches share config).
- BuildRequestGameTest picks the queued entry of its own player (entries were shared across tests).
- Restored after lead check: MaterialCostOverlay cache, BlockClusterOutline reuse (+Outliner), 2 unit tests (1.21.10 lacked them). Other 1.21.1-only files absent (StencilElement, PartialItemModelRenderer, RenderTypes, TagDependentIngredientItem) are dead code 1.21.10 removed.
- README/TESTING kept the 1.21.10 text (7.0.0 doc changes of 1.21.1 not merged). Old 6.0.0 release jars untouched. Forge/NeoForge gametests not run (only build + NeoForge smoke).
