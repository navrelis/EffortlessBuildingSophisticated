# Art concept: logo and item textures

Status: **round 3**. Nothing in the mod is replaced yet.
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
| Reach Upgrades 1-3 | round 3: two new designs to choose from | `items/reachupgrade{1,2,3}_{A,B}.png` |
| Logo A | round 3: redrawn on a finer pixel grid | `logo/logo_A_400.png`, `logo/logo_A_named_400.png`, `logo/icon_A_128.png` |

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
| 1 Iron | `#eef0f2` | `#b9bec4` | `#767c84` | Reach Upgrade 1 (B) |
| 2 Gold | `#fff6a0` | `#f5c73a` | `#b07818` | Reach Upgrade 2 (B), Golden Bag |
| 3 Diamond | `#b8fff6` | `#3fd8cc` | `#1a8c8a` | Reach Upgrade 3 (B), Diamond Bag |
| Omega | `#ffb0d8` | `#e8338a` | `#8a1550` | Omega Bag (dark leather + sparkles) |

The Building Upgrades and Reach Upgrade A keep the original plate colours; there the dashed border carries the tier.

## Reach Upgrades, round 3 (pick one)

- **A, upgrade plate:** the original Building Upgrade plates of tiers 1-3 (silver, gold, cyan border), so they
  read as one family. In the centre: a small stone block bottom-left and a white up-right arrow coming out of it
  (1px shaft, two-arm head, dark shadow), i.e. "place further away".
- **B, blueprint:** a blue blueprint sheet with a grid between two paper rolls. A white line drawing shows a block
  and the up-right arrow, and the roll end caps are in the tier colour. It is a different shape from every other
  item, so it's easy to find in the inventory.

## Logo A, round 3

- Redrawn on a 64x64 pixel grid (was 32x32), shown at 5x for the 400x400 logo and 2x for the 128x128 icon.
- Stone blocks: stone bricks on all faces (a tile grid on the top, staggered brick courses on the sides that follow
  the isometric slope), 11 shades, darker bottom row, light top-left edges and a crisp front edge.
- Gold block (the block just placed): stepped gold faces, a shine streak and a two-step sparkle.
- Ghost preview (the next steps): bright cyan edges, faces about 30% opaque, drawn behind the gold block.
- Cursor: a soft 14x18 mouse pointer (rounded tip and tail, 3px tail, light shading on the right edge, translucent drop
  shadow) with small click marks, instead of the shape
  that didn't read as an arrow.
- Background: rounded dark tile with a lighter rim and stepped radial light behind the scene.
- Named version: "EFFORTLESS / BUILDING" in a 5x7 pixel font with outline and drop shadow, "REMASTERED" in gold
  (working title). The icon has no name.

## Open choices

1. Reach Upgrades: A (plate) or B (blueprint).
2. Logo: put the name on the CurseForge logo now, or wait for the rename.

After approval: copy the chosen PNGs into `common/src/main/resources/assets/sophisticatedbuilding/textures/item/`
on `mc/1.21.1` under the original names (drop `_A` / `_B`), add `icon_A_128` as the mod icon (wire `logoFile` /
`icon`), then port to the other versions.
