#!/usr/bin/env python3
"""make_scar.py - writes the two textures of the minimal example.

    python make_scar.py ../assets/examplemod/textures/vfx

scar_mask.png      32x32, data for the shader. R = how many steps a texel lives (0-9, times 25),
                   G = drawn shade (0 edge .. 3 hot core, times 80), A = 255 where drawn.
scar_fallback.png  32x192, six finished frames for the vanilla render type that shader packs keep.

Three claw cuts, set row by row by hand. They differ in length, thickness, gap and lean, so
nothing in the shape mirrors. Needs only the Python standard library.
"""
import os
import struct
import sys
import zlib

SIZE, FRAMES = 32, 6
RAMP = [(74, 16, 22), (176, 38, 24), (240, 120, 34), (255, 226, 138)]  # same as RAMP in scar.fsh

# (first row, [(x of the left edge, width), ...]) one entry per row, top to bottom
CUTS = [
    (6, [(14, 1), (13, 1), (12, 2), (11, 2), (10, 3), (10, 2), (9, 3), (8, 3), (8, 2), (7, 3),
         (6, 2), (6, 2), (5, 1), (4, 1)]),
    (2, [(23, 1), (22, 1), (21, 2), (21, 2), (20, 3), (19, 3), (18, 4), (18, 3), (17, 4), (16, 4),
         (15, 5), (15, 4), (14, 4), (13, 4), (13, 3), (12, 3), (11, 4), (10, 3), (10, 2), (9, 2),
         (8, 2), (8, 1), (7, 1)]),
    (9, [(28, 1), (27, 1), (26, 2), (26, 1), (25, 2), (24, 3), (23, 3), (23, 2), (22, 2), (20, 3),
         (20, 2), (19, 2), (18, 1)]),
]
NICKS = {(20, 6), (17, 11), (12, 19), (9, 13), (24, 14), (22, 18)}    # texels the blade skipped
CHIPS = {(26, 7): 2, (4, 22): 3, (17, 23): 2, (15, 4): 1, (29, 15): 3}  # loose texels beside the cuts


def draw():
    """{(x, y): (life, shade)}"""
    out = {}
    for n, (top, rows) in enumerate(CUTS):
        for i, (x0, w) in enumerate(rows):
            y = top + i
            along = i / (len(rows) - 1)
            # tips die first, but the hot spot sits off-centre and differs per cut
            hot = (0.38, 0.55, 0.44)[n]
            life = 9 - int(abs(along - hot) * (13, 11, 14)[n])
            for k in range(w):
                x = x0 + k
                if (x, y) in NICKS:
                    continue
                edge = min(k, w - 1 - k)
                shade = (1 if w < 3 else 0) if edge == 0 else 2
                if w >= 3 and k == 1 and 0.18 < along < 0.8:
                    shade = 3                       # core runs left of the middle line
                out[x, y] = (max(1, life - (2 if edge == 0 else 0)), shade)
    for (x, y), life in CHIPS.items():
        out[x, y] = (life, 1)
    return out


def png(path, w, h, px):
    raw = b"".join(b"\0" + b"".join(bytes(px.get((x, y), (0, 0, 0, 0))) for x in range(w)) for y in range(h))

    def chunk(tag, data):
        return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", zlib.crc32(tag + data))
    with open(path, "wb") as f:
        f.write(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0))
                + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))


def main():
    folder = sys.argv[1] if len(sys.argv) > 1 else "."
    os.makedirs(folder, exist_ok=True)
    cut = draw()
    png(os.path.join(folder, "scar_mask.png"), SIZE, SIZE,
        {p: (life * 25, shade * 80, 0, 255) for p, (life, shade) in cut.items()})
    strip = {}
    for frame in range(FRAMES):
        step = frame * 2
        for (x, y), (life, shade) in cut.items():
            wobble = (x * 7 + y * 13 + x * y) % 3 - 1
            left = life + wobble - step
            if left >= 0:
                strip[x, y + frame * SIZE] = RAMP[max(0, min(shade, left))] + (255,)
    png(os.path.join(folder, "scar_fallback.png"), SIZE, SIZE * FRAMES, strip)
    print("%d texels drawn" % len(cut))


if __name__ == "__main__":
    main()
