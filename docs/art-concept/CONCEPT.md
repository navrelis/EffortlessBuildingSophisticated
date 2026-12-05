# Art concept: logo and item textures

Status: **round 4**. Nothing in the mod is replaced yet.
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
| Reach Upgrades 1-3 | round 4: two new designs to choose from | `items/reachupgrade{1,2,3}_{C,D}.png` |
| Logo A | round 4: chibi cursor, round-1 lettering | `logo/logo_A_400.png`, `logo/logo_A_named_400.png`, `logo/icon_A_128.png` |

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
| 1 Iron | `#eef0f2` | `#b9bec4` | `#767c84` | (spare) |
| 2 Gold | `#fff6a0` | `#f5c73a` | `#b07818` | Golden Bag |
| 3 Diamond | `#b8fff6` | `#3fd8cc` | `#1a8c8a` | Diamond Bag |
| Omega | `#ffb0d8` | `#e8338a` | `#8a1550` | Omega Bag (dark leather + sparkles) |

The Building Upgrades and Reach Upgrades keep the original plate colours; there the dashed border carries the tier.

## Reach Upgrades, round 4 (pick one)

The user rejected all earlier reach designs (orb, grabber, glove, plate with arrow, blueprint). Round 4 uses the
approved Building Upgrade plates (tiers 1-3: silver, gold and cyan border) with a block motif, like the logo:

- **C, block and ghost:** a small stone block bottom-left and a cyan ghost block further up-right ("place a block
  out of normal reach"), the same idea as the logo.
- **D, flying block:** a stone block top-right with three speed lines behind it.

## Logo A, round 4

- Redrawn on a 64x64 pixel grid (was 32x32), shown at 5x for the 400x400 logo and 2x for the 128x128 icon.
- Stone blocks: stone bricks on all faces (a tile grid on the top, staggered brick courses on the sides that follow
  the isometric slope), 11 shades, darker bottom row, light top-left edges and a crisp front edge.
- Gold block (the block just placed): stepped gold faces, a shine streak and a two-step sparkle.
- Ghost preview (the next steps): bright cyan edges, faces about 30% opaque, drawn behind the gold block.
- Cursor: a chunky "chibi" pointer at an exact 45 degrees, using only straight edges (horizontal, vertical, 1:1
  diagonal): a short head, a 5px-wide tail, rounded tip and tail end, light shade on the lower-right edge and a soft
  drop shadow.
- Background: rounded dark tile with a lighter rim and stepped radial light behind the scene.
- Named version: back to the round-1 lettering (the user liked it more): "EFFORTLESS / BUILDING" in white and
  "REMASTERED" in gold, chunky 3x5 pixel font with a dark drop shadow. This is the working title; the icon has no name.

## Open choices

1. Reach Upgrades: C (block and ghost) or D (flying block), or a different direction.
2. Logo: put the name on the CurseForge logo now, or wait for the rename.

After approval: copy the chosen PNGs into `common/src/main/resources/assets/sophisticatedbuilding/textures/item/`
on `mc/1.21.1` under the original names (drop `_A` / `_B`), add `icon_A_128` as the mod icon (wire `logoFile` /
`icon`), then port to the other versions.
