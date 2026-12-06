"""py preview_bags.py -> preview-bags.png: current bags + candidate sets, 8x and in slot grids (2x, 1x) next to vanilla items."""
import os
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__))
L = lambda *p: Image.open(os.path.join(HERE, *p)).convert('RGBA')
ITEMS = ['randomizerbag', 'goldenrandomizerbag', 'diamondrandomizerbag', 'omegarandomizerbag']
VAN = [L('src', 'vanilla', n + '.png') for n in ('bundle', 'leather', 'gold_ingot', 'diamond', 'ender_pearl', 'iron_pickaxe')]
ROWS = [('CURRENT (6.0.0 art, in the mod now)', 'src/bag_current'),
        ('1  POUCH: drawstring pouch, tier cord with tassel, tier medallion', 'candidates/1-pouch'),
        ('2  SATCHEL: tier-coloured pointed flap, white clasp', 'candidates/2-satchel'),
        ('3  SACK: tier-coloured cloth, blocks peeking out, white die', 'candidates/3-sack'),
        ('4  MODERN v1 (commit 305c2baf, reverted): tier band + white cube', 'src/bag_305')]
BG, TXT = (24, 28, 36), (242, 245, 250)


def slots(items, z, dark):
    """Inventory slots, 18 px pitch: vanilla light (grey 139, bevel) or the mod's dark bag screen (#0F141D on #1A2130)."""
    s = Image.new('RGBA', (len(items) * 18, 18), ((26, 33, 48) if dark else (198, 198, 198)) + (255,))
    d = ImageDraw.Draw(s)
    for n, it in enumerate(items):
        x = n * 18
        if dark:
            d.rectangle([x + 1, 1, x + 16, 16], fill=(15, 20, 29, 255))
        else:
            d.rectangle([x, 0, x + 16, 16], fill=(55, 55, 55, 255))
            d.rectangle([x + 1, 1, x + 17, 17], fill=(255, 255, 255, 255))
            d.rectangle([x + 1, 1, x + 16, 16], fill=(139, 139, 139, 255))
        s.alpha_composite(it, (x + 1, 1))
    return s.resize((s.width * z, s.height * z), Image.NEAREST)


def big(items, z=8):
    s = Image.new('RGBA', (len(items) * 20, 20), (139, 139, 139, 255))
    s = Image.new('RGBA', (len(items) * 20, 20), (139, 139, 139, 255))
    for n, it in enumerate(items):
        s.alpha_composite(it, (2 + n * 20, 2))
    return s.resize((s.width * z, s.height * z), Image.NEAREST)


W, RH = 10 + 640 + 16 + 360 + 10, 18 + 160 + 14
out = Image.new('RGBA', (W, 10 + 18 + RH * len(ROWS)), BG + (255,))
d = ImageDraw.Draw(out)
d.text((10, 8), 'Randomizer bags: leather, golden, diamond, omega.  Left 8x.  Right: slots next to vanilla bundle, leather, gold ingot, '
       'diamond, ender pearl, pickaxe (2x light, 2x dark bag screen, 1x)', fill=TXT)
y = 28
for label, folder in ROWS:
    bags = [L(folder, n + '.png') for n in ITEMS]
    row = [VAN[0], bags[0], VAN[1], VAN[2], bags[1], VAN[3], bags[2], VAN[4], bags[3], VAN[5]]
    d.text((10, y), label, fill=TXT)
    out.alpha_composite(big(bags), (10, y + 18))
    x = 10 + 640 + 16
    out.alpha_composite(slots(row, 2, False), (x, y + 18))
    out.alpha_composite(slots(row, 2, True), (x, y + 18 + 44))
    out.alpha_composite(slots(row, 1, False), (x, y + 18 + 92))
    out.alpha_composite(slots(row, 1, True), (x + 190, y + 18 + 92))
    y += RH
out.save(os.path.join(HERE, 'preview-bags.png'))
