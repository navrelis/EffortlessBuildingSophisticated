"""py contact_sheet_modes.py <screenshots dir> <out.png>: per mode icon variant the wheel at GUI scale 2, scale 4 (shown at
half size and a full size cut) and on the smallest window, and its 20 glyphs enlarged 4x."""
import os, sys
from PIL import Image, ImageDraw
H = os.path.dirname(os.path.abspath(__file__))
shots, out = sys.argv[1], sys.argv[2]
NAMES = {'glyphs': 'Current flat glyphs', 'a': 'A  Colour: the whole solid in the category colour', 'b': 'B  White front, coloured top',
         'c': 'C  Steel body, coloured lit face (as button variant A)', 'd': 'D  White lit top, coloured body'}
rows = []
for v in NAMES:
    def wheel(setup, r, size=None):
        s = Image.open(os.path.join(shots, 'modes_%s_%s.png' % (v, setup))).convert('RGB')
        cx, cy = s.width // 2, s.height // 2
        t = s.crop((cx - r, cy - r, cx + r, cy + r))
        return t.resize((size, size), Image.LANCZOS) if size else t
    tiles = [wheel('hover', 170), wheel('scale4', 340, 340), wheel('small', 170)]
    full = Image.open(os.path.join(shots, 'modes_%s_scale4.png' % v)).convert('RGB').crop((960, 200, 1340, 540))
    row = Image.new('RGB', (1600, 24 + 340 + (88 if v != 'glyphs' else 0)), (11, 14, 20))
    ImageDraw.Draw(row).text((6, 6), NAMES[v] + '   (GUI scale 2 | scale 4 at half size | 640x480 window | scale 4 cut at full size)', fill=(242, 245, 250))
    for n, t in enumerate(tiles + [full]):
        row.paste(t, (n * 348, 24))
    if v != 'glyphs':
        row.paste(Image.open(os.path.join(H, 'modes-%s.png' % v)).convert('RGB'), (0, 24 + 344))
    rows.append(row)
img = Image.new('RGB', (1600, sum(r.height for r in rows)), (11, 14, 20))
y = 0
for r in rows:
    img.paste(r, (0, y)); y += r.height
img.save(out)
