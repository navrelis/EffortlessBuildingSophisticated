# brand-art report
Commit 4732ddc3. Changed images: release/curseforge-header/title.png (+preview.png), release/curseforge-design/out/01-hero, 03-build-modes, 04-terrain, 12-credits, preview.png. Buttons unchanged (no name).
- header.ps1: 'REMASTERED' -> 'EXPANDED' (same font/palette/params); looked at title.png 1x.
- 01 hero: "Expanded", Version 6.1.0, foot "Based on ... Formerly Effortless Building Remastered and Sophisticated Building".
- 03: 20 modes (Dome, Torus, Arch, Stairs, Spiral Staircase added via tools/render.py, ports of the Java shapes), chip "Cylinder caps open or closed".
- 04: terrain renders now use docs/comparison/harness/proto.py (smooth, noise off); tile texts adjusted.
- 12 credits: "Expanded", chip "Formerly Effortless Building Remastered / Sophisticated Building".
Open: docs/art-final needed no change (logo has no name; only comments mention Remastered, left). Cards 02,05-11 have no name text, unchanged. Hero "Version 6.1.0" chip is my addition. Spiral render is a 1-turn, 8-layer sample. Not checked: Java output vs my Python ports beyond reading the code.
