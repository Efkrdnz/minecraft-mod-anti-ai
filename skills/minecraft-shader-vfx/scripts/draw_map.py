#!/usr/bin/env python3
"""draw_map.py - turn a .strokes file into a map texture for ground_sigil.fsh.

    python draw_map.py sigil_hook.strokes            writes sigil_hook.png and sigil_hook_preview.png

A .strokes file is text. First line: size WIDTH HEIGHT. Then one stroke per line, in the order
a hand would draw them:
    SHADE WIDTH GROUP: x,y x,y x,y ...
SHADE 0..3 (0 darkest), WIDTH 1..3 texels, GROUP any number 1..255 (strokes with the same number
flicker together). x goes right, y goes down. Lines are straight between points, so curves are a
few points placed by hand, which is what keeps them from looking computed. '#' starts a comment.

Output channels: R = drawing order 1..255, G = shade * 85, B = group. Empty texels are 0,0,0,0.
Needs: pip install pillow
"""
import os
import sys
from PIL import Image


def line(a, b):
    (x0, y0), (x1, y1) = a, b
    dx, dy = abs(x1 - x0), -abs(y1 - y0)
    sx, sy = (1 if x0 < x1 else -1), (1 if y0 < y1 else -1)
    err = dx + dy
    while True:
        yield x0, y0
        if (x0, y0) == (x1, y1):
            return
        e2 = 2 * err
        if e2 >= dy:
            err += dy
            x0 += sx
        if e2 <= dx:
            err += dx
            y0 += sy


def main(path):
    size, order, cells = None, [], {}
    for n, raw in enumerate(open(path, encoding="utf-8"), 1):
        text = raw.split("#")[0].strip()
        if not text:
            continue
        if text.startswith("size"):
            size = tuple(int(v) for v in text.split()[1:3])
            continue
        head, _, tail = text.partition(":")
        try:
            shade, width, group = (int(v) for v in head.split())
            pts = [tuple(int(v) for v in p.split(",")) for p in tail.split()]
        except ValueError:
            sys.exit("line %d: want 'SHADE WIDTH GROUP: x,y x,y'" % n)
        steps = [c for a, b in zip(pts, pts[1:]) for c in line(a, b)] or pts
        for x, y in steps:
            order.append(None)
            for ox in range(width):
                for oy in range(width):
                    cells[(x + ox - (width - 1) // 2, y + oy - (width - 1) // 2)] = (len(order), shade, group)
    if not size:
        sys.exit("first line must be: size WIDTH HEIGHT")
    img = Image.new("RGBA", size)
    show = Image.new("RGB", size, (62, 92, 48))
    ramp = [(0x5b, 0x32, 0x22), (0xa4, 0x59, 0x2b), (0xdd, 0x9a, 0x45), (0xfb, 0xe6, 0xa6)]
    for (x, y), (step, shade, group) in cells.items():
        if 0 <= x < size[0] and 0 <= y < size[1]:
            img.putpixel((x, y), (max(1, round(255 * step / len(order))), shade * 85, group, 255))
            show.putpixel((x, y), ramp[shade])
    base = os.path.splitext(path)[0]
    img.save(base + ".png")
    show.resize((size[0] * 6, size[1] * 6), Image.NEAREST).save(base + "_preview.png")
    print(base + ".png", len(cells), "texels")


if __name__ == "__main__":
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    main(sys.argv[1])
