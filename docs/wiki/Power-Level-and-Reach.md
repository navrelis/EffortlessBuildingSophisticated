# Power level and reach

In Survival your building power depends on your **power level** (0 to 3); Creative has its own, higher limits. Each level raises four limits (defaults of the Balanced preset, configurable in the common config; see [Configuration](Configuration) for the other presets):

| Limit | Level 0 | Level 1 | Level 2 | Level 3 | Creative |
|---|---|---|---|---|---|
| Placement reach (blocks) | 8 | 16 | 32 | 48 | 200 |
| Max blocks per axis | 16 | 32 | 48 | 64 | 100000 |
| Max blocks placed at once | 256 | 512 | 1024 | 2048 | 100000 |
| Max (radial) mirror radius | 32 | 64 | 96 | 128 | 200 |

- **Placement reach:** how far away the first click can be. At level 0 with the Hardcore preset you build within vanilla reach. The second and third click can be 6 blocks further than your placement reach.
- **Max blocks per axis:** the longest side a shape can have.
- **Max blocks placed at once:** the size of one build (copies from modifiers included); a larger preview is cut off.
- **Max mirror radius:** how far Mirror and Radial Mirror reach.

You raise your power level by using **Reach Upgrade 1, 2 and 3** in that order ([Items and recipes](Items-and-Recipes)); operators can set it with `/powerlevel` ([Controls and commands](Controls-and-Commands)). The server checks every build and break request against these limits itself (reach, blocks per axis, blocks placed at once, and what the modifiers add on top), using its own common config, not the client's; a request outside them is refused or cut down with a message. The server additionally rejects any single build larger than `Validation.maxBlocksPlacedAtOnce` (1,000,000 blocks by default) for everyone. If a build is over your limit, the red message names the limit; a player who may edit the server config gets a clickable **[Raise limit]** that prepares `/ebe config set Validation.maxBlocksPlacedAtOnce <value>` in the chat line, other players are told to ask an admin.

**Reach upgrades are permanent.** Once used, a Reach Upgrade is saved with your player and is never lost: it stays through death and respawn, relog and server restarts. (Before 5.1.0 the game could show the old, lower limits after a respawn until you relogged; the server always kept them.)
