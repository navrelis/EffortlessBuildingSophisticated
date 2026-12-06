# N3: install final art on mc/1.21.1 (branch art-1211)

- 16 item PNGs from main:docs/art-final/item copied over common/.../textures/item; all 16 target names already existed (no new files).
- Logo: common/src/main/resources/effortlessbuildingremastered_logo.png (icon_128); common resources are a srcDir of fabric, forge, forge-1.21, neoforge.
- fabric.mod.json "icon"; forge mods.toml template (also used by forge-1.21) and neoforge.mods.toml `logoFile`. Smoketest/gametest metadata untouched.
- Builds, jar checks, smoke client: in progress (see next section).

## N3 results
- Commits: f9d2e4d (textures + logo + metadata), this report.
- Builds: `gradlew build --no-daemon` exit 0 in fabric, neoforge, forge, forge-1.21.
- Jars (all 4 *-5.2.0.jar): 17 matching entries each (logo + 16 textures), the logo is referenced once in fabric.mod.json / mods.toml / neoforge.mods.toml, and reachupgrade2.png in the jar has the same md5 as the source (199012b1).
- Fabric runSmokeClient: exit 0, smoketest-result.json passed=true with 0 failed checks; 24 screenshots, 0 missing-texture magenta pixels in any.
- Looked at omega_randomizer_bag.png (new purple bag in hotbar) and sb_upgrade_settings_tab.png (new grass-block building upgrade): both render.
- Not shown in any screenshot: reach upgrades and compressed blocks (the jars contain them; how they look in game was not checked).
- Smoke run only on fabric. Mod-list logo not checked visually. No background tasks left running.
