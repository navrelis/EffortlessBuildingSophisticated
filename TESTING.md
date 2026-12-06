# Testing Effortless Building Remastered 1.20.1

Three layers, from fast to real:

| Layer | Command (in a loader folder) | What it proves |
|---|---|---|
| Unit tests | `gradlew build` | Pure logic in `common/src/test` (150 tests on Fabric incl. its config tests, 136 on Forge) |
| Fabric GameTests | `gradlew runGametest` | 48 server-side building rules (`fabric/src/gametest`), incl. balanced survival breaking (`BalancedBreakingGameTest`) |
| **In-game smoke tests** | `gradlew runSmokeClient` / `gradlew runSmokeServer` | The mod works in a real game on this loader, including the Sophisticated Backpacks (SB) integration |

`gradlew build` compiles the smoke harness (so it cannot rot) but never runs it. The harness is dev-only: it lives in
its own source set, is loaded only by the smoke runs, and never ends up in the mod jar.

## Running the smoke tests

```
cd fabric   && gradlew runSmokeClient -PsmoketestOut=<absolute dir> --no-daemon
cd fabric   && gradlew runSmokeServer -PsmoketestOut=<absolute dir> --no-daemon
```

Same for `forge`. Without `-PsmoketestOut` the result goes to `<loader>/build/smoketest/client` or `.../server`.

- **runSmokeClient** starts a real client: muted, moved to a secondary monitor if there is one, and deaf to real
  keyboard and mouse input (its GLFW input callbacks are removed; the harness does not need them), so clicking into the
  window cannot disturb a run. It never touches the OS mouse cursor or the focus: the window is created unfocused
  (harness mixin `SmokeWindowMixin` on both loaders, GLFW hints FOCUSED/FOCUS_ON_SHOW off right before the window is
  created; on Forge the smoke client task first writes `earlyWindowControl = false` into the run's `config/fml.toml`,
  so FML's early loading window, which is created before any mod code and takes the focus, is not used and the game
  creates its window itself), is marked inactive for the whole run so the game never grabs, hides or warps the cursor
  (`ClientWindow#keepOffTheCursor`: focus callback removed, `Minecraft#windowActive` false, Windows `WS_EX_NOACTIVATE`),
  and the harness moves only the game's own pointer (`MouseHandler#xpos/ypos`) and calls the input handlers directly.
  On the title screen the harness creates a fresh superflat world with a unique name
  (`sb-smoketest-<time>`, older ones are deleted) through the vanilla world creation flow (no quick play), runs the
  client scenarios, writes the result and stops the game. It takes about a minute after the game has loaded. The game
  directory is `<loader>/build/smoketest/client-run`; putting `soundCategory_master:0.0` and `pauseOnLostFocus:false`
  into its `options.txt` beforehand also silences the title screen before the harness mutes the game.
- **runSmokeServer** is headless (no GPU needed, for CI): a game test server runs the server scenarios with fake
  survival players and real backpacks, writes the same result file and exits. On Forge the task starts every run on a
  fresh superflat world (it writes the game directory's `server.properties` and deletes the old world): Forge 1.20.1's
  game test server takes its world from `server.properties`, and with the default normal terrain the test structures
  at y -60 sat in caves, where falling gravel could fill them (one flaky `sb.worn_backpack` in the first runs).

The game exits by itself in every case: after the scenarios, on a failure screen, on a crash (a JVM shutdown hook
writes a failing `harness.completed` check), and after the internal watchdog (5 min,
`-Deffortlessbuildingremastered.smoketest.timeoutSeconds=<s>` to change; writes a failing `harness.watchdog` check). The
Gradle task additionally has a 15 minute timeout for a game that hangs before the harness even starts.

The task passes only if the result file was written, every check passed and the game exited normally
(`../gradle/smoketest.gradle`); it prints every check. Old results and screenshots in the output directory are
deleted when the task starts.

### Result contract

`<dir>/smoketest-result.json`:

```json
{
  "passed": true,
  "checks": [ { "name": "sb.tier_cap", "passed": true, "detail": "..." } ],
  "screenshots": [ "C:\\...\\screenshots\\line_preview.png" ]
}
```

- `passed` is true when there is at least one check and all passed.
- A skipped check has `"passed": true`, `"skipped": true` and a detail starting with `SKIPPED:`.
- Checks named `sb.*` are Sophisticated Backpacks checks. A loader build that ships the SB integration
  (`META-INF/services/sophisticated.building.platform.services.IBackpackIntegration`) must report passing `sb.*` checks;
  on 1.20.1 both Fabric and Forge do.
- The file is rewritten after every check (atomically), so a crash or a kill still leaves the checks done so far.

## Scenarios

### Client (`runSmokeClient`, both loaders)

Every step goes through the path a player uses: clicks are real key mapping presses (the mod's `ClientEvents` mouse
handling calls `BuilderChain`, and vanilla's own interaction runs next to it, as for a player), build modes are picked
in the radial menu, the mirror is added in the modifier screen, and the builds reach the integrated server as the
mod's packets. Setup (inventories, backpacks, game mode) and all assertions run on the server thread against the
server world.

| Check | Asserts |
|---|---|
| `client.world_joined` | A fresh superflat world was created and joined (fails at once on a failure screen) |
| `client.mod_data_pack_compatible` | The mod's data pack is enabled and not flagged incompatible (Forge; Fabric serves mod data through one combined pack) |
| `client.radial_menu_opens` | The radial key opens `RadialMenu`, it renders (its hit-test highlights LINE under the mouse), a click selects LINE, releasing the key closes it. Screenshot `radial_menu` |
| `client.buildmode_line_preview` | After the first right click and turning to the end point, the preview holds exactly the 5 expected positions, all valid. Screenshot `line_preview` |
| `client.mini_block_preview` | On that preview: a mini block preview (small ghost) in each of the 5 positions by default, none with `showMiniBlockPreview` off, none with `maxMiniBlockPreviews` 4 (below the 5 blocks). Screenshots `mini_preview_on`, `mini_preview_off` |
| `client.place_line` | The second click places those 5 stone (server world), nothing around them, creative inventory unchanged. Screenshot `line_placed` |
| `client.break_line` | Two left clicks break the line again (creative mass break) |
| `client.mirror_modifier` | "Add Mirror" in the modifier screen adds a mirror; a 3 block line places 6 blocks (line + mirror image). Screenshots `modifiers_screen`, `mirror_placed` |
| `client.disable_quick_replace_preview` | Disable mode, looking at a stone block with planks in hand: no outline of the mod without Quick Replace (vanilla places the block), with Quick Replace the preview of the replaced block and its outline are shown. Screenshots `disable_plain`, `disable_quick_replace_preview` |
| `client.place_line_survival` | Survival (power level 3 via `/powerlevel`): a 5 block line consumes exactly 5 planks |
| `client.undo_redo` | Undo removes the 5 blocks and gives the planks back (mined with the axe), redo restores them and charges them again |
| `client.randomizer_bag_screens` | For each of the 4 bags (randomizer, golden, diamond, omega): sneak + use (looking at the sky) opens its screen class; mouse clicks pick up the stone, drop one into bag slot 0 and put the rest back; Escape closes it (the server closes the menu too); the server's bag holds 1 stone and the player 63; reopening shows the stone in slot 0. Omega: the mouse wheel over slot 0 raises its weight 1 -> 2 and the Reset button sets it back to 1, both checked in the server's bag data. Screenshots `randomizer_bag`, `golden_randomizer_bag`, `diamond_randomizer_bag`, `omega_randomizer_bag`, `omega_randomizer_bag_weights`. Every bag title fits its texture (`BagTitle`/`TitleFit`: scaled, at most to 0.6, then cut with "..."); a bag renamed in an anvil to a 59 character name shows that name, cut, and the full name as tooltip on hover. Screenshot `renamed_bag_title` |
| `client.player_settings_gui` | The radial menu's player settings button (above Modifier Settings) opens `PlayerSettingsGui`; a click flips `onlyShowBlockPreviewsWhenBuilding`, a drag sets the Appear Animation slider 5 -> 20 ticks, Done closes it; the loader's client config holds both values in memory and in its file (`config/effortlessbuildingremastered-client.json` on Fabric, `.toml` on NeoForge/Forge). The "Open Player Settings" key (unbound by default, bound to F7 for the test) reopens it showing the saved value, Reset to Defaults and the key again restore and save the defaults. Screenshots `radial_player_settings`, `player_settings` |
| `client.modifier_entry_widgets` | The mod's checkbox and number widgets where a player uses them: in the modifier screen "Add Array" adds an array, a click on the entry's enable checkbox switches it off, the mouse wheel on its Count input raises 5 -> 6, the close button closes the screen, and the server stores the array with these values (`ModifierSettingsPacket`, player data `effortlessbuildingremastered:buildModifiers`). Screenshot `modifier_widgets` |
| `client.radial_option_icons` | Every icon the radial menu draws (15 build modes, 33 actions and options) has pixels in `textures/gui/icons.png` (read from the resource manager, cell position from `AllIcons`); Terrain Mound selected in the radial menu shows its Natural Variation and Terrain Shape option buttons (all 7 hovered, the active ones highlighted), the active shape is clicked again and the previous build mode restored. With the menu open every build mode is switched to and all side buttons (actions and that mode's options, as the menu drew them: `RadialMenu#sideButtons()`) must lie fully inside the window, clear of the ring and without overlapping each other. Screenshots `radial_terrain_options`, `radial_terrain_mountain` |
| `sb.hud_count_synced` | The client caches (`ClientBuildingUpgradeState`, `ClientBackpackItemCache` via `BuildingUpgradeStatePacket` / `BackpackItemCountPacket`) show tier 1 / 32 blocks and the backpack's 64 stone |
| `sb.upgrade_supplies_blocks` | Holding 1 stone with a tier 1 Building Upgrade backpack: a 5 block line is placed from the backpack (64 -> 59), the held stone stays, the HUD count follows |
| `sb.tier_cap` | A 6x6 floor (36) in survival: the preview shows 32 valid / 4 invalid and exactly 32 are placed, all from the backpack (tier 1 cap = 32) |
| `sb.disabled_upgrade_ignored` | Upgrade disabled, holding 3 stone: only 3 of a 5 block line are placed, the backpack is untouched |
| `sb.tool_swapper_tools` | Survival mass break of 5 stone with a stick in hand uses the diamond pickaxe from a Tool Swapper backpack (damage 5 x the balanced `durabilityMultiplier`, balanced breaking being on by default; cobblestone in the inventory); the client first learns the tool through `BackpackToolsPacket` |
| `sb.worn_backpack_chest` | The backpack worn in the chest armor slot supplies a line |
| `sb.worn_backpack` | The backpack worn in an accessory slot supplies a line: Curios `back` (Forge), Trinkets `chest/back` (Fabric server run). Skipped with the reason if no accessory mod is in the runtime: the Fabric client run has none, see "Adopting" item 5 |
| `sb.upgrade_settings_tab` | Using a backpack with an enabled tier 1 Building Upgrade (looking at the sky) opens the SB backpack screen; a click on the upgrade's tab icon opens `BuildingUpgradeSettingsTab`, a click on its toggle disables the upgrade on the server (stored on the upgrade), and after Escape the client's `ClientBuildingUpgradeState` follows. Screenshot `sb_upgrade_settings_tab` |
| `client.no_mod_errors` | No ERROR line from the mod's loggers and no WARN/ERROR carrying an exception thrown from the mod's code during the whole run |

### Server (`runSmokeServer`, both loaders)

Game tests with a fake survival player (Fabric API `FakePlayer`, Forge `FakePlayerFactory`). The block sets are
written with the packets' `write` methods and read back with their `FriendlyByteBuf` constructors, exactly what
arrives from a client, and handed to the packets' server handlers.

| Check | Asserts |
|---|---|
| `server.place_line_survival` | 5 planks placed and consumed |
| `server.undo_redo` | Undo/redo packets restore the inventory counts |
| `server.merge_undo_refund` | Survival merges (+1 snow layer, +1 candle) cost one item each; undo puts both blocks back without mining and gives the items back, redo charges them again |
| `server.refused_place_not_charged` | The loader's block place event refuses 2 of a 5 block line (as a protection mod would): only the 3 placed planks are charged and undo gives back exactly those. Skipped on Fabric (no place event; `ChargeGameTest` covers refused placements) |
| `server.balanced_breaking` | Balanced breaking switched on in the server config: a 3 stone break costs the iron pickaxe 3 x the durability multiplier and starts a cooldown in the persistent data, a second break during it is refused (`cooldownBaseSeconds` 60 for the scenario); the cooldown comes back after a save/load into a new player object and after `restoreFrom` (respawn, the loader's clone event) |
| `server.legacy_ids` | Old mod id (Sophisticated Building up to 6.0.0): item stacks saved as `sophisticatedbuilding:<item>` (randomizer bag, omega bag, reach upgrade 3, compressed dirt, building upgrade 1) decode to the renamed items; a player saved with every key of the new id renamed to the old one (power level: NeoForge attachment, Forge capability, Fabric player tag; persistent data keys) gets power level 2 back on load and its balance cooldown under the new key after the login migration (`LegacyIds.renameKeys`) |
| `server.request_limits` | A survival player's build requests are checked against the power level limits (ServerBlockPlacer#validateRequest): a line starting 60 blocks away and a 20 block extent (survival: 8 per axis) are refused, nothing placed or charged; a normal 5 block line afterwards is placed |
| `sb.upgrade_supplies_blocks`, `sb.disabled_upgrade_ignored`, `sb.tier_cap`, `sb.tool_swapper_tools`, `sb.worn_backpack_chest`, `sb.worn_backpack` | As on the client, server side |
| `server.no_mod_errors` | As on the client |

Game tests of other mods in the runtime are not checks: they are only logged when they pass; if one fails, the run
fails with a `server.foreign_game_test` check (on 1.20.1 no other mod in the dev runtime registers one).

## Layout

```
gradle/smoketest.gradle                shared by every loader build: output dir, result verification, task timeout
common/src/smoketest/java              loader-neutral harness (vanilla + mod API only)
  sophisticated/building/smoketest/
    SmokeTest, SmokeReport, SmokeWatchdog, ModErrorLogCapture     switches, JSON result, watchdog, log capture
    client/SmokeClient, ClientDriver, ClientScenarios, GuiScenarios, RadialMenuDriver, ClientWindow, SmokeClientPlatform
    server/SmokeServer, ServerScenarios, SmokeServerPlatform
    backpack/SmokeBackpacks, SmokeBackpackScreens, SmokeAccessorySlots   service interfaces for the SB fixture
common/src/smoketest/resources         data/effortlessbuildingremastered/structures/smoketest_empty.nbt (empty game test template)
common/src/smoketestBackpacks          SB fixture (SophisticatedBackpacksFixture; SophisticatedBackpacksScreens, client only;
                                       net.p3pp3rf1y API), only for loaders with SB
<loader>/src/smoketest                 loader glue: mod metadata, entry points, fake players, accessory slots
```

The harness is enabled only by the system properties the smoke tasks set (`effortlessbuildingremastered.smoketest.out`,
`effortlessbuildingremastered.smoketest.mode`); its classes do nothing in any other run.

How it drives the client: `SmokeClient.init()` starts a harness thread; `ClientDriver` submits every action to the
client thread (`Minecraft#submit`) or the integrated server thread and waits for it, and counts client ticks through
`SmokeClient.onClientTickEnd()`, so scenarios read as linear scripts. Key presses use `KeyMapping.set/click` like
`MouseHandler`; aiming sets the player's rotation. The radial menu is steered by writing its accumulated mouse offset
(it tracks the mouse as a delta from the screen centre), the hit-testing, highlighting and selection are the menu's
own. In every other screen (`GuiScenarios`) the harness moves the pointer by writing `MouseHandler`'s `xpos`/`ypos`
(what the detached cursor callback would do) and clicks, turns the wheel and presses keys by calling `MouseHandler`'s
`onPress`/`onScroll` and `KeyboardHandler#keyPress` with the window handle, the code GLFW's callbacks call, so the
screens receive `mouseClicked`/`mouseReleased`/`mouseScrolled`/`keyPressed` (loader screen events included) at real
GUI coordinates, and hover state and tooltips come from their own render pass.

Loader glue per build:

| | Fabric | Forge |
|---|---|---|
| Harness mod | `fabric.mod.json`, entrypoints `main`/`client`/`fabric-gametest` | `META-INF/mods.toml` + `pack.mcmeta`, `@Mod` |
| Source set wiring | Loom runs `smokeClient`/`smokeServer` (`source sourceSets.smoketest`) | MDG Legacy runs `smokeClient`/`smokeServer` (`loadedMods` main + harness); SB and Curios through remapping configurations (`modLocalRuntime`, `modSmoketestLocalRuntime`) |
| Client tick hook | `ClientTickEvents.END_CLIENT_TICK` | `TickEvent.ClientTickEvent`, phase `END` |
| Game tests | `FabricGameTest`, `EMPTY_STRUCTURE` | `@GameTestHolder`, template `smoketest_empty` |
| Fake player | Fabric API `FakePlayer` | `FakePlayerFactory` |
| Held key in screens | nothing | `ForgeSmokeClientPlatform` (key conflict context) |
| Accessory slot | Trinkets 3.7.2 + Cardinal Components 5.2.2 (smoke server run only) | Curios 5.14.1 (smoke runtime only) |

## Adopting the harness in another Minecraft version (port)

1. Copy `gradle/smoketest.gradle`, `common/src/smoketest`, `common/src/smoketestBackpacks` (if that version has SB)
   and `<loader>/src/smoketest` from this branch (the closest older one), and the `smoketest` source set, run and
   `check` wiring from each `<loader>/build.gradle` (search for "smoke").
2. Compile (`gradlew smoketestClasses`). What was adapted from 1.21.1 via 1.20.4 to 1.20.1, and what older versions
   may need:
   - Java 17: no `List#getFirst/getLast` (`get(0)`, `get(size() - 1)`).
   - Packets: no `StreamCodec`; `ServerScenarios#roundTrip` writes with the payload's `write(FriendlyByteBuf)` and
     reads with its `FriendlyByteBuf` constructor. 1.20.1 has no `CustomPacketPayload`: the payloads are the mod's
     `ModPayload`.
   - `VanillaFakePlayers` (a vanilla server player for loaders without a fake player API) is gone: it needs
     `CommonListenerCookie` (1.20.2+), and both 1.20.1 loaders have a fake player API.
   - World creation: `WorldOpenFlows#createFreshLevel(name, settings, options, dimensions)` has no screen argument
     in 1.20.1.
   - `ModErrorLogCapture`'s appender uses the `AbstractAppender(name, filter, layout, ignoreExceptions)` constructor:
     the Forge 1.20.1 dev compile classpath has a log4j-core without `Property.EMPTY_ARRAY` and the properties
     constructor.
   - Game test template folder `data/<ns>/structures/` (plural before 1.21) and the NBT `DataVersion` of
     `smoketest_empty.nbt` (3465 = 1.20.1; 3700 on 1.20.4, 3955 on 1.21.1).
   - Forge 1.20.1 / MDG Legacy: `META-INF/mods.toml` with `mandatory=` dependencies, a `pack.mcmeta` (pack format
     15), `TickEvent.ClientTickEvent` with a phase, the no-argument `@Mod` constructor; mod dependencies are SRG-named
     and go through MDG Legacy's remapping configurations; Curios 5 returns a capability `LazyOptional` from
     `getCuriosInventory` (`resolve()` to an `Optional`).
   - SB fixture: the wrapper lookup differs per loader (`BackpackWrapperLookup.get(stack)` on the Fabric port, the
     `CapabilityBackpackWrapper` capability on Forge; both `LazyOptional`s), so the fixture resolves it by
     reflection; `new ResourceLocation(ns, path)`; the Fabric port's inventory only takes items through the Fabric
     Transfer API, so the fixture puts the contents into empty slots with `setStackInSlot` (both loaders have it)
     instead of `insertItem`.
   - Trinkets for 1.20.1 is 3.7.2 with Cardinal Components 5.2.2, group `dev.onyxstudios.cardinal-components-api`
     (renamed `org.ladysnake.cardinal-components-api` in 6.x); both from the same Mavens as on 1.21.1.
   - Unchanged and working as on 1.20.4: `LevelSettings`, `WorldDataConfiguration`, `WorldPresets.FLAT`,
     `GlobalTestReporter`/`TestReporter`, `Screenshot.takeScreenshot`, `KeyMapping.set/click`, `Minecraft#submit`, the
     `RadialMenu` / `ModifiersScreen` field names, Fabric `FakePlayer`, Forge `FakePlayerFactory`,
     `GameTestHolder`/`PrefixGameTestTemplate`.
3. Run `runSmokeServer` first (headless), then `runSmokeClient`.
4. Fabric: when a mod dependency (here Trinkets) is added to a build whose Loom remap cache already holds the
   Sophisticated Backpacks jar, that cached jar keeps its calls into the new dependency in intermediary names
   (`TrinketInventory.method_5439`), which fails with `NoSuchMethodError` in the dev runs (the mod logs "Could not link
   SophisticatedBackpacks' PlayerInventoryProvider.runOnBackpacks", `sb.worn_backpack` fails). Delete
   `fabric/.gradle/loom-cache/remapped_mods` (or run once with `--refresh-dependencies`); a fresh clone is not affected.
5. Fabric 1.20.1: Trinkets 3.7.2 was built with Loom 0.11, and its client mixin `ClickableWidgetMixin` shadows
   `AbstractWidget`'s field by its Yarn name (`hovered`), which the Mojang-mapped dev client cannot resolve: the client
   crashes at startup (players run the intermediary jar and are not affected; Trinkets 3.8.1 for 1.20.4 is built with
   Loom 1.4 and has the intermediary name). `fabric/build.gradle` therefore leaves Trinkets and Cardinal Components out
   of the `runSmokeClient` classpath; the client reports `sb.worn_backpack` as skipped, `runSmokeServer` (no client
   mixins) runs it with Trinkets.

### Porting the H5 checks (GUI screens)

`client.randomizer_bag_screens`, `client.player_settings_gui`, `client.modifier_entry_widgets` and
`sb.upgrade_settings_tab` live in `client/GuiScenarios` (plus the input helpers `pointAt`/`clickAt`/`scrollAt`/`pressKey`
in `ClientDriver`, `SmokeBackpacks#isBuildingUpgradeEnabled`, and the client-only service `SmokeBackpackScreens` with
its SB implementation `SophisticatedBackpacksScreens` + `META-INF/services` entry in `common/src/smoketestBackpacks`).
The version-dependent calls are listed in the 1.21.1 branch's `TESTING.md` ("Porting the H5 checks"). From 1.21.1 to
1.20.1 only `List#getLast` changed (Java 17: `get(size() - 1)`) and the fixture keeps its reflective wrapper lookup;
everything else is unchanged and works on both loaders: `MouseHandler` `xpos`/`ypos`/`onPress`/`onScroll` (Mojang
names in both dev runtimes, MDG Legacy included), `KeyboardHandler#keyPress`, `AbstractWidget#getX/getY`,
`isHovered()`, the mod's screen and widget fields, and the Sophisticated Core GUI classes (`StorageScreenBase`,
`SettingsTabControl`, `ButtonBase`, `ToggleButton`, `WidgetBase`) on Forge 1.20.1 and the Fabric port.

Since R2 (player settings editor, bag title fit) the two checks also use:

- `client.player_settings_gui`: `RadialMenuDriver#hoverButton` (the button positions
  the menu drew, `RadialMenu#sideButtons()`), `ClientDriver#dragTo` (press and release through `MouseHandler`,
  the move itself through `Screen#mouseMoved`/`mouseDragged`, because `MouseHandler#handleAccumulatedMovement` only
  forwards moves for the focused window and the harness window never has focus), `PlayerSettingsGui#settingEntries()`
  with `SettingEntry#key/widget()` and `NumberEntry#values` (`SliderValues`), the fields `doneButton`/`resetButton`,
  `AbstractSliderButton` track geometry (`x + 4 .. x + width - 4`), `KeyMapping#setKey` + `KeyMapping.resetMapping()` to
  bind the unbound key for the test, `ClientConfig` values, and the client config file in `<game dir>/config`:
  `effortlessbuildingremastered-client.json` (Fabric, section `Visuals`) or `effortlessbuildingremastered-client.toml` (NeoForge/Forge).
- `client.randomizer_bag_screens`: `BagTitle.fit`/`availableWidth`/`isHovered` and `TitleFit#drawnWidth` (the screens'
  own layout), `AbstractContainerScreen#imageWidth` (reflection), `Screen#getTitle`, and the anvil name of an item:
  `ItemStack#setHoverName` (1.20.5+: `ItemStack#set(DataComponents.CUSTOM_NAME, ...)`).

## Findings of the first runs (1.20.1)

- Forge: the recipes that need Sophisticated Backpacks carried only Fabric and NeoForge 20.4 load conditions; Forge
  1.20.1 reads `conditions` with `forge:mod_loaded`. Added, so a Forge server without SB loads the recipes without
  errors (checked with a dev server without SB).
- Forge: Forge 1.20.1's game test server built a normal-terrain world, see `runSmokeServer` above.
- Fabric: the held-slot resend of 1.21.1 (`FabricCommonEvents`, a player holding exactly the blocks a build needs lost
  the held block client side) is ported; `sb.upgrade_supplies_blocks`, `sb.tier_cap` and `sb.worn_backpack_chest`
  pass with it.
- Forge sends every payload encoded (a `SimpleChannel` message is written to a buffer when it is sent, also in
  singleplayer), so the unencoded in-memory payload problem of NeoForge 1.20.4 does not exist here.
- The Fabric SB port rescans Trinkets slots for backpacks only every 100 ticks: a backpack put into a Trinkets slot
  supplies blocks after up to 5 s (the scenarios wait for it).
- The same Forge harness also passes `runSmokeServer` on NeoForge 1.20.1-47.1.106 (9/9, all `sb.*`), with
  `legacyForge { enable { neoForgeVersion = "1.20.1-47.1.106" } }` in place of the Forge version.
- The Forge release jar on NeoForge 1.20.1 (client and server): a scratch build outside the branch
  (`local/h5d2-neoforge-1.20.1`, git-ignored) compiled this harness against the release jar
  (`forge/release/effortlessbuildingremastered-forge-1.20.1-4.3.0.jar`, SHA-256 as in `SHA256SUMS`, remapped from SRG to
  Mojang names by ModDevGradle Legacy's `obfuscation.createRemappingConfiguration`, loaded from that jar, not from the
  sources) and ran it on `neoForgeVersion = "1.20.1-47.1.106"` with Sophisticated Core 1.20.1-1.5.1.2335, Backpacks
  1.20.1-3.26.3.2157 (the Forge builds) and Curios 5.14.1+1.20.1. `runSmokeServer` 9/9 (6 `sb.*`), `runSmokeClient`
  21/21 (8 `sb.*`, incl. `sb.upgrade_settings_tab` and `sb.worn_backpack` in the Curios `back` slot), no error or
  exception from the mod (`client.no_mod_errors`). The screenshots show the ghost-block line preview with its outline
  and the "5 blocks (5x1x1)" hint, the placed line, the radial menu and the backpack's Building Upgrade tab switched
  to "Disabled". No fix was needed.
- GUI checks (H5): every screen works on both loader builds at the first run (client 21/21 on Forge, 21/21 on Fabric
  with `sb.worn_backpack` skipped as before); the 1.20.1 GUI code of this branch (`GuiGraphics` screens, the Omega
  weights badge and tooltip, the Building Upgrade settings tab on Forge SB and the Fabric SB port) needed no fix.
  Server runs unchanged (9/9 on both). Cosmetic, original code: the leather, golden and diamond bag titles are wider
  than their GUI texture and run past its right edge; `PlayerSettingsGui` is a render-only stub.
- R2 (ported from mc/1.21.1 fb10ef2..766d18f): player settings editor (radial button + unbound key), config set/save
  on both loaders (Forge 47 `ForgeConfigSpec.ConfigValue#set`/`getDefault` and `ForgeConfigSpec#save()` exist), bag
  title fit and bag name, the six unused widget classes deleted, Terrain Mound option icons (1.21.1's `icons.png`, same
  atlas layout), radial side button layout, the dead mini preview method deleted, and the gameplay fixes (merge-undo
  refund, failed placements not charged, full item count charged, stuck undo stack, Disable + Quick Replace preview).
  Harness: the smoke client never touches the OS cursor or the focus (`ClientWindow#keepOffTheCursor`,
  `SmokeWindowMixin` on both loaders; Forge 47.1 has FML's early window, so its smoke client task writes
  `earlyWindowControl = false` and the mixin targets `ImmediateWindowHandler.setupMinecraftWindow`, registered with
  `--mixin.config` in the MDG Legacy run). Version differences to 1.21.1: `PlayerSettingsGui`'s list uses the 1.20.1
  list API (`ContainerObjectSelectionList(minecraft, width, height, y0, y1, itemHeight)`, `render` instead of
  `renderWidget`, `x0/y0/x1/y1`) and draws the translucent background of the modifier settings list instead of the
  dirt (`setRenderBackground(false)`, `setRenderTopAndBottom(false)`), the screen calls `renderBackground` itself (1.20.1
  screens draw none); `ChargeGameTest` uses `Blocks.GRASS`/`Items.GRASS` (`SHORT_GRASS` from 1.20.3); the harness
  round-trips packets through their `FriendlyByteBuf` constructors and names the bag with `ItemStack#setHoverName`;
  the harness mixin configs use `JAVA_17`. Candles and pink petals exist on 1.20.1, so `MergeUndoGameTest` runs all
  three tests. Verified: `gradlew build` Fabric 104 tests, Forge 90; Fabric `runGametest` "All 24 required tests
  passed"; `runSmokeServer` Fabric 11 (1 skip: `server.refused_place_not_charged`, no place event), Forge 11/11.
  `runSmokeClient` pending (no game clients until the lead allows them).

- R3 (5.1.0, ported from mc/1.21.1 d8ab383..48261e8): server checks of build requests (`BuildLimits`,
  `ServerBlockPlacer#validateRequest`, new smoke check `server.request_limits`), common config sync
  (`CommonConfigSyncPacket`), array and modifier caps, offhand bag filter, material cost count, previous build mode
  (`BuildModeHistory`), translation keys (`LangKeysTest`), Fabric per-player data in the player save
  (`PlayerDataMixin`), Fabric break events + optional Common Protection API 1.0.0. Differences to 1.21.1: the start
  reach uses the vanilla interaction range (4.5 survival, 5 creative; `Player#blockInteractionRange` is 1.20.5+);
  `CommonConfigSyncPacket` is a `ModPayload` with a `FriendlyByteBuf` constructor and `write` (`writeVarIntArray`);
  `PowerLevel#serializeNBT()` without registries; item tooltips keep the 1.20.1 `appendHoverText(ItemStack, Level,
  ...)` signature; the Fabric mixin config uses `JAVA_17`; `PlayerDataGameTest` creates players without
  `ClientInformation` (1.20.2+); the smoke players are moved with the 5-arg `moveTo` (Forge's FakePlayer turns the
  1-arg one into a connection teleport that its packet-dropping connection never completes); the Forge smoke test
  uses the template name `smoketest_empty`; `new ResourceLocation` and `get(0)` in the tests. Verified: `gradlew build`
  Fabric 117 tests, Forge 103; Fabric `runGametest` "All 38 required tests passed"; `runSmokeServer` Fabric 12 (1
  skip), Forge 12/12, and with `-PsmokeNoSb=true` Fabric 12 (7 skips), Forge 12 (6 skips);
  `scripts/check-fabric-no-sb-bytecode.ps1 -Mc 1.20.1` on main: 350 classes, 0 differ.

- R4 (5.1.0, ported from mc/1.21.1 942d396, 32210c9, ab565a5): the power level is sent again after a respawn, and the
  optional balanced survival breaking (`BalanceCooldown`, `BalanceRules`, `BalancedBreaking`, `BalanceStatePacket`,
  `ClientBalanceState`, server config section `BalancedBreaking`, client config `Gameplay.balancedBreaking`, HUD line,
  settings toggle, Forge `onClone` -> `CommonEvents.onPlayerCloned`; Fabric needs nothing, its player data is copied by
  `FabricPlayerData.copy`). New tests: `BalanceCooldownTest`, `BalanceRulesTest`, `ToolSelectorTest` additions, Fabric
  `BalancedBreakingGameTest` (9 tests), smoke check `server.balanced_breaking`. Differences to 1.21.1:
  `BalanceStatePacket` is written in this branch's packet style (`ModPayload`, `FriendlyByteBuf` constructor and `write`,
  no `CODEC`), `ItemStack#hurtAndBreak(int, T, Consumer<T>)` with `broadcastBreakEvent`, and the game test builds its
  `ServerPlayer` objects without `ClientInformation` (1.20.2+). Verified: `gradlew build` Fabric 150 tests, Forge 136;
  Fabric `runGametest` "All 47 required tests passed"; `runSmokeServer` Fabric 13 (1 skip), Forge 13/13, each with
  `server.balanced_breaking` passed.

## Standalone run without Sophisticated Backpacks

`gradlew runSmokeServer -PsmokeNoSb=true --no-daemon` (loader folders with the Sophisticated Backpacks integration)
proves the mod works without Sophisticated Backpacks and Sophisticated Core: `gradle/smoketest.gradle` drops every
dependency of the `localRuntime`, `modLocalRuntime`, `smoketestLocalRuntime`, `modSmoketestLocalRuntime` and
`modSmoketestRuntimeOnly` configurations (Sophisticated Backpacks and Core, their Fabric port libraries, Curios,
Trinkets), leaves the backpack fixture (every file under a `smoketestBackpacks` folder) out of the smoke source set
and passes `-Deffortlessbuildingremastered.smoketest.noSb=true` to the run.
The `sb.*` scenarios report "skipped" (and fail instead if the backpack integration is active anyway).
`server.place_line_survival`, `server.undo_redo`, `server.merge_undo_refund`, `server.refused_place_not_charged`
(skipped on Fabric: no place event there) and `server.no_mod_errors` must pass. The main code still compiles against
Sophisticated Backpacks (compile-only), so only the runtime changes. On the hub,
`scripts/test-all-versions.ps1 -SmokeTasks runSmokeServerNoSb` runs it for every loader folder with the integration.
