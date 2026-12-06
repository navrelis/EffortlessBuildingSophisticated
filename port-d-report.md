# port-d report: mc/26.2 port of 7.0.0 (branch port-26.2b, from claude/nifty-lederberg-d3aca0)

## State: DONE, all green (nothing pushed)
Commits (oldest first): fe44e277 merge mc/1.21.1 (6.0.0 base via `merge -s ours 3ae47c20`, 68 conflicts), WIP, test/gametest/smoketest
compile fixes, merge of mc/1.21.1 incl. 718928f7 (creative cap, LargeBuilds, ConfigMigration; no conflicts), LargeBuildGameTest
adaptation, LegacyIds old-id fix, gametest fixes. HEAD = see `git log -1`.

## Verification (JAVA_HOME = ~/.gradle/jdks/eclipse_adoptium-25-amd64-windows.2)
- `./build-all.ps1` (build): fabric + neoforge + forge BUILD SUCCESSFUL (Fabric unit tests: 283, 0 failed)
- Fabric `gradlew runGametest`: All 99 required tests passed
- Fabric `runSmokeServer`: BUILD SUCCESSFUL, 0 FAIL; NeoForge `runSmokeServer`: BUILD SUCCESSFUL, 17 PASS, 0 FAIL

## Adaptations to 26.2 (mc/1.21.1 -> 26.2)
- Ids: mod id effortlessbuildingexpanded; LegacyIds.OLD_MODIDS = sophisticatedbuilding, effortlessbuildingremastered (the
  first merge had replaced the old id too: fixed, + tests/ModConfigs comment); legacy mixins/aliases loop over OLD_MODIDS.
- API: Identifier, GuiGraphicsExtractor (BagWeights, ServerSettingsGui extract*), KeyEvent, permissions via PermissionSet
  (ServerConfigEditor.levelCheck), Optional NBT getters, TagValueInput/Output for entity+block entity save/load,
  Inventory.get/setSelectedSlot, GameRules.KEEP_INVENTORY, mc.gui.screen(), ColorCollection banners (`.white()`).
- Gametests: no FabricGameTest/templates; per-batch environment jsons (test_environment/*.json). New: large_build.json
  (LargeBuildGameTest), server_preset.json (preset test shares ConfigScope-custom preset with parallel tests otherwise).
- Smoketest: server_config_command as instance+environment+function; imports/tag APIs adapted.
- Forge-1.21 dir and fabric/neoforge BackpackIntegration files stay deleted (not on 26.2).

## Open points
- Restored after lead check (`-s ours` base dropped them): MaterialCostOverlay tally cache, BlockClusterOutline reuse + 2 tests; other diffs vs mc/1.21.1 are render-API rewrites only.
- Release jars in */release are still the 6.0.0 ones (no 7.0.0 jars built; not part of the task).
- Client smoke (runSmokeClient) not run. Gametest 99 includes flaky-by-order risk for tests using ConfigScope.baseline() in the
  default environment (same cause as server_preset); not seen failing otherwise.
- mc/26.3: same procedure (`git checkout -b port-26.3 mc/26.3; git merge -s ours 3ae47c20; git merge mc/1.21.1`).
- Shared %TEMP% log files collide between parallel sessions: use unique names.
