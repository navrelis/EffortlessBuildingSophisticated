"""Draws the wheel's mode glyphs: textures/gui/wheel_icons.png, 512x32, one 16x16 cell per BuildModeEnum ordinal.
Row 0 is the main layer, row 1 the shade layer (both white with alpha; RadialMenu tints them).
Usage: py make_wheel_icons.py <out.png> [preview.png]"""
import math, sys
from PIL import Image

MAIN, SHADE = 0, 1
SIDE = 150  # alpha of side faces in the shade layer


class Icon:
    def __init__(self):
        self.p = {}

    def px(self, x, y, layer=MAIN, a=255):
        if 0 <= x < 16 and 0 <= y < 16:
            self.p[(x, y)] = (layer, a)

    def rect(self, x0, y0, x1, y1, layer=MAIN, a=255):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                self.px(x, y, layer, a)

    def where(self, fn, layer=MAIN, a=255):
        for x in range(16):
            for y in range(16):
                if fn(x, y):
                    self.px(x, y, layer, a)

    def clear(self, fn):
        for k in [k for k in self.p if fn(*k)]:
            del self.p[k]

    def extrude(self, d):
        """Oblique depth: the main silhouette is pushed d px up-right; new pixels are top (bright) or side faces."""
        front = {k for k, v in self.p.items() if v[0] == MAIN}
        for k in range(1, d + 1):
            for (x, y) in front:
                t = (x + k, y - k)
                if t in front or t in self.p:
                    continue
                top = (x, y - 1) not in front
                self.px(t[0], t[1], SHADE, 255 if top else SIDE)


def ell(cx, cy, rx, ry):
    return lambda x, y: ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1


def disabled():
    i = Icon()
    i.where(lambda x, y: 5.2 <= math.hypot(x - 7.5, y - 7.5) <= 7.1)
    i.where(lambda x, y: abs((x - 7.5) + (y - 7.5)) <= 1 and math.hypot(x - 7.5, y - 7.5) <= 6)
    return i


def single():
    i = Icon(); i.rect(4, 7, 8, 11); i.extrude(3); return i


def line():
    i = Icon(); i.rect(1, 8, 11, 11); i.extrude(3)
    i.clear(lambda x, y: (x in (4, 8) and y >= 8) or (x - (8 - y) in (4, 8) and y < 8)); return i


def wall():
    i = Icon(); i.rect(2, 4, 12, 14); i.extrude(2)
    i.clear(lambda x, y: y >= 4 and x <= 12 and (x in (5, 9) or y in (7, 11))); return i


def floor():
    i = Icon(); i.rect(1, 11, 9, 12); i.extrude(5)
    i.clear(lambda x, y: y < 11 and (x - (11 - y)) in (3, 6) and x - (11 - y) <= 8); return i


def cube():
    i = Icon(); i.rect(2, 5, 10, 13); i.extrude(4)
    i.clear(lambda x, y: (y >= 5 and x <= 10 and (x == 6 or y == 9)) or (y < 5 and x - (5 - y) == 6)
            or (x > 10 and y + (x - 10) == 9)); return i


def diagonal_line():
    i = Icon(); i.rect(1, 11, 4, 14); i.rect(5, 7, 8, 10); i.rect(9, 3, 12, 6); i.extrude(2); return i


def diagonal_wall():
    i = Icon()
    for x in range(1, 13):
        top = 8 - (x - 1) // 2
        i.rect(x, top, x, top + 6)
    i.extrude(2)
    i.clear(lambda x, y: x in (4, 8) and (x, y) in i.p and i.p[(x, y)][0] == MAIN); return i


def slope_floor():
    i = Icon()
    i.where(lambda x, y: 1 <= x <= 11 and y <= 13 and y >= 13 - (x - 1) * 0.8)
    i.extrude(3); return i


def stairs():
    i = Icon(); i.rect(1, 10, 4, 13); i.rect(5, 6, 8, 13); i.rect(9, 2, 12, 13); i.extrude(2); return i


def spiral_staircase():
    i = Icon()
    for x in range(16):
        for y in range(16):
            dx, dy = x - 7.5, y - 7.5
            r = math.hypot(dx, dy)
            turn = ((math.atan2(dy, dx) + math.pi / 2) % (2 * math.pi)) / (2 * math.pi) * 6
            step = int(turn)
            # Six treads seen from above, brighter as they rise; 1 px gaps between them
            if 2.6 <= r <= 7.3 and abs(math.sin((turn - step) * math.pi)) * r > 0.9 and step < 5:
                i.px(x, y, MAIN, 95 + step * 40)
    i.where(lambda x, y: math.hypot(x - 7.5, y - 7.5) <= 1.5, SHADE)
    return i


def circle():
    i = Icon(); i.where(lambda x, y: 5.0 <= math.hypot(x - 7.5, y - 7.5) <= 7.1); return i


def cylinder():
    i = Icon()
    i.where(lambda x, y: (abs(x - 7.5) <= 5.5 and 4.5 <= y <= 11.5) or ell(7.5, 11.5, 5.6, 2.6)(x, y))
    i.where(ell(7.5, 4.5, 5.6, 2.6), SHADE)
    return i


def dome():
    i = Icon()
    i.where(lambda x, y: math.hypot(x - 7.5, y - 12.5) <= 6.8 and y <= 12)
    i.where(lambda x, y: (x, y) in i.p and math.hypot(x - 5, y - 8) > 6.6, SHADE, SIDE)
    i.rect(1, 13, 14, 13, SHADE)
    return i


def torus():
    i = Icon()
    i.where(ell(7.5, 9.5, 7.2, 4.2), SHADE, SIDE)
    i.where(ell(7.5, 7.5, 7.2, 4.2))
    i.clear(ell(7.5, 7.2, 3.2, 1.4))
    return i


def sphere():
    i = Icon()
    disc = lambda x, y: math.hypot(x - 7.5, y - 7.5) <= 6.8
    i.where(disc)
    i.where(lambda x, y: disc(x, y) and math.hypot(x - 5, y - 5) > 7.4, SHADE, SIDE)
    return i


def arch():
    i = Icon()
    i.where(lambda x, y: (math.hypot(x - 6.5, y - 9) <= 5.8 and y <= 9) or (1 <= x <= 12 and 9 <= y <= 14))
    i.clear(lambda x, y: (math.hypot(x - 6.5, y - 9) <= 2.8 and y <= 9) or (4 <= x <= 9 and y >= 9))
    i.extrude(2); return i


def pyramid():
    i = Icon()
    for tier, w in enumerate((2, 6, 10, 14)):
        y = 2 + tier * 3
        i.rect(8 - w // 2, y, 7, y + 2)
        i.rect(8, y, 7 + w // 2, y + 2, SHADE, SIDE)
        i.rect(8 - w // 2, y, 7 + w // 2, y, SHADE)
    return i


def cone():
    i = Icon()
    body = lambda x, y: (1.5 <= y <= 12 and abs(x - 7.5) <= (y - 1) * 0.55) or ell(7.5, 12, 6, 2.2)(x, y)
    i.where(body)
    i.where(lambda x, y: body(x, y) and x - 7.5 > (y - 1) * 0.2, SHADE, SIDE)
    return i


def terrain_mound():
    i = Icon()
    top = lambda x: 13 - 8.5 * math.exp(-((x - 7.5) / 4.6) ** 2)
    i.where(lambda x, y: top(x) <= y <= 13)
    i.where(lambda x, y: top(x) <= y <= min(13, top(x) + 2), SHADE)
    return i


# BuildModeEnum order
ICONS = [disabled, single, line, wall, floor, cube, diagonal_line, diagonal_wall, slope_floor, stairs,
         spiral_staircase, circle, cylinder, dome, torus, sphere, arch, pyramid, cone, terrain_mound]

out = Image.new('RGBA', (512, 32), (0, 0, 0, 0))
for n, make in enumerate(ICONS):
    for (x, y), (layer, a) in make().p.items():
        out.putpixel((n * 16 + x, layer * 16 + y), (255, 255, 255, a))
out.save(sys.argv[1])

if len(sys.argv) > 2:
    z = 6
    prev = Image.new('RGBA', (10 * 20, 2 * 20), (30, 34, 42, 255))
    for n in range(len(ICONS)):
        ox, oy = (n % 10) * 20 + 2, (n // 10) * 20 + 2
        for layer, col in ((1, (110, 190, 255)), (0, (255, 255, 255))):
            for x in range(16):
                for y in range(16):
                    a = out.getpixel((n * 16 + x, layer * 16 + y))[3]
                    if a:
                        b = prev.getpixel((ox + x, oy + y))
                        prev.putpixel((ox + x, oy + y), tuple((col[c] * a + b[c] * (255 - a)) // 255 for c in range(3)) + (255,))
    prev.resize((prev.width * z, prev.height * z), Image.NEAREST).save(sys.argv[2])
