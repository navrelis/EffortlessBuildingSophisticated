# Effortless Building Remastered Update – 6.0.0 - Minecraft 26.1.2 (Fabric, Forge, NeoForge, NeoForge 26.1)

## Renamed: Sophisticated Building is now Effortless Building Remastered

The mod is renamed to **Effortless Building Remastered** and its mod id changes from `sophisticatedbuilding` to
`effortlessbuildingremastered`. Every registry name keeps its path; only the namespace changes
(`sophisticatedbuilding:reach_upgrade1` becomes `effortlessbuildingremastered:reach_upgrade1`). Gameplay is unchanged.

* **Name:** the mod list, the keybind category and the texts show "Effortless Building Remastered".
* **Jars:** `effortlessbuildingremastered-<loader>-<minecraft>-6.0.0.jar` (was `sophisticatedbuilding-...`).
* **Config files:** `effortlessbuildingremastered-client`, `-common` and `-server` (`.json` on Fabric, `.toml` on
  NeoForge and Forge).

## Migration of old saves

Worlds of 5.2.0 and older load with their content. The mapping is the one namespace swap above (`LegacyIds`):

* **Items and other registry entries looked up by name** (items in the world, in containers, in the player inventory
  and in backpacks): NeoForge registry aliases; Forge missing mappings plus aliases; Fabric a mixin on
  `MappedRegistry`.
* **Player data:** at login every persistent data key `sophisticatedbuilding:<name>` (for example the balanced breaking
  cooldown `balanceCooldown`) is renamed to `effortlessbuildingremastered:<name>`; if the new key already exists it
  wins. The power level (which sets the reach) is migrated on every loader.
* **Config files:** before a config file is loaded, the old `sophisticatedbuilding-<type>` file is copied to the new
  name if it exists and the new one does not, so this happens once. On NeoForge and Forge this covers `config/`,
  `defaultconfigs/` and the world's `serverconfig/`. The old file is left in place.
* **Keybinds:** the keybind ids (`key.sophisticatedbuilding.*`) did not change, so your bindings are kept.

Modpacks, addons and datapacks that refer to the mod by id (recipes, tags, loot tables, quests, scripts, commands)
need `sophisticatedbuilding:` replaced by `effortlessbuildingremastered:`.

## New textures and logo

* New item textures: reach upgrades 1-3, Building Upgrades (tiers 1-4 and Omega), the four compressed blocks
  (dirt, cobblestone, sand, cobbled deepslate) and the four randomizer bags (normal, golden, diamond, Omega).
* New mod logo: `icon` in `fabric.mod.json`, `logoFile` in `mods.toml` / `neoforge.mods.toml`.

## Tests

New unit test `LegacyIdsTest` (every loader) for the id swap, the player data keys and the config copy, Fabric
GameTests `LegacyIdsGameTest` with a 5.2.0-format player file, and the smoke server check `server.legacy_ids`.
