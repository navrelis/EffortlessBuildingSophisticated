# port-c report: 7.0.0 port to mc/1.21.11 (branch port-1.21.11b, finished by port-c2)

Base: claude/affectionate-leakey-3e49d2 (75b5725e, merge of mc/1.21.1 @ 29deba8b via merge-tree with base 3ae47c20, because a plain merge gives 270 rename-modid conflicts).
Then `git merge mc/1.21.1` (718928f7: creative cap, LargeBuilds, ConfigMigration): clean, no conflicts, compiled without changes.

## Done after the WIP
- Fabric test/gametest/smoketest compile: Optional NBT getters (ModifierLimitsTest, LegacyIdsTest), GameProfile.id(), LargeBuildGameTest to @GameTest(maxTicks) style, smoketest: imports lost in merge, GameRules typed (server.overworld().getGameRules().get/set(KEEP_INVENTORY)), Inventory get/setSelectedSlot, PermissionSet, TagValueInput/Output, ItemStack.OPTIONAL_CODEC, keySet().
- Smoketest data dirs (common smoketest, smoketestBackpacks, neoforge smoketest) moved to modid effortlessbuildingexpanded (still had effortlessbuildingremastered); server_config_command registered in SmokeServerTests + test_instance/test_environment.
- Forge and NeoForge compile (main, test, smoketest) with no further changes.
- Gametests are run in parallel on 1.21.11 (batches per environment). BuildRequestGameTest + ServerConfigEditGameTest: one environment per test (isolated_req_N / isolated_cfg_N). GameTestSupport.ConfigScope: only the outermost scope saves/restores (parallel baseline() leaked preset "custom" into the saved config).

- MaterialCostOverlay cache + BlockClusterOutline/Outliner reuse (6.0.0 perf) ported from mc/26.2 with 1.21.11 GuiGraphics names.

## Verification (all green)
- `./build-all.ps1`: All loader builds succeeded (fabric, forge, neoforge).
- Unit tests: fabric 290 (incl. MaterialCostOverlayCacheTest, BlockClusterOutlineReuseTest), neoforge 261, forge 261, 0 failures (`gradlew test`).
- Fabric `gradlew runGametest`: 99 game tests, all required passed (run twice, exit 0).
- Fabric `runSmokeServer`: PASSED 9 checks, 0 failed, 1 skipped (refused_place_not_charged: Fabric has no place event; ChargeGameTest covers it).
- NeoForge `runSmokeServer`: PASSED 18 checks, 0 failed, 1 skipped (sb.worn_backpack: no Curios slot).
- Not run: Forge runSmokeServer, client smoke tests, gametest on neoforge/forge (none exist).

## Open points
- If build/gametest/config in fabric holds "preset": "custom" from an older run, delete it (stale config makes the preset gametest fail).
- LegacyIds/ModConfigs/mixin accessor name still mention effortlessbuildingremastered on purpose (legacy migration; accessor method prefix).
- mc/26.1.2 port not started.
