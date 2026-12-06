"""Effortless Building Remastered logo: the art-fable v4 gate, redrawn on a choice of backdrops.
The foreground (blocks, cyan preview, sparkle) is copied unchanged from the art-fable generator (art.py).
py logo.py
  the live lime logo: docs/art-final/logo/logo_400.png (80px drawing at 5x), icon_128.png (64px at 2x),
  icon_64.png (native 64px), and the logo slots of docs/art-final/preview.png.
py logo.py docs/art-final/logo/variants
  {lime,amber}/ in the same three sizes plus compare.png (old plum vs lime vs amber).
logo(G, 'plum', old=True) reproduces the old plum logo pixel for pixel."""
import sys, os, math
from PIL import Image, ImageDraw, ImageFont


def rgb(h, a=255):
    h = h.lstrip('#')
    return (int(h[:2], 16), int(h[2:4], 16), int(h[4:], 16), a)


class Pal:
    def __init__(self, shades, edge, outlined=True):
        self.s = [rgb(x) for x in shades.split()]
        self.edge = rgb(edge)
        self.outlined = outlined

    def at(self, i):
        return self.s[min(len(self.s) - 1, max(0, i))]


STONE = Pal('#ecece6 #cfcfc8 #b0b0a9 #90908a #70706b #50504c', '#222225')
GOLD = Pal('#fffcd6 #fff272 #f7cb3e #e2a828 #b47b19 #7c510c', '#3a2405')


def noise(x, y, k=0):
    n = (x * 73856093) ^ (y * 19349663) ^ (k * 83492791)
    n = (n ^ (n >> 13)) * 1274126177 & 0xffffffff
    return ((n ^ (n >> 16)) & 0xffff) / 65535


class Grid:
    def __init__(self, n=16):
        self.n = n
        self.c = {}

    def put(self, x, y, pal, shade):
        if 0 <= x < self.n and 0 <= y < self.n:
            self.c[(x, y)] = (pal.at(shade), pal)

    def outline(self):
        new = {}
        for y in range(self.n):
            for x in range(self.n):
                if (x, y) in self.c:
                    continue
                e = [self.c[p][1].edge for p in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1))
                     if p in self.c and self.c[p][1] is not None and self.c[p][1].outlined]
                if e:
                    new[(x, y)] = (min(e, key=lambda q: q[0] + q[1] + q[2]), None)
        self.c.update(new)
        return self

    def img(self):
        im = Image.new('RGBA', (self.n, self.n), (0, 0, 0, 0))
        for (x, y), (col, _) in self.c.items():
            im.putpixel((x, y), col)
        return im


def cube_px(s):
    out = []
    for dy in range(2 * s):
        for dx in range(-s, s):
            px, py = dx + .5, dy + .5
            if abs(px) / 2 <= py <= s - abs(px) / 2:
                f, i, j = 'top', py + px / 2, py - px / 2
            elif px < 0 and s + px / 2 <= py <= 2 * s + px / 2:
                f, i, j = 'left', px + s, py - s - px / 2
            elif px > 0 and s - px / 2 <= py <= 2 * s - px / 2:
                f, i, j = 'right', px, py - s + px / 2
            else:
                continue
            out.append((dx, dy, f, min(s - 1, int(i)), min(s - 1, int(j))))
    return out


DROP = {'top': 0, 'left': 1, 'right': 2}


def cube(g, ox, oy, s, tex):
    for dx, dy, f, i, j in cube_px(s):
        pal, sh = tex(f, i, j, s)
        g.put(ox + dx, oy + dy, pal, sh + DROP[f])


def t_stone(f, i, j, s):
    if s == 4 and f != 'top':
        return STONE, 3 if (j == 2 or (j < 2 and i == 2) or (j == 3 and i == 0)) else 1 if i or j else 0
    h = max(2, s // 2)
    off = h // 2 if (j // h) % 2 and f != 'top' else 0
    a, b = (i + off) % h, j % h
    if s >= 6 and (a == h - 1 or b == h - 1):
        return STONE, 4
    if a == 0 or b == 0:
        return STONE, 0
    return STONE, 2 if noise(i, j, 3) < .22 else 1


def t_gold(f, i, j, s):
    if i == 0 or j == 0:
        return GOLD, 0
    if s >= 6 and (i == s - 1 or j == s - 1):
        return GOLD, 3
    if s >= 8 and f == 'top' and abs(i - j) <= 1 and 2 <= i <= s - 3:
        return GOLD, 0
    if s >= 8 and (i == 1 or j == 1):
        return GOLD, 1
    return GOLD, 2 if s >= 6 else 1


TEX = {'stone': t_stone, 'gold': t_gold}
CYAN = (110, 245, 255, 255)
GATE = [(0, 0, 0, 'stone'), (0, 0, 1, 'stone'), (0, -2, 0, 'stone'), (0, -2, 1, 'stone'),
        (0, 0, 2, 'gold'), (0, -1, 2, 'ghost'), (0, -2, 2, 'ghost')]


def ghost(im, ox, oy, s):
    px = {(dx, dy): f for dx, dy, f, i, j in cube_px(s)}
    tint = {'top': (140, 240, 255, 90), 'left': (95, 205, 235, 75), 'right': (65, 165, 205, 75)}
    for (dx, dy), f in px.items():
        rim = any((dx + a, dy + b) not in px for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))
        seam = not rim and any(px[(dx + a, dy + b)] != f for a, b in ((1, 0), (0, 1)))
        col = CYAN if rim else (185, 250, 255, 175) if seam else tint[f]
        x, y = ox + dx, oy + dy
        one = Image.new('RGBA', (1, 1), im.getpixel((x, y)))
        one.alpha_composite(Image.new('RGBA', (1, 1), col))
        im.putpixel((x, y), one.getpixel((0, 0)))


def build(blocks, s):
    n = 12 * s
    im = Image.new('RGBA', (n, n), (0, 0, 0, 0))
    gold = None
    for gx, gy, gz, kind in sorted(blocks, key=lambda b: (b[0] + b[1], b[2])):
        ox, oy = n // 2 + (gx - gy) * s, n // 2 + (gx + gy) * s // 2 - gz * s
        if kind == 'ghost':
            ghost(im, ox, oy, s)
            continue
        if kind == 'gold':
            gold = (ox, oy)
        g = Grid(n)
        cube(g, ox, oy, s, TEX[kind])
        im.alpha_composite(g.outline().img())
    box = im.getbbox()
    return im.crop(box), (gold[0] - box[0], gold[1] - box[1])


# backdrop tones: rim (outline), then the concentric steps from the outside in
TONES = {
    'plum': '#4d4063 #1d1826 #2a2236 #352b45',  # the original, only used with 'old'
    'lime': '#123004 #72d41e #5fbc16 #4ca410 #3a8c0a #2a7406',
    'amber': '#3e1402 #f48a12 #e2740e #cf5f0a #bb4c08 #a63c06',
}


def backdrop_old(G):
    """the original art-fable backdrop: two PIL ellipses (unchanged, for reproducing the current logo)."""
    rim, d0, d1, d2 = [rgb(x) for x in TONES['plum'].split()]
    r = G // 6
    def body(draw, inset, fill):
        draw.rounded_rectangle([inset, inset, G - 1 - inset, G - 1 - inset], r - inset, fill=fill)
    im = Image.new('RGBA', (G, G), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    body(d, 0, rim)
    body(d, 1, d0)
    glow = Image.new('RGBA', (G, G), (0, 0, 0, 0))
    gd = ImageDraw.Draw(glow)
    for k, col in ((.43, d1), (.31, d2)):
        q = int(G * k)
        gd.ellipse([G // 2 - q, G // 2 - q, G // 2 + q - 1, G // 2 + q - 1], fill=col)
    mask = Image.new('L', (G, G), 0)
    body(ImageDraw.Draw(mask), 2, 255)
    im.paste(glow, (0, 0), Image.composite(glow.getchannel('A'), Image.new('L', (G, G), 0), mask))
    return im


def backdrop(G, tone):
    """rounded square with a dark 1px outline, filled with concentric rings of equal width,
    measured from the pixel centres to the exact centre so every ring is symmetric in both axes."""
    rim, *steps = [rgb(x) for x in TONES[tone].split()]
    r = G // 6
    w = round(G * .075)  # ring width: 6px at 80, 5px at 64
    outer = round(G * .425)  # outermost ring edge: 34px at 80, 27px at 64
    im = Image.new('RGBA', (G, G), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    d.rounded_rectangle([0, 0, G - 1, G - 1], r, fill=rim)
    mask = Image.new('L', (G, G), 0)
    ImageDraw.Draw(mask).rounded_rectangle([1, 1, G - 2, G - 2], r - 1, fill=255)
    for y in range(G):
        for x in range(G):
            if not mask.getpixel((x, y)):
                continue
            dist = math.hypot(x + .5 - G / 2, y + .5 - G / 2)
            k = 0 if dist >= outer else 1 + min(len(steps) - 2, int((outer - dist) // w))
            im.putpixel((x, y), steps[k])
    return im


def logo(G, tone, old=False):
    im = backdrop_old(G) if old else backdrop(G, tone)
    room = int(G * .68)
    s = G // 2
    while True:
        s -= 2
        sc, gold = build(GATE, s)
        if max(sc.size) <= room:
            break
    x, y = (G - sc.width) // 2, (G - sc.height) // 2
    im.alpha_composite(sc, (x, y))
    arm = 2 if G >= 80 else 1
    for ax, ay in ((-s - 4, -1), (s + 3, -1), (-s - 4, -s // 2), (s + 3, -s // 2), (0, -5)):  # sparkle by the gold block
        cx, cy = x + gold[0] + ax, y + gold[1] + ay
        spot = [(cx + a, cy + b) for a in range(-arm - 1, arm + 2) for b in range(-arm - 1, arm + 2)]
        if all(4 <= p < G - 4 and 4 <= q < G - 4 for p, q in spot) and all(
                not (0 <= p - x < sc.width and 0 <= q - y < sc.height and sc.getpixel((p - x, q - y))[3]) for p, q in spot):
            for k in range(-arm, arm + 1):
                im.putpixel((cx + k, cy), (255, 250, 215, 255))
                im.putpixel((cx, cy + k), (255, 250, 215, 255))
            break
    return im


def write(out, tone, old=False):
    os.makedirs(out, exist_ok=True)
    big = logo(80, tone, old).resize((400, 400), Image.NEAREST)
    small = logo(64, tone, old)
    big.save(f'{out}/logo_400.png')
    small.resize((128, 128), Image.NEAREST).save(f'{out}/icon_128.png')
    small.save(f'{out}/icon_64.png')
    return big, small


def compare(out):
    """old, lime, amber at 400px, each with its 64px icon and that icon at 32px below."""
    font = ImageFont.truetype('C:/Windows/Fonts/arial.ttf', 18)
    sheet = Image.new('RGBA', (3 * 420 + 20, 560), (36, 36, 40, 255))
    d = ImageDraw.Draw(sheet)
    old = (logo(80, 'plum', True).resize((400, 400), Image.NEAREST), logo(64, 'plum', True))
    rows = [('old (plum)', old), ('lime', write(f'{out}/lime', 'lime')), ('amber', write(f'{out}/amber', 'amber'))]
    for n, (name, ims) in enumerate(rows):
        x = 20 + n * 420
        d.text((x, 10), name, fill=(235, 235, 235), font=font)
        sheet.alpha_composite(ims[0], (x, 40))
        sheet.alpha_composite(ims[1], (x, 460))
        sheet.alpha_composite(ims[1].resize((32, 32), Image.LANCZOS), (x + 80, 476))
        d.text((x + 130, 482), '64px, 32px', fill=(160, 160, 160), font=font)
    sheet.save(f'{out}/compare.png')


def live(here):
    """the live logo (lime) into docs/art-final/logo, and into docs/art-final/preview.png at its slots."""
    big, small = write(here, 'lime')
    prev = os.path.join(here, '..', 'preview.png')
    sheet = Image.open(prev).convert('RGBA')
    for im, pos in ((big, (16, 320)), (small.resize((128, 128), Image.NEAREST), (432, 320)), (small, (576, 320))):
        sheet.paste((60, 60, 60, 255), pos + (pos[0] + im.width, pos[1] + im.height))
        sheet.alpha_composite(im, pos)
    sheet.save(prev)


if __name__ == '__main__':
    if len(sys.argv) > 1:
        compare(sys.argv[1])
    else:
        live(os.path.dirname(os.path.abspath(__file__)))
