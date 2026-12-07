# CurseForge description redesign: plan

Goal: the description as designed image cards with short markdown text between them, in the art
language of the lime logo (`docs/art-final/logo/logo.py`) and the pixel header (`release/curseforge-header/`).

## Approach

- Cards: HTML/CSS fragments rendered in headless Edge and cropped to PNG, like FramedBlocks Fabric's
  `docs/curseforge/` (same idea: one fragment per card, shared stylesheet, pixel fonts Pixelify Sans and
  Silkscreen, kicker + pixel title + accent underline, stat tiles, captioned picture panels, chips).
  1760 px wide (880 CSS px at 2x; shown at width 880), transparent outside the rounded panel, each under 1 MB.
- Look: rounded panels with stepped pixel corners and the logo's ring colours (outline #123004, lime
  #72d41e ... #2a7406), dark green body, gold for kickers and click points, cyan glass for previews.
- Renders: `tools/render.py` draws isometric pixel scenes with the logo's own cube code (imported from
  `logo.py`: stone bricks, gold block, cyan ghost block) plus a few own block patterns (grass, dirt, planks,
  brick). Nothing from Mojang is used. Gold block = a clicked point, cyan ghost = preview / copy.
- Item icons: the mod's real 16x16 textures from `docs/art-final/item/`, scaled with nearest neighbour.
- In-game screenshots from `release/curseforge-images-6.0.0/` as framed, captioned panels where a render
  cannot show it (menus and screens).
- Facts: only from `release/curseforge-description.md`.

## Cards

| File | Section | Visual |
|---|---|---|
| `01-hero.png` | Hero | logo, name, tagline, chips (6.0.0, loaders, 1.16.3 to 26.3), render of a build with ghost blocks |
| `02-quick-start.png` | Getting started | 5 steps with key caps; screenshots radial menu and line preview |
| `03-build-modes.png` | Build modes | grid of the 15 modes, one render each, grouped by colour; option chips |
| `04-terrain.png` | Terrain Mound | renders of the 5 terrain shapes; screenshot of the options |
| `05-modifiers.png` | Modifiers | renders: mirror, array, radial mirror; key facts per modifier |
| `06-replace.png` | Replace modes | render per replace mode (before and after); Quick Replace screenshot |
| `07-survival.png` | Survival rules, balanced breaking | stat tiles, cooldown examples, rule list |
| `08-items.png` | Items | bags, reach upgrades with the power level table, compressed blocks (real textures) |
| `09-backpacks.png` | Sophisticated Backpacks | Building Upgrade tiers with textures, screenshot of the tab, Tool Swapper |
| `10-settings.png` | Player Settings and HUD | screenshot, setting groups, HUD parts |
| `11-versions.png` | Supported versions | chip table Minecraft x loader |
| `12-credits.png` | Credits | Requios, Navrelis, licence |

Text that stays markdown (`description.template.md`): intro, controls, commands, config tables, version
notes, FAQ, dependencies, attribution links.
