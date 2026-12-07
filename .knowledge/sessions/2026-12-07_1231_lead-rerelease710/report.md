# Lead #10: 7.1.0 re-release, report

## Done
- Smoke run rerelease-710b (all 51 builds). Then targeted reruns: 710c (1.20.4 neoforge, 1.21.4 forge) and 710d (1.21.8, 26.1.2, 26.2 neoforge). All pass or warn.
- Fixes:
  - mc/1.20.4: client-bound NeoForge payloads use the current client player (the power level was lost after a respawn). Commits 5df63ad5 and bfa6ec6f (neoforge jar rebuilt, still 7.1.0).
  - mc/1.21.4: the forge failure was stale build/sourceSets assets. The release jars were clean; only build output was deleted.
  - All 18 mc/* branches: smoketest player_settings_gui waits 40 ticks for NeoForge's config watcher reload (test-only change).
- Lead screenshot sweep (outliers + contact sheets for radial_menu, art_inventory, sb switch, settings): no defects. The pre-1.20.5 glass background has no blur, as expected.
- Pushed main and all mc/*. CurseForge: 51 files live, ids 10111781-10111865. Backups are in local/*.before-reupload.json.
- GitHub releases v7.1.0+<mc> for all 18 branches (51 jars).
- Benchmark (HF17, bench worker): normal and extreme suites, 5 runs each, merged into main. Card 13 rebuilt.

## Open
- The user re-uploads release/curseforge-design/out/13-why-expanded.png; the lead then swaps its URL and alt text in the CF description.
- Worker/worktree cleanup: `cleanup --all` was denied by the auto-mode classifier. bench, cfgfix and the other idle workers plus the gtfix/smokefix/wheelfix/itemfix/fix711 branches remain.

## Manual checks
- In game on 1.20.4 NeoForge: die and respawn in survival; the power level HUD keeps its level without a relog.
