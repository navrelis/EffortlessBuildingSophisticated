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
