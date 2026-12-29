#!/usr/bin/env python3
"""mask_from_letters.py - turn a letter grid into an order mask for block_veins.

    python mask_from_letters.py vein_mask.grid vein_mask.png

a = lights up first .. z = last, '.' = no channel. Red holds the order, alpha the shape.
Needs Pillow.
"""
import sys
from PIL import Image

rows = [l.rstrip("\n") for l in open(sys.argv[1], encoding="utf-8") if l.strip() and not l.startswith("#")]
w = len(rows[0])
if any(len(r) != w for r in rows):
    sys.exit("rows have different lengths: %s" % [len(r) for r in rows])
last = max(ord(c) for r in rows for c in r if c != ".") - 97
img = Image.new("RGBA", (w, len(rows)), (0, 0, 0, 0))
for y, r in enumerate(rows):
    for x, c in enumerate(r):
        if c != ".":
            v = round((ord(c) - 97) * 255 / max(last, 1))
            img.putpixel((x, y), (v, v, v, 255))
img.save(sys.argv[2])
print("%s: %dx%d, %d steps" % (sys.argv[2], w, len(rows), last + 1))
