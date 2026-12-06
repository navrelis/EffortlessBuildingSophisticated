"""py run.py <outdir>  -> PNG sheets."""
import sys, os
import shapes as S, proto as P
from iso import render, topdown, sheet

OUT = sys.argv[1] if len(sys.argv) > 1 else 'out'
os.makedirs(OUT, exist_ok=True)


def cut(vox):
    """remove the front quarter (x and z above centre) to look inside hollow shapes"""
    xs = [v[0] for v in vox]; zs = [v[2] for v in vox]
    mx, mz = (min(xs) + max(xs)) / 2, (min(zs) + max(zs)) / 2
    return {v for v in vox if not (v[0] > mx and v[2] > mz)}


def save(name, panels, cols=4, title=None):
    im = sheet(panels, cols, title)
    im = im.quantize(64).convert('RGB') if False else im
    im.save(os.path.join(OUT, name), optimize=True)
    print(name, im.size, os.path.getsize(os.path.join(OUT, name)) // 1024, 'KB')


# ---- circles / cylinder / sphere
p = []
for n in (2, 3, 4, 5, 8, 9, 16, 17):
    p.append((topdown(S.circle(0, 0, 0, n - 1, n - 1, True, True), 7), f'circle {n} full'))
for n in (2, 3, 4, 5, 8, 9, 16, 17):
    p.append((topdown(S.circle(0, 0, 0, n - 1, n - 1, True, False), 7), f'circle {n} hollow'))
for (a, b) in ((17, 9), (24, 7), (25, 4), (9, 2)):
    p.append((topdown(S.circle(0, 0, 0, a - 1, b - 1, True, False), 7), f'ellipse {a}x{b} hollow'))
save('circle.png', p, 8, 'Circle (current code), plan view')

p = [(render(S.sphere(0, 0, 0, 16, 16, 16), 7), 'sphere 17 full (current)'),
     (render(cut(S.sphere(0, 0, 0, 16, 16, 16, True, False)), 7), 'sphere 17 hollow, cut open (current)'),
     (render(S.cylinder(0, 0, 0, 12, 12, 9, True, False), 7), 'cylinder 13x10 hollow (current)'),
     (render(S.sphere(0, 0, 0, 20, 20, 8), 7), 'ellipsoid 21x9x21 full (CURRENT)'),
     (render(P.ellipsoid(0, 0, 0, 20, 20, 8), 7), 'ellipsoid 21x9x21 full (PROPOSED)'),
     (render(S.sphere(0, 0, 0, 20, 20, 8, True, False), 7), 'ellipsoid 21x9x21 hollow (CURRENT)'),
     (render(S.sphere(0, 0, 0, 8, 8, 20), 7), 'ellipsoid 9x21x9 full (CURRENT)'),
     (render(P.ellipsoid(0, 0, 0, 8, 8, 20), 7), 'ellipsoid 9x21x9 full (PROPOSED)')]
save('sphere.png', p, 3, 'Sphere / Cylinder')

# ---- cone
p = []
for (d, h) in ((9, 9), (10, 10), (17, 6), (7, 20)):
    p.append((render(S.cone(0, 0, 0, d - 1, d - 1, h - 1), 8), f'cone d={d} h={h} full\nCURRENT'))
    p.append((render(P.cone(0, 0, 0, d - 1, d - 1, h - 1), 8), f'cone d={d} h={h} full\nPROPOSED'))
save('cone_full.png', p, 4, 'Cone, full')
p = []
for (d, h) in ((17, 6), (21, 7), (13, 13)):
    p.append((render(S.cone(0, 0, 0, d - 1, d - 1, h - 1, True, False), 8), f'cone d={d} h={h} hollow\nCURRENT'))
    p.append((render(P.cone(0, 0, 0, d - 1, d - 1, h - 1, False), 8), f'cone d={d} h={h} hollow\nPROPOSED'))
save('cone_hollow.png', p, 2, 'Cone, hollow')
p = [(topdown(S.cone(0, 0, 0, 9, 9, 9), 10), 'cone d=10 h=10 plan\nCURRENT (tip off centre)'),
     (topdown(P.cone(0, 0, 0, 9, 9, 9), 10), 'cone d=10 h=10 plan\nPROPOSED (2x2 tip)')]
save('cone_top.png', p, 2)

# ---- pyramid
p = []
for (d, h) in ((9, 5), (10, 5), (9, 21), (21, 6)):
    p.append((render(S.pyramid(0, 0, 0, d - 1, d - 1, h - 1), 8), f'pyramid {d}x{d} h={h} full\nCURRENT'))
    p.append((render(P.pyramid(0, 0, 0, d - 1, d - 1, h - 1), 8), f'pyramid {d}x{d} h={h} full\nPROPOSED'))
save('pyramid_full.png', p, 4, 'Pyramid, full')
p = []
for (dx, dz, h) in ((21, 21, 6), (17, 9, 4)):
    p.append((render(S.pyramid(0, 0, 0, dx - 1, dz - 1, h - 1, False), 8), f'pyramid {dx}x{dz} h={h} hollow\nCURRENT'))
    p.append((render(P.pyramid(0, 0, 0, dx - 1, dz - 1, h - 1, False), 8), f'pyramid {dx}x{dz} h={h} hollow\nPROPOSED'))
save('pyramid_hollow.png', p, 2, 'Pyramid, hollow')

# ---- terrain: every type, current vs proposed
TYPES = (S.MOUND, S.MOUNTAIN, S.FLAT, S.SLOPE, S.WALL)
for (d, h, s) in ((25, 10, 7), (41, 24, 5)):
    p = []
    for tt in TYPES:
        p.append((render(S.terrain(100, 64, 200, 100 + d - 1, 200 + d - 1, 64 + h, tt, True, True, 30.0), s, 'grass'),
                  f'{tt} d={d} H={h} noise on\nCURRENT'))
        p.append((render(P.terrain(100, 64, 200, 100 + d - 1, 200 + d - 1, 64 + h, tt, True, 30.0), s, 'grass'),
                  f'{tt} d={d} H={h} noise on\nPROPOSED'))
    save(f'terrain_types_{d}.png', p, 2, f'Terrain Mound types, diameter {d}, height {h}, filled')

# mound: sizes / noise off / seeds
p = []
for (d, h) in ((9, 4), (17, 8), (33, 14)):
    for nz in (False, True):
        p.append((render(S.terrain(0, 64, 0, d - 1, d - 1, 64 + h, S.MOUND, nz), 6, 'grass'), f'mound d={d} H={h} noise {"on" if nz else "off"}\nCURRENT'))
        p.append((render(P.terrain(0, 64, 0, d - 1, d - 1, 64 + h, P.MOUND, nz), 6, 'grass'), f'mound d={d} H={h} noise {"on" if nz else "off"}\nPROPOSED'))
save('terrain_mound_sizes.png', p, 4, 'Terrain type Mound: sizes, noise off/on')

p = []
for i, (ox, oz) in enumerate(((0, 0), (37, 11), (-250, 90))):
    p.append((render(S.terrain(ox, 64, oz, ox + 28, oz + 28, 64 + 12, S.MOUND, True), 6, 'grass'), f'CURRENT, place {i + 1}'))
for i, (ox, oz) in enumerate(((0, 0), (37, 11), (-250, 90))):
    p.append((render(P.terrain(ox, 64, oz, ox + 28, oz + 28, 64 + 12, P.MOUND, True), 6, 'grass'), f'PROPOSED, place {i + 1}'))
for i, (ox, oz) in enumerate(((0, 0), (37, 11), (-250, 90))):
    p.append((render(P.terrain(ox, 64, oz, ox + 40, oz + 22, 64 + 10, P.MOUND, True), 6, 'grass'), f'PROPOSED 41x23, place {i + 1}'))
save('terrain_mound_seeds.png', p, 3, 'Mound d=29 H=12 at three different places (seed = position)')

# surface (hollow) mode
p = []
for tt in (S.MOUND, S.MOUNTAIN):
    p.append((render(S.terrain(0, 64, 0, 24, 24, 64 + 14, tt, True, True, 0.0, False), 7, 'grass'), f'{tt} d=25 H=14 HOLLOW\nCURRENT'))
    p.append((render(P.terrain(0, 64, 0, 24, 24, 64 + 14, tt, True, 0.0, False), 7, 'grass'), f'{tt} d=25 H=14 HOLLOW\nPROPOSED'))
save('terrain_hollow.png', p, 2, 'Terrain, hollow = surface only')

# plan views (shows speckle and stripes)
p = []
for tt in TYPES:
    p.append((topdown(S.terrain(100, 64, 200, 140, 240, 64 + 24, tt, True, True, 30.0), 6), f'{tt} CURRENT'))
for tt in TYPES:
    p.append((topdown(P.terrain(100, 64, 200, 140, 240, 64 + 24, tt, True, 30.0), 6), f'{tt} PROPOSED'))
save('terrain_plan.png', p, 5, 'Terrain height maps, d=41 H=24, noise on (bright = high)')

# yaw dependence of slope
p = []
for yaw in (0, 20, 45, 70):
    p.append((render(S.terrain(0, 64, 0, 24, 24, 64 + 10, S.SLOPE, False, True, float(yaw)), 6, 'grass'), f'slope yaw={yaw} CURRENT'))
for yaw in (0, 20, 45, 70):
    p.append((render(P.terrain(0, 64, 0, 24, 24, 64 + 10, P.SLOPE, False, float(yaw)), 6, 'grass'), f'slope yaw={yaw} PROPOSED'))
save('terrain_slope_yaw.png', p, 4, 'Slope follows the camera yaw (noise off)')
