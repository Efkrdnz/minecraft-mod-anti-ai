#!/usr/bin/env python3
"""draw_patterns.py - the drawn tiles that fill a warning: textures/boss/pattern/NAME.png. Needs Pillow.

    python draw_patterns.py OUT_FOLDER [--preview FILE]                  the four of the kit
    python draw_patterns.py OUT_FOLDER --from waves.txt [--preview FILE]   your own: waves.png

Every stroke is placed by hand: a list of points on a 48 x 48 tile that repeats without a seam. Your own is a text file, one stroke per line, strength and
then points:   3  -2,9 5,11 9,8 15,13     Strength 3 = strong, 2 = thin, 1 = quiet. 12 to 25 strokes, a point past the edge comes in on the other side. Keep the file in
boss_models/, write the picture to assets/MODID/textures/boss/pattern/, and name it in BossSettings.pattern. Grey 0 = filling, 85 = quiet, 170 = line, 255 = the strong part of a line.
"""
import argparse
from pathlib import Path
from PIL import Image

N = 48
GREY = (0, 85, 170, 255)

# (strength, [points]): 3 strong and two texels wide, 2 thin, 1 quiet
CRACKS = [
    (3, [(-2, 9), (5, 11), (9, 8), (15, 13), (17, 19), (24, 21)]), (3, [(24, 21), (29, 17), (33, 18), (39, 11), (46, 9)]),
    (3, [(24, 21), (22, 28), (26, 33), (24, 40), (29, 47)]), (2, [(29, 47), (30, 52)]), (2, [(29, -1), (27, 4), (31, 8), (33, 18)]),
    (2, [(17, 19), (11, 24), (10, 30), (4, 34), (-2, 33)]), (2, [(46, 33), (41, 36), (36, 34), (26, 33)]), (1, [(36, 34), (34, 28), (37, 24)]),
    (2, [(10, 30), (14, 36), (12, 42)]), (1, [(9, 8), (12, 2), (10, -3)]), (1, [(10, 45), (12, 42), (17, 44)]), (1, [(39, 11), (42, 17), (41, 21)]),
    (1, [(5, 11), (4, 17)]), (1, [(41, 36), (43, 42)]), (1, [(15, 13), (20, 10)]),
]
FROST = [
    (3, [(3, 44), (10, 37), (15, 33), (22, 25), (30, 18)]), (2, [(30, 18), (36, 11), (39, 9)]), (2, [(10, 37), (9, 30), (5, 26)]), (2, [(15, 33), (24, 34), (28, 38)]),
    (2, [(22, 25), (20, 17), (22, 12)]), (2, [(30, 18), (38, 20), (43, 18)]), (1, [(9, 30), (13, 27)]), (1, [(24, 34), (26, 30)]), (1, [(20, 17), (15, 15)]),
    (1, [(38, 20), (41, 25)]), (1, [(36, 11), (34, 6)]), (2, [(44, 47), (41, 41), (35, 38)]), (2, [(41, 41), (46, 36), (50, 35)]), (1, [(2, 35), (4, 37)]),
    (3, [(2, 8), (7, 5), (12, 5)]), (2, [(7, 5), (8, -1)]), (2, [(8, 47), (7, 43)]), (1, [(2, 8), (0, 13), (3, 17)]), (1, [(33, 30), (37, 28), (39, 31)]), (1, [(17, 44), (21, 43)]),
    (1, [(28, 4), (24, 2)]), (1, [(45, 5), (47, 1)]),
]
EMBERS = [
    (3, [(6, 7), (8, 9), (8, 12), (11, 13)]), (3, [(29, 5), (32, 6), (33, 9)]), (3, [(19, 24), (18, 27), (21, 29), (24, 28)]), (3, [(39, 27), (41, 30), (40, 33)]),
    (3, [(9, 38), (12, 38), (14, 41)]), (3, [(31, 42), (34, 41)]), (2, [(4, 10), (6, 13), (9, 15), (13, 14)]), (2, [(27, 7), (30, 10), (33, 12)]),
    (2, [(16, 23), (15, 28), (19, 32), (25, 31)]), (2, [(42, 25), (44, 29), (42, 35)]), (2, [(7, 40), (11, 42)]), (2, [(29, 39), (30, 44), (35, 44)]),
    (1, [(18, 4), (20, 5)]), (1, [(43, 14), (45, 13)]), (1, [(2, 23), (3, 25)]), (1, [(32, 21), (33, 21)]), (1, [(23, 46), (24, 45)]), (1, [(46, 44), (47, 45)]),
    (1, [(22, 15), (24, 16)]), (1, [(3, 32), (4, 31)]), (2, [(37, 16), (38, 18)]), (2, [(27, 35), (28, 34)]),
]
RUNES = [
    (3, [(5, 4), (5, 14)]), (2, [(5, 5), (11, 8), (5, 11)]), (3, [(21, 3), (17, 9), (23, 9), (19, 15)]), (2, [(33, 4), (33, 13)]), (2, [(29, 7), (37, 11)]), (1, [(43, 6), (43, 8)]),
    (3, [(8, 21), (14, 21), (11, 27)]), (2, [(11, 27), (11, 31)]), (2, [(25, 20), (25, 30), (30, 27)]), (3, [(38, 19), (43, 24), (38, 29)]), (1, [(18, 24), (19, 27)]), (2, [(40, 24), (35, 24)]),
    (3, [(3, 36), (9, 42), (3, 45)]), (2, [(16, 36), (16, 45), (21, 41)]), (2, [(29, 36), (34, 36), (34, 45)]), (3, [(29, 41), (34, 41)]), (2, [(42, 37), (45, 41), (41, 45)]), (1, [(23, 34), (24, 34)]),
]
PATTERNS = {"cracks": CRACKS, "frost": FROST, "embers": EMBERS, "runes": RUNES}


def line(a, b):
    (x0, y0), (x1, y1) = a, b
    n = max(abs(x1 - x0), abs(y1 - y0), 1)
    return [(round(x0 + (x1 - x0) * i / n), round(y0 + (y1 - y0) * i / n)) for i in range(n + 1)]


def draw(strokes):
    tile = [[0] * N for _ in range(N)]

    def dot(x, y, v):
        tile[y % N][x % N] = max(tile[y % N][x % N], v)

    for strength, points in strokes:
        for a, b in zip(points, points[1:]):
            steep = abs(b[1] - a[1]) > abs(b[0] - a[0])
            for i, (x, y) in enumerate(line(a, b)):
                dot(x, y, strength)
                if strength == 3 and i % 7 != 5:                       # the second texel is missing here and there
                    dot(x + (1 if steep else 0), y + (0 if steep else 1), 2 if i % 3 else 3)
    image = Image.new("L", (N, N))
    image.putdata([GREY[v] for row in tile for v in row])
    return image.convert("RGB")


def read(path):
    out = []
    for n, row in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
        if not row.strip() or row.startswith("#"):
            continue
        try:
            strength, *points = row.split()
            out.append((int(strength), [tuple(int(v) for v in p.split(",")) for p in points]))
            assert int(strength) in (1, 2, 3) and len(points) > 1
        except (ValueError, AssertionError):
            raise SystemExit(f"{path}, line {n}: write a strength 1 to 3 and at least two points, like  3 -2,9 5,11 9,8")
    return out


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("out", type=Path)
    ap.add_argument("--from", dest="own", type=Path)
    ap.add_argument("--preview", type=Path)
    a = ap.parse_args()
    patterns = {a.own.stem: read(a.own)} if a.own else PATTERNS
    a.out.mkdir(parents=True, exist_ok=True)
    sheet = Image.new("RGB", (len(patterns) * 400, 384))
    for i, (name, strokes) in enumerate(patterns.items()):
        image = draw(strokes)
        image.save(a.out / (name + ".png"))
        print("wrote", a.out / (name + ".png"))
        two = Image.new("RGB", (N * 2, N * 2))
        for k in range(4):
            two.paste(image, (k % 2 * N, k // 2 * N))
        sheet.paste(two.resize((384, 384), Image.NEAREST), (i * 400, 0))
    if a.preview:
        sheet.save(a.preview)


if __name__ == "__main__":
    main()
