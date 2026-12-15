#!/usr/bin/env python3
"""texture_lint.py - flag textures that look generated instead of hand-made pixel art.

Checks every PNG under the given paths (usually src/main/resources/assets/<modid>/textures):

  size        not a power of two / unusual size for its folder (item, block, particle)
  colors      too many distinct colors for the size (noise, photo, AI image)
  near-dupes  many colors that are almost the same (gradients, jpeg/AI artifacts)
  gradient    long smooth runs of slowly changing color (fillGradient look)
  soft-alpha  semi-transparent pixels in item/block/particle textures (blurry edges)
  black-edge  outline made mostly of pure #000000 (vanilla outlines are dark colors, not black)
  flat-box    GUI texture that is a flat dark fill with a 1px saturated border (the AI panel)

Usage:
    python texture_lint.py src/main/resources/assets/mymod/textures
    python texture_lint.py path/to/one.png --strict     # exit 1 if any warning

Needs Pillow (pip install pillow). Heuristics only: read each warning, then decide.
"""
import argparse
import os
import sys

try:
    from PIL import Image
except ImportError:
    sys.exit("texture_lint.py needs Pillow: python -m pip install pillow")


def kind_of(path):
    p = path.replace("\\", "/").lower()
    for k in ("item", "block", "particle", "gui", "entity", "mob_effect", "painting"):
        if f"/textures/{k}/" in p or f"/textures/{k}s/" in p:
            return k
    return "other"


def dist(a, b):
    return max(abs(a[0] - b[0]), abs(a[1] - b[1]), abs(a[2] - b[2]))


def is_pow2(n):
    return n > 0 and (n & (n - 1)) == 0


def lint(path):
    warns = []
    try:
        im = Image.open(path).convert("RGBA")
    except Exception as e:  # noqa: BLE001
        return [f"cannot open: {e}"]
    w, h = im.size
    px = im.load()
    kind = kind_of(path)
    has_mcmeta = os.path.exists(path + ".mcmeta")
    frame_h = w if (has_mcmeta and h % w == 0) else h

    # size
    if kind in ("item", "block", "particle"):
        if not (is_pow2(w) and is_pow2(frame_h)):
            warns.append(f"size {w}x{h}: use 16x16 (or 8x8 / 32x32) for {kind} textures")
        elif max(w, frame_h) > 32 and kind != "block":
            warns.append(f"size {w}x{frame_h}: large for a {kind}; vanilla is 16x16 (particles 8x8)")

    opaque = []
    soft = 0
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            if a < 255:
                soft += 1
            opaque.append((r, g, b))
    if not opaque:
        return ["fully transparent"]
    colors = sorted(set(opaque))
    n = len(colors)
    area = w * frame_h

    # colors
    limit = 16 if area <= 256 else 32 if area <= 1024 else 64
    if n > limit:
        warns.append(f"{n} distinct colors (>{limit} for {w}x{frame_h}): looks generated or noisy; use a 4-10 color ramp")

    # near-duplicates
    near = 0
    for i, c in enumerate(colors):
        for d in colors[i + 1:]:
            if dist(c, d) <= 6:
                near += 1
                break
    if n >= 8 and near / n > 0.35:
        warns.append(f"{near}/{n} colors are near-duplicates: smooth shading or artifacts; merge them into clear steps")

    # gradient runs
    def runs(get, length, count):
        hits = 0
        for i in range(count):
            run, last, lastd = 1, None, None
            for j in range(length):
                c = get(i, j)
                if c[3] == 0:
                    run, last, lastd = 1, None, None
                    continue
                if last is not None:
                    d = dist(c, last)
                    if 0 < d <= 12:
                        run += 1
                        if run >= 6:
                            hits += 1
                            run = 1
                    else:
                        run = 1
                last = c
        return hits

    g = runs(lambda i, j: px[j, i], w, h) + runs(lambda i, j: px[i, j], h, w)
    if g >= max(2, (w + h) // 16):
        warns.append(f"{g} smooth gradient runs: looks like fillGradient/airbrush; use 3-5 hard color steps")

    # soft alpha
    if kind in ("item", "particle") and soft > len(opaque) * 0.1:
        warns.append(f"{soft} semi-transparent pixels: blurry edges; item/particle pixels should be fully on or off")
    if kind == "block" and soft > 0 and soft > len(opaque) * 0.5:
        warns.append("mostly semi-transparent block texture: fine for glass/ice, otherwise use solid pixels")

    # black outline
    edge, black = 0, 0
    for y in range(h):
        for x in range(w):
            if px[x, y][3] == 0:
                continue
            nb = [(x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)]
            if any(not (0 <= a < w and 0 <= b < h) or px[a, b][3] == 0 for a, b in nb):
                edge += 1
                if px[x, y][:3] == (0, 0, 0):
                    black += 1
    if kind in ("item", "particle") and edge >= 8 and black / edge > 0.6:
        warns.append("outline is mostly pure black: vanilla outlines use a dark shade of the object's own color")

    # flat AI panel
    if kind == "gui" and w >= 24 and h >= 8:
        inner = [px[x, y] for y in range(2, h - 2) for x in range(2, w - 2) if px[x, y][3] > 0]
        if inner:
            inner_set = set(inner)
            dark = sum(1 for c in inner if max(c[:3]) < 50)
            border = [px[x, 0] for x in range(w)] + [px[0, y] for y in range(h)]
            border = [c for c in border if c[3] > 0]
            sat = [c for c in border if max(c[:3]) - min(c[:3]) > 120]
            if len(inner_set) <= 3 and dark / len(inner) > 0.8 and border and len(sat) / len(border) > 0.7:
                warns.append("flat dark panel with a saturated 1px border: the generic AI panel; use a beveled, shaded frame")
    return warns


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("paths", nargs="+")
    ap.add_argument("--strict", action="store_true")
    a = ap.parse_args()
    files = []
    for p in a.paths:
        if os.path.isdir(p):
            for root, _, names in os.walk(p):
                files += [os.path.join(root, n) for n in names if n.lower().endswith(".png") and not n.endswith("_preview.png")]
        elif p.lower().endswith(".png"):
            files.append(p)
    total = 0
    for f in sorted(files):
        ws = lint(f)
        if ws:
            total += len(ws)
            print(f)
            for w in ws:
                print(f"  - {w}")
    print(f"\n{len(files)} textures checked, {total} warnings")
    sys.exit(1 if a.strict and total else 0)


if __name__ == "__main__":
    main()
