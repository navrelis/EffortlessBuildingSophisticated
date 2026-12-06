"""Old-vs-new contact sheet: py contact_sheet.py <new textures dir> <out.png>  (old art from old/, screenshots from screenshots/)."""
import os, sys
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__))
NEW, OUT = sys.argv[1], sys.argv[2]
OLD = os.path.join(HERE, 'old')
BG = (24, 28, 36)
L = lambda root, n: Image.open(os.path.join(root, n)).convert('RGBA')


def icons(root):
    ic = L(root, 'gui/icons.png')
    s = Image.new('RGBA', (15 * 22 + 2, 6 * 22 + 2), (52, 70, 100, 255))
    for r in range(6):
        for c in range(15):
            cell = ic.crop((c * 16, r * 16, c * 16 + 16, r * 16 + 16))
            if cell.getbbox():
                s.alpha_composite(Image.new('RGBA', (20, 20), (30, 38, 52, 235)), (c * 22 + 2, r * 22 + 2))
                s.alpha_composite(cell, (c * 22 + 4, r * 22 + 4))
    return s.resize((s.width * 3, s.height * 3), Image.NEAREST)


ITEMS = ['building_upgrade_1', 'building_upgrade_2', 'building_upgrade_3', 'building_upgrade_4', 'building_upgrade_omega', 'reachupgrade1',
         'reachupgrade2', 'reachupgrade3', 'randomizerbag', 'goldenrandomizerbag', 'diamondrandomizerbag', 'omegarandomizerbag',
         'compressed_dirt', 'compressed_cobblestone', 'compressed_sand', 'compressed_cobbled_deepslate']


def items(root):
    s = Image.new('RGBA', (16 * 18 + 2, 20), (139, 139, 139, 255))
    for n, name in enumerate(ITEMS):
        s.alpha_composite(L(root, 'item/' + name + '.png'), (2 + n * 18, 2))
    return s.resize((s.width * 3, s.height * 3), Image.NEAREST)


def sheet(root, name, crop, z=2):
    s = Image.new('RGBA', (crop[2] - crop[0], crop[3] - crop[1]), (52, 70, 100, 255))
    s.alpha_composite(L(root, name).crop(crop))
    return s.resize((s.width * z, s.height * z), Image.NEAREST)


def shot(kind, name, crop):
    return Image.open(os.path.join(HERE, 'screenshots', kind, name + '.png')).convert('RGBA').crop(crop)


rows = [('gui/icons.png (side and option buttons, 3x, on Modern button tiles)', icons(OLD), icons(NEW)),
        ('item/*.png (3x, on a slot grey)', items(OLD), items(NEW)),
        ('gui/modifiers.png (2x)', sheet(OLD, 'gui/modifiers.png', (0, 0, 256, 192)), sheet(NEW, 'gui/modifiers.png', (0, 0, 256, 192))),
        ('gui/widgets.png buttons + indicators, gui/create_icons.png add / back, gui/building_icons.png (4x)',
         None, None)]
for label, name, crop in (('Wheel, Undo hovered (854x480, GUI scale 2)', 'wheel_variant-a-button', (0, 60, 854, 480)),
                          ('Wheel, Terrain Mound options', 'radial_terrain_options', (0, 60, 854, 480)),
                          ('Modifier screen', 'art_modifiers', (100, 0, 780, 420)),
                          ('Inventory', 'art_inventory', (247, 70, 607, 480)),
                          ('Randomizer Bag', 'randomizer_bag', (247, 102, 607, 378)),
                          ('Golden Randomizer Bag', 'golden_randomizer_bag', (247, 102, 607, 378)),
                          ('Diamond Randomizer Bag', 'diamond_randomizer_bag', (247, 68, 607, 412)),
                          ('Omega Randomizer Bag', 'omega_randomizer_bag', (247, 15, 607, 465))):
    rows.append((label, shot('old', name, crop), shot('new', name, crop)))


def small(root):
    s = Image.new('RGBA', (200, 84), (52, 70, 100, 255))
    s.alpha_composite(L(root, 'gui/widgets.png').crop((0, 0, 90, 24)), (2, 2))
    s.alpha_composite(L(root, 'gui/create_icons.png').crop((0, 0, 16, 16)), (96, 2))
    s.alpha_composite(L(root, 'gui/create_icons.png').crop((80, 160, 96, 176)), (114, 2))
    s.alpha_composite(L(root, 'gui/modifiers.png').crop((234, 0, 253, 27)), (134, 2))
    s.alpha_composite(L(root, 'gui/building_icons.png').crop((0, 0, 80, 80)).resize((40, 40), Image.NEAREST), (2, 32))
    return s.resize((s.width * 4, s.height * 4), Image.NEAREST)


rows[3] = (rows[3][0], small(OLD), small(NEW))
W = 40 + max(r[1].width + r[2].width for r in rows) + 30
H = 50 + sum(max(r[1].height, r[2].height) + 46 for r in rows)
out = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(out)
d.text((20, 14), 'Effortless Building Expanded - art old (left) vs new (right)', fill=(242, 245, 250))
y = 50
for label, a, b in rows:
    d.text((20, y), label, fill=(174, 182, 194)); y += 18
    out.paste(a, (20, y), a); out.paste(b, (20 + a.width + 30, y), b)
    y += max(a.height, b.height) + 28
out.save(OUT)
print(out.size)
