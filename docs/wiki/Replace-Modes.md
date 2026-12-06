# Replace modes and protection

### Replace modes

| Mode | What it does |
|---|---|
| **Replace Only Air** (default) | Normal building: blocks go into air and replaceable blocks (tall grass, water, snow layers). |
| **Replace Blocks And Air** | Fills the whole shape and overwrites what is there. |
| **Replace Only Blocks** | Only overwrites existing blocks; air stays air. Great for re-skinning a wall or floor. |
| **Filter By Offhand** | Only blocks of the type in your offhand are replaced; with nothing in the offhand, only air is filled. It also filters **breaking**: a mass break only removes blocks of the offhand type. |

The replace modes are available in Creative and, in Survival, only when the server enables survival replace.

### Quick Replace

Every replace mode except *Replace Only Air* is **Quick Replace**: your click targets the block you look at instead of the space in front of it. It also works in **Disable** mode, where each right-click replaces the block you look at, with a preview of that block.

![Quick Replace preview in Disable mode](https://media.forgecdn.net/attachments/2343/782/07-quick-replace-preview-png.png)

### Protect Tile Entities

On by default. Blocks that hold data (chests, furnaces, hoppers, barrels, signs, ...) are never replaced by a build and are skipped by mass breaking. The toggle is shown next to the replace modes; when those are hidden (Survival without survival replace) the protection stays on, so mine such blocks in Disable mode.

### Merges

When a build places one of these onto the same block, it merges one step for one item instead of being skipped: slab to double slab, one more candle, sea pickle, turtle egg, snow layer or pink petal (candles from Minecraft 1.17, pink petals from 1.20). Other blocks with states (crops, composters, respawn anchors) are never advanced by building over them.
