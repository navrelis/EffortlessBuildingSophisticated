"""Draws the mod's GUI and item art in the Modern wheel style.
Usage: py make_art.py <textures dir>      (…/assets/effortlessbuildingexpanded/textures)
Reads the wheel glyphs from ../2026-12-06_1934_worker-wheel/make_wheel_icons.py and the layout templates in old/
(modifiers.png panel geometry, create_icons.png / widgets.png cells that the mod does not draw)."""
import math, os, random, sys
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
exec(open(os.path.join(HERE, '..', '2026-12-06_1934_worker-wheel', 'make_wheel_icons.py')).read().split('# BuildModeEnum order')[0])
OUT = sys.argv[1]

# ---- palette (Modern wheel: WheelStyle.Preset.MODERN, category colours mixed 30 % with white as RadialMenu does) ----
WHITE = (242, 245, 250)      # icon main
DIM = (174, 182, 194)        # dim text / off states
INK = (11, 14, 20)           # outline
BASE = (20, 26, 36)          # panel
SIDE_BG = (30, 38, 52)       # button
EDGE = (44, 56, 75)
EDGE_HI = (58, 72, 95)
ACCENT = (191, 230, 255)     # hover
SELECTED = (47, 134, 224)    # selected
BLUE, PURPLE, GREEN, YELLOW, BROWN = (77, 166, 255), (177, 126, 232), (126, 212, 128), (225, 232, 118), (175, 139, 103)
AXIS = {'x': (235, 87, 87), 'y': (88, 190, 96), 'z': (47, 134, 224)}


def bake(icon, shade=BLUE):
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for (x, y), (layer, a) in icon.p.items():
        col = WHITE if layer == MAIN else shade if layer == SHADE else layer
        img.putpixel((x, y), col + (a,))
    return img


def backing(col, a=150):
    """The Modern 'selected' fill, baked behind an on-state icon."""
    img = Image.new('RGBA', (16, 16), col + (a,))
    for c in ((0, 0), (15, 0), (0, 15), (15, 15)):
        img.putpixel(c, (0, 0, 0, 0))
    return img


def on(icon_img, col=SELECTED):
    return Image.alpha_composite(backing(col), icon_img)


def smap(rows, legend=None):
    """Hand-drawn glyph: '#' main, '+' shade, '-' shade side face, 'd' dim."""
    legend = legend or {}
    base = {'#': (MAIN, 255), '+': (SHADE, 255), '-': (SHADE, SIDE), 'd': (DIM, 255)}
    base.update(legend)
    i = Icon()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in base:
                i.px(x, y, *base[ch])
    return i


def flip(icon):
    i = Icon()
    i.p = {(15 - x, y): v for (x, y), v in icon.p.items()}
    return i


def top_shade(i, n=2):
    body = set(i.p)
    for (x, y) in body:
        if (x, y - n) not in body:
            i.p[(x, y)] = (SHADE, 255)
    return i


# ---- side buttons (row 0) ----
def modifiers():
    i = Icon()
    i.rect(1, 5, 5, 10); i.rect(10, 5, 14, 10, SHADE)
    for y in (1, 5, 9, 13):
        i.rect(7, y, 8, y + 1, DIM)
    return i


def undo():
    return smap([
        '................',
        '................',
        '....#...........',
        '...##...........',
        '..#######.......',
        '.#########......',
        '..#########+....',
        '...##....+++....',
        '....#.....+++...',
        '..........+++...',
        '..........+++...',
        '.........+++....',
        '...+++++++++....',
        '...++++++++.....',
        '................',
        '................'])


def replace_generic():
    i = Icon()
    i.rect(1, 9, 6, 14); i.rect(9, 1, 14, 6, SHADE)
    for k in range(3):
        i.px(6 + k, 9 - k, DIM); i.px(7 + k, 9 - k, DIM)
    return i


def wind(i, rows):
    for (x1, y, hook) in rows:
        i.rect(1, y, x1, y); i.rect(1, y + 1, x1 - 1, y + 1)
        if hook < 0:
            i.rect(x1, y - 1, x1 + 1, y - 1); i.rect(x1 - 1, y - 2, x1, y - 2)
        elif hook > 0:
            i.rect(x1 - 1, y + 2, x1, y + 2); i.rect(x1 - 2, y + 3, x1 - 1, y + 3)
    return i


def replace_air():
    i = wind(Icon(), [(11, 4, -1), (10, 10, 1)])
    i.rect(1, 7, 14, 8, SHADE)
    return i


def replace_blocks_and_air():
    i = Icon(); i.rect(8, 9, 12, 13); i.extrude(2)
    wind(i, [(8, 3, -1)]); i.rect(1, 6, 6, 7, SHADE); i.rect(1, 10, 5, 10); i.rect(1, 11, 4, 11)
    return i


def replace_blocks():
    i = Icon()
    i.rect(6, 2, 13, 9, SHADE, SIDE); i.rect(6, 2, 13, 2, SHADE); i.rect(13, 2, 13, 9, SHADE)
    i.clear(lambda x, y: 1 <= x <= 10 and 5 <= y <= 14)
    i.rect(2, 6, 9, 13)
    return i


def replace_filtered():
    i = Icon()
    for y, (a, b) in enumerate([(1, 11), (1, 11), (2, 10), (3, 9), (4, 8), (5, 7), (5, 7), (5, 7), (5, 7), (5, 7), (5, 6)], start=2):
        i.rect(a, y, b, y)
    i.rect(10, 9, 14, 13, SHADE); i.rect(10, 9, 14, 9, SHADE, SIDE)
    return i


def protect():
    i = Icon()
    for y in range(1, 14):
        inset = max(0, y - 8)
        i.rect(2 + inset, y, 7, y); i.rect(8, y, 13 - inset, y, SHADE)
    i.clear(lambda x, y: (x in (7, 8) and 4 <= y <= 8) or (6 <= x <= 9 and 4 <= y <= 5))
    return i


# ---- mode options (rows 2-5) ----
def speed(fast):
    i = Icon()
    if not fast:
        for y in range(3, 13):
            n = min(y - 3, 12 - y); i.rect(5, y, 5 + 2 * n, y)
    else:
        for y in range(3, 13):
            n = min(y - 3, 12 - y); i.rect(2, y, 2 + n, y); i.rect(8, y, 8 + n, y, SHADE)
    return i


def wall_fill(hollow):
    i = Icon(); i.rect(2, 4, 12, 13)
    if hollow:
        i.clear(lambda x, y: 5 <= x <= 9 and 7 <= y <= 10)
    i.extrude(2); return i


def cube_fill(kind):
    i = Icon()
    if kind == 'skeleton':
        for (ox, oy, layer) in ((4, -4, SHADE), (0, 0, MAIN)):
            for k in range(9):
                i.px(2 + ox + k, 5 + oy, layer); i.px(2 + ox + k, 13 + oy, layer); i.px(2 + ox, 5 + oy + k, layer); i.px(10 + ox, 5 + oy + k, layer)
        for k in range(1, 4):
            for (x, y) in ((2, 5), (10, 5), (10, 13), (2, 13)):
                i.px(x + k, y - k, SHADE, SIDE)
        return i
    i.rect(2, 5, 10, 13)
    if kind == 'hollow':
        i.clear(lambda x, y: 4 <= x <= 8 and 7 <= y <= 11)
    i.extrude(4); return i


def raised_edge(long):
    i = Icon(); i.rect(2, 4, 13, 11, SHADE, 130)
    if long:
        i.rect(2, 6, 13, 7, SHADE); i.rect(2, 4, 13, 5)
    else:
        i.rect(9, 4, 10, 11, SHADE); i.rect(11, 4, 13, 11)
    return i


def circle_start(center):
    i = Icon(); i.where(lambda x, y: 5.0 <= math.hypot(x - 7.5, y - 7.5) <= 7.1, SHADE)
    if center:
        i.rect(6, 7, 9, 8); i.rect(7, 6, 8, 9)
    else:
        i.clear(lambda x, y: x <= 5 and y <= 5)
        i.rect(1, 2, 4, 3); i.rect(2, 1, 3, 4)
    return i


def thickness(n):
    i = Icon(); w = n * 3 - 1; x0 = 8 - (w + 1) // 2
    for c in range(n):
        i.rect(x0 + c * 3, 3, x0 + c * 3 + 1, 12, MAIN if c == n // 2 else SHADE)
    return i


def player():
    i = Icon()
    i.where(lambda x, y: math.hypot(x - 7.5, y - 3.5) <= 2.6)
    i.where(lambda x, y: 7 <= y <= 13 and ((x - 7.5) / 5.6) ** 2 + ((y - 13.5) / 6.8) ** 2 <= 1, SHADE)
    return i


def block_anchor(corner):
    i = Icon()
    for k in range(2, 14):
        for t in (2, 3, 12, 13):
            i.px(k, t, SHADE); i.px(t, k, SHADE)
    c = 2 if corner else 7
    i.clear(lambda x, y: c - 3 <= x <= c + 4 and c - 3 <= y <= c + 4 and (c - 1 <= x <= c + 2 or c - 1 <= y <= c + 2))
    i.rect(c, c - 2, c + 1, c + 3); i.rect(c - 2, c, c + 3, c + 1)
    if corner:
        i.clear(lambda x, y: x < 1 or y < 1)
    return i


def axes(shown):
    i = Icon()
    col = (lambda k: (MAIN, 255)) if shown else (lambda k: (DIM, 170))
    for k in range(5):
        for t in (0, 1):
            i.px(6 - k + t, 10 + k, *col('z'))
            i.px(8 + k + t, 10 + k, *col('x'))
    i.rect(7, 2, 8, 9, *col('y'))
    return i


def area(shown):
    i = Icon()
    if shown:
        i.rect(3, 3, 12, 12, ACCENT, 190)
        for k in range(3, 13):
            for t in (3, 12):
                i.px(k, t); i.px(t, k)
    else:
        for k in range(3, 13):
            for t in (3, 12):
                if k % 2:
                    i.px(k, t, DIM, 170); i.px(t, k, DIM, 170)
    return i


LETTERS = {
    'x': ['##..##', '##..##', '.####.', '..##..', '..##..', '.####.', '##..##', '##..##'],
    'y': ['##..##', '##..##', '##..##', '.####.', '..##..', '..##..', '..##..', '..##..'],
    'z': ['######', '######', '....##', '...##.', '..##..', '.##...', '######', '######'],
}


def letter(ch, lit):
    i = Icon()
    for y, row in enumerate(LETTERS[ch]):
        for x, c in enumerate(row):
            if c == '#':
                i.px(5 + x, 4 + y, MAIN if lit else DIM, 255 if lit else 170)
    return i


def alternate(lit):
    i = Icon()
    for x in range(16):
        for y in range(16):
            dx, dy = x - 7, y - 7
            if math.hypot(dx, dy) <= 6.3 and dx != 0 and dy != 0:
                if lit:
                    i.px(x, y, MAIN if (dx < 0) == (dy < 0) else SHADE)
                else:
                    i.px(x, y, DIM, 170 if (dx < 0) == (dy < 0) else 90)
    return i


def mini_preview():
    i = Icon(); i.rect(5, 7, 8, 10); i.extrude(2)
    for (cx, sx) in ((1, 1), (14, -1)):
        for (cy, sy) in ((1, 1), (14, -1)):
            for k in range(4):
                i.px(cx + sx * k, cy, DIM); i.px(cx, cy + sy * k, DIM)
    return i


def noise(on_):
    i = Icon()
    if on_:
        hs = [9, 9, 5, 5, 10, 10, 3, 3, 8, 8, 6, 6, 11, 11]
    else:
        hs = [round(7.5 - 3.4 * math.sin(k / 13 * 2 * math.pi)) for k in range(14)]
    for k, h in enumerate(hs):
        prev = hs[k - 1] if k else h
        i.rect(1 + k, min(h, prev), 1 + k, max(h, prev) + 1)
    if on_:
        for (x, y) in ((3, 12), (8, 13), (12, 6), (6, 1)):
            i.px(x, y, SHADE)
    else:
        i.rect(1, 13, 14, 13, SHADE, SIDE)
    return i


def terrain(kind):
    i = Icon()
    if kind == 'slope':
        i.where(lambda x, y: 1 <= x <= 14 and y <= 13 and y >= 13 - (x - 1) * 0.85)
    elif kind == 'flat':
        i.rect(1, 8, 14, 13)
    elif kind == 'mountain':
        i.where(lambda x, y: (1 <= y <= 13 and abs(x - 5.5) <= (y - 0.5) * 0.42) or (6 <= y <= 13 and abs(x - 11) <= (y - 5.5) * 0.45))
        i.clear(lambda x, y: x > 14 or x < 1)
    elif kind == 'wall':
        i.rect(1, 11, 14, 13); i.rect(5, 2, 10, 10)
    return top_shade(i)


def sliders():
    i = Icon()
    for (y, kx) in ((3, 9), (7, 3), (11, 8)):
        i.rect(1, y, 14, y + 1, SHADE)
        i.clear(lambda x, yy: kx - 1 <= x <= kx + 4 and y - 1 <= yy <= y + 2)
        i.rect(kx, y - 1, kx + 3, y + 2)
    return i


def caps_open():
    i = cylinder()
    i.clear(ell(7.5, 4.6, 4.4, 1.7))
    i.where(ell(7.5, 4.6, 4.4, 1.7), INK, 170)
    return i


def icons_png():
    sheet = Image.new('RGBA', (256, 256), (0, 0, 0, 0))

    def put(col, row, img):
        sheet.paste(img, (col * 16, row * 16))

    row0 = [bake(modifiers()), bake(undo()), bake(flip(undo())), bake(replace_generic(), PURPLE), bake(replace_air(), PURPLE),
            bake(replace_blocks_and_air(), PURPLE), bake(replace_blocks(), PURPLE), bake(replace_filtered(), PURPLE), bake(protect(), GREEN)]
    modes = [(disabled, BLUE), (single, BLUE), (line, BLUE), (wall, BLUE), (floor, BLUE), (cube, BLUE), (diagonal_line, PURPLE),
             (diagonal_wall, PURPLE), (slope_floor, PURPLE), (circle, GREEN), (cylinder, GREEN), (sphere, GREEN), (pyramid, YELLOW),
             (cone, YELLOW), (dome, GREEN)]
    row1 = [bake(f(), c) for f, c in modes]
    row2 = [bake(speed(False)), bake(speed(True)), bake(wall_fill(False)), bake(wall_fill(True)), bake(cube_fill('full')),
            bake(cube_fill('hollow')), bake(cube_fill('skeleton')), bake(raised_edge(False), PURPLE), bake(raised_edge(True), PURPLE),
            bake(circle_start(False), GREEN), bake(circle_start(True), GREEN), bake(thickness(1)), bake(thickness(3)), bake(thickness(5))]
    row3 = [bake(player()), bake(block_anchor(False)), bake(block_anchor(True)), bake(axes(False)), on(bake(axes(True))),
            bake(area(False)), on(bake(area(True)))]
    for ch in 'xyz':
        row3 += [bake(letter(ch, False)), on(bake(letter(ch, True)), AXIS[ch])]
    row3 += [bake(alternate(False)), on(bake(alternate(True), PURPLE))]
    row4 = [bake(mini_preview()), bake(noise(False), BROWN), bake(noise(True), BROWN), bake(terrain_mound(), BROWN),
            bake(terrain('slope'), BROWN), bake(terrain('flat'), BROWN), bake(terrain('mountain'), BROWN), bake(terrain('wall'), BROWN),
            bake(sliders())]
    row5 = [bake(arch(), YELLOW), bake(torus(), GREEN), bake(spiral_staircase(), PURPLE), bake(stairs(), PURPLE),
            bake(caps_open(), GREEN), bake(cylinder(), GREEN)]
    for r, row in enumerate((row0, row1, row2, row3, row4, row5)):
        for c, img in enumerate(row):
            put(c, r, img)
    sheet.save(os.path.join(OUT, 'gui', 'icons.png'))
    return sheet


# ---- widgets.png / create_icons.png: only the cells the mod draws ----
def box(img, x0, y0, w, h, fill, border, corner=None):
    for x in range(w):
        for y in range(h):
            edge = x in (0, w - 1) or y in (0, h - 1)
            img.putpixel((x0 + x, y0 + y), (border if edge else fill) + (255,))
    if corner is not None:
        for c in ((0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1)):
            img.putpixel((x0 + c[0], y0 + c[1]), corner + (255,))


def mix(a, b, t):
    return tuple(round(a[k] * (1 - t) + b[k] * t) for k in range(3))


def widgets_png():
    img = Image.open(os.path.join(HERE, 'old', 'gui', 'widgets.png')).convert('RGBA')
    box(img, 0, 0, 18, 18, SIDE_BG, EDGE_HI, EDGE)                                  # BUTTON
    box(img, 18, 0, 18, 18, mix(SIDE_BG, ACCENT, 0.4), ACCENT, mix(SIDE_BG, ACCENT, 0.6))  # BUTTON_HOVER
    box(img, 36, 0, 18, 18, BASE, EDGE, BASE)                                       # BUTTON_DOWN (inactive)
    for n, col in enumerate((EDGE, WHITE, GREEN, (240, 200, 80), (235, 87, 87))):   # INDICATOR off, white, green, yellow, red
        img.paste((0, 0, 0, 0), (n * 18, 18, n * 18 + 18, 24))
        box(img, n * 18 + 2, 19, 14, 4, col, mix(col, INK, 0.45), None)
    img.save(os.path.join(OUT, 'gui', 'widgets.png'))


def create_icons_png():
    img = Image.open(os.path.join(HERE, 'old', 'gui', 'create_icons.png')).convert('RGBA')
    plus = Icon(); plus.rect(7, 3, 8, 12); plus.rect(3, 7, 12, 8)
    back = Icon()
    for y in range(3, 13):
        d = int(abs(y - 7.5))
        for x0 in (2, 8):
            back.rect(x0 + d, y, x0 + d + 1, y)
    for (cell, icon) in (((0, 0), plus), ((80, 160), back)):
        img.paste((0, 0, 0, 0), (cell[0], cell[1], cell[0] + 16, cell[1] + 16))
        img.paste(bake(icon), cell)
    img.save(os.path.join(OUT, 'gui', 'create_icons.png'))


# ---- modifiers.png: the three entry panels keep their geometry, colours and glyphs are new ----
def scaled(img, z):
    return img.resize((img.width * z, img.height * z), Image.NEAREST)


def array_glyph():
    i = Icon()
    i.rect(1, 9, 4, 12, SHADE, SIDE); i.rect(6, 6, 9, 9, SHADE); i.rect(11, 3, 14, 6)
    return i


# Entry panel geometry (x, y, width of the old sprite's field interiors, 16 high; y relative to the panel):
# 'p' text field with a pointer on its left, 't' text field, 'b' icon button place, 'pb' icon button place with a pointer
FIELDS = [
    [('p', 47, 20, 19), ('t', 70, 20, 16), ('t', 90, 20, 16), ('p', 47, 42, 19)],
    [('p', 47, 20, 37), ('t', 88, 20, 34), ('t', 126, 20, 34), ('b', 164, 20, 16), ('b', 184, 20, 16), ('pb', 47, 42, 19),
     ('b', 68, 42, 16), ('b', 86, 42, 16), ('p', 132, 42, 28), ('b', 164, 42, 16), ('b', 184, 42, 16)],
    [('p', 47, 20, 37), ('t', 88, 20, 34), ('t', 126, 20, 34), ('b', 164, 20, 16), ('b', 184, 20, 16), ('p', 47, 42, 28),
     ('b', 79, 42, 16), ('p', 132, 42, 28), ('b', 164, 42, 16), ('b', 184, 42, 16)],
]


def modifiers_png(sheet):
    old = Image.open(os.path.join(HERE, 'old', 'gui', 'modifiers.png')).convert('RGBA')
    img = Image.new('RGBA', (256, 256), (0, 0, 0, 0))
    glyphs = [bake(array_glyph()), bake(modifiers()), bake(alternate(True), PURPLE)]
    for p in range(3):
        oy = p * 64
        box(img, 0, oy, 226, 15, SIDE_BG, INK, None)                 # header
        img.paste(EDGE_HI + (255,), (1, oy + 1, 225, oy + 2))
        img.paste(SELECTED + (255,), (1, oy + 12, 225, oy + 14))
        box(img, 1, oy + 16, 224, 48, BASE, INK, None)                # body
        box(img, 2, oy + 17, 222, 46, BASE, EDGE, None)
        box(img, 8, oy + 21, 36, 36, SLOT, EDGE, None)                # glyph tile
        img.alpha_composite(scaled(glyphs[p], 2), (10, oy + 23))
        for (kind, x, y, w) in FIELDS[p]:
            y += oy
            if 'p' in kind:
                img.paste(DIM + (255,), (x + 1, y + 6, x + 2, y + 10)); img.paste(DIM + (255,), (x, y + 7, x + 1, y + 9))
                x += 3; w -= 3
            if 'b' in kind:
                box(img, x - 1, y - 1, 18, 18, BASE, EDGE, BASE)
            else:
                box(img, x - 1, y - 1, w + 2, 18, SLOT, EDGE_HI, EDGE)
        if p:                                                          # radius glyph left of the radius field
            cx, cy = 117, oy + 55
            for x in range(cx, cx + 12):
                for y in range(cy - 11, cy + 1):
                    d = math.hypot(x - cx, y - cy)
                    if 10.5 <= d < 11.5 or (d < 11.5 and (x == cx or y == cy)):
                        img.putpixel((x, y), DIM + (255,))
                    elif d < 8 and x - cx == cy - y and d > 1.5:
                        img.putpixel((x, y), WHITE + (255,))
    # small sprites right of the panels
    box(img, 234, 0, 9, 9, (15, 20, 29), (96, 108, 130), None)   # ENABLE_BUTTON_BACKGROUND
    sprites = {
        (243, 0): (GREEN, ['..........', '........##', '.......##.', '......##..', '#....##...', '##..##....', '.####.....', '..##......', '..........']),
        (234, 9): (WHITE, ['.........', '....#....', '...###...', '..#####..', '....#....', '....#....', '....#....', '....#....', '.........']),
        (243, 9): (WHITE, ['.........', '....#....', '....#....', '....#....', '....#....', '..#####..', '...###...', '....#....', '.........']),
        (234, 18): (WHITE, ['...###...', '.#######.', '.........', '..#####..', '..#.#.#..', '..#.#.#..', '..#.#.#..', '..#####..', '.........']),
    }
    for (x0, y0), (col, rows) in sprites.items():
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch == '#':
                    img.putpixel((x0 + x, y0 + y), col + (255,))
    img.save(os.path.join(OUT, 'gui', 'modifiers.png'))


def building_icons_png(sheet):
    """Not referenced by the code; kept in the same 2x4 grid of 20 px tiles with the new glyphs."""
    old = Image.open(os.path.join(HERE, 'old', 'gui', 'building_icons.png')).convert('RGBA')
    img = Image.new('RGBA', (256, 256), (0, 0, 0, 0))
    for y in range(80):
        for x in range(40, 80):
            if old.getpixel((x, y))[3]:
                img.putpixel((x, y), DIM + (255,))
    cells = {(0, 0): (0, 3), (0, 1): (1, 3), (1, 1): (2, 3), (0, 2): (3, 3), (1, 2): (4, 3), (0, 3): (5, 3), (1, 3): (6, 3)}
    for cx in range(2):
        for cy in range(4):
            box(img, cx * 20, cy * 20, 20, 20, SIDE_BG, EDGE, None)
    for (cx, cy), (u, v) in cells.items():
        img.alpha_composite(sheet.crop((u * 16, v * 16, u * 16 + 16, v * 16 + 16)), (cx * 20 + 2, cy * 20 + 2))
    img.save(os.path.join(OUT, 'gui', 'building_icons.png'))


# ---- bag screens ----
PANEL = (26, 33, 48)
SLOT = (15, 20, 29)
TIER = {'iron': ((216, 220, 226), (120, 128, 140)), 'gold': ((250, 214, 74), (176, 122, 24)), 'diamond': ((92, 232, 220), (30, 140, 140)),
        'emerald': ((84, 214, 120), (24, 128, 66)), 'omega': ((255, 104, 200), (160, 40, 124)), 'leather': ((198, 140, 92), (122, 78, 46))}


def container(name, h, rows, accent):
    w = 176
    img = Image.new('RGBA', (256, 256), (0, 0, 0, 0))
    for y in range(h):
        for x in range(w):
            cx, cy = min(x, w - 1 - x), min(y, h - 1 - y)
            if cx + cy < 2:
                continue
            edge = cx == 0 or cy == 0 or cx + cy == 2
            col = INK if edge else PANEL
            if not edge and (cy == 1 or cx == 1 or cx + cy == 3):
                col = EDGE if (y == 1 or x == 1 or (y < 4 and x < 4)) else (20, 26, 36)
            if not edge and y in (1, 2) and 3 <= x <= w - 4:
                col = accent
            img.putpixel((x, y), col + (255,))
    for (y, x0, n) in rows:
        for k in range(n):
            sx, sy = x0 - 1 + k * 18, y - 1
            for dx in range(18):
                for dy in range(18):
                    col = SLOT
                    if dx == 0 or dy == 0:
                        col = INK
                    elif dx == 17 or dy == 17:
                        col = EDGE
                    img.putpixel((sx + dx, sy + dy), col + (255,))
    img.save(os.path.join(OUT, 'gui', 'container', name + '.png'))


def containers():
    inv = lambda y: [(y, 8, 9), (y + 18, 8, 9), (y + 36, 8, 9), (y + 58, 8, 9)]
    container('randomizerbag', 134, [(20, 44, 5)] + inv(51), TIER['leather'][0])
    container('goldenrandomizerbag', 134, [(20, 8, 9)] + inv(51), TIER['gold'][0])
    container('diamondrandomizerbag', 167, [(18, 8, 9), (36, 8, 9), (54, 8, 9)] + inv(84), TIER['diamond'][0])
    container('omegarandomizerbag', 221, [(18 + k * 18, 8, 9) for k in range(6)] + inv(138), TIER['omega'][0])


# ---- items ----
def paint(rows, pal):
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in pal:
                img.putpixel((x, y), pal[ch] + (255,))
    return img


PLATE = [
    '..OOOOOOOOOOOO..',
    '.OTTTTTTTTTTTtO.',
    'OTLLLLLLLLLLLPtO',
    'OTLPPPPPPPPPPDtO',
    'OTLPPPPPPPPPPDtO',
    'OTLPPPPPPPPPPDtO',
    'OTLPPPPPPPPPPDtO',
    'OTLPPPPPPPPPPDtO',
    'OTLPPPPPPPPPPDtO',
    'OTLPPPPPPPPPPDtO',
    'OTLPPPPPPPPPPDtO',
    'OTLPPPPPPPPPPDtO',
    'OTLPPPPPPPPPPDtO',
    'OtPDDDDDDDDDDDtO',
    '.OttttttttttttO.',
    '..OOOOOOOOOOOO..']


def plate(tier):
    hi, lo = TIER[tier]
    return paint(PLATE, {'O': INK, 'T': hi, 't': lo, 'L': EDGE_HI, 'P': (38, 48, 66), 'D': (24, 31, 43)})


def pips(img, n, col):
    if n >= 5:
        for x in range(4, 12):
            img.putpixel((x, 12), col + (255,))
    else:
        x0 = 8 - n
        for k in range(n):
            img.putpixel((x0 + k * 2, 12), col + (255,))


def building_upgrade(tier, n):
    img = plate(tier); hi, lo = TIER[tier]
    i = Icon(); i.rect(4, 6, 8, 10); i.extrude(3)
    for (x, y), (layer, a) in i.p.items():
        img.putpixel((x, y), (WHITE if layer == MAIN else hi if a == 255 else lo) + (255,))
    pips(img, n, hi)
    return img


def reach_upgrade(tier, n):
    img = plate(tier); hi, lo = TIER[tier]
    for k in range(6):
        for t in (0, 1):
            img.putpixel((9 - k + t, 5 + k), WHITE + (255,))
    for (x, y) in [(x, y) for x in range(7, 12) for y in (3, 4)] + [(x, y) for x in (10, 11) for y in range(3, 8)]:
        img.putpixel((x, y), WHITE + (255,))
    img.putpixel((4, 10), hi + (255,)); img.putpixel((5, 10), hi + (255,))
    pips(img, n, hi)
    return img


BAG = [
    '................',
    '.....oooooo.....',
    '....oKKkkkko....',
    '.....oBBbbo.....',
    '....oBBBBbbo....',
    '...oLLllllmmo...',
    '..oLLlllllllmo..',
    '..oLlllSSSllmo..',
    '.oLlllWWWSlllmo.',
    '.oLlllWWWSllmmo.',
    '.oLlllWWWlllmmo.',
    '.ollllllllmmmmo.',
    '..olllllmmmmmo..',
    '...oooooooooo...',
    '................',
    '................']


def bag(body, band):
    light, mid, dark, outline = body
    hi, lo = TIER[band]
    return paint(BAG, {'o': outline, 'L': light, 'l': mid, 'm': dark, 'K': light, 'k': mid, 'B': hi, 'b': lo, 'W': WHITE, 'S': hi})


LEATHER = ((190, 132, 84), (150, 98, 60), (112, 70, 42), (58, 34, 20))
OMEGA_BODY = ((120, 84, 150), (84, 54, 112), (58, 36, 80), (26, 14, 38))

MATERIALS = {  # light, mid, mid2, dark, outline
    'dirt': ((160, 116, 80), (134, 96, 67), (121, 85, 58), (96, 66, 44), (62, 42, 28)),
    'cobblestone': ((166, 166, 166), (134, 134, 134), (116, 116, 116), (92, 92, 92), (58, 58, 58)),
    'sand': ((236, 226, 186), (219, 207, 163), (209, 196, 150), (188, 174, 128), (132, 120, 84)),
    'cobbled_deepslate': ((104, 104, 108), (80, 80, 84), (68, 68, 72), (52, 52, 56), (28, 28, 32)),
}


def compressed(name):
    light, mid, mid2, dark, outline = MATERIALS[name]
    rnd = random.Random(name)
    img = Image.new('RGBA', (16, 16), outline + (255,))
    for y in range(1, 15):
        for x in range(1, 15):
            col = rnd.choices((mid, mid2, light, dark), (5, 4, 2, 2))[0]
            if x == 1 or y == 1:
                col = light
            elif x == 14 or y == 14:
                col = dark
            img.putpixel((x, y), col + (255,))
    # straps: the bundle is tied, with a stud in the middle
    for k in range(1, 15):
        for t, col in ((7, EDGE_HI), (8, SIDE_BG)):
            img.putpixel((k, t), col + (255,)); img.putpixel((t, k), col + (255,))
    for k in range(1, 15):
        img.putpixel((8, k), SIDE_BG + (255,))
    for (x, y) in ((6, 6), (9, 6), (6, 9), (9, 9)):
        img.putpixel((x, y), INK + (255,))
    for x in range(6, 10):
        for y in range(6, 10):
            if (x, y) not in ((6, 6), (9, 6), (6, 9), (9, 9)):
                img.putpixel((x, y), (INK if x in (6, 9) or y in (6, 9) else WHITE if (x, y) == (7, 7) else DIM) + (255,))
    return img


def items():
    d = os.path.join(OUT, 'item')
    for n, tier in enumerate(('iron', 'gold', 'diamond', 'emerald'), start=1):
        building_upgrade(tier, n).save(os.path.join(d, 'building_upgrade_%d.png' % n))
    building_upgrade('omega', 5).save(os.path.join(d, 'building_upgrade_omega.png'))
    for n, tier in enumerate(('iron', 'gold', 'diamond'), start=1):
        reach_upgrade(tier, n).save(os.path.join(d, 'reachupgrade%d.png' % n))
    bag(LEATHER, 'iron').save(os.path.join(d, 'randomizerbag.png'))
    bag(LEATHER, 'gold').save(os.path.join(d, 'goldenrandomizerbag.png'))
    bag(LEATHER, 'diamond').save(os.path.join(d, 'diamondrandomizerbag.png'))
    bag(OMEGA_BODY, 'omega').save(os.path.join(d, 'omegarandomizerbag.png'))
    for name in MATERIALS:
        compressed(name).save(os.path.join(d, 'compressed_%s.png' % name))


sheet = icons_png()
widgets_png()
create_icons_png()
modifiers_png(sheet)
building_icons_png(sheet)
containers()
items()
