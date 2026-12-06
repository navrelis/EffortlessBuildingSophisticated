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

# Task 2: 5.2.0 release texts on main - done
Branch docs/release-5.2.0 (worktree ../port-121x-main), commit 28f536b.
- CHANGELOG.md: new top section "5.2.0 — Block-based balanced breaking, on by default" (changes, config BalancedBreaking2, tests incl. the 1.16.x end stone note), from mc/1.21.1 PATCH_NOTES_5.2.0.md.
- release/curseforge-changelog-5.2.0.md: new, 5.1.3 style, with the cooldown table.
- release/curseforge-description.md: feature bullet, section 7 balanced breaking (who decides, durability 2, hunger 0.02 weighted, block-based cooldown, tools/upgrade, escalation off), player settings row (ON), config table (BalancedBreaking2, 12 options), client key balancedBreakingEnabled, version paragraph (5.2.0 everywhere), FAQ entry.
- Text only, no build. Open points: "48 jars / 17 branches" taken from the lead's brief, not recounted; the CurseForge table names deepslate (1.16.x has end stone, mentioned only in CHANGELOG.md).
