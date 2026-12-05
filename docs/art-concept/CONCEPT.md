# Art concept: logo and item textures

Status: **round 5**. Nothing in the mod is replaced yet.
Preview: [preview.png](preview.png): the new Reach Upgrade variants (old first), then the approved items (old first),
then the logo, the 128 icon and a 1x/2x hotbar strip.
Native files: `items/*.png` (16x16; same names as `textures/item/` on `mc/1.21.1`; variants end in `_A` / `_B`)
and `logo/*.png`.

## State

| Item | Status | File(s) |
|---|---|---|
| Building Upgrades 1-4, Omega | **approved** (round 2): original plate kept, new stone-brick block in the centre | `items/building_upgrade_*.png` |
| Compressed blocks (4) | **approved** (round 1) | `items/compressed_*.png` |
| Randomizer Bags | **approved: design A** (drawstring sack) | `items/*randomizerbag_A.png` |
| Reach Upgrades 1-3 | round 5: three plate-free designs to choose from | `items/reachupgrade{1,2,3}_{E,F,G}.png` |
| Logo A | **picked**: nameless, no cursor | `logo/logo_A_400.png`, `logo/icon_A_128.png` |

The `*randomizerbag_B.png` files are the satchel design the user turned down; they stay only for reference.

## Design rules

1. 16x16, alpha 0 or 255 only.
2. 1px outline in a dark shade of the material (warm `#2a1a10` for leather, cool `#16141c` otherwise).
3. Light from the top-left. For isometric blocks the top face is lightest, the left face mid, the right face darkest.
4. At most 4 shades per material, about 12 colours per item.
5. Tier colour on trim only:

| Tier | light | mid | dark | used for |
|---|---|---|---|---|
| String / base | `#efe2c0` | `#cdb98c` | `#8f7a52` | plain Randomizer Bag |
| 1 Iron | `#eef0f2` | `#b9bec4` | `#767c84` | Reach Upgrade 1 |
| 2 Gold | `#fff6a0` | `#f5c73a` | `#b07818` | Reach Upgrade 2, Golden Bag |
| 3 Diamond | `#b8fff6` | `#3fd8cc` | `#1a8c8a` | Reach Upgrade 3, Diamond Bag |
| Omega | `#ffb0d8` | `#e8338a` | `#8a1550` | Omega Bag (dark leather + sparkles) |

The Building Upgrades keep the original plate colours; there the dashed border carries the tier.

## Reach Upgrades, round 5 (pick one)

Rejected so far: orb + arrow, grabber, glove, plate + arrow, blueprint, and anything on the Building Upgrade plate
(the user wants reach upgrades to look clearly different from building upgrades). Round 5 has no plate; the tier is
iron / gold / diamond:

- **E, block + preview block:** the approved stone block bottom-left and a second block up-right in the tier colour
  (the block you can now place further away).
- **F, flying block:** the stone block flying up-right with three speed lines in the tier colour.
- **G, tape measure:** a builder's tape measure, the case in the tier colour with a dark hub and a lock button, the
  cream tape with tick marks pulled out to the right and a metal hook on the end.

## Logo A (picked: nameless, no cursor)

- Redrawn on a 64x64 pixel grid (was 32x32), shown at 5x for the 400x400 logo and 2x for the 128x128 icon.
- Stone blocks: stone bricks on all faces (a tile grid on the top, staggered brick courses on the sides that follow
  the isometric slope), 11 shades, darker bottom row, light top-left edges and a crisp front edge.
- Gold block (the block just placed): stepped gold faces, a shine streak and a two-step sparkle.
- Ghost preview (the next steps): bright cyan edges, faces about 30% opaque, drawn behind the gold block.
- No cursor (the user removed it).
- Background: rounded dark tile with a lighter rim and stepped radial light behind the scene.
- Only the nameless version is kept (the user picked it); the named file was removed.

## Open choices

1. Reach Upgrades: E, F or G (or a different direction).

After approval: copy the chosen PNGs into `common/src/main/resources/assets/sophisticatedbuilding/textures/item/`
on `mc/1.21.1` under the original names (drop `_A` / `_B`), add `icon_A_128` as the mod icon (wire `logoFile` /
`icon`), then port to the other versions.
