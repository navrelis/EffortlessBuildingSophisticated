# Lead #4 report: 7.0.0 ports finished and released (2026-12-06)

## Done
- 7.0.0 merged on all 18 mc/* branches (1.16.3 to 26.3). This session merged 1.21.10, 1.21.8 follow-up, 1.20.1, 26.3, 1.21.5, 1.17.1, 26.1.2, 1.19.2, 1.16.5, 1.16.3, 1.18.2, 1.18.1.
- Review per port: file list vs closest done port, I10 files, 6.0.0 perf restore (cost cache + outline reuse + 2 tests; missing on 26.3, 1.17.1, 1.18.x and sent back), OLD_MODIDS, no old packets; reports moved to main .knowledge.
- 1.16.5 (Java 8): Java 16+ syntax converted in parts A/B1/B2, then 1.16 API + Forge fixes (4 reused workers).
- Command /ebr renamed to /ebe on all branches and in docs (never released, no alias).
- Changelogs (CHANGELOG.md, release/curseforge-changelog-7.0.0.md) completed: presets, progressive breaking, compact packet, /ebe config, creative 100k.
- release.ps1 green on all 18 branches (builds + unit tests), jars committed; main + mc/* pushed.
- CurseForge: 51 jars uploaded (scripts/curseforge-upload.ps1, last file id 10091702); description replaced (16 new images, BisectHosting banner kept).
- Wiki: built (787 links ok), Pages project effortlessbuilding-expanded created and deployed; old project effortlessbuilding redirects 301.

## Checks run by the lead
- Smoke: 26.1.2 Fabric 9/9 + NeoForge 18/18, 1.21.1 Fabric 15/15 (config command), 1.21.5 NeoForge 17/17 + Forge 8/8.
- Workers: build-all, Fabric test + GameTests (97-102), smoke F/N/Forge per port (see worker reports).

## Manual test checklist
- In game: /ebe config list/get/set, Server Settings screen, modifier cap resync after a mismatch, x-ray break outline, Terrain Mound, progressive breaking HUD bar, creative 100k build + undo.
- 1.16.x recipes: reach upgrade 1/3 and omega bag use glass pane / prismarine crystals (no spyglass/amethyst before 1.17).
- Smoke clients were not run on most ports.

## Model usage (team 0166485a)
sonnet 49.4%, opus 42.7% (leads 20.4%, workers 22.3%), fable 7.9%, haiku 0%. Opus workers above the 15% target came from earlier leads' port tasks.

## Known limitations / follow-ups
- scripts/lib/CurseForgeRelease.ps1 default ModName is still "Effortless Building Remastered" (plan edited by hand for 7.0.0).
- release/curseforge-design/description.template.md: stale wiki URL, keybind category, config/jar names (fixed only in the pasted description).
- Handoffer cleanup refuses workers merged into mc/* (not main): ~20 idle worker sessions and worktrees remain; archive by hand from the sidebar.
- Worker sessions in auto mode are denied Gradle; the lead ran the remaining smoke runs.
