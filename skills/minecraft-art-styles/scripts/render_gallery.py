#!/usr/bin/env python3
"""render_gallery.py - render every style's assets into previews and one contact sheet.

For each folder in ../assets/<style>/ that has the 6 .grid files from ASSET_SPEC.md:
  - writes the frames as PNGs to assets/<style>/png/
  - builds a mock HUD strip: nine-sliced panel, half-full gauge, icon row,
    ability slot with icon, particle frames
and stacks all styles into gallery.png (nearest-neighbor, scaled).

Usage:
    python render_gallery.py                 # all styles, gallery at ../gallery.png, scale 4
    python render_gallery.py --styles arcane tech --scale 3 --out /tmp/g.png
    python render_gallery.py --lint          # also run texture_lint on the rendered PNGs

Needs Pillow.
"""
import argparse
import importlib.util
import os
import subprocess
import sys

from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
SKILL = os.path.dirname(HERE)
ASSETS = os.path.join(SKILL, "assets")
PIXEL_SCRIPTS = os.path.join(os.path.dirname(SKILL), "minecraft-pixel-art", "scripts")

spec = importlib.util.spec_from_file_location("pixelgrid", os.path.join(PIXEL_SCRIPTS, "pixelgrid.py"))
pixelgrid = importlib.util.module_from_spec(spec)
spec.loader.exec_module(pixelgrid)

FILES = {
    "panel": (32, 32, 1),
    "bar": (48, 7, 2),
    "resource_icon": (9, 9, 3),
    "slot": (18, 18, 2),
    "ability_icon": (16, 16, 1),
    "particle": (8, 8, 4),
}
# where each file goes when rendered, so texture_lint judges it by the right rules
KIND_DIR = {"panel": "gui", "bar": "gui", "resource_icon": "gui", "slot": "gui",
            "ability_icon": "item", "particle": "particle"}


def load(style, name):
    path = os.path.join(ASSETS, style, name + ".grid")
    palette, frames, w, h = pixelgrid.parse_grid(path)
    ew, eh, ef = FILES[name]
    if (w, h) != (ew, eh) or len(frames) < ef:
        raise ValueError(f"{style}/{name}.grid is {w}x{h} with {len(frames)} frames, expected {ew}x{eh} with {ef}")
    return [pixelgrid.render(f, palette, w, h) for f in frames]


def nine_slice(src, w, h, b=8):
    sw, sh = src.size
    out = Image.new("RGBA", (w, h))

    def tile(box, dst):
        piece = src.crop(box)
        pw, ph = piece.size
        x0, y0, x1, y1 = dst
        for y in range(y0, y1, ph):
            for x in range(x0, x1, pw):
                out.alpha_composite(piece.crop((0, 0, min(pw, x1 - x), min(ph, y1 - y))), (x, y))

    # corners
    out.alpha_composite(src.crop((0, 0, b, b)), (0, 0))
    out.alpha_composite(src.crop((sw - b, 0, sw, b)), (w - b, 0))
    out.alpha_composite(src.crop((0, sh - b, b, sh)), (0, h - b))
    out.alpha_composite(src.crop((sw - b, sh - b, sw, sh)), (w - b, h - b))
    # edges
    tile((b, 0, sw - b, b), (b, 0, w - b, b))
    tile((b, sh - b, sw - b, sh), (b, h - b, w - b, h))
    tile((0, b, b, sh - b), (0, b, b, h - b))
    tile((sw - b, b, sw, sh - b), (w - b, b, w, h - b))
    # center
    tile((b, b, sw - b, sh - b), (b, b, w - b, h - b))
    return out


def strip(style):
    a = {n: load(style, n) for n in FILES}
    W, H = 300, 48
    img = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    img.alpha_composite(nine_slice(a["panel"][0], 72, 40), (2, 4))
    # gauge at ~60 %
    empty, full = a["bar"][0], a["bar"][1]
    img.alpha_composite(empty, (80, 6))
    fill = 29
    img.alpha_composite(full.crop((0, 0, fill, 7)), (80, 6))
    img.alpha_composite(full, (80, 16))
    # icon row: 6 full, 1 half, 3 empty
    full_i, half_i, empty_i = a["resource_icon"][:3]
    for i in range(10):
        icon = full_i if i < 6 else half_i if i == 6 else empty_i
        img.alpha_composite(icon, (80 + i * 8, 28))
    # slots
    for k, sx in enumerate((172, 194)):
        img.alpha_composite(a["slot"][k], (sx, 6))
        img.alpha_composite(a["ability_icon"][0], (sx + 1, 7))
    # particle frames
    for i, fr in enumerate(a["particle"][:4]):
        img.alpha_composite(fr, (220 + i * 12, 10))
    return a, img


def write_pngs(style, a):
    out = os.path.join(ASSETS, style, "png")
    os.makedirs(out, exist_ok=True)
    paths = []
    for name, frames in a.items():
        d = os.path.join(out, "textures", KIND_DIR[name])
        os.makedirs(d, exist_ok=True)
        for i, fr in enumerate(frames):
            p = os.path.join(d, f"{name}_{i}.png" if len(frames) > 1 else f"{name}.png")
            fr.save(p)
            paths.append(p)
    return out


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--styles", nargs="*")
    ap.add_argument("--scale", type=int, default=4)
    ap.add_argument("--out", default=os.path.join(SKILL, "gallery.png"))
    ap.add_argument("--lint", action="store_true")
    a = ap.parse_args()
    styles = a.styles or sorted(d for d in os.listdir(ASSETS)
                                if os.path.isdir(os.path.join(ASSETS, d))
                                and all(os.path.exists(os.path.join(ASSETS, d, f + ".grid")) for f in FILES))
    rows, errors, pngdirs = [], [], []
    for s in styles:
        try:
            assets, img = strip(s)
            pngdirs.append(write_pngs(s, assets))
            rows.append((s, img))
        except Exception as e:  # noqa: BLE001
            errors.append(f"{s}: {e}")
    if rows:
        sc = a.scale
        label_w = 110
        sheet = Image.new("RGBA", (label_w + 300 * sc, 52 * sc * len(rows)), (54, 54, 58, 255))
        d = ImageDraw.Draw(sheet)
        for i, (s, img) in enumerate(rows):
            y = i * 52 * sc
            if i % 2:
                d.rectangle([0, y, sheet.width, y + 52 * sc - 1], fill=(62, 62, 67, 255))
            d.text((8, y + 8), s, fill=(235, 235, 235, 255))
            sheet.alpha_composite(img.resize((300 * sc, 48 * sc), Image.NEAREST), (label_w, y + 2 * sc))
        sheet.save(a.out)
        print(f"gallery: {a.out} ({len(rows)} styles)")
    for e in errors:
        print("error:", e, file=sys.stderr)
    if a.lint and pngdirs:
        lint = os.path.join(PIXEL_SCRIPTS, "texture_lint.py")
        # texture_lint keys rules off /textures/<kind>/, so lint a mirrored path
        sys.stdout.flush()
        for pd in pngdirs:
            r = subprocess.run([sys.executable, "-I", lint, pd, "--strict"], check=False)
            if r.returncode != 0:
                errors.append(f"lint failed: {pd}")
    sys.exit(1 if errors else 0)


if __name__ == "__main__":
    main()
