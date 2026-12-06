"""Prototype replacements (proposal, not in the mod). Pure integer/float math, no MC classes needed,
so the Java port is mechanical. All return a set of (x, y, z)."""
import math

N6 = ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1))


def shell(solid):
    """Hollow = every solid block that has a face neighbour outside the solid. Watertight by construction."""
    return {v for v in solid if any((v[0] + a, v[1] + b, v[2] + c) not in solid for a, b, c in N6)}


# ---------------------------------------------------------------- Ellipsoid (Sphere fix)
def ellipsoid(x1, y1, z1, x2, z2, y3, full=True):
    """corner mode. Same +0.4 rule as Circle, applied to the real ellipsoid equation."""
    cx, cy, cz = (x1 + x2) / 2, (y1 + y3) / 2, (z1 + z2) / 2
    rx, ry, rz = abs(x2 - cx) + 0.4, abs(y3 - cy) + 0.4, abs(z2 - cz) + 0.4
    s = {(x, y, z)
         for x in range(min(x1, x2), max(x1, x2) + 1)
         for y in range(min(y1, y3), max(y1, y3) + 1)
         for z in range(min(z1, z2), max(z1, z2) + 1)
         if ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 + ((z - cz) / rz) ** 2 < 1}
    return s if full else shell(s)


# ---------------------------------------------------------------- Cone
def cone(x1, y1, z1, x2, z2, y3, full=True):
    """corner mode. Radius shrinks in equal steps (sampled per layer of a cone whose tip is the top face of
    the top layer); apex is 1 block for odd and 2 blocks for even diameters, per axis; hollow = shell()."""
    cx, cz = (x1 + x2) / 2, (z1 + z2) / 2
    rbx, rbz = abs(x2 - cx), abs(z2 - cz)
    H = abs(y3 - y1) + 1
    hd = 1 if y3 >= y1 else -1
    minx = 0.5 if (x1 + x2) % 2 else 0.0
    minz = 0.5 if (z1 + z2) % 2 else 0.0
    s = set()
    for k in range(H):
        t = 1 - k / H
        lrx = max((rbx + 0.5) * t - 0.5, minx) + 0.4
        lrz = max((rbz + 0.5) * t - 0.5, minz) + 0.4
        for x in range(math.floor(cx - lrx), math.ceil(cx + lrx) + 1):
            for z in range(math.floor(cz - lrz), math.ceil(cz + lrz) + 1):
                if ((x - cx) / lrx) ** 2 + ((z - cz) / lrz) ** 2 < 1:
                    s.add((x, y1 + k * hd, z))
    return s if full else shell(s)


# ---------------------------------------------------------------- Pyramid
def pyramid(x1, y1, z1, x2, z2, y3, full=True):
    """Equal step heights: shrink = floor(layer * (blocks/2) / H) per axis; hollow = shell()."""
    minX, maxX, minZ, maxZ = min(x1, x2), max(x1, x2), min(z1, z2), max(z1, z2)
    H = abs(y3 - y1) + 1
    hd = 1 if y3 >= y1 else -1
    nx, nz = maxX - minX + 1, maxZ - minZ + 1
    s = set()
    for k in range(H):
        sx = min(k * ((nx + 1) // 2) // H, (nx - 1) // 2)
        sz = min(k * ((nz + 1) // 2) // H, (nz - 1) // 2)
        for x in range(minX + sx, maxX - sx + 1):
            for z in range(minZ + sz, maxZ - sz + 1):
                s.add((x, y1 + k * hd, z))
    return s if full else shell(s)


# ---------------------------------------------------------------- Terrain
def _h(ix, iz, seed):
    n = (ix * 374761393 + iz * 668265263 + seed * 1442695041) & 0xFFFFFFFF
    n = ((n ^ (n >> 13)) * 1274126177) & 0xFFFFFFFF
    return ((n ^ (n >> 16)) & 0xFFFF) / 65535.0


def vnoise(x, z, seed):
    """value noise, smooth, in [-1, 1]"""
    ix, iz = math.floor(x), math.floor(z)
    fx, fz = x - ix, z - iz
    ux, uz = fx * fx * (3 - 2 * fx), fz * fz * (3 - 2 * fz)
    a, b = _h(ix, iz, seed), _h(ix + 1, iz, seed)
    c, d = _h(ix, iz + 1, seed), _h(ix + 1, iz + 1, seed)
    return ((a + (b - a) * ux) * (1 - uz) + (c + (d - c) * ux) * uz) * 2 - 1


def fbm(x, z, seed, octaves=3):
    v = 0; amp = 1; tot = 0
    for o in range(octaves):
        v += amp * vnoise(x, z, seed + o * 101)
        tot += amp; amp *= 0.5; x *= 2; z *= 2
    return v / tot


def sstep(a, b, v):
    t = min(1, max(0, (v - a) / (b - a)))
    return t * t * (3 - 2 * t)


MOUND, SLOPE, FLAT, MOUNTAIN, WALL = 'mound', 'slope', 'flat', 'mountain', 'wall'


def terrain_counts(x1, y1, z1, x2, z2, y3, ttype=MOUND, noise=True, yaw=0.0, seed=None):
    """corner mode. Returns {(x, z): number of blocks in the column (>= 1)}; the peak is exactly H+1 blocks
    (top at the third click), nothing leaves the clicked ellipse or exceeds the clicked height."""
    cx, cz = (x1 + x2) / 2, (z1 + z2) / 2
    rx, rz = max(1.0, abs(x2 - cx)) + 0.5, max(1.0, abs(z2 - cz)) + 0.5
    H = max(1, abs(y3 - y1)) + 1
    if seed is None:
        seed = (math.floor(cx) * 31 + math.floor(cz) * 17 + y1 * 13) & 0xFFFF
    R = max(rx, rz)
    lam = max(5.0, R * 0.55)            # main feature size
    a = round(yaw / 45.0) * 45.0        # facing snapped to 8 directions
    dirx, dirz = -math.sin(math.radians(a)), math.cos(math.radians(a))
    raw = {}
    for x in range(math.floor(cx - rx), math.ceil(cx + rx) + 1):
        for z in range(math.floor(cz - rz), math.ceil(cz + rz) + 1):
            dx, dz = (x - cx) / rx, (z - cz) / rz
            d = math.hypot(dx, dz)
            n = fbm(x / lam, z / lam, seed) if noise else 0.0
            w = fbm(x / (R * 0.8) + 40, z / (R * 0.8) + 40, seed + 7, 2) if noise else 1.0
            d = d / (0.80 + 0.20 * (w * 0.5 + 0.5)) if noise else d      # wobbly outline, stays inside
            if d >= 1:
                continue
            do = dx * dirx + dz * dirz                                   # -1 back .. +1 front
            edge = 1 - sstep(0.70, 1.0, d)
            if ttype == MOUND:
                f = 0.5 * (1 + math.cos(math.pi * d))                    # gentle foot, round top
                f *= 1 + 0.45 * n
            elif ttype == MOUNTAIN:
                r = 1 - abs(fbm(x / lam + 9, z / lam + 9, seed + 3)) if noise else 0.5
                f = (1 - d) ** 1.1 * (0.6 + 0.7 * r * r) + 0.15 * edge * (1 - d * d)
            elif ttype == FLAT:
                f = 1 - sstep(0.55 + 0.10 * n, 1.0, d)
                f += 0.10 * n * 4 * f * (1 - f)
            elif ttype == SLOPE:
                f = min(1, max(0, 0.5 - 0.55 * do)) * edge * (1 + 0.12 * n)
            else:  # WALL: steep face toward the front, gentle back
                t = do + 0.10 * n
                f = (1 - sstep(0.15, 0.40, t)) * (0.35 + 0.65 * sstep(-1.0, 0.0, t)) * edge
            if f > 0:
                raw[(x, z)] = f
    if not raw:
        return {}
    top = 1.0 if ttype == FLAT else max(raw.values())
    cnt = {}
    for k, f in raw.items():
        c = min(H, round(f / top * H))
        if c >= 1:
            cnt[k] = c
    # despike: no 1-wide pillar or pit that differs by more than 1 from all four neighbours
    for _ in range(2):
        for (x, z), c in list(cnt.items()):
            nb = [cnt.get((x + ax, z + az), 0) for ax, az in ((1, 0), (-1, 0), (0, 1), (0, -1))]
            if c > max(nb) + 1:
                cnt[(x, z)] = max(nb) + 1
            elif c < min(nb) - 1:
                cnt[(x, z)] = min(nb) - 1
    return cnt


def terrain(x1, y1, z1, x2, z2, y3, ttype=MOUND, noise=True, yaw=0.0, full=True, seed=None):
    cnt = terrain_counts(x1, y1, z1, x2, z2, y3, ttype, noise, yaw, seed)
    hd = 1 if y3 >= y1 else -1
    out = set()
    for (x, z), c in cnt.items():
        lo = 0
        if not full:  # surface: skin that closes every step, no floating blocks
            nb = min(cnt.get((x + ax, z + az), 0) for ax, az in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            lo = min(c - 1, nb)
        for k in range(lo, c):
            out.add((x, y1 + k * hd, z))
    return out
