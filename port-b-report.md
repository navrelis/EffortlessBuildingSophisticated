# port-b report (1.21.8) - finished by port-b2
Branch claude/blissful-bassi-ef96cd (cut from claude/fervent-cray-850d0e, port-b WIP 32fc0adb). Nothing pushed.
## Method (port-b)
- Merged mc/1.21.1 (718928f7) with a fake merge base (plain merge = 268 conflicts), renamed ids to effortlessbuildingexpanded, mod_version 7.0.0.
- Re-added what the fake base lost: BlockSet.markChanged/getChangeCount, MaterialCostOverlay cache, BlockClusterOutline reuse, IBackpackIntegration.getBuildingUpgradeState (default = tier + max, two scans; NeoForge now overrides it with the single scan; audit of removed methods vs mc/1.21.1 found no other 7.0.0 loss).
## Done by port-b2 (all verified)
- Test/gametest/smoketest compile on 1.21.8 NBT/GameTest APIs (getXOrEmpty/getXOr, setSelectedSlot, TagValueInput/Output, getBlockEntity(pos, class), recipeAccess()).
- 7.0.0 recipes lost in the merge restored (reach_upgrade1-3, 4 randomizer bags) in 1.21.8 string-key format.
- Gametests: new environments large_build, config_edit_1..9 (tests of a mutating class must not share the default env, all envs run in parallel on one server); BuildRequestGameTest picks its own player's entry; ServerConfigEditGameTest preset test sets "balanced" first and Snapshot restores the preset last.
## Evidence
- fabric `gradlew test`: 290 tests, 0 failed. `runGametest`: All 99 required tests passed (2 runs in a row).
- `runSmokeServer`: fabric PASSED 8 checks (1 skipped); neoforge PASSED 17 checks (1 skipped).
- `pwsh ./build-all.ps1`: fabric, forge, neoforge BUILD SUCCESSFUL (exit 0).
- Commits: fabric compile fix, then "fabric: tests and gametests green ..." (see git log).
## Open points
- Forge/NeoForge have no unit-test or gametest run beyond build + neoforge smoke; Forge smoke server not run (not requested).
- release/*.jar are still the 6.0.0 remastered-named files (SHA256SUMS not regenerated).
- Fabric compile of tests from other check: whole `git diff mc/1.21.1 -- common/src/main/java` audited (only API/render differences).
- 1.21.10 port not started.
