#!/usr/bin/env python3
"""Draws before_after.png: the usual particle maths above, the quads of this skill below.

    python make_preview.py          needs Pillow

The upper row is drawn here the way a client sees such code: rows, rings and spirals of dust dots. The lower
row is cut from shapes.png, which was drawn with the real shape code in java/common/.
"""
import math
import os
import random

from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
SHEET = Image.open(os.path.join(HERE, "shapes.png")).convert("RGB")
W, H, PAD, TOP = 420, 280, 8, 24
rnd = random.Random(3)


def cell(col, row):
    x, y = 16 + col * 616, 44 + row * 448
    return SHEET.crop((x, y, x + 600, y + 400)).resize((W, H), Image.NEAREST)


def empty():
    """The same field with nothing on it."""
    im = Image.new("RGB", (W, H), (151, 185, 226))
    ground = SHEET.crop((16 + 616 + 4, 940 + 270, 16 + 616 + 200, 940 + 400)).resize((W, H - 181), Image.NEAREST)
    im.paste(ground, (0, 181))
    return im


def dot(d, x, y, colour, s=5):
    v = rnd.randint(-25, 25)
    d.rectangle((x - s // 2, y - s // 2, x + s // 2, y + s // 2), fill=tuple(max(0, min(255, c + v)) for c in colour))


def swing():
    im = empty(); d = ImageDraw.Draw(im)
    for r in (118, 124, 130):
        for a in range(200, 341, 2):
            dot(d, 210 + r * math.cos(math.radians(a)), 190 + r * math.sin(math.radians(a)), (90, 170, 255))
    return im


def laser():
    im = empty(); d = ImageDraw.Draw(im)
    for i in range(130):
        x, y = 20 + i * 2.9, 230 - i * 1.0
        dot(d, x, y, (90, 170, 255))
        for k in (0, math.pi):
            dot(d, x, y + 22 * math.sin(i * .28 + k), (170, 215, 255), 4)
    return im


def slam():
    im = empty(); d = ImageDraw.Draw(im)
    for n, r in enumerate((50, 95, 140)):
        for a in range(0, 360, 4 - n):
            dot(d, 210 + r * math.cos(math.radians(a)), 225 + r * .3 * math.sin(math.radians(a)), (255, 140, 40))
    return im


COLUMNS = [("Sword swing", swing, (0, 1)), ("Beam and bolt", laser, (1, 0)), ("Ground slam", slam, (0, 2))]

if __name__ == "__main__":
    out = Image.new("RGB", (len(COLUMNS) * (W + PAD) + PAD, 2 * (H + TOP) + PAD), (30, 30, 34))
    d, font = ImageDraw.Draw(out), ImageFont.load_default()
    for c, (name, bad, at) in enumerate(COLUMNS):
        x = PAD + c * (W + PAD)
        for r, (label, im) in enumerate((("hundreds of dust particles", bad()), ("a few textured quads", cell(*at)))):
            y = r * (H + TOP)
            d.text((x, y + 7), name + ", " + label, fill=(235, 230, 215), font=font)
            out.paste(im, (x, y + TOP))
    out.quantize(255, dither=0).save(os.path.join(HERE, "before_after.png"), optimize=True)
