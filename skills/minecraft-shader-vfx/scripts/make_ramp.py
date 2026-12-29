#!/usr/bin/env python3
"""Write a palette ramp PNG for px_ramp(): one row per ramp, darkest shade on the left.

  python make_ramp.py ember_ramp.png 3a1420,7d1f1e,c9441c,f08a2a,ffe08a
  python make_ramp.py spells.png 3a1420,7d1f1e,c9441c,f08a2a,ffe08a 16233f,24507a,3f8fb0,8fd0d8,eafaf2

Rows must have the same number of shades. Prints what looks machine-made about each ramp.
Needs only the Python standard library.
"""
import colorsys
import struct
import sys
import zlib


def parse(row):
    out = []
    for h in row.split(","):
        h = h.strip().lstrip("#")
        if len(h) != 6:
            sys.exit("not a 6-digit hex colour: " + h)
        out.append(tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)))
    return out


def luma(c):
    return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]


def check(n, row):
    notes = []
    lum = [luma(c) for c in row]
    steps = [b - a for a, b in zip(lum, lum[1:])]
    if any(s <= 0 for s in steps):
        notes.append("not dark to light")
    elif min(steps) < 12:
        notes.append("two shades are nearly the same (brightness step under 12)")
    hues = [colorsys.rgb_to_hsv(*(v / 255 for v in c)) for c in row]
    colored = [h[0] * 360 for h in hues if h[1] > 0.08]
    if len(colored) > 1:
        turn = abs((colored[-1] - colored[0] + 180) % 360 - 180)
        if turn < 15:
            notes.append("hue turns only %d degrees from dark to light, aim for 10 to 20 per step" % turn)
    if row[0] == (0, 0, 0) or row[-1] == (255, 255, 255):
        notes.append("pure black or pure white at an end")
    if len(row) > 6:
        notes.append("more than 6 shades reads as a gradient")
    print("row %d: %s" % (n, "; ".join(notes) if notes else "ok"))


def png(path, rows):
    w, h = len(rows[0]), len(rows)
    raw = b"".join(b"\0" + b"".join(bytes(c) + b"\xff" for c in r) for r in rows)

    def chunk(tag, data):
        body = tag + data
        return struct.pack(">I", len(data)) + body + struct.pack(">I", zlib.crc32(body))

    with open(path, "wb") as f:
        f.write(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0))
                + chunk(b"IDAT", zlib.compress(raw)) + chunk(b"IEND", b""))


def main():
    if len(sys.argv) < 3:
        sys.exit(__doc__)
    rows = [parse(a) for a in sys.argv[2:]]
    if len({len(r) for r in rows}) != 1:
        sys.exit("every row needs the same number of shades")
    for i, r in enumerate(rows):
        check(i, r)
    png(sys.argv[1], rows)
    print("wrote %s, %dx%d" % (sys.argv[1], len(rows[0]), len(rows)))


if __name__ == "__main__":
    main()
