# Final art for Effortless Building Remastered

Preview: [preview.png](preview.png) (items at 8x, then logo_400, icon_128, icon_64).
Item textures are the current ones of mc/1.21.1 (7.1.0: new reach upgrade, building upgrade and randomizer bag art). Items go to `assets/<modid>/textures/item/<name>.png` in the mod (all 16x16 RGBA, byte copies of the sources):

- `item/reachupgrade{1,2,3}.png` <- `../art-fable/items/reachupgrade{1,2,3}_v2.png` (divider)
- `item/compressed_{cobblestone,cobbled_deepslate,dirt,sand}.png` <- `../art-fable/items/*_v1.png` (2x2 tiles)
- `item/building_upgrade_{1,2,3,4,omega}.png` <- `../art-fable/items/building_upgrade_*_v1.png` (grass block)
- `item/{,golden,diamond,omega}randomizerbag.png` <- `../art-concept/items/*randomizerbag_A.png`

Logo (no text): the art-fable v4 gate on a lime backdrop, drawn by `logo/logo.py` (`py docs/art-final/logo/logo.py` writes the three files below
and the logo slots of `preview.png`). The earlier plum backdrop is kept only in git history.
- `logo/logo_400.png` (80px drawing at 5x), `logo/icon_128.png` (64px drawing at 2x), `logo/icon_64.png` (the native 64px drawing).
- `logo/icon_128.png` is the mod icon: Fabric `fabric.mod.json` `icon` and Forge/NeoForge `mods.toml` `logoFile`; `icon_64.png` is the small mod-list fallback.

Logo background variants (lime is live): `logo/variants/{lime,amber}/` with `logo/variants/compare.png`, drawn by `logo/logo.py`
(`py docs/art-final/logo/logo.py docs/art-final/logo/variants`). Same foreground; the backdrop is now five concentric rings of equal
width (6px at 80, 5px at 64), bright at the edge and dark behind the drawing, inside a dark 1px outline.
Lime: outline #123004, rings #72d41e #5fbc16 #4ca410 #3a8c0a #2a7406. Amber: outline #3e1402, rings #f48a12 #e2740e #cf5f0a #bb4c08 #a63c06.
`logo(G, 'plum', old=True)` reproduces the old plum logo pixel for pixel.
