# Task Q2: Minecraft 26.4 in the hub files (worker hub-264)

Changed: scripts/lib/CurseForgeRelease.ps1 ('26.4'), scripts/curseforge-upload.offline-tests.ps1 (line 149),
README.md, docs/PORTING.md, docs/wiki/{Home,Supported-Versions,Sophisticated-Backpacks}.md, site/build.py,
release/curseforge-description.md, release/curseforge-design/description.{final,template}.md, CHANGELOG.md,
release/curseforge-changelog-7.1.0-26.4.md (new). Commit: "release: add Minecraft 26.4 to the hub files".

Evidence:
- scripts/curseforge-upload.offline-tests.ps1: "127 passed, 0 failed" (exit 0)
- scripts/test-all-versions.offline-tests.ps1: "All 107 offline test(s) passed" (exit 0)
- remaining "26.3" hits in the edited files each have a 26.4 row or entry next to them

Open points:
- The upload test was failing before this task (14 display-name checks still expected "Remastered"); fixed line 149.
- docs/PORTING.md Forge row says "FG 7.0.41, no mappings line": taken from mc/26.4 while still unported. Check.
- release/curseforge-design/PLAN.md still says "1.16.3 to 26.3" (card plan, not in the brief).
- Image cards still show 26.3; only alt text and body text say 26.4.
- site/dist is not tracked: not rebuilt, nothing deployed.

Upload commands (not run; the 26.4 jars do not exist yet). PowerShell, from the main checkout after this commit
is on main and versions/26.4/*/release/ holds the three 7.1.0 jars:

    New-Item -ItemType Directory -Force local/curseforge-release/26.4
    Copy-Item versions/26.4/*/release/*-26.4-7.1.0.jar local/curseforge-release/26.4/
    pwsh scripts/curseforge-upload.ps1 -DryRun -JarDir local/curseforge-release/26.4 -ExpectVersion 7.1.0 -Changelog release/curseforge-changelog-7.1.0-26.4.md
    pwsh scripts/curseforge-upload.ps1 -Upload -Plan local/curseforge-plan-7.1.0.json

The dry run overwrites local/curseforge-plan-7.1.0.json; check that the plan lists exactly three files.
-Upload asks to type UPLOAD (add -Yes to skip).

# Follow-up: 26.4 API notes in docs/PORTING.md

Changed: docs/PORTING.md (13-line 26.4 entry, NeoForge and Fabric toolchain lines). Merged main first (cff5f9e0).
Evidence: notes taken from the fabric-264 report and `git diff mc/26.3 mc/26.4`; docs only, no tests run.
No background task running. Untracked fabric/, forge/, neoforge/ left alone (deletion was denied earlier).

# Task Q4: image cards to 26.4

Changed: src/cards/{01-hero,11-versions,13-why-expanded}.html, their PNGs and out/preview.png (989046b7). Main merged first.
Evidence: `py tools/build.py 01 11 13`: 01 1760x1840 (unchanged), 11 1760x1847 (was 1757), 13 1760x2577 (unchanged); all three viewed.
Open: live description and image URLs not changed. No background task running; old build folders not staged.

# Task Q5: new card URLs

Changed: release/curseforge-design/description.final.md, 3 URLs (a68a75ae). Main merged first.
Evidence: search for the three old paths under release/ finds nothing. No background task running.
