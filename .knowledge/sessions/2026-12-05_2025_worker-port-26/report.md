# port-26: 5.2.0 balance rework ported to mc/1.21.11, mc/26.1.2, mc/26.2

Source: mc/1.21.4 port merge 9f3430a (= 458339d adapted), cherry-picked `-m 1 --no-commit`; same 3 conflicts on every branch.
| branch | worktree | commit |
|---|---|---|
| port/5.2.0-1.21.11 | suspicious-grothendieck-fcefed | bcb4868 |
| port/5.2.0-26.1.2 | port-26-26.1.2 | 05f683b |
| port/5.2.0-26.2 | port-26-26.2 | 1443fe5 |

Adaptations (identical on all 3):
- BreakToolHelper: imports merged (DataComponents/Tool + Registries/EnchantmentHelper/Enchantments); the Efficiency lookup
  `registryAccess().lookupOrThrow(ENCHANTMENT).getOrThrow(EFFICIENCY)` compiles unchanged. `server.isSingleplayer()`,
  getDestroySpeed, config builder, getBuildingUpgradeTier: unchanged.
- BalancedBreakingGameTest: 1.21.5+ gametest API -> `@GameTest(environment = "sophisticatedbuilding-gametest:balanced_*", maxTicks = 200)`,
  `expectTrue(helper, ...)` instead of `helper.assertTrue`; new env file test_environment/balanced_scaling.json.
- TESTING.md: 48 gametests (run reports 49 with minecraft:always_pass). No client balanced smoke scenarios on these branches
  (as on 1.21.4): only the tool swapper damage expectation in ClientScenarios changed; GuiScenarios not touched.

Evidence (all exit 0):
- 1.21.11 (JDK 21): fabric `build test` 162 tests 0 failures; `runGametest` "All 49 required tests passed"; neoforge, forge build.
- 26.1.2 (JDK 25): fabric `build test` 162/0; `runGametest` 49 passed; neoforge, neoforge-26.1, forge build.
- 26.2 (JDK 25): fabric `build test` 162/0; `runGametest` 49 passed; neoforge, forge build.
- Measured cooldowns identical to 1.21.1 on all 3: 10 stone 2417, 64 stone 4672, 2048 stone 87488, 2048 deepslate 90000 ms.

Open points:
- 26.x needs JAVA_HOME = JDK 25 (used C:/Users/nikol/.gradle/jdks/eclipse_adoptium-25-amd64-windows.2).
- Unit test count line in TESTING.md not updated (same as the 1.21.4 port). Smoke runs not run (unverified).
- No background tasks left running.
