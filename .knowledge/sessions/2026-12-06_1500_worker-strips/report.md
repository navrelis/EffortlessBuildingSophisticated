# worker-strips
Task: wiki pages + strips for 7.0.0 modes and changed behaviour. Base: 74cbc614 (site/ and docs/wiki exist only on this lineage, not on mc/1.21.1).
Changed: site/build.py (STRIPS: Circular modes + Dome, Torus; new section "Arch, stairs and spiral" with Arch, Stairs, Spiral Staircase); docs/wiki/{Survival-Rules,Configuration,FAQ,Features,Player-Settings-and-HUD}.md.
- 7.0.0 modes: Dome, Torus, Arch, Stairs, Spiral Staircase (+ Cylinder Top and Bottom). Page text for them already existed in Build-Modes.md; strips were missing. Renders mode_dome/torus/arch/stairs/spiral_staircase already exist in release/curseforge-design tools/render.py, no new images needed. Commit 1.
- Cooldown text removed everywhere; progressive breaking (progress bar, left-click cancels, stop conditions, BreakPacing keys), new defaults (1.5 / 0.01 / 6), presets, Admin.configPermissionLevel, Server Settings screen + /ebr config, x-ray break outline documented. Commit da6e3ff4.
- Evidence: py site/build.py -> "links ok (787 internal links and assets checked)", "built 15 pages + 404"; grep -i cooldown in docs/wiki, site/src, build.py and site/dist = 0.
Open points:
- Edited docs/wiki (outside site/**): the site renders those files, no way to remove the cooldown text otherwise.
- Power-Level-and-Reach.md still shows the Hardcore (6.0) limits as the table; the default preset Balanced has other limits (noted only in Configuration). Not changed.
- No screenshot of the HUD bar / Server Settings screen (none available); text only. Unverified in game: "stops after ~5 s too far" and food level 2 taken from BreakPacing constants.
- Cancel is left-click (CancelBreakPacket from BuilderChain.onLeftClick); the lang hint still says Right-click to cancel.
- Not deployed.
