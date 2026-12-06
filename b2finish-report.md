# b2finish report (interim; the brief forbids `.knowledge/` on this branch, so the report lives here)

Done (committed):
- Merged mc/1.21.1 into breaking. Conflicts in BalancedBreakingGameTest, ConfigSpecTest, ServerConfigEditorTest resolved (presets + BreakPacing kept; noToolLeftStopsTheJob uses the double multiplier).
- BalancePreset: ticksPerUnit (0.15/0.6/1.2), maxSeconds (20/60/120), maxBlocksPerTick*, toolReduction* (same for all presets); the six BreakPacing keys are PresetValue.Number.
- Smoke scenarios rewritten as job scenarios (server: job runs, second break refused, durability; client: BreakProgressPacket FINISHED 5/5); LEGACY_DATA_KEY; TESTING.md updated.

Not verified yet: build-all.ps1, Fabric test + runGametest, runSmokeServer Fabric/NeoForge. ServerConfigEditorTest count `20 + 29` is a guess.
Open: restTicks not implemented (hardcore has no rest); 4-per-tick sound cap not implemented; client smoke has no refusal-while-running check (job too short).
