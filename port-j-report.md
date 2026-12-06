# port-j: 7.0.0 ported to mc/26.1.2 (branch port-26.1.2, nothing pushed)

## Method
- `merge -s ours 3ae47c20`, then 7.0.0 content applied as `git diff 377037f5 mc/26.2 | git apply --3way` (26.2 pre-port -> 26.2 port),
  so the 26.2 resolutions land on 26.1.2's own code; only 6 conflicts (README, TESTING, RadialMenu, RenderHandler,
  forge/build.gradle, forge smoketest pack.mcmeta), resolved keeping 26.1.2 content with the id renamed to expanded
  (pack.mcmeta keeps 26.1.2's format 101). Then `merge -s ours mc/1.21.1` for ancestry (718928f7 is inside the 26.2 diff).
- mod id expanded, LegacyIds.OLD_MODIDS = sophisticatedbuilding, effortlessbuildingremastered (from 26.2 port), mod_version 7.0.0.
- neoforge-26.1 (26.1.2-only module) ported by hand: build.gradle/settings/mods.toml as neoforge/, clone handler without onPlayerCloned.

## 26.2 -> 26.1.2 fixes
- OutlineRenderTypes xray pipeline: `.withSampler("Sampler1")` (no BindGroupLayouts); `minecraft.setScreen` (not `gui.setScreen`, also smoketest ClientScenarios);
  gametest banners `Items.WHITE_BANNER`/`Blocks.WHITE_WALL_BANNER`.

## Verification (JAVA_HOME = jdk 25)
- `build-all.ps1`: fabric, forge, neoforge, neoforge-26.1 all BUILD SUCCESSFUL (Fabric unit tests included).
- Fabric `gradlew test runGametest`: BUILD SUCCESSFUL, "All 99 required tests passed".
- Smoke runs (Fabric, NeoForge runSmokeServer): NOT VERIFIED, runs denied by auto mode.

## Open points
- Release jars still 6.0.0. Forge-side `LevelRendererMixin` (26.2-only) not applied. Client smoke not run.
- Later: perf features restored (0fa96b9c); BuildRequestGameTest picks own player's entry; ServerConfigEditGameTest sets preset balanced itself (flaky: ConfigScope.baseline leaves custom). Re-run: build-all green, Fabric test + runGametest 99 passed.
