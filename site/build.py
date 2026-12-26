"""Builds the wiki site: py site/build.py  ->  site/dist/ (deploy as-is). Pillow only, own small markdown converter.
Reuses release/curseforge-design (renders, fonts) by copying at build time; reads docs/wiki/*.md."""
import html, os, re, shutil, sys
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.abspath(os.path.join(HERE, '..'))
WIKI = os.path.join(REPO, 'docs', 'wiki')
CF = os.path.join(REPO, 'release', 'curseforge-design')
# screenshot folders, later ones win by file name: drop new in-game shots into release/curseforge-images-7.1.0/ (same name replaces, a new name is used as ![alt](shots/<name>.png))
SHOTS = [os.path.join(REPO, 'release', 'curseforge-images-6.0.0'), os.path.join(REPO, 'release', 'curseforge-images-7.1.0')]
ITEMS = os.path.join(REPO, 'docs', 'art-final', 'item')
LOGO = os.path.join(REPO, 'docs', 'art-final', 'logo', 'icon_64.png')
TITLE = os.path.join(REPO, 'release', 'curseforge-header', 'title.png')
DIST = os.path.join(HERE, 'dist')
DIST_REDIRECT = os.path.join(HERE, 'dist-redirect')  # for the OLD Pages project: redirects everything to WIKI_URL
SITE = 'Effortless Building Expanded'
# URLs in one place: the wiki domain (Cloudflare Pages project below) and the CurseForge page
WIKI_URL = 'https://effortlessbuilding-expanded.pages.dev'
PAGES_PROJECT, OLD_PAGES_PROJECT = 'effortlessbuilding-expanded', 'effortlessbuilding'
URLS = {'curseforge': 'https://www.curseforge.com/minecraft/mc-mods/effortlessbuilding-expanded',
        'github': 'https://github.com/navrelis/EffortlessBuildingSophisticated',
        'discord': 'https://discord.gg/VtxfC6mAq9',
        'original': 'https://www.curseforge.com/minecraft/mc-mods/effortless-building'}

CYAN, AMBER = {'Modifiers', 'Replace-Modes'}, {'Survival-Rules', 'Items-and-Recipes', 'Power-Level-and-Reach', 'Sophisticated-Backpacks'}
# banner art left and right: ('r', render) or ('i', item texture)
ART = {
    'Features': (('r', 'block_stone'), ('r', 'block_gold')), 'Getting-Started': (('r', 'block_grass'), ('r', 'mode_line')),
    'Power-Level-and-Reach': (('i', 'reachupgrade1'), ('i', 'reachupgrade3')), 'Build-Modes': (('r', 'block_stone'), ('r', 'block_gold')),
    'Modifiers': (('r', 'mod_mirror'), ('r', 'mod_array')), 'Replace-Modes': (('r', 'replace_before'), ('r', 'replace_blocks_and_air')),
    'Survival-Rules': (('r', 'block_plank'), ('r', 'block_brick')), 'Items-and-Recipes': (('i', 'omegarandomizerbag'), ('i', 'building_upgrade_omega')),
    'Sophisticated-Backpacks': (('i', 'building_upgrade_1'), ('i', 'building_upgrade_omega')), 'Player-Settings-and-HUD': (('r', 'block_ghost'), ('r', 'block_gold')),
    'Configuration': (('r', 'block_stone'), ('r', 'block_brick')), 'Controls-and-Commands': (('r', 'mode_single'), ('r', 'block_gold')),
    'Supported-Versions': (('r', 'block_grass'), ('r', 'block_stone')), 'Whats-New-in-7.1.0': (('r', 'mode_spiral_staircase'), ('r', 'mode_torus')), 'FAQ': (('r', 'block_ghost'), ('r', 'block_gold')),
}
# strips of renders / textures at the top of a section: (page, section title) -> [(kind, file, label)]
def _r(*names): return [('r', n, n.split('_', 1)[1].replace('_', ' ').title()) for n in names]
ITEM_LABELS = {'randomizerbag': 'Leather bag', 'goldenrandomizerbag': 'Golden bag', 'diamondrandomizerbag': 'Diamond bag', 'omegarandomizerbag': 'Omega bag',
               'reachupgrade1': 'Reach Upgrade 1', 'reachupgrade2': 'Reach Upgrade 2', 'reachupgrade3': 'Reach Upgrade 3',
               'compressed_dirt': 'Compressed Dirt', 'compressed_cobblestone': 'Compressed Cobblestone', 'compressed_sand': 'Compressed Sand', 'compressed_cobbled_deepslate': 'Compressed Cobbled Deepslate',
               'building_upgrade_1': 'Tier 1', 'building_upgrade_2': 'Tier 2', 'building_upgrade_3': 'Tier 3', 'building_upgrade_4': 'Tier 4', 'building_upgrade_omega': 'Omega'}
def _i(*names): return [('i', n, ITEM_LABELS[n]) for n in names]
STRIPS = {
    ('Build-Modes', 'Basic modes'): _r('mode_disable', 'mode_single', 'mode_line', 'mode_wall', 'mode_floor', 'mode_cube'),
    ('Build-Modes', 'Diagonal modes'): _r('mode_diagonal_line', 'mode_diagonal_wall', 'mode_slope_floor'),
    ('Build-Modes', 'Circular modes'): _r('mode_circle', 'mode_cylinder', 'mode_sphere', 'mode_dome', 'mode_torus'),
    ('Build-Modes', 'Arch, stairs and spiral'): _r('mode_arch', 'mode_stairs', 'mode_spiral_staircase'),
    ('Build-Modes', 'Roof modes'): _r('mode_pyramid', 'mode_cone'),
    ('Build-Modes', 'Terrain Mound'): _r('terrain_mound', 'terrain_slope', 'terrain_flat', 'terrain_mountain', 'terrain_wall'),
    ('Modifiers', 'Mirror'): _r('mod_mirror'), ('Modifiers', 'Array'): _r('mod_array'), ('Modifiers', 'Radial Mirror'): _r('mod_radial'),
    ('Replace-Modes', 'Replace modes'): [('r', 'replace_before', 'Before')] + _r('replace_only_air', 'replace_blocks_and_air', 'replace_only_blocks', 'replace_offhand'),
    ('Items-and-Recipes', 'Randomizer Bags'): _i('randomizerbag', 'goldenrandomizerbag', 'diamondrandomizerbag', 'omegarandomizerbag'),
    ('Items-and-Recipes', 'Reach Upgrades'): _i('reachupgrade1', 'reachupgrade2', 'reachupgrade3'),
    ('Items-and-Recipes', 'Compressed blocks'): _i('compressed_dirt', 'compressed_cobblestone', 'compressed_sand', 'compressed_cobbled_deepslate'),
    ('Items-and-Recipes', 'Building Upgrades'): _i('building_upgrade_1', 'building_upgrade_2', 'building_upgrade_3', 'building_upgrade_4', 'building_upgrade_omega'),
    ('Sophisticated-Backpacks', 'Building Upgrade'): _i('building_upgrade_1', 'building_upgrade_4', 'building_upgrade_omega'),
}
TILES = {  # page -> (kind, file, short line)
    'Features': ('r', 'block_stone', 'The mod in one list'), 'Getting-Started': ('r', 'mode_line', 'Quick start in 5 steps'),
    'Power-Level-and-Reach': ('i', 'reachupgrade3', 'Reach Upgrades 1 to 3'), 'Build-Modes': ('r', 'mode_sphere', '20 build modes'),
    'Modifiers': ('r', 'mod_mirror', 'Mirror, Radial Mirror, Array'), 'Replace-Modes': ('r', 'replace_blocks_and_air', 'Replace modes and Quick Replace'),
    'Survival-Rules': ('r', 'block_brick', 'Costs, mass breaking, undo'), 'Items-and-Recipes': ('i', 'omegarandomizerbag', 'Bags, upgrades, compressed blocks'),
    'Sophisticated-Backpacks': ('i', 'building_upgrade_omega', 'Building Upgrade and Tool Swapper'), 'Player-Settings-and-HUD': ('r', 'block_ghost', 'Player Settings screen and HUD'),
    'Configuration': ('r', 'block_stone', 'Server, common and client config'), 'Controls-and-Commands': ('r', 'mode_single', 'Keys and commands'),
    'Supported-Versions': ('r', 'block_grass', 'Minecraft 1.16.3 to 26.4.1'), 'Whats-New-in-7.1.0': ('r', 'mode_spiral_staircase', 'Changes since 7.0.0'), 'FAQ': ('r', 'block_gold', 'Answers and bug reports'),
}


def die(msg):
    sys.exit('build.py: ' + msg)


def slugify(s):
    return re.sub(r'[^a-z0-9]+', '-', s.lower()).strip('-')


# ------------------------------------------------------------------ markdown
class Ctx:
    def __init__(self, pages, page, prefix):
        self.pages, self.page, self.prefix = pages, page, prefix  # prefix: relative path from this page to the site root

    def page_url(self, name, anchor=''):
        slug = self.pages[name]['slug']
        return self.prefix + ('' if name == 'Home' else slug + '/') + (('#' + anchor) if anchor else '')

    def resolve(self, target):
        name, _, anchor = target.partition('#')
        key = {n.lower(): n for n in self.pages}.get(name.strip().replace(' ', '-').lower()) if name else self.page
        if key is None:
            die(f'{self.page}.md links to a page that does not exist: "{target}"')
        return self.page_url(key, anchor) if name else '#' + anchor

    def image(self, url, alt):
        m = re.search(r'/(\d\d-[a-z0-9-]+)-png\.png$', url) or re.fullmatch(r'shots/(\d\d-[a-z0-9-]+)\.png', url)
        if not m or not any(os.path.exists(os.path.join(d, m.group(1) + '.png')) for d in SHOTS):
            die(f'{self.page}.md uses an image without a local copy: {url}')
        return self.prefix + f'assets/shots/{m.group(1)}.png'


def inline(s, cx):
    codes = []
    def keep(m):
        codes.append('<code>' + html.escape(m.group(1)) + '</code>')
        return f'\x00{len(codes) - 1}\x00'
    s = re.sub(r'`([^`]+)`', keep, s)
    s = html.escape(s, quote=False)
    s = re.sub(r'!\[([^\]]*)\]\(([^)\s]+)\)', lambda m: f'<img src="{cx.image(m.group(2), m.group(1))}" alt="{html.escape(m.group(1))}">', s)
    s = re.sub(r'\[\[([^\]|]+)(?:\|([^\]]+))?\]\]', lambda m: f'<a href="{cx.resolve(m.group(2) or m.group(1))}">{m.group(1)}</a>', s)
    def link(m):
        t = m.group(2).replace('&amp;', '&')
        ext = re.match(r'https?://', t)
        return f'<a href="{html.escape(t) if ext else cx.resolve(t)}"{" rel=\"noopener\"" if ext else ""}>{m.group(1)}</a>'
    s = re.sub(r'\[([^\]]+)\]\(([^)\s]+)\)', link, s)
    s = re.sub(r'&lt;(https?://[^\s&]+)&gt;', r'<a href="\1" rel="noopener">\1</a>', s)
    s = re.sub(r'\*\*(.+?)\*\*', r'<strong>\1</strong>', s)
    s = re.sub(r'(?<![\w*])\*([^*\s][^*]*?)\*(?![\w*])', r'<em>\1</em>', s)
    return re.sub(r'\x00(\d+)\x00', lambda m: codes[int(m.group(1))], s)


LIST_RE = re.compile(r'^(\s*)([-*]|\d+\.)\s+(.*)$')


def is_start(lines, i):
    ln = lines[i]
    return bool(re.match(r'(#{1,6}\s|```|>|---+$)', ln) or LIST_RE.match(ln) or (ln.startswith('|') and i + 1 < len(lines) and re.match(r'^\|[\s:|-]+\|$', lines[i + 1])))


def blocks(lines, cx):
    out, i, n = [], 0, len(lines)
    while i < n:
        ln = lines[i]
        if not ln.strip():
            i += 1
        elif ln.startswith('```'):
            j = i + 1
            while j < n and not lines[j].startswith('```'):
                j += 1
            out.append('<pre><code>' + html.escape('\n'.join(lines[i + 1:j])) + '</code></pre>')
            i = j + 1
        elif ln.startswith('|') and i + 1 < n and re.match(r'^\|[\s:|-]+\|$', lines[i + 1]):
            cells = lambda r: [c.strip() for c in re.split(r'(?<!\\)\|', r.strip().strip('|'))]
            j = i + 2
            while j < n and lines[j].startswith('|'):
                j += 1
            head = ''.join(f'<th scope="col">{inline(c, cx)}</th>' for c in cells(lines[i]))
            body = ''.join('<tr>' + ''.join(f'<td>{inline(c.replace(chr(92) + "|", "|"), cx)}</td>' for c in cells(r)) + '</tr>' for r in lines[i + 2:j])
            out.append(f'<div class="tablewrap" tabindex="0" role="region" aria-label="Table"><table><thead><tr>{head}</tr></thead><tbody>{body}</tbody></table></div>')
            i = j
        elif ln.startswith('>'):
            j = i
            while j < n and lines[j].startswith('>'):
                j += 1
            out.append('<blockquote class="note">' + blocks([l[1:].lstrip() for l in lines[i:j]], cx) + '</blockquote>')
            i = j
        elif re.match(r'---+$', ln):
            out.append('<hr>')
            i += 1
        elif LIST_RE.match(ln):
            m0 = LIST_RE.match(ln)
            base, ordered = len(m0.group(1)), m0.group(2)[0].isdigit()
            items, j = [], i
            while j < n:
                m = LIST_RE.match(lines[j])
                if not m or len(m.group(1)) != base:
                    break
                body, j = [m.group(3)], j + 1
                while j < n:
                    nxt = lines[j]
                    if not nxt.strip():
                        k = j
                        while k < n and not lines[k].strip():
                            k += 1
                        if k < n and len(lines[k]) - len(lines[k].lstrip()) > base:
                            body.append('')
                            j += 1
                            continue
                        break
                    if len(nxt) - len(nxt.lstrip()) > base:
                        body.append(nxt[base + 2:] if nxt[:base + 2].strip() == '' else nxt.lstrip())
                        j += 1
                    else:
                        break
                items.append(body)
            tag = 'ol' if ordered else 'ul'
            lis = []
            for body in items:
                h = blocks(body, cx)
                if h.startswith('<p>') and h.count('<p>') == 1:
                    h = h[3:].replace('</p>', '', 1)
                lis.append(f'<li>{h}</li>')
            out.append(f'<{tag}>' + ''.join(lis) + f'</{tag}>')
            i = j
        else:
            j = i + 1
            while j < n and lines[j].strip() and not is_start(lines, j):
                j += 1
            text = ' '.join(l.strip() for l in lines[i:j])
            m = re.fullmatch(r'!\[([^\]]*)\]\(([^)\s]+)\)', text)
            if m:
                out.append(f'<figure class="pic px" data-r="3"><div><img src="{cx.image(m.group(2), m.group(1))}" alt="{html.escape(m.group(1))}" loading="lazy"><figcaption>{html.escape(m.group(1))}</figcaption></div></figure>')
            else:
                out.append(f'<p>{inline(text, cx)}</p>')
            i = j
    return '\n'.join(out)


def sections(text):
    """-> (h1 title, [(heading or None, lines)]); sections split at ## and ### headings, outside code fences."""
    title, secs, cur, fence = None, [], (None, []), False
    for ln in text.splitlines():
        if ln.startswith('```'):
            fence = not fence
        m = None if fence else re.match(r'(#{1,3})\s+(.*)', ln)
        if m and len(m.group(1)) == 1 and title is None:
            title = m.group(2).strip()
        elif m:
            secs.append(cur)
            cur = (m.group(2).strip(), [])
        else:
            cur[1].append(ln)
    secs.append(cur)
    return title, [s for s in secs if s[0] or any(l.strip() for l in s[1])]


# ------------------------------------------------------------------ pages
def asset(kind, name, prefix):
    return f'{prefix}assets/{"renders" if kind == "r" else "items"}/{name}.png'


def img(kind, name, prefix, cls='', alt=''):
    return f'<img class="{kind}{" " + cls if cls else ""}" src="{asset(kind, name, prefix)}" alt="{alt}">'


def strip(items, prefix):
    tiles = ''.join(f'<li class="tile px" data-r="3"><div><div class="r">{img(k, n, prefix, "item" if k == "i" else "")}</div><p class="n">{html.escape(l)}</p></div></li>' for k, n, l in items)
    return f'<ul class="strip" aria-label="Illustrations">{tiles}</ul>'


def panel(cx, heading, body, extra=''):
    if not heading:
        return f'<section class="panel px" data-r="4"><div class="in">{extra}{body}</div></section>'
    sid = slugify(heading)
    return (f'<section class="panel px" data-r="4" aria-labelledby="{sid}"><div class="in"><h2 id="{sid}"><a class="anchor" href="#{sid}" aria-label="Link to this section">#</a>{html.escape(heading)}</h2>'
            f'{extra}{body}</div></section>')


def banner(page, title, prefix, hero=None):
    l, r = ART[page]
    a = lambda t, side: img(t[0], t[1], prefix, 'art item' if t[0] == 'i' else 'art')
    return (f'<header class="banner px" data-r="5"><div>{a(l, 0)}<div class="txt"><p class="kicker">Wiki</p><h1>{html.escape(title)}</h1></div>{a(r, 1)}</div></header>')


def plain(h):
    return html.unescape(re.sub(r'<[^>]+>', '', h)).strip()


def render_page(pages, order, name, nav_html_for):
    pg = pages[name]
    prefix = '' if name == 'Home' else '../'
    cx = Ctx(pages, name, prefix)
    title, secs = sections(pg['text'])
    panels, desc = [], ''
    for heading, lines in secs:
        if name == 'Home' and heading == 'Guide':
            tiles = ''.join(
                f'<li><a class="tile px hot" data-r="3" href="{cx.page_url(n)}"><div><div class="r">{img(k, f, prefix, "item" if k == "i" else "")}</div><p class="n">{html.escape(pages[n]["label"])}</p><p class="d">{html.escape(s)}</p></div></a></li>'
                for n in order[1:] for k, f, s in [TILES[n]])
            panels.append(panel(cx, 'Guide', f'<ul class="tiles">{tiles}</ul>'))
            continue
        lines = list(lines)
        if name == 'Home' and not heading:  # the CurseForge-hosted title image and buttons are replaced by the hero
            lines = [l for l in lines if not re.match(r'^!?\[?!\[', l) and not l.startswith('![')]
        body = blocks(lines, cx)
        if not desc:
            m = re.search(r'<(?:p|li)>(.*?)</(?:p|li)>', body, re.S)
            desc = plain(m.group(1)) if m else ''
        s = STRIPS.get((name, heading))
        panels.append(panel(cx, heading, body, strip(s, prefix) if s else ''))
    desc = re.sub(r'\s+', ' ', desc)
    desc = desc if len(desc) <= 160 else desc[:157].rsplit(' ', 1)[0] + '...'
    if name == 'Home':
        top = ('<section class="hero" aria-label="Effortless Building Expanded">'
               f'<div class="hero-top"><img class="logo" src="{prefix}assets/logo.png" width="128" height="128" alt="">'
               f'<h1><img src="{prefix}assets/title.png" alt="Effortless Building Expanded" width="832" height="186"></h1></div>'
               f'<div class="stage px" data-r="5"><div><img class="r" src="{prefix}assets/renders/hero.png" alt="Isometric blocks: a stone-brick build, a gold block marking a clicked point and a cyan preview copy"></div></div>'
               '<p class="tagline">Click two or three points. A whole line, wall, sphere or hill is placed at once.</p>'
               '<ul class="chips"><li class="chip gold">Version 7.1.0</li><li class="chip lime">Minecraft 1.16.3 to 26.4.1</li><li class="chip">Fabric</li><li class="chip">NeoForge</li><li class="chip">Forge</li><li class="chip glass">Fair in Survival</li></ul>'
               '</section>')
        page_title = SITE + ' - Wiki'
    else:
        top = banner(name, title, prefix)
        page_title = f'{title} - {SITE} Wiki'
    i = order.index(name)
    def pg_link(j, cls, lab):
        n = order[j]
        return f'<a class="{cls} px" data-r="3" href="{cx.page_url(n)}" rel="{"prev" if cls == "prev" else "next"}"><span>{lab}</span><b>{html.escape(pages[n]["label"])}</b></a>'
    pager = '<nav class="pager" aria-label="Previous and next page">' + (pg_link(i - 1, 'prev', 'Previous') if i else '<span></span>') + (pg_link(i + 1, 'next', 'Next') if i + 1 < len(order) else '<span></span>') + '</nav>'
    theme = 'cyan' if name in CYAN else 'amber' if name in AMBER else 'lime'
    return fill(page_title, desc or SITE + ' wiki', theme, prefix, prefix or './', nav_html_for(name, cx), top + '\n' + '\n'.join(panels), pager, pg['label'])


def fill(title, desc, theme, root, home, nav, content, pager, short):
    t = open(os.path.join(HERE, 'src', 'template.html'), encoding='utf-8').read()
    rep = {'title': html.escape(title), 'desc': html.escape(desc, quote=True), 'theme': theme, 'root': root, 'home': home, 'nav': nav, 'content': content,
           'pager': pager, 'short': html.escape(short), **URLS}
    return re.sub(r'\{\{(\w+)\}\}', lambda m: rep[m.group(1)], t)


# ------------------------------------------------------------------ build
def copy_assets():
    import importlib
    sys.path.insert(0, os.path.join(CF, 'tools'))
    importlib.import_module('render').main()
    A = os.path.join(DIST, 'assets')
    os.makedirs(A)
    shutil.copytree(os.path.join(CF, 'build', 'renders'), os.path.join(A, 'renders'))
    shutil.copytree(os.path.join(CF, 'src', 'fonts'), os.path.join(A, 'fonts'))
    shutil.copytree(ITEMS, os.path.join(A, 'items'))
    os.makedirs(os.path.join(A, 'shots'))
    for d in SHOTS:
        for f in os.listdir(d) if os.path.isdir(d) else ():
            if f.endswith('.png'):
                shutil.copy(os.path.join(d, f), os.path.join(A, 'shots', f))
    shutil.copy(TITLE, os.path.join(A, 'title.png'))
    shutil.copy(LOGO, os.path.join(A, 'logo.png'))
    shutil.copy(os.path.join(HERE, 'src', 'style.css'), os.path.join(A, 'style.css'))
    shutil.copy(os.path.join(HERE, 'src', 'site.js'), os.path.join(A, 'site.js'))
    logo = Image.open(LOGO).convert('RGBA')
    logo.resize((64, 64), Image.NEAREST).save(os.path.join(DIST, 'favicon.png'))
    logo.save(os.path.join(DIST, 'favicon.ico'), sizes=[(32, 32), (64, 64)])


def check_links():
    ids, files, bad, n = {}, [], [], 0
    for root, _, fs in os.walk(DIST):
        if '_shots' in root:
            continue
        for f in fs:
            p = os.path.join(root, f)
            files.append(p)
            if f.endswith('.html'):
                ids[p] = set(re.findall(r'\sid="([^"]+)"', open(p, encoding='utf-8').read()))
    for p in (f for f in files if f.endswith('.html')):
        text = open(p, encoding='utf-8').read()
        for attr, url in re.findall(r'\s(href|src)="([^"]*)"', text):
            if re.match(r'(https?:|mailto:|data:)', url):
                continue
            n += 1
            path, _, anchor = url.partition('#')
            if not path:
                tgt = p
            else:
                tgt = os.path.normpath(os.path.join(DIST, path.lstrip('/')) if path.startswith('/') else os.path.join(os.path.dirname(p), path))
                if os.path.isdir(tgt):
                    tgt = os.path.join(tgt, 'index.html')
            if not os.path.isfile(tgt):
                bad.append(f'{os.path.relpath(p, DIST)}: {attr}="{url}" does not exist')
            elif anchor and anchor not in ids.get(tgt, ()):
                bad.append(f'{os.path.relpath(p, DIST)}: {attr}="{url}" has no anchor #{anchor}')
    if bad:
        die('broken links:\n  ' + '\n  '.join(bad))
    print(f'links ok ({n} internal links and assets checked)')


def main():
    side = open(os.path.join(WIKI, '_Sidebar.md'), encoding='utf-8').read()
    order, labels = ['Home'], {'Home': 'Home'}
    for label, target in re.findall(r'\[([^\]]+)\]\(([^)]+)\)', side):
        if target != 'Home':
            order.append(target)
            labels[target] = label
    pages = {}
    for f in sorted(os.listdir(WIKI)):
        stem, ext = os.path.splitext(f)
        if ext == '.md' and not stem.startswith('_'):
            pages[stem] = {'slug': slugify(stem), 'text': open(os.path.join(WIKI, f), encoding='utf-8').read()}
    if set(pages) != set(order):
        die(f'_Sidebar.md and docs/wiki/*.md differ: {sorted(set(pages) ^ set(order))}')
    for n in pages:
        pages[n]['label'] = labels[n]
    if os.path.exists(DIST):
        shutil.rmtree(DIST)
    copy_assets()

    def nav_html_for(cur, cx):
        lis = ''.join(f'<li><a href="{cx.page_url(n)}"{" aria-current=\"page\"" if n == cur else ""}>{html.escape(labels[n])}</a></li>' for n in order)
        return f'<ul>{lis}</ul>'

    for n in order:
        out = os.path.join(DIST, 'index.html') if n == 'Home' else os.path.join(DIST, pages[n]['slug'], 'index.html')
        os.makedirs(os.path.dirname(out), exist_ok=True)
        open(out, 'w', encoding='utf-8').write(render_page(pages, order, n, nav_html_for))
    cx404 = Ctx(pages, 'Home', '/')
    body = ('<header class="banner px" data-r="5"><div><img class="art" src="/assets/renders/block_ghost.png" alt=""><div class="txt"><p class="kicker">Wiki</p><h1>Page not found</h1></div>'
            '<img class="art" src="/assets/renders/block_stone.png" alt=""></div></header>'
            '<section class="panel px" data-r="4"><div class="in"><p>This page does not exist. Pick one from the menu or go back to <a href="/">the wiki home</a>.</p></div></section>')
    open(os.path.join(DIST, '404.html'), 'w', encoding='utf-8').write(fill('Page not found - ' + SITE + ' Wiki', 'This page does not exist.', 'lime', '/', '/', nav_html_for('', cx404), body, '', 'Page not found'))
    check_links()
    os.makedirs(DIST_REDIRECT, exist_ok=True)
    open(os.path.join(DIST_REDIRECT, '_redirects'), 'w', encoding='utf-8', newline='\n').write(f'/* {WIKI_URL}/:splat 301\n')
    print(f'built {len(order)} pages + 404 into {os.path.relpath(DIST)}')


if __name__ == '__main__':
    main()
