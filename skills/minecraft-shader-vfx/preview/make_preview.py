#!/usr/bin/env python3
"""Draws before_after.png and before_after.gif: the usual AI shader above, the shader of this skill below.

    python make_preview.py          needs numpy, Pillow, moderngl

The upper row is drawn here with the maths such shaders use: distance fields, sine, smooth glow, equal
spokes, screen resolution. The lower row is rendered from the real programs in assets/.
"""
import os
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
sys.dont_write_bytecode = True
sys.path.insert(0, os.path.join(HERE, "..", "scripts"))
import mcglsl as mc  # noqa: E402

CORE = os.path.join(HERE, "..", "assets", "examplemod", "shaders", "core")
W, H, PAD = 224, 224, 8


def ground():
    r = np.random.default_rng(4)
    shades = np.array([(96, 140, 62), (106, 151, 69), (116, 161, 77), (124, 169, 84)])
    return Image.fromarray(np.kron(shades[r.integers(0, 4, (H // 8 + 1, W // 8 + 1))], np.ones((8, 8, 1))).astype("u1")[:H, :W])


GROUND = ground()
Y, X = np.mgrid[0:H, 0:W]
PX, PY = (X - W / 2 + .5) / (W / 2), (Y - H / 2 + .5) / (H / 2)
R, A = np.hypot(PX, PY), np.arctan2(PY, PX)


def glow(value, colour):
    """Additive, smooth, white in the middle."""
    v = np.clip(value, 0, None)[..., None]
    light = np.asarray(colour) * v + 255 * np.clip(v - .75, 0, 1)
    return Image.fromarray(np.clip(np.asarray(GROUND, float) + light, 0, 255).astype("u1"))


def bad_impact(t):
    p = min(1, t / 8)
    return glow((np.exp(-R * (3 + 4 * p)) * 2.4 + np.abs(np.cos(A * 4)) ** 14 * np.exp(-R * 2.6) * 2
                 + np.exp(-((R - p * .8) * 14) ** 2)) * (1 - p * .75), (255, 130, 30))


def bad_beam(t):
    w = .16 + .03 * np.sin(t * .8)
    return glow(np.exp(-(PY / w) ** 2) * 1.5 + np.exp(-(PY / .45) ** 2) * .5 * (1 + .25 * np.sin(PX * 9 - t)), (60, 220, 255))


def bad_portal(t):
    e = np.hypot(PX / .55, PY / .92)
    return glow(np.exp(-((e - .95) * 9) ** 2) * 1.6 + (e < 1) * (.55 + .45 * np.sin(A * 3 + e * 12 - t * .5)), (170, 60, 255))


def bad_seal(t):
    a = A + t * .06
    line = lambda d, w=.012: np.exp(-(d / w) ** 2)
    v = line(R - .9) + line(R - .78) + line(R - .4)
    for k in range(6):
        c, s = np.cos(a + k * np.pi / 3), np.sin(a + k * np.pi / 3)
        v = v + line(R * c - .39) * (np.abs(R * s) < .68) + np.exp(-(np.hypot(R * c - .59, R * s) / .05) ** 2)
    return glow(v + np.exp(-(R - .84) ** 2 * 60) * .35, (255, 190, 50))


class Good:
    def __init__(self, name, frame):
        self.e = mc.Effect(mc.Program(os.path.join(CORE, name + ".json")))
        self.frame = frame

    def __call__(self, t):
        im = GROUND.copy()
        t = self.frame(t)
        if t is None or t >= self.e.ticks:
            return im
        a = Image.fromarray(self.e.flat(t, 1), "RGBA")
        k = max(1, min(W // a.width, H // a.height))
        a = a.resize((a.width * k, a.height * k), Image.NEAREST)
        im.paste(a, ((W - a.width) // 2, (H - a.height) // 2), a.getchannel("A").point(lambda v: 255 if v else 0))
        return im


COLUMNS = [
    ("Impact", bad_impact, Good("impact_burst", lambda t: t % 12)),
    ("Beam", bad_beam, Good("beam", lambda t: t % 24)),
    ("Rift", bad_portal, Good("void_rift", lambda t: min(29, t % 48))),
    ("Seal on the ground", bad_seal, Good("ground_sigil", lambda t: min(24, t % 48))),
]


def frame(t):
    top = 24
    im = Image.new("RGB", (len(COLUMNS) * (W + PAD) + PAD, 2 * (H + top) + PAD), (30, 30, 34))
    d, font = ImageDraw.Draw(im), ImageFont.load_default()
    for c, (name, bad, good) in enumerate(COLUMNS):
        x = PAD + c * (W + PAD)
        for r, (label, draw) in enumerate((("the usual AI shader", bad), ("this skill", good))):
            y = r * (H + top)
            d.text((x, y + 7), name + ", " + label, fill=(235, 230, 215), font=font)
            im.paste(draw(t[c] if isinstance(t, tuple) else t), (x, y + top))
    return im


if __name__ == "__main__":
    frame((1, 6, 24, 24)).save(os.path.join(HERE, "before_after.png"), optimize=True)
    frames = [frame(t) for t in range(0, 48, 2)]
    pal = frames[8].quantize(96, dither=0)
    fr = [f.quantize(palette=pal, dither=0) for f in frames]
    fr[0].save(os.path.join(HERE, "before_after.gif"), save_all=True, append_images=fr[1:], duration=150, loop=0, optimize=True)
