# Sophisticated Building Update – 5.2.0 - Minecraft 1.19 - 1.19.2

## Balanced survival breaking reworked, now on by default

In 5.1 every balanced operation started the same 15 s cooldown, whether it mined 2 blocks or 2000. The cooldown and
the hunger now follow what was actually mined, and balanced breaking is on by default.

* **Cooldown by blocks and hardness:** each mined block counts its hardness / 1.5 (stone 1, dirt about 0.33,
  deepslate 2, obsidian and harder 3, at least 0.1). The cooldown is `cooldownBaseSeconds` (2 s) plus
  `cooldownMillisPerBlock` (43 ms) per counted block, up to `cooldownMaxSeconds` (90 s). With an iron pickaxe:

  | Operation | Cooldown |
  |---|---|
  | 10 stone | 2.4 s |
  | 64 stone | 4.7 s |
  | 2048 stone | 87.5 s |
  | 2048 deepslate | 90 s (the maximum) |

* **Better tools:** a tool takes 5 % off each block per doubling of its mining speed (Efficiency included) above a
  stone pickaxe, at most `maxToolReductionPercent` (20 %): iron about 3 %, diamond 5 %, netherite with Efficiency V
  about 15 %.
* **Building Upgrade:** with Sophisticated Backpacks, each tier of the Building Upgrade takes
  `upgradeReductionPercentPerTier` (5 %) off the cooldown, so tier 5 gives a 25 % shorter one.
* **Hunger:** `exhaustionPerBlock` (now 0.02) per stone block, scaled like the cooldown (softer blocks less, harder
  ones up to twice, better tools a little less): 2048 stone with an iron pickaxe cost about 40 exhaustion, 10 food
  points. The food check (`minFoodLevel` 7) is unchanged.
* **Durability:** `durabilityMultiplier` is now 2 (was 5).
* **Escalation off:** the extra seconds for many operations in a row are off by default (`cooldownStepSeconds` 0);
  the window and free uses still apply when a server sets a step.
* **Unchanged:** operations that mine a single block, creative players and placing are never affected; the cooldown
  is real time, kept over relog, restart, death and respawn, and checked when the request arrives.

## Config

The server config section is now `BalancedBreaking2`, so every world picks up the new defaults; the old
`BalancedBreaking` section of 5.1 is no longer read (it causes no error). On Fabric the file is rewritten without it.

| Option | Default | Range |
|---|---|---|
| `enabled` | true | |
| `durabilityMultiplier` | 2 | 1 - 20 |
| `exhaustionPerBlock` | 0.02 | 0.0 - 1.0 |
| `minFoodLevel` | 7 | 0 - 20 |
| `cooldownBaseSeconds` | 2 | 0 - 3600 |
| `cooldownMillisPerBlock` | 43 | 0 - 10000 |
| `cooldownMaxSeconds` | 90 | 0 - 86400 |
| `maxToolReductionPercent` | 20 | 0 - 90 |
| `upgradeReductionPercentPerTier` | 5 | 0 - 20 |
| `cooldownWindowMinutes` | 30 | 1 - 1440 |
| `cooldownFreeUses` | 10 | 0 - 1000 |
| `cooldownStepSeconds` | 0 | 0 - 3600 |

The client toggle is now `Gameplay.balancedBreakingEnabled`, default on.

**Who decides:** on a dedicated server only the server config's `enabled` counts. In singleplayer and on a LAN world
you host, only the host's toggle in the player settings counts (the server config's `enabled` is ignored there), so a
singleplayer player can always switch it off. In 5.1 either one switched it on.
