# port-2641: Minecraft 26.4.1, version 7.1.2

## Commits (nothing pushed, uploaded or deployed)
- mc/26.4.1 (new, worktree versions/26.4.1): f1c89704. Fabric Loader 0.20.1, API 0.170.1+26.4.1; NeoForge 26.4.1.5-beta; Forge 68.0.2. No source changes needed.
- Hub (claude/cool-austin-e7f580): 31b46568. Scripts know 26.4.1; README, CHANGELOG, PORTING, wiki, site, CF texts and card sources; release/curseforge-changelog-7.1.2.md.
- False fail fixed: Test-HasBackpackIntegration returns false when gradle.properties has sophisticated_integration=false.

## Evidence
- test-all-versions.ps1 -Mc 26.4.1: 13 pass, 0 fail, 0 warn, 5 n/a. Unit 323 / 301 / 300 (Fabric / NeoForge / Forge), Fabric GameTests 107.
- Smoke server 9 / 18 / 15, client 21 / 29 / 29 checks; sb.* skipped. Report: versions/26.4.1/build/test-report/report.md.
- Offline tests: test-all-versions 108 passed, curseforge-upload 127 passed. site/build.py: links ok, 16 pages.
- release.ps1 -NoBuild: 3 jars *-26.4.1-7.1.2.jar in <loader>/release/.
- Screenshots: 8 per loader viewed (preview, placed, mirror, bag, modifiers, wheel), no missing textures or outlines.

## Open points / not verified
- Sophisticated Backpacks 26.4.1-3.26.30.2303 and Core 26.4.1-1.5.51.2554 are released for NeoForge (Modrinth). Integration NOT enabled.
- NeoForge mirror_placed shows extra dashed outlines beside the placed blocks, not seen on Fabric/Forge (probably capture timing, not checked).
- Jars not started in a normal launcher.
- Hub texts say "57 files" on card 13 (was 54). Card PNGs not re-rendered; CF images and description not updated live.
- README support matrix mod/version rows for other branches still say 7.1.x as before; the other 19 bumps are bump-712's.
- No background tasks left running.
