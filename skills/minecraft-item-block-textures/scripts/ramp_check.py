#!/usr/bin/env python3
"""ramp_check.py - check a shading ramp before you draw with it.

Give the colors dark -> light. It reports, per step:
  contrast  big enough to read as a separate shade at 1x (and to pass texture_lint)
  hue       whether darks lean cool (toward blue/purple) and lights lean warm (toward
            yellow), the hand-made "hue shift"; a ramp that only changes brightness
            is the multiply-toward-black AI look
  sat       saturation; darks that go fully gray or lights that go fully white early
            waste a shade

Usage:
    python ramp_check.py "#3b2412 #5c3a1e #8a5a2b #b07c3f #c99a5b"
    python ramp_check.py 2c2f3a 4e5363 8a8f9e c4c8d2 f0f2f5

Prints notes, never fails. Near-gray ramps (stone, iron) get a lighter hue rule:
a slight cool tint in the darks and a slight warm tint in the lights is enough.
"""
import colorsys
import sys


def parse(s):
    s = s.strip().lstrip("#")
    return tuple(int(s[i:i + 2], 16) for i in (0, 2, 4))


def hsl(c):
    h, l, s = colorsys.rgb_to_hls(*(v / 255 for v in c))
    return h * 360, s, l


def toward(h_from, h_to, target):
    """degrees moved toward target (positive) or away (negative)"""
    def d(a, b):
        x = abs(a - b) % 360
        return min(x, 360 - x)
    return d(h_from, target) - d(h_to, target)


def main():
    args = " ".join(sys.argv[1:]).replace(",", " ").split()
    if len(args) < 3:
        sys.exit(__doc__)
    cols = [parse(a) for a in args]
    info = [hsl(c) for c in cols]
    print("  #       hue   sat  light")
    for c, (h, s, l) in zip(cols, info):
        print(f"  #{c[0]:02x}{c[1]:02x}{c[2]:02x}  {h:5.0f}  {s:4.2f}  {l:4.2f}")
    notes = []
    for i in range(len(cols) - 1):
        a, b = cols[i], cols[i + 1]
        step = max(abs(a[k] - b[k]) for k in range(3))
        if step <= 12:
            notes.append(f"step {i}->{i + 1} is only {step}: too close to read at 1x (texture_lint calls this a gradient)")
        if info[i + 1][2] <= info[i][2]:
            notes.append(f"step {i}->{i + 1} does not get lighter: order the ramp dark -> light")
    mid = len(cols) // 2
    gray = all(s < 0.12 for _, s, _ in info)
    dark_move = toward(info[mid][0], info[0][0], 240)
    light_move = toward(info[mid][0], info[-1][0], 55)
    if gray:
        dark_b = cols[0][2] - cols[0][0]
        light_b = cols[-1][2] - cols[-1][0]
        if dark_b <= 0 and light_b >= 0:
            notes.append("gray ramp with no tint: give the darkest a touch of blue and the lightest a touch of yellow")
    else:
        if dark_move < 3:
            notes.append(f"darks do not shift toward blue/purple ({dark_move:+.0f} deg): shadows look multiplied, not painted")
        if light_move < 3:
            notes.append(f"lights do not shift toward yellow ({light_move:+.0f} deg): highlights look like plain white-mixing")
    if info[-1][2] > 0.97 and len(cols) > 3:
        notes.append("lightest is almost white: keep pure-ish white for 1-2 highlight pixels only")
    if len(cols) > 6:
        notes.append(f"{len(cols)} shades: 3-5 per material is the vanilla range")
    print()
    if notes:
        for n in notes:
            print(f"- {n}")
    else:
        print("ok: readable steps, hue shifts the hand-made way")


if __name__ == "__main__":
    main()
