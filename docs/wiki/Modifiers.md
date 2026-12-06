# Modifiers

Modifiers copy everything you place or break, in every build mode (Single and Disable included).

### Modifier Settings screen

Open it with **Numpad +** (key *Modifier Menu*) or the radial menu button; press the key again, Escape or the **«** button to close it (your settings are saved on the server then, so they are back when you join).

- The three **+** buttons (top right) add an Array, a Mirror or a Radial Mirror.
- Each modifier panel has a checkbox (enable/disable), a trash can (remove) and up/down arrows (order).
- You can add as many as you like, several of the same kind too. **They are applied from top to bottom, and each one copies everything produced above it:** an array followed by a mirror mirrors the whole array.
- Number fields: mouse wheel over the field (Shift faster, Ctrl slower), arrow keys, or +/-.

Copies count towards *max blocks placed at once*, and in Survival every copy costs its item.

![Modifier Settings with a mirror](https://media.forgecdn.net/attachments/2343/779/04-modifier-settings-mirror-png.png)

### Mirror

| Setting | Default | Notes |
|---|---|---|
| Position X/Y/Z | Your position when you add it | Half-block steps; *Set to player position* button |
| Block corner / centre | Corner | *"Set position to center of block, for uneven numbered builds"* (or corner, for even ones) |
| Axes X, Y, Z | X on | Combine them: X+Z gives 4 copies, X+Y+Z gives 8 |
| Radius | 10 | Only blocks within this distance (a cube) are mirrored; 0 to your max mirror radius; set to the maximum when your power level changes |
| Show mirror lines / areas | On / On | Draws the axis lines and planes in the world |

Mirrored blocks are flipped too, so stairs and other directional blocks face the mirrored way.

![A mirror in the world](https://media.forgecdn.net/attachments/2343/780/05-mirror-in-world-png.png)

### Array

| Setting | Default | Range |
|---|---|---|
| Offset X/Y/Z | 0, 0, 0 | Any whole number (an offset of 0, 0, 0 does nothing) |
| Count | 5 | 1 to 100 copies, added to the original |

The panel shows the array's length (largest offset x count) against your max blocks per axis, for example `0/32`; it turns red when the array is longer. The server caps the count to fit the limit, so only the copies that fit are built (the *max blocks placed at once* limit still applies on top of that).

![Modifier Settings with Array, Mirror and Radial Mirror panels](https://media.forgecdn.net/attachments/2343/781/06-array-settings-png.png)

### Radial Mirror

Copies blocks around a vertical axis, like slices of a cake - for round towers, fountains, rose windows.

| Setting | Default | Range / notes |
|---|---|---|
| Position X/Y/Z | Your position | Same controls as Mirror |
| Slices | 4 | 3 to 1000 |
| Alternate | Off | Every second slice is mirrored instead of only rotated, for symmetric patterns |
| Radius | 20 | Only blocks within this distance (a sphere); 0 to your max mirror radius |
| Show lines / areas | On / Off | |

Copied blocks are rotated with their slice.
