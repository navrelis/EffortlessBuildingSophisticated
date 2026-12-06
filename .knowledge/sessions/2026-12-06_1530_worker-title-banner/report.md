# title-banner report
## Task 1: pixel-art CurseForge header like Simple Storage Remastered's
Found: Simple Storage header generator `ExportedJars/curseforge-v6/tools/header.ps1` (worktree angry-borg-01d4e8, same in charming-hopper except EOL), output `ExportedJars/curseforge-v6/header/` (title.png 832x192, btn_discord/btn_wiki 256x64, preview.png, README). Discord link there: https://discord.gg/VtxfC6mAq9; wiki link https://simplestorageremastered.pages.dev.
Added: release/curseforge-header/{header.ps1, title.png 832x186, button-discord.png, button-wiki.png 256x64, preview.png, README.md}.
Evidence: `pwsh -NoProfile -File header.ps1` -> "wrote title.png (832 x 186), button-discord.png, button-wiki.png (256 x 64), preview.png". Viewed preview.png at 1x and a side-by-side with the Simple Storage preview (scratchpad compare2.png, not committed): same style, comparable letter size after tuning.
Open points:
- Proportions changed for the 19-letter top line: ys 1.5 (was 1.32), tracking 0.5, REMASTERED 1.1x top size.
- Green follows the lime logo, so slightly deeper than Simple Storage's green.
- GitHub wiki is enabled but empty (URL 302s to the repo); no other guide URL found. Needs pages or another target.
- Nothing uploaded; description not edited; no background tasks.
