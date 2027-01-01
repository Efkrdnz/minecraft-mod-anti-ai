#!/usr/bin/env python3
"""draw_bar.py - turns a drawn .bar file into the picture of a boss's health bar, textures/boss/bar/NAME.png. Needs Pillow.

    python draw_bar.py MY_MOD/boss_models/anchor.bar MY_MOD/src/main/resources/assets/MODID/textures/boss/bar/anchor.png [--preview FILE]

The name of the picture is what BossSettings.bar takes: bar = "anchor". Start from a copy of art/stone.bar.

A .bar file is written by hand, one letter per texel:
    palette:   letter and colour, "." is empty
    empty: full: lost:   5 rows each, any width. They are laid side by side until the 182 texels are full
    frame:     3 rows (top, middle, bottom), laid side by side in the same way around the bar; they may differ in width
    left: right:         17 rows of 24, the two ends. Do not make them mirror images. The bar lies behind them, in rows 5 to 11. It
                         begins in column 19 of left and stops in column 4 of right: draw over both of its edges
    line: line_done:     9 rows of 5, where a phase begins, before and after
"""
import argparse
from pathlib import Path
from PIL import Image

LONG = 182


def read(path):
    colours, parts, here = {}, {}, None
    for raw in Path(path).read_text(encoding="utf-8").splitlines():
        line = raw.split(" #")[0].rstrip() if here != "palette" else raw.rstrip()
        if not line.strip() or line.startswith("#"):
            continue
        if line.endswith(":") and " " not in line:
            here = line[:-1]
            parts[here] = []
        elif here == "palette":
            letter, colour = line.split()[:2]
            c = colour.lstrip("#")
            colours[letter] = tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) + (255,)
        else:
            parts[here].append(line.strip())
    colours["."] = (0, 0, 0, 0)
    for name, rows in (("empty", 5), ("full", 5), ("lost", 5), ("frame", 3), ("left", 17), ("right", 17), ("line", 9), ("line_done", 9)):
        got = parts.get(name, [])
        if len(got) != rows or name != "frame" and len({len(r) for r in got}) != 1 or name in ("left", "right") and len(got[0]) != 24:
            raise SystemExit(f"{path}: {name} needs {rows} rows of the same width, there are {[len(r) for r in got]}")
    return colours, parts


def draw(colours, parts):
    image = Image.new("RGBA", (192, 64))

    def put(rows, x, y, wide=None):
        for j, row in enumerate(rows):
            for i in range(wide or len(row)):
                image.putpixel((x + i, y + j), colours[row[i % len(row)]])

    put(parts["empty"], 0, 0, LONG)
    put(parts["full"], 0, 5, LONG)
    put(parts["lost"], 0, 10, LONG)
    put(parts["left"], 0, 16)
    put(parts["right"], 24, 16)
    put(parts["line"], 48, 16)
    put(parts["line_done"], 53, 16)
    top, middle, bottom = parts["frame"]
    put([top], 0, 40, LONG + 2)
    put([bottom], 0, 46, LONG + 2)
    for y in range(41, 46):
        put([middle], 0, y, LONG + 2)
    return image


def preview(image, path):
    """As the game puts it together: two thirds full, something just lost, three phases."""
    out = Image.new("RGBA", (232, 26), (111, 142, 92, 255))
    x, y = 25, 10

    def part(px, py, u, v, w, h):
        out.alpha_composite(image.crop((u, v, u + w, v + h)), (px, py))

    now, late = 104, 120
    part(x - 1, y - 1, 0, 40, 184, 7)
    part(x, y, 0, 0, LONG, 5)
    part(x + now, y, now, 10, late - now, 5)
    part(x, y, 0, 5, now, 5)
    part(x + round(0.66 * LONG) - 2, y - 2, 53, 16, 5, 9)
    part(x + round(0.33 * LONG) - 2, y - 2, 48, 16, 5, 9)
    part(x - 19, y - 6, 0, 16, 24, 17)
    part(x + LONG - 5, y - 6, 24, 16, 24, 17)
    out.resize((out.width * 5, out.height * 5), Image.NEAREST).convert("RGB").save(path)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("bar", type=Path)
    ap.add_argument("out", type=Path)
    ap.add_argument("--preview", type=Path)
    a = ap.parse_args()
    image = draw(*read(a.bar))
    a.out.parent.mkdir(parents=True, exist_ok=True)
    image.save(a.out)
    print("wrote", a.out)
    if a.preview:
        preview(image, a.preview)
        print("look at", a.preview)


if __name__ == "__main__":
    main()
