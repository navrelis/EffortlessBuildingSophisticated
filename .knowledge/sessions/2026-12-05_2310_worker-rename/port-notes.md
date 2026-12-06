# Port guide: rename to Effortless Building Remastered (id `effortlessbuildingremastered`)

Reference: branch of worker "rename" on mc/1.21.1, commits "refactor: rename ..." (mechanical) and
"feat: migrate old sophisticatedbuilding ids ..." (migration). Repeat per branch in this order.

## 1. Mechanical rename (one commit)
1. `git mv` `common/src/main/resources/{assets,data}/sophisticatedbuilding` -> `.../effortlessbuildingremastered`,
   `common/src/smoketest/resources/data/sophisticatedbuilding` likewise; mixin configs
   `sophisticatedbuilding*.mixins.json` -> `effortlessbuildingremastered*.mixins.json` (common, fabric, forge-1.21, smoketest x3).
2. In every tracked text file except `changelog/`, `.knowledge/`, `*/release/*`:
   `sed -i 's/sophisticatedbuilding/effortlessbuildingremastered/g'`, then restore the keybind keys:
   `sed -i 's/key\.effortlessbuildingremastered\.\(category\|mode\.desc\|hud\.desc\|undo\.desc\|redo\.desc\|previous_build_mode\.desc\|disable_build_mode_toggle\.desc\|player_settings\.desc\)/key.sophisticatedbuilding.\1/g'`
   (check `ClientEvents` for the branch's keybind list first; older branches may have fewer).
3. `sed -i 's/Sophisticated Building/Effortless Building Remastered/g'` on the same file set (mod_name, lang values, docs).
4. Java package and class names (`SophisticatedBuilding*`) stay. Compile once.

## 2. Migration (files)
- common: `LegacyIds.java` (new: OLD_MODID, remap, oldId, renameKeys, copyConfig(s)); `CommonEvents.onPlayerLoggedIn` first line
  `LegacyIds.renameKeys(Services.PLATFORM.getPersistentData(player))`.
- Fabric: `mixin/LegacyRegistryNamesMixin` (MappedRegistry getHolder/get/containsKey by RL and ResourceKey -> LegacyIds.remap),
  listed in `effortlessbuildingremastered.fabric.mixins.json`; `FabricPlayerData.load` falls back to the old top-level tag;
  `ModConfigs.load` calls `LegacyIds.copyConfig` before `ConfigFile.load`.
- NeoForge: `NeoForgePlatformHelper.registerItem` -> `ITEMS.addAlias(old, new)`; `NeoForgeAttachments.register` ->
  `ATTACHMENT_TYPES.addAlias` for power_level; mod constructor `LegacyIds.copyConfigs(CONFIGDIR / defaultconfigs, ".toml")`
  before registerConfig; new `neoforge/.../mixin/ServerLifecycleHooksMixin` (HEAD of handleServerAboutToStart, copies
  `<world>/serverconfig`) + `effortlessbuildingremastered.neoforge.mixins.json` + second `[[mixins]]` in neoforge.mods.toml.
- Forge (forge/ shared with forge-1.21): `ForgeLegacyIds` (MissingMappingsEvent remap by namespace), mixins
  `LegacyRegistryNamesMixin` (targets NamespacedWrapper.getHolder RL/RK), `CapabilityDispatcherMixin` (renames ForgeCaps keys
  before deserializeNBT -> power level cap), `ServerLifecycleHooksMixin` (per-world serverconfig); new
  `forge/src/main/resources/effortlessbuildingremastered.forge.mixins.json`, forge/build.gradle manifest `MixinConfigs` + run
  arg `--mixin.config`; forge-1.21 override json lists the 3 mixins plus GuiMixin; constructors copy configs like NeoForge.
- Tests: `common/src/test/.../LegacyIdsTest`, `fabric/src/gametest/.../LegacyIdsGameTest` (+ entry in gametest fabric.mod.json,
  `GameTestSupport.spawnPlayer(helper, mode, profile)`), smoke `ServerScenarios.server_legacy_ids` registered in
  Fabric/NeoForge/Forge SmokeServerTests, TESTING.md row.

## Per-loader API notes (verify per version, do not guess)
- NeoForge 20.4+: `DeferredRegister.addAlias` / `Registry.addAlias`; MappedRegistry getHolder/get resolve aliases. Older
  (1.20.1 Forge-style NeoForge 47): use the Forge recipe.
- Forge 1.20.x/1.21: NamespacedWrapper.getHolder ignores ForgeRegistry aliases (holdersByName) -> mixin needed;
  MissingMappingsEvent exists since 1.19. Forge 1.16-1.18: `RegistryEvent.MissingMappings` (+ ItemStack reads by
  `ForgeRegistries.ITEMS.getValue`, which resolves aliases -> remap alone may suffice; check). Pre-1.20.6 Forge uses SRG at
  runtime -> mixins need a refmap (mixingradle) or MissingMappings only.
- Capabilities: ForgeCaps keyed by RL (CapabilityDispatcher). NeoForge 1.20.1 has Forge caps too; NeoForge 20.3+ attachments.
- Fabric: no registry aliases in Fabric API for 1.21.1 (registry-sync 5.3.2 has none); MappedRegistry mixin. Pre-1.20.5 items
  are read via `Registry.ITEM.get(new ResourceLocation(id))` in `ItemStack.of` -> same mixin on get(RL) covers it; method
  names differ on old versions (Yarn/intermediary via refmap).
- Pre-1.20.5 NBT item format uses `Count`/`tag`; ids still namespaced strings, same remap.
- 26.x: ResourceLocation renamed `Identifier`; `ResourceKey.identifier()` – adapt LegacyIds.
