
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

## bench: normal / extreme suites (lead #10)
- Merged main first. `Scenario.java`: `suite()` (normal = floor_1k x3, cube_8k x2; extreme = cube_30k place/break/undo, cube_100k place/break); `cube_97k_place` replaced by `cube_100k_place/break` (47^3 = 103,823, feet 23.5/-7/23.5, Kind.OURS_ONLY). `BenchClient`: `-Scenarios` accepts a suite name.
- `run-bench.ps1`: `-Suite normal|extreme|all` (default all); `Set-OursLimits` (creative limit 110,000, minimal config in server and client dir), `Set-OriginalLimits` (world `effortlessbuilding/server_config.json`, creative 100,000 = its clamp max, upstream ServerConfig.java:83). Re-running one suite keeps the other suite's records.
- `Aggregate.ps1`: summary.md has "Normal test" and "Extreme test", each with speed/lag, network, frames, heap tables; original on cube_100k with 0 blocks -> "not possible (cap 100,000)".
- Verified: Aggregate runs on the old data, PowerShell parses. NOT verified: Java compile of the harness, no game run, ours' minimal Fabric config name `effortlessbuildingexpanded-common.json` and that a partial config is accepted.
- Open: cube_30k_undo put in extreme (not named in the brief). Commit: see git log "bench: normal and extreme suites".

## bench: 97k cube and 1-run check (lead #10)
- `cube_97k` (46^3) replaces the 100k cube; ours at its 100,000 default, original raised to its max 100,000 (`Set-OriginalLimits`). Both harnesses compile (gradle build exit 0).
- 1-run check on fabric (floor_1k_place, cube_97k_place, both mods): exit 0, both suites in summary.md. Its data is committed as an interim state; the full run (-Suite all) is still in progress in the background and will overwrite it. Final numbers follow in a later section.
- Interim: full run (-Suite all) in progress; neoforge/startup data committed as written so far, still not final (benchmark.md and card 13 follow after EXIT).

## bench: full run, card 13 (lead #10)
- Full run -Suite all done (both loaders, 5 runs + warm-up, 5/5 complete everywhere); data in docs/comparison/data. Aggregate.ps1 now writes CSV with invariant decimals.
- Card 13 rebuilt (Normal/Extreme stats, trade-off note, grouped list); description.template.md alt text updated. No wiki page quotes numbers.
- In progress: checklist re-run (-Checklist, interim data committed), then benchmark.md (draft done, checklist section pending).
- Done: checklist re-run (original fails Pyramid/Cone/Mound/thickness/adventure/break+place veto; survival undo inconclusive for all); docs/comparison/benchmark.md rewritten with Normal test and Extreme test sections (tables generated from summary-building.csv), original's wins listed. Unverified: Fabric config-file name only mattered for the dropped 110k limit (no longer used).
