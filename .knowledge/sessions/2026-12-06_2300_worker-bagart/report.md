# bagart: compressed revert + randomizer bag candidates (2026-12-06)

## Done
1. Compressed blocks reverted to the 7.0.0 art: `textures/item/compressed_{cobblestone,dirt,sand,cobbled_deepslate}.png`
   taken from 9cad9835^1 (commit a2b4ddee; `git diff 9cad9835^1 -- <4 files>` is empty). Preview: `preview-compressed.png`
   (old vs new at 8x, and 4x/2x/1x in slots next to the vanilla block textures). Script: `preview_compressed.py`.
2. Bag candidates, NOT applied (the 4 `*randomizerbag.png` in the mod are untouched, still the 6.0.0 art):
   `preview-bags.png` = current row + 4 candidate rows, 8x plus 2x/1x slot grids (vanilla light slots and the mod's dark
   bag-screen slots) next to bundle, leather, gold ingot, diamond, ender pearl, pickaxe.
   - 1 POUCH (`candidates/1-pouch/`): leather drawstring pouch, tier cord + tassel, tier medallion; omega purple + sparkles.
   - 2 SATCHEL (`candidates/2-satchel/`): shoulder bag, pointed flap fully in the tier colour, white clasp. Strongest tier read.
   - 3 SACK (`candidates/3-sack/`): whole sack in tier-coloured cloth, blocks peeking out, white die (randomizer hint).
   - 4 MODERN v1: the reverted 305c2baf set, shown from `src/bag_305/` for comparison.
   Generator: `make_bags.py` (writes only to `candidates/`), sheet: `preview_bags.py`. Run with `py`.
3. Critique passes on the preview: pass 1: pouch tiers too weak at 1x (cord widened to 2 rows, medallion with dark rim),
   satchel read as a chest (rounded bottom, wider strap), die read as a face (5x5 die); pass 2: satchel flap notches read as
   eyes (pointed envelope flap), 3-pip die read as a slash (4 pips), pouch tassel cleaned up.

## Applying a set (for the lead, once the user picks)
Copy `candidates/<set>/*.png` (or `src/bag_305/*.png` for set 4) over `common/.../textures/item/`; file names already match.

## Open points
- `.knowledge/sessions/2026-12-06_2100_worker-art/make_art.py` `items()` still writes the Modern compressed textures;
  running it again would undo this revert (not my folder, left as is).
- Set 3's die can read as a small window at 1x; set 1's leather and gold tiers are the closest pair of all sets.
- Sets 1-3 use the pure ink outline (#0B0E14) like the shaded icons; set 4 uses a dark-leather outline.
- Not checked in game (previews only, as briefed). No background tasks started.
