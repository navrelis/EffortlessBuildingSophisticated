# Sophisticated Building 5.1.3

A small update for Minecraft 1.21.1 (and 1.21) on Fabric, NeoForge and Forge. The mod does less repeated work for the
block preview, the material list and the server's Building Upgrade check, and on Fabric it lets go of the old client
world after you leave it. What you see, what gets placed or broken and what the server sends stay the same as in
5.1.2. No speed-up was measured. Nothing to migrate: worlds and configs of 5.1.2 load unchanged.

## Changes

- **Block preview outline.** The preview is still worked out again every tick. The outline around the previewed
  blocks is now built again only when the previewed positions changed; while they stay the same, the finished outline
  is reused. The list of previewed positions is also copied fewer times per tick.
- **Material list on the HUD.** The list of needed items is now counted at most once per tick (and once per click),
  instead of on every frame.
- **Building Upgrade check (server, with Sophisticated Backpacks).** The check every 10 ticks now looks through the
  player's backpacks once instead of twice to get the upgrade's tier and block limit. It runs as often as before and
  sends the same values at the same time.
- **Fabric: old client world released after leaving.** After you leave a world or server, the mod no longer keeps a
  reference to the client's copy of that world until you join the next one; it lets go of it on the next client tick.

## Good to know

- Only the Minecraft 1.21.1 files (including the Forge file for 1.21) are updated. All other Minecraft versions stay
  on 5.1.2.
- No config entries were added or changed.
- Nothing network-related changed, so 5.1.2 and 5.1.3 files for Minecraft 1.21.1 can be mixed between client and
  server.

Full changelog: https://github.com/navrelis/EffortlessBuildingSophisticated/blob/main/CHANGELOG.md
