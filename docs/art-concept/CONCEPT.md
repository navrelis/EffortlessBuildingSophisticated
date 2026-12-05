# Art concept: logo and item textures

Status: **proposal only**. Nothing in the mod is replaced yet. Preview: [preview.png](preview.png)
(old left, new right, 8x nearest neighbour, plus logos, mod icons and a hotbar strip at 1x/2x).
Native files: `items/*.png` (16x16, same file names as `textures/item/` on `mc/1.21.1`) and `logo/*.png`.

## What exists today (mc/1.21.1)

| Item | Today | Tiers told apart by |
|---|---|---|
| Building Upgrade 1-4, Omega | SB-like plate: dark red ring, copper body, a flat grass block (the "template" the user dislikes) | colour of the dashed corner border only (silver, gold, cyan, dark, red) |
| Reach Upgrade 1-3 | noisy round blobs (from the original Effortless Building) | random colours (green, orange, lilac), no system |
| Randomizer Bag, Golden, Diamond, Omega | vase-shaped pouch, whole bag recoloured | body colour only (brown, gold, cyan, purple) |
| Compressed Cobblestone / Cobbled Deepslate / Dirt / Sand (blocks) | vanilla texture with a purple 1px frame | material only; the purple frame is unrelated to the material |
| Bag GUIs (`gui/container/*randomizerbag.png`, 256x256) | plain vanilla-style chest panels | slot count |

There is **no mod icon** (`logoFile` is commented out in `neoforge.mods.toml`, no `icon` in `fabric.mod.json`) and
**no CurseForge logo** in the repo (`release/curseforge-images/` holds only screenshots).

## Style study

- **Vanilla 1.21 items:** 16x16, one dark outline that is a darker shade of the item's own colour (not pure black),
  light from the top-left (highlight pixels on top/left edges, shade on bottom/right), 3-5 shades per material,
  no dithering, no anti-aliasing, a clear silhouette that reads at 1x in the hotbar.
- **Sophisticated Backpacks upgrades** (from memory, not checked pixel by pixel against SB's files): every upgrade
  shares one square base plate; the function is a small icon on top of the plate; tiers keep the icon and change the
  plate's trim colour (base, iron, gold, diamond, netherite; Omega for the top stack tier). So the plate says
  "this is an SB upgrade" and the icon says which one.

## Design rules (apply to every future texture)

1. 16x16, alpha either 0 or 255 (no half-transparent pixels in items).
2. Outline: 1px, dark shade of the material (warm `#2a1a10` for leather/plates, cool `#1a1820` for stone/glass).
3. Light top-left: top/left edge pixels one step lighter, bottom/right one step darker.
4. At most 4 shades per material, at most ~12 colours per item.
5. One tier colour system for the whole mod, always used on the *trim*, never on the whole item:

| Tier | light | mid | dark | used for |
|---|---|---|---|---|
| String / base | `#efe2c0` | `#cdb98c` | `#8f7a52` | plain Randomizer Bag |
| 1 Iron | `#eef0f2` | `#b9bec4` | `#767c84` | Building Upgrade 1, Reach Upgrade 1 |
| 2 Gold | `#fff6a0` | `#f5c73a` | `#b07818` | Building Upgrade 2, Reach Upgrade 2, Golden Bag |
| 3 Diamond | `#b8fff6` | `#3fd8cc` | `#1a8c8a` | Building Upgrade 3, Reach Upgrade 3, Diamond Bag |
| 4 Netherite | `#8d8089` | `#594e55` | `#2f2830` | Building Upgrade 4 |
| Omega | `#ffb0d8` | `#e8338a` | `#8a1550` | Building Upgrade Omega, Omega Bag |

Shared materials: leather `#a8774c / #7f5534 / #5a3a22`, stone `#dcdcd6 / #a5a59e / #6f6f6a` (mortar `#4b4b47`).

## Per item

- **Building Upgrades:** same plate silhouette as SB (cut corners), leather body, 2px trim in the tier colour
  (light top-left ring, dark bottom-right ring) and four rivets. The grass block is replaced by an isometric stone
  block (3 shades, outlined): "building" without looking like a dirt item. Omega adds two white sparkle pixels.
  Why: the old plate's red ring and copper body fought with every tier colour; now the tier colour is the frame.
- **Reach Upgrades:** one glass orb (amethyst purple, highlight top-left) with a white arrow pointing out (reach),
  rim in the tier colour. Why: the three old blobs had no shared design and read as random foods/slime balls.
- **Randomizer Bags:** one leather pouch with ruffled top; the tie and the pips on a die (the "random" part) carry the
  tier: string tie + 1 pip, gold tie + 2, diamond tie + 3, Omega: dark leather, magenta tie, 5 pips and sparkles.
  Why: the old bags were the same vase in four colours; the die explains what the bag does.
- **Compressed blocks:** the material pressed into 2x2 bevelled tiles inside a frame of its own darkest shade, with
  steel corner clamps (same on all four). Drawn new from a 4-shade palette per material (no vanilla pixels copied).
  Why: the purple frame said nothing about compression and clashed with every material.
- **Bag GUIs:** keep as they are (they match vanilla and SB). Optional later: a 1px tier-colour line under the title.

## Logo and mod icon

- **A, "build scene"** (`logo_A_400`, `icon_A_128`): stone stair with the block just placed in gold and the next
  steps as a cyan ghost preview, i.e. what the mod does (preview, then place). Recommended.
- **B, "upgrade plate"** (`logo_B_400`, `icon_B_128`): the gold Building Upgrade at 2x. Ties the brand to SB but
  says less about the mod.
- Each has a nameless version and a `_named_` version with "EFFORTLESS BUILDING / REMASTERED" (working title) in a
  3x5 pixel font. The 128x128 icons are always nameless, since the name is undecided.
- Background: rounded dark purple tile (`#2a2032` / `#3b2e47`), reads on CurseForge's light and dark themes.

## Open choices for the user

1. Logo A or B (or A's scene with B's gold frame as a border).
2. Name on the CurseForge logo: keep nameless until the rename is decided, or use the working title now.
3. Reach orb colour: amethyst (proposed) or tier-coloured whole orb like today.
4. Bags: dark leather for Omega only (proposed) or tier-tinted leather for all four.
5. Compressed blocks: keep the steel clamps, or bevel only.
6. Whether to add the tier line to the bag GUIs.

After approval: copy the chosen PNGs to `common/src/main/resources/assets/sophisticatedbuilding/textures/item/`
on `mc/1.21.1` (same names), add the 128 icon as `sophisticatedbuilding.png` (wire `logoFile` / `icon`), then port.
