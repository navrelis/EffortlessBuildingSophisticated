# port-h report: mc/1.17.1 (branch port-1.17.1b) DONE; 1.16.5 / 1.16.3 not started
Base: port-1.17.1 (7b09b219). Contains mc/1.21.1 718928f7 (creative cap, LargeBuilds), checked with merge-base --is-ancestor. Nothing pushed.
## Verified (all green)
- `./build-all.ps1` (fabric + forge `build`, incl. unit tests): fabric 283 tests, forge 261 tests, 0 failed.
- Fabric `runGametest`: 97/97 passed. Fabric `runSmokeServer`: PASSED 9 checks, 1 skipped (refused_place_not_charged: Fabric has no place event). Forge `runSmokeServer`: PASSED 14 checks, 0 failed.
## Fixes this session
- gametest: GameTestSupport.assertTrue/assertFalse used for `helper.assert*`; sentPayloads decodes ClientboundCustomPayloadPacket through PacketHandler.CLIENTBOUND (+ServerConfigSyncPacket); fake players are put in the player list (config sync reaches them) and removed again; CHANNELS.put added.
- gametests adapted to 1.17 API: CraftingContainer, Registry.ITEM, setLevel, ModPayload, packet readers/`write` instead of CODEC; legacy item stacks use `Count` byte; CommonProtection and hanging-sign parts removed (1.21-only); nether check uses `!STONE` (natural nether terrain); LargeBuildGameTest builds 120 blocks above the terrain (natural stone below made the undo entry smaller) and loads its chunks.
- smoketest: ServerScenarios (CODEC -> ::new, OLD_MODIDS, LEGACY_DATA_KEY: balance cooldown is gone after login in 7.0.0, local assertFalse), ClientScenarios import. Forge smoke player = VanillaFakePlayers (Forge 1.17 FakePlayer reports position 0,0,0, which stalled balanced break jobs by distance).
- unit tests: ConfigSpecTest uses `new JsonParser().parse` (old Gson). Main change: TerrainMound.typeOf uses if-chain instead of switch (the switch made TerrainMound load ActionEnum -> AllIcons -> creative tab -> Registry without bootstrap, failing BuildParamsTest/TerrainMoundTest on 1.17).
## 6.0.0 features dropped by the merge?
- Checked BlockSet.markChanged/getChangeCount (present, only moved), MaterialCostOverlay cache, BlockClusterOutline reuse (same files as mc/1.21.1 apart from API adaptions). Only removal: Forge `CommonEvents.onPlayerCloned` (balance cooldown copy), intended: 7.0.0 drops the cooldown.
## Open points
- Fabric LargeBuild test has a 250 ms max-tick assertion: may flake on a loaded machine (87 ms measured, 326-385 ms seen while other builds ran).
- Unused imports left in ForgeSmokeServerPlatform (FakePlayer*). Release jars untouched.
## Java-8 note for 1.16.x: new code uses records, `instanceof` patterns, List.toList()/stream.toList(), switch expressions, Files.readString (Java 11), String.repeat -> rewrite.
