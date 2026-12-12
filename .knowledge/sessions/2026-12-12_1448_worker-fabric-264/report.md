# fabric-264: Q1b, common + fabric on 26.4 (done)

Branch claude/modest-blackburn-768ce1 (reset to 54cc75af first). Forge/NeoForge untouched.

## Results as run
- `gradlew build`: 323 unit tests, 0 failures, 0 errors, 0 skipped.
- `gradlew runGametest`: "All 99 required tests passed".
- `gradlew runSmokeServer`: 9 checks, 0 failed, 1 skipped (server.refused_place_not_charged, no Fabric place event).
- Temporary server probe (removed): powerlevel query/set 0 -> 2, set 99 refused; suggestions for `ebe config set` keys/values and `powerlevel` returned.
- `gradlew runSmokeClient`: 21 checks, 0 failed; window on display G27Q2, muted. Screenshots viewed (contact sheets, a subset): no missing textures or outlines.
- Screenshots: C:\Users\nikol\AppData\Roaming\Claude\side-session-notes\local_22f33e51-a14c-4fa6-8094-05113b27c24b\fabric-264-smoke-client\screenshots
- Jar: fabric/release/effortlessbuildingexpanded-fabric-26.4-7.1.0.jar, sha256 e8006d8d...

## API changes for docs/PORTING.md ([NF] = NeoForge/Forge code needs it too)
- `server.permissions.CommandPermissionLevels` -> `commands.CommandPermissionLevels` [NF]
- `new Slot(c, i, x, y)` -> `new Slot(c, i, x, y, Slot.Section.X)` (common done) [NF]
- `AbstractWidget.visible` field -> `isVisible()` / `setVisible()` [NF]
- `mouseHandler.xpos()/ypos()` -> `getScaledXPos(window)/getScaledYPos(window)` (already GUI-scaled; common done) [NF]
- `MenuScreens.register` private -> entry in client registry `BuiltInClientRegistries.MENU_SCREEN` (key `ClientRegistries.MENU_SCREEN` + menu id) [NF: use the loader's screen event]
- `GuiGraphicsExtractor.tooltip(..., null, false)` -> last arg is int linesBeforeExtraSpace [NF]
- Fabric `HudElement`: `(graphics, delta)` -> `extractRenderState(graphics)` + `update(delta)`
- `MinecraftServer.getCommands().getDispatcher()` -> gone; `performPrefixedCommand(source.withCallback(..), cmd)`, `parseBox()`, `suggestionBox()` [NF]
- `new KeyEvent(key, keycode, mods)` -> extra `boolean repeat` (smoketest) [NF]

## Open points
- forge/neoforge not built; `MaterialCostOverlay.extractRenderState(graphics, delta)` kept its signature for their layer registrations (check it still matches there).
- Compared screenshots with a 2026-12-05 run that has older modifier art; layout, previews, outlines and planes match.
- No Fabric test or smoke check for `powerlevel` or suggestions exists; only the temporary probe above.
- README/TESTING adoption notes not written.
- No background task left running.

# Q1c-1: neoforge/ on 26.4 (done)

## Results as run
- `gradlew build` (neoforge): 301 unit tests, 0 failures/errors/skips. NeoForge has no own GameTest suite (Fabric only).
- `runSmokeServer`: 18 checks, 0 failed, 6 `sb.*` skipped. `runSmokeClient`: 29 checks, 0 failed, 8 `sb.*` skipped.
- Temporary server probe (removed): powerlevel query/set 0 -> 2, set 99 refused; `ebe config set` and `powerlevel` suggestions returned.
- After the smoketest change: Fabric `compileSmoketestJava test` green (Fabric smoke runs not repeated).
- Screenshots (subset viewed; previews, outlines, planes fine): C:\Users\nikol\AppData\Roaming\Claude\side-session-notes\local_22f33e51-a14c-4fa6-8094-05113b27c24b\fabric-264-nf-smoke-client\screenshots
- Jar: neoforge/release/ (sha256 647cd2e2...); no p3pp3rf1y/Curios reference in its classes, no Backpacks entries in mods.toml.

## NeoForge API changes ([F] = Forge probably needs it too)
- `RenderGuiEvent` -> `RenderHudEvent`
- `RegisterGuiLayersEvent` / `VanillaGuiLayers` -> `RegisterHudLayersEvent` / `VanillaHudLayers`; `HudLayer.render(graphics)` has no DeltaTracker [F: check Forge's layer signature]
- `RegisterMenuScreensEvent` -> gone; `RegisterEvent` with `ClientRegistries.MENU_SCREEN` (guard on the registry key before `.get()`) [F: needs some replacement for private `MenuScreens.register`]
- `getSounds(level, pos, entity)` position/entity variant still exists, unchanged [F: check Forge]
- [F]: everything marked [NF] in the Q1b list above.

## Changes outside neoforge/
- common smoketest: `SmokeServer`/`ClientScenarios` report `sb.*` as skipped when `smoketest.noSb` is set (before, they were not registered at all).
- README.md (branch line), TESTING.md (26.4 counts and adoption notes).

## Open points
- `forge/` not touched. `mod_description` (gradle/shared.properties) not checked for Backpacks wording.
- README's "Differences to mc/1.21.1" sections are older text and were not reviewed.
- No background task left running.

# Q1c-2: forge/ on 26.4 (done)

Forge 26.4-67.0.4, ForgeGradle 7.0.41 (both unchanged, no upgrade needed).

## Results as run
- forge `gradlew build`: 300 unit tests, 0 failures/errors. No GameTest suite in forge/.
- forge `runSmokeServer`: 15 checks, 0 failed, 6 `sb.*` skipped. `runSmokeClient`: 29 checks, 0 failed, 8 `sb.*` skipped.
- Temporary server probe (removed): powerlevel query/set 0 -> 2, set 99 refused; `ebe config set` and `powerlevel` suggestions returned.
- After the common change: fabric and neoforge `build` + `runSmokeClient` green (21 / 29 checks), fabric `runGametest` "All 99 required tests passed". Their smoke servers were not rerun.
- Screenshots (subset viewed; previews, outlines, planes fine): C:\Users\nikol\AppData\Roaming\Claude\side-session-notes\local_22f33e51-a14c-4fa6-8094-05113b27c24b\fabric-264-fg-smoke-client\screenshots
- Release jars (sha256): forge 4a5f9ff5..., fabric d06f806d..., neoforge 1c1339e0... (the last two replaced).

## Forge API changes
- `getSoundType(level, pos, entity)` -> `getSounds(level, pos, entity)` returning `BlockSoundSet`
- `BlockStateModel.collectParts(random, parts, ModelData)` -> `collectParts(random, parts)`
- `MenuScreens.register` private -> `RegisterEvent` with `ClientRegistries.MENU_SCREEN` (guard on the registry key)
- `RenderPipelines.MATRICES_FOG_SNIPPET` private on Forge -> common builds it from `GLOBALS_SNIPPET` + PROJECTION, DYNAMIC_TRANSFORMS, FOG
- HUD layers (`ForgeLayer.extract(graphics, delta)`), key mappings, networking, commands: unchanged

## Other changes and open points
- forge/build.gradle sets `smokeNoSb = true` so the smoke runs report `sb.*` as skipped.
- Forge client smoke log not scanned for warnings beyond the harness's own error check.
- Nothing known broken. No background task left running.
