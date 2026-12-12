# Lead #13: port to Minecraft 26.4, report

## Done
- mc/26.4 (8556eaf4, pushed), cut from mc/26.3, still 7.1.0: Fabric (API 0.169.3), NeoForge (26.4.0.21-beta), Forge (67.0.4).
- CurseForge project 1414718: Fabric 10247146, Forge 10247147, NeoForge 10247149, release type, changelog `release/curseforge-changelog-7.1.0-26.4.md`.
- Hub: scripts know 26.4; README, CHANGELOG, PORTING, wiki sources, site source and CF description texts list it.

## Tests (lead run of test-all-versions, report in local/test-264): 10 pass, 0 fail, 2 n/a
- Fabric: 323 unit, 99 GameTests, server 9, client 21. NeoForge: 301 unit, server 18, client 29. Forge: 300 unit, server 15, client 29.
- The server and client counts for NeoForge and Forge leave out the sb.* checks, which are skipped (no Backpacks).
- 102 screenshots per loader compared across loaders: no outliers; samples viewed, no missing textures or outlines.
- Workers probed `powerlevel` and the `ebe config` suggestions on each loader's server; no permanent test covers them.

## Limits and open points
- No Sophisticated Backpacks integration on 26.4 until Backpacks/Core release for it. Then set `sophisticated_integration` in `neoforge/gradle.properties`, add the versions and rerun the sb.* checks.
- NeoForge 26.4 is a beta; the jar declares [26.4.0.21-beta,).
- Minecraft 26.4.1 is at rc-1; the jars declare 26.4 only.
- Wiki deployed and live CF description updated for 26.4 on 2026-12-12 (user request; checked on the public pages). Only the two alt texts, one 26.4 bullet and the raw HTML header changed.
- Not done: GitHub release v7.1.0+26.4.
- The release jars were not started in a normal launcher; all runs were dev runs.

## Manual checks
- Install each jar in a normal 26.4 profile, join a world, place and undo a build, open a randomizer bag.
- Join a dedicated server with a second client and use `/ebe config` as an op.

## Model usage
- Workers Sonnet 5.5 (3 sessions, 63% of the cost), lead Opus 5.5 (37%). No overrides.

## Workers not cleaned up
- port-264, fabric-264: merged into mc/26.4, but the cleanup command compares with main.
- hub-264: old build folders in its worktree (`interesting-tu-1c2555`); deleting them needs the user's OK.
- Image cards 01, 11 and 13 redrawn for 26.4, uploaded and live in the CF description (attachments 2385/938, 939, 940; checked on the public page 2026-12-12). The old three images are still in the Media tab, unused. Worker hub-264 updates the URLs in description.final.md (Q5): merge its branch and push.
- Upload without the native file dialog: patch HTMLInputElement.prototype.click so the file input is appended to the page, then use file_upload on it.
