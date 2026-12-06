"""py sheets.py <out.png> <variants> : stacks sheet-<v>.png previews."""
import sys, os
from PIL import Image
H = os.path.dirname(os.path.abspath(__file__))
ims = [Image.open(os.path.join(H, 'sheet-%s.png' % v)) for v in sys.argv[2]]
o = Image.new('RGB', (ims[0].width, ims[0].height * len(ims)))
for i, im in enumerate(ims):
    o.paste(im, (0, i * im.height))
o.save(sys.argv[1])
