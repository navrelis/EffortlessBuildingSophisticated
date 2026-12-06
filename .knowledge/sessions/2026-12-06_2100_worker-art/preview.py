"""Previews: py preview.py <textures dir> <out dir> [label]. Icons on Modern side-button tiles, items on a vanilla slot grey."""
import os, sys
from PIL import Image
T, OUT = sys.argv[1], sys.argv[2]
tag = sys.argv[3] if len(sys.argv) > 3 else 'new'
L = lambda n: Image.open(os.path.join(T, n)).convert('RGBA')
ic = L('gui/icons.png')
z = 4
sheet = Image.new('RGBA', (15 * 22 + 2, 6 * 22 + 2), (52, 70, 100, 255))
for r in range(6):
    for c in range(15):
        cell = ic.crop((c * 16, r * 16, c * 16 + 16, r * 16 + 16))
        if cell.getbbox():
            tile = Image.new('RGBA', (20, 20), (30, 38, 52, 235))
            sheet.alpha_composite(tile, (c * 22 + 2, r * 22 + 2)); sheet.alpha_composite(cell, (c * 22 + 4, r * 22 + 4))
sheet.resize((sheet.width * z, sheet.height * z), Image.NEAREST).save(os.path.join(OUT, tag + '_icons.png'))
sheet.resize((sheet.width * 2, sheet.height * 2), Image.NEAREST).save(os.path.join(OUT, tag + '_icons_scale2.png'))
names = ['building_upgrade_1', 'building_upgrade_2', 'building_upgrade_3', 'building_upgrade_4', 'building_upgrade_omega', 'reachupgrade1',
         'reachupgrade2', 'reachupgrade3', 'randomizerbag', 'goldenrandomizerbag', 'diamondrandomizerbag', 'omegarandomizerbag',
         'compressed_dirt', 'compressed_cobblestone', 'compressed_sand', 'compressed_cobbled_deepslate']
it = Image.new('RGBA', (16 * 18 + 2, 20), (139, 139, 139, 255))
for n, name in enumerate(names):
    it.alpha_composite(L('item/' + name + '.png'), (2 + n * 18, 2))
it.resize((it.width * 5, it.height * 5), Image.NEAREST).save(os.path.join(OUT, tag + '_items.png'))
m = Image.new('RGBA', (256, 192), (52, 70, 100, 255)); m.alpha_composite(L('gui/modifiers.png').crop((0, 0, 256, 192)))
m.resize((768, 576), Image.NEAREST).save(os.path.join(OUT, tag + '_modifiers.png'))
