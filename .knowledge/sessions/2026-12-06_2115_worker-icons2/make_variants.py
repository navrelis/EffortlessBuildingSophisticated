"""Draws the side/option button icons and widgets in four shading variants (a-d).
Usage: py make_variants.py <textures dir> [default variant]
Writes gui/variants/<v>/{icons,widgets,create_icons}.png, with [default variant] also gui/{icons,widgets,create_icons,
building_icons}.png, and previews (sheet-<v>.png, 4x on the button colour) next to this script.
Flat glyph geometry is reused from ../2026-12-06_2100_worker-art/make_art.py; the volume glyphs are drawn here.
Mode cells of icons.png (rows 1 and 5, only the classic sheet is drawn for modes) are kept as they are."""
import math, os, sys
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
ART = os.path.join(HERE, '..', '2026-12-06_2100_worker-art', 'make_art.py')
OUT = sys.argv[1]
DEFAULT = sys.argv[2] if len(sys.argv) > 2 else None
old = {'__file__': ART}
sys.argv = ['', OUT]
exec(open(ART).read().split('# ---- bag screens')[0], old)
MAIN, SHADE = old['MAIN'], old['SHADE']

INK = (11, 14, 20)
BASE = (20, 26, 36)
SIDE_BG = (30, 38, 52)
EDGE = (44, 56, 75)
EDGE_HI = (58, 72, 95)
HOVER = (191, 230, 255)
SELECTED = (47, 134, 224)
BLUE, PURPLE, GREEN, YELLOW, BROWN = (77, 166, 255), (177, 126, 232), (126, 212, 128), (225, 232, 118), (175, 139, 103)
AXIS = {'x': (235, 87, 87), 'y': (88, 190, 96), 'z': (47, 134, 224)}
VARIANTS = 'abcd'
MARK = (SELECTED, 255)   # start point marker, readable on white and on grey faces


def mix(a, b, t):
    return tuple(round(a[k] * (1 - t) + b[k] * t) for k in range(3))


def light(c, t):
    return mix(c, (255, 255, 255), t)


def dark(c, t):
    return mix(c, INK, t)


# ---- glyphs: pixel -> tone. Tones: N* neutral material, C* accent material; *P plain (2D symbol), *T top face,
# *F front face, *S side face; D1/D2 dim (off states), IN dark interior, or a raw (rgb, alpha). ----
class G:
    def __init__(self):
        self.p = {}

    def px(self, x, y, t='NP'):
        if 0 <= x < 16 and 0 <= y < 16:
            self.p[(x, y)] = t

    def rect(self, x0, y0, x1, y1, t='NP'):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                self.px(x, y, t)

    def where(self, fn, t='NP'):
        for x in range(16):
            for y in range(16):
                if fn(x, y):
                    self.px(x, y, t)

    def clear(self, fn):
        for k in [k for k in self.p if fn(*k)]:
            del self.p[k]

    def extrude(self, d, m='N', front=None):
        """Oblique depth: the front silhouette (tone mF) pushed d px up-right, giving top (mT) and side (mS) faces."""
        front = front or {k for k, v in self.p.items() if v == m + 'F'}
        for k in range(1, d + 1):
            for (x, y) in front:
                t = (x + k, y - k)
                if t in front or t in self.p:
                    continue
                self.px(t[0], t[1], m + ('T' if (x, y - 1) not in front else 'S'))
        return self

    def box(self, x0, y0, x1, y1, d, m='N'):
        f = {(x, y) for x in range(x0, x1 + 1) for y in range(y0, y1 + 1)}
        for k in f:
            self.p[k] = m + 'F'
        return self.extrude(d, m, f)


def conv(icon):
    """A make_art.py Icon as a glyph: main -> plain neutral, shade -> plain accent, dimmed shade -> accent side."""
    g = G()
    for k, (layer, a) in icon.p.items():
        if layer == MAIN:
            g.p[k] = 'NP'
        elif layer == SHADE:
            g.p[k] = 'CP' if a == 255 else 'CS'
        elif layer == old['DIM']:
            g.p[k] = 'D1' if a >= 170 else 'D2'
        else:
            g.p[k] = (layer, a)
    return g


def smap(rows, legend):
    g = G()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in legend:
                g.px(x, y, legend[ch])
    return g


def wall_fill(hollow):
    """3x3 blocks seen from the front; hollow = the ring of 8 around a see-through hole."""
    g = G()
    solid = {(x, y) for x in range(1, 12) for y in range(4, 15)}
    if hollow:
        solid -= {(x, y) for x in range(4, 9) for y in range(7, 12)}
    for (x, y) in solid:
        g.p[(x, y)] = 'NS' if (x - 1) % 4 == 3 or (y - 4) % 4 == 3 else 'NF'
    g.extrude(2, 'N', solid)
    if hollow:
        g.clear(lambda x, y: 4 <= x <= 8 and 7 <= y <= 11)
    return g


def cube_fill(kind):
    g = G()
    if kind == 'skeleton':
        for k in range(9):
            for (a, b) in ((5 + k, 2), (5 + k, 10), (5, 2 + k), (13, 2 + k)):
                g.px(a, b, 'CS')
        for k in range(1, 4):
            for (x, y) in ((1, 6), (9, 6), (9, 14), (1, 14)):
                g.px(x + k, y - k, 'CP')
        for k in range(9):
            for (a, b) in ((1 + k, 6), (1 + k, 14), (1, 6 + k), (9, 6 + k)):
                g.px(a, b, 'NP')
        return g
    g.box(1, 7, 9, 14, 5)
    if kind == 'hollow':
        # open top: the rim stays, the opening shows the dark inside under the inner back wall
        for k in range(1, 5):
            for x in range(2 + k, 9 + k):
                g.px(x, 7 - k, 'IN' if k < 4 else 'NS')
    return g


def raised_edge(long):
    g = G()
    if not long:
        # ramp along the long side: the short edge on the right is the high one
        front = {(x, y) for x in range(1, 11) for y in range(4, 15) if y >= 14 - (x - 1) * 0.75}
        for k in front:
            g.p[k] = 'NF'
        g.extrude(3, 'N', front)
        for k, v in list(g.p.items()):
            if v == 'NS':
                g.p[k] = 'CP'
    else:
        # ramp rising to the back: the long back edge is the high one
        for y in range(4, 15):
            t = (14 - y) / 10
            x0, x1 = round(1 + 3 * t), round(9 + 3 * t)
            for x in range(x0, x1 + 1):
                g.px(x, y, 'CP' if y <= 5 else 'NT' if y < 13 else 'NF')
            for x in range(x1 + 1, 14):
                if y >= 6 and (x - 10) + (y - 10) <= 4:
                    g.px(x, y, 'NS')
        g.rect(4, 4, 12, 5, 'CP')
    return g


def thickness(n):
    g = G(); g.rect(2, 2, 13, 13, 'NF')
    g.clear(lambda x, y: 2 + n <= x <= 13 - n and 2 + n <= y <= 13 - n)
    if n == 5:
        g.rect(7, 7, 8, 8, 'IN')
    return g


def block_anchor(corner):
    g = G().box(4, 5, 12, 13, 2)
    cx, cy = (4, 5) if corner else (8, 9)
    g.rect(cx - 3, cy, cx + 3, cy, MARK); g.rect(cx, cy - 3, cx, cy + 3, MARK); g.rect(cx - 1, cy - 1, cx + 1, cy + 1, MARK)
    return g


def mini_preview():
    g = G().box(5, 7, 9, 11, 2)
    for (cx, sx) in ((1, 1), (14, -1)):
        for (cy, sy) in ((1, 1), (14, -1)):
            for k in range(4):
                g.px(cx + sx * k, cy, 'D1'); g.px(cx, cy + sy * k, 'D1')
    return g


def ground(heights, base=14):
    """Terrain profile: lit top band over a body."""
    g = G()
    for k, h in enumerate(heights):
        for y in range(h, base + 1):
            g.px(1 + k, y, 'NT' if y < h + 2 else 'NF')
    return g


def noise(on_):
    if on_:
        return ground([9, 9, 5, 5, 10, 10, 3, 3, 8, 8, 6, 6, 11, 11])
    return ground([round(7.5 - 2.6 * math.sin(k / 13 * 2 * math.pi)) for k in range(14)])


def flank(g, axis, cap=2):
    """Hill shading: lit cap on top, shaded right flank."""
    body = set(g.p)
    for (x, y) in body:
        if (x, y - cap) not in body:
            g.p[(x, y)] = 'NT'
        elif x > axis(y):
            g.p[(x, y)] = 'NS'
    return g


def terrain(kind):
    g = G()
    if kind == 'mound':
        g.where(lambda x, y: 4 <= y <= 14 and ((x - 7.5) / 6.6) ** 2 + ((y - 14.5) / 9.5) ** 2 <= 1, 'NF')
        return flank(g, lambda y: 9.5)
    if kind == 'slope':
        front = {(x, y) for x in range(1, 12) for y in range(3, 15) if y >= 14 - (x - 1) * 0.9}
        for k in front:
            g.p[k] = 'NF'
        return g.extrude(2, 'N', front)
    if kind == 'flat':
        return g.box(1, 9, 11, 14, 3)
    if kind == 'mountain':
        # two peaks: shaded right flanks, a lit cap only at each summit (caps along the whole ridge read as noise)
        for (cx, top, k) in ((10.5, 6, 0.48), (5.5, 1, 0.42)):
            h = G(); h.where(lambda x, y: top <= y <= 14 and abs(x - cx) <= (y - top + 0.5) * k, 'NF')
            h.where(lambda x, y: (x, y) in h.p and x > cx, 'NS')
            h.where(lambda x, y: (x, y) in h.p and y < top + 3, 'NT')
            g.p.update(h.p)
        g.clear(lambda x, y: x > 14 or x < 1)
        return g
    if kind == 'wall':
        g.rect(1, 12, 14, 14, 'NF'); g.rect(4, 3, 11, 11, 'NF')
        g.rect(1, 12, 3, 12, 'NT'); g.rect(12, 12, 14, 12, 'NT'); g.rect(4, 3, 11, 4, 'NT'); g.rect(10, 5, 11, 11, 'NS')
        return g


def cylinder(open_):
    g = G()
    top = lambda x, y: ((x - 7.5) / 5.6) ** 2 + ((y - 4.5) / 2.6) ** 2 <= 1
    g.where(lambda x, y: (4 <= y <= 12 and 2 <= x <= 13) or ((x - 7.5) / 5.6) ** 2 + ((y - 11.5) / 2.6) ** 2 <= 1, 'NF')
    g.where(lambda x, y: (x, y) in g.p and x >= 11, 'NS')
    g.where(top, 'NT')
    if open_:
        g.where(lambda x, y: ((x - 7.5) / 4.4) ** 2 + ((y - 4.6) / 1.5) ** 2 <= 1, 'IN')
    return g


def plus():
    g = G(); g.rect(7, 3, 8, 12); g.rect(3, 7, 12, 8); return g


def back():
    g = G()
    for y in range(3, 13):
        d = int(abs(y - 7.5))
        for x0 in (2, 8):
            g.rect(x0 + d, y, x0 + d + 1, y)
    return g


# ---- variants ----
NAMES = {'a': 'Iso ink', 'b': 'Soft gradient', 'c': 'Flat shadow', 'd': 'Pixel bevel'}


def tones(v, acc):
    wheel_acc = light(acc, 0.3)  # as RadialMenu tints the wheel's shade layer
    if v == 'a':   # neutral 3-face blocks, accent only for the marked part
        t = {'NP': (242, 245, 250), 'NT': (255, 255, 255), 'NF': (190, 201, 219), 'NS': (118, 134, 162),
             'CP': wheel_acc, 'CT': light(acc, 0.55), 'CF': wheel_acc, 'CS': dark(acc, 0.35)}
    elif v == 'b':
        t = {'NP': (250, 252, 255), 'NT': light(acc, 0.5), 'NF': (250, 252, 255), 'NS': mix(acc, BASE, 0.3),
             'CP': wheel_acc, 'CT': light(acc, 0.6), 'CF': wheel_acc, 'CS': mix(acc, BASE, 0.3)}
    elif v == 'c':
        t = {'NP': (242, 245, 250), 'NT': wheel_acc, 'NF': (242, 245, 250), 'NS': dark(acc, 0.3),
             'CP': wheel_acc, 'CT': wheel_acc, 'CF': wheel_acc, 'CS': dark(acc, 0.3)}
    else:
        t = {'NP': (226, 232, 242), 'NT': light(acc, 0.45), 'NF': (226, 232, 242), 'NS': dark(acc, 0.25),
             'CP': wheel_acc, 'CT': light(acc, 0.55), 'CF': wheel_acc, 'CS': dark(acc, 0.25)}
    t = {k: (c, 255) for k, c in t.items()}
    t.update({'D1': ((174, 182, 194), 190), 'D2': ((174, 182, 194), 110), 'IN': ((10, 13, 19), 235)})
    return t


def render(g, acc, v):
    t = tones(v, acc)
    px = {k: (t[tone] if isinstance(tone, str) else tone) for k, tone in g.p.items()}
    tone = g.p
    inside = lambda x, y: (x, y) in px
    flat = lambda k: isinstance(tone[k], str) and tone[k][1] in 'PF' and tone[k][0] in 'NC'
    out = dict(px)
    if v == 'a':
        for (x, y) in px:   # plain shapes get a shaded lower edge
            if flat((x, y)) and tone[(x, y)][1] == 'P' and not inside(x, y + 1) and inside(x, y - 1):
                out[(x, y)] = (mix(px[(x, y)][0], t[tone[(x, y)][0] + 'S'][0], 0.55), 255)
        for (x, y) in px:
            for n in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
                if n not in px and 0 <= n[0] < 16 and 0 <= n[1] < 16:
                    out[n] = (INK, 255)
    elif v == 'b':
        for (x, y), (c, a) in px.items():
            if not isinstance(tone[(x, y)], str) or tone[(x, y)] in ('IN', 'D1', 'D2'):
                continue
            neutral = tone[(x, y)][0] == 'N' and tone[(x, y)][1] in 'PF'
            c = mix(c, (104, 128, 168) if neutral else dark(acc, 0.5), 0.42 * max(0, y - 2) / 12)
            if not inside(x, y - 1):
                c = light(c, 0.5)
            out[(x, y)] = (c, a)
        for x in range(16):
            for y in range(16):
                if not inside(x, y):
                    if inside(x, y - 1):
                        out[(x, y)] = (INK, 120)
                    elif inside(x - 1, y - 1) or inside(x - 1, y):
                        out[(x, y)] = (INK, 60)
    elif v == 'c':
        for x in range(16):
            for y in range(16):
                if not inside(x, y) and inside(x - 1, y - 1):
                    out[(x, y)] = (INK, 215)
    else:
        for (x, y), (c, a) in px.items():
            if not flat((x, y)):
                continue
            m = tone[(x, y)][0]
            same = lambda n: n in px and isinstance(tone[n], str) and tone[n][0] == m and tone[n][1] in 'PF'
            # shapes of 1 px stay plain, 2 px get the shade only
            if (not same((x, y + 1)) and same((x, y - 1))) or (not same((x + 1, y)) and same((x - 1, y))):
                out[(x, y)] = (mix(c, t[m + 'S'][0] if m == 'C' else (120, 136, 164), 0.6), a)
            elif (not same((x, y - 1)) and same((x, y + 2))) or (not same((x - 1, y)) and same((x + 2, y))):
                out[(x, y)] = (light(c, 0.9), a)
        for (x, y), (c, a) in list(out.items()):
            if (x, y) not in px:
                continue
            for n in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
                if n not in px and 0 <= n[0] < 16 and 0 <= n[1] < 16:
                    prev = out.get(n)
                    line = mix(px[(x, y)][0], INK, 0.82) if isinstance(tone[(x, y)], str) and tone[(x, y)] != 'IN' else INK
                    out[n] = (line if prev is None else mix(prev[0], line, 0.5), 255)
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for (x, y), (c, a) in out.items():
        img.putpixel((x, y), tuple(c) + (a,))
    return img


def backing(v, col):
    """The 'selected' fill baked behind an on-state icon."""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for x in range(16):
        for y in range(16):
            if (x in (0, 15)) and (y in (0, 15)):
                continue
            c, a = col, 150
            if v == 'a':
                c, a = (light(col, 0.35), 230) if y == 0 else (dark(col, 0.45), 230) if y == 15 else (col, 190)
            elif v == 'b':
                c, a = mix(light(col, 0.25), dark(col, 0.3), y / 15), 185
            elif v == 'd':
                edge_hi, edge_lo = (y == 0 or x == 0), (y == 15 or x == 15)
                c, a = (dark(col, 0.5), 235) if edge_lo else (light(col, 0.4), 235) if edge_hi else (col, 200)
            img.putpixel((x, y), tuple(c) + (a,))
    return img


def icons_png(v, base):
    sheet = base.copy()
    o = old

    def cell(col, row, g, acc=BLUE, on=None):
        img = render(g, acc, v)
        if on:
            img = Image.alpha_composite(backing(v, on), img)
        sheet.paste((0, 0, 0, 0), (col * 16, row * 16, col * 16 + 16, row * 16 + 16))
        sheet.paste(img, (col * 16, row * 16))

    def row(r, cells):
        for c, args in enumerate(cells):
            cell(c, r, *args) if isinstance(args, tuple) else cell(c, r, args)

    row(0, [conv(o['modifiers']()), conv(o['undo']()), conv(o['flip'](o['undo']())), (conv(o['replace_generic']()), PURPLE),
            (conv(o['replace_air']()), PURPLE), (conv(o['replace_blocks_and_air']()), PURPLE), (conv(o['replace_blocks']()), PURPLE),
            (conv(o['replace_filtered']()), PURPLE), (conv(o['protect']()), GREEN)])
    row(2, [conv(o['speed'](False)), conv(o['speed'](True)), wall_fill(False), wall_fill(True), cube_fill('full'), cube_fill('hollow'),
            cube_fill('skeleton'), (raised_edge(False), PURPLE), (raised_edge(True), PURPLE), (conv(o['circle_start'](False)), GREEN),
            (conv(o['circle_start'](True)), GREEN), thickness(1), thickness(3), thickness(5)])
    r3 = [conv(o['player']()), block_anchor(False), block_anchor(True), conv(o['axes'](False)), (conv(o['axes'](True)), BLUE, SELECTED),
          conv(o['area'](False)), (conv(o['area'](True)), BLUE, SELECTED)]
    for ch in 'xyz':
        r3 += [conv(o['letter'](ch, False)), (conv(o['letter'](ch, True)), BLUE, AXIS[ch])]
    r3 += [conv(o['alternate'](False)), (conv(o['alternate'](True)), PURPLE, SELECTED)]
    row(3, r3)
    row(4, [mini_preview(), (noise(False), BROWN), (noise(True), BROWN)] + [(terrain(k), BROWN) for k in ('mound', 'slope', 'flat', 'mountain', 'wall')]
        + [conv(o['sliders']())])
    cell(4, 5, cylinder(True), GREEN); cell(5, 5, cylinder(False), GREEN)
    return sheet


# ---- widgets.png: BUTTON, BUTTON_HOVER, BUTTON_DOWN (inactive) 18x18 and the 5 indicators 18x6 ----
def button(v, state):
    img = Image.new('RGBA', (18, 18), (0, 0, 0, 0))
    hover, down = state == 1, state == 2
    for x in range(18):
        for y in range(18):
            e = min(x, y, 17 - x, 17 - y)   # distance to the border
            corner = (x in (0, 17)) and (y in (0, 17))
            tl, br = (x == e or y == e), (17 - x == e or 17 - y == e)
            face = BASE if down else mix(SIDE_BG, SELECTED, 0.35) if hover else SIDE_BG
            c, a = face, 255
            if v == 'a':   # raised key with an ink outline; hover = accent rim
                if e == 0:
                    c = SELECTED if hover else INK
                elif e == 1 and not down:
                    c = light(face, 0.22) if (y == 1 or x == 1) else dark(face, 0.4)
                elif e == 1:
                    c = dark(face, 0.4) if (y == 1 or x == 1) else light(face, 0.1)
                if corner:
                    a = 0
            elif v == 'b':   # soft gradient pill
                top, bottom = (light(face, 0.16), dark(face, 0.25)) if not down else (dark(face, 0.2), face)
                c = mix(top, bottom, y / 17)
                if e == 0:
                    c = mix(HOVER, SELECTED, y / 17) if hover else mix(EDGE_HI, EDGE, y / 17)
                elif y == 1 and not down:
                    c = light(c, 0.18)
                if corner:
                    a = 0
                elif e == 0 and (x in (0, 17) and y in (1, 16) or y in (0, 17) and x in (1, 16)):
                    a = 150
            elif v == 'c':   # flat tile with a hard shadow; pressed = no shadow
                c = SELECTED if hover else face
                if down:
                    c = mix(BASE, EDGE, 0.3)
                    if x == 0 or y == 0:
                        a = 0
                elif x >= 16 or y >= 16:
                    c, a = INK, 200
                    if (x >= 16 and y == 0) or (y >= 16 and x == 0):
                        a = 0
            else:   # vanilla-like bevel
                if e == 0:
                    c = (255, 255, 255) if hover else INK
                elif down:
                    c = dark(face, 0.25) if e == 1 else face
                elif y == 1 or x == 1:
                    c = light(face, 0.3)
                elif y >= 15 or x == 16:
                    c = dark(face, 0.45)
            img.putpixel((x, y), tuple(c) + (a,))
    return img


def indicator(v, col):
    img = Image.new('RGBA', (18, 6), (0, 0, 0, 0))
    for x in range(2, 16):
        for y in range(1, 5):
            edge = x in (2, 15) or y in (1, 4)
            if v == 'a':
                c = INK if edge else light(col, 0.3) if y == 2 else col
            elif v == 'b':
                c = mix(light(col, 0.3), dark(col, 0.3), (y - 1) / 3)
                if edge and x in (2, 15) and y in (1, 4):
                    continue
            elif v == 'c':
                c = col
                if x == 15 or y == 4:
                    c = INK
                    if (x, y) in ((15, 1), (2, 4)):
                        continue
            else:
                c = INK if edge else light(col, 0.45) if y == 2 else dark(col, 0.2)
            img.putpixel((x, y), tuple(c) + (255,))
    return img


def widgets_png(v, base):
    img = base.copy()
    for s in range(3):
        img.paste(button(v, s), (s * 18, 0))
    for n, col in enumerate((EDGE_HI, (242, 245, 250), GREEN, (240, 200, 80), (235, 87, 87))):
        img.paste(indicator(v, col), (n * 18, 18))
    return img


def create_icons_png(v, base):
    img = base.copy()
    for (cell, g) in (((0, 0), plus()), ((80, 160), back())):
        img.paste(render(g, BLUE, v), cell)
    return img


def preview(v, sheet, widgets, z=4):
    """The drawn cells on the button colour, 20 px per cell, enlarged."""
    rows = [(0, 9, 0), (2, 14, 0), (3, 15, 0), (4, 9, 0), (5, 2, 4)]
    img = Image.new('RGBA', (16 * 20 + 4, 5 * 20 + 26), BASE + (255,))
    for n, (r, count, first) in enumerate(rows):
        for c in range(count):
            x, y = 2 + c * 20, 2 + n * 20
            img.paste(SIDE_BG + (255,), (x, y, x + 18, y + 18))
            if n == 1 and c in (3, 5):   # as a selected option: the wheel's selected fill
                img.alpha_composite(Image.new('RGBA', (18, 18), SELECTED + (150,)), (x, y))
            img.alpha_composite(sheet.crop(((first + c) * 16, r * 16, (first + c) * 16 + 16, r * 16 + 16)), (x + 1, y + 1))
    img.alpha_composite(widgets.crop((0, 0, 54, 18)), (2, 102))
    img.alpha_composite(widgets.crop((0, 18, 90, 24)), (60, 108))
    return img.resize((img.width * z, img.height * z), Image.NEAREST)


gui = os.path.join(OUT, 'gui')
keep = lambda name: Image.open(os.path.join(gui, 'variants', '_base', name) if os.path.exists(os.path.join(gui, 'variants', '_base', name))
                               else os.path.join(gui, name)).convert('RGBA')
bases = {n: keep(n) for n in ('icons.png', 'widgets.png', 'create_icons.png')}
for v in VARIANTS:
    d = os.path.join(gui, 'variants', v)
    os.makedirs(d, exist_ok=True)
    sheet, widgets, create = icons_png(v, bases['icons.png']), widgets_png(v, bases['widgets.png']), create_icons_png(v, bases['create_icons.png'])
    sheet.save(os.path.join(d, 'icons.png')); widgets.save(os.path.join(d, 'widgets.png')); create.save(os.path.join(d, 'create_icons.png'))
    preview(v, sheet, widgets).save(os.path.join(HERE, 'sheet-' + v + '.png'))
    if v == DEFAULT:
        sheet.save(os.path.join(gui, 'icons.png')); widgets.save(os.path.join(gui, 'widgets.png')); create.save(os.path.join(gui, 'create_icons.png'))
        old['OUT'] = OUT
        old['building_icons_png'](sheet)
