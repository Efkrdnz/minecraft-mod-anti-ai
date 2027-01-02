"""lettering.py - small text for previews, and display letters that belong to one mod.

plain(canvas, x, y, text, colour)      a 5x7 stand-in for the game's own font. In the mod
                                       the real font is drawn by the game: never ship this.
Pen(...)                               a writing tool. The same skeleton letters come out as
                                       brush, chisel, needle, bone or plank, by how the pen
                                       is cut, how the hand moves and what it writes on.
word(text, pen, size) -> mask          lay out a word as a mask, then give it any material.
font_sheet(pen, size, path_prefix)     the alphabet as a real bitmap font for the game.
"""
import json, math, os, sys
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from paint import Canvas, rgb, rough, smooth, shift, grow, bend

_ROWS = [
("ABCDEFGHIJKLM", """
.###. ####. .#### ####. ##### ##### .#### #...# ### ....# #...# #.... #...#
#...# #...# #.... #...# #.... #.... #.... #...# .#. ....# #..#. #.... ##.##
##### ####. #.... #...# ###.. ###.. #..## ##### .#. ....# ###.. #.... #.#.#
#...# #...# #.... #...# #.... #.... #...# #...# .#. ....# #..#. #.... #...#
#...# #...# #.... #...# #.... #.... #...# #...# .#. #...# #...# #.... #...#
#...# #...# #.... #...# #.... #.... #...# #...# .#. #...# #...# #.... #...#
#...# ####. .#### ####. ##### #.... .###. #...# ### .###. #...# ##### #...#"""),
("NOPQRSTUVWXYZ", """
#...# .###. ####. .###. ####. .#### ##### #...# #...# #...# #...# #...# #####
##..# #...# #...# #...# #...# #.... ..#.. #...# #...# #...# .#.#. .#.#. ....#
#.#.# #...# ####. #...# ####. .###. ..#.. #...# #...# #...# ..#.. ..#.. ...#.
#..## #...# #.... #...# #...# ....# ..#.. #...# #...# #...# .#.#. ..#.. ..#..
#...# #...# #.... #...# #...# ....# ..#.. #...# .#.#. #.#.# #...# ..#.. .#...
#...# #...# #.... #..#. #...# #...# ..#.. #...# .#.#. ##.## #...# ..#.. #....
#...# .###. #.... .##.# #...# .###. ..#.. .###. ..#.. #...# #...# ..#.. #####"""),
("abcdefghijklm", """
..... #.... ..... ....# ..... ..## ..... #.... # ....# #... # .....
..... #.... ..... ....# ..... .#.. ..... #.... . ..... #... # .....
.###. #.##. .###. .##.# .###. #### .#### #.##. # ....# #..# # ##.#.
....# ##..# #...# #..## #...# .#.. #...# ##..# # ....# #.#. # #.#.#
.#### #...# #.... #...# ##### .#.. #...# #...# # ....# ##.. # #.#.#
#...# #...# #...# #...# #.... .#.. .#### #...# # #...# #.#. # #...#
.#### ####. .###. .#### .#### .#.. ....# #...# # #...# #..# # #...#
..... ..... ..... ..... ..... .... ####. ..... . .###. .... . ....."""),
("nopqrstuvwxyz", """
..... ..... ..... ..... ..... ..... .#. ..... ..... ..... ..... ..... .....
..... ..... ..... ..... ..... ..... .#. ..... ..... ..... ..... ..... .....
####. .###. #.##. .##.# #.##. .#### ### #...# #...# #...# #...# #...# #####
#...# #...# ##..# #..## ##..# #.... .#. #...# #...# #...# .#.#. #...# ...#.
#...# #...# #...# #...# #.... .###. .#. #...# #...# #.#.# ..#.. #...# ..#..
#...# #...# ####. .#### #.... ....# .#. #...# .#.#. #.#.# .#.#. .#### .#...
#...# .###. #.... ....# #.... ####. ..# .#### ..#.. .#### #...# ....# #####
..... ..... #.... ....# ..... ..... ... ..... ..... ..... ..... ####. ....."""),
("0123456789", """
.###. ..#.. .###. .###. ...## ##### ..##. ##### .###. .###.
#...# .##.. #...# #...# ..#.# #.... .#... #...# #...# #...#
#..## ..#.. ....# ....# .#..# ####. #.... ....# #...# #...#
#.#.# ..#.. ..##. ..##. #...# ....# ####. ...#. .###. .####
##..# ..#.. .#... ....# ##### ....# #...# ..#.. #...# ....#
#...# ..#.. #...# #...# ....# #...# #...# ..#.. #...# ...#.
.###. ##### ##### .###. ....# .###. .###. ..#.. .###. .##.."""),
(".,:!?'-+/()%x", """
. . . # .###. # ..... ..... ....# ..# #.. #...# .....
. . . # #...# # ..... ..#.. ...#. .#. .#. #..#. .....
. . # # ....# . ..... ..#.. ...#. #.. ..# ...#. #...#
. . . # ...#. . ##### ##### ..#.. #.. ..# ..#.. .#.#.
. . . # ..#.. . ..... ..#.. .#... #.. ..# .#... ..#..
. # # . ..... . ..... ..#.. .#... .#. .#. .#..# .#.#.
# # . # ..#.. . ..... ..... #.... ..# #.. #...# #...#"""),
]
GLYPH = {}
for names, rows in _ROWS:
    cols = [r.split(' ') for r in rows.strip('\n').split('\n')]
    for i, n in enumerate(names):
        if n == 'x' and '%' in names: continue
        GLYPH[n] = [c[i] for c in cols]
GLYPH[' '] = ['...']

def width(text): return sum(len(GLYPH.get(ch, GLYPH['?'])[0]) + 1 for ch in text) - 1
def plain(c, x, y, text, color='#ffffff', shadow=None, centre=False):
    """shadow='auto' gives the game's quarter-bright shadow (HUD text). Labels on a panel: none."""
    if centre: x = int(x - width(text) / 2)
    if shadow == 'auto': shadow = '#%02x%02x%02x' % tuple(v // 4 for v in rgb(color))
    for dx, dy, col in ([(1, 1, shadow)] if shadow else []) + [(0, 0, color)]:
        px = x + dx
        for ch in text:
            g = GLYPH.get(ch, GLYPH['?']); c.letters(g, {'#': col}, px, y + dy); px += len(g[0]) + 1

# ---- skeletons on a 4 wide x 6 high field; a stroke is a list of points, '~' bends it
S = {
'A': ["0,6 2,0 4,6", "1,4 3,4"], 'B': ["0,0 0,6", "~0,0 3,.4 3.2,2 2.4,2.8 0,3", "~0,3 3.4,3.3 3.8,4.8 3,6 0,6"],
'C': ["~3.8,1 2.2,0 .3,1.4 .2,4.4 2,6 3.8,5"], 'D': ["0,0 0,6", "~0,0 2.8,.4 4,3 2.8,5.6 0,6"],
'E': ["3.6,0 0,0 0,6 3.8,6", "0,3 2.8,3"], 'F': ["3.8,0 0,0 0,6", "0,3 2.8,3"], 'G': ["~3.8,1 2.2,0 .3,1.4 .2,4.4 2,6 3.8,5", "3.8,5 3.8,3.3 2.2,3.3"],
'H': ["0,0 0,6", "4,0 4,6", "0,3 4,3"], 'I': ["1,0 1,6"], 'J': ["3,0 3,4.6", "~3,4.6 2,6 .8,5.8 0,4.6"], 'K': ["0,0 0,6", "3.8,0 0,3.4", "1.2,2.6 4,6"],
'L': ["0,0 0,6 3.6,6"], 'M': ["0,6 .4,0 2.4,4 4.4,0 4.8,6"], 'N': ["0,6 0,0 4,6 4,0"], 'O': ["~2,0 .2,1.2 0,3 .2,4.8 2,6 3.8,4.8 4,3 3.8,1.2 2,0"],
'P': ["0,6 0,0", "~0,0 3,.2 3.8,1.7 3,3.2 0,3.5"], 'Q': ["~2,0 .2,1.2 0,3 .2,4.8 2,6 3.8,4.8 4,3 3.8,1.2 2,0", "2.4,4.4 4.2,6.6"],
'R': ["0,6 0,0", "~0,0 3,.2 3.7,1.6 3,3 0,3.3", "1.6,3.2 4,6"], 'S': ["~3.7,.9 2.2,0 .4,.8 .5,2.3 2,3 3.6,3.8 3.7,5.2 2,6 .1,5.1"],
'T': ["0,0 4,0", "2,0 2,6"], 'U': ["0,0 0,4", "~0,4 .5,5.6 2,6 3.5,5.6 4,4", "4,4 4,0"], 'V': ["0,0 2,6 4,0"], 'W': ["0,0 1.1,6 2.5,2 3.9,6 5,0"],
'X': ["0,0 4,6", "4,0 0,6"], 'Y': ["0,0 2,3 4,0", "2,3 2,6"], 'Z': ["0,0 4,0 0,6 4,6"],
'0': ["~2,0 .2,1.2 0,3 .2,4.8 2,6 3.8,4.8 4,3 3.8,1.2 2,0"], '1': [".4,1.3 2,0 2,6"], '2': ["~.2,1.4 1.6,0 3.6,.8 3.4,2.6 0,6", "0,6 4,6"],
'3': ["~.2,.8 2,0 3.6,1 3,2.6 1.6,2.9", "~1.6,2.9 3.6,3.4 3.8,5 2,6 0,5.2"], '4': ["3,6 3,0 0,4 4,4"], '5': ["3.6,0 .5,0 .3,2.6", "~.3,2.6 2.6,2.2 3.9,4 2.6,6 0,5.3"],
'6': ["~3.4,.2 1.2,1.4 0,4 1,5.8 3,5.8 3.9,4.2 2.6,2.8 .4,3.8"], '7': ["0,0 4,0 1.4,6"], '8': ["~2,0 .4,1 1,2.5 3,3.3 3.8,4.8 2,6 .2,4.8 1,3.3 3,2.5 3.6,1 2,0"], '9': ["~.6,5.8 2.8,4.6 4,2 3,.2 1,.2 .1,1.8 1.4,3.2 3.6,2.2"],
'!': ["1,0 1,3.9", "1,5.6 1,6"], '?': ["~.1,1.2 1.6,0 3.4,1 2.6,2.8 1.7,4.1", "1.7,5.6 1.7,6"], '.': ["1,5.6 1,6"], '-': [".3,3.2 2.8,3.2"], "'": ["1,0 .8,1.4"], ' ': []}
ADV = {k: max([float(p.split(',')[0]) for s in v for p in s.lstrip('~').split(' ')] or [2]) for k, v in S.items()}

class Pen:
    """thick, thin: stroke width along and across the nib, in texels. angle: how the nib is held.
    swell: >0 fat in the middle of a stroke, <0 fat at the ends (bone, serif).
    taper: how much the stroke runs out at its end (brush). lean: slant. squat: wider letters.
    drift: letters hop and turn by hand. ragged: torn edge. cut: gap sawn through at this height 0..1."""
    def __init__(self, thick=2, thin=1, angle=40, swell=0, taper=0, lean=0, squat=1, drift=0, ragged=0, cut=None, gap=1.4, seed=1):
        self.__dict__.update(locals()); del self.__dict__['self']

def glyph(ch, pen, size, seed=0):
    """One letter as a mask. size: height in texels."""
    k = size / 6; pad = 5 + int(pen.thick); w = int(ADV[ch] * k * pen.squat + abs(pen.lean) * size) + 2 * pad; c = Canvas(w, size + 2 * pad); m = c.none()
    r = np.random.default_rng(pen.seed * 1000 + ord(ch) + seed * 31)
    for s in S[ch]:
        pts = [tuple(map(float, p.split(','))) for p in s.lstrip('~').split(' ')]
        P = bend(pts, 1, 8)[0] if s[0] == '~' else [(a[0] + (b[0] - a[0]) * i / 8, a[1] + (b[1] - a[1]) * i / 8) for a, b in zip(pts, pts[1:]) for i in range(8)] + [pts[-1]]
        P = [(pad + x * k * pen.squat + (6 - y) * k * pen.lean + r.normal() * pen.drift * .18, pad + y * k) for x, y in P]; n = len(P); W = []
        for i, p in enumerate(P):
            a, b = P[max(0, i - 1)], P[min(n - 1, i + 1)]; d = math.atan2(b[1] - a[1], b[0] - a[0]); t = i / max(1, n - 1)
            v = pen.thin + (pen.thick - pen.thin) * abs(math.sin(d + math.radians(pen.angle)))
            v *= 1 + pen.swell * (math.sin(math.pi * t) - .5) * 1.2; v *= 1 - pen.taper * t ** 2; W.append(max(1.0, v))
        m |= c.line(P, W)
    if pen.ragged: m = rough(m, pen.ragged, 3, pen.seed + ord(ch))
    if pen.cut is not None: y = int(pad + size * pen.cut); m &= ~c.rect(0, y, w, 1)
    return m, pad

def word(text, pen, size):
    """Mask of a word (upper case letters and digits), tight, with 2 texels round it."""
    parts = []; x = 2.0; r = np.random.default_rng(pen.seed)
    for i, ch in enumerate(text.upper()):
        if ch == ' ': x += size * .45; continue
        m, pad = glyph(ch, pen, size, i); dy = int(round(r.normal() * pen.drift * .6)); cols = np.where(m.any(0))[0]
        parts.append((m, int(round(x)) - cols[0], dy)); x += cols[-1] - cols[0] + 1 + pen.gap
    W = int(x) + 3; H = max(p[0].shape[0] for p in parts) + 8; o = np.zeros((H, W), bool)
    for m, px, dy in parts:
        ys, xs = np.where(m); ys = ys + dy + 4; xs = xs + px; k = (xs >= 0) & (xs < W) & (ys >= 0) & (ys < H); o[ys[k], xs[k]] = True
    rr = np.where(o.any(1))[0]; return np.pad(o[rr[0]:rr[-1] + 1], ((2, 2), (0, 0)))

def put(c, m, x, y):
    """A small mask placed on canvas c, as a mask of the canvas's size."""
    o = c.none(); ys, xs = np.where(m); ys = ys + y; xs = xs + x; k = (ys >= 0) & (ys < c.h) & (xs >= 0) & (xs < c.w); o[ys[k], xs[k]] = True; return o

def font_sheet(pen, size, out_png, out_json, texture_id, colour='#ffffff'):
    """Writes a 16 column bitmap font the game can load (assets/<id>/font/<name>.json)."""
    chars = [c for c in S if c != ' ']; G = {c: glyph(c, pen, size)[0] for c in chars}; h = size + 4
    def crop(m): xs = np.where(m.any(0))[0]; return m[:, xs[0]:xs[-1] + 1]
    G = {c: crop(m) for c, m in G.items()}; pad = 5 + int(pen.thick); cw = max(m.shape[1] for m in G.values()) + 1
    rows = [chars[i:i + 16] for i in range(0, len(chars), 16)]; im = Canvas(cw * 16, h * len(rows))
    for j, row in enumerate(rows):
        for i, ch in enumerate(row): im.flat(put(im, G[ch][pad - 2:pad - 2 + h], i * cw, j * h), colour)
    im.save(out_png); lines = [''.join(r).ljust(16, '\0') for r in rows]
    both = [l + '' for l in lines]; low = [''.join(ch.lower() if ch.isalpha() else '\0' for ch in l) for l in lines]
    prov = lambda ls: {"type": "bitmap", "file": texture_id, "height": h, "ascent": size + 2, "chars": ls}
    json.dump({"providers": [{"type": "space", "advances": {" ": max(3, size // 2)}}, prov(both), prov(low)]}, open(out_json, 'w'), indent=1)
