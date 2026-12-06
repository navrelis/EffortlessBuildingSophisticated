# Worker rename: mc/1.21.1 rename to Effortless Building Remastered + migration

Commits: f3d42ec (mechanical rename), 92597f7 (migration + tests + port notes).
Evidence: `gradlew build` exit 0 on fabric, neoforge, forge, forge-1.21 (BUILD SUCCESSFUL); fabric `runGametest`:
"All 51 required tests passed" (incl. LegacyIdsGameTest x3); LegacyIdsTest runs in every loader's `test`.
Changed: LegacyIds (common), CommonEvents login hook, Fabric LegacyRegistryNamesMixin/FabricPlayerData/ModConfigs,
NeoForge aliases (items, power_level attachment) + ServerLifecycleHooksMixin + neoforge mixins json, Forge ForgeLegacyIds
(MissingMappings), mixins NamespacedWrapper/CapabilityDispatcher/ServerLifecycleHooks + forge mixins json + build.gradle
manifest; tests LegacyIdsTest, LegacyIdsGameTest, smoke server.legacy_ids (all loaders), TESTING.md row. Port guide: port-notes.md.

Leftovers of `sophisticatedbuilding` (intended): keybind keys (ClientEvents, en_us.json, 8 keys), LegacyIds, migration
comments (ModConfigs, SophisticatedBuildingForge x2, SophisticatedBuildingNeoForge, NeoForgeAttachments), ServerScenarios,
TESTING.md row; changelog/, .knowledge/, */release/ old jars.

Open points:
- UNVERIFIED manual 5.2.0 world proof: Fabric dedicated server setup was refused by the permission classifier (writing
  eula=true on the user's behalf). Needs user OK; plan: old jar in mods, /setblock chest + item frame with old ids, restart
  with new jar, /data get. Player inventory needs a client (covered by GameTest with a 5.2.0-format player file).
- UNVERIFIED NeoForge/Forge runSmokeServer (server.legacy_ids) not run; Forge MissingMappings path untested.
- Non-keybind `key.*` lang keys (power_level, placement_reach, ...) moved to the new id (assumption: only keybinds stay).
- No background tasks left running.

## Stopped at the limit (2026-12-05T22:21:55.367Z)

Reason: soft | branch claude/hungry-brahmagupta-0ae46e | context 301,965 tokens

**Git status**

clean

**Last commits**

```
e929d84 chore(knowledge): rename worker report
92597f7 feat: migrate old sophisticatedbuilding ids, player data and configs
f3d42ec refactor: rename mod to Effortless Building Remastered (id effortlessbuildingremastered)
ab4de18 fix(radial): no description line under the hovered build mode
6ac9e5d chore(knowledge): wheel-text report
```

**Diff stat**

no changes

**Progress**

5/6

### Done

Rename + migration on mc/1.21.1 (f3d42ec, 92597f7); 4 loaders build green, Fabric GameTests 51/51; port-notes.md written.

### Left

Manual 5.2.0 Fabric dedicated-server proof (blocked: eula=true needs user OK); NeoForge/Forge runSmokeServer for server.legacy_ids.

### State of the files

All committed on claude/hungry-brahmagupta-0ae46e; nothing uncommitted.
