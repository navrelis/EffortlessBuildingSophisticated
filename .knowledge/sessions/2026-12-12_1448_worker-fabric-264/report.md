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
