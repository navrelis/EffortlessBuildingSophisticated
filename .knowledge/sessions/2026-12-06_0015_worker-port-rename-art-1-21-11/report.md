# Worker port-g2: rename + migration + art on mc/1.21.11, 26.1.2, 26.2, 26.3

Branches (each: mechanical rename, migration, art; not merged, not pushed):
- rename-1.21.11: 17584d8, 253c38a, 97db1c4
- rename-26.1.2: 737ff91, 02c6dc0, 469b3ca
- rename-26.2: ee94a27, 0ebb63f, d4de83a
- rename-26.3: 006991d6, be840cae, c133fc36

Evidence (gradlew build --no-daemon exit 0 on every loader module; JDK 25 via JAVA_HOME for 26.x):
- 1.21.11: unit tests fabric 166 / neoforge 151 / forge 151, 0 failed; runGametest "All 52 required tests passed";
  runSmokeServer fabric/neoforge/forge "passed": true incl. server.legacy_ids.
- 26.1.2: same counts; gametest 52 passed; smoke fabric, neoforge, forge, neoforge-26.1 all passed incl. server.legacy_ids.
- 26.2: same counts; gametest 52 passed; smoke fabric, neoforge, forge passed incl. server.legacy_ids.
- 26.3: same counts; gametest 52 passed; smoke fabric, neoforge, forge passed incl. server.legacy_ids.

API differences vs the 1.21.1 reference (all three branches):
- ResourceLocation -> Identifier, ResourceKey.identifier(), CompoundTag.keySet(), Optional getters (getLongArray/getString).
- MappedRegistry: get(Identifier|ResourceKey) -> Optional<Holder.Reference>, getValue(...), containsKey(...) (Fabric mixin targets).
- Forge 61-65: NamespacedWrapper overrides get(Identifier)/get(ResourceKey) from its name map -> mixin targets those;
  SubscribeEvent from eventbus.api.listener; manifest MixinConfigs lists common + forge configs (26.2 merges the
  migration mixins into the existing forge mixin config with LevelRendererMixin).
- Fabric player data via ValueInput: PlayerDataMixin falls back to the old top-level tag (FabricPlayerData unchanged).
- Player load: placeNewPlayer no longer reads the save; GameTestSupport.spawnPlayer(profile) loads it like the login.
- Smoke registration: common SmokeServerTests function map + test_instance/test_environment JSON (smoke_legacy_ids).
- NeoForge: addAlias(oldId, key.identifier()) in registerItem(path, factory); 26.1.2 neoforge-26.1 mods.toml gets the 2nd [[mixins]].
- ItemStack.parseOptional gone -> ItemStack.OPTIONAL_CODEC with registry ops in ServerScenarios.

Leftovers of `sophisticatedbuilding` (intended): keybind keys (ClientEvents, en_us.json 7), LegacyIds + tests, migration
comments, README history line (`was key.sophisticatedbuilding.category`), TESTING.md row; changelog/, release jars, .knowledge.
Art: all 16 PNGs existed on every branch; logo + fabric icon + forge/neoforge logoFile.

Open points:
- The 1.21.9+ key category id changed to effortlessbuildingremastered:main (category is not persisted; keybind ids kept).
- No manual old-world proof (same as reference); covered by GameTest/smoke only.
- 26.3 only: NeoForge config types LOCAL/SYNCED keep their file names <id>-local/-synced.toml (FML 12
  ModConfig.Type.extension() = lower-case name; synced in config/ with world serverconfig override) ->
  LegacyIds.copyConfigs also copies "local" and "synced" (harmless elsewhere); LegacyIdsTest checks synced.
  Conflict resolved in SophisticatedBuildingNeoForge (LOCAL/SYNCED registration kept).
- Background tasks: none left running (an early background verify run was stopped with TaskStop; later runs foreground).
