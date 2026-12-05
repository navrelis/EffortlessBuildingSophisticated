# port-116: 5.2.0 balance rework port (1.16.3, 1.16.5, 1.17.1, 1.18.1, 1.18.2)

Status: IN PROGRESS (interim section, final results appended below when all branches are green)

## mc/1.16.3 (branch port/5.2.0-1.16.3, this worktree)
- Commit: feat(balance) on port/5.2.0-1.16.3 (cherry-pick -m 1 458339d, conflicts resolved by hand)
- fabric: `gradlew build` 162/162 unit tests; `runGametest` "All 47 required tests passed"; `runSmokeServer` PASSED (7 checks)
- forge: `gradlew build` 147/147; `runSmokeServer` PASSED (13 checks, `sb.tool_swapper_tools` skipped as before)
- Measured cooldowns: 10 stone 2417 ms, 64 stone 4672 ms, 2048 stone 87488 ms, 2048 end stone 90000 ms (same as 1.21.1)
- Adaptations: records -> final classes (MiningEstimate, BreakEstimate), no `var`; `player.level`/`player.inventory` fields;
  `EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_EFFICIENCY, tool)`; `getBuildingUpgradeTier(player)`
  (no `getBuildingUpgradeState` here); `@ServerTest`/`ServerTestHelper` instead of `@GameTest`; Java 8 `Files.write`/
  `readAllBytes` and `new JsonParser().parse` in ConfigSpecTest; client smoke scenarios for balanced breaking do not exist
  on this branch (only the tool swapper damage line ported).
- Open point: deepslate does not exist in 1.16, so the 1.16 ServerConfig comment, patch notes and the scaling test use
  end stone (hardness 3 as well) instead.

## Other branches
In progress: 1.16.5 (worktree port-116-1.16.5), 1.17.1, 1.18.1, 1.18.2 (worktrees port-116-<mc>).
