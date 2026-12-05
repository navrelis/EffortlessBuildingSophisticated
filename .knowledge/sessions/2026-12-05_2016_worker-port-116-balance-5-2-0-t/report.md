# port-116: 5.2.0 balance rework port (1.16.3, 1.16.5, 1.17.1, 1.18.1, 1.18.2)

Status: DONE. Source: mc/1.21.1 merge 458339d (cherry-pick -m 1, conflicts by hand). No version bump, no push.

| Branch | Commit | fabric unit / server tests / smoke | forge loaders unit / smoke |
|---|---|---|---|
| port/5.2.0-1.16.3 (this worktree) | 5e7a35e | 162/162, 47/47 (@ServerTest), 7/7 | forge 147/147, 13 (12 + 1 skip tool swapper as before) |
| port/5.2.0-1.16.5 | 7e031ff | 162/162, 47/47, 7/7 | forge 147, 13/13; forge-1.16.4 147, 13/13 (see open point) |
| port/5.2.0-1.17.1 | 1bc40dc | 162/162, 47/47 GameTests, 7/7 | forge 147, 13/13 |
| port/5.2.0-1.18.1 | 76b7389 | 162/162, 48/48, 7/7 | forge 147, 13/13; forge-1.18 147, 13/13 |
| port/5.2.0-1.18.2 | 12505e4 | 162/162, 48/48, 7/7 | forge 147, 13/13 |

Evidence: `gradlew build`, `runGametest`, `runSmokeServer` per loader (logs in the session scratchpad). Measured cooldowns are
the same as 1.21.1 on every branch: 10 stone 2417 ms, 64 stone 4672 ms, 2048 stone 87488 ms, 2048 deepslate/end stone 90000 ms.

API adaptations (all branches): `EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_EFFICIENCY, tool)`;
`Services.backpacks().getBuildingUpgradeTier(player)` (no `getBuildingUpgradeState` on these branches); `player.level` field;
`new JsonParser().parse` (old Gson); static `assertTrue` instead of `helper.assertTrue`; `server.isSingleplayer()` as on 1.21.1.
1.16.x only: records -> final classes, no `var`, `player.inventory`, `@ServerTest`/`ServerTestHelper`, Java 8 `Files.write`/
`readAllBytes`. Client smoke scenarios for balanced breaking do not exist on these branches; only the tool swapper damage
line was ported there. TESTING.md: server test count +1, `cooldownBaseSeconds` 60 note, tool swapper damage text.

Open points:
- 1.16.x has no deepslate: ServerConfig comment, PATCH_NOTES_5.2.0.md and the scaling test use end stone (hardness 3 too).
- forge-1.16.4 (on 1.16.5) `server.balanced_breaking` failed once ("No cooldown left after respawn", cooldown looked like
  the 2 s default, as if `cooldownBaseSeconds.set(60)` was lost) while other builds ran in parallel; the rerun passed.
  Unverified guess: Forge config file watcher reload after "Correcting" the fresh server config. Not fixed.
- TESTING.md unit test counts (150/136) were left as they were, like on 1.21.1 (real: 162 Fabric, 147 Forge).
- No background tasks left running.
