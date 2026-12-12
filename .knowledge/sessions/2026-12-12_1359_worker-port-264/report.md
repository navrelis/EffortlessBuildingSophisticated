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
