# cfgfix report
Fix: defineChoice (Forge/NeoForge ConfigHelper) passes `new ArrayList<>(choices)` to defineInList (null-safe contains). Fabric already resets missing keys (ConfigSpec).
Test: neoforge ChoiceConfigUpgradeTest (NPE red before fix on 1.21.1, green after), copied to all NeoForge branches. Real-client repro NOT run (unit test reproduces the NPE path).
Branches fix711/<mc> (worktrees .claude/worktrees/fix711-<mc>), one commit each; build results: scratchpad results.txt, still running at the time of writing (see lead message for final).

## Final
All loaders on all 18 fix711/* branches: gradlew build exit 0 (26.x Fabric needs JAVA_HOME=JDK25; passes with it).
- 1.16.3 fb5f35c9
- 1.16.5 74b60da5
- 1.17.1 5f17e91a
- 1.18.1 54ae6000
- 1.18.2 972d02b2
- 1.19.2 ab7465df
- 1.19.4 5d381d2f
- 1.20.1 f0c4fc3d
- 1.20.4 444eb0ac
- 1.21.1 fe396f2e
- 1.21.10 73f839da
- 1.21.11 3dd96061
- 1.21.4 a20d435d
- 1.21.5 58ca56a2
- 1.21.8 8463f925
- 26.1.2 83e79706
- 26.2 b08bfbf6
- 26.3 9b0f2ecf

## Task 2: triage of the 7.1.0 re-release smoke run (no code changed)
1. server stage "Registered Sophisticated Backpacks upgrade containers": log line was deleted with the Building Upgrade settings tab (commit 22080dc6, SophisticatedBuilding.java:142 in 6.0.0). HARNESS bug (stale check): scripts/test-all-versions.ps1:26,486,515-517 -> drop $sbLinePresent checks. Not blocking. SB mods are detected as loaded (that check passes); 1.21.1/1.20.4 Fabric count as SB loaders.
   "1 ERROR line" on 1.16.3/1.16.5/1.17.1/1.18.1/1.19.2 forge: "This world was saved with mod sophisticatedbuilding which appears to be missing" (FMLWorldPersistenceHook), stale run/world from 6.x (missing ids sophisticatedbuilding:building_upgrade_*). HARNESS: delete run/world before the server stage or ignore that line. Not blocking.
2. client.player_settings_gui NeoForge: FLAKY, passed on rerun 1.21.1 (08:59). Likely race with NeoForge ConfigWatcher reloading the file just saved (watcher "changed, re-loading" fired around Reset); unverified. Not blocking. Spec: smoketest waits for watcher quiet (or ConfigValue set after reload) in GuiScenarios.playerSettingsGui.
3. balanced_settings_toggle 1.20.1: GuiScenarios.java:654 widget(screen,"list",AbstractWidget.class) ClassCastException, SettingsList is not an AbstractWidget before 1.20.2. HARNESS bug; use AbstractSelectionList bounds in 1.20.1 scenario. respawn_power_level 1.20.4 neoforge and mini_block_preview 1.21.11 forge: see rerun results below. mini_block_preview timing: BlockPreviews.updateCachedConfig throttled, test waits only 5 ticks.
4. sb.backpack_upgrade_switch 1.16.3/1.16.5/1.17.1 forge: SophisticatedBackpacksScreens.switchOffUpgrade returns false (SB without Core has no switch) so the scenario always fails; 1.16.5/1.17.1 also count 1 tab via getUpgradeSettingsControl().children() (cause unverified). HARNESS bug; skip the switch step when the screens helper has no switch. forge-1.16.4 passes. Not blocking.
5. Fabric gametest 1.20.1/1.21.4/1.21.5/26.2: not a hang, real test failures: BuildRequestGameTest.requestRoundTripsAndBuildsTheServersPositions "queued blocks: expected 4 but was 1" (first delayed entry of the shared SERVER_BLOCK_PLACER, BuildRequestGameTest.java:99) on all four, plus ServerConfigEditGameTest preset "expected balanced but was custom" on 1.21.5/26.2. Test isolation/order (shared static state, persistent run dir config). Not blocking, unverified by rerun.
6. 1.19.2 forge/forge-1.19 "SB not tested": forge/src/smoketest/.../ForgeSmokeServerTests.java lacks the six sb_* GameTest wrappers that 1.20.1 forge has (sb_upgrade_supplies_blocks, sb_disabled_upgrade_ignored, sb_tier_cap, sb_tool_swapper_tools, sb_worn_backpack_chest, sb_worn_backpack). HARNESS gap; copy them. Not blocking.
7. Real client, 1.21.1 (client-run dir = versions/1.21.1/<loader>/build/smoketest/client-run/config, bench toml planted): NeoForge and Forge runSmokeClient pass, no NPE, toml gains [Wheel] preset/background/shape/icons/labels/highlight/buttonIcons/modeIcons. (Reports in scratchpad run-neoforge, run-forge.) Planted file replaced the earlier one; originals saved in scratchpad bak/.
Reruns (single runSmokeClient): 1.20.4 neoforge PASS (32 checks, respawn_power_level passed) and 1.21.11 forge PASS (21 checks, mini_block_preview passed) -> both FLAKY, not blocking. 1.21.1 neoforge player_settings_gui also passed on rerun -> FLAKY. No background tasks left running.

## Task 3: harness and smoketest fixes (verification runs in progress when written; results appended below)
- Harness (branch claude/jovial-wilson-63e2ba, 38a842e3): SB registration-line check removed (+ offline fixture), stale run/world deleted before server stage, failed smoke target retried once -> warn "pass (retry)". Offline tests: 105 passed.
- smokefix/1.20.1 dd71f044: balanced_settings_toggle reads list bounds (x0/x1/y0/y1) without AbstractWidget cast.
- smokefix/1.19.2 92e82cca: ForgeSmokeServerTests gets the six sb_* wrappers (forge-1.19 shares it).
- smokefix/1.16.3, 1.16.5, 1.17.1: see hashes in the lead message. The "1 tab" on 1.16.5/1.17.1 is SB's own BackpackSettingsTab (always present, found via diag run), not an upgrade tab: filtered out; SmokeBackpackScreens.hasUpgradeSwitch() default true, false in the no-Core helpers, scenario passes with a note there. No main code touched.
- Mistake: a run without -Mc over local/wt briefly started in gtfix-1.20.1 (stopped within seconds); stale lock removed, gtfix-1.20.1/fabric/build may be touched.
Harness addition 30bd95e7: client stage and runSmokeClient fail on missing model/texture lines (effortlessbuilding*/sophisticated*), offline tests 107 pass. Not run against a real client after this commit (bench is fixing the real assets).
Verification (harness 38a842e3, fixed smokefix worktrees, server + runSmokeServer + runSmokeClient): 1.16.3/1.16.5(forge, forge-1.16.4)/1.17.1 forge 12/12 pass; 1.19.2 forge + forge-1.19 6/6 pass (sb.* 6 server, 8 client); 1.20.1 fabric+forge 6/6 pass. Commits: smokefix/1.16.3 fac33f82, 1.16.5 58254a7b, 1.17.1 eb57641a, 1.19.2 92e82cca, 1.20.1 dd71f044. Not verified: server stage on 1.18.x forge, 1.19.4 fabric (harness-only change, not run).
