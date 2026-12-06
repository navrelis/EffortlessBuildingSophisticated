"""py before_after_modes.py <before a.png> <after a.png> <out.png>: every changed glyph before | after at 8x, then the
full after row at 4x. Prints the changed cells."""
import sys
from PIL import Image, ImageDraw
NAMES = ['disabled', 'single', 'line', 'wall', 'floor', 'cube', 'diagonal line', 'diagonal wall', 'slope floor', 'stairs',
         'spiral staircase', 'circle', 'cylinder', 'dome', 'torus', 'sphere', 'arch', 'pyramid', 'cone', 'terrain mound']
BG = (20, 26, 36, 255)
b, a = Image.open(sys.argv[1]).convert('RGBA'), Image.open(sys.argv[2]).convert('RGBA')
cell = lambda im, n: im.crop((n * 16, 0, n * 16 + 16, 16))
changed = [n for n in range(20) if cell(b, n).tobytes() != cell(a, n).tobytes()]
print([NAMES[n] for n in changed])
per_row = 5
rows = (len(changed) + per_row - 1) // per_row
img = Image.new('RGBA', (1600, rows * 180 + 100), (11, 14, 20, 255))
draw = ImageDraw.Draw(img)
for k, n in enumerate(changed):
    x, y = (k % per_row) * 320, (k // per_row) * 180
    draw.text((x + 6, y + 4), NAMES[n] + ': before | after', fill=(242, 245, 250))
    for side, im in enumerate((b, a)):
        t = Image.new('RGBA', (18, 18), BG); t.alpha_composite(cell(im, n), (1, 1))
        img.paste(t.resize((144, 144), Image.NEAREST), (x + 6 + side * 152, y + 22))
row = Image.new('RGBA', (400, 20), BG)
for n in range(20):
    row.alpha_composite(cell(a, n), (n * 20 + 2, 2))
img.paste(row.resize((1600, 80), Image.NEAREST), (0, rows * 180 + 10))
img.convert('RGB').save(sys.argv[3])
