# port-e report: 7.0.0 port mc/1.21.1 -> mc/1.20.4 and mc/1.20.1

## 1.20.4 - branch port-1.20.4b (866ba5c8, on claude/frosty-morse-478701 99fa038c)
- Method (see commit 99fa038c): `merge -s ours mc/1.21.1`, tree = mc/1.21.1 + the 6.0.0 1.20.4 adaptation diff, conflicts by hand.
- NeoForge smoke `server.config_command`: NOT reproducible - 4 consecutive NeoForge runs 15/15. Cause is most likely a race between
  NeoForge's config file watcher (reloads the TOML a moment after save) and `reset` right after `set`. No code change; flaky, not fixed.
- Dropped 7.0.0 code found and restored: the outline coordinate optimisation (BlockPreviews / BuilderChain use `blocks.keySet()`
  without copy, PreviewRenderHelper takes `Set`). Everything else in `git diff mc/1.21.1 -- common/src/main` is API adaptation only.
- Results: `./build-all.ps1` exit 0; fabric `test` 290 tests 0 failed; `runGametest` 99/99; runSmokeServer fabric 15/15, forge 9/9, neoforge 15/15.

## 1.20.1 - branch port-1.20.1 (Fabric + Forge; the Forge jar serves Forge and NeoForge 1.20.1)
- Method: from mc/1.20.1 `merge -s ours port-1.20.4b`, tree = port-1.20.4b, then a per-file 3-way merge (script) of
  diff(mc/1.20.4 6.0.0 -> mc/1.20.1) with `effortlessbuildingremastered` -> `...expanded` normalised in base/theirs; neoforge/ removed,
  neoforge-only files (BuildingUpgrade*, Backpack integrations, Curios) renamed to forge/ as on mc/1.20.1.
- Hand fixes: packets use `ModPayload` (no CustomPacketPayload), `mouseScrolled(x, y, delta)`, ServerSettingsGui list with y0/y1 and
  `moveCursorToStart()`, Forge channel version `String.valueOf(HelloPacket.PROTOCOL)`, gametest `sentPayloads` decodes
  `ClientboundCustomPayloadPacket` id + bytes, LegacyIdsTest without registry-key part (needs bootstrap on 1.20.1), recipe via `RecipeType.CRAFTING` Optional<CraftingRecipe>.
- Docs (README, TESTING, changelog) taken from the 1.20.4 port, not rewritten for 1.20.1.
- Results: `./build-all.ps1` exit 0; fabric `test` 290 tests 0 failed; `runGametest` 98/98; runSmokeServer fabric 15/15, forge 15/15.

## Open points
- release/ dirs keep only the old 6.0.0 jars (no 7.0.0 jars committed). Client smoke not run on any loader.
- 1.20.1 docs still say 1.20.4 in places.
