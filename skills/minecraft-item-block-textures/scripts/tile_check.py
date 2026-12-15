#!/usr/bin/env python3
"""tile_check.py - check that a block texture tiles without seams or obvious repeats.

For each PNG (one 16x16 block face, or an animation strip: first frame is used):

  seam        the wrap-around edges (right->left, bottom->top) change color much more
              than the texture changes inside, so a wall of it shows a grid of lines
  hot-pixel   single pixels that differ strongly from everything around them; tiled
              over a wall they repeat every 16 px and form a dotted pattern
  ring        the outer 1 px is one color the inside barely uses (a "depth" border)
  flat        almost one color: reads as a hole in the world, needs 3-5 shades
  busy        nearly every pixel differs from its neighbours: noise, not texture

It also writes <name>_tiled.png next to --preview-dir: a 3x3 tiling enlarged with
nearest-neighbour, so you can look at the wall, not the single tile.

Usage:
    python tile_check.py assets/mymod/textures/block
    python tile_check.py my_block.png --preview-dir /tmp/tiles --scale 8
    python tile_check.py assets/mymod/textures/block --strict   # exit 1 on warnings

Heuristics only. Blocks with a drawn border (chiseled blocks, lamps, machines) are
meant to show a grid; pass --framed to skip the seam check for those.
Needs Pillow (pip install pillow).
"""
import argparse
import os
import sys

try:
    from PIL import Image
except ImportError:
    sys.exit("tile_check.py needs Pillow: python -m pip install pillow")


def lum(c):
    return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]


def check(path, framed=False):
    im = Image.open(path).convert("RGBA")
    w, h = im.size
    if h > w and h % w == 0:
        im = im.crop((0, 0, w, w))
        h = w
    px = im.load()
    L = [[lum(px[x, y]) for x in range(w)] for y in range(h)]
    warns = []

    inner = []
    for y in range(h):
        for x in range(w - 1):
            inner.append(abs(L[y][x] - L[y][x + 1]))
    for y in range(h - 1):
        for x in range(w):
            inner.append(abs(L[y][x] - L[y + 1][x]))
    avg_inner = sum(inner) / len(inner)

    def row_gap(a, b):
        return sum(abs(L[a][x] - L[b][x]) for x in range(w)) / w

    def col_gap(a, b):
        return sum(abs(L[y][a] - L[y][b]) for y in range(h)) / h

    # compare the wrap edge with the strongest edge *inside* the texture, so drawn
    # structure (mortar lines, planks) that repeats inside is not called a seam
    wrap_y, in_y = row_gap(h - 1, 0), max(row_gap(y, y + 1) for y in range(h - 1))
    wrap_x, in_x = col_gap(w - 1, 0), max(col_gap(x, x + 1) for x in range(w - 1))
    if not framed:
        for name, v, ref in (("left/right", wrap_x, in_x), ("top/bottom", wrap_y, in_y)):
            if v > max(14, ref * 1.25 + 4, avg_inner * 2.2):
                warns.append(f"seam on {name} wrap: edge contrast {v:.0f}, strongest inside edge {ref:.0f}; "
                             "continue shapes across the edge or draw a deliberate border (--framed)")

    # a "hot pixel" is a lone speck: far from the main color, with nothing but the
    # main color around it (an ore cluster's highlight sits next to its own ramp)
    counts = {}
    for y in range(h):
        for x in range(w):
            counts[px[x, y][:3]] = counts.get(px[x, y][:3], 0) + 1
    base = lum(max(counts, key=counts.get))
    hot = 0
    for y in range(h):
        for x in range(w):
            if abs(L[y][x] - base) <= 40:
                continue
            ring = [L[(y + dy) % h][(x + dx) % w] for dx in (-1, 0, 1) for dy in (-1, 0, 1) if dx or dy]
            if all(abs(v - base) <= 20 for v in ring):
                hot += 1
    if hot > 3:
        warns.append(f"{hot} isolated high-contrast pixels: they repeat every {w} px on a wall; "
                     "grow them into 2-4 px clusters or tone them down")

    # a drawn ring around the tile (darker or lighter outer pixels "for depth")
    ring = [px[x, 0][:3] for x in range(w)] + [px[x, h - 1][:3] for x in range(w)] + \
           [px[0, y][:3] for y in range(h)] + [px[w - 1, y][:3] for y in range(h)]
    ring_main = max(set(ring), key=ring.count)
    if not framed and ring.count(ring_main) / len(ring) > 0.9 and \
            sum(1 for y in range(1, h - 1) for x in range(1, w - 1) if px[x, y][:3] == ring_main) < (w - 2) * (h - 2) * 0.3:
        warns.append("the outer 1 px ring is one color that the inside barely uses: a border that draws a grid on "
                     "every wall; remove it, or pass --framed if the block is meant to look framed")

    colors = {px[x, y][:3] for y in range(h) for x in range(w) if px[x, y][3] > 0}
    if len(colors) <= 2 and not framed:
        warns.append(f"only {len(colors)} colors: reads flat; use a 3-5 shade ramp in clusters")

    same = 0
    total = 0
    for y in range(h):
        for x in range(w):
            c = px[x, y][:3]
            for dx, dy in ((1, 0), (0, 1)):
                total += 1
                if px[(x + dx) % w, (y + dy) % h][:3] == c:
                    same += 1
    if total and same / total < 0.25:
        warns.append(f"only {same * 100 // total}% of neighbouring pixels match: looks like noise; "
                     "shade in clumps, keep larger areas of the base color")
    return im, warns


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("paths", nargs="+")
    ap.add_argument("--preview-dir", help="write <name>_tiled.png 3x3 previews here")
    ap.add_argument("--scale", type=int, default=6)
    ap.add_argument("--framed", action="store_true", help="texture has a drawn border on purpose")
    ap.add_argument("--strict", action="store_true")
    a = ap.parse_args()
    files = []
    for p in a.paths:
        if os.path.isdir(p):
            for root, _, names in os.walk(p):
                files += [os.path.join(root, n) for n in names
                          if n.lower().endswith(".png") and not n.endswith(("_preview.png", "_tiled.png"))]
        elif p.lower().endswith(".png"):
            files.append(p)
    total = 0
    for f in sorted(files):
        im, ws = check(f, a.framed)
        if a.preview_dir:
            os.makedirs(a.preview_dir, exist_ok=True)
            w = im.size[0]
            sheet = Image.new("RGBA", (w * 3, w * 3))
            for i in range(3):
                for j in range(3):
                    sheet.paste(im, (i * w, j * w))
            out = os.path.join(a.preview_dir, os.path.splitext(os.path.basename(f))[0] + "_tiled.png")
            sheet.resize((w * 3 * a.scale, w * 3 * a.scale), Image.NEAREST).save(out)
        if ws:
            total += len(ws)
            print(f)
            for w in ws:
                print(f"  - {w}")
    print(f"\n{len(files)} block textures checked, {total} warnings")
    sys.exit(1 if a.strict and total else 0)


if __name__ == "__main__":
    main()
