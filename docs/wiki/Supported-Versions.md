# Supported versions and compatibility

One jar per Minecraft version and loader; the file name says both: `effortlessbuildingexpanded-<loader>-<minecraft>-<version>.jar`, where the version is 7.1.0 for every jar of every Minecraft version and loader. Install it on the client **and** the server; since 5.1.0 they need the same version. Up to 5.2.0 the mod was called Sophisticated Building, with mod id `sophisticatedbuilding` and jars named `sophisticatedbuilding-<loader>-<minecraft>-<version>.jar`; remove the old jar when you install 7.1.0 (the 6.x jars are named `effortlessbuildingremastered-...`). Worlds, player data and configs of older versions are migrated automatically (see [Configuration](Configuration)).

| Minecraft | Fabric | NeoForge | Forge | Backpacks integration | Java |
|---|---|---|---|---|---|
| 26.4.1 | yes | yes | yes | NeoForge | 25 |
| 26.4 | yes | yes | yes | not yet | 25 |
| 26.3 | yes | yes | yes | NeoForge | 25 |
| 26.2 | yes | yes | yes | NeoForge | 25 |
| 26.1.2 | yes (jar for 26.1 - 26.1.2) | yes | yes (jar for 26.1 - 26.1.2) | NeoForge | 25 |
| 26.1, 26.1.1 | the 26.1.2 jar | own jar (NeoForge beta builds) | the 26.1.2 jar | NeoForge | 25 |
| 1.21.11, 1.21.10, 1.21.8, 1.21.5, 1.21.4 | yes | yes | yes | NeoForge | 21 |
| 1.21.1 | yes (jar for 1.21 - 1.21.1) | yes (jar for 1.21 - 1.21.1) | yes | Fabric, NeoForge | 21 |
| 1.21 | the 1.21.1 jar | the 1.21.1 jar | own jar | NeoForge | 21 |
| 1.20.4 | yes | yes | yes | Fabric, NeoForge | 17 |
| 1.20.1 | yes | the Forge jar | yes | Fabric, Forge, NeoForge | 17 |
| 1.19.4 | yes | - | yes | Fabric (beta port) | 17 |
| 1.19.2 | yes (jar for 1.19 - 1.19.2) | - | yes | Fabric, Forge | 17 |
| 1.19, 1.19.1 | the 1.19.2 jar | - | own jar for both | Forge | 17 |
| 1.18.2 | yes | - | yes | Forge | 17 |
| 1.18.1, 1.18 | one jar for both | - | one jar each | Forge | 17 |
| 1.17.1 | yes | - | yes | Forge | 16 |
| 1.16.5, 1.16.4 | one jar for both | - | one jar each | Forge | 8 |
| 1.16.3 | yes | - | yes | Forge | 8 |

**Fabric** needs Fabric API. Minimum loader versions are in each file's details; the jar refuses older Sophisticated Backpacks/Core builds at loading with a message naming the version.

### Version notes

- **NeoForge 26.1 / 26.1.1:** NeoForge only released beta builds; the `neoforge-26.1` jar needs 26.1.0.19-beta or newer. With Sophisticated Backpacks use **Backpacks 26.1-3.25.48 with Core 26.1-1.4.26**: Core 1.4.27 needs NeoForge 26.1.2 and crashes the beta builds when a backpack is opened, so the jar refuses it.
- **Minecraft 1.20.1 on NeoForge:** use the Forge jar (tested on NeoForge 1.20.1-47.1.106).
- **Forge 1.16.3 and 1.16.4 servers:** Forge 34 and 35 do not start on Java 8u321 or newer (with or without this mod); use an older Java 8 for the dedicated server. The Minecraft launcher's own Java 8 is fine.
- **Minecraft 1.16.3 (Forge):** the Sophisticated Backpacks build for 1.16.3 has no Tool Swapper and no upgrade slot checks (a backpack can hold more than one Building Upgrade; it counts once, with its highest enabled tier).
- **Minecraft 1.16.x - 1.18.x (Forge):** one Building Upgrade per backpack is enforced by the upgrade itself; on 1.18.x take the installed one out to change the tier.
- **Minecraft 1.19.4 (Fabric):** the Sophisticated Backpacks Fabric port only has beta builds for 1.19.4 (tested with Backpacks 3.19.5 build 105 and Core 0.5.109).
- **Minecraft 1.21 (Fabric):** the Fabric port has no 1.21 build; the integration works on 1.21.1.
- **Recipes on 1.16.x:** no deepslate or amethyst, so Compressed Cobbled Deepslate uses blackstone and the Diamond and Omega bags use prismarine crystals.
- **Key category:** since Minecraft 1.21.9 the key category id is `key.category.sophisticatedbuilding.main` (custom language packs need the new key; your bindings are kept).

### Other mods

- **Protection and claim mods:** on NeoForge and Forge every block the mod places or breaks fires the normal place and break events, so claims and protection mods can refuse them (refused blocks are not charged). On Fabric, breaks fire Fabric API's player block break events, so a claim mod listening to them can refuse a break; on Minecraft 1.18 and newer, placements and breaks also ask an installed mod that provides the Common Protection API, so a claim mod that registers a provider is asked for placements too. The Common Protection API needs Java 17, so on the 1.16.x (Java 8) and 1.17.1 (Java 16) Fabric jars only the break event applies; spawn protection, the world border and adventure-mode rules are always respected everywhere.
- **Storage blocks** (shulker boxes, Supplementaries sacks, ...) keep their contents and name when placed by a build.
- **Items that use right-click while you hold them** (for example a wrench) are not blocked: the mod only takes over placement while you hold a block item.
- The mod does not need Create, Flywheel or Ponder; the preview rendering is built in.

### Known issues

- **Forge:** loading a singleplayer world directly with `--quickPlaySingleplayer` can crash with "Can not retrieve LootModifierManager until resources have loaded once" - a Forge bug that also happens without this mod.
- **Fabric:** the unofficial Sophisticated Backpacks Fabric port logs a harmless `No data fixer registered for` error at start-up.

## Dependencies

- **Required:** Fabric API on Fabric. Nothing else on NeoForge or Forge.
- **Optional:** [Sophisticated Backpacks](https://www.curseforge.com/minecraft/mc-mods/sophisticated-backpacks) (with Sophisticated Core) for the Building Upgrade and Tool Swapper features; on Fabric the unofficial Fabric port. Curios, Trinkets or Accessories for worn backpacks, as supported by Sophisticated Backpacks.
