# port-e report: 7.0.0 port mc/1.21.1 -> mc/1.20.4 (and 1.20.1)

## mc/1.20.4 (branch claude/frosty-morse-478701) - committed, builds; NOT finished
- Method: `git merge -s ours mc/1.21.1` (history joined), tree = mc/1.21.1 tip + the 1.20.4 adaptation diff
  (diff of mc/1.21.1@3ae47c20 [6.0.0] -> mc/1.20.4@12fbd8bb, applied per file with 3-way), conflicts fixed by hand.
  A plain `git merge` gave 283 conflicts (resource renames), so it was not used.
- Adapted: FriendlyByteBuf packets (new 7.0.0 packets Hello/BuildRequest/BuildResult/CancelBreak/BreakProgress/ServerSettings/SetServerConfigValue rewritten
  from StreamCodec), NBT instead of data components (WeightedRandomizerBagItem), recipes/ + `item` result format, structures/, tags/items,
  Java 17 (no getFirst/getLast), ResourceLocation ctor, hurtAndBreak lambda, BlockEntity save/load, no Player#blockInteractionRange (4.5/5),
  no Vault/TrialSpawner, getBuildingUpgradeTier, BagWeights BufferBuilder, MaterialCostOverlay without LayeredDraw, gametest crafting via TransientCraftingContainer,
  gametest sentPayloads decodes Fabric payloads by id, NeoForge/Forge networking from 1.20.4 + protocol 2 (versioned / PROTOCOL_VERSION=HelloPacket.PROTOCOL),
  mod id effortlessbuildingexpanded, mod_version 7.0.0, build files kept from 1.20.4.
- Also fixed: TerrainMound.typeOf switches by name (unit tests failed with "Not bootstrapped" otherwise; same bug exists on mc/1.21.1 tip).
- Results: fabric `gradlew build` green (290 tests, 0 failed); fabric `runGametest` exit 0; neoforge `build` + forge `build` exit 0;
  runSmokeServer: fabric PASSED 15/15, forge PASSED 9/9, neoforge 14/15 - FAILS server.config_command
  ("value after reset: expected 30 but was 77": /ebr config reset leaves the value; probably NeoForge 1.20.4 ModConfigSpec save/reload race or
  ConfigEditing.apply on that loader; not diagnosed).
- NOT run: `./build-all.ps1` as a whole (each loader's `build` was run separately), smoke on fabric/neoforge client.

## mc/1.20.1 - NOT started (context limit). Same method: from this branch's result,
  `git checkout -b port-1.20.1 mc/1.20.1; git merge -s ours mc/1.21.1`; replace tree with mc/1.21.1, apply diff(mc/1.21.1@3ae47c20 -> mc/1.20.1 tip),
  then reuse the 1.20.4 fixes above (FriendlyByteBuf packets, NBT bag weights, recipes/ dir...). Forge + NeoForge 1.20.1 share the Forge jar.

## Open points
- neoforge smoke failure above; resolve before release.
- release/ dirs keep only the old 6.0.0 1.20.4 jars (no 7.0.0 jars built).
