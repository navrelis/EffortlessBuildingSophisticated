"""Automated shape checks on the ported code. py checks.py"""
import shapes as S


def leaks(shell):
    """True if the outside can reach an enclosed cell: flood from outside over non-shell cells with
    6-connectivity; the shape is watertight iff the flood size equals that of the solid-version complement.
    Returns number of cells reached that are strictly inside the shell's per-column/row hull."""
    xs = [v[0] for v in shell]; ys = [v[1] for v in shell]; zs = [v[2] for v in shell]
    lo = (min(xs) - 1, min(ys) - 1, min(zs) - 1); hi = (max(xs) + 1, max(ys) + 1, max(zs) + 1)
    seen = {lo}; stack = [lo]
    while stack:
        x, y, z = stack.pop()
        for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
            n = (x + dx, y + dy, z + dz)
            if n in seen or n in shell: continue
            if any(n[i] < lo[i] or n[i] > hi[i] for i in range(3)): continue
            seen.add(n); stack.append(n)
    return seen


def leak_count(hollow, solid):
    """interior cells (in solid, not in hollow shell) that the outside reaches"""
    reached = leaks(hollow)
    return len([v for v in solid if v not in hollow and v in reached])


def sym(vox, axis):
    c = [v[axis] for v in vox]; s = min(c) + max(c)
    m = {tuple(s - v[i] if i == axis else v[i] for i in range(3)) for v in vox}
    return len(m ^ vox)


def norm(vox):
    mx = min(v[0] for v in vox); my = min(v[1] for v in vox); mz = min(v[2] for v in vox)
    return {(x - mx, y - my, z - mz) for (x, y, z) in vox}


if __name__ == '__main__':
    print('== symmetry (asymmetric cells; 0 = mirror symmetric in x / z)')
    for n in (1, 2, 3, 4, 5, 8, 9, 15, 16, 31):
        row = [f'd={n + 1:2d}']
        for name, fn in (('circle', lambda full: S.circle(0, 0, 0, n, n, True, full)),
                         ('sphere', lambda full: S.sphere(0, 0, 0, n, n, n, True, full)),
                         ('cone', lambda full: S.cone(0, 0, 0, n, n, n, True, full)),
                         ('pyr', lambda full: S.pyramid(0, 0, 0, n, n, n, full))):
            for full in (True, False):
                v = fn(full)
                row.append(f"{name}{'F' if full else 'H'} n={len(v)} sx={sym(v, 0)} sz={sym(v, 2)}")
        print(' | '.join(row))

    print('== direction dependence: clicks toward (+,+) vs (-,-), (+,-); and at negative world coords')
    for name, fn in (('circle', lambda a, b, o: S.circle(o, 0, o, o + a, o + b)),
                     ('sphere', lambda a, b, o: S.sphere(o, 0, o, o + a, o + b, 9)),
                     ('cone', lambda a, b, o: S.cone(o, 0, o, o + a, o + b, 9)),
                     ('pyramid', lambda a, b, o: S.pyramid(o, 0, o, o + a, o + b, 9)),
                     ('terrain', lambda a, b, o: S.terrain(o, 0, o, o + a, o + b, 9, noise=False))):
        for n in (8, 9):
            ref = norm(fn(n, n, 0))
            res = [len(norm(fn(a, b, o)) ^ ref) for (a, b, o) in ((-n, -n, 0), (n, -n, 0), (n, n, -1000), (-n, -n, -1000))]
            print(f'{name} n={n}: diff vs (+,+)@0 -> (-,-)@0 {res[0]}, (+,-)@0 {res[1]}, (+,+)@-1000 {res[2]}, (-,-)@-1000 {res[3]}')

    print('== hollow watertightness (interior cells reachable from outside; 0 = closed)')
    for (r, h) in ((4, 12), (8, 8), (8, 4), (12, 4), (16, 5), (9, 3), (20, 6), (5, 20)):
        c = leak_count(S.cone(0, 0, 0, r, r, h, True, False), S.cone(0, 0, 0, r, r, h, True, True))
        p = leak_count(S.pyramid(0, 0, 0, r, r, h, False), S.pyramid(0, 0, 0, r, r, h, True))
        print(f'base {r + 1}x{r + 1} height {h + 1}: cone leak {c}, pyramid leak {p}')
    for (a, b) in ((8, 8), (15, 15), (16, 16), (16, 6), (20, 8), (31, 31)):
        s = leak_count(S.sphere(0, 0, 0, a, a, b, True, False), S.sphere(0, 0, 0, a, a, b, True, True))
        print(f'sphere {a + 1}x{b + 1}x{a + 1}: leak {s}')

    print('== ellipsoid correctness: cells vs true ellipsoid ((dx/rx)^2+(dy/ry)^2+(dz/rz)^2 <= 1, r+0.4)')
    for (a, b) in ((16, 16), (16, 8), (20, 6), (8, 20)):
        v = S.sphere(0, 0, 0, a, a, b)
        cx = a / 2; cy = b / 2
        t = {(x, y, z) for x in range(a + 1) for y in range(b + 1) for z in range(a + 1)
             if ((x - cx) / (cx + .4)) ** 2 + ((y - cy) / (cy + .4)) ** 2 + ((z - cx) / (cx + .4)) ** 2 <= 1}
        print(f'sphere {a + 1}x{b + 1}x{a + 1}: ours {len(v)}, true {len(t)}, missing {len(t - v)}, extra {len(v - t)}')

    print('== terrain: surface (hollow) mode gaps, spikes')
    for tt in (S.MOUND, S.SLOPE, S.FLAT, S.MOUNTAIN, S.WALL):
        for (r, h) in ((16, 8), (24, 20), (40, 30)):
            for nz in (False, True):
                cols, _ = S.terrain_heights(0, 64, 0, r, r, 64 + h, tt, nz, yaw=30)
                gaps = spikes = big = 0
                for (x, z), hh in cols.items():
                    nb = [cols.get((x + dx, z + dz), 0) for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1))]
                    if hh - min(nb) > 1: gaps += 1          # hollow mode: vertical hole next to this column
                    if hh - max(nb) >= 1 and hh > 0: spikes += 1  # 1-wide pillar above all 4 neighbours
                    if max(abs(hh - n) for n in nb) >= 4: big += 1
                print(f'{tt:8s} d={r + 1} H={h} noise={int(nz)}: cols {len(cols)}, hole-columns {gaps} ({100 * gaps // len(cols)}%), '
                      f'1-wide pillars {spikes} ({100 * spikes // len(cols)}%), cliffs>=4 {big}, max h {max(cols.values())}')
