# wiki: site to 7.1.0
Changed: docs/wiki/{Configuration,Player-Settings-and-HUD,Sophisticated-Backpacks,Build-Modes,Power-Level-and-Reach,Getting-Started,Features,FAQ,Supported-Versions,Survival-Rules,_Sidebar}.md, new Whats-New-in-7.1.0.md; site/build.py (7.1.0 chip, new page art, SHOTS = 6.0.0 + 7.1.0 folders, `shots/NN-name.png` image syntax); docs/art-final/item/*.png (12 textures from mc/1.21.1); READMEs.
Evidence: `py site/build.py` -> "links ok (883 ...)", "built 16 pages + 404".
Also fixed stale 7.0.0 facts from code (ServerConfig/CommonConfig 1.21.1): server cap 1,000,000, Memory.maxBlocksPerTick/maxUndoBlocks, common config defaults (Balanced values), SurvivalReplace default on, Hardcore preset limits.
Pending screenshots (old 6.0.0 images still shown): 01-radial-menu (Home, old wheel), 08-omega-bag-weights, 09-player-settings, 11-items (check). Drop same-name files in release/curseforge-images-7.1.0/ to replace; new names via ![alt](shots/NN-name.png) (e.g. wheel presets, wheel settings). Building Upgrade tab image removed from the SB page.
Open points: "enabled" of the Building Upgrade is described as Sophisticated Backpacks' own upgrade switch (inferred from wrapper.isEnabled, unverified in game). Render strips (mode_* renders from release/curseforge-design) are 7.0.0-style art, not regenerated. Not deployed.

Update 2026-12-07: merged main, 7.1.0 screenshots used (same-name overrides; 12, 09, 13, 11 added to Player Settings and Items pages); build ok (886 links).
