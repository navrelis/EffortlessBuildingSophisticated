# New name for Effortless Building Remastered: 10 vetted candidates

Checked 2026-12-06. Only the display name, the CurseForge/Modrinth title and the slug change; the mod id
`effortlessbuildingremastered` stays.

**Top pick: Buildwright.** It is the only candidate that is one word, contains "build", reads as "master
builder", and returned no mod, modpack or plugin of the same name on Modrinth or in the CurseForge searches.

## How the names were checked

- **Modrinth slug:** `GET https://api.modrinth.com/v2/project/<slug>`; 404 means the slug is free.
- **Modrinth name:** `GET https://api.modrinth.com/v2/search?query=<name>`; hits listed with their downloads.
- **CurseForge:** WebSearch only (`"<name>" minecraft mod curseforge`). CurseForge slugs could not be
  queried directly, so "no CF hit" means no project of that name surfaced in search. **Confirm the slug on
  CurseForge by hand before committing to a name.**
- 95 names were brainstormed and run through Modrinth, 30 of them through WebSearch as well.

## The ranked 10

| # | Name | Slug | Modrinth slug | Modrinth name hits | CurseForge search |
|---|---|---|---|---|---|
| 1 | Buildwright | `buildwright` | free | 0 | none (neighbours: Forgewright, Wrights) |
| 2 | SwiftBuild | `swiftbuild` | free | 0 | none (unrelated "Swift" mods) |
| 3 | Shapewright | `shapewright` | free | 0 | none |
| 4 | Many Hands | `many-hands` | free | 0 | none |
| 5 | Buildmate | `buildmate` | free | 0 | none (neighbour: BuildBuddy) |
| 6 | Baumeister | `baumeister` | free | 0 | none |
| 7 | Quickbuild | `quickbuild` | free | 0 | none (Modrinth modpack "quick build" at `quick-build`) |
| 8 | Buildsmith | `buildsmith` | free | 0 | none (neighbour: Draftsmith) |
| 9 | Blocklayer | `blocklayer` | free | 0 | none (neighbours: Block Layering, Blocked Layers) |
| 10 | Buildline | `buildline` | free | 0 | none (neighbours: Linear, Lineally) |

### 1. Buildwright

- **Tagline:** Build like a master: shapes, mirrors and undo in two clicks.
- **Why it can work:** A wright is a master maker (shipwright, playwright), so the name says "master
  builder" in one word. "Build" is in the name, so it shows up for the search players actually type. Nothing
  else is called this, so a search for it leads straight to the mod, and it no longer reads as a re-upload
  of anything. It is short enough for a wordmark and gives a clear logo idea (a mason's square or trowel).
- **Risks:** "Wright" is not everyday vocabulary for non-native speakers, and some will type "Buildright".
  Two small mods share the suffix (Forgewright, Wrights), neither a building-tools mod.

### 2. SwiftBuild

- **Tagline:** Build whole walls, circles and hills in a few clicks.
- **Why it can work:** The most literal candidate: it states the benefit (building faster) and nothing
  else. Easy to say and spell in any language.
- **Risks:** Generic, so it is harder to own as a brand and easy to confuse with future "Quick/Fast/Easy
  Build" mods (EasyBuild, Fast Block Placement, MaxFastBuild exist). Outside Minecraft, "swift build" is the
  build command of Apple's Swift language, which pollutes plain web searches.

### 3. Shapewright

- **Tagline:** Every shape in three clicks: lines, spheres, pyramids, terrain.
- **Why it can work:** Points at what sets the mod apart from wand mods: 15 shape modes including Pyramid,
  Cone and Terrain Mound. Unique and searchable like Buildwright.
- **Risks:** No "build" in the name, so weaker for the "building mod" search. Undersells mirror, array,
  undo and mass breaking. Same "wright" vocabulary risk.

### 4. Many Hands

- **Tagline:** Many hands make light work: place hundreds of blocks at once.
- **Why it can work:** A known proverb, so it sticks, and it describes mirror, array and radial copies well
  (one click, many placements). Strong logo idea (several hands or cursors placing blocks).
- **Risks:** Does not say "building" on its own; needs the subtitle. "Hands" could be read as a
  hands/arms cosmetic mod or a helper-NPC mod (Hands for Hire exists).

### 5. Buildmate

- **Tagline:** Your building companion: shapes, mirrors, undo.
- **Why it can work:** Friendly, simple, easy in every language, contains "build".
- **Risks:** Sounds like an assistant or checklist tool more than a power tool. Close to BuildBuddy (a
  material checklist mod) and Build Helper.

### 6. Baumeister

- **Tagline:** The master builder's toolkit.
- **Why it can work:** German for master builder; distinctive, a real word, and reads as a brand. Nothing
  in Minecraft modding uses it.
- **Risks:** Says nothing to players who do not know German, and is easy to misspell. Needs a descriptive
  subtitle everywhere.

### 7. Quickbuild

- **Tagline:** Click two points, get the whole wall.
- **Why it can work:** Same strength as SwiftBuild: the benefit is the name, and "quick build" is a phrase
  players already search for.
- **Risks:** The most generic of the ten. A Modrinth modpack is titled "quick build" (slug `quick-build`),
  and CurseForge has a "Quick Builder Pack" modpack, so search results will be shared.

### 8. Buildsmith

- **Tagline:** Forge your builds faster.
- **Why it can work:** Same pattern as Buildwright with a more familiar word (smith).
- **Risks:** "Smith" suggests smithing, tools or weapons rather than placing blocks. Draftsmith (a
  CurseForge mod) is one letter group away.

### 9. Blocklayer

- **Tagline:** Lay blocks by the hundred.
- **Why it can work:** A play on bricklayer, so the meaning is instant and it is Minecraft-flavoured.
- **Risks:** Can be read as "block layers" (snow-layer style blocks); Block Layering and Blocked Layers are
  existing mods. A construction calculator website uses the same name (from memory, not checked here).

### 10. Buildline

- **Tagline:** From one line to a whole skyline.
- **Why it can work:** Short, clean, contains "build", free everywhere.
- **Risks:** Suggests the mod only draws lines. Sits next to Linear, Lineally and BlockLine (a Modrinth mod
  at `blockline`).

## Suggested use of the top pick

- Title on both sites: **Buildwright**, with the summary line carrying the search words, for example
  "Building tools: 15 shape modes, mirror, array, undo. Formerly Effortless Building Remastered."
- Keep "formerly Effortless Building Remastered" in the summary and the first description line for a few
  releases so existing users and old links still find it.
- The credit to Requios and the original stays in the description as required by the fork; it just stops
  being the name.

## Dropped during vetting

| Name | Reason |
|---|---|
| Formwork | "Formworks" is a building-blocks mod on CurseForge and Modrinth |
| Groundwork | "Groundworks" is a block-preview mod and library on CurseForge |
| Build Wizard | Taken on CurseForge by a building mod |
| Buildworks | CurseForge modpack "BuildWorks: The Ultimate Building Toolkit" |
| Shapecraft | "ShapeCraft Live" mod and a "ShapeCraft" modpack on CurseForge |
| Build Modes | Slug free, but the search returns Effortless Building first; too generic |
| Master Builder | Slug free, but a known LEGO term; trademark and confusion risk |
| Builder's Kit, Buildkit, Builder's Toolkit, Architect's Toolkit | Taken on Modrinth |
| Buildflow, Blockworks, Blocksmith, Bricklayer, Buildery, Grand Builder, Blockline, Buildscape | Taken on Modrinth |
| Trowel, Mortar, Scaffold, Masonry, Structura, Tekton, Layout, Brick by Brick | Taken or crowded on Modrinth |
| Chalkline, Plumbline, Draftsman, Brushwork, Keystone, Capstone | Free, but do not say "building tools" clearly enough |

Free on Modrinth and not ranked (weaker than the ten above): Blockwright, Buildshapes, Quickshape, Wandless,
Multiplace, Three Clicks, Hundred Hands, Steady Hand, Architect's Hand, Mason's Kit, Buildwise, Blockmason,
Buildhand, Bauwerk, Masterbuild, Builder's Compass, Shapeworks, Swift Builder, Constructa, Laybrick.
