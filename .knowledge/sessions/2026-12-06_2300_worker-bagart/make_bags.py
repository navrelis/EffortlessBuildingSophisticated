"""Randomizer bag item candidates (Modern style, shaded variant A: lit top-left, ink outline, tier colours).
py make_bags.py  -> candidates/<set>/<item>.png (16x16). Nothing is written to the mod's textures."""
import os
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__))
INK = (11, 14, 20)
WHITE = (242, 245, 250)
ITEMS = {'leather': 'randomizerbag', 'gold': 'goldenrandomizerbag', 'diamond': 'diamondrandomizerbag', 'omega': 'omegarandomizerbag'}
# tier accent: light, mid, dark
TIER = {'leather': ((244, 232, 200), (212, 190, 142), (140, 118, 78)),
        'gold': ((255, 240, 140), (250, 206, 62), (172, 116, 22)),
        'diamond': ((184, 255, 246), (63, 216, 204), (24, 134, 136)),
        'omega': ((255, 190, 226), (255, 92, 192), (156, 38, 122))}
LEATHER = ((204, 146, 96), (156, 102, 62), (106, 66, 40))
OMEGA_BODY = ((134, 96, 168), (88, 58, 120), (52, 32, 76))
# tier-coloured cloth for set 3
CLOTH = {'leather': LEATHER, 'gold': ((255, 226, 96), (226, 168, 40), (158, 100, 20)),
         'diamond': ((132, 244, 232), (44, 186, 178), (20, 118, 124)), 'omega': OMEGA_BODY}
BLOCKS = {'G': (126, 212, 128), 'g': (70, 150, 78), 'S': (176, 180, 188), 's': (116, 122, 134), 'Y': (225, 190, 118), 'y': (168, 128, 70)}

# o ink, L/l/m body light/mid/dark, H/h/d tier light/mid/dark, W white, * omega-only sparkle
POUCH = [  # 1: drawstring pouch, tier cord with a hanging tassel, tier medallion
    '................',
    '.*...ooo.ooo....',
    '....oLloolmmo...',
    '....oLlllllmo.*.',
    '....oHHHhhhdoo..',
    '....odhhhhddoHo.',
    '...oLLlllllmoho.',
    '..oLLLllllllodo.',
    '..oLLlldddlllmo.',
    '.oLLlldHHhdllmo.',
    '.oLllldHWhdllmo.',
    '.oLllldhhhdlmmo.',
    '.ollllldddlmmmo.',
    '..ollllllmmmmo..',
    '...oooooooooo...',
    '................']
SATCHEL = [  # 2: shoulder bag, tier-coloured pointed flap, white clasp, leather strap
    '................',
    '.*...oooooo.....',
    '....oLllllmo..*.',
    '...olo....omo...',
    '..oooooooooooo..',
    '.oHHHHHHHhhhhdo.',
    '.oHHhhhhhhhhhdo.',
    '.oLohhhhhhhdomo.',
    '.oLlohhhhhdolmo.',
    '.oLlloHWWdollmo.',
    '.oLllloWWolllmo.',
    '.oLlllloolllmmo.',
    '.ollllllllmmmmo.',
    '..ollllmmmmmmo..',
    '...oooooooooo...',
    '................']
SACK = [  # 3: open sack in tier cloth, three blocks peeking out, tier rim, white die (4 pips)
    '.*....oooo....*.',
    '..ooooYYyoooo...',
    '..oGGgoYyoSSso..',
    '..oGggoyyoSsso..',
    '..oHHHHhhhhhdo..',
    '..oohhhhhhddoo..',
    '...oLLlllllmo...',
    '..oLLWWWWWllmo..',
    '.oLLlWoWoWllmmo.',
    '.oLllWWWWWlllmo.',
    '.oLllWoWoWllmmo.',
    '.oLllWWWWWllmmo.',
    '.ollllllllmmmmo.',
    '..ollllmmmmmmo..',
    '...oooooooooo...',
    '................']
SETS = {'1-pouch': POUCH, '2-satchel': SATCHEL, '3-sack': SACK}


def paint(rows, tier, cloth):
    assert len(rows) == 16 and all(len(r) == 16 for r in rows), rows
    body = cloth[tier] if cloth else (OMEGA_BODY if tier == 'omega' else LEATHER)
    hi, mid, lo = TIER[tier]
    pal = dict(BLOCKS, o=INK, L=body[0], l=body[1], m=body[2], H=hi, h=mid, d=lo, W=WHITE)
    if tier == 'omega':
        pal['*'] = hi
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in pal:
                img.putpixel((x, y), pal[ch] + (255,))
    return img


if __name__ == '__main__':
    for name, rows in SETS.items():
        d = os.path.join(HERE, 'candidates', name)
        os.makedirs(d, exist_ok=True)
        for tier, item in ITEMS.items():
            paint(rows, tier, CLOTH if name == '3-sack' else None).save(os.path.join(d, item + '.png'))
