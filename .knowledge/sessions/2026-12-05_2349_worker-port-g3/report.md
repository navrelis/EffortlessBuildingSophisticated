# Worker port-g3: rename + migration + art on 1.20.4, 1.20.1, 1.19.4, 1.19.2

## rename-1.20.4 (from mc/1.20.4)
Commits: f366f58 mechanical rename, d02f34e migration + tests, 54a1c16 art (16/16 textures, logo, fabric icon, forge+neoforge logoFile).
Evidence: `gradlew build` exit 0 on fabric, forge, neoforge (unit tests 166/151/151, 0 failures, LegacyIdsTest incl.);
fabric `runGametest` "All 52 required tests passed" (incl. LegacyIdsGameTest x3); `runSmokeServer`: fabric 14 checks,
forge 8, neoforge 14, all "passed": true incl. server.legacy_ids.
API differences vs 1.21.1: `new ResourceLocation(ns, path)`, `ResourceKey.create(ResourceKey.createRegistryKey(key.registry()), ..)`;
items in NBT `Count` byte, `ItemStack.of`, `chest.load(tag)`, `serializeNBT()` no provider; Fabric mixin without
getHolder(RL) (not in 1.20.4); Forge 49 (SRG runtime): no NamespacedWrapper mixin - items aliased with public
`ForgeRegistry.addAlias` in a LOWEST RegisterEvent listener (ItemStack.of uses Registry.get(RL), alias-aware) +
MissingMappings remap; CapabilityDispatcher.deserializeNBT(CompoundTag) and ServerLifecycleHooks (boolean) mixins are
remap=false (no refmap needed), MixinConfigs manifest + `--mixin.config` run arg; NeoForge 20.4 mods.toml (not
neoforge.mods.toml) gets the second [[mixins]]; access widener file renamed too.
Leftovers (`git grep sophisticatedbuilding`): keybind keys (ClientEvents 7 lines, en_us 8), LegacyIds, migration
comments/tests, TESTING.md row; changelog/, release jars.

## rename-1.20.1 (from mc/1.20.1; loaders fabric + forge, no neoforge module)
Commits: d49959e mechanical rename, 2dab018 migration + tests, 650402e art (16/16 textures, logo, fabric icon, forge logoFile).
Evidence: `gradlew build` exit 0 on fabric + forge (unit tests 166/151, 0 failures); fabric `runGametest` "All 51
required tests passed" (LegacyIdsGameTest ran); `runSmokeServer`: fabric 14 checks, forge 14, "passed": true incl. server.legacy_ids.
API differences vs 1.20.4: Forge 47 via MDG legacyforge (mixin arg as `programArgument` in runs.configureEach, manifest
MixinConfigs); Forge smoke template "smoketest_empty"; `new ServerPlayer(server, level, profile)` (no ClientInformation);
`NbtIo.writeCompressed(tag, File)`. LegacyIdsTest dropped the ResourceKey assertion: on 1.20.1 ResourceKey.createRegistryKey
needs the Minecraft bootstrap (unit tests have none); covered by LegacyIdsGameTest getHolder(ResourceKey) + smoke.
Leftovers: same set as 1.20.4 (keybind keys, LegacyIds, migration comments/tests, TESTING.md row).

## rename-1.19.4 (from mc/1.19.4; fabric + forge)
Commits: a7b7e91 mechanical rename, 4c2d4ff migration + tests, 1c479b6 art (16/16 textures, logo, fabric icon, forge logoFile).
Evidence: `gradlew build` exit 0 fabric + forge (unit tests 166/151, 0 failures); fabric `runGametest` "All 51 required
tests passed"; `runSmokeServer`: fabric 14 checks, forge 8, "passed": true incl. server.legacy_ids.
API differences vs 1.20.1: GameTestHelper has no assertFalse (assertTrue(!..)); the GameTest player is not placed through
the player list on 1.19.x, so LegacyIdsGameTest loads the saved file with PlayerList.load and runs LegacyIds.renameKeys
itself (the real login path is CommonEvents.onPlayerLoggedIn). Forge 45 APIs same as 47 (addAlias, MissingMappingsEvent,
CapabilityDispatcher.deserializeNBT(CompoundTag), handleServerAboutToStart boolean).
Leftovers: same set as 1.20.4.

## rename-1.19.2 (from mc/1.19.2; fabric, forge (43), forge-1.19 (41, shares ../forge))
Commits: e0b9b3f mechanical rename, 73beaa0 migration + tests, a414be8 art (16/16 textures, logo, fabric icon, forge logoFile; forge-1.19 jar checked).
Evidence: `gradlew build` exit 0 fabric, forge, forge-1.19 (unit tests 166/151/151, 0 failures); fabric `runGametest`
"All 51 required tests passed"; `runSmokeServer`: fabric, forge, forge-1.19 14 checks each, "passed": true incl. server.legacy_ids
(forge-1.19 re-run alone: the first run's daemon got an external `gradlew --stop`).
API differences vs 1.19.4: `Registry.ITEM` / `Registry.ITEM_REGISTRY`; `ForgeRegistry.addAlias` package-private in
Forge 41-43 -> new `@Invoker` mixin `ForgeRegistryAccessor` (remap=false); `new ServerPlayer(.., profile, null)`;
GameTestHelper has no assertTrue (branch-local assertTrue helpers). forge-1.19 build.gradle got the same mixin run arg
+ MixinConfigs manifest.
Leftovers: same set as 1.20.4.

## Open points
- Ported forward by cherry-pick (1.20.4 -> 1.20.1 -> 1.19.4 -> 1.19.2); comments name each branch's version.
- rename-1.20.4 Fabric LegacyRegistryNamesMixin javadoc still says "decoded through getHolder" (1.20.4 uses get(RL)); comment only.
- Smoke worlds are fresh: Forge alias path verified; MissingMappings remap of a real 5.2.0 world snapshot UNVERIFIED (as on 1.21.1).
- No background tasks left running.
