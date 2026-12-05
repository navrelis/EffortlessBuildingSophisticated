# Art concept: logo and item textures

Status: **proposal, round 2** (after the user's feedback on round 1). Nothing in the mod is replaced yet.
Preview: [preview.png](preview.png): per item the old texture first, then the new one (or variants A and B), 8x
nearest neighbour; then the logo, the 128 icon and a 1x/2x hotbar strip of every new texture.
Native files: `items/*.png` (16x16; same names as `textures/item/` on `mc/1.21.1`, variants end in `_A` / `_B`)
and `logo/*.png`.

## Round 2 decisions and changes

| Item | Round-1 feedback | Round 2 |
|---|---|---|
| Compressed blocks (4) | approved | unchanged |
| Logo | variant A picked, "looks a little off" | redrawn: textured stone bricks, cleaner ghost preview, cursor, new font |
| Building Upgrades | keep the original plate, replace only the grass block | original texture pixel for pixel, new centre block |
| Randomizer Bags | no dice, top looked bad | two new designs, A and B, without dice |
| Reach Upgrades | the orb with an arrow doesn't work | two new designs, A and B |

## What existed before (mc/1.21.1)

- Building Upgrade 1-4 and Omega: SB-like plate with a dark red ring, copper body, dashed tier border and a flat
  grass block in the middle.
- Reach Upgrade 1-3: noisy round blobs (green, orange, lilac).
- Randomizer Bags: a vase-shaped pouch, recoloured whole per tier.
- Compressed blocks: vanilla texture with a purple frame.
- There is no mod icon (`logoFile` commented out, no `icon` in `fabric.mod.json`) and no CurseForge logo.

## Design rules

1. 16x16, alpha 0 or 255 only.
2. 1px outline in a dark shade of the material (warm `#2a1a10` for leather, cool `#16141c` for metal, cloth, stone).
3. Light from the top-left: top/left edges one step lighter, bottom/right one step darker; for isometric blocks the
   top face is lightest, the left face is mid and the right face is darkest.
4. At most 4 shades per material, about 12 colours per item.
5. Tier colour goes on trim only (frame, tie, clasp, cuff, claw), never on the whole item:

| Tier | light | mid | dark | used for |
|---|---|---|---|---|
| String / base | `#efe2c0` | `#cdb98c` | `#8f7a52` | plain Randomizer Bag |
| 1 Iron | `#eef0f2` | `#b9bec4` | `#767c84` | Reach Upgrade 1 |
| 2 Gold | `#fff6a0` | `#f5c73a` | `#b07818` | Reach Upgrade 2, Golden Bag |
| 3 Diamond | `#b8fff6` | `#3fd8cc` | `#1a8c8a` | Reach Upgrade 3, Diamond Bag |
| Omega | `#ffb0d8` | `#e8338a` | `#8a1550` | Omega Bag (dark leather + sparkles) |

The Building Upgrades keep their original colours (the dashed border carries the tier there).

## Per item

- **Building Upgrades:** the original texture is copied unchanged; only the 10x10 copper centre is redrawn. The
  grass block is replaced by an 8x8 isometric stone-brick block (top `#d6d6cf`, left `#a3a39b`, right `#6d6d66`,
  brick seams, a highlight on the top-left edge, a lighter front edge) plus a 4px contact shadow on the copper.
  All five tiers get the same block.
- **Randomizer Bags** (pick one):
  - **A, drawstring sack:** round leather sack with a gathered neck and a smooth top tuft (no ruffled points). The
    tier is the tie colour plus a stitched seam across the belly.
  - **B, satchel:** leather bag with a carry handle, a darker flap ending in a V, a tier-coloured clasp and tier
    stitching along the flap edge. It reads more "bag", but the tier detail is smaller.
  - Omega (both): dark purple leather, magenta trim, three sparkle pixels.
- **Reach Upgrades** (pick one):
  - **A, extending grabber:** a leather grip at the bottom left, a telescoping pole with three segments (light to
    dark) and tier-coloured joint rings, and a claw at the top right in the tier colour with motion pixels.
  - **B, pointing glove:** a white glove pointing right, with a tier-coloured cuff and 1/2/3 reach lines (the number
    of lines is the tier).

## Logo A (picked)

- 400x400 nameless (`logo_A_400`), 400x400 named (`logo_A_named_400`), 128x128 icon (`icon_A_128`, always
  nameless). All are drawn on a 32x32 / 40x40 pixel grid and scaled with nearest neighbour.
- Scene: a stone-brick stair (textured faces, brick courses that follow the isometric slope, 8 stone shades). The
  gold block is the one just placed (with a sparkle), and the next two steps are a cyan ghost preview: crisp light
  edges, faces about 30% opaque, drawn behind the gold block. A mouse cursor points at the preview.
- Name: "EFFORTLESS / BUILDING" in a 5x7 pixel font (new round G) with a two-tone fill, dark outline and drop
  shadow; "REMASTERED" smaller in gold. This is the working title; the name is still undecided.

## Open choices for the user

1. Bags: A (sack) or B (satchel).
2. Reach Upgrades: A (grabber) or B (glove).
3. Logo: is the cursor wanted, and should the name go on the CurseForge logo now or only after the rename?

After approval: copy the chosen PNGs into `common/src/main/resources/assets/sophisticatedbuilding/textures/item/`
on `mc/1.21.1` under the original names (drop `_A` / `_B`), add `icon_A_128` as the mod icon (wire `logoFile` /
`icon`), then port to the other versions.
