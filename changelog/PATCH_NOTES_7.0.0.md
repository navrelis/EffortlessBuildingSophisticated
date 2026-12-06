# 7.0.0 (Minecraft 1.21.1): large creative builds

Entries for the CHANGELOG.md section 7.0.0 ("Changes"):

* **Creative builds up to 100,000 blocks.** The creative blocks-at-once limit is now 100,000 by default (config range up to
  1,000,000), the creative per-axis limit 100,000 (up to 1,000,000) and the server hard cap `Validation.maxBlocksPlacedAtOnce`
  1,000,000. Survival limits are unchanged. Config files that still hold the old defaults (10,000 blocks, 1,000 per axis,
  server cap 10,000) are moved to the new defaults once, when the first player joins (one line in the log), and the file gets
  `Version.configVersion = 7`; from then on nothing is changed, so a value you set yourself stays.
* **Large builds no longer lag the server.** A place, break, undo or redo of more blocks than `Memory.maxBlocksPerTick`
  (default 2048, server-wide, shared equally between running builds) is applied over several ticks, still as one undo entry.
  A player has one large build at a time; the undo key stops it and keeps what was done.
* **Undo memory is bounded.** `Memory.maxUndoBlocks` (default 300,000 per player, undo and redo together): the oldest undo
  entries are dropped beyond it, the newest is always kept.
* **Preview cap.** Ghost blocks and appear/dissolve animations stop at 4,096 blocks, the cluster outline at 16,384; larger
  builds show the outline of their bounding box (red when breaking). Very large shapes are bounded when generated: a
  volume mode (cube, sphere, dome, ...) over a 16 million block box produces nothing.
