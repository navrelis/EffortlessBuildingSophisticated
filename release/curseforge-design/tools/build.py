"""Builds the CurseForge cards: renders (render.py), then every src/cards/NN-slug.html in headless Edge,
cropped to out/NN-slug.png (880 px wide, transparent outside the rounded panel), plus out/preview.png.
py tools/build.py [NN ...]   (needs Pillow and Microsoft Edge; set EDGE_PATH if Edge is elsewhere)"""
import glob, os, subprocess, sys, tempfile, pathlib
from PIL import Image
import render

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, '..'))
EDGE = os.environ.get('EDGE_PATH', r'C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe')
W, MAXH, MAXBYTES = 880, 3000, 1_000_000
S = 2  # device scale factor: the PNGs are W*S px wide

SCRIPT = """
const U = 3;
function prof(R) { const a = []; for (let k = 0; k < R; k++) a.push(R - Math.round(Math.sqrt(R * R - (R - k - .5) ** 2))); return a; }
function poly(R) {
  if (R <= 0) return 'none';
  const x = prof(R), p = [], f = n => `calc(100% - ${n * U}px)`;
  for (let k = R - 1; k >= 0; k--) p.push(`${x[k] * U}px ${(k + 1) * U}px`, `${x[k] * U}px ${k * U}px`);
  for (let k = 0; k < R; k++) p.push(`${f(x[k])} ${k * U}px`, `${f(x[k])} ${(k + 1) * U}px`);
  for (let k = R - 1; k >= 0; k--) p.push(`${f(x[k])} ${f(k + 1)}`, `${f(x[k])} ${f(k)}`);
  for (let k = 0; k < R; k++) p.push(`${x[k] * U}px ${f(k)}`, `${x[k] * U}px ${f(k + 1)}`);
  return 'polygon(' + p.join(',') + ')';
}
for (const el of document.querySelectorAll('.px')) {
  const R = +(el.dataset.r || 3), bw = parseFloat(getComputedStyle(el).getPropertyValue('--bw')) || 0;
  el.style.setProperty('--clip', poly(R));
  el.style.setProperty('--clip-in', poly(R - Math.round(bw / U)));
}
"""


def page(frag):
    theme = frag.split('\n', 1)[0].strip()
    theme = theme[4:-3].strip() if theme.startswith('<!--') else ''
    base = pathlib.Path(ROOT).as_uri() + '/'
    return (f'<!doctype html><html><head><meta charset="utf-8"><base href="{base}">'
            f'<link rel="stylesheet" href="src/style.css"></head><body>'
            f'<section class="card px {theme}" data-r="7"><div class="inner px" data-r="4"><div class="body">'
            f'{frag}</div></div></section><script>{SCRIPT}</script></body></html>')


def shoot(html, png):
    with tempfile.TemporaryDirectory() as prof:
        subprocess.run([EDGE, '--headless=new', '--disable-gpu', '--hide-scrollbars', f'--force-device-scale-factor={S}',
                        f'--user-data-dir={prof}', '--default-background-color=00000000', '--virtual-time-budget=4000',
                        f'--window-size={W},{MAXH}', f'--screenshot={png}', pathlib.Path(html).as_uri()],
                       check=True, capture_output=True, timeout=120)


def main(only):
    render.main()
    for d in ('build/html', 'build/raw', 'out'):
        os.makedirs(os.path.join(ROOT, d), exist_ok=True)
    cards = sorted(glob.glob(os.path.join(ROOT, 'src', 'cards', '*.html')))
    for src in cards:
        name = os.path.splitext(os.path.basename(src))[0]
        if only and name[:2] not in only:
            continue
        html = os.path.join(ROOT, 'build', 'html', name + '.html')
        raw = os.path.join(ROOT, 'build', 'raw', name + '.png')
        with open(src, encoding='utf-8') as f, open(html, 'w', encoding='utf-8') as o:
            o.write(page(f.read()))
        shoot(html, raw)
        im = Image.open(raw).convert('RGBA')
        box = im.getbbox()
        assert box and box[0] == 0 and box[2] == W * S and box[3] < MAXH * S, (name, box)
        out = os.path.join(ROOT, 'out', name + '.png')
        im.crop(box).save(out, optimize=True)
        size = os.path.getsize(out)
        if size > MAXBYTES:  # photo-heavy card: fall back to a 256-colour palette (keeps alpha)
            im.crop(box).quantize(256, method=Image.Quantize.FASTOCTREE, dither=Image.Dither.NONE).save(out, optimize=True)
            size = os.path.getsize(out)
        print(f'{name}.png  {W * S}x{box[3] - box[1]}  {size // 1024} KB' + ('  TOO BIG' if size > MAXBYTES else ''))
    # preview: all cards stacked on the CurseForge page colour, full 2x size (1760 px wide)
    ims = [Image.open(p).convert('RGBA') for p in sorted(glob.glob(os.path.join(ROOT, 'out', '[0-9]*.png')))]
    gap = 28 * S
    sheet = Image.new('RGBA', (W * S, sum(i.height + gap for i in ims) + gap), (13, 13, 13, 255))
    y = gap
    for i in ims:
        sheet.alpha_composite(i, (0, y))
        y += i.height + gap
    sheet.convert('RGB').quantize(255, dither=Image.Dither.NONE).save(
        os.path.join(ROOT, 'out', 'preview.png'), optimize=True)


if __name__ == '__main__':
    main(sys.argv[1:])
