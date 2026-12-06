# wiki-site: static wiki site
Changed: new `site/` only (build.py, shots.py, README.md, .gitignore, src/style.css, src/template.html, src/site.js).
- `py site/build.py` -> exit 0, "built 15 pages + 404", "links ok (778 internal links and assets checked)".
- Screenshots reviewed (Home, Build-Modes, Items-and-Recipes, Configuration, Modifiers, 404 at 1280 and 390 px): `site/dist/_shots/<page>-<width>.png` (gitignored; `py site/shots.py` recreates). Fixed: strip tiles lost their background, tile label overflow, item labels, code wrapping in tables. Modifiers/404 shots made but not looked at.
Open points:
- Footer/top "CurseForge" link = https://www.curseforge.com/minecraft/mc-mods/effortlessbuilding-sophisticated (from docs/RELEASING.md; not in wiki/design files). Confirm.
- Wiki `###` and Home `##` both become panel sections; page h1 is the banner.
- 390 px shots use an iframe (Edge headless min window width); contrast checked by palette reasoning (banner bg c5 for the gold kicker), no automated tool; not run in a real mobile browser.
- Per-section renders (e.g. terrain, replace modes) are illustrations from render.py, as on the cards.
- Heading tile/page blurbs on Home are short nav labels I wrote from existing headings.
