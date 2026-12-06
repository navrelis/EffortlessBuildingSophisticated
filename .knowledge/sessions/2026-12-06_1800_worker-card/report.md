# worker-card report (V4)
Changed: `release/curseforge-design/src/cards/13-why-expanded.html`, `out/13-why-expanded.png` (880x848, 87 KB, viewed: renders cleanly), `out/preview.png` (rebuilt), link line in `release/curseforge-description.md` and `release/curseforge-design/description.template.md` (below the hero image).
Number sources (docs/comparison/benchmark.md "Building: server time/network", "Client frames", "Feature checklist"; same in data/summary.md):
- Peak tick 30k place 48.2/33.0 vs 65.9/81.0 ms -> "33-48 vs 66-81"; 30k break 52.3/47.9 vs 80.7/89.0 -> "48-52 vs 81-89".
- Preview FPS 30k: place 345/44, 280/45; break 498/37, 287/43 -> 6.2x-13.5x, written "6-13x". Brief said 6-12x; benchmark's own summary says 6-12x for 8k-30k but 30k NeoForge break is 13.5x and 8k NeoForge break only 3.95x, so I limited the card to the 30k cube and "6-13x".
- 30k break network 51,630-52,391 B vs 647,191-647,366 B -> 52 KB vs 647 KB; client-visible 141 (NeoForge)/143 (Fabric) vs 565/797 ms.
- Checklist: Pyramid, Cone, Terrain Mound, line thickness fail for original; adventure mode 0 vs 64 placed; break-event cancel 0 vs 1,024.
- Versions 1.16.3-26.3 + loaders: release/curseforge-description.md hero alt/versions table. Security: CHANGELOG 7.0.0 "Security" entry (not in benchmark).
Open points:
- DROPPED: spawn protection (benchmark.md "What could not be measured": not covered). Added the measured break-event veto instead.
- Card footnote states it was measured with 6.0.0 vs 4.2 on 1.21.1 (benchmark says 7.0.0 preview numbers may differ).
- "1.16.3 to 26.3" instead of "26.x" (matches the hero card). Security line is from the changelog, not measured.
- The link is an image placeholder `IMAGE: out/13-why-expanded.png` in both files: the user must upload the png and paste the CurseForge URL (curseforge-description.md otherwise holds real forgecdn URLs).
- Card 13 is not "linked" to anything beyond being the image under the hero; no text link target exists.
Commits: 4eb3b7a0 (card), description link commit follows it. No background tasks.

## Corrections (lead message)
- Template hero/title alt + intro now match curseforge-description.md (Expanded 7.0.0, 20 modes).
- Old-id fix: "(from `effortlessbuildingremastered` and `sophisticatedbuilding`)" in curseforge-description.md and template; old ids confirmed by LegacyIds.java on mc/1.21.1 and the description's own line 15.
- Card: "8 extra build modes" Pyramid, Cone, Terrain Mound, Dome, Arch, Torus, Stairs, Spiral Staircase (lang en_us.json on mc/1.21.1; differences.md 2.1: original has 12 modes, Dome etc. unregistered). Only Pyramid/Cone/Terrain Mound/thickness were checked in the in-game checklist; the other 5 rest on the code comparison. Re-rendered 880x848, viewed.
