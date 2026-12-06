# modid: mod id effortlessbuildingremastered -> effortlessbuildingexpanded, 7.0.0
Commits: 632bb0fb, 402f00e1 (+ report). Name "Effortless Building Expanded"; package, keybind ids (key.sophisticatedbuilding.*) unchanged.
Migration points (LegacyIds.OLD_MODIDS = [sophisticatedbuilding, effortlessbuildingremastered]; add new old id there for later renames):
- Registry names: NeoForge item + attachment aliases (all old ids), Forge missing mappings (loop) + registry mixin, Fabric MappedRegistry mixin.
- Player data keys: LegacyIds.renameKeys at login (newest old id wins); Fabric player tag (new, else newest old id); Forge capability mixin; NeoForge attachment alias.
- Config files: LegacyIds.copyConfig(s) (new missing -> copy newest old file): Fabric ModConfigs json, Forge/NeoForge toml in config, defaultconfigs, per-world serverconfig.
Not migratable: sysprop effortlessbuildingremastered.*.smoketest (dev only, renamed); datapacks/recipes/tags referencing old namespace in worlds; Fabric-side non-registry data keyed by old id elsewhere (none found).
Evidence: build-all.ps1 green (4 loaders); fabric runGametest, test, runSmokeServer exit 0; neoforge runSmokeServer exit 0 (server.legacy_ids PASS for both old ids on both). Forge/forge-1.21 migration code compiled only, no runtime test (smoke not requested).
Open: CHANGELOG/patch notes not written; release/ dirs still hold old 6.0.0 jars.
