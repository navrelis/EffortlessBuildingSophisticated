# Wheel design review (7.0.0, mc/1.21.1, before the redesign; see before.png, 854x480 at GUI scale 2)

## Why it is cluttered
1. 20 modes share one ring of radius 30-65. A sector is 18 degrees: 9.4 px wide at the inner edge, 15.4 px at the icon
   radius (49), 20.4 px at the outer edge. The icons are 16 px, so an icon is wider than its sector and touches or
   overlaps both neighbours (with 15 modes a sector is 20.5 px at the icon radius, and the icons fit).
2. No grouping. The five categories are only a 1 px coloured line on the inner edge; sectors are separated by hairlines
   (0.9 degrees), so the ring reads as one band of 20 touching shapes.
3. The hovered mode's name is drawn outside the ring at radius 75, over the lower icons and, on the sides, into the
   side buttons (their minimum distance is 85).
4. 10 left buttons and up to 4 labelled option rows sit in two blocks of flat 50 % grey squares, the same weight as the
   ring; the watermark "Effortless Building Expanded" and the power level add two more text lines.
5. The centre of the ring (60 px) is empty; the only text feedback is outside.

## Why the mode icons look bad
1. Scale/spacing: 16 px icons in 15.4 px sectors (above); bounding boxes of the mode icons are 10-16 px wide and
   11-16 px high with different baselines, so they neither align nor keep a gap.
2. Three art styles in one ring: the 6.x set (grey shaded isometric solids, 3-7 colours), the 7.0.0 additions
   (Arch, Torus, Spiral Staircase, Stairs: thick 1 px black outline, flat hatching, drawn front-on) and Terrain Mound
   (brown/green, the only coloured mode icon).
3. Inconsistent pixel grid: isometric icons use 2:1 lines, the 7.0.0 icons 1:1 steps and front views.
4. Contrast: light grey icons on a 50 % black sector are fine, but the hover colour is light blue (0.6, 0.8, 1) at 60 %,
   on which the white/grey icons lose their edges; the selected colour is nearly the same blue as the hover colour.
5. Position: icon x/y are cast with (int), which rounds towards zero, so icons left of / above the centre sit up to
   1 px off compared with their mirror partners.
6. Not a problem: filtering. The atlas is drawn 1:1 with nearest filtering at integer GUI scales; there is no blur.
