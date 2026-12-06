"""py site/shots.py  ->  site/dist/_shots/<page>-<width>.png via a local server and headless Edge (run after build.py)."""
import functools, http.server, os, subprocess, tempfile, threading
HERE = os.path.dirname(os.path.abspath(__file__))
DIST = os.path.join(HERE, 'dist')
EDGE = os.environ.get('EDGE_PATH', r'C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe')
PAGES = {'home': '', 'build-modes': 'build-modes/', 'items-and-recipes': 'items-and-recipes/', 'configuration': 'configuration/', 'modifiers': 'modifiers/', '404': '404.html'}
os.makedirs(os.path.join(DIST, '_shots'), exist_ok=True)
srv = http.server.ThreadingHTTPServer(('127.0.0.1', 0), functools.partial(http.server.SimpleHTTPRequestHandler, directory=DIST))
http.server.SimpleHTTPRequestHandler.log_message = lambda *a: None
threading.Thread(target=srv.serve_forever, daemon=True).start()
for name, path in PAGES.items():
    for w, h in ((1280, 3400), (390, 6000)):
        with tempfile.TemporaryDirectory() as prof:
            url = f'http://127.0.0.1:{srv.server_port}/{path}'
            if w < 500:  # Edge's headless window has a minimum width: show the page in a narrow iframe instead
                wrap = os.path.join(DIST, '_shots', 'wrap.html')
                open(wrap, 'w').write(f'<body style="margin:0;background:#333"><iframe src="/{path}" width="{w}" height="{h}" style="border:0"></iframe>')
                url = f'http://127.0.0.1:{srv.server_port}/_shots/wrap.html'
            subprocess.run([EDGE, '--headless=new', '--disable-gpu', '--hide-scrollbars', '--force-device-scale-factor=1', f'--user-data-dir={prof}',
                            '--virtual-time-budget=4000', f'--window-size={w},{h}', f'--screenshot={os.path.join(DIST, "_shots", f"{name}-{w}.png")}',
                            url], check=True, capture_output=True, timeout=120)
print('shots in', os.path.join(DIST, '_shots'))
