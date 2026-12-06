# limit: 10000 block limit after upgrade (mc/1.21.1)

## Root cause (from code, not reproduced in game)
- The `configVersion` suspect is NOT the cause: the option's default is 0 (ServerConfig/CommonConfig `defineInRange("configVersion", 0, ...)`), a pre-7 file reads as 0 and `migrated()` fires. New test proves it.
- Real cause: ordering on Fabric. `FabricCommonEvents` JOIN handler sends `ServerConfigSyncPacket.fromCurrent()` BEFORE `CommonEvents.onPlayerLoggedIn`, which is where `ConfigMigration.run()` ran. The packet carries the old 10000. In singleplayer the client and integrated server share the static `ServerConfig`, and `ServerConfigSyncPacket.Handler` -> `ModConfigs.applyServerSync` loads that stale JSON over the just-migrated 1,000,000. The file on disk is migrated but memory has 10000 for that session; `done=true` so it is never redone; any later config save writes 10000 back with version 7.
- Fix: `FabricBootstrap` SERVER_STARTING now runs `ConfigMigration.run()` right after `loadServer()`, before any join. The login call stays (idempotent, NeoForge path).

## Changes
- FabricBootstrap.java (migration at SERVER_STARTING)
- ServerBlockPlacer.java: `tooManyBlocks()` red message + `[Raise limit]` (SUGGEST_COMMAND, hover) or grey "Ask a server admin..." line
- BuildLimits.raisedLimit(current, size, max) = min(max, max(2*current, size))
- en_us.json: 3 keys after too_many_blocks (.raise, .raise_hover, .ask_admin)
- Tests: BuildLimitsTest.raisedLimit..., fabric ConfigMigrationTest (file without Version reads 0 and migrates; version 7 keeps value)

## Command
`/ebe config set Validation.maxBlocksPlacedAtOnce <value>` (ConfigCommand: literal ebe > config > set > key word > value greedy; key = ConfigValue.getPath(), checked in code). Suggested only, not run, by click.

## Open points
- Op check uses `ServerConfigEditor.canEdit` (permission level `Admin.configPermissionLevel`, default 2), not a hard 2, so the button only shows when the command works.
- No button if the limit is already at its max (target <= current).
- Step 4: CommonConfig creative limit is migrated in the same run() (before CommonConfigSyncPacket in onPlayerLoggedIn, so the client gets the new value); non-creative limits never had 10000 problems. Client preview uses the synced values. Not changed.
- NeoForge/Forge: syncs there happen after login, so not affected by this ordering; not checked at runtime.
- Not verified in a running game.

## Evidence
- `cd fabric && ./gradlew build -q` : EXIT 0 (includes common tests, LangKeysTest, fabric tests).
