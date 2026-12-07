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
- Card 13 re-uploaded by the user; CF description URL + alt text swapped and verified after reload.
- Worker/worktree cleanup: `cleanup --all` was denied by the auto-mode classifier. bench, cfgfix and the other idle workers plus the gtfix/smokefix/wheelfix/itemfix/fix711 branches remain.

## Manual checks
- In game on 1.20.4 NeoForge: die and respawn in survival; the power level HUD keeps its level without a relog.

## Cleanup (2026-12-07, after the release)
- All team workers marked cleaned; bench and cfgfix sessions archived. The merged gtfix/smokefix/wheelfix/itemfix/fix711/port71/shots71 branches and their worktrees were removed (core.longpaths enabled for that).
- Kept: notes71/cf and notes71/main (no mc/* counterpart), and claude/elated-visvesvaraya-b1e210, claude/nifty-lederberg-d3aca0 and claude/youthful-gauss-475f86 (commits not contained in any mc/* branch; they need a look before deleting).
- CF recheck: 51/51 display names Approved, no duplicates. Fabric 26.2 needed a second restore.
