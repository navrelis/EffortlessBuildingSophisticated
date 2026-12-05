# Lead report: 5.2.0 block-based balanced breaking (2026-12-05)

## Implemented (requirements 2026-12-05)
- Cooldown = min(90 s, 2 s + 43 ms * sum(block weight * (1 - tool reduction))) * (1 - 5 % * Building Upgrade tier).
  Weight = hardness/1.5 clamped 0.1-3 (stone 1, deepslate 2, obsidian 3). Measured (iron pickaxe): 10 stone 2.4 s,
  64 stone 4.7 s, 2048 stone 87.5 s, 2048 deepslate 90 s; tier 5: 2048 stone 65.6 s.
- Hunger per block = 0.02 * min(weight, 2) * (1 - tool reduction): 2048 stone ~40 exhaustion (~half bar), hard ~full.
- Tool reduction 5 % per speed doubling above 4, max 20 %. Durability x2 (was x5). Escalation off (step 0).
- On by default. Dedicated server: server config decides; integrated (singleplayer/LAN): host client toggle only.
- New config section BalancedBreaking2 / client key balancedBreakingEnabled so existing installs get the new defaults.
- No extra scan: cost summed in the existing estimate loops. No XP cost; block cap unchanged.

## Branches, checks
- All 17 mc/* branches, 48 jars 5.2.0, pushed; tags v5.2.0 + v5.2.0+<mc>. Main: CHANGELOG, CurseForge changelog/description.
- Per branch: every loader builds; Fabric unit tests (162-169) and runGametest (47-49) green; 1.16-1.18 runSmokeServer green.
- 1.21.1 extra: Fabric runSmokeClient 27/27; NeoForge old-config migration (old section -> .bak, new defaults) 16/16.
- CurseForge: 48 files uploaded (plan local/curseforge-plan-5.2.0.json; last id 10067841).

## Known limitations
- forge-1.16.4 smoke server.balanced_breaking failed once, passed on rerun: possibly flaky.
- runSmokeClient only on 1.21.1 Fabric; client balanced scenarios do not exist on older branches.
- Servers that customised the old BalancedBreaking section must copy their values (said in changelog).
- 1.16.x gametests use end stone (no deepslate).

## Manual test checklist
- Singleplayer: break 10 / 64 / ~2000 stone, check HUD cooldown ~2.4 / 4.7 / ~88 s; toggle off in Player Settings -> no cooldown.
- Dedicated server: enabled=false in BalancedBreaking2 -> no cooldown; true -> cooldown.
- Hunger after 2048 stone ~half bar; Building Upgrade tier 5 shortens cooldown by 25 %.

## Models (stats --team)
Sonnet 5.5 67 % (5 workers), Opus 5.5 33 % (lead only, no Opus workers).

## Cleanup
Handoffer cleanup refused all 5 workers ("not merged into main"): their branches are merged into mc/* branches, not
main. Archive from the sidebar: balance-121, port-121x, port-26, port-119, port-116; their worktrees under .claude/worktrees.
