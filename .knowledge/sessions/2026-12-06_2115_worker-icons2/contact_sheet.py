"""py contact_sheet.py <screenshots dir> <out.png> [variants]: per variant the smoke shots (wheel with Undo hovered and the
Cube options, Terrain Mound and Cylinder options, modifier screen buttons) and its icon sheet enlarged 3x."""
import os, sys
from PIL import Image, ImageDraw
H = os.path.dirname(os.path.abspath(__file__))
shots, out = sys.argv[1], sys.argv[2]
variants = sys.argv[3] if len(sys.argv) > 3 else 'abcd'
NAMES = {'a': 'A  Iso ink: shaded faces, ink outline', 'b': 'B  Soft gradient: highlight edge, soft shadow',
         'c': 'C  Flat shadow: bold flats, hard drop shadow', 'd': 'D  Pixel bevel: vanilla-like highlights and shades'}
rows = []
for v in variants:
    s = lambda n: Image.open(os.path.join(shots, 'icons_%s_%s.png' % (v, n))).convert('RGB')
    undo = s('undo').crop((0, 110, 854, 400))
    terrain = s('terrain').crop((600, 130, 854, 420))
    cyl = s('cylinder').crop((600, 110, 854, 400))
    wid = s('widgets').crop((200, 240, 660, 370))
    sheet = Image.open(os.path.join(H, 'sheet-%s.png' % v)).convert('RGB')
    sheet = sheet.resize((sheet.width * 3 // 4, sheet.height * 3 // 4), Image.NEAREST)
    w = max(undo.width + terrain.width + cyl.width + 16, sheet.width + wid.width + 8)
    row = Image.new('RGB', (w, 24 + 290 + 8 + max(sheet.height, wid.height) + 16), (11, 14, 20))
    ImageDraw.Draw(row).text((6, 6), NAMES[v], fill=(242, 245, 250))
    x = 0
    for im in (undo, terrain, cyl):
        row.paste(im, (x, 24)); x += im.width + 8
    row.paste(sheet, (0, 24 + 298)); row.paste(wid, (sheet.width + 8, 24 + 298))
    rows.append(row)
img = Image.new('RGB', (max(r.width for r in rows), sum(r.height for r in rows)), (11, 14, 20))
y = 0
for r in rows:
    img.paste(r, (0, y)); y += r.height
img.save(out)
