# port-f report (7.0.0 port, mc/1.21.1 -> mc/1.19.4 -> mc/1.19.2)
Status: PARTIAL. 1.19.4 is ported and committed; 1.19.2 NOT started (out of context).

## mc/1.19.4 (branch claude/intelligent-chatterjee-e7af83)
- Method: `git merge` has 287 conflicts (merge base is 4.3.0), so instead the 7.0.0 range was applied as a 3-way patch:
  `git diff --binary -M release-600-1.21.1 mc/1.21.1 | git apply --3way --index` (excluding neoforge/, forge-1.21/,
  deleted packets, recipes, lang), then conflicts resolved by hand. This is the recommended way for 1.19.2 too.
- Done: mod id/assets/data -> effortlessbuildingexpanded, mod_version 7.0.0, all new 7.0.0 sources, packets converted from
  StreamCodec to ModPayload (FriendlyByteBuf ctor/write), HelloPacket protocol 2 (Forge channel version = "2", Fabric canSend check),
  recipes (new 7.0.0 recipes in the 1.19.4 "recipes/" format), lang (merged), ServerSettingsGui ported to the 1.19.4 list/GuiGraphics shim,
  WeightedRandomizerBagItem uses NBT, TerrainMound.typeOf switches by name (shape tests must not load ActionEnum/registry).
- Adapted: `.level()`->`.level`, sendSuccess(Component), hurtAndBreak lambda, blockInteractionRange -> 5.0/4.5, BlockEntity save/load,
  helper.assertFalse missing in 1.19.4 GameTestHelper (GameTestSupport.assertFalse), CraftingContainer in BalancePresetGameTest.
- Verified: `fabric gradlew build` green (compile + unit tests, 275 tests). `fabric runGametest`: 97 tests, last run 2 failing:
  buildrequestgametest.requestRoundTripsAndBuildsTheServersPositions (queued blocks 1, expected 4 - blocks at y=-59 are air,
  cause not found: filter/limit in BuildRequests.resolve, check BuilderFilter/BlockSet limit) and
  serverconfigeditgametest.changeIsSyncedToPlayers (fake player added to PlayerList in GameTestSupport.spawnPlayer; sentPayloads decodes
  ClientboundCustomPayloadPacket; not yet re-checked after that change).
- NOT verified: forge build (`./build-all.ps1` only ran fabric), runSmokeServer (fabric/forge), forge ForgeNetworking/mods.toml changes untested.
- Skipped: ClientScenarios 5.1.0 scenarios (not present on this branch before either); ConfigMigration/largeBuilds (1.21.1-only).
## mc/1.19.2: not started.
