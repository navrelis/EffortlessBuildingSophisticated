"""Draws the wheel's 20 build mode icons shaded (lit top, mid front, dark side, ink outline) in four colour variants.
Usage: py make_mode_icons.py <textures dir>
Writes gui/mode_icons/<v>.png (512x16, one baked 16x16 cell per BuildModeEnum ordinal) and modes-<v>.png (4x preview)
next to this script. Tones: T/F/S = top/front/side of a flat-faced solid, 0..3 = curved surface from lit to shaded,
W = plain white, K = dark inside."""
import math, os, sys
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = sys.argv[1]
INK = (11, 14, 20)
BLUE, PURPLE, GREEN, YELLOW, BROWN = (77, 166, 255), (177, 126, 232), (126, 212, 128), (225, 232, 118), (175, 139, 103)
NAMES = {'a': 'Colour', 'b': 'White front', 'c': 'Steel', 'd': 'White top'}


def mix(a, b, t):
    return tuple(round(a[k] * (1 - t) + b[k] * t) for k in range(3))


def light(c, t):
    return mix(c, (255, 255, 255), t)


def dark(c, t):
    return mix(c, INK, t)


class G:
    def __init__(self):
        self.p = {}

    def px(self, x, y, t):
        if 0 <= x < 16 and 0 <= y < 16:
            self.p[(x, y)] = t

    def rect(self, x0, y0, x1, y1, t='F'):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                self.px(x, y, t)

    def where(self, fn, t='F'):
        for x in range(16):
            for y in range(16):
                v = fn(x, y)
                if v is True:
                    self.px(x, y, t)
                elif v is not False and v is not None:
                    self.px(x, y, v)
        return self

    def clear(self, fn):
        for k in [k for k in self.p if fn(*k)]:
            del self.p[k]

    def extrude(self, d):
        """Oblique depth: the front (tone F and its seams) pushed d px up-right gives top and side faces."""
        front = set(self.p)
        for k in range(1, d + 1):
            for (x, y) in front:
                t = (x + k, y - k)
                if t not in self.p:
                    self.px(t[0], t[1], 'T' if (x, y - 1) not in front else 'S')
        return self

    def retone(self, fn, t):
        for k in [k for k in self.p if fn(*k)]:
            self.p[k] = t
        return self


def ell(cx, cy, rx, ry):
    return lambda x, y: ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1


def lit(nx, ny, nz):
    v = nx * -0.45 + ny * -0.6 + nz * 0.66
    return 0 if v > 0.9 else 1 if v > 0.55 else 2 if v > 0.15 else 3


def ball(cx, cy, r, ymax=99):
    def f(x, y):
        dx, dy = (x - cx) / r, (y - cy) / r
        if dx * dx + dy * dy > 1 or y > ymax:
            return False
        return lit(dx, dy, math.sqrt(1 - dx * dx - dy * dy))
    return f


def disabled():
    g = G()
    g.where(lambda x, y: 4.6 <= math.hypot(x - 7.5, y - 7.5) <= 6.6, 'F')
    g.where(lambda x, y: abs((x - 7.5) + (y - 7.5)) <= 1 and math.hypot(x - 7.5, y - 7.5) <= 5.5, 'F')
    return g.retone(lambda x, y: (x, y - 1) not in g.p, 'T')


def single():
    g = G(); g.rect(3, 6, 9, 12); return g.extrude(3)


def line():
    g = G(); g.rect(1, 8, 12, 11); g.extrude(3)
    g.retone(lambda x, y: y >= 8 and x in (4, 8), 'S')
    return g.retone(lambda x, y: y < 8 and x - (8 - y) in (4, 8) and g.p[(x, y)] == 'T', 'F')


def wall():
    g = G(); g.rect(1, 4, 11, 14)
    g.retone(lambda x, y: (x - 1) % 4 == 3 or (y - 4) % 4 == 3, 'S')
    return g.extrude(2)


def floor():
    g = G(); g.rect(1, 11, 9, 13); g.extrude(5)
    g.retone(lambda x, y: y >= 11 and x in (3, 6), 'S')
    return g.retone(lambda x, y: y < 11 and g.p[(x, y)] == 'T' and (x - (11 - y) in (3, 6) or y == 8), 'F')


def cube():
    g = G(); g.rect(1, 6, 9, 14); g.extrude(4)
    g.retone(lambda x, y: y >= 6 and x <= 9 and (x == 5 or y == 10), 'S')
    return g.retone(lambda x, y: y < 6 and g.p[(x, y)] == 'T' and (x - (6 - y) == 5 or y == 4), 'F')


def over(g, part):
    """Puts a nearer part over the glyph with an ink line where it covers what is behind."""
    for (x, y) in part.p:
        for n in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
            if n not in part.p and n in g.p:
                g.p[n] = 'K'
    g.p.update(part.p)
    return g


def diagonal_line():
    g = G()
    for (x, y) in ((9, 3), (5, 7), (1, 11)):   # far to near
        c = G(); c.rect(x, y, x + 3, y + 3); over(g, c.extrude(2))
    return g


def diagonal_wall():
    g = G()
    for x in range(1, 13):
        top = 8 - (x - 1) // 2
        g.rect(x, top, x, top + 6)
    g.retone(lambda x, y: x in (4, 8), 'S')
    return g.extrude(2)


def slope_floor():
    g = G()
    g.where(lambda x, y: 1 <= x <= 11 and y <= 14 and y >= 14 - (x - 1) * 0.8)
    return g.extrude(3)


def stairs():
    """Three steps seen from the front: lit treads over mid risers, drawn far to near."""
    g = G()
    for k in (2, 1, 0):
        step = G(); step.rect(1 + 2 * k, 13 - 4 * k, 8 + 2 * k, 14); step.extrude(2)
        g.p.update(step.p)
    return g


def spiral3d(steps=6, sweep=270, start=135, tilt=0.45, rise=7.5, solid=False, radius=6.5, post=1.0, thick=1.2, stripes=True):
    """A spiral staircase seen from 3/4 above, drawn by projecting its surfaces with a depth buffer: wedge steps wind
    up around a round post, lowest in front, highest behind it. Each step has a lit top, a dark riser and an outer
    rim that is mid on the lit left and shaded on the right. tilt = sine of the view's elevation."""
    up = math.sqrt(1 - tilt * tilt)
    buf = {}

    def put(x, y, z, tone, bias=0.0):
        k = (round(7.5 + x), round(11 - z * up + y * tilt))
        d = y * up + z * tilt + bias
        if k not in buf or d > buf[k][0]:
            buf[k] = (d, tone)

    def span(a, b, n):
        return [a + (b - a) * i / n for i in range(n + 1)]
    for z in span(0, min(rise + 1.5, 10.5), 60):   # post
        for a in span(0, 360, 72):
            c, s_ = math.cos(math.radians(a)), math.sin(math.radians(a))
            put(post * c, post * s_, z, 'W' if c < 0.2 else 'F')
    for k in range(steps):
        a0, a1 = start - sweep * k / steps, start - sweep * (k + 1) / steps
        h = rise * (k + 1) / steps
        low = 0 if solid else h - thick
        for a in span(a0, a1, 40):
            c, s_ = math.cos(math.radians(a)), math.sin(math.radians(a))
            for r in span(post, radius, 30):
                put(r * c, r * s_, h, 'F' if stripes and k % 2 == 0 else 'T')
            for z in span(low, h - 0.5, 20):   # outer rim
                put(radius * c, radius * s_, z, 'S')
        for a in (a0, a1):   # risers (the two radial faces)
            c, s_ = math.cos(math.radians(a)), math.sin(math.radians(a))
            for r in span(post, radius, 30):
                for z in span(low, h - 0.5, 20):
                    put(r * c, r * s_, z, 'D', 0.4)
    g = G()
    for (x, y), (d, tone) in buf.items():
        if 1 <= x <= 14 and 1 <= y <= 14:
            g.px(x, y, tone)
    return g


SPIRALS = [dict(), dict(tilt=0.6, rise=6.0, steps=5), dict(solid=True, tilt=0.5, rise=7.0),
           dict(steps=8, sweep=315, start=150, tilt=0.5, rise=7.0, thick=1.0)]


def spiral_staircase(pick=1):
    return spiral3d(**SPIRALS[pick])


def circle():
    g = G()
    g.where(ell(7.5, 9.5, 6.6, 4.2), 'F')
    g.retone(lambda x, y: x >= 10, 'S')
    g.where(ell(7.5, 7.5, 6.6, 4.2), 'T')
    return g


def cylinder():
    g = G()
    g.where(lambda x, y: (2 <= x <= 13 and 4 <= y <= 12) or ell(7.5, 11.5, 5.6, 2.6)(x, y), 1)
    g.retone(lambda x, y: x <= 2 or 9 <= x <= 10, 2)
    g.retone(lambda x, y: x >= 11, 3)
    g.where(ell(7.5, 4.5, 5.6, 2.6), 0)
    return g


def dome():
    g = G().where(ball(7.5, 13.4, 6.9, 13))
    return g.retone(lambda x, y: y == 13, 3)


def torus():
    g = G()
    hole = ell(7.5, 7.0, 2.9, 1.5)

    def f(x, y):
        if not ell(7.5, 8.0, 6.6, 4.7)(x, y) or hole(x, y):
            return False
        back = y < 7
        if back:
            lvl = 2 if ell(7.5, 7.0, 4.4, 2.6)(x, y) else 1 if y >= 4 else 0
        else:
            lvl = 1 if ell(7.5, 7.0, 4.4, 3.0)(x, y) else 0 if y <= 9 else 2 if y <= 11 else 3
        return min(3, lvl + (1 if x >= 11 and lvl > 0 else 0))
    return g.where(f)


def sphere():
    return G().where(ball(7.5, 7.5, 6.6))


def arch():
    g = G()
    g.where(lambda x, y: (math.hypot(x - 6.5, y - 9) <= 5.8 and y <= 9) or (1 <= x <= 12 and 9 <= y <= 14))
    g.clear(lambda x, y: (math.hypot(x - 6.5, y - 9) <= 2.8 and y <= 9) or (4 <= x <= 9 and y >= 9))
    return g.extrude(2)


def pyramid():
    g = G()
    for tier, w in enumerate((2, 6, 10, 14)):
        y = 2 + tier * 3
        g.rect(8 - w // 2, y, 7, y + 2, 'F'); g.rect(8, y, 7 + w // 2, y + 2, 'S'); g.rect(8 - w // 2, y, 7 + w // 2, y, 'T')
    return g


def cone():
    g = G()

    def f(x, y):
        half = (y - 1) * 0.55 if y <= 12 else 6 * math.sqrt(max(0, 1 - ((y - 12) / 2.4) ** 2))
        if not ((1.5 <= y <= 12 and abs(x - 7.5) <= half) or ell(7.5, 12, 6, 2.4)(x, y)):
            return False
        s = (x - 7.5) / max(half, 0.5)
        return 1 if s < -0.55 else 0 if s < -0.05 else 2 if s < 0.5 else 3
    return g.where(f)


def terrain_mound():
    g = G()
    top = lambda x: 14 - 6.5 * (1 - min(1, abs(x - 7.5) / 7) ** 2.2)
    g.where(lambda x, y: 1 <= x <= 14 and top(x) <= y <= 14, 1)
    g.retone(lambda x, y: x >= 10, 3)
    return g.retone(lambda x, y: (x, y - 2) not in g.p, 0)


# BuildModeEnum order with each mode's category colour
MODES = [(disabled, BLUE), (single, BLUE), (line, BLUE), (wall, BLUE), (floor, BLUE), (cube, BLUE), (diagonal_line, PURPLE),
         (diagonal_wall, PURPLE), (slope_floor, PURPLE), (stairs, PURPLE), (spiral_staircase, PURPLE), (circle, GREEN),
         (cylinder, GREEN), (dome, GREEN), (torus, GREEN), (sphere, GREEN), (arch, YELLOW), (pyramid, YELLOW), (cone, YELLOW),
         (terrain_mound, BROWN)]


# ---- variant a (the chosen one) detail pass: these replace the glyphs above for variant a only ----
def a_disabled():
    g = G()
    g.where(lambda x, y: 4.9 <= math.hypot(x - 7.5, y - 7.5) <= 6.95, 'F')
    ring = set(g.p)
    g.where(lambda x, y: abs((x - 7.5) + (y - 7.5)) <= 1 and math.hypot(x - 7.5, y - 7.5) <= 5.5, 'F')
    # light from the top left: lit upper outer rim, shaded lower outer rim
    g.retone(lambda x, y: (x, y) in ring and y < 7 and (x, y - 1) not in ring, 'T')
    return g.retone(lambda x, y: (x, y) in ring and y > 8 and (x, y + 1) not in ring, 'S')


def a_cube():
    g = cube()
    # the side face gets the block seams the front and top have
    return g.retone(lambda x, y: x > 9 and g.p[(x, y)] == 'S' and (y + (x - 9) == 10 or x == 11), 'D')


def a_diagonal_line():
    g = G()
    for (x, y) in ((9, 3), (5, 7), (1, 11)):   # three blocks, far to near, each outlined against the one behind
        c = G(); c.rect(x, y, x + 3, y + 3); over(g, c.extrude(1))
    return g


def a_stairs():
    """Three steps from the front; what shows of a farther step below its riser is the shaded side wall."""
    g = G()
    for k in (2, 1, 0):
        step = G(); step.rect(1 + 2 * k, 13 - 4 * k, 8 + 2 * k, 14); step.extrude(2)
        step.retone(lambda x, y: y > 14 - 4 * k and step.p[(x, y)] == 'F', 'S')
        g.p.update(step.p)
    return g


def a_dome():
    g = G().where(ball(7.5, 13.4, 6.95, 13))
    return g.retone(lambda x, y: y == 13, 3)


def a_sphere():
    return G().where(ball(7.5, 7.5, 6.95))


def a_arch():
    g = G()
    g.where(lambda x, y: (math.hypot(x - 6.5, y - 9) <= 5.8 and y <= 9) or (1 <= x <= 12 and 9 <= y <= 14))
    hole = lambda x, y: (math.hypot(x - 6.5, y - 9) <= 2.8 and y <= 9) or (4 <= x <= 9 and y >= 9)
    g.clear(hole)
    front = set(g.p)
    g.extrude(2)
    # one tone per face: lit outer top, shaded underside of the opening and right leg (no checker on the curve)
    return g.retone(lambda x, y: (x, y) not in front, 'S').retone(
        lambda x, y: (x, y) not in front and y < 8 and not hole(x - 1, y + 1) and not hole(x - 2, y + 2), 'T')


def a_terrain_mound():
    g = G()
    top = lambda x: 14 - 6.5 * (1 - min(1, abs(x - 7.5) / 7) ** 2.2)
    g.where(lambda x, y: 1 <= x <= 14 and top(x) <= y <= 14, 1)
    g.retone(lambda x, y: x >= 11.5 - (14 - y) * 0.45, 3)   # the shaded flank follows the slope
    return g.retone(lambda x, y: (x, y - 2) not in g.p, 0)


A_GLYPHS = {disabled: a_disabled, cube: a_cube, stairs: a_stairs, diagonal_line: a_diagonal_line,
            dome: a_dome, sphere: a_sphere, arch: a_arch, terrain_mound: a_terrain_mound}


def centred(g):
    """Variant a: every glyph centred in its cell, so sizes and baselines agree around the wheel."""
    xs, ys = [k[0] for k in g.p], [k[1] for k in g.p]
    dx, dy = (15 - min(xs) - max(xs)) // 2, (15 - min(ys) - max(ys) + 1) // 2
    dx, dy = max(1 - min(xs), min(14 - max(xs), dx)), max(1 - min(ys), min(14 - max(ys), dy))
    c = G(); c.p = {(x + dx, y + dy): t for (x, y), t in g.p.items()}
    return c


def tones(v, c):
    if v == 'a':     # the whole solid in the category colour
        flat, ramp = (light(c, 0.6), light(c, 0.15), dark(c, 0.45)), (light(c, 0.65), light(c, 0.2), dark(c, 0.2), dark(c, 0.5))
    elif v == 'b':   # as the current glyphs: white front, coloured top
        flat, ramp = (light(c, 0.35), (240, 243, 249), dark(c, 0.35)), ((255, 255, 255), (226, 232, 242), light(c, 0.2), dark(c, 0.35))
    elif v == 'c':   # as button variant A: steel body, the lit face carries the colour
        flat, ramp = (light(c, 0.4), (196, 206, 223), (112, 128, 156)), (light(c, 0.5), (210, 218, 231), (156, 169, 192), (100, 116, 144))
    else:            # white lit top, coloured body
        flat, ramp = ((255, 255, 255), light(c, 0.3), dark(c, 0.4)), ((255, 255, 255), light(c, 0.45), c, dark(c, 0.42))
    t = {'T': flat[0], 'F': flat[1], 'S': flat[2], 'D': dark(flat[2], 0.35), 'W': (242, 245, 250), 'K': INK}
    t.update({k: ramp[k] for k in range(4)})
    return t


def render(g, cat, v):
    t = tones(v, cat)
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for (x, y), tone in g.p.items():
        for n in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
            if n not in g.p and 0 <= n[0] < 16 and 0 <= n[1] < 16:
                img.putpixel(n, INK + (255,))
        img.putpixel((x, y), t[tone] + (255,))
    return img


if OUT == '--spirals':   # py make_mode_icons.py --spirals <out.png>: the candidates at 8x, 2x (hub) and 1x, variant a
    sheet = Image.new('RGBA', (len(SPIRALS) * 170, 170), (20, 26, 36, 255))
    for n in range(len(SPIRALS)):
        cell = Image.new('RGBA', (18, 18), (20, 26, 36, 255)); cell.alpha_composite(render(centred(spiral_staircase(n)), PURPLE, 'a'), (1, 1))
        sheet.paste(cell.resize((144, 144), Image.NEAREST), (n * 170 + 4, 4))
        sheet.paste(cell.resize((36, 36), Image.NEAREST), (n * 170 + 150 - 36 + 20, 4)) if False else None
    strip = Image.new('RGBA', (sheet.width, 170 + 44), (20, 26, 36, 255)); strip.paste(sheet, (0, 0))
    for n in range(len(SPIRALS)):
        cell = Image.new('RGBA', (18, 18), (20, 26, 36, 255)); cell.alpha_composite(render(centred(spiral_staircase(n)), PURPLE, 'a'), (1, 1))
        strip.paste(cell.resize((36, 36), Image.NEAREST), (n * 170 + 4, 172)); strip.paste(cell, (n * 170 + 50, 182))
    strip.convert('RGB').save(sys.argv[2])
    sys.exit()
gui = os.path.join(OUT, 'gui', 'mode_icons')
os.makedirs(gui, exist_ok=True)
for v in 'abcd':
    sheet = Image.new('RGBA', (512, 16), (0, 0, 0, 0))
    prev = Image.new('RGBA', (20 * 20, 20), (20, 26, 36, 255))
    for n, (make, cat) in enumerate(MODES):
        cell = render(centred(A_GLYPHS.get(make, make)()) if v == 'a' else make(), cat, v)
        sheet.paste(cell, (n * 16, 0))
        prev.alpha_composite(cell, (n * 20 + 2, 2))
    sheet.save(os.path.join(gui, v + '.png'))
    prev.resize((prev.width * 4, prev.height * 4), Image.NEAREST).save(os.path.join(HERE, 'modes-' + v + '.png'))
