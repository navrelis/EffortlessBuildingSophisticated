# Generates the CurseForge description header for Effortless Building Remastered: title.png, button-discord.png,
# button-wiki.png, preview.png next to this script. Ported from Simple Storage Remastered's header.ps1 (same style).
# Needs PowerShell 7 + System.Drawing and the Windows fonts "Arial Black" (title) and "Verdana" bold (button labels).
#   pwsh release/curseforge-header/header.ps1
# Title: the heavy font is drawn as a vector path, fattened with a round-join stroke (rounds every corner), thresholded to a
# pixel mask on a logical grid and scaled up 2x nearest-neighbour. Face gradient, gloss split, grain, bevel, extrusion and
# outline are painted per logical pixel. Buttons: own pixel frame; the Discord mark is Discord's official logo path
# (brand kit, used to link to the server) rasterised to the pixel grid; the book is an own pixel grid.
# No Minecraft/Mojang assets are used.
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
$out = $PSScriptRoot

if (-not ('Hdr' -as [type])) {
    $refs = @('System.Drawing', 'System.Drawing.Primitives', 'System.Drawing.Common', 'System.Collections', 'System.Runtime', 'System.Text.RegularExpressions', 'System.Private.Windows.GdiPlus', 'System.Private.Windows.Core') |
        ForEach-Object { try { [System.Reflection.Assembly]::Load($_).Location } catch { } } | Where-Object { $_ }
    Add-Type -ReferencedAssemblies $refs -TypeDefinition @'
using System;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.Drawing.Imaging;
using System.Drawing.Text;
using System.Globalization;
using System.Text.RegularExpressions;

public class Mask {
    public int W, H; public bool[] M;
    public Mask(int w, int h) { W = w; H = h; M = new bool[w * h]; }
    public bool At(int x, int y) { return x >= 0 && y >= 0 && x < W && y < H && M[y * W + x]; }
}

public class Pal { public int High, Top, Mid1, Mid2, Bot, Side0, Side1, Outline, Rim; public double Split; }

public class Cv {
    public int W, H; public int[] P;
    public Cv(int w, int h) { W = w; H = h; P = new int[w * h]; }
    public void Set(int x, int y, int c) { if (x >= 0 && y >= 0 && x < W && y < H) P[y * W + x] = c; }
    public int Get(int x, int y) { return (x >= 0 && y >= 0 && x < W && y < H) ? P[y * W + x] : 0; }
    public Bitmap ToBitmap(int s) {
        var b = new Bitmap(W * s, H * s, PixelFormat.Format32bppArgb);
        var d = b.LockBits(new Rectangle(0, 0, b.Width, b.Height), ImageLockMode.WriteOnly, PixelFormat.Format32bppArgb);
        var row = new int[W * s];
        for (int y = 0; y < H * s; y++) {
            for (int x = 0; x < W * s; x++) row[x] = P[(y / s) * W + x / s];
            System.Runtime.InteropServices.Marshal.Copy(row, 0, d.Scan0 + y * d.Stride, W * s);
        }
        b.UnlockBits(d); return b;
    }
}

public class Poly { public PointF[] P = new PointF[2048]; public int N; public void Add(PointF p) { P[N++] = p; } public PointF[] ToArray() { var a = new PointF[N]; Array.Copy(P, a, N); return a; } }

public static class Hdr {
    public static int C(int rgb) { return unchecked((int)0xFF000000) | rgb; }
    static int Cl(double v) { return v < 0 ? 0 : v > 255 ? 255 : (int)v; }
    public static int Lerp(int a, int b, double t) {
        if (t < 0) t = 0; if (t > 1) t = 1;
        int r = Cl(((a >> 16) & 255) + (((b >> 16) & 255) - ((a >> 16) & 255)) * t);
        int g = Cl(((a >> 8) & 255) + (((b >> 8) & 255) - ((a >> 8) & 255)) * t);
        int bl = Cl((a & 255) + ((b & 255) - (a & 255)) * t);
        return C((r << 16) | (g << 8) | bl);
    }
    public static int Shade(int a, double f) { return f <= 1 ? Lerp(C(0), a, f) : Lerp(a, C(0xFFFFFF), f - 1); }
    static double Hash(int a, int b) { int n = ((a * 73856093) ^ (b * 19349663)) & 0x7fffffff; n = (n ^ (n >> 13)) * 1274126177 & 0x7fffffff; return (n % 1000) / 1000.0; }

    static Mask Crop(Bitmap bm, int thr) {
        int w = bm.Width, h = bm.Height, x0 = w, x1 = -1, y0 = h, y1 = -1;
        var a = new bool[w * h];
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) if (bm.GetPixel(x, y).A >= thr) {
            a[y * w + x] = true; if (x < x0) x0 = x; if (x > x1) x1 = x; if (y < y0) y0 = y; if (y > y1) y1 = y; }
        var m = new Mask(x1 - x0 + 1, y1 - y0 + 1);
        for (int y = 0; y < m.H; y++) for (int x = 0; x < m.W; x++) m.M[y * m.W + x] = a[(y0 + y) * w + x0 + x];
        return m;
    }

    // Heavy rounded lettering: glyph outlines fattened by a round-join stroke of radius `round`, thresholded.
    public static Mask TextMask(string text, string font, float em, float track, float round, float ys) {
        var sf = StringFormat.GenericTypographic;
        using (var fam = new FontFamily(font)) using (var f = new Font(fam, em, FontStyle.Regular, GraphicsUnit.Pixel))
        using (var tmp = new Bitmap(4, 4)) using (var tg = Graphics.FromImage(tmp)) using (var path = new GraphicsPath(FillMode.Winding)) {
            float x = 0;
            foreach (char ch in text) {
                if (ch == ' ') { x += em * 0.32f + track; continue; }
                path.AddString(ch.ToString(), fam, 0, em, new PointF(x, 0), sf);
                x += tg.MeasureString(ch.ToString(), f, 10000, sf).Width + track;
            }
            using (var mx = new Matrix(1, 0, 0, ys, 0, 0)) path.Transform(mx);
            var b = path.GetBounds(); int pad = (int)round + 4;
            using (var bm = new Bitmap((int)b.Width + pad * 2, (int)b.Height + pad * 2, PixelFormat.Format32bppArgb)) using (var g = Graphics.FromImage(bm)) {
                g.SmoothingMode = SmoothingMode.AntiAlias; g.TranslateTransform(pad - b.X, pad - b.Y);
                g.FillPath(Brushes.White, path);
                if (round > 0) using (var pen = new Pen(Color.White, round * 2) { LineJoin = LineJoin.Round }) g.DrawPath(pen, path);
                return Crop(bm, 128);
            }
        }
    }

    // Erode (grow = false) or dilate (grow = true) a mask by a disk of radius r.
    static Mask Morph(Mask m, double r, bool grow) {
        int ri = (int)Math.Ceiling(r), pad = grow ? ri : 0; var o = new Mask(m.W + 2 * pad, m.H + 2 * pad);
        for (int y = 0; y < o.H; y++) for (int x = 0; x < o.W; x++) {
            bool v = !grow;
            for (int dy = -ri; dy <= ri && v != grow; dy++) for (int dx = -ri; dx <= ri; dx++)
                if (dx * dx + dy * dy <= r * r && m.At(x - pad + dx, y - pad + dy) == grow) { v = grow; break; }
            o.M[y * o.W + x] = v;
        }
        return o;
    }
    // Rounds every outer corner without changing the weight (erode, then dilate back).
    public static Mask Soften(Mask m, double r) {
        var e = Morph(m, r, false); var d = Morph(e, r, true); var o = new Mask(m.W, m.H); int pad = (d.W - m.W) / 2;
        for (int y = 0; y < m.H; y++) for (int x = 0; x < m.W; x++) o.M[y * m.W + x] = d.At(x + pad, y + pad);
        return o;
    }

    // Small label text: the font's own hinted 1-bit rendering, so the pixels are crisp.
    public static Mask LabelMask(string text, string font, float em) {
        using (var f = new Font(font, em, FontStyle.Bold, GraphicsUnit.Pixel))
        using (var bm = new Bitmap((int)(em * text.Length) + 20, (int)(em * 2) + 8, PixelFormat.Format32bppArgb)) using (var g = Graphics.FromImage(bm)) {
            g.TextRenderingHint = TextRenderingHint.SingleBitPerPixelGridFit;
            g.DrawString(text, f, Brushes.White, 4, 2, StringFormat.GenericTypographic);
            return Crop(bm, 128);
        }
    }

    // One title line: thick outline + thin rim, extruded side, shaded face.
    public static void PaintLine(Cv cv, Mask m, int ox, int oy, int depth, int ro, Pal p, int seed, int tex) {
        int w = m.W, h = m.H, eh = h + depth;
        var ext = new int[w * eh];                       // 0 = empty, 1 = face, k+1 = side at depth k
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) if (m.M[y * w + x])
            for (int k = 0; k <= depth; k++) { int i = (y + k) * w + x; if (ext[i] == 0 || ext[i] > k + 1) ext[i] = k + 1; }
        for (int pass = 0; pass < 2; pass++) {           // pass 0: rim (ro+1), pass 1: outline (ro)
            double r = pass == 0 ? ro + 1.3 : ro + 0.3; int ri = (int)Math.Ceiling(r); int col = pass == 0 ? p.Rim : p.Outline;
            for (int y = 0; y < eh; y++) for (int x = 0; x < w; x++) if (ext[y * w + x] != 0) {
                bool edge = x == 0 || y == 0 || x == w - 1 || y == eh - 1 || ext[y * w + x - 1] == 0 || ext[y * w + x + 1] == 0 || ext[(y - 1) * w + x] == 0 || ext[(y + 1) * w + x] == 0;
                if (!edge) continue;
                for (int dy = -ri; dy <= ri; dy++) for (int dx = -ri; dx <= ri; dx++) if (dx * dx + dy * dy <= r * r) cv.Set(ox + x + dx, oy + y + dy, col);
            }
        }
        for (int y = 0; y < eh; y++) for (int x = 0; x < w; x++) {
            int e = ext[y * w + x]; if (e == 0) continue;
            int c;
            if (e > 1) {
                c = Lerp(p.Side0, p.Side1, (e - 2) / (double)(depth - 1));
                if (e == 2) c = Shade(c, 0.82);                                           // crease under the face
                if (x == 0 || ext[y * w + x - 1] == 0) c = Shade(c, 1.12);                // lit left edge
                else if (x == w - 1 || ext[y * w + x + 1] == 0) c = Shade(c, 0.85);
            } else {
                double t = y / (double)(h - 1);
                c = t < p.Split ? Lerp(p.Top, p.Mid1, t / p.Split) : Lerp(p.Mid2, p.Bot, (t - p.Split) / (1 - p.Split));
                if (tex == 0) {                                                           // wood grain: horizontal streaks
                    int L = 5 + (int)(Hash(y, seed) * 9), off = (int)(Hash(y, seed + 7) * 40);
                    double v = Hash((x + off) / L, y * 31 + seed);
                    if (v < 0.22) c = Shade(c, 0.94); else if (v > 0.9) c = Shade(c, 1.06);
                } else {                                                                  // speckle
                    double v = Hash(x + seed, y);
                    if (v < 0.10) c = Shade(c, 0.93); else if (v > 0.92) c = Shade(c, 1.07);
                }
                if (!m.At(x, y - 1)) c = p.High;
                else if (!m.At(x, y - 2) || !m.At(x - 1, y)) c = Lerp(c, p.High, 0.55);
                else if (!m.At(x, y + 1)) c = Shade(c, 0.78);
                else if (!m.At(x + 1, y) || !m.At(x, y + 2)) c = Shade(c, 0.9);
            }
            cv.Set(ox + x, oy + y, c);
        }
    }

    // SVG path (M L H V C S A Z, absolute and relative) flattened and rasterised to a w x h pixel mask (>= 50% coverage).
    public static Mask SvgMask(string d, double vbW, double vbH, int w, int h) {
        var toks = Regex.Matches(d, @"[a-zA-Z]|[-+]?(?:\d*\.\d+|\d+)");
        var polys = new Poly[16]; int np = 0; Poly cur = null;
        int i = 0; char cmd = ' '; double x = 0, y = 0, sx = 0, sy = 0, px = 0, py = 0;
        Func<double> num = () => double.Parse(toks[i++].Value, CultureInfo.InvariantCulture);
        while (i < toks.Count) {
            if (char.IsLetter(toks[i].Value[0])) cmd = toks[i++].Value[0];
            bool rel = char.IsLower(cmd); double bx = rel ? x : 0, by = rel ? y : 0;
            switch (char.ToUpper(cmd)) {
                case 'M': x = bx + num(); y = by + num(); sx = x; sy = y; cur = new Poly(); polys[np++] = cur; cur.Add(new PointF((float)x, (float)y)); px = x; py = y; break;
                case 'L': x = bx + num(); y = by + num(); cur.Add(new PointF((float)x, (float)y)); px = x; py = y; break;
                case 'H': x = bx + num(); cur.Add(new PointF((float)x, (float)y)); px = x; py = y; break;
                case 'V': y = by + num(); cur.Add(new PointF((float)x, (float)y)); px = x; py = y; break;
                case 'Z': x = sx; y = sy; px = x; py = y; break;
                case 'C': case 'S': {
                    double x1, y1;
                    if (char.ToUpper(cmd) == 'C') { x1 = bx + num(); y1 = by + num(); } else { x1 = 2 * x - px; y1 = 2 * y - py; }
                    double x2 = bx + num(), y2 = by + num(), x3 = bx + num(), y3 = by + num();
                    for (int s = 1; s <= 16; s++) { double t = s / 16.0, u = 1 - t;
                        cur.Add(new PointF((float)(u * u * u * x + 3 * u * u * t * x1 + 3 * u * t * t * x2 + t * t * t * x3), (float)(u * u * u * y + 3 * u * u * t * y1 + 3 * u * t * t * y2 + t * t * t * y3))); }
                    px = x2; py = y2; x = x3; y = y3; break; }
                case 'A': {
                    double rx = num(), ry = num(); num(); bool fa = num() != 0, fs = num() != 0; double x2 = bx + num(), y2 = by + num();
                    double x1p = (x - x2) / 2, y1p = (y - y2) / 2, lam = x1p * x1p / (rx * rx) + y1p * y1p / (ry * ry);
                    if (lam > 1) { rx *= Math.Sqrt(lam); ry *= Math.Sqrt(lam); }
                    double den = rx * rx * y1p * y1p + ry * ry * x1p * x1p;
                    double co = den == 0 ? 0 : Math.Sqrt(Math.Max(0, (rx * rx * ry * ry - den) / den)) * (fa == fs ? -1 : 1);
                    double cxp = co * rx * y1p / ry, cyp = -co * ry * x1p / rx, cx = cxp + (x + x2) / 2, cy = cyp + (y + y2) / 2;
                    double th1 = Math.Atan2((y1p - cyp) / ry, (x1p - cxp) / rx), dth = Math.Atan2((-y1p - cyp) / ry, (-x1p - cxp) / rx) - th1;
                    if (!fs && dth > 0) dth -= 2 * Math.PI; if (fs && dth < 0) dth += 2 * Math.PI;
                    for (int s = 1; s <= 24; s++) { double th = th1 + dth * s / 24.0; cur.Add(new PointF((float)(cx + rx * Math.Cos(th)), (float)(cy + ry * Math.Sin(th)))); }
                    x = x2; y = y2; px = x; py = y; break; }
                default: throw new Exception("svg command " + cmd);
            }
        }
        const int ss = 8;
        using (var path = new GraphicsPath(FillMode.Alternate)) using (var bm = new Bitmap(w * ss, h * ss, PixelFormat.Format32bppArgb)) using (var g = Graphics.FromImage(bm)) {
            for (int q = 0; q < np; q++) if (polys[q].N > 2) path.AddPolygon(polys[q].ToArray());
            g.ScaleTransform((float)(w * ss / vbW), (float)(h * ss / vbH)); g.FillPath(Brushes.White, path);
            var m = new Mask(w, h);
            for (int yy = 0; yy < h; yy++) for (int xx = 0; xx < w; xx++) { int n = 0;
                for (int b = 0; b < ss; b++) for (int a = 0; a < ss; a++) if (bm.GetPixel(xx * ss + a, yy * ss + b).A > 127) n++;
                m.M[yy * w + xx] = n * 2 >= ss * ss; }
            return m;
        }
    }

    public static Mask GridMask(string[] rows) {
        var m = new Mask(rows[0].Length, rows.Length);
        for (int y = 0; y < m.H; y++) for (int x = 0; x < m.W; x++) m.M[y * m.W + x] = rows[y][x] != '.';
        return m;
    }

    static bool Inside(int x, int y, int w, int h, int r) {
        if (x < 0 || y < 0 || x >= w || y >= h) return false;
        int dx = Math.Min(x, w - 1 - x), dy = Math.Min(y, h - 1 - y);
        if (dx >= r || dy >= r) return true;
        double a = r - dx - 0.5, b = r - dy - 0.5; return a * a + b * b <= r * r;
    }
    static void Stamp(Cv cv, Mask m, int ox, int oy, int c) { for (int y = 0; y < m.H; y++) for (int x = 0; x < m.W; x++) if (m.M[y * m.W + x]) cv.Set(ox + x, oy + y, c); }

    // Framed button: dark outline, bevelled gold frame, coloured icon cell on the left, dark label panel.
    public static Cv Button(int w, int h, Mask icon, int iconBg, Mask label, int labelH) {
        var cv = new Cv(w, h); const int R = 6, F = 5, cell = 30;
        int[] gold = { C(0x241003), C(0xFFE27A), C(0xF6B02C), C(0xD98212), C(0x7A3C08) };
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            if (!Inside(x, y, w, h, R)) continue;
            int k = 0; while (k < F && Inside(x - k - 1, y - k - 1, w - 2 * k - 2, h - 2 * k - 2, Math.Max(R - k - 1, 1))) k++;
            bool tl = (x + y) < Math.Min(w, h) || Math.Min(x, y) < Math.Min(w - 1 - x, h - 1 - y);
            int c;
            if (k < F) { c = gold[k]; if (k == 1 && !tl) c = gold[3]; if (k == 3 && tl) c = gold[2]; if (k == 4 && !tl) c = C(0x9A5410); }
            else {
                double t = (y - F) / (double)(h - 2 * F - 1);
                if (x < F + cell) { c = Lerp(Shade(iconBg, 1.10), Shade(iconBg, 0.88), t); if (y == F) c = Shade(iconBg, 1.28); if (y == h - F - 1) c = Shade(iconBg, 0.72); }
                else if (x == F + cell) c = C(0x15161B);
                else { c = Lerp(C(0x3C3F4A), C(0x2A2C35), t); if (y == F || x == F + cell + 1) c = C(0x555967); if (y == h - F - 1) c = C(0x1F2027); }
            }
            cv.Set(x, y, c);
        }
        int ix = F + (cell - icon.W) / 2, iy = (h - icon.H) / 2;
        Stamp(cv, icon, ix, iy + 1, Shade(iconBg, 0.62)); Stamp(cv, icon, ix, iy, C(0xFFFFFF));
        int px0 = F + cell + 1, lx = px0 + (w - F - px0 - label.W) / 2, ly = (h - labelH) / 2;
        Stamp(cv, label, lx + 1, ly + 1, C(0x101116)); Stamp(cv, label, lx, ly, C(0xFFFFFF));
        return cv;
    }
}
'@
}
function P($o) { $p = [Pal]::new(); foreach ($k in $o.Keys) { $p.$k = if ($k -eq 'Split') { $o[$k] } else { [Hdr]::C($o[$k]) } }; $p }

# ---- title (logical grid x2 -> ~832 px wide) ----
$S = 2; $LW = 416; $font = 'Arial Black'; $round = 0.8; $soft = 3.2; $ys = 1.5; $ro = 2
$gold = P @{ High = 0xFFF8C4; Top = 0xFFE25A; Mid1 = 0xFFC02E; Mid2 = 0xFFA51C; Bot = 0xE86A0C; Side0 = 0xB8480F; Side1 = 0x6B2208; Outline = 0x2A0E04; Rim = 0x5A2A0C; Split = 0.52 }
# green taken from the lime logo (docs/art-final/logo/logo.py: #72d41e #5fbc16 #4ca410 #3a8c0a #2a7406, outline #123004)
$lime = P @{ High = 0xF0FFC8; Top = 0xB4F05A; Mid1 = 0x72D41E; Mid2 = 0x5FBC16; Bot = 0x3A8C0A; Side0 = 0x2A7406; Side1 = 0x123E04; Outline = 0x0A1E02; Rim = 0x1E4C08; Split = 0.52 }
$em1 = 30.0; while (([Hdr]::TextMask('EFFORTLESS BUILDING', $font, $em1 + 0.5, 1.5, $round, $ys)).W -le ($LW - 2 * $ro - 6)) { $em1 += 0.5 }
$m1 = [Hdr]::Soften([Hdr]::TextMask('EFFORTLESS BUILDING', $font, $em1, 0.5, $round, $ys), $soft)
$m2 = [Hdr]::Soften([Hdr]::TextMask('REMASTERED', $font, $em1 * 1.1, 4.5, $round, $ys), $soft)
$d1 = [int][Math]::Round($m1.H * 0.2); $d2 = [int][Math]::Round($m2.H * 0.2)
$y1 = $ro + 2; $y2 = $y1 + $m1.H + $d1 - 4
$tc = [Cv]::new($LW, $y2 + $m2.H + $d2 + $ro + 3)
[Hdr]::PaintLine($tc, $m1, [int](($LW - $m1.W) / 2), $y1, $d1, $ro, $gold, 0, 0)
[Hdr]::PaintLine($tc, $m2, [int](($LW - $m2.W) / 2), $y2, $d2, $ro, $lime, 500, 1)
$title = $tc.ToBitmap($S)
$title.Save((Join-Path $out 'title.png'), [System.Drawing.Imaging.ImageFormat]::Png)

# ---- buttons (logical 128x32 x2 -> 256x64) ----
# Discord's logo mark, path from the official brand kit SVG (viewBox 127.14 x 96.36).
$clyde = 'M107.7,8.07A105.15,105.15,0,0,0,81.47,0a72.06,72.06,0,0,0-3.36,6.83A97.68,97.68,0,0,0,49,6.83,72.37,72.37,0,0,0,45.64,0,105.89,105.89,0,0,0,19.39,8.09C2.79,32.65-1.71,56.6.54,80.21h0A105.73,105.73,0,0,0,32.71,96.36,77.7,77.7,0,0,0,39.6,85.25a68.42,68.42,0,0,1-10.85-5.18c.91-.66,1.8-1.34,2.66-2a75.57,75.57,0,0,0,64.32,0c.87.71,1.76,1.39,2.66,2a68.68,68.68,0,0,1-10.87,5.19,77,77,0,0,0,6.89,11.1A105.25,105.25,0,0,0,126.6,80.22h0C129.24,52.84,122.09,29.11,107.7,8.07ZM42.45,65.69C36.18,65.69,31,60,31,53s5-12.74,11.43-12.74S54,46,53.89,53,48.84,65.69,42.45,65.69Zm42.24,0C78.41,65.69,73.25,60,73.25,53s5-12.74,11.44-12.74S96.23,46,96.12,53,91.08,65.69,84.69,65.69Z'
$iconDiscord = [Hdr]::SvgMask($clyde, 127.14, 96.36, 20, 15)
$iconBook = [Hdr]::GridMask(@(
        '.WWWWWW.....WWWWWW.',
        'WWWWWWWW...WWWWWWWW',
        'WWWWWWWWW.WWWWWWWWW',
        'WW.....WW.WW.....WW',
        'WWWWWWWWW.WWWWWWWWW',
        'WW.....WW.WW.....WW',
        'WWWWWWWWW.WWWWWWWWW',
        'WW.....WW.WW.....WW',
        'WWWWWWWWW.WWWWWWWWW',
        'WWWWWWWWW.WWWWWWWWW',
        '.WWWWWWWW.WWWWWWWW.',
        '..........W........',
        'WWWWWWWWWWWWWWWWWWW',
        '.WWWWWWWWWWWWWWWWW.'))
$lh = ([Hdr]::LabelMask('Discord', 'Verdana', 14)).H
$bd = ([Hdr]::Button(128, 32, $iconDiscord, [Hdr]::C(0x5865F2), [Hdr]::LabelMask('Discord', 'Verdana', 14), $lh)).ToBitmap(2)
$bwk = ([Hdr]::Button(128, 32, $iconBook, [Hdr]::C(0x3E9E3A), [Hdr]::LabelMask('Wiki Page', 'Verdana', 14), $lh)).ToBitmap(2)
$bd.Save((Join-Path $out 'button-discord.png'), [System.Drawing.Imaging.ImageFormat]::Png)
$bwk.Save((Join-Path $out 'button-wiki.png'), [System.Drawing.Imaging.ImageFormat]::Png)

# ---- preview: dark page background, title over the two buttons ----
$gapB = 16; $pw = 849; $ph = $title.Height + 18 + $bd.Height + 22
$pv = New-Object System.Drawing.Bitmap($pw, $ph); $g = [System.Drawing.Graphics]::FromImage($pv); $g.Clear([System.Drawing.Color]::FromArgb(255, 13, 13, 13))
$g.DrawImage($title, [int](($pw - $title.Width) / 2), 8, $title.Width, $title.Height)
$bx = [int](($pw - ($bd.Width * 2 + $gapB)) / 2); $by = $title.Height + 18
$g.DrawImage($bd, $bx, $by, $bd.Width, $bd.Height); $g.DrawImage($bwk, $bx + $bd.Width + $gapB, $by, $bwk.Width, $bwk.Height)
$g.Dispose()
$pv.Save((Join-Path $out 'preview.png'), [System.Drawing.Imaging.ImageFormat]::Png)
Write-Host "wrote title.png ($($title.Width) x $($title.Height)), button-discord.png, button-wiki.png ($($bd.Width) x $($bd.Height)), preview.png -> $out"
