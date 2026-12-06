"""Faithful Python ports of the shape code in versions/1.21.1/common/.../buildmode/buildmodes/*.java
(identical on all 18 branches apart from MC mappings). Java semantics kept where they matter:
(int) truncation toward zero, Math.round = floor(x+0.5), Mth.sin/cos lookup table, long hash bit ops.
Every function returns a set of (x, y, z)."""
import math

_SIN = [math.sin(i * math.pi * 2.0 / 65536.0) for i in range(65536)]


def msin(v):  # net.minecraft.util.Mth.sin
    return _SIN[int(v * 10430.378) & 65535]


def mcos(v):
    return _SIN[int(v * 10430.378 + 16384.0) & 65535]


def jround(v):  # Java Math.round(float)
    return math.floor(v + 0.5)


def jint(v):  # Java (int) cast
    return int(v)


def rng(a, b):  # for (l = a; a < b ? l <= b : l >= b; l += a < b ? 1 : -1)
    return range(a, b + 1) if a < b else range(a, b - 1, -1)


# ---------------------------------------------------------------- Circle / Cylinder / Sphere
def ellipse_radius(cx, cz, rx, rz, x, z):
    th = math.atan2(z - cz, x - cx)
    p1 = rx * rx * msin(th) * msin(th)
    p2 = rz * rz * mcos(th) * mcos(th)
    if p1 + p2 == 0:
        return float('nan')
    return rx * rz / math.sqrt(p1 + p2)


def circle(x1, y1, z1, x2, z2, corner=True, full=True):
    out = set()
    cx, cz = float(x1), float(z1)
    if corner:
        cx = x1 + (x2 - x1) / 2.0
        cz = z1 + (z2 - z1) / 2.0
    else:
        x1 = jint(cx - (x2 - cx))
        z1 = jint(cz - (z2 - cz))
    rx, rz = abs(x2 - cx), abs(z2 - cz)
    for l in rng(x1, x2):
        for n in rng(z1, z2):
            d = math.hypot(l - cx, n - cz)
            r = ellipse_radius(cx, cz, rx, rz, l, n)
            if d < r + 0.4 and (full or d > r - 0.6):
                out.add((l, y1, n))
    return out


def cylinder(x1, y1, z1, x2, z2, y3, corner=True, full=True):
    c = circle(x1, y1, z1, x2, z2, corner, full)
    return {(x, y, z) for (x, _, z) in c for y in range(min(y1, y3), max(y1, y3) + 1)}


def sphere(x1, y1, z1, x2, z2, y3, corner=True, full=True):
    out = set()
    x3, z3 = x2, z2  # findHeight keeps secondPos x/z
    cx, cy, cz = float(x1), float(y1), float(z1)
    if corner:
        cx = x1 + (x2 - x1) / 2.0
        cy = y1 + (y3 - y1) / 2.0
        cz = z1 + (z2 - z1) / 2.0
    else:
        x1 = jint(cx - (x2 - cx))
        y1 = jint(cy - (y3 - cy))
        z1 = jint(cz - (z2 - cz))
    rx, ry, rz = abs(x2 - cx), abs(y3 - cy), abs(z2 - cz)
    for l in rng(x1, x3):
        for n in rng(z1, z3):
            for m in rng(y1, y3):
                d = math.sqrt((l - cx) ** 2 + (m - cy) ** 2 + (n - cz) ** 2)
                rxz = ellipse_radius(cx, cz, rx, rz, l, n)
                r = ellipse_radius(cx, cy, rxz, ry, l, m)  # Sphere.calculateSpheroidRadius ("TODO project x to plane")
                if d < r + 0.4 and (full or d > r - 0.6):
                    out.add((l, m, n))
    return out


# ---------------------------------------------------------------- Cone
def cone(x1, y1, z1, x2, z2, y3, corner=True, full=True):
    out = set()
    cx, cz = float(x1), float(z1)
    if corner:
        cx = x1 + (x2 - x1) / 2.0
        cz = z1 + (z2 - z1) / 2.0
    rbx, rbz = abs(x2 - cx), abs(z2 - cz)
    base_y, apex_y = y1, y3
    hdir = 1 if apex_y > base_y else -1
    H = abs(apex_y - base_y) + 1
    hollow = not full
    for layer in range(H):
        y = base_y + layer * hdir
        ratio = layer / (H - 1) if H > 1 else 0
        lrx, lrz = rbx * (1 - ratio), rbz * (1 - ratio)
        if lrx < 0.5 and lrz < 0.5:
            out.add((jint(cx), y, jint(cz)))
            continue
        for x in range(math.floor(cx - lrx), math.ceil(cx + lrx) + 1):
            for z in range(math.floor(cz - lrz), math.ceil(cz + lrz) + 1):
                d = math.hypot(x - cx, z - cz)
                r = 0.0 if (lrx == 0 or lrz == 0) else ellipse_radius(cx, cz, lrx, lrz, x, z)
                if hollow and 0 < layer < H - 1:
                    if r + 0.4 > d > r - 0.6:
                        out.add((x, y, z))
                elif d < r + 0.4:
                    out.add((x, y, z))
    return out


# ---------------------------------------------------------------- Pyramid
def pyramid(x1, y1, z1, x2, z2, y3, full=True):
    out = set()
    minX, maxX, minZ, maxZ = min(x1, x2), max(x1, x2), min(z1, z2), max(z1, z2)
    hdir = 1 if y3 > y1 else -1
    H = abs(y3 - y1) + 1
    wx, wz = maxX - minX, maxZ - minZ
    for layer in range(H):
        y = y1 + layer * hdir
        ratio = layer / (H - 1) if H > 1 else 0
        sx, sz = jint(ratio * wx / 2), jint(ratio * wz / 2)
        a, b, c, d = minX + sx, maxX - sx, minZ + sz, maxZ - sz
        if a > b or c > d:
            break
        if not full and 0 < layer < H - 1:
            for x in range(a, b + 1):
                out.add((x, y, c)); out.add((x, y, d))
            for z in range(c, d + 1):
                out.add((a, y, z)); out.add((b, y, z))
        else:
            for x in range(a, b + 1):
                for z in range(c, d + 1):
                    out.add((x, y, z))
    return out


# ---------------------------------------------------------------- Terrain Mound
MOUND, SLOPE, FLAT, MOUNTAIN, WALL = 'mound', 'slope', 'flat', 'mountain', 'wall'


def clamp(v, a, b):
    return a if v < a else b if v > b else v


def _mound(nd, seed, x, z):
    if nd > 1: return 0
    base = 1 - nd * nd
    h = (x * 12345) ^ (z * 67890) ^ seed
    var = ((h & 0xFF) / 255 - 0.5) * 0.15
    return clamp(base + var * (1 - nd), 0, 1)


def _slope(do, po, nd):
    if nd > 1: return 0
    g = clamp((1 - do) / 2, 0, 1)
    st = clamp(1 - abs(po), 0, 1) ** 2
    ef = (1 - nd) / 0.15 if nd > 0.85 else 1
    return g * st * ef


def _flat(nd, seed, x, z):
    if nd > 1: return 0
    eh = (x * 31337) ^ (z * 73856) ^ seed
    edge = 0.55 + ((eh & 0xFF) / 255) * 0.25
    if nd < edge:
        ph = (x * 98765) ^ (z * 43210) ^ seed
        return clamp(1 + ((ph & 0x3F) / 63 - 0.5) * 0.05, 0.95, 1)
    ed = (nd - edge) / (1 - edge)
    return clamp(math.floor((1 - ed) * 3) / 3, 0, 1)


def _mountain(nd, seed, x, z):
    if nd > 1: return 0
    base = (1 - nd) ** 1.5
    th = (x * 48271) ^ (z * 22695477) ^ seed
    t = base + ((th & 0xFF) / 255) * 0.1
    t = math.floor(t * 6 + 0.5) / 6
    rh = ((x + z) * 13579) ^ seed
    t += ((rh & 0x1FF) / 511 - 0.5) * 0.15 * (4 * base * (1 - base))
    if nd > 0.9:
        t *= (1 - nd) / 0.1
    return clamp(t, 0, 1)


def _wall(do, po, nd):
    if nd > 1: return 0
    wf = 1.0 if do > 0 else (1 + do) ** 2
    st = clamp(1 - po * po, 0, 1)
    ef = (1 - nd) / 0.15 if nd > 0.85 else 1
    return wf * st * ef


def _noise(x, z, seed, nd, ttype, maxH):
    ph = (x * 73856093) ^ (z * 19349663) ^ seed
    bn = ((ph & 0xFFFF) % 3) - 1
    sc = 1 - nd * 0.5
    if ttype == MOUNTAIN:
        bn = ((ph & 0xFFFF) % 5) - 2; sc *= 1.2
    elif ttype == FLAT:
        sc *= 0.3
    elif ttype == WALL:
        sc *= 0.6
    else:
        sc *= 0.5
    if maxH > 10:
        sc *= maxH / 10
    return jround(bn * sc)


def terrain_heights(x1, y1, z1, x2, z2, y3, ttype=MOUND, noise=True, corner=True, yaw=0.0):
    """Returns {(x, z): heightAtPos or 0 for the 'base layer' ring} exactly as getTerrainBlocks decides."""
    cx, cz, baseY = float(x1), float(z1), y1
    if corner:
        cx = x1 + (x2 - x1) / 2.0
        cz = z1 + (z2 - z1) / 2.0
    rx, rz = max(1.0, abs(x2 - cx)), max(1.0, abs(z2 - cz))
    maxH = max(1, abs(y3 - baseY))
    dirx = -msin(yaw * (math.pi / 180))
    dirz = mcos(yaw * (math.pi / 180))
    seed = jround(cx) * 31 + jround(cz) * 17 + baseY * 13
    mr = max(rx, rz)
    cols = {}
    for x in range(math.floor(cx - rx), math.ceil(cx + rx) + 1):
        for z in range(math.floor(cz - rz), math.ceil(cz + rz) + 1):
            dx, dz = (x - cx) / rx, (z - cz) / rz
            nd = math.sqrt(dx * dx + dz * dz)
            rdx, rdz = x - cx, z - cz
            do = (rdx * dirx + rdz * dirz) / mr
            po = (-rdx * dirz + rdz * dirx) / mr
            f = {MOUND: lambda: _mound(nd, seed, x, z), SLOPE: lambda: _slope(do, po, nd),
                 FLAT: lambda: _flat(nd, seed, x, z), MOUNTAIN: lambda: _mountain(nd, seed, x, z),
                 WALL: lambda: _wall(do, po, nd)}[ttype]()
            if f <= 0:
                continue
            h = jround(maxH * f)
            if noise and h > 0 and maxH > 2:
                h = max(0, h + _noise(x, z, seed, nd, ttype, maxH))
            if h > 0:
                cols[(x, z)] = h
            elif nd < 0.95:
                cols[(x, z)] = 0
    return cols, baseY


def terrain(x1, y1, z1, x2, z2, y3, ttype=MOUND, noise=True, corner=True, yaw=0.0, full=True):
    cols, baseY = terrain_heights(x1, y1, z1, x2, z2, y3, ttype, noise, corner, yaw)
    out = set()
    for (x, z), h in cols.items():
        if h == 0:
            out.add((x, baseY, z))
        elif full:
            for y in range(h + 1):
                out.add((x, baseY + y, z))
        else:
            out.add((x, baseY + h, z))
    return out
