"""export.py - from a drawing function to files that the game code can use.

    from export import *
    single(art, 'tree', out)               one picture
    meter(draw, 24, 'mana', out)           draw(v) -> Canvas, v 0..1: one sheet, n+1 frames
    meter(draw, 24, 'mana', out, idle=6)   draw(v, t): the same, each amount with 6 idle frames
    states(draw, [...], 'node', out)       draw(state) -> Canvas: one frame per state
    overlay(draw, 'beast', out)            draw(w, h, v) -> Canvas: three masters, 360, 480, 640 x 270
    overlay(draw, 'beast', out, poses=5)   the coming as 5 drawn pictures, v = 0.2 .. 1, in place of sliding
    gif(frames, 'x.gif', 50)          a film of it, for the eye only
out is the folder assets/ID/textures/gui, or one below it. Each call prints the line of Java that goes with the file (classes in java/).
"""
import json, os, math
from PIL import Image
from paint import *
SIZES = (360, 480, 640)
def _path(out, name):
    p = os.path.abspath(out).replace(os.sep, '/'); return 'textures/gui' + (p.split('/textures/gui', 1)[1] if '/textures/gui' in p else '') + '/' + name
def single(art, name, out):
    os.makedirs(out, exist_ok=True); art.save(os.path.join(out, name + '.png')); print(f'ArtSheet.of(id("{_path(out, name)}.png"), {art.w}, {art.h})')
def _sheet(frames, name, out):
    w, h = frames[0].w, frames[0].h; cols = max(1, min(len(frames), 1024 // w)); rows = -(-len(frames) // cols); s = Canvas(cols * w, rows * h)
    for i, f in enumerate(frames): s.px[i // cols * h:(i // cols + 1) * h, i % cols * w:(i % cols + 1) * w] = f.px
    os.makedirs(out, exist_ok=True); s.save(os.path.join(out, name + '.png'))
    print(f'new ArtSheet(id("{_path(out, name)}.png"), {w}, {h}, {cols}, {rows}, {len(frames)})'); return s
def meter(draw, n, name, out, idle=1):
    if idle == 1: return _sheet([draw(i / n) for i in range(n + 1)], name, out)
    s = _sheet([draw(i / n, t) for i in range(n + 1) for t in range(idle)], name, out); print(f'   with new ArtMeter(sheet, 60, {idle})'); return s
def states(draw, names, name, out): return _sheet([draw(k) for k in names], name, out)
def overlay(draw, name, out, poses=1):
    os.makedirs(out, exist_ok=True)
    for w in SIZES:
        m = Canvas(w, 270 * poses)
        for p in range(poses): m.px[p * 270:(p + 1) * 270] = draw(w, 270, (p + 1) / poses).px
        m.save(os.path.join(out, f'{name}_{w}.png'))
    print(f'new ArtOverlay(ArtClient::id, "{_path(out, name)}", 7, 10, {"0, 0" if poses > 1 else "40, 60"}, {poses})   // ticks in, ticks out, slide x, slide y, poses')
def as_shown(draw, w, h, v=1):
    """How the game puts a master on a screen of w x h: four quarters, each in its corner."""
    m = next((s for s in SIZES if s >= w), SIZES[-1]); a = draw(m, 270, v); o = Canvas(w, h); l, t = w // 2, h // 2
    for (x, y, W, H, sx, sy) in ((0, 0, l, t, 0, 0), (l, 0, w - l, t, m - (w - l), 0), (0, t, l, h - t, 0, 270 - (h - t)), (l, t, w - l, h - t, m - (w - l), 270 - (h - t))):
        if sx >= 0 and sy >= 0: o.paste(a.crop(sx, sy, W, H), x, y)
    return o
def gif(frames, path, ms=50):
    ims = [f.convert('RGB').quantize(128, dither=0) for f in frames]; ims[0].save(path, save_all=True, append_images=ims[1:], duration=ms, loop=0)
