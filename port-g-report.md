# port-g report (7.0.0 port, mc/1.21.1 -> mc/1.18.2 / mc/1.18.1) - PARTIAL, stopped at context limit

## mc/1.18.2 (branch claude/determined-maxwell-35d35e) - merge committed, main code builds, tests NOT green
- Method: pre-merge commit renames mod id remastered->expanded in this branch (mirror of 1.21.1 632bb0fb); `git merge -s ours 3ae47c20`
  (mc/1.21.1 at 6.0.0 = what 1.18.2 6.0.0 was ported from) so the merge base is 3ae47c20 and only 6.0.0->7.0.0 changes conflict
  (294 conflicts -> ~55 files). Then merge mc/1.21.1. neoforge/ and forge-1.21/ dropped, recipes stay in `recipes/`, .knowledge removed.
- Adapted: the 7 new packets (Hello, BuildRequest, BuildResult, CancelBreak, BreakProgress, ServerSettings, SetServerConfigValue)
  from StreamCodec to ModPayload + FriendlyByteBuf ctor/write; PacketHandler; BalanceStatePacket; WeightedRandomizerBagItem
  (NBT instead of data components); BagWeights, ServerSettingsGui, PlayerSettingsGui (1.18.2 Button/list/PoseStack, GuiGraphics shim);
  UndoRedo block-entity capture (no sizeInBytes/registryAccess); reach (no blockInteractionRange); RequestChecks operator blocks;
  ForgeNetworking protocol string; ForgeLegacyIds (both old ids); ForgeConfigHelper ChoiceValue; FabricConfigHelper; LegacyIds.
- Verified: `fabric: gradlew compileJava` and `forge: gradlew compileJava` OK (main code, common neutral check passed in fabric build).
- NOT done / not green: fabric `compileGametestJava`, `compileTestJava`, `compileSmoketestJava` still fail (~35 errors):
  GameTestSupport.sentPayloads (needs ModPayload decode via PacketHandler.CLIENTBOUND + keep EmbeddedChannel in a CHANNELS map in spawnPlayer),
  spawnPlayer(helper,type,profile)+writePlayerFile (LegacyIdsGameTest), BuiltInRegistries->Registry, CraftingInput (BalancePresetGameTest
  -> CraftingContainer), `X::new.decode/encode` in ServerConfigEditGameTest (-> new X(buf) / packet.write(buf)), player.setServerLevel->setLevel,
  hanging sign line in RequestChecksGameTest, Registries.ITEM in LegacyIdsTest, ClientScenarios leftovers (removed the 5.1.0 region).
  forge smoketest/ForgeSmokeServerTests: need `server_config_command` test added after smoke_limits (theirs had it); Forge smoke untested.
- NOT run: build-all.ps1 (it stops at fabric gametest compile), unit tests, runSmokeServer (fabric/forge).
- Fabric outdated-client hint missing: FabricCommonEvents join should send HelloPacket.outdatedMessage when
  !ServerPlayNetworking.canSend(player, BuildResultPacket.ID) (1.21.1 FabricCommonEvents ~l.77).
- README/TESTING kept as 1.18.2 versions (7.0.0 doc sections of 1.21.1 not ported). forge/build.gradle run configs kept as 1.18.2.
- Helper script note: .git/info/exclude (shared) got 3 log patterns; harmless.

## mc/1.18.1: NOT started (needs mc/1.18.2 green first; then `git checkout -b port-1.18.1 mc/1.18.1`, merge port branch).
