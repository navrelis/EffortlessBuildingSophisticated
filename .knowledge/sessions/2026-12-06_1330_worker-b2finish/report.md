# b2finish report (brief forbids `.knowledge/` on this branch, so it lives here)

Done (committed on `breaking`, mc/1.21.1 already merged in, so it merges back cleanly):
- Merge of mc/1.21.1: conflicts in BalancedBreakingGameTest, ConfigSpecTest, ServerConfigEditorTest resolved (presets + BreakPacing kept; noToolLeftStopsTheJob uses the double multiplier).
- BalancePreset: ticksPerUnit (0.15/0.6/1.2), maxSeconds (20/60/120), maxBlocksPerTick* (32/256) and toolReduction* (10/40) equal in all presets; the six BreakPacing keys are PresetValue.Number. ServerConfigEditorTest count 20 + 24 (was 44 real entries); ConfigSpecTest asserts 1.5 and the new keys' defaults.
- Smoke: server.balanced_breaking = job (first block at once, second break refused while running, durability 3x1.5 -> 4); client.balanced_breaking waits for BreakProgressPacket FINISHED 5/5; LEGACY_DATA_KEY; TESTING.md without the cooldown.

Evidence:
- `./build-all.ps1`: fabric, forge-1.21, neoforge BUILD SUCCESSFUL (fabric 272 unit tests ran; the one failure then was the count, fixed afterwards).
- Fabric `gradlew test runGametest`: exit 0, 91 game tests complete, no failures.
- Fabric `runSmokeServer`: PASSED, 15 checks, 0 failed, 1 skipped. NeoForge `runSmokeServer`: PASSED, 18 checks, 0 failed.

Not verified: the final two test edits were not re-run through build-all (only test/runGametest/smoke); the client smoke scenarios (runSmokeClient) were compiled but not run.
Open: restTicks (hardcore rest 5 s) and the 4-per-tick sound cap not implemented; client smoke has no refusal check (5-block job too short, server scenario covers it); replace jobs place top-down.
