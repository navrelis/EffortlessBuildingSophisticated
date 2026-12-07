
## Task gtfix (Fabric GameTests, test code only)
Branches (worktrees local/wt/gtfix-<mc>), one commit each, `git diff mc/<mc>..gtfix/<mc> --stat` = 2 test files only:
gtfix/1.20.1 9751194f, gtfix/1.21.4 05868e0a, gtfix/1.21.5 05ed6ace, gtfix/26.2 c66e5830.
Causes: (1) BuildRequestGameTest took `getDelayedEntries().iterator().next()` = any queued entry, not its player's; now `entryOf(player)`.
(2) ServerConfigEditGameTest preset test assumed the default preset, but other tests' ConfigScope.baseline() leave it on "custom" while running; the test now runs `ebe config reset Preset.preset` first.
Evidence: `runGametest --no-daemon` run 2x per branch, all pass: 1.20.1 and 1.21.4 "All 98 required tests passed", 1.21.5 and 26.2 "All 99" (26.2 with JDK 25). Logs local/wt/gtfix-<mc>-{1,2}.log.
Other Fabric branches: NOT unaffected, same latent code. BuildRequest `iterator().next()`: mc/1.20.4, 1.21.1, 1.21.11. Preset line: all fabric branches 1.16.3-26.3. They passed in the re-release run by test order luck; same two edits apply (not done, not verified).

## gtfix extension, wheelfix, itemfix
gtfix (test only, Fabric gametest passed once): 1.17.1 1cc34162, 1.18.1 98b85619, 1.18.2 0d5804e7, 1.19.2 9e61ef92, 1.19.4 fa0db236, 1.20.4 992f6f3a, 1.21.1 b4be80e5 (not run), 1.21.8 53360f34, 1.21.10 c4ce787b, 1.21.11 8c3ed88e, 26.3 cdb8d0bd. 1.16.3/1.16.5/26.1.2 had the fix already.
wheelfix: cause = vanilla blit in 1.16/1.17 takes texture height before width (GuiGraphics shim passed width, height). Branches wheelfix/1.16.3, 1.16.5, 1.17.1; source fix + "release: 7.1.0 jars (wheel icon fix)" commits (see git log -2 of each).
itemfix/1.21.4: items/*.json were left under assets/effortlessbuildingremastered (only branch affected); moved to effortlessbuildingexpanded, ids fixed; jars rebuilt; runSmokeClient fabric/forge/neoforge: 0 "Missing block model".
Smoke: wheelfix fabric 1.16.3/1.16.5/1.17.1 and forge-1.16.4 pass; forge 1.16.3/1.16.5/1.17.1 exit 1 on sb.backpack_upgrade_switch, identical to the baseline run (not caused by this, cfgfix area). Screenshots: local/wt/wheelfix-<mc>-smoke/<loader>/screenshots/radial_menu.png (viewed 1.16.3 fabric only: icons correct; others not viewed), local/wt/itemfix-1.21.4-smoke/<loader>/screenshots/art_inventory.png (viewed neoforge only).
