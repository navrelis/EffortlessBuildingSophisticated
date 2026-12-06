# buildpacket2: I4 steps 2-4 (branch buildpacket2, from 608f1029)
Done: d82b06c2 step 2, 7e4144fd step 3, 7cb7f35e step 4, c8909f54 TESTING.md.
- Step 2: `item/BagPicks.pick` (positions sorted by x,y,z, `SplittableRandom(mixSeed(pos, seed))`, only templates with count > 0, one count per pick, null counts = creative). `AbstractRandomizerBagItem.pickForPositions`. BuilderChain keeps `bagSeed`, new after each place. Removed: `randomizeBlockStatesFresh`, the per-position cache and epoch, `CompatHelper.getItemBlockForPosition`. `BagPicksTest` has 7 tests.
- Step 3: `BuildRequestPacket` (C2S) and `BuildResultPacket` (S2C: ACCEPTED, REJECTED or MISMATCH, breaking, count). New `systems/BuildRequests` checks, in order: the slot must be the selected one, delay 0..40, a BlockItem or bag is held, the first anchor is within start reach and every anchor within `maxRequestDistance`, count <= the player's limit. It then computes `positions()` (mode, then the stored sanitized modifiers, with `BlockSet.limitedTo(limit)`) and compares count and hash. After that it runs the filters through the new static BuilderFilter/PlaceChecker overloads, sets the states (held block or bag picks) and calls `placeBlocksDelayed` / `breakBlocks` (ProgressiveBreak is unchanged). On MISMATCH the client shows "Preview out of date, click again" and calls `BUILD_MODIFIERS.save()`. Every non-accepted result drops the pending countdown outline. ServerPlace/BreakBlocksPacket are removed.
- Step 4: `HelloPacket(PROTOCOL=2)` is sent on join (`resyncToServer`). The server ignores requests without a matching hello. Forge `PROTOCOL_VERSION = 2`. NeoForge `registrar.versioned("2")`. Fabric JOIN: when `canSend(build_result)` fails, the player gets a literal "update the mod" message. `BuildRequestGameTest`: round trip, mismatch, out-of-reach anchors, over-limit, forged slot/delay/protocol, 30k bytes.
## Evidence
- `./build-all.ps1`: fabric, forge, forge-1.21 and neoforge all BUILD SUCCESSFUL (exit 0).
- Fabric `gradlew test runGametest`: 282 unit tests, 0 failures. "All 96 required tests passed".
- `runSmokeServer`: Fabric "All 14 required tests passed" (16 checks pass, 2 skipped as before on Fabric). NeoForge "All 17 required tests passed" (19 pass). place_line_survival now goes through a BuildRequestPacket on both.
- C2S bytes for a 30,000 block Cube: build request 47 B. Old block-list packet: 191,488 to 253,549 B (BlockSet.encode + long; it varies with HashMap order).
## Open points
- The hit position is sent as 3 floats (12 B, exact like vanilla), not 3x4 bit. The hash is an order-independent sum of mixed per-position hashes, not a hash over the sorted list. There is no separate modifier hash: the position hash covers it.
- If the client's modifiers exceed the limits the server sanitizes to, MISMATCH persists after the resync, because the server never sends the capped settings back.
- Entries the client marked invalid (no tool, too few items, same-block non-merge) now reach the server, which skips them while applying. The survival-replace countdown estimate can count them.
- A bag pick uses 1 count even for multi-item states. The appear animation is not cancelled on a reject (only the pending outlines are).
- ServerScenarios: only place_line_survival uses the real request. The other checks, and HostilePacketGameTest's state-forging tests, now call the internal placeBlocksDelayed/breakBlocks path (the packet cannot carry states).
- BlockSet.encode/decode are now used only by tests and the byte measurement; kept.
- Fabric shows the "update" message to clients without the mod too. No other lang files exist besides en_us.
- Not verified: Forge runSmokeServer, real client play (preview vs server under lag), multiplayer with an old client.
- No background tasks are left running.
## Review fixes (lead review 1-6)
- 1. Each mode must get its number of anchors (Disable/Single 1, two-click 2, three-click 3, `BuildRequests.anchorCount`). A wrong count gets REJECTED with no exception. The client does not send a request when a click found no position.
- 2. The hit position must be finite and within [-1e-7, 1+1e-7] relative to the block corner, otherwise REJECTED. 3. Thickness must be 1, 3 or 5, and other packed fields out of range raise DecoderException.
- 4. On MISMATCH the server sends `ModifierSettingsPacket(player)` (the capped settings) before the result. `ModifierSettingsPacket.ServerHandler` also sends the capped settings back whenever capping changed them.
- 5. `BlockPreviews.cancelLast(breaking)` stops the last appear or dissolve animation on REJECTED or MISMATCH. 6. Fabric join message: "This server uses Effortless Building Expanded <version>: install or update it to use its build modes." (version read via FabricLoader).
- Evidence: build-all 4x BUILD SUCCESSFUL. Fabric test + runGametest "All 97 required tests passed" (new test `anchorCountsAndHitPositionsMustFitTheMode`: NaN, 1e30, -inf, -0.5). Smoke Fabric 14/14, NeoForge 17/17.
- NOT verified: the GameTest for item 4. My draft failed: capping the Array count to the blocks per axis did not change the positions (the capped request was ACCEPTED). It also showed that the fake player's stored modifiers leak into later tests (a later round trip queued 15 blocks instead of 4). The draft is removed. I stopped here because I was near my context limit.
