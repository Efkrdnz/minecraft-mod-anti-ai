#!/usr/bin/env python3
"""check.py - counts what an eye forgets. It cannot tell you whether the art is good.

  check.py art A.png [B.png ...]       box shape, symmetry, colours, lonely texels, soft alpha;
                                       with several files: which ones share an outline
  check.py hud ANCHOR DX DY ART.png    does it fit beside hotbar, hearts, food, effects?
                                       ANCHOR like "bottom left", DX DY from that corner
                                       (W H in place of the picture takes the whole box)
  check.py overlay O_360.png ...       is the view, the crosshair and the hotbar free? Looks at
                                       each as the game shows it: 320x240, 480x270, 640x270
  check.py slots SLOTS.json ART.png    {"slots":[[x,y],...]} of the menu class, against the art
"""
import json, os, sys
import numpy as np
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from paint import N8, shift, blobs
def load(p): return np.array(Image.open(p).convert('RGBA'))
def box(m):
    ys, xs = np.where(m); return m[ys.min():ys.max() + 1, xs.min():xs.max() + 1]
def art(paths):
    shapes = {}
    for p in paths:
        a = load(p); m = box(a[..., 3] > 40); h, w = m.shape; fill = m.mean(); n = os.path.basename(p); notes = []
        hull = (np.maximum.accumulate(m, 1) & np.maximum.accumulate(m[:, ::-1], 1)[:, ::-1]); edge = [np.argmax(m, 1), np.argmax(m[:, ::-1], 1)]; straight = np.mean([np.mean(e[m.any(1)] == np.bincount(e[m.any(1)]).argmax()) for e in edge])
        if fill > .94 and straight > .8: notes.append('BOX: its outline is a plain rectangle')
        v = a[..., :3].astype(int).sum(2); ys, xs = np.where(a[..., 3] > 40); v = v[ys.min():ys.max() + 1, xs.min():xs.max() + 1]; sym = np.mean(np.abs(v - v[:, ::-1])[m & m[:, ::-1]] < 24)
        if sym > .9 and w > 24: notes.append(f'MIRROR: {sym:.0%} of it is the same left and right')
        al = np.unique(a[..., 3]); 
        if len(al) > 5: notes.append(f'SOFT: {len(al)} steps of transparency, use 2 or 3')
        op = a[a[..., 3] == 255][:, :3]; cols = len(np.unique(op, axis=0)) if len(op) else 0
        if cols > 130: notes.append(f'COLOURS: {cols}; more than 130 reads as a shrunken painting')
        if cols and cols < 8 and w * h > 900: notes.append(f'FLAT: only {cols} colours')
        parts = [b for b in blobs(a[..., 3] > 40)[1:] if 4 <= b.sum() < .2 * (a[..., 3] > 40).sum()] if h * w < 90000 else []
        if parts: notes.append('LOOSE: %d piece(s) hang on nothing, at %s. Sparks may, nails may not' % (len(parts), ', '.join(f'{np.where(b)[1].min()},{np.where(b)[0].min()}' for b in parts[:5])))
        code = a.astype(np.int64) @ np.array([1 << 24, 1 << 16, 1 << 8, 1]); same = sum((shift(code, *d, fill=-1) == code) for d in N8); lone = ((same == 0) & (a[..., 3] == 255)).sum() / max(1, (a[..., 3] == 255).sum())
        if lone > .07: notes.append(f'NOISE: {lone:.0%} lonely texels; use clean(), bigger blobs, or less amp')
        print(f'{n}: {w}x{h}, {cols} colours, fills {fill:.0%} of its box, mirror {sym:.0%}'); [print('   ' + t) for t in notes]
        g = np.where(a[..., 3:] > 40, a[..., :3], 128).astype(np.uint8)[ys.min():ys.max() + 1, xs.min():xs.max() + 1]
        shapes[n] = (np.array(Image.fromarray((m * 255).astype(np.uint8)).resize((48, 48), 0)) > 127, np.array(Image.fromarray(g).convert('L').resize((16, 16), Image.BOX)).astype(float))
    k = list(shapes)
    for i in range(len(k)):
        for j in range(i): 
            (a, p), (b, q) = shapes[k[i]], shapes[k[j]]; iou = (a & b).sum() / (a | b).sum(); r = np.corrcoef(p.ravel(), q.ravel())[0, 1]
            if iou > .8 and r > .55: print(f'TWINS: {k[j]} and {k[i]}: same outline ({iou:.0%}) and light and dark in the same places ({r:.0%})')
VANILLA = lambda w, h: {'hotbar': (w // 2 - 91, h - 22, 182, 22), 'off hand slot (on the other side for left-handed players)': (w // 2 - 91 - 29, h - 23, 29, 24), 'attack meter (if set to hotbar)': (w // 2 + 91 + 6, h - 20, 18, 18), 'XP bar': (w // 2 - 91, h - 29, 182, 5), 'level number': (w // 2 - 10, h - 35, 20, 9), 'hearts and armour': (w // 2 - 91, h - 49, 81, 20), 'food and air': (w // 2 + 10, h - 49, 81, 20), 'item name': (w // 2 - 60, h - 59, 120, 9), 'crosshair': (w // 2 - 12, h // 2 - 12, 24, 24), 'effect icons': (w - 76, 1, 75, 52), 'boss bars (one)': (w // 2 - 91, 3, 182, 14)}
SOFT = lambda w, h: {'chat while it is open': (0, h - 100, min(320, w), 60), 'the held item (lower right, lower left for left-handed players)': (int(w * .66), int(h * .58), w, h)}
def hud(where, dx, dy, W, H=None):
    if H is None: m = load(W)[..., 3] > 40; H, W = m.shape
    else: m = np.ones((H, W), bool)
    for w, h in ((320, 240), (427, 240), (480, 270), (640, 360)):
        x = dx if 'left' in where else w - W - dx if 'right' in where else (w - W) // 2 + dx; y = dy if 'top' in where else h - H - dy if 'bottom' in where else (h - H) // 2 + dy
        def over(r):
            a, b, c, d = r; q = m[max(0, b - y):max(0, b + d - y), max(0, a - x):max(0, a + c - x)]; return q.any()
        bad = [n for n, r in VANILLA(w, h).items() if over(r)]; soft = [n for n, r in SOFT(w, h).items() if over(r)]
        if x < 0 or x + W > w or (y < 0 and 'top' not in where) or (y + H > h and 'bottom' not in where): bad.insert(0, 'runs off the screen')
        print(f'{w}x{h}: at {x},{y} ' + ('ok' if not bad else 'covers ' + ', '.join(bad)) + (f'   (also under: {", ".join(soft)})' if soft else ''))
    print('320x240 is every 4:3 window at the largest scale. Give the art a second, smaller place there, or hide the least needed part.')
def overlay(p):
    b = load(p); b = b[-270:]; W = b.shape[1]; w, h = {360: (320, 240), 480: (480, 270), 640: (640, 270)}.get(W, (W, 270)); l, t = w // 2, h // 2
    a = np.concatenate([np.concatenate([b[:t, :l], b[:t, W - (w - l):]], 1), np.concatenate([b[270 - (h - t):, :l], b[270 - (h - t):, W - (w - l):]], 1)], 0)
    al = a[..., 3] / 255; yy, xx = np.mgrid[0:h, 0:w]; c = np.hypot((xx - w / 2) / (w / 2), (yy - h / 2) / (h / 2)); print(f'{os.path.basename(p)} as shown on {w}x{h}')
    T = [('middle of the view (half the width and height)', c < .5, .02, .08), ('all of the view', c < 9, .30, .40), ('crosshair', (abs(xx - w / 2) < 20) & (abs(yy - h / 2) < 20), 0, 0), ('hotbar, hearts, food', (abs(xx - w / 2) < 96) & (yy > h - 50), .03, .03), ('effect icons, top right', (xx > w - 76) & (yy < 28), .6, 1)]
    for n, m, mx, mo in T: v = al[m].mean(); print(f'{"  ok   " if v <= mx else " SHORT " if v <= mo else " FULL  "}{n}: {v:.0%} covered' + ('' if v <= mx else f' (at most {mx:.0%}, or {mo:.0%} for a moment under three seconds)'))
    e = [al[:, :w // 2].mean(), al[:, w // 2:].mean(), al[:h // 2].mean(), al[h // 2:].mean()]; print('  left %.0f%%, right %.0f%%, top %.0f%%, bottom %.0f%%' % tuple(100 * v for v in e) + (': even all round. A plain vignette is that too: what makes this one different?' if max(e) < 1.25 * min(e) else ''))
def slots(j, p):
    S = json.load(open(j))['slots']; a = load(p); al = a[..., 3]; bad = 0
    for i, (x, y) in enumerate(S):
        q = al[y:y + 16, x:x + 16]; 
        if q.shape != (16, 16) or (q < 255).any(): print(f'slot {i} at {x},{y}: not wholly on the art'); bad += 1; continue
        L = (a[y:y + 16, x:x + 16, :3] @ np.array([.3, .59, .11])); 
        if L.std() > 26: print(f'slot {i} at {x},{y}: ground too busy for an item (spread {L.std():.0f})'); bad += 1
        for k in range(i): 
            if abs(S[k][0] - x) < 18 and abs(S[k][1] - y) < 18: print(f'slots {k} and {i} overlap'); bad += 1
    print(f'{len(S)} slots, {bad} problems'); print('art %dx%d%s' % (a.shape[1], a.shape[0], '' if a.shape[0] <= 236 and a.shape[1] <= 316 else ': larger than 316x236, it will not fit a 320x240 screen'))
if __name__ == '__main__':
    v = sys.argv[1:]
    if len(v) < 2 or '-h' in v or '--help' in v or (v[0] == 'hud' and len(v) not in (5, 6)) or (v[0] == 'slots' and len(v) < 3): print(__doc__)
    elif v[0] == 'art': art(v[1:])
    elif v[0] == 'hud': hud(v[1], int(v[2]), int(v[3]), *((int(v[4]), int(v[5])) if len(v) > 5 else (v[4],)))
    elif v[0] == 'overlay': [overlay(p) for p in v[1:]]
    elif v[0] == 'slots': slots(v[1], v[2])
    else: print(__doc__); sys.exit(2)
