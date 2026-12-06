# bagart: compressed revert + randomizer bag candidates (2026-12-06)

## Done
1. Compressed blocks reverted to the 7.0.0 art: `textures/item/compressed_{cobblestone,dirt,sand,cobbled_deepslate}.png`
   taken from 9cad9835^1 (commit a2b4ddee; `git diff 9cad9835^1 -- <4 files>` is empty). Preview: `preview-compressed.png`
   (old vs new at 8x, and 4x/2x/1x in slots next to the vanilla block textures). Script: `preview_compressed.py`.
2. Bag candidates, NOT applied (the 4 `*randomizerbag.png` in the mod are untouched, still the 6.0.0 art):
   `preview-bags.png` = current row + 4 candidate rows, 8x plus 2x/1x slot grids (vanilla light slots and the mod's dark
   bag-screen slots) next to bundle, leather, gold ingot, diamond, ender pearl, pickaxe.
   - 1 POUCH (`candidates/1-pouch/`): leather drawstring pouch, tier cord + tassel, tier medallion; omega purple + sparkles.
   - 2 SATCHEL (`candidates/2-satchel/`): shoulder bag, pointed flap fully in the tier colour, white clasp. Strongest tier read.
   - 3 SACK (`candidates/3-sack/`): whole sack in tier-coloured cloth, blocks peeking out, white die (randomizer hint).
   - 4 MODERN v1: the reverted 305c2baf set, shown from `src/bag_305/` for comparison.
   Generator: `make_bags.py` (writes only to `candidates/`), sheet: `preview_bags.py`. Run with `py`.
3. Critique passes on the preview: pass 1: pouch tiers too weak at 1x (cord widened to 2 rows, medallion with dark rim),
   satchel read as a chest (rounded bottom, wider strap), die read as a face (5x5 die); pass 2: satchel flap notches read as
   eyes (pointed envelope flap), 3-pip die read as a slash (4 pips), pouch tassel cleaned up.

## Applying a set (for the lead, once the user picks)
Copy `candidates/<set>/*.png` (or `src/bag_305/*.png` for set 4) over `common/.../textures/item/`; file names already match.

## Open points
- `.knowledge/sessions/2026-12-06_2100_worker-art/make_art.py` `items()` still writes the Modern compressed textures;
  running it again would undo this revert (not my folder, left as is).
- Set 3's die can read as a small window at 1x; set 1's leather and gold tiers are the closest pair of all sets.
- Sets 1-3 use the pure ink outline (#0B0E14) like the shaded icons; set 4 uses a dark-leather outline.
- Not checked in game (previews only, as briefed). No background tasks started.

# Task 2: bag set 4 applied + Building Upgrade settings tab removed (2026-12-06)

## Done
- Bag set 4 (Modern v1) applied: the 4 `textures/item/*randomizerbag.png` taken from 305c2baf, commit 7412bc4a
  (`git diff 305c2baf HEAD -- <4 files>` is empty). Not checked in game.
- Settings tab removed, commit 22080dc6 (fabric + neoforge; the forge modules on this branch have no SB integration):
  - deleted `client/gui/BuildingUpgradeSettingsTab.java`, `integration/SophisticatedBackpacksClientIntegration.java` and
    `gui/BuildingUpgradeContainer.java` in both loaders;
  - removed `IBackpackIntegration#registerUpgradeTab` and `#registerUpgradeContainers`, their implementations, the callers
    (`SophisticatedBuilding.registerBackpacksUpgradeContainers`, FabricBootstrap CLIENT_STARTED/SERVER_STARTED hooks,
    `FabricClientEvents.registerOptionalIntegrations`, NeoForge `setup` / `onClientSetup` listeners);
  - lang keys `gui.building_upgrade.tab/info` and `gui.upgrade.enabled/disabled` (only the tab used them);
  - smoke test: `sb.upgrade_settings_tab` replaced by `sb.backpack_upgrade_switch` (GuiScenarios, ClientScenarios,
    SmokeBackpackScreens, SophisticatedBackpacksScreens, TESTING.md).
- Why the upgrade container went too: Sophisticated Core builds one settings tab per registered upgrade container
  (`UpgradeSettingsTabControl` -> `UpgradeGuiManager.getTab`, no null check, checked with javap on core 1.5.1.2341), so a
  container without a tab factory would crash the backpack screen. Without a container SB shows no tab, like its own
  tab-less upgrades. The on/off switch next to the upgrade slot goes through the menu (`setUpgradeEnabled`), not the container.

## Evidence
- `cd neoforge; ./gradlew build -q` -> exit 0. `cd fabric; ./gradlew build -q` -> exit 0.
- `cd fabric; ./gradlew runSmokeClient -q` -> "Smoke test finished: PASSED (32 checks, 0 failed)", incl.
  "PASS sb.backpack_upgrade_switch: Using the backpack opened BackpackScreen with no upgrade settings tab, the backpack's
  upgrade switch disabled the upgrade on the server ... and the client's upgrade state followed" and the other sb.* checks.

## Open points
- The new smoke check calls the menu's `setUpgradeEnabled(0, false)` (what SB's switch calls) instead of clicking the switch
  widget; it also asserts 0 upgrade containers rather than inspecting the screenshot (`sb_backpack_upgrade_switch.png` not viewed).
- NeoForge: build only, no smoke client run (not asked). Unverified there at runtime.
- `BuildingUpgradeWrapper#hideSettingsTab()` still returns false; unused by core 1.5.1 on NeoForge, left untouched.
- changelog/PATCH_NOTES_4.1.0.md still mentions the tab (history, left). No changelog entry added for the removal.
- Not synced with a base branch before this task (no branch named, no sync tool). Both background builds finished; none running.
