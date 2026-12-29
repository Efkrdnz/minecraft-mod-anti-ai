#!/usr/bin/env python3
"""draw_maps.py - write the drawn textures of the layered slash.

    python draw_maps.py [OUT_DIR]        default: ../assets/examplemod/textures/vfx

slash_maps.png    128 x 96, four maps of 128 x 24, one under the other. x runs along the swing (0 tail, 127 head),
                  y runs from the outer edge (0) to the inner edge (23). One map pixel is about one texel in the world.
    row 0 stroke  red = ramp column 1 to 4 (40 per column), 0 = empty
    row 1 edge    red > 0 where the leading edge is hot
    row 2 noise   red = order in which a pixel dies, 1 first, 255 last. Repeats along x
    row 3 wind    red = order in which a streak dies, 0 = empty. Repeats along x
slash_ramps.png   8 x 16, one row per colour, 6 columns: rim, shade, body, light, hot, accent
slash_sparks.png  32 x 128, four frames of 8 x 4 per row, rows as in the ramps
slash_line.png    72 x 640, five frames of 72 x 8 per colour, one under the other

All of it can be opened in a pixel editor and redrawn by hand. That is the best way to give a weapon its own cut.
"""
import math
import random
import sys
from pathlib import Path

from PIL import Image

W, H = 128, 24
RAMPS = [                    # rim shade body light hot accent
    ("iron",   "2a2733 5a5261 a3948f e2d3c6 fffaf0 c9b26a"),
    ("gold",   "4a2408 9c5a10 dd9a1c f8cf45 fff7bd a34a3c"),
    ("claw",   "2b0712 74101c bb1c1f e8331f ff7a4d 3a2030"),
    ("frost",  "1c2d4c 34608c 5ea3c4 a8dbe2 f0fbf5 8d86c9"),
    ("void",   "150f24 3d1f5c 7a3592 c76bb4 f7cfd8 4fb39b"),
    ("venom",  "1d2b1c 3d6128 7a9a2e b9cc4b f0f3a6 7d4b86"),
    ("wind",   "5f5b66 87828a aaa4a7 c6c0bf ddd7d2 8d86c9"),      # the air around a clean cut
    ("soot",   "120d14 211820 35252c 4d343a 6d4a4a 8c2a1b"),      # the air around a claw
]


def rgb(h):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


def between(points, x):
    for (x0, y0), (x1, y1) in zip(points, points[1:]):
        if x0 <= x <= x1:
            return y0 + (y1 - y0) * (x - x0) / max(x1 - x0, 1e-6)
    return points[-1][1]


# How deep the brush reaches, in rows from the outer edge, along the stroke. Drawn by eye: a hair-thin tail, two torn
# spurs where bristles left the surface, a full-width head. The jumps are meant to be there.
DEPTH = [(0, 1), (10, 2), (22, 4), (31, 5), (39, 8), (46, 10), (47, 7), (55, 9), (62, 13), (69, 15), (70, 12),
         (78, 15), (88, 18), (96, 21), (97, 19), (108, 22), (118, 24), (127, 24)]
EDGE = [(0, 0), (34, 0), (35, 1), (52, 2), (66, 4), (67, 3), (80, 6), (93, 9), (94, 7), (106, 10), (116, 12), (127, 9)]
# Bristle marks: long dark lines inside the brush. (row, from, to)
BRISTLES = [(3, 20, 44), (6, 48, 77), (9, 62, 70), (10, 74, 108), (13, 84, 122), (15, 92, 101), (17, 98, 127),
            (19, 109, 119), (21, 106, 127), (12, 118, 127), (8, 100, 112)]


def stroke():
    g = [[0] * W for _ in range(H)]
    for x in range(W):
        d = between(DEPTH, x)
        for y in range(H):
            if y >= d:
                continue
            k = (y + 0.5) / d
            g[y][x] = 3 if k < 0.55 or d < 4 else 2
            if d - y <= 1.0 and d > 5:
                g[y][x] = 1                       # one dark texel on the inside: it lifts the cut off a bright wall
    for y, a, b in BRISTLES:
        for x in range(a, b):
            if x < W and g[y][x] > 1:
                g[y][x] -= 1
    for y, back in enumerate((3, 1, 0, 2, 0, 0, 1, 4, 5, 2, 1, 0, 2, 3, 6, 4, 1, 2, 5, 7, 4, 3, 6, 8)):
        for x in range(W - back, W):
            g[y][x] = 0                           # the front is a torn brush end, not a straight cut
        for x in range(W - back - 3, W - back):
            if g[y][x] > 1:
                g[y][x] -= 1
    return [[v * 40 for v in row] for row in g]


def edge():
    g = [[0] * W for _ in range(H)]
    for x in range(W):
        d = between(EDGE, x)
        for y in range(H):
            if y < d:
                g[y][x] = 255
    for y, a, b in ((3, 76, 92), (5, 96, 103), (6, 107, 120), (8, 112, 118), (1, 60, 66)):
        for x in range(a, b):
            g[y][x] = 0
    return g


def noise(seed=11):
    """Clumps 5 to 13 texels long and 1 or 2 high. The long side runs along the swing, so holes open as scratches."""
    rng = random.Random(seed)
    g = [[-1] * W for _ in range(H)]
    y = 0
    while y < H:
        h = min(rng.choice((1, 1, 2)), H - y)
        x, start = 0, rng.randrange(W)
        while x < W:
            n = min(rng.choice((5, 6, 7, 9, 11, 13)), W - x)
            v = rng.random()
            for i in range(n):
                for j in range(h):
                    # ends of a clump die a little before its middle, so a scratch grows lengthwise
                    k = v + 0.10 * (1 - abs(2 * (i + 0.5) / n - 1)) - 0.05 * j
                    g[y + j][(start + x + i) % W] = k
            x += n
        y += h
    flat = sorted(v for row in g for v in row)
    rank = {}
    for i, v in enumerate(flat):
        rank.setdefault(v, i)
    return [[1 + int(254 * rank[v] / len(flat)) for v in row] for row in g]


def wind(seed=5):
    """Thin streaks, 16 to 44 texels long, 1 texel high, with air between them. Outer ones live longest."""
    rng = random.Random(seed)
    g = [[0] * W for _ in range(H)]
    #        row, share drawn, life (0 to 1)
    rows = [(0, 0.40, 1.00), (2, 0.75, 0.80), (3, 0.40, 0.70), (6, 0.60, 0.62), (8, 0.35, 0.50),
            (13, 0.35, 0.45), (18, 0.40, 0.42)]
    for y, share, life in rows:
        x, start = 0, rng.randrange(W)
        while x < W:
            n = rng.randint(16, 44)
            if rng.random() < share:
                v = max(0.05, min(1.0, life + rng.uniform(-0.16, 0.08)))
                for i in range(min(n, W - x)):
                    end = min(i, n - 1 - i)
                    g[y][(start + x + i) % W] = max(1, int(255 * (v - (0.12 if end < 4 else 0.0))))
            x += n + rng.randint(3, 14)
    return g


def sparks():
    im = Image.new("RGBA", (32, 128))
    # head on the right; letters are ramp columns
    frames = [("........", "..123444", ".....23.", "........"), ("........", "...12344", "........", "........"),
              ("........", "....2343", "........", "........"), ("........", ".....23.", "........", "........")]
    for r, (_, line) in enumerate(RAMPS):
        c = [rgb(h) for h in line.split()]
        for f, rows in enumerate(frames):
            for y, row in enumerate(rows):
                for x, ch in enumerate(row):
                    if ch != ".":
                        im.putpixel((f * 8 + x, r * 4 + y), c[int(ch)])
    return im


def impact():
    """A flat dash that shoots out along the swing. x 16 is the point of contact. Uneven on purpose."""
    im = Image.new("RGBA", (72, 8 * 5 * 16))
    #         from, to, half thickness at the contact, holes (row, from, to)
    frames = [(9, 27, 1.1, ()), (4, 50, 1.7, ((5, 23, 31),)), (6, 71, 1.4, ((5, 20, 27), (3, 44, 50))),
              (17, 71, 0.7, ((4, 35, 40), (3, 30, 54))), (38, 67, 0.4, ((4, 46, 52), (4, 58, 61)))]
    for r, (_, line) in enumerate(RAMPS):
        c = [rgb(h) for h in line.split()]
        for f, (a, b, half, holes) in enumerate(frames):
            peak = a + (b - a) * 0.30
            for x in range(a, b + 1):
                k = (x - a + 1) / (peak - a + 1) if x < peak else (b + 1 - x) / (b + 1 - peak)
                t = half * k ** 0.6
                for y in range(8):
                    d = y + 0.5 - 4.4
                    if -t <= d <= t * 0.8 or (y == 4 and k > 0.04):
                        if any(y == hy and ha <= x < hb for hy, ha, hb in holes):
                            continue
                        core = abs(d) < t * 0.62 or y == 4
                        col = 4 if core and f < 4 else 3 if core else 2
                        if f == 0:
                            col = 4
                        im.putpixel((x, r * 40 + f * 8 + y), c[col])
    return im


def main():
    here = Path(__file__).resolve().parent.parent
    out = Path(sys.argv[1]) if len(sys.argv) > 1 else here / "assets" / "examplemod" / "textures" / "vfx"
    out.mkdir(parents=True, exist_ok=True)
    maps = Image.new("RGBA", (W, H * 4), (0, 0, 0, 255))
    for i, g in enumerate((stroke(), edge(), noise(), wind())):
        for y in range(H):
            for x in range(W):
                v = g[y][x]
                maps.putpixel((x, i * H + y), (v, v, v, 255))
    maps.save(out / "slash_maps.png")
    ramps = Image.new("RGBA", (8, 16), (255, 0, 255, 255))      # magenta: a row nobody defined
    for y, (_, line) in enumerate(RAMPS):
        c = [rgb(h) for h in line.split()]
        for x, v in enumerate(c + [c[4], c[5]]):
            ramps.putpixel((x, y), v)
    ramps.save(out / "slash_ramps.png")
    sparks().save(out / "slash_sparks.png")
    impact().save(out / "slash_line.png")
    print(out, "rows:", ", ".join("%d %s" % (i, n) for i, (n, _) in enumerate(RAMPS)))


if __name__ == "__main__":
    main()
