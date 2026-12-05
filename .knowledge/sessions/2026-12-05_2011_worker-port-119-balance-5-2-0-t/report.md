# port-119: 5.2.0 balance rework port (from mc/1.21.1 merge 458339d)

Result: all 4 branches committed and green. No push, no version bump.

| Branch | Commit | Fabric (build+test+runGametest) | Other loaders (gradlew build) |
|---|---|---|---|
| port/5.2.0-1.19.2 (this worktree) | a28212e | 162 unit, 0 failed; "All 48 required tests passed" | forge 147, forge-1.19 147, 0 failed |
| port/5.2.0-1.19.4 (../port-119-1.19.4) | 4d6d9fc | 162 unit; 48 gametests passed | forge 147 |
| port/5.2.0-1.20.1 (../port-119-1.20.1) | c311476 | 162 unit; 48 gametests passed | forge 147 |
| port/5.2.0-1.20.4 (../port-119-1.20.4) | 2bb59ad | 162 unit; "All 49 required tests passed" | forge 147, neoforge 147 |
Evidence: test counts summed from build/test-results/test/*.xml, gametest line from the runGametest log; every gradlew exit 0.

Changed files (each branch, same 18 as 458339d minus GuiScenarios): TESTING.md, changelog/PATCH_NOTES_5.2.0.md (title per MC version),
ClientConfig, ServerConfig, BalancedBreaking, ServerBlockPlacer, BalanceCooldown, BalanceRules, BlockPlacerHelper, BreakToolHelper,
en_us.json, smoketest ClientScenarios + ServerScenarios, BalanceCooldownTest, BalanceRulesTest, BalancedBreakingGameTest,
GameTestSupport, fabric ConfigSpecTest.

API adaptations:
- Efficiency: EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_EFFICIENCY, tool) (no registry lookup).
- Upgrade tier: Services.backpacks().getBuildingUpgradeTier(player) (getBuildingUpgradeState does not exist on these branches).
- player.level field instead of player.level() on 1.19.2/1.19.4; 1.19.2 gametest uses its local assertTrue, not helper.assertTrue.
- server.isSingleplayer(), config builder, Java level: unchanged, compiled as is.

Open points:
- These branches have no client.balanced_breaking / client.balanced_settings_toggle smoke scenarios, so those 1.21.1
  hunks (and their TESTING.md rows) were not ported; only the sb.tool_swapper_tools damage check (client + server).
- balanceToolReduction keeps its unused Level parameter to stay identical to 1.21.1.
- 1.20.4 runs 49 gametests though fabric/src/gametest has 48 @GameTest methods (was 47/48 before the port); TESTING.md says 48. Not investigated.
- Smoke tests (runSmokeClient/Server) not run (not part of the task).
Background tasks: all finished; none left running.
