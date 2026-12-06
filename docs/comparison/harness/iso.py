"""Tiny isometric voxel renderer (PIL). render(voxels) -> Image. Viewer looks from +x,+y,+z."""
from PIL import Image, ImageDraw, ImageFont

BG = (24, 26, 32)


def _shade(c, f):
    return tuple(max(0, min(255, int(v * f))) for v in c)


def height_color(lo, hi):
    def f(x, y, z):
        t = 0 if hi == lo else (y - lo) / (hi - lo)
        return (int(70 + 150 * t), int(120 + 90 * t), int(200 - 90 * t))
    return f


def grass_color(vox):
    def f(x, y, z):
        if (x, y + 1, z) not in vox:
            return (104, 170, 62)
        if (x, y + 2, z) not in vox or (x, y + 3, z) not in vox:
            return (134, 96, 60)
        return (128, 128, 132)
    return f


def render(vox, s=8, color=None, rot=0, pad=6):
    vox = set(vox)
    for _ in range(rot % 4):
        vox = {(-z, y, x) for (x, y, z) in vox}
    if not vox:
        return Image.new('RGB', (40, 40), BG)
    ys = [v[1] for v in vox]
    if color is None:
        color = height_color(min(ys), max(ys))
    elif color == 'grass':
        color = grass_color(vox)
    hw, hh = s, s // 2  # half tile width / height; cube side height = s

    def proj(x, y, z):
        return (x - z) * hw, (x + z) * hh - y * s

    pts = [proj(*v) for v in vox]
    minx = min(p[0] for p in pts) - hw - pad
    maxx = max(p[0] for p in pts) + hw + pad
    miny = min(p[1] for p in pts) - pad
    maxy = max(p[1] for p in pts) + 2 * hh + s + pad
    img = Image.new('RGB', (maxx - minx, maxy - miny), BG)
    d = ImageDraw.Draw(img)
    ol = s >= 6
    for (x, y, z) in sorted(vox, key=lambda v: (v[0] + v[1] + v[2], v[1])):
        px, py = proj(x, y, z)
        px -= minx; py -= miny
        c = color(x, y, z)
        T = (px, py); R = (px + hw, py + hh); B = (px, py + 2 * hh); L = (px - hw, py + hh)
        if (x, y + 1, z) not in vox:
            d.polygon([T, R, B, L], fill=c, outline=_shade(c, 0.8) if ol else None)
        if (x, y, z + 1) not in vox:  # left face
            cc = _shade(c, 0.72)
            d.polygon([L, B, (B[0], B[1] + s), (L[0], L[1] + s)], fill=cc, outline=_shade(cc, 0.8) if ol else None)
        if (x + 1, y, z) not in vox:  # right face
            cc = _shade(c, 0.52)
            d.polygon([B, R, (R[0], R[1] + s), (B[0], B[1] + s)], fill=cc, outline=_shade(cc, 0.8) if ol else None)
    return img


def topdown(vox, s=8):
    """Plan view: brightness = column top height."""
    cols = {}
    for (x, y, z) in vox:
        cols[(x, z)] = max(cols.get((x, z), -10 ** 9), y)
    xs = [k[0] for k in cols]; zs = [k[1] for k in cols]
    lo, hi = min(cols.values()), max(cols.values())
    img = Image.new('RGB', ((max(xs) - min(xs) + 1) * s + 12, (max(zs) - min(zs) + 1) * s + 12), BG)
    d = ImageDraw.Draw(img)
    for (x, z), h in cols.items():
        t = 1 if hi == lo else (h - lo) / (hi - lo)
        c = (int(50 + 200 * t), int(70 + 170 * t), int(60 + 60 * t))
        X = 6 + (x - min(xs)) * s; Z = 6 + (z - min(zs)) * s
        d.rectangle([X, Z, X + s - 2, Z + s - 2], fill=c)
    return img


try:
    FONT = ImageFont.truetype('arial.ttf', 14)
except Exception:
    FONT = ImageFont.load_default()


def sheet(panels, cols=4, title=None):
    """panels: list of (Image, caption). Returns one image."""
    cw = max(p[0].width for p in panels) + 10
    rows = [panels[i:i + cols] for i in range(0, len(panels), cols)]
    rh = [max(p[0].height for p in r) + 40 for r in rows]
    top = 30 if title else 0
    img = Image.new('RGB', (cw * min(cols, len(panels)), sum(rh) + top), BG)
    d = ImageDraw.Draw(img)
    if title:
        d.text((8, 6), title, fill=(255, 255, 255), font=FONT)
    y = top
    for r, h in zip(rows, rh):
        for i, (im, cap) in enumerate(r):
            img.paste(im, (i * cw + (cw - im.width) // 2, y + (h - 40 - im.height)))
            for k, line in enumerate(cap.split('\n')):
                d.text((i * cw + 6, y + h - 38 + k * 17), line, fill=(220, 220, 220), font=FONT)
        y += h
    return img
