# balance-121: block-based balanced breaking, mc/1.21.1 (branch claude/nice-engelbart-6d438d)

Commits: 1 pure logic + tests, 2 config BalancedBreaking2 + migration test, 3 integration, 4 tests/smoke/lang/docs (see `git log`).
Changed: BalanceRules, BalanceCooldown, BalancedBreaking (tryStart(player, placing, cost), upgrade tier), ServerBlockPlacer
(cost summed in the existing estimate loops), BreakToolHelper (balanceCost / balanceHungerFactor), BlockPlacerHelper (weighted
hunger at apply), ServerConfig, ClientConfig, en_us.json tooltip, BalanceRulesTest, BalanceCooldownTest, ConfigSpecTest,
BalancedBreakingGameTest, GameTestSupport, Client/Gui/ServerScenarios, TESTING.md, new changelog/PATCH_NOTES_5.2.0.md (balance part only).

Evidence:
- fabric `gradlew test`: 169 tests, 0 failures (incl. BalanceRules 18+8 new, BalanceCooldown 22+3, ConfigSpec migration test)
- fabric `gradlew runGametest`: "All 48 required tests passed" (new cooldownGrowsWithTheBlocks)
- fabric `gradlew runSmokeServer`: PASSED 13 checks, 0 failed, 1 skipped (Fabric skip as before)
- `gradlew build --no-daemon`: fabric, neoforge, forge, forge-1.21 all BUILD SUCCESSFUL
- Measured in gametest (iron pickaxe, defaults, no upgrade): 10 stone 2417 ms, 64 stone 4672 ms, 2048 stone 87488 ms,
  2048 deepslate 90000 ms (cap). Tier 5: 2048 stone 65616 ms (unit test). 2048 stone hunger 39.76 exhaustion (unit test).

Open points:
- Order: estimate(1) decides "balanced", then the balanced estimate (multiplier) runs BEFORE tryStart and its cost is used; same
  two scans as before, refusal still before anything is scheduled.
- Hunger 2048 stone is 39.8, not 41: the brief's 41 ignores the iron pickaxe's 2.9 % reduction.
- Hardness 0 blocks weigh 0.1 (clamp); air in a break set adds nothing; unbreakable never mined (excluded by the selector).
- Server `enabled` now defaults true, so in singleplayer the client toggle can no longer switch it OFF (isEnabled = server OR host
  toggle, unchanged). Only setting the server config false makes the toggle matter. Lead may want to rethink.
- Client: only the config KEY was renamed (balancedBreakingEnabled); Java field and lang/row key stay `balancedBreaking`.
- Old section load verified on Fabric only (ConfigSpecTest: loads, no warnings, new defaults, old section dropped on rewrite).
  NeoForge/Forge TOML: unverified at runtime (ModConfigSpec normally drops unknown sections with a warning).
- Smoke: runSmokeClient NOT run (unverified); client scenarios edited (60 s base for the refusal check, server switch off for the
  toggle check, tool swapper damage x multiplier). Smoke server/client refusal checks now set cooldownBaseSeconds 60.
- PATCH_NOTES_5.2.0.md has no artifacts/requirements section; lead fills when bumping.
- No background tasks left running.
