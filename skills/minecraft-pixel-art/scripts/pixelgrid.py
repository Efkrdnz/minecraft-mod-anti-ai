#!/usr/bin/env python3
"""pixelgrid.py - turn a hand-written ASCII pixel grid into Minecraft PNG textures.

The point: an AI should *place pixels on purpose* with a small palette, the way a
pixel artist does, instead of generating textures with noise, gradients or math.

Grid file format (.grid):

    # comments start with #
    palette:
      .  transparent
      K  #2a1408          # outline-ish dark
      r  #8c2b12
      o  #d96a1c
      y  #f4c542
      w  #fff3c4
    frame:
    ....KK....
    ...KroK...
    ..KroyoK..
    frame:            # optional extra frames (animation / sprite sheet)
    ....

Rules enforced: every frame has the same size, every symbol is in the palette,
colors are opaque (#rrggbb) or explicit #rrggbbaa.

Usage:
    python pixelgrid.py fireball.grid -o out/fireball            # out/fireball_0.png, _1.png ...
    python pixelgrid.py fireball.grid -o out/fireball --strip     # one vertical strip out/fireball.png
    python pixelgrid.py fireball.grid -o out/fireball --strip --frametime 2   # + .png.mcmeta
    python pixelgrid.py fireball.grid -o out/fireball --preview 16  # also a 16x upscaled preview sheet

Needs Pillow (pip install pillow).
"""
import argparse
import json
import os
import sys

try:
    from PIL import Image
except ImportError:
    sys.exit("pixelgrid.py needs Pillow: python -m pip install pillow")


def parse_color(s):
    s = s.strip().lower()
    if s in ("transparent", "none", "clear"):
        return (0, 0, 0, 0)
    if not s.startswith("#") or len(s) not in (7, 9):
        raise ValueError(f"bad color '{s}', use #rrggbb, #rrggbbaa or transparent")
    v = s[1:]
    r, g, b = int(v[0:2], 16), int(v[2:4], 16), int(v[4:6], 16)
    a = int(v[6:8], 16) if len(v) == 8 else 255
    return (r, g, b, a)


def parse_grid(path):
    palette, frames, mode, cur = {}, [], None, None
    with open(path, encoding="utf-8") as f:
        for lineno, raw in enumerate(f, 1):
            line = raw.rstrip("\n")
            if line.strip().startswith("#") or not line.strip():
                continue
            low = line.strip().lower()
            if low == "palette:":
                mode = "palette"
                continue
            if low.startswith("frame:"):
                mode = "frame"
                cur = []
                frames.append(cur)
                continue
            if mode == "palette":
                parts = line.split()
                if len(parts) < 2 or len(parts[0]) != 1 or parts[0] == "#":
                    raise ValueError(f"{path}:{lineno}: palette line must be '<char> <color>' ('#' cannot be a symbol)")
                palette[parts[0]] = parse_color(parts[1])  # anything after the color is a comment
            elif mode == "frame":
                row = line.strip()
                for ch in row:
                    if ch not in palette:
                        raise ValueError(f"{path}:{lineno}: symbol '{ch}' not in palette")
                cur.append(row)
            else:
                raise ValueError(f"{path}:{lineno}: expected 'palette:' or 'frame:' first")
    if not frames:
        raise ValueError(f"{path}: no frames")
    w, h = len(frames[0][0]), len(frames[0])
    for i, fr in enumerate(frames):
        if len(fr) != h or any(len(r) != w for r in fr):
            raise ValueError(f"{path}: frame {i} is not {w}x{h} (all rows/frames must match)")
    return palette, frames, w, h


def render(frame, palette, w, h):
    img = Image.new("RGBA", (w, h))
    img.putdata([palette[ch] for row in frame for ch in row])
    return img


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("grid")
    ap.add_argument("-o", "--out", required=True, help="output path without .png")
    ap.add_argument("--strip", action="store_true", help="write all frames as one vertical strip")
    ap.add_argument("--frametime", type=int, help="with --strip: write .png.mcmeta animation")
    ap.add_argument("--preview", type=int, default=0, help="also write an upscaled preview sheet")
    a = ap.parse_args()

    palette, frames, w, h = parse_grid(a.grid)
    if w > 64 or h > 64:
        print(f"note: {w}x{h} is large for Minecraft pixel art; items/blocks are 16x16", file=sys.stderr)
    used = {ch for fr in frames for row in fr for ch in row}
    opaque = [c for k, c in palette.items() if k in used and c[3] > 0]
    if len(opaque) > 12:
        print(f"note: {len(opaque)} colors used; vanilla items usually use 4-10", file=sys.stderr)

    os.makedirs(os.path.dirname(os.path.abspath(a.out)), exist_ok=True)
    imgs = [render(fr, palette, w, h) for fr in frames]
    written = []
    if a.strip or len(imgs) == 1:
        sheet = Image.new("RGBA", (w, h * len(imgs)))
        for i, im in enumerate(imgs):
            sheet.paste(im, (0, i * h))
        p = a.out + ".png"
        sheet.save(p)
        written.append(p)
        if a.frametime:
            with open(p + ".mcmeta", "w", encoding="utf-8") as f:
                json.dump({"animation": {"frametime": a.frametime, "interpolate": False}}, f, indent=2)
            written.append(p + ".mcmeta")
    else:
        for i, im in enumerate(imgs):
            p = f"{a.out}_{i}.png"
            im.save(p)
            written.append(p)
    if a.preview > 1:
        s = a.preview
        prev = Image.new("RGBA", ((w + 1) * len(imgs) * s, h * s), (60, 60, 60, 255))
        for i, im in enumerate(imgs):
            prev.alpha_composite(im.resize((w * s, h * s), Image.NEAREST), (i * (w + 1) * s, 0))
        p = a.out + "_preview.png"
        prev.save(p)
        written.append(p)
    for p in written:
        print(p)


if __name__ == "__main__":
    try:
        main()
    except ValueError as e:
        sys.exit(f"error: {e}")
