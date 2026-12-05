# port-121x: 5.2.0 balance rework port (1.21.5, 1.21.8, 1.21.10) - done

Source: the mc/1.21.4 port 9f3430a (itself the 1.21.1 merge 458339d), cherry-picked; 1.21.8 and 1.21.10 cherry-pick the 1.21.5 commit.

## mc/1.21.5 - branch port/5.2.0-1.21.5, commit 3dbfdf4
- Conflicts resolved by hand: BreakToolHelper imports (branch uses DataComponents/Tool for tool detection; port adds Registries/EnchantmentHelper/Enchantments), BalancedBreakingGameTest (1.21.5 gametest API: `@GameTest(environment = "sophisticatedbuilding-gametest:<batch>", maxTicks = n)`, `expectTrue(helper, ...)` instead of `helper.assertTrue`), TESTING.md (48 gametests, run reports 49 with always_pass).
- New test environment `fabric/src/gametest/resources/data/sophisticatedbuilding-gametest/test_environment/balanced_scaling.json` (1.21.5+ needs one per batch).
- Efficiency lookup, isSingleplayer, destroy speed, config builder, persistent data: unchanged from 1.21.4 (same APIs).
- Evidence: fabric `gradlew build test` exit 0, 162 tests / 0 failures; `runGametest` "All 49 required tests passed :)" (balanced-measure 2417/4672/87488/90000 ms as on 1.21.1); neoforge `build` exit 0, 147 tests; forge `build` exit 0, 147 tests.

## mc/1.21.8 - branch port/5.2.0-1.21.8, commit 2b97cda (worktree ../port-121x-1.21.8)
- Cherry-pick of 3dbfdf4 applied without conflicts, no API adaptation needed.
- Evidence: fabric build+test exit 0, 162 tests / 0 fail; runGametest "All 49 required tests passed :)" (same measure numbers); neoforge + forge build exit 0, 147 tests each.

## mc/1.21.10 - branch port/5.2.0-1.21.10, commit 4ac3b34 (worktree ../port-121x-1.21.10)
- Cherry-pick of 3dbfdf4 applied without conflicts, no API adaptation needed.
- Evidence: fabric build+test exit 0, 162 tests / 0 fail; runGametest "All 49 required tests passed :)" (same measure numbers); neoforge + forge build exit 0, 147 tests each.

## Open points
- TESTING.md unit test counts (150/136) were not updated, as on 1.21.1 (real counts now 162 fabric, 147 neoforge/forge on 1.21.5).
- No background tasks left running (both build tasks completed).
