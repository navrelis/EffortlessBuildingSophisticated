# Player Settings and HUD

### Player Settings screen

Open it with the button at the top left of the radial menu or the key *Open Player Settings* (unbound by default). Switches are ON/OFF buttons, numbers are sliders (arrow keys move one step). Changes apply at once; **Done** or Escape saves them to your client config; **Reset to Defaults** restores all values. Every setting has a tooltip.

![Player Settings screen](https://media.forgecdn.net/attachments/2343/784/09-player-settings-png.png)

| Setting | Default | Range | What it does |
|---|---|---|---|
| **Visuals** | | | |
| Block Previews | ON | | Show ghost blocks while building. |
| Previews Only When Building | ON | | Only show previews while you use a build mode. |
| Mini Block Preview | ON | | Small block inside each preview to show its rotation (same as the radial toggle). |
| Max Block Previews | 4096 blocks | 0 - 100000 (0 = outline only) | Above this many blocks only the outline is drawn. |
| Appear Animation | 5 ticks | 0 - 100 (0 = off) | How long a placed block takes to appear. |
| Break Animation | 10 ticks | 0 - 100 (0 = off) | Length of the break animation. |
| Preview Scale | 25% | 5% - 100% | Size of the ghost blocks. |
| **Performance** | | | |
| Preview Distance | 64 blocks | 16 - 256 | No individual previews beyond this distance. |
| Update Throttling | ON | | Skip preview calculations while you do not move. |
| Max Mini Previews | 4096 blocks | 0 - 100000 (0 = no limit) | Maximum number of mini block previews. |
| **Gameplay** | | | |
| Balanced Breaking | ON | | Singleplayer and LAN worlds you host: mass breaking and survival replace cost more durability and hunger and have a cooldown that grows with the mined blocks ([Survival rules](Survival-Rules)). In these worlds this toggle alone decides; on a dedicated server only the server config decides. |

### HUD

- **While building:** outline and ghost blocks; `N blocks (W x D x H)` above the hotbar; the hint *Left-click to cancel, Right-click to place* (or *Left-click to break, Right-click to cancel*); the list of needed blocks at the left edge (`5x Stone`).
- **Next to the crosshair (placing):** the blocks the build uses with their counts; **red counts** for missing blocks. In Creative only when a build uses more than one block type.
- **Next to the crosshair (Survival breaking):** the tools that will be used with how many blocks each, a barrier icon with the number of blocks that cannot be broken, and the estimated time `~X s`.
- **Below the crosshair:** the mining countdown *"Breaking N blocks in X s"* / *"Replacing N blocks in X s"* with a red progress bar.
- **Below the break countdown (balanced breaking):** *"Balanced breaking: cooldown X s"* while the cooldown runs. If an operation is refused, the same text (or *"too hungry"*) appears above the hotbar.
- **Bottom right (Survival):** how many of the held block (or of each template of a held Randomizer Bag) you have in your inventory and backpacks, shortened like `11.2k`.
- **Radial menu, bottom right:** your power level; point at it for all current and next-level limits.
