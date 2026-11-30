# Sophisticated Building Update – 5.1.3 - Minecraft 1.21.1

Less repeated work for the block preview, the material list and the server's Building Upgrade check. What you see,
what gets placed or broken and what the server sends are the same as in 5.1.2. Nothing to migrate: worlds and configs
of 5.1.2 load unchanged. Nothing network-related changed. No speed-up was measured.

## Artifacts

* `sophisticatedbuilding-fabric-1.21.1-5.1.3.jar` — Fabric, Minecraft 1.21 and 1.21.1
* `sophisticatedbuilding-neoforge-1.21.1-5.1.3.jar` — NeoForge, Minecraft 1.21 and 1.21.1
* `sophisticatedbuilding-forge-1.21.1-5.1.3.jar` — Forge, Minecraft 1.21.1
* `sophisticatedbuilding-forge-1.21-5.1.3.jar` — Forge, Minecraft 1.21 (Forge 51 cannot load the 1.21.1 Forge jar)

## Changes

* **Block preview outline.** The preview is still worked out again every tick. The outline around the previewed
  blocks is now built again only when the previewed positions changed; while they stay the same, the finished outline
  is reused. The list of previewed positions is also copied fewer times per tick.
* **Material list on the HUD.** The list of needed items is now counted at most once per tick (and once per click),
  instead of on every frame.
* **Building Upgrade check (server, with Sophisticated Backpacks).** The check every 10 ticks now looks through the
  player's backpacks once instead of twice to get the upgrade's tier and block limit. It runs as often as before
  and sends the same values at the same time.
* **Fabric: old client world released after leaving.** After you leave a world or server, the mod no longer keeps
  a reference to the client's copy of that world until you join the next one; it lets go of it on the next client
  tick.

## Requirements

Unchanged from 5.0.2 (see `PATCH_NOTES_5.0.2.md`).
