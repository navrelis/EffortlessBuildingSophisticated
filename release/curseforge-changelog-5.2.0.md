# Sophisticated Building 5.2.0

An update for every Minecraft version and loader: all files are now 5.2.0. Balanced survival breaking is reworked.
Before, every mass break started the same 15 second cooldown, whether it mined 2 blocks or 2000. Now the cooldown and
the hunger follow what you actually mined, the costs are gentler, and balanced breaking is on by default. Breaking a
single block, Creative mode and placing are never affected.

## Changes

- **Cooldown by blocks and hardness.** 2 seconds plus a little for each mined block, at most 90 seconds. Soft blocks
  like dirt count about a third of stone, hard ones like deepslate twice. With an iron pickaxe:

  | You break | Cooldown |
  |---|---|
  | 10 stone | 2.4 s |
  | 64 stone | 4.7 s |
  | 2048 stone | 87.5 s |
  | 2048 deepslate | 90 s (the maximum) |

- **Hunger follows the same rule.** 2048 stone with an iron pickaxe cost about 10 food points. Below food level 7 a
  mass break is still refused.
- **Better tools help.** Faster tools (Efficiency included) take up to 20 % off: diamond 5 %, netherite with
  Efficiency V about 15 %.
- **Building Upgrade helps.** With Sophisticated Backpacks each tier of the Building Upgrade makes the cooldown 5 %
  shorter (tier 5: 25 %).
- **Less durability.** Each mined block costs the tool 2 uses (was 5).
- **No more escalation.** Many mass breaks in a row no longer add extra seconds (servers can switch it back on).
- **On by default.** In singleplayer and on a LAN world you host, only your **Balanced Breaking** toggle in the
  Player Settings decides, so you can always switch it off there. On a dedicated server only the server config decides.

## Good to know

- Server owners: the settings moved to the new config section `BalancedBreaking2` with the new defaults. The old
  `BalancedBreaking` section is no longer read; copy your own values over if you had changed them.
- The cooldown still runs in real time, also while you are offline.
- Install 5.2.0 on the client and the server.

Full changelog: https://github.com/navrelis/EffortlessBuildingSophisticated/blob/main/CHANGELOG.md
