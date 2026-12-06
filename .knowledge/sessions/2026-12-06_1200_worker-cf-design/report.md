# cf-design: CurseForge description as image cards

Everything is in `release/curseforge-design/` (new folder, nothing else changed). Build: `py tools/build.py` -> 12 cards, all 880 px wide, 42-385 KB (build output lists sizes, none flagged TOO BIG).

Cards (`out/`): 01-hero, 02-quick-start, 03-build-modes (15 mode renders), 04-terrain (5 shape renders + screenshot),
05-modifiers (mirror/array/radial renders + Modifier Settings screenshot), 06-replace (before + 4 mode renders + Quick Replace
screenshot), 07-survival (stat tiles, rules, balanced breaking), 08-items (bags, reach upgrades + power level table, compressed
blocks, real textures), 09-backpacks (5 Building Upgrade tiers, tab screenshot), 10-settings, 11-versions (chip table),
12-credits; `out/preview.png` (all stacked, half size). Themes: lime, cyan (05, 06), amber (07-09).

How: HTML/CSS fragments (`src/cards`, `src/style.css`) rendered in headless Edge and cropped by alpha (FramedBlocks approach,
much smaller build script); stepped pixel corners via clip-path. Renders: `tools/render.py` imports the logo's cube code from
`docs/art-final/logo/logo.py` (stone, gold, cyan ghost) and adds own grass/dirt/plank/brick patterns; no Mojang files, no
vanilla jar needed (unlike Simple Storage, which ray-casts model JSON with textures extracted from the client jar).
`description.template.md`: full new description with `IMAGE: out/<file>.png` placeholders, header snippet and BisectHosting kept.

Open points:
- Terrain shape renders and the replace/modifier scenes are illustrations of the description's wording, not the mod's exact output.
- Pixelify Sans' capital C reads as O, so tile names use Silkscreen; digits use the author's digit font copied from FramedBlocks.
- Screenshots 05 (mirror in world), 06 (array), 08 (omega bag), 11 (items) are not used on cards; 10 is cut at the right edge in the source.
- Template shortens the long reference text (full option tables, HUD list, some version notes, known issues); the lead should
  decide whether to keep those from the old description. Hero tagline and banner titles are new wording of existing facts.
- Each card looked at 1x; not checked on the CurseForge page itself. Fonts need Segoe UI (Windows) for body text.
- No background tasks were started.
