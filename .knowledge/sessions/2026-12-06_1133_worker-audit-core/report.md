# worker audit-core: report

## Task: core audit (bugs, performance, security, designs A/B, AE2)
- Changed files: `docs/comparison/audit-core.md` (new), this report. No code changed.
- Method: code reading only on `mc/1.21.1` + diff of 8 hot files against the 17 other branches. Nothing run in game; "verified" in the doc = code path read end to end, still needs an in-game/GameTest confirmation.
- Critical/high findings (all by reading):
  - S1 critical: server places the client's block state but charges the client's item, no match check (BlockSet.java:160-169, ServerBlockPlacer.java:342, BlockPlacerHelper.java:102).
  - S2 high: BlockSet.decode allocates from an unchecked varint count (BlockSet.java:160-173).
  - S3 high: parallel single-block break requests bypass mining delay and cooldown (ServerBlockPlacer.java:166-170).
  - S4 high: unbounded modifier list raises the reach bound without limit (ModifierLimits.java:35-50).
  - B1 high: randomizer bag in Disabled mode charges twice / loses the item (AbstractRandomizerBagItem.java:355-366).
- Evidence: `diff -w` line counts per branch for the hot files (all mechanical); `gh issue list -R Requios/effortless-building-multi` (47 issues) with 11 read in full.
- Open points / not covered: Sophisticated Backpacks extraction code not read (backpack dupes not ruled out); render classes; loader glue for Forge; build mode shapes (audit-modes); packet sizes are estimates; AE2 availability on MC versions newer than 1.21.1 not checked; upstream #40 and others not matched.
- Unverified items are marked "suspected" in the doc (B7 effect, B8, B10).
- Background tasks: none started.
