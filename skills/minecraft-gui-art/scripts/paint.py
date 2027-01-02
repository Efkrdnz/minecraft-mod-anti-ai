"""paint.py - draw GUI art by hand, in code, one texel at a time.

Everything is a MASK (numpy bool array, h x w) that you give a MATERIAL (a ramp of
5 to 8 colours) and a FORM (how it meets the light). No anti-aliasing, no blur, no
alpha gradients: what comes out is pixel art on the GUI grid.

    from paint import *
    c = Canvas(120, 40)
    wood = ramp('#7a4a2c', n=7)
    plank = rough(c.poly([(3,8),(116,5),(114,33),(5,36)]), 1.2, 9, seed=3)
    c.form(plank, wood, edge=2, tex=grain(c, 0, 14, 3, seed=5), amp=1.4)
    c.outline(plank, '#1d1014')
    c.save('plank.png')

Needs numpy and Pillow.
"""
import math
import numpy as np
from PIL import Image

# ---------------------------------------------------------------- colour
def rgb(c):
    if isinstance(c, str):
        c = c.lstrip('#')
        return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4))
    return tuple(int(v) for v in c[:3])

def _lin(v):
    v = np.asarray(v, float) / 255
    return np.where(v <= .04045, v / 12.92, ((v + .055) / 1.055) ** 2.4)

def _srgb(v):
    v = np.clip(v, 0, 1)
    return np.round(255 * np.where(v <= .0031308, 12.92 * v, 1.055 * v ** (1 / 2.4) - .055)).astype(int)

_M1 = np.array([[.4122214708, .5363325363, .0514459929], [.2119034982, .6806995451, .1073969566], [.0883024619, .2817188376, .6299787005]])
_M2 = np.array([[.2104542553, .7936177850, -.0040720468], [1.9779984951, -2.4285922050, .4505937099], [.0259040371, .4072426305, -.4328467890]])
def oklab(c): return _M2 @ np.cbrt(_M1 @ _lin(rgb(c)))
def unoklab(l): return tuple(int(v) for v in _srgb(np.linalg.inv(_M1) @ (np.linalg.inv(_M2) @ np.asarray(l)) ** 3))
def lum(c): return float(oklab(c)[0])

def ramp(body, n=7, dark='#16102a', light='#fff1c4', low=None, high=None, pull=.45):
    """Dark to light, n colours, body in the middle. The darks lean toward `dark`
    (what fills the shadow) and the lights toward `light` (what the lamp is made of),
    so the hue turns along the ramp, as in hand-drawn art."""
    b, d, l = oklab(body), oklab(dark), oklab(light)
    lo = low if low is not None else max(.10, b[0] * .34)
    hi = high if high is not None else min(.97, b[0] + (1 - b[0]) * .68)
    out, mid = [], (n - 1) / 2
    for i in range(n):
        t = (i - mid) / mid
        k = abs(t) ** 1.25 * pull
        L = b[0] + (t * (hi - b[0]) if t > 0 else -t * (lo - b[0]))
        ab = b[1:] * (1 - k) + (l if t > 0 else d)[1:] * k
        out.append(unoklab([L, *ab]))
    return out

def mix(a, b, t):
    return unoklab(oklab(a) * (1 - t) + oklab(b) * t)

# ---------------------------------------------------------------- mask tools
def shift(m, dx, dy, fill=False):
    o = np.full_like(m, fill); h, w = m.shape
    if abs(dx) >= w or abs(dy) >= h: return o
    o[max(0, dy):h + min(0, dy), max(0, dx):w + min(0, dx)] = m[max(0, -dy):h + min(0, -dy), max(0, -dx):w + min(0, -dx)]
    return o

N4, N8 = [(1, 0), (-1, 0), (0, 1), (0, -1)], [(1, 0), (-1, 0), (0, 1), (0, -1), (1, 1), (1, -1), (-1, 1), (-1, -1)]
def grow(m, r=1, diag=False):
    for i in range(r):
        o = m.copy()
        for d in (N8 if (diag or i % 2) else N4): o |= shift(m, *d)
        m = o
    return m
def shrink(m, r=1, diag=False): return ~grow(~m, r, diag)
def rim(m, diag=False): return m & ~shrink(m, 1, diag)
def depth(m, far=64):
    """Distance to the edge inside the mask, in texels (1 at the edge)."""
    d = np.zeros(m.shape); cur = m; k = 0
    while cur.any() and k < far:
        d += cur; cur = shrink(cur, 1, diag=bool(k % 2)); k += 1
    return d
def mirror(m): return m[:, ::-1]

def noise(shape, sx, sy, seed=0, angle=0.0, octaves=2):
    """Smooth value noise, -1..1. sx, sy: size of a blob in texels."""
    h, w = shape[:2]; r = np.random.default_rng(seed)
    yy, xx = np.mgrid[0:h, 0:w].astype(float)
    a = math.radians(angle); u = xx * math.cos(a) + yy * math.sin(a); v = -xx * math.sin(a) + yy * math.cos(a)
    out = np.zeros((h, w)); amp = 1; tot = 0
    for o in range(octaves):
        g = r.uniform(-1, 1, (256, 256)); uu, vv = u / sx * 2 ** o + 91.3, v / sy * 2 ** o + 47.7
        i, j = np.floor(uu).astype(int), np.floor(vv).astype(int); f, e = uu - i, vv - j
        f, e = f * f * (3 - 2 * f), e * e * (3 - 2 * e)
        G = lambda p, q: g[q % 256, p % 256]
        out += amp * ((G(i, j) * (1 - f) + G(i + 1, j) * f) * (1 - e) + (G(i, j + 1) * (1 - f) + G(i + 1, j + 1) * f) * e)
        tot += amp; amp *= .5
    return out / tot * 1.4

def rough(m, amount=1.0, size=6, seed=0):
    """Push the edge in and out by up to `amount` texels: cut, torn, worn by hand."""
    h, w = m.shape
    dx, dy = noise(m.shape, size, size, seed) * amount, noise(m.shape, size, size, seed + 77) * amount
    yy, xx = np.mgrid[0:h, 0:w]
    sx, sy = np.round(xx + dx).astype(int), np.round(yy + dy).astype(int)
    ok = (sx >= 0) & (sy >= 0) & (sx < w) & (sy < h)
    return np.where(ok, m[np.clip(sy, 0, h - 1), np.clip(sx, 0, w - 1)], False)

def smooth(m, k=5):
    """Take single bumps and dents off an edge: a texel goes with the majority."""
    n = sum(shift(m, *d).astype(int) for d in N8)
    return np.where(n >= k, True, np.where(n <= 8 - k, False, m))

def blobs(m):
    """Connected pieces of a mask, biggest first."""
    left = m.copy(); out = []
    while left.any():
        y, x = np.argwhere(left)[0]; cur = np.zeros_like(m); cur[y, x] = True
        while True:
            nx = grow(cur, 1, True) & left
            if (nx == cur).all(): break
            cur = nx
        out.append(cur); left = left & ~cur
    return sorted(out, key=lambda b: -b.sum())

# ---------------------------------------------------------------- surfaces (fields, about -1..1)
def grain(c, angle, length, width, seed=0):
    """Long fibres: wood, hair, brushed metal, cloth folds."""
    return noise(c.shape, length, width, seed, angle, 2)
def hammered(c, size=6, seed=0):
    """Facets: beaten metal, chipped stone, ice, scales without order."""
    id_, d1, d2 = cells(c, size, seed); r = np.random.default_rng(seed).uniform(-1, 1, 4096)
    return r[id_ % 4096]
def cells(c, size, seed=0, stretch=(1, 1)):
    """Worley cells: (cell number, distance to the nearest point, to the second)."""
    h, w = c.shape; yy, xx = np.mgrid[0:h, 0:w].astype(float); xx, yy = xx / size / stretch[0], yy / size / stretch[1]
    r = np.random.default_rng(seed); P = r.uniform(0, 1, (64, 64, 2)); gi, gj = np.floor(xx).astype(int), np.floor(yy).astype(int)
    b1 = np.full((h, w), 9.); b2 = b1.copy(); ident = np.zeros((h, w), int)
    for dj in (-1, 0, 1):
        for di in (-1, 0, 1):
            i, j = gi + di, gj + dj; p = P[j % 64, i % 64]
            d = np.hypot(i + p[..., 0] - xx, j + p[..., 1] - yy)
            n = d < b1; b2 = np.where(n, b1, np.minimum(b2, d)); b1 = np.where(n, d, b1); ident = np.where(n, (i * 131 + j * 7919) % 4096, ident)
    return ident, b1, b2
def weave(c, pitch=3):
    h, w = c.shape; yy, xx = np.mgrid[0:h, 0:w]
    return np.where((xx // pitch + yy // pitch) % 2, .5, -.5) + np.where((xx % pitch == 0) | (yy % pitch == 0), -.5, .2)
def fade(c, x0, y0, x1, y1):
    """0 at the first point, 1 at the second: where light falls off or dirt gathers."""
    h, w = c.shape; yy, xx = np.mgrid[0:h, 0:w]; l = (x1 - x0) ** 2 + (y1 - y0) ** 2
    return np.clip(((xx - x0) * (x1 - x0) + (yy - y0) * (y1 - y0)) / l, 0, 1)
def glow(c, x, y, r, squash=1.0):
    """1 at the lamp, 0 at distance r. Use as tex: it lights the material in steps."""
    h, w = c.shape; yy, xx = np.mgrid[0:h, 0:w]
    return np.clip(1 - np.hypot(xx - x, (yy - y) / squash) / r, 0, 1)

# ---------------------------------------------------------------- canvas
class Canvas:
    def __init__(self, w, h, bg=None):
        self.w, self.h, self.shape = w, h, (h, w)
        self.px = np.zeros((h, w, 4), np.uint8)
        if bg: self.px[:] = (*rgb(bg), 255)

    # shapes -> masks. Coordinates are texel centres; x right, y down.
    def none(self): return np.zeros(self.shape, bool)
    def all(self): return np.ones(self.shape, bool)
    def rect(self, x, y, w, h):
        m = self.none(); m[max(0, int(y)):max(0, int(y + h)), max(0, int(x)):max(0, int(x + w))] = True; return m
    def poly(self, pts):
        yy, xx = np.mgrid[0:self.h, 0:self.w].astype(float); m = self.none(); n = len(pts)
        for i in range(n):
            (x0, y0), (x1, y1) = pts[i], pts[(i + 1) % n]
            if y0 == y1: continue
            c = (y0 <= yy) != (y1 <= yy)
            m ^= c & (xx < (x1 - x0) * (yy - y0) / (y1 - y0) + x0)
        return m
    def ellipse(self, cx, cy, rx, ry=None, angle=0):
        ry = ry or rx; yy, xx = np.mgrid[0:self.h, 0:self.w]; a = math.radians(angle)
        u = (xx - cx) * math.cos(a) + (yy - cy) * math.sin(a); v = -(xx - cx) * math.sin(a) + (yy - cy) * math.cos(a)
        return (u / rx) ** 2 + (v / ry) ** 2 <= 1
    def ring(self, cx, cy, r, width, a0=0, a1=360):
        """Arc of a ring, degrees clockwise from the right."""
        yy, xx = np.mgrid[0:self.h, 0:self.w]; d = np.hypot(xx - cx, yy - cy); a = np.degrees(np.arctan2(yy - cy, xx - cx)) % 360
        return (d <= r) & (d > r - width) & (((a - a0) % 360) <= (a1 - a0))
    def line(self, pts, width=1, end=None):
        """A stroke through points. width: a number, or a list (one per point) for a
        line that swells and thins like a pen, a root or a horn."""
        pts = [tuple(map(float, p)) for p in pts]; n = len(pts)
        ws = list(width) if isinstance(width, (list, tuple)) else [width] * n
        if end is not None: ws = [width + (end - width) * i / (n - 1) for i in range(n)]
        m = self.none(); yy, xx = np.mgrid[0:self.h, 0:self.w].astype(float)
        for i in range(n - 1):
            (x0, y0), (x1, y1) = pts[i], pts[i + 1]; L = math.hypot(x1 - x0, y1 - y0); k = max(ws[i], ws[i + 1])
            if k <= 1.5:
                for s in range(int(max(abs(x1 - x0), abs(y1 - y0))) + 1):
                    t = s / max(1, int(max(abs(x1 - x0), abs(y1 - y0)))); x, y = round(x0 + (x1 - x0) * t), round(y0 + (y1 - y0) * t)
                    if 0 <= x < self.w and 0 <= y < self.h: m[y, x] = True
                continue
            t = np.clip(((xx - x0) * (x1 - x0) + (yy - y0) * (y1 - y0)) / max(L * L, 1e-6), 0, 1)
            m |= np.hypot(xx - x0 - t * (x1 - x0), yy - y0 - t * (y1 - y0)) <= (ws[i] + (ws[i + 1] - ws[i]) * t) / 2
        return m
    def curve(self, pts, width=1, steps=10):
        """Like line, but bends smoothly through the points (Catmull-Rom)."""
        p, w = bend(pts, width, steps); return self.line(p, w)

    # paint
    def flat(self, m, color, alpha=255):
        self.px[m] = (*rgb(color), alpha)
    def levels(self, m, R, f):
        """f = position on the ramp (0 = darkest) for every texel."""
        i = np.clip(np.floor(np.asarray(f) + .5), 0, len(R) - 1).astype(int)
        i = np.broadcast_to(i, self.shape); col = np.array([rgb(c) for c in R], np.uint8)
        self.px[m] = np.concatenate([col[i[m]], np.full((int(m.sum()), 1), 255, np.uint8)], 1)
    def form(self, m, R, base=None, edge=1, kind='slab', tex=0, amp=1.0, light=(-1, -2), lift=1.6, shade=1.6):
        """Give a mask a body under one lamp (top, a little left).
        slab    flat face, lit top edges, dark bottom edges, `edge` texels wide
        round   a rod, a bead, a horn: light rolls over the whole width
        sunk    a slab pressed INTO something: slots, trays, carved lines
        sheet   no edge light at all: paper, cloth, painted things
        tex/amp a surface field added before the colour is chosen"""
        n = len(R); base = (n - 1) / 2 if base is None else base; f = np.full(self.shape, float(base))
        lx, ly = light; k = math.hypot(lx, ly); lx, ly = lx / k, ly / k
        if kind in ('slab', 'sunk'):
            s = -1 if kind == 'sunk' else 1
            for e in range(1, edge + 1):
                g = (edge + 1 - e) / edge
                hi = m & ~shift(m, 0, e) | (m & ~shift(m, e, 0) if lx < 0 else m & ~shift(m, -e, 0))
                lo = m & ~shift(m, 0, -e) | (m & ~shift(m, -e, 0) if lx < 0 else m & ~shift(m, e, 0))
                both = hi & lo; hi &= ~both; lo &= ~both
                f = np.where(hi & (f == base), base + s * lift * g, f); f = np.where(lo & (f == base), base - s * shade * g, f)
        elif kind == 'round':
            d = depth(m); gy, gx = np.gradient(np.sqrt(np.maximum(d, 0)))
            gx, gy = [(_blur(v)) for v in (gx, gy)]
            f = f + (gx * (-lx) + gy * (-ly)) * (lift + shade) * 1.25
        f = f + np.asarray(tex) * amp
        self.levels(m, R, f)
    def outline(self, m, color, sides='all', inside=False):
        """A line round a mask. sides: all, under (bottom and right only), or open
        (not on the lit top). inside draws on the mask's own rim."""
        o = (rim(m) if inside else grow(m) & ~m)
        if sides == 'under': o &= shift(m, 0, 1) | shift(m, 1, 0) | shift(m, 1, 1)
        if sides == 'open': o &= ~(shift(m, 0, -1) & ~shift(m, 1, 0) & ~shift(m, -1, 0))
        self.flat(o, color); return o
    def shadow(self, m, dx=2, dy=2, color='#0a0812', alpha=110):
        """A hard cast shadow: paint it BEFORE the thing that casts it. On painted
        texels it darkens, on empty ones it leaves one flat half-clear tone."""
        s = shift(m, dx, dy); a = alpha / 255; on = s & (self.px[..., 3] == 255); off = s & (self.px[..., 3] == 0)
        self.px[on, :3] = (self.px[on, :3] * (1 - a) + np.array(rgb(color)) * a).astype(np.uint8)
        self.px[off] = (*rgb(color), alpha)
    def tint(self, m, color, k):
        """Mix a colour in, k 0..1 (number or field, used in 5 steps, never smooth)."""
        k = np.round(np.broadcast_to(np.asarray(k, float), self.shape) * 5) / 5; m = m & (self.px[..., 3] > 0)
        self.px[m, :3] = (self.px[m, :3] * (1 - k[m][:, None]) + np.array(rgb(color)) * k[m][:, None]).astype(np.uint8)
    def erase(self, m): self.px[m] = 0
    def letters(self, rows, key, x=0, y=0, flip=False):
        """Small things are drawn by hand: rows of letters, key = {letter: colour},
        '.' or space is empty."""
        for j, r in enumerate(rows):
            for i, ch in enumerate(r[::-1] if flip else r):
                if ch in '. ' or not (0 <= x + i < self.w and 0 <= y + j < self.h): continue
                self.px[y + j, x + i] = (*rgb(key[ch]), 255)
    def paste(self, other, x, y):
        o = other.px if isinstance(other, Canvas) else np.array(other.convert('RGBA')); h, w = o.shape[:2]
        x0, y0, x1, y1 = max(0, x), max(0, y), min(self.w, x + w), min(self.h, y + h)
        if x1 <= x0 or y1 <= y0: return
        s = o[y0 - y:y1 - y, x0 - x:x1 - x].astype(float); d = self.px[y0:y1, x0:x1].astype(float); a = s[..., 3:] / 255
        A = a + d[..., 3:] / 255 * (1 - a); col = (s[..., :3] * a + d[..., :3] * d[..., 3:] / 255 * (1 - a)) / np.maximum(A, 1e-6)
        self.px[y0:y1, x0:x1] = np.concatenate([col, A * 255], 2).round().astype(np.uint8)
    def clean(self, m=None, rounds=1):
        """Take out lonely texels: one that no neighbour shares becomes the commonest
        neighbour. Run on a texture BEFORE you draw details on it."""
        m = self.all() if m is None else m
        for _ in range(rounds):
            v = self.px.astype(np.int64); code = v[..., 0] << 24 | v[..., 1] << 16 | v[..., 2] << 8 | v[..., 3]; p = np.pad(code, 1, constant_values=-1)
            nb = np.stack([p[1 + dy:1 + dy + self.h, 1 + dx:1 + dx + self.w] for dx, dy in N8]); same = (nb == code).sum(0)
            for y, x in np.argwhere((same == 0) & m & (v[..., 3] == 255)):
                u, k = np.unique(nb[:, y, x][nb[:, y, x] >= 0], return_counts=True); q = int(u[k.argmax()])
                if q & 255 == 255: self.px[y, x] = (q >> 24 & 255, q >> 16 & 255, q >> 8 & 255, 255)
    def mask(self): return self.px[..., 3] > 0
    def image(self, scale=1):
        im = Image.fromarray(self.px); return im.resize((self.w * scale, self.h * scale), 0) if scale > 1 else im
    def crop(self, x, y, w, h): c = Canvas(w, h); c.px = self.px[y:y + h, x:x + w].copy(); return c
    def save(self, path, scale=1): self.image(scale).save(path)

def _blur(a):
    p = np.pad(a, 1, mode='edge'); return sum(p[1 + j:1 + j + a.shape[0], 1 + i:1 + i + a.shape[1]] for i in (-1, 0, 1) for j in (-1, 0, 1)) / 9

def bend(pts, width=1, steps=10):
    """Points and widths of a smooth curve through pts (to hang things along it)."""
    P = [np.array(p, float) for p in pts]; n = len(P); W = list(width) if isinstance(width, (list, tuple)) else [width] * n
    if len(W) != n: W = list(np.interp(np.linspace(0, 1, n), np.linspace(0, 1, len(W)), W))
    Q = [2 * P[0] - P[1]] + P + [2 * P[-1] - P[-2]]; out, ws = [], []
    for i in range(n - 1):
        a, b, c, d = Q[i:i + 4]
        for s in range(steps):
            t = s / steps; out.append(tuple(.5 * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t * t + (3 * b - a - 3 * c + d) * t ** 3))); ws.append(W[i] + (W[i + 1] - W[i]) * t)
    return out + [tuple(P[-1])], ws + [W[-1]]
