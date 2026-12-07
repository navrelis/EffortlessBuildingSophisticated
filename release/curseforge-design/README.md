# CurseForge description cards

`py tools/build.py` (Pillow + Microsoft Edge; `EDGE_PATH` overrides the Edge path) builds everything, `py tools/build.py 03 05` only those cards.

- `tools/render.py`: isometric pixel renders into `build/renders/`, drawn with the logo's cube code (`docs/art-final/logo/logo.py`: stone bricks, gold block, cyan ghost) plus own grass, dirt, plank and brick patterns. No Minecraft files. Gold = a clicked point, cyan = preview or copy. The terrain shapes are illustrations of the description's wording, not the mod's exact output.
- `src/cards/NN-slug.html`: one fragment per card (first line `<!-- lime|amber|cyan -->` picks the theme), `src/style.css` the design system, `src/fonts/` Pixelify Sans and Silkscreen (OFL) and the author's digit font (copied from FramedBlocks Fabric's cards).
- `tools/build.py`: wraps each fragment, renders it in headless Edge at 880 CSS px and 2x scale (device scale factor in `S`), crops to `out/NN-slug.png` (1760 px wide) (transparent outside the rounded panel) and writes `out/preview.png` (all cards stacked, 1760 px wide).
- `description.template.md`: the new description; every `IMAGE: <file>` is a placeholder for the uploaded image URL (`title.png` and the two buttons are in `release/curseforge-header/`).
- Item icons are the mod's textures in `docs/art-final/item/`, screenshots come from `release/curseforge-images-6.0.0/` (shown 1:1, cropped). Facts come from `release/curseforge-description.md`.
