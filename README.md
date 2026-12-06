# Effortless Building Expanded - Minecraft 1.21.1

This branch (`mc/1.21.1`) holds Effortless Building Expanded for Minecraft 1.21.1 and 1.21 on Fabric, NeoForge and Forge.
It is the reference layout for the other Minecraft versions: loader-neutral code lives once in `common/`, and every
loader folder is a standalone Gradle build that compiles `common/` together with its own sources into one mod jar.

The jars declare exactly Minecraft 26.2, the only version they were run on (26.2 removed `MultiBufferSource` and
`Tesselator` and reversed the depth buffer, so the 26.1.x jars cannot draw the previews on it; Sophisticated
Backpacks for NeoForge 26.2 itself requires Minecraft 26.2).

## Layout

```
gradle/shared.properties   mod id, name, version, license, authors, description, Minecraft version (read by every loader build)
common/                    loader-neutral code and assets, no build of its own
  src/main/java              mod logic; loader APIs only through sophisticated.building.platform.Services
  src/main/resources         assets (item model definitions in assets/<modid>/items), data (recipes carry Fabric,
                             NeoForge and Forge load conditions), mixin config (GuiGraphicsExtractor accessor), GUI stencil shader
  src/test/java              unit tests, run by every loader build
  src/smoketest              in-game smoke test harness (dev only, see TESTING.md)
  src/smoketestBackpacks     Sophisticated Backpacks fixture of the harness (NeoForge only)
fabric/                    Fabric build (Loom): entry points, platform services, JSON config backend, GameTests
                           (src/gametest); no backpack integration (no Sophisticated Backpacks for Fabric 26.2)
neoforge/                  NeoForge build (ModDevGradle): entry points, platform services, ModConfigSpec configs,
                           power level attachment, Sophisticated Backpacks integration (official build) with Curios fallback
forge/                     Forge build (ForgeGradle 7): entry points, platform services, ForgeConfigSpec configs,
                           power level capability, level render mixin (Forge mixin config); no backpack integration
                           (no Sophisticated Backpacks for Forge 26.2)
changelog/                 patch notes
build-all.ps1              builds every loader folder in turn
```

Platform services (`common/.../platform/services`, implementations registered in each loader's
`META-INF/services`): `IPlatformHelper`, `IBlockEventHelper`, `INetworkHelper`, `IConfigHelper`, `IClientHelper`
(client only, via `ClientServices`) and the optional `IBackpackIntegration` (falls back to a no-op when Sophisticated
Backpacks is absent or a loader build ships no integration). `common/` must not import loader or optional-mod APIs;
`checkCommonIsLoaderNeutral` (part of `check`) fails the build if it does.

The ghost block previews and outlines use the Catnip outliner and GUI widgets vendored under
`sophisticated.building.create.catnip` (MIT, see `LICENSE_Ponder.txt`); the mod has no Flywheel/Ponder/Catnip dependency.
Since Minecraft 26.2 they record their vertices and submit them to the level's `SubmitNodeCollector` (see "Minecraft
26.2" below).

## Versions

| | Fabric | NeoForge | Forge |
|---|---|---|---|
| Loader (built against) | Loader 0.19.5, Fabric API 0.161.0+26.2 | 26.2.0.88 | 65.1.3 |
| Minimum declared | Loader 0.19.5, Fabric API 0.161.0 | 26.2.0.88; Backpacks 3.26.2, Core 1.5.0 (optional) | 65.1.3 |
| Minecraft declared | 26.2 | [26.2] | [26.2] |
| Build plugin, Gradle | Loom 1.18.2 (`fabric-loom`, no remapping), Gradle 9.8.0 | ModDevGradle 2.0.147, Gradle 9.2.1 | ForgeGradle 7.0.40, Gradle 9.5.0 |
| Sophisticated Backpacks | none | Backpacks 26.2-3.26.2.2154, Core 26.2-1.5.0.2337 (Modrinth maven) | none |

No mappings: Minecraft ships unobfuscated since 26.1. Java 25 (also the Gradle JVM: `JAVA_HOME` must be a JDK 25).
Curios 16.0.0+26.2 (NeoForge, compile only and in the smoke runtime).

## Differences to mc/1.21.1

### Forge 1.21

Forge 51, the only Forge for Minecraft 1.21, cannot load the Forge 1.21.1 jar, so `forge-1.21/` builds a second Forge
jar (`effortlessbuildingexpanded-forge-1.21-6.0.0.jar`, Minecraft `[1.21]`, Forge `[51.0.33,)`). It compiles `../forge/src`
(main and smoketest), `../forge/src/main/templates` and `../common` as they are, except the files its own `src/` has
under the same path: a `Sync` task copies `../forge/src/<set>/<kind>` without those into
`build/generated/sharedForge`, so every shared file is compiled once and an override replaces its original (the
exclusion is decided when the copy runs, so an added override needs no reconfiguration, also with the configuration
cache). The overrides, everything Forge 51 lacks:

* `SophisticatedBuildingForge`: a no-argument mod constructor with `FMLJavaModLoadingContext.get()` and
  `ModLoadingContext.get().registerConfig` (constructor injection of `FMLJavaModLoadingContext` is Forge 52+).
* `SophisticatedBuildingForgeClient` + `mixin/GuiMixin` (`effortlessbuildingexpanded.forge.mixins.json`, `MixinConfigs`
  manifest entry): Forge 51 has no way to add HUD layers (`AddGuiOverlayLayersEvent`/`ForgeLayeredDraw` are Forge 52+,
  its `RegisterGuiOverlaysEvent` is never posted, `RenderGuiEvent` only comes from the unused `ForgeGui`), so the
  material cost overlay and the build HUD are drawn after vanilla's whole HUD (on 1.21.1: the cost overlay above the
  crosshair, the build HUD on top). The cost overlay still hides with F1.
* Smoke harness: `ForgeSmokeTest` (no-argument constructor; runs `ServerLifecycleHooks.handleServerAboutToStart` for
  the game test server, which Forge 51 never does, so the SERVER config is loaded) and its `mods.toml`
  (`loaderVersion="[51,)"`).

Forge 51's `bootstrap-api` pulls in jopt-simple 6.0-alpha-3 (module `joptsimple`) while its modlauncher needs 5.0.4
(module `jopt.simple`); `build.gradle` forces 5.0.4, otherwise every dev run stops with "Module jopt.simple not
found". Forge runs on Mojang names since 1.20.6 (the Forge 51 universal jar references `Minecraft.options`, not
`f_91066_`), so the jar is not reobfuscated, as on 1.21.1.

## Player settings (client config)

The Player Settings screen (`gui/buildmode/PlayerSettingsGui`) edits the client config (`ClientConfig`: Visuals and
Performance). It opens from the radial menu (button above Modifier Settings, action `OPEN_PLAYER_SETTINGS`) and with
the key "Open Player Settings" (unbound by default, category Effortless Building Expanded; `ClientEvents.PLAYER_SETTINGS_KEY`).
Switches are ON/OFF buttons, numbers are sliders over the config ranges (`gui/SliderValues`); changes apply at once,
"Reset to Defaults" restores them, Done/Escape/the key write the loader's file through `IConfigHelper#save`
(`config/effortlessbuildingexpanded-client.json` on Fabric, `config/effortlessbuildingexpanded-client.toml` on NeoForge and Forge).
The radial menu's Mini Block Preview toggle writes the same `showMiniBlockPreview` setting. The mini block previews are
the small ghosts of the new block (`previewScale`) that `BlockPreviews.renderBlockPreviews` draws inside the outline;
`maxMiniBlockPreviews` caps how many (0 = no limit).

## Survival charging and undo (server)

`ServerBlockPlacer` charges the item count of every placed state (`ReplaceRules.restoreCost`: a merge costs one item,
three candles onto air three), and only for blocks really set (`BlockHelper.placeSchematicBlock` reports it, the
loader's place event can refuse it). Undo of a merge (`ReplaceRules.Action.UNMERGE`) puts the old state back without
mining and gives the merged item back; undo/redo of a block already in the target state counts as done.

## Build and test

Each loader folder has its own Gradle wrapper (Fabric: Gradle 9.8.0, NeoForge: Gradle 9.2.1, Forge: Gradle 9.5.0).
Java 25, and Gradle itself must run on a JDK 25 (`JAVA_HOME`): Loom 1.18 and ModDevGradle for 26.x refuse to configure
on an older JVM (CI: `ci_gradle_jdk=25` in every loader's `gradle.properties`).

```
cd fabric   && ./gradlew build          # jar in fabric/build/libs, runs common + Fabric unit tests
cd fabric   && ./gradlew runGametest    # in-world GameTests (not part of build)
cd neoforge && ./gradlew build          # jar in neoforge/build/libs, runs the common unit tests
cd forge    && ./gradlew build          # jar in forge/build/libs, runs the common unit tests
./build-all.ps1                         # all three, stops at the first failure
```

In-game smoke tests (`gradlew runSmokeClient` / `runSmokeServer` in every loader folder, `sb.*` checks on NeoForge):
see [TESTING.md](TESTING.md).

Forge: the first build sets up Minecraft through ForgeGradle's Mavenizer (several minutes); do not run it in parallel
with another ForgeGradle 7 build on a cold cache. The Forge dev runs (`runClient`, `runServer`, `runGameTestServer`)
have no Sophisticated Backpacks and no `runClientExported`.

## Run

`runClient`, `runServer` in either folder (plus `runGametest` on Fabric, `runGameTestServer` on NeoForge and Forge).
Only the NeoForge dev runtime has Sophisticated Backpacks/Core. Accept the EULA in `<loader>/run/eula.txt` for
`runServer`.

`runClientExported` (Fabric, NeoForge) starts a client that loads only the jars in `<loader>/run-exported/mods` (for
testing exported jars; on Fabric put Fabric API there too).
