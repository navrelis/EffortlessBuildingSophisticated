"""Isometric pixel renders for the CurseForge cards, in the art language of the logo.
Uses the logo's own cube code (docs/art-final/logo/logo.py: stone bricks, gold block, cyan ghost)
plus a few own block patterns. Nothing from Minecraft is read. Gold = a clicked point, cyan = preview/copy.
py tools/render.py  ->  build/renders/*.png"""
import os, sys, math
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, '..', '..', '..'))
sys.path.insert(0, os.path.join(ROOT, 'docs', 'art-final', 'logo'))
sys.path.insert(0, os.path.join(ROOT, 'docs', 'comparison', 'harness'))
import proto  # noqa: E402  (the same block sets as TerrainMound.java)
from logo import Pal, Grid, cube, cube_px, noise, t_stone, t_gold, CYAN  # noqa: E402

OUT = os.path.join(HERE, '..', 'build', 'renders')

GRASS = Pal('#d6f58a #a4e24e #7acb30 #58a822 #3f861a #2b6412', '#123004')
DIRT = Pal('#d9a877 #b98458 #96653f #7a4f30 #5e3b23 #432a18', '#2a1608')
PLANK = Pal('#f6dc98 #e2bc6c #c79c4c #a67d3a #83602b #5f451d', '#33220c')
BRICK = Pal('#f6b09a #e0806a #c65c48 #a44434 #7f3126 #5a2019', '#2e0e0a')


def t_grass(f, i, j, s):
    if f == 'top':
        n = noise(i, j, 5)
        return GRASS, 0 if n > .8 else 2 if n < .3 else 1
    band = max(1, s // 4)
    if j < band or (j == band and noise(i, 0, 7) < .5):
        return GRASS, 1 if noise(i, j, 9) < .6 else 2
    return t_dirt(f, i, j, s)


def t_dirt(f, i, j, s):
    n = noise(i, j, 11)
    return DIRT, 0 if n > .9 else 2 if n < .3 else 1


def t_plank(f, i, j, s):
    h = max(2, s // 2)
    if j % h == h - 1:
        return PLANK, 3
    if j % h == 0:
        return PLANK, 0
    return PLANK, 2 if noise(i, j, 13) < .25 else 1


def t_brick(f, i, j, s):
    return BRICK, t_stone(f, i, j, s)[1]


TEX = {'stone': t_stone, 'gold': t_gold, 'grass': t_grass, 'dirt': t_dirt, 'plank': t_plank, 'brick': t_brick}
_cache = {}


def sprite(kind, s):
    """One block as a (2s+2) px sprite: textured cube with the logo's dark outline, a cyan ghost,
    or 'plane' (only the +x face, translucent: a mirror plane cell)."""
    key = (kind, s)
    if key in _cache:
        return _cache[key]
    n = 2 * s + 2
    if kind in TEX:
        g = Grid(n)
        cube(g, s + 1, 1, s, TEX[kind])
        im = g.outline().img()
    else:
        im = Image.new('RGBA', (n, n), (0, 0, 0, 0))
        px = {(dx, dy): f for dx, dy, f, i, j in cube_px(s)}
        if kind == 'plane':
            px = {p: f for p, f in px.items() if f == 'right'}
        tint = {'top': (140, 240, 255, 110), 'left': (95, 205, 235, 95), 'right': (65, 165, 205, 95)}
        for (dx, dy), f in px.items():
            rim = any((dx + a, dy + b) not in px for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            seam = not rim and any(px[(dx + a, dy + b)] != f for a, b in ((1, 0), (0, 1)))
            if kind == 'plane':
                col = (110, 245, 255, 150 if rim else 70)
            else:
                col = CYAN if rim else (185, 250, 255, 175) if seam else tint[f]
            im.putpixel((s + 1 + dx, 1 + dy), col)
    _cache[key] = im
    return im


def scene(blocks, s=6, scale=2):
    """blocks: (x, y, z, kind); x runs right-down, y left-down, z up. Painted back to front."""
    pos = [((x - y) * s, (x + y) * s // 2 - z * s) for x, y, z, k in blocks]
    x0, y0 = min(p[0] for p in pos) - s - 1, min(p[1] for p in pos) - 1
    w, h = max(p[0] for p in pos) + s + 1 - x0, max(p[1] for p in pos) + 2 * s + 1 - y0
    im = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    order = sorted(range(len(blocks)), key=lambda n: (blocks[n][0] + blocks[n][1] + blocks[n][2]
                                                      + (.5 if blocks[n][3] == 'plane' else 0), blocks[n][2]))
    for n in order:
        im.alpha_composite(sprite(blocks[n][3], s), (pos[n][0] - s - 1 - x0, pos[n][1] - 1 - y0))
    return im.resize((w * scale, h * scale), Image.NEAREST)


def mark(cells, gold, kind='stone'):
    """cells -> blocks, with the clicked points drawn as gold."""
    return [(x, y, z, 'gold' if (x, y, z) in gold else kind) for x, y, z in cells]


def disc(r, c=3):
    return [(x, y) for x in range(2 * c + 1) for y in range(2 * c + 1) if (x - c) ** 2 + (y - c) ** 2 <= r * r]


def line3(a, b):
    n = max(abs(b[k] - a[k]) for k in range(3))
    return sorted({tuple(round(a[k] + (b[k] - a[k]) * t / n) for k in range(3)) for t in range(n + 1)})


# ---------------------------------------------------------------- the 20 build modes
def modes():
    m = {}
    m['line'] = mark([(x, 0, 0) for x in range(5)], {(0, 0, 0), (4, 0, 0)})
    m['wall'] = mark([(x, 0, z) for x in range(4) for z in range(3)], {(0, 0, 0), (3, 0, 2)})
    m['floor'] = mark([(x, y, 0) for x in range(4) for y in range(3)], {(0, 0, 0), (3, 2, 0)})
    m['cube'] = mark([(x, y, z) for x in range(3) for y in range(3) for z in range(3)],
                     {(2, 0, 0), (0, 2, 0), (0, 2, 2)})
    m['diagonal_line'] = mark(line3((0, 4, 0), (3, 0, 2)), {(0, 4, 0), (3, 0, 2)})
    base = line3((0, 3, 0), (4, 0, 0))
    m['diagonal_wall'] = mark([(x, y, z) for x, y, _ in base for z in range(3)], {(0, 3, 0), (4, 0, 0), (4, 0, 2)})
    m['slope_floor'] = mark([(x, y, z) for x in range(5) for y in range(3) for z in range(round(x / 2) + 1)],
                            {(0, 2, 0), (4, 0, 2), (4, 2, 2)})
    m['circle'] = mark([(x, y, 0) for x, y in disc(2.3, 2)], {(2, 2, 0), (4, 2, 0)})
    m['cylinder'] = mark([(x, y, z) for x, y in disc(2.3, 2) for z in range(3)], {(2, 2, 2), (4, 2, 2)})
    m['sphere'] = mark([(x, y, z) for x in range(5) for y in range(5) for z in range(5)
                        if (x - 2) ** 2 + (y - 2) ** 2 + (z - 2) ** 2 <= 2.3 ** 2], {(2, 2, 4)})
    m['pyramid'] = mark([(x, y, z) for z in range(3) for x in range(z, 5 - z) for y in range(z, 5 - z)], {(2, 2, 2)})
    m['cone'] = mark([(x, y, z) for z in range(3) for x, y in disc(2.3 - z * .9, 2)], {(2, 2, 2)})
    m['dome'] = mark([(x, y, z) for x in range(5) for y in range(5) for z in range(3)
                      if ((x - 2) ** 2 + (y - 2) ** 2 + z * z) / 2.4 ** 2 < 1], {(2, 2, 2), (4, 2, 0)})
    m['torus'] = mark([(x, y, z) for x in range(9) for y in range(9) for z in range(3)
                       if (math.hypot(x - 4, y - 4) - 3) ** 2 + (z - 1) ** 2 < 1.4 ** 2], {(7, 4, 1), (4, 7, 1)})

    def ins(x, z):
        return 0 <= z <= 3 and ((x - 3) / 3.4) ** 2 + (z / 3.4) ** 2 < 1
    arch = [(x, y, z) for x in range(7) for z in range(4)
            if ins(x, z) and not (ins(x - 1, z) and ins(x + 1, z) and (z == 0 or ins(x, z - 1)) and ins(x, z + 1))
            for y in range(3)]
    m['arch'] = mark(arch, {(0, 1, 0), (6, 1, 0), (3, 1, 3)})
    m['stairs'] = mark([(x, y, z) for x in range(5) for y in range(3) for z in range(max(0, (x + 1) * 3 // 5 - 1) + 1)],
                       {(0, 2, 0), (4, 0, 0), (4, 0, 2)})
    turn, hgt = 8, 8
    spiral = []
    for x in range(5):
        for y in range(5):
            a, b = (x - 2) / 2.4, (y - 2) / 2.4
            if a * a + b * b >= 1:
                continue
            if math.hypot(x - 2, y - 2) <= .75:
                spiral += [(x, y, z) for z in range(hgt)]
                continue
            ang = math.atan2(b, a) % (2 * math.pi)
            spiral += [(x, y, z) for z in range(min(turn - 1, int(ang / (2 * math.pi) * turn)), hgt, turn)]
    m['spiral_staircase'] = mark(spiral, {(2, 2, 7), (4, 2, 0)})
    m['terrain_mound'] = terrain('mound', 2, 2.6)
    out = {k: scene(v, 6, 2) for k, v in m.items()}
    out['disable'] = scene([(0, 0, 0, 'grass')], 6, 3)
    out['single'] = scene([(0, 0, 0, 'gold')], 6, 3)
    return out


# ---------------------------------------------------------------- terrain shapes (illustrations)
def terrain(shape, c=5, amp=None):
    """The mod's smooth terrain shapes (docs/comparison/harness/proto.py = TerrainMound.java), c = radius, amp = height."""
    h = round(amp or c * .8)
    blocks = proto.terrain(0, 0, 0, 2 * c, 2 * c, h, shape, noise=False)
    top = {}
    for x, y, z in blocks:
        top[(x, z)] = max(top.get((x, z), -1), y)
    return [(x, z, y, 'grass' if y == top[(x, z)] else 'dirt') for x, y, z in blocks]


# ---------------------------------------------------------------- modifiers
def floor(xs, ys):
    return [(x, y, -1, 'grass') for x in xs for y in ys]


def mirror():
    half = [(0, 0, z) for z in range(4)] + [(x, 0, 3) for x in range(1, 3)]
    b = floor(range(-1, 7), range(-1, 2)) + mark(half, {(2, 0, 3)})
    b += [(5 - x, y, z, 'ghost') for x, y, z in half]
    b += [(2, y, z, 'plane') for y in (-1, 0, 1) for z in range(5)]
    return b


def array():
    piece = [(0, 0, 0), (0, 0, 1), (0, 0, 2)]
    b = floor(range(-1, 8), range(-1, 2)) + mark(piece, {(0, 0, 2)})
    for n in range(1, 4):
        b += [(x + 2 * n, y, z, 'ghost') for x, y, z in piece]
    return b


def radial():
    arm = [(1, 0, 0), (2, 0, 0), (2, 0, 1), (2, 1, 0)]
    b = [q for q in floor(range(-2, 3), range(-2, 3)) if q[:2] != (0, 0)] + [(0, 0, -1, 'plank')]
    b += mark(arm, {(2, 0, 1)})
    cur = arm
    for n in range(3):
        cur = [(-y, x, z) for x, y, z in cur]
        b += [(x, y, z, 'ghost') for x, y, z in cur]
    return b


# ---------------------------------------------------------------- replace modes
def replace():
    old = {(0, 0): 'brick', (1, 0): 'brick', (2, 0): 'brick', (1, 1): 'brick', (0, 1): 'brick',
           (3, 0): 'plank', (4, 0): 'plank', (4, 1): 'plank', (3, 1): 'plank', (4, 2): 'plank'}
    area = [(x, z) for x in range(5) for z in range(3)]
    rule = {
        'before': lambda k: k,
        'only_air': lambda k: k or 'stone',
        'blocks_and_air': lambda k: 'stone',
        'only_blocks': lambda k: 'stone' if k else None,
        'offhand': lambda k: 'stone' if k == 'plank' else k,
    }
    out = {}
    for name, fn in rule.items():
        b = [(x, 0, z, fn(old.get((x, z)))) for x, z in area]
        out[name] = scene([q for q in b if q[3]], 6, 3)
    return out


def hero():
    b = [(x, y, -1, 'grass') for x in range(10) for y in range(4)]
    b += [(x, 1, z, 'stone') for x in range(5) for z in range(3)]
    b += [(4, 1, 3, 'gold'), (0, 1, 3, 'stone'), (2, 1, 3, 'stone')]
    b += [(x, 1, z, 'ghost') for x in range(5, 9) for z in range(3)]
    b += [(6, 1, 3, 'ghost'), (8, 1, 3, 'ghost')]
    return scene(b, 8, 3)


def main():
    os.makedirs(OUT, exist_ok=True)
    pics = {'mode_' + k: v for k, v in modes().items()}
    for s in ('mound', 'slope', 'flat', 'mountain', 'wall'):
        pics['terrain_' + s] = scene(terrain(s), 4, 2)
    pics['mod_mirror'] = scene(mirror(), 6, 3)
    pics['mod_array'] = scene(array(), 6, 3)
    pics['mod_radial'] = scene(radial(), 6, 3)
    pics.update({'replace_' + k: v for k, v in replace().items()})
    pics['hero'] = hero()
    # 7.1.0 wheel mode icons (variant A, colour): one 16x16 cell per mode in BuildModeEnum order, scaled 3x
    sheet = Image.open(os.path.join(HERE, '..', 'src', 'wheel_mode_icons_a.png')).convert('RGBA')
    order = ('disable single line wall floor cube diagonal_line diagonal_wall slope_floor stairs spiral_staircase circle cylinder '
             'dome torus sphere arch pyramid cone terrain_mound').split()
    for i, k in enumerate(order):
        pics['icon_' + k] = sheet.crop((i * 16, 0, i * 16 + 16, 16)).resize((48, 48), Image.NEAREST)
    for k in ('stone', 'gold', 'ghost', 'grass', 'plank', 'brick'):
        pics['block_' + k] = scene([(0, 0, 0, k)], 8, 3)
    for name, im in pics.items():
        im.save(os.path.join(OUT, name + '.png'))
    # contact sheet for a quick look
    W = 1200
    x = y = rowh = 0
    sheet = Image.new('RGBA', (W, 2400), (22, 34, 16, 255))
    for name, im in pics.items():
        if x + im.width > W:
            x, y, rowh = 0, y + rowh + 10, 0
        sheet.alpha_composite(im, (x, y))
        x, rowh = x + im.width + 10, max(rowh, im.height)
    sheet.crop((0, 0, W, y + rowh)).save(os.path.join(OUT, '..', 'renders-sheet.png'))


if __name__ == '__main__':
    main()
