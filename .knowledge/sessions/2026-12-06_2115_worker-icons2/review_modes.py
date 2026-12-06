"""py review_modes.py <screenshots dir> <out.png> <setup> [variants]: the wheel of each variant, 2 per row."""
import os, sys
from PIL import Image
shots, out, setup = sys.argv[1:4]
vs = sys.argv[4] if len(sys.argv) > 4 else 'abcd'
tiles = []
for v in vs:
    s = Image.open(os.path.join(shots, 'modes_%s_%s.png' % (v, setup))).convert('RGB')
    r = 170 if setup != 'scale4' else 340
    cx, cy = s.width // 2, s.height // 2
    t = s.crop((cx - r, cy - r, cx + r, cy + r))
    tiles.append(t.resize((340, 340), Image.LANCZOS) if setup == 'scale4' and '--full' not in sys.argv else t)
w, h = tiles[0].size
img = Image.new('RGB', (w * 2, h * ((len(tiles) + 1) // 2)))
for n, t in enumerate(tiles):
    img.paste(t, ((n % 2) * w, (n // 2) * h))
img.save(out)
