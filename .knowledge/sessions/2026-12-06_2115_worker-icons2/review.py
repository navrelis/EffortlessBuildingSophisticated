"""py review.py <screenshots dir> <out.png> <variants>: crops of the smoke shots for critique."""
import os, sys
from PIL import Image
shots, out, vs = sys.argv[1:4]
img = Image.new('RGB', (1012, 310 * len(vs)), (11, 14, 20))
for n, v in enumerate(vs):
    s = lambda name: Image.open(os.path.join(shots, 'icons_%s_%s.png' % (v, name))).convert('RGB')
    y = n * 310
    img.paste(s('undo').crop((0, 140, 250, 290)), (0, y))
    w = s('widgets')
    img.paste(w.crop((410, 270, 660, 365)), (0, y + 160))
    for k, name in enumerate(('undo', 'terrain', 'cylinder')):
        img.paste(s(name).crop((600, 160, 854, 470)), (250 + k * 254, y))
img.save(out)
