# port-264: 26.4 port, handover (stopped at context limit, step 2 of 6 unfinished)

## Done
- Step 1 committed: versions/metadata, NeoForge `sophisticated_integration=false` (neoforge/build.gradle + gradle.properties, unverified by a build), 26.3 jars removed.
- WIP commit (does NOT compile): common non-GUI ports (commands, BlockSoundSet, Math.clamp, getDrops, spawnAfterBreak, render pipelines, GuiPipeline, TextureHandle), GUI mouse/partialTick params removed, pack format 129.
- NeoForge `createMinecraftArtifacts` ran (26.4 sources in neoforge/build/moddev/artifacts). Versions: Gradle fabric 9.8.0, neoforge 9.2.1... see gradle/wrapper; Loom 1.19.7, MDG 2.0.149, FG 7.0.41 (not yet tried on forge).

## Run Gradle
`JAVA_HOME=C:/Users/nikol/.gradle/jdks/eclipse_adoptium-25-amd64-windows.2` (system java is 21).
`cd fabric && ./gradlew compileJava --console=plain -I <notes>/port-264-tools/init.gradle` (maxerrs, English messages).

## Remaining fabric compile errors (34) and the fix
- PowerLevelCommand: `CommandPermissionLevels` is in `net.minecraft.commands` (the other int error is a cascade).
- Slot needs `Slot.Section`: MenuBase + 4 bag containers player slots HOTBAR/INVENTORY; TemplateSlot CONTAINER.
- GuiPipelines: move STENCIL_GRADIENT_PIPELINE above STENCIL_GRADIENT (forward reference).
- `visible` is protected: `isVisible()` / `setVisible()` (AbstractSimiScreen, ModifiersScreenList, BaseModifierEntry).
- BagWeights `tooltip(..., null, false)` -> last arg `0` (linesBeforeExtraSpace).
- MouseHandler `xpos()/ypos()` gone (fields private): RadialMenu 244/245, 746/747. See `getScaledXPos(window)` or an accessor mixin.
- FabricClientEvents: `MenuScreens.register` is private now; `Registry.register(BuiltInClientRegistries.MENU_SCREEN, ResourceKey.create(ClientRegistries.MENU_SCREEN, BuiltInRegistries.MENU.getKey(type)), factory)` (net.minecraft.client.core.registries, unverified). HudElement lambda signature changed (line 95; also MaterialCostOverlay).
- More errors will surface after these. Fabric API: fabric-rendering-v1 `LevelRenderEvents`, key-mapping `KeyMappingHelper.registerKeyMapping(mapping, KeyMappingContext...)`.
- Then: smoketest/gametest sources (getSoundType -> getSounds, GUI signatures), Forge `ForgeBlockEventHelper` (getSoundType), neoforge/forge client code, README/TESTING adoption notes.

## Verify at runtime
- `/ebe config` uses a custom PermissionCheck (EditCheck); world load must not crash.
- Outline/lines/planes pipelines rebuilt by hand from the 26.3 snippets (nonOitBuilder); check previews in smoke screenshots.

## Open points
- neoforge.mods.toml still declares the optional sophisticatedbackpacks/core dependencies.
- No background task left running except possibly a finished scratchpad unzip.

## Stopped at the limit (2026-12-12T12:59:14.519Z)

Reason: early | branch claude/sweet-meninsky-62d0eb | context 276,758 tokens

**Git status**

clean

**Last commits**

```
dd4d4253 wip: 26.4 port of common code (does not compile yet), handover report
8b6dd5c6 port: 26.4 versions and metadata, NeoForge without Backpacks integration
cf4d26a4 smoketest: player_settings_gui waits for the NeoForge config reload before reopening
3b7d81ad Merge gtfix/26.3: smoke/gametest test fixes
cdb8d0bd gametest: BuildRequest picks its own player's queued entry; preset test starts from the default preset
```

**Diff stat**

no changes

**Progress**

1/6, about 90 calls left

### Done

- Step 1 of 6 (versions and metadata), commit 8b6dd5c6. The NeoForge `sophisticated_integration=false` switch is not yet verified by a build.
- Part of step 2: common non-GUI ports and the GUI mouse/partialTick signatures, commit dd4d4253 (does not compile). Details in the top part of this report.

### Left

- Step 2: fix the 34 listed Fabric compile errors and whatever surfaces after them, then unit tests, GameTests, server and client smoke.
- Steps 3 to 6: NeoForge, Forge, full test run and screenshots, release jars. README/TESTING adoption notes. No tests run yet on any loader.

### State of the files

All work is committed. `mc/26.4` does not build on any loader; the three 26.3 release jars are removed and no 26.4 jars exist. Nothing pushed. Helper scripts are in the shared notes folder under `port-264-tools/`. The scratchpad unzip that was moved to the background (b08cpmddx) may have finished on its own; no Gradle build or game client is running from this session.
