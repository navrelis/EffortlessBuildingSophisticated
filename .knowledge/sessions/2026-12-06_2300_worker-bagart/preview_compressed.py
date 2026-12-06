"""Old (7.0.0) vs new (Modern art) compressed block items: py preview_compressed.py  -> preview-compressed.png"""
import os
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__))
L = lambda *p: Image.open(os.path.join(HERE, 'src', *p)).convert('RGBA')
MATS = ['cobblestone', 'dirt', 'sand', 'cobbled_deepslate']
BG, TXT = (24, 28, 36), (242, 245, 250)


def slots(items, z):
    """Vanilla-like inventory slots (18 px pitch, grey 139 with dark/light bevel)."""
    s = Image.new('RGBA', (len(items) * 18, 18), (139, 139, 139, 255))
    d = ImageDraw.Draw(s)
    for n, it in enumerate(items):
        x = n * 18
        d.line([(x, 0), (x + 16, 0)], fill=(55, 55, 55, 255)); d.line([(x, 0), (x, 16)], fill=(55, 55, 55, 255))
        d.line([(x + 1, 17), (x + 17, 17)], fill=(255, 255, 255, 255)); d.line([(x + 17, 1), (x + 17, 17)], fill=(255, 255, 255, 255))
        s.alpha_composite(it, (x + 1, 1))
    return s.resize((s.width * z, s.height * z), Image.NEAREST)


def big(items, z=8):
    s = Image.new('RGBA', (len(items) * 20 + 4, 20), (139, 139, 139, 255))
    for n, it in enumerate(items):
        s.alpha_composite(it, (4 + n * 20, 2))
    return s.resize((s.width * z, s.height * z), Image.NEAREST)


van = [L('vanilla', m + '.png').crop((0, 0, 16, 16)) for m in MATS]
old = [L('old', 'compressed_%s.png' % m) for m in MATS]
new = [L('new', 'compressed_%s.png' % m) for m in MATS]
mixed = lambda c: [x for pair in zip(van, c) for x in pair]
rows = [('OLD = 7.0.0 art (restored): cobblestone, dirt, sand, cobbled deepslate, 8x', big(old)),
        ('NEW = Modern art (removed again), 8x', big(new)),
        ('OLD in slots next to the vanilla block texture (vanilla, compressed, ...), 4x / 2x / 1x', None),
        ('NEW in slots next to the vanilla block texture, 4x / 2x / 1x', None)]
W = 1070
H = 10 + sum(18 + (r[1].height if r[1] else 80) + 12 for r in rows)
out = Image.new('RGBA', (W, H), BG + (255,))
d = ImageDraw.Draw(out)
y = 10
for label, img in rows:
    d.text((10, y), label, fill=TXT); y += 18
    if img:
        out.alpha_composite(img, (10, y)); y += img.height + 12
    else:
        x = 10
        for z in (4, 2, 1):
            s = slots(mixed(old if label.startswith('OLD') else new), z)
            out.alpha_composite(s, (x, y)); x += s.width + 16
        y += 80 + 12
out.save(os.path.join(HERE, 'preview-compressed.png'))
