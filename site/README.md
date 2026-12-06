# Wiki site

Static site generated from `docs/wiki/*.md` in the look of the CurseForge cards. Python 3 + Pillow, no other dependencies.

- Build (renders, copies assets, converts pages, checks every link; writes `site/dist/`, gitignored): `py site/build.py`
- Screenshots for review (needs Edge; writes `site/dist/_shots/`): `py site/shots.py`
- Deploy (run by the lead, not by the build): `npx wrangler pages deploy site/dist --project-name effortlessbuilding-expanded`
- Old wiki address: the build also writes `site/dist-redirect/_redirects` (301 to the new domain); the lead deploys it to the old Pages project: `npx wrangler pages deploy site/dist-redirect --project-name effortlessbuilding`. Domain, CurseForge URL and project names are at the top of `build.py`.

Screenshots: `release/curseforge-images-6.0.0/` then `release/curseforge-images-7.1.0/` (later folder wins by file name; a new name is used as `![alt](shots/NN-name.png)` in a wiki page).

Sources: `site/src/` (`style.css`, `template.html`, `site.js`). Page themes, banner art and the renders shown per section are tables at the top of `build.py`.
Renders, fonts and the pixel-corner script come from `release/curseforge-design/` and are copied at build time, never edited.
