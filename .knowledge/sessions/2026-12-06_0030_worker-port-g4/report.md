# Worker port-g4: rename + migration + art on 1.18.2, 1.18.1, 1.17.1, 1.16.5, 1.16.3

## rename-1.18.2 (from mc/1.18.2 d83080f)
Commits: 5cbd10c rename, efe4bf5 migration, 36f276d art. Build: fabric + forge `gradlew build` exit 0; unit tests fabric 166, forge 151 (0 fail);
Fabric runGametest "All 51 required tests passed" (incl. LegacyIdsGameTest x3); runSmokeServer fabric 8/8, forge 14/14, server.legacy_ids passed both.
API: LegacyIds uses `new ResourceLocation`, `ResourceKey.createRegistryKey(key.registry())`. LegacyIdsTest drops the ResourceKey case
(needs bootstrap on 1.18; covered by GameTest). Fabric mixin on MappedRegistry get/containsKey(RL), getHolder/get/containsKey(RK).
Forge: `RegistryEvent.MissingMappings<Item>`/`<MenuType<?>>` (FORGE bus); mixins remap=false (no refmap) on ForgeRegistry
getValue/getRaw/containsKey(RL) instead of NamespacedWrapper (SRG names); CapabilityDispatcher.deserializeNBT(CompoundTag);
ServerLifecycleHooks.handleServerAboutToStart. GameTest player case loads the old tag via player.load (no player-file login in 1.18 helper).
Art: 16/16 textures present; logo in both jars; forge manifest MixinConfigs set.
## rename-1.18.1 (from mc/1.18.1 73d1e22; modules fabric, forge, forge-1.18)
Commits: 54fcee0 rename, 3232bbe migration, 35e74a5 art. build exit 0 in all 3; unit fabric 166, forge 151, forge-1.18 151 (0 fail);
Fabric runGametest "All 51 required tests passed"; runSmokeServer fabric 8/8, forge 14/14, forge-1.18 14/14, server.legacy_ids passed in all.
API: no ResourceKey.registry() and no holders on 1.18.1 -> LegacyIds.remap(registryKey, key); Fabric mixin uses this.key(), no getHolder
target; GameTest checks Registry.ITEM.get(oldKey). forge-1.18 (Forge 38) gets the same mixins/MissingMappings via shared sources,
plus its own --mixin.config run arg, manifest MixinConfigs, smoke registration, logoFile. Art 16/16.
## rename-1.17.1 (from mc/1.17.1 cfc0906)
Commits: 22c97cb rename, d5f0111 migration, 2c47d4b art. build exit 0 fabric+forge; unit fabric 166, forge 151 (0 fail);
Fabric runGametest "All 50 required tests passed"; runSmokeServer fabric 8/8, forge 14/14, server.legacy_ids passed both.
API: as 1.18.1 (no holders); Forge 37: ServerLifecycleHooks in net.minecraftforge.fmllegacy.server; mixin compatibilityLevel
JAVA_16 (dev runtime Java 16, JAVA_17 fails); Forge smoke runner registers scenarios in a map (no @GameTest). Art 16/16.
## rename-1.16.5 (from mc/1.16.5 bb48088; modules fabric, forge, forge-1.16.4; Architectury Loom, Java 8)
Commits: b93e1db rename, 480630f migration, abfd3b1 art. build exit 0 in all 3; unit fabric 162, forge 151, forge-1.16.4 151 (0 fail);
Fabric runGametest (custom @ServerTest runner) 50/50 incl. LegacyIdsGameTest x3; runSmokeServer fabric 8/8, forge 14/14, forge-1.16.4 14/14, legacy_ids passed.
API: Java 8 (no List.of/copyOf, Files.readString, instanceof patterns); MappedRegistry has no containsKey(RK); BlockEntity.load(state, tag);
Forge 35/36: ServerLifecycleHooks in fml.server; mixins JAVA_8, name-only selectors + ordinal=0 (descriptor class names differ dev/SRG;
remapJar rewrote them to SRG descriptors, checked in the jar; prod run UNVERIFIED); mixin config via loom.forge.mixinConfig.
GameTest uses getOptional instead of DefaultedRegistry.containsKey (NoSuchMethodError in the 1.16.5 dev runtime). Art 16/16.
## rename-1.16.3 (from mc/1.16.3 aaf4a87; Architectury Loom, Java 8)
Commits: be5aa64 rename, 1a8ef57 migration, 6d176c9 art. build exit 0 fabric+forge; unit fabric 166, forge 151 (0 fail); Fabric runGametest
50/50; runSmokeServer fabric 8/8, forge 14/14, legacy_ids passed. API: as 1.16.5; Forge 34 has no getMappings(modid) -> getAllMappings
filtered by namespace. Art 16/16.

## All branches
Leftovers of sophisticatedbuilding (git grep, without changelog/, release/, .knowledge/): keybind keys (ClientEvents, en_us.json),
LegacyIds + migration code/comments (ModConfigs, SophisticatedBuildingForge, mixins), tests (LegacyIdsTest, LegacyIdsGameTest,
ServerScenarios), TESTING.md row. Accesswidener file renamed too (exists only on these branches). Java package, keybinds, version unchanged.
Open points: Forge MissingMappings path (old-world registry snapshot) and prod jars not run (dev smoke covers the lookup mixins);
1.16 prod mixin selectors checked only by inspecting the remapped jar. Each branch's report part lives in this file on rename-1.16.3 only.
No background tasks left running.
