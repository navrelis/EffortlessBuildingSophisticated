# port-263: Minecraft 26.3 port (from mc/26.2), mod 5.2.0

Commits: 60cc833 versions, db15c04 API port, 26cc6dc docs+Forge pack formats, 6e92b9f release jars.

| | Fabric | NeoForge | Forge |
|---|---|---|---|
| Loader | Loader 0.20.1 (stable), API 0.169.0+26.3 | 26.3.0.119 (non-beta) | 66.1.9 (recommended+latest) |
| Plugin | Loom 1.19.7 | MDG 2.0.149 | FG 7.0.41 |
| SB/Core | none (Modrinth: neoforge only) | SB 26.3-3.26.23.2266, Core 26.3-1.5.44.2512, Curios 17.0.2+26.3 | none |
Sources: maven-metadata (minecraftforge/neoforged/fabricmc), Forge promotions_slim, meta.fabricmc.net, Modrinth API.

Evidence (JDK 25): `gradlew build` Fabric 162 / NeoForge 147 / Forge 147 tests, 0 failures; Fabric runGametest
"All 49 required tests passed"; runSmokeServer Fabric 7 (1 skipped), NeoForge 16 (sb.worn_backpack skipped), Forge 7,
all passed. release.ps1 -NoBuild: 3 jars ok (<loader>/release/sophisticatedbuilding-<loader>-26.3-5.2.0.jar).

Main changes: GLFW->SDL3 (KEY_* scancodes, Type.KEYBOARD, SDL mouse state), blaze3d.pipeline -> renderpearl.api.pipeline,
VertexRecorder#setUv3, PoseStack#rotate, swing(hand, anim, false), placeItemBackInInventory(stack, SERVER_ONLY),
ice tag, tooltip flag; NeoForge ModConfig.Type COMMON->LOCAL, SERVER->SYNCED, ItemHandlerHelper -> vanilla;
Forge pack.mcmeta 121; smoke harness ported to SDL (ClientWindow, SmokeWindowHints, 3 SmokeWindowMixins).

Open points:
- runSmokeClient not run: SDL harness (focus/input detach, mixin targets) and 26.3 client rendering unverified.
- NeoForge config mapping COMMON->LOCAL / SERVER->SYNCED inferred from FML 12 bytecode (no docs found); file
  names/locations of the configs may differ from 26.2 (existing configs might not be picked up).
- NeoForge giveItemToPlayer now vanilla placeItemBackInInventory: no pickup sound as ItemHandlerHelper played.
- Swing animation: placing uses item interact animation, breaking attack animation (26.3 split of one component).
- Patch notes 5.2.0 list no artifacts: unchanged. CI workflow is generic (reads ci_gradle_jdk): unchanged.
- No background tasks left running.

## Stopped at the limit (2026-12-05T21:28:48.242Z)

Reason: early | branch claude/affectionate-shirley-9ded11 | context 277,612 tokens

**Git status**

```
 M common/src/main/java/sophisticated/building/render/BuildRenderTypes.java
 M common/src/main/resources/assets/sophisticatedbuilding/shaders/core/gui_stencil_gradient.fsh
 M common/src/smoketest/java/sophisticated/building/smoketest/client/ClientScenarios.java
 M common/src/smoketest/java/sophisticated/building/smoketest/client/RadialMenuDriver.java
 M forge/src/smoketest/java/sophisticated/building/smoketest/forge/mixin/SmokeWindowMixin.java
```

**Last commits**

```
584f4d9 Merge branch 'mc/26.2' into claude/affectionate-shirley-9ded11
a2ce2ee docs: port-263 report
6e92b9f release: 5.2.0 release jars for 26.3
26cc6dc docs: 26.3 versions, Forge 66 pack formats, test results
db15c04 port: fix 26.3 API changes
```

**Diff stat**

```
 .../java/sophisticated/building/render/BuildRenderTypes.java  |  3 +++
 .../shaders/core/gui_stencil_gradient.fsh                     | 11 ++++++-----
 .../building/smoketest/client/ClientScenarios.java            |  3 ++-
 .../building/smoketest/client/RadialMenuDriver.java           |  2 +-
 .../building/smoketest/forge/mixin/SmokeWindowMixin.java      |  2 +-
 5 files changed, 13 insertions(+), 8 deletions(-)
```

**Progress**

2/5, about 8 calls left

### Done

- Lead's review task: merged mc/26.2 cleanly (584f4d9, credits fix: mod_authors "Requios, Navrelis", LICENSE).
- runSmokeClient now passes on all three: Fabric 16/16, NeoForge 24/24, Forge 16/16 (0 skipped).
- The port had broken these, now fixed: GUI stencil shader `gui_stencil_gradient.fsh` in the new 26.3 GLSL format (`#version 330`, `#include`, layout locations), which crashed the game;
  BuildRenderTypes LINES pipeline adds `ColorTargetState.DEFAULT` (26.3 LINES_SNIPPET has none: "color attachment
  count must match" crash when drawing mirror lines); harness MouseButtonInfo(0) -> InputConstants.MOUSE_BUTTON_LEFT (SDL
  left = 1) in ClientScenarios/RadialMenuDriver; Forge SmokeWindowMixin uses the explicit 8-arg Window `<init>(...)V`
  descriptor (plain "<init>" scanned 0 targets on Forge 66). Fabric screenshots line_preview/mirror_placed look right.
- NeoForge config: 26.3 writes config/sophisticatedbuilding-synced.toml and -local.toml (global config/, no per-world
  serverconfig/ as 26.2's -server.toml); NeoForge, SB and Curios do the same.

### Left

- The fixes above are committed ("fix(26.3): client smoke fixes and report"). The commit has no Co-Authored-By trailer: Handoffer only allowed a simple message.
- Rebuild the release jars, then commit them by explicit paths: release.ps1 (without -NoBuild, since mod_authors changed), then git add the 3 jars and SHA256SUMS.
- Re-run `gradlew build` on all loaders after the shader/pipeline changes (smoke runs compiled them; unit tests not re-run).
- Update TESTING.md Findings (26.3) with the client counts and the 3 fixes; send the lead the ≤12-line report.

### State of the files

Branch claude/affectionate-shirley-9ded11 at 584f4d9 (merge) plus uncommitted edits in:
common/src/main/resources/assets/sophisticatedbuilding/shaders/core/gui_stencil_gradient.fsh,
common/src/main/java/sophisticated/building/render/BuildRenderTypes.java,
common/src/smoketest/java/.../client/{ClientScenarios,RadialMenuDriver}.java,
forge/src/smoketest/java/.../forge/mixin/SmokeWindowMixin.java. Release jars still the pre-merge 26.3 ones.
Stale forge/build/classes/java/smoketest deleted (old-branch output). No background tasks running.
