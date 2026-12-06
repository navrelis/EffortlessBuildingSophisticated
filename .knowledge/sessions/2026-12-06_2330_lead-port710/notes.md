# Lead #7 notes
- 7.1.0 ported to 17 branches (workers fwd, back, fwd2, back2), all loaders built by the lead, merged.
- Missing lang values player_settings.wheel.value.{a,b,c,d,glyphs} found via card screenshot, fixed on all 18 before the release build.
- release: 7.1.0 jars committed on all 18 mc/* branches; CF cards re-rendered (cards), wiki 7.1.0 deployed (wiki).
- CurseForge: 51 jars of 7.1.0 uploaded via scripts/curseforge-upload.ps1 (plan local/curseforge-plan-7.1.0.json, last file id 10100859).
- Wiki 7.1.0 deployed (2b1cfd2c). Pushed main + all mc/* (release: 7.1.0 jars).
- Open: (1) CF description: user uploaded the 16 images; URLs below. Fill release/curseforge-design/description.template.md (IMAGE: placeholders) and paste into the CF description editor (authors.curseforge.com project 1414718 > Description; built-in browser showed 401/blank on authors page: ask the user to sign in there or use Claude in Chrome). Keep the BisectHosting banner at the end, header centred via <p style="text-align:center">.
  (2) GitHub releases + tags v7.1.0+<mc> like v6.0.0+<mc> (gh release create, jars from <loader>/release/).
  (3) Worker bench (local_8502f3ad-6843-4ca4-a73b-63fbe214be1a) re-measures 7.1.0 vs original 4.2, rebuilds card 13 + benchmark.md; lead runs the bench command it sends. Card 13 then needs a re-upload by the user and a URL swap in the description.
  (4) Final report, cleanup of workers/worktrees (p71-*, notes-*, shots-1.21.1, shots-out*).
## CF image URLs (2026-12-07)
title.png https://media.forgecdn.net/attachments/2347/50/title-png.png
button-discord.png https://media.forgecdn.net/attachments/2347/51/button-discord-png.png
button-wiki.png https://media.forgecdn.net/attachments/2347/49/button-wiki-png.png
01-hero https://media.forgecdn.net/attachments/2346/861/01-hero-png.png
02-quick-start https://media.forgecdn.net/attachments/2346/862/02-quick-start-png.png
03-build-modes https://media.forgecdn.net/attachments/2346/863/03-build-modes-png.png
04-terrain https://media.forgecdn.net/attachments/2346/864/04-terrain-png.png
05-modifiers https://media.forgecdn.net/attachments/2346/865/05-modifiers-png.png
06-replace https://media.forgecdn.net/attachments/2346/866/06-replace-png.png
07-survival https://media.forgecdn.net/attachments/2346/867/07-survival-png.png
08-items https://media.forgecdn.net/attachments/2346/859/08-items-png.png
09-backpacks https://media.forgecdn.net/attachments/2346/860/09-backpacks-png.png
10-settings https://media.forgecdn.net/attachments/2346/870/10-settings-png.png
11-versions https://media.forgecdn.net/attachments/2346/871/11-versions-png.png
12-credits https://media.forgecdn.net/attachments/2346/872/12-credits-png.png
13-why-expanded https://media.forgecdn.net/attachments/2346/869/13-why-expanded-png.png
- (2026-12-07) User found card 07-survival still shows the removed breaking cooldown. Sent to worker bench: rewrite 07 for progressive breaking + fact-check all cards 01-13 and the template; user re-uploads changed cards, then swap URLs in the description.
- (2026-12-07) Card 07 check withdrawn: the user had looked at the old images; card 07 already describes progressive breaking.
