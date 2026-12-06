# logo-fable: logo background fix + lime/amber variants
Problem (old plum logo_400, 80px grid): the "glow" is just two PIL ellipses (r=34 #2a2236, r=24 #352b45) on #1d1826.
The steps are tiny (contrast 1.1-1.2), the outer band is 10px wide while the inner disc is almost fully hidden by the blocks,
so it only shows as uneven slivers (a crescent left of the gold pillar, a wedge between the pillars). Reads as a smudge, not a ring.
No dithering or off-centre issue: the ellipses are symmetric about 39.5.
Fix: docs/art-final/logo/logo.py (logo part of art-fable art.py, foreground code copied unchanged). Backdrop = 5 concentric rings
of equal width (6px@80, 5px@64) from pixel-centre distance, bright edge -> dark centre so the drawing keeps contrast; dark 1px outline kept.
Lime: outline #123004, rings #72d41e #5fbc16 #4ca410 #3a8c0a #2a7406 (cyan #6ef5ff vs inner rings 2.4-4.5).
Amber: outline #3e1402, rings #f48a12 #e2740e #cf5f0a #bb4c08 #a63c06 (gold #f7cb3e vs inner rings 2.6-4.2).
Recommend lime: the translucent cyan preview stays glass-blue-green on lime but turns brown on amber, and lime/gold separate better at 32px.
Evidence: `py logo.py variants` -> files written; old mode vs docs/art-final/logo/{logo_400,icon_64}.png: difference bbox None (pixel-exact).
Files: docs/art-final/logo/logo.py, logo/variants/{lime,amber}/{logo_400,icon_128,icon_64}.png, logo/variants/compare.png, README.md.
Open: docs/art-final/logo/*.png and preview.png not overwritten (lead asks user first). The ghost fill is translucent by design, so its
mixed colour follows the background (foreground code untouched). art.py in the shared notes is not changed; logo.py is the new source.
No background tasks left running (one stray find stopped early).

# logo-fable task 2: lime made live (commit 63112c2d)
Changed: docs/art-final/logo/{logo_400,icon_128,icon_64}.png = lime (diff vs variants/lime: bbox None), preview.png logo slots
(16,320 / 432,320 / 576,320, found by pixel match) repainted, logo.py: no argument writes live lime + preview, with a dir writes variants;
README: live = lime, plum only in git history. Checked preview.png visually.
