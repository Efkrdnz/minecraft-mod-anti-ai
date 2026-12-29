#!/usr/bin/env python3
"""bake_entity_sheets.py - finished frames of the effects in this folder, for vanilla render types.

A custom core shader draws nothing in the world while an Iris or Oculus shader pack is on, so every
effect needs these. The maths is the same as in the GLSL (same hash, noise, order and colours), so
both versions break up in the same way.

    python bake_entity_sheets.py entity textures/entity/bog_walker.png           mask + frost, burn, shadow stages
    python bake_entity_sheets.py entity bog_walker.png --only frost --palette 0 --seed 12
    python bake_entity_sheets.py item textures/item/ember_blade.png --palette 0  glint strip + charge strip
    python bake_entity_sheets.py block textures/block/altar_veins.png            strip of filling, then pulses
    python bake_entity_sheets.py generic                                         dissolve_64.png for any mob

Files land beside the input: NAME_dissolve.png, NAME_frost_1.png .. _4.png, NAME_burn_glow_1.png,
NAME_glint.png, NAME_charge.png, NAME_strip.png. Needs numpy and Pillow.
"""
import argparse
import os
import numpy as np
from PIL import Image

U = np.uint32
STAGES = 4            # keep in step with FxBaked.STAGES
GLINT_FRAMES = 22     # frame 0 is the plain item
CHARGE_FRAMES = 17    # 0 .. 16 sixteenths
FILL_FRAMES, PULSE_FRAMES = 6, 20

np.seterr(over="ignore")


# ------------------------------------------------ the functions of drawn_shape.glsl, on arrays
def mix_bits(h):
    h = np.asarray(h).astype(U)
    h = (h ^ (h >> U(16))) * U(0x85EBCA6B)
    h = (h ^ (h >> U(13))) * U(0xC2B2AE35)
    return h ^ (h >> U(16))


def as_u(n):
    return np.asarray(n).astype(np.int64).astype(U)


def rand1(n, seed):
    return (mix_bits(as_u(n) * U(0x9E3779B1) + mix_bits(U(seed))) >> U(8)) / 16777216.0


def rand2(x, y, seed):
    h = mix_bits(as_u(y) * U(0x9E3779B1) + mix_bits(U(seed)))
    return (mix_bits(as_u(x) * U(0x9E3779B1) + h) >> U(8)) / 16777216.0


def noise(x, y, cell, seed):
    gx, gy = x / cell, y / cell
    ix, iy = np.floor(gx), np.floor(gy)
    fx, fy = gx - ix, gy - iy
    fx, fy = fx * fx * (3 - 2 * fx), fy * fy * (3 - 2 * fy)
    a = rand2(ix, iy, seed) * (1 - fx) + rand2(ix + 1, iy, seed) * fx
    b = rand2(ix, iy + 1, seed) * (1 - fx) + rand2(ix + 1, iy + 1, seed) * fx
    return a * (1 - fy) + b * fy


def smooth(lo, hi, v):
    t = np.clip((v - lo) / (hi - lo), 0, 1)
    return t * t * (3 - 2 * t)


def order(x, y, cell, seed):
    return smooth(.13, .87, noise(x, y, cell, seed + 61) * .75 + noise(x, y, cell * .5, seed + 67) * .25)


def alive(o, progress):
    return o * .998 + .001 > progress


# ------------------------------------------------ entity_fx.glsl
def seed_of(byte):
    return int(byte) * 131 + 7


def luma(rgb):
    return rgb @ np.array([.30, .59, .11])


def tone(rgb, lo, hi):
    v = np.clip((luma(rgb) - lo) / max(hi - lo, .05), 0, 1)
    return (v >= .20).astype(int) + (v >= .48) + (v >= .78)


FROST = np.array([(.29, .43, .62), (.49, .66, .81), (.70, .84, .91), (.91, .97, .97)])
CHAR = np.array([(.07, .05, .05), (.15, .11, .10), (.25, .19, .16), (.38, .31, .26)])
EMBER = [np.array([(.45, .11, .06), (.78, .27, .07), (.96, .55, .15), (1, .87, .49)]),
         np.array([(.05, .27, .32), (.10, .51, .55), (.34, .82, .80), (.80, .98, .94)])]
DARK = [np.array([(.05, .05, .09), (.09, .10, .17), (.15, .18, .28), (.29, .35, .47)]),
        np.array([(.09, .03, .05), (.19, .05, .08), (.33, .08, .11), (.55, .16, .15)]),
        np.array([(.04, .07, .05), (.08, .14, .10), (.14, .25, .16), (.31, .43, .22)])]
HEAT = [np.array([(.40, .09, .07), (.76, .24, .08), (.97, .57, .16), (1, .92, .58)]),
        np.array([(.13, .20, .38), (.25, .45, .71), (.56, .80, .93), (.95, 1, .96)]),
        np.array([(.13, .25, .10), (.32, .51, .13), (.65, .79, .24), (.95, .98, .63)])]
SHINE = [((.89, .66, .28), (1, .95, .74)), ((.45, .70, .85), (.90, .98, 1)), ((.52, .68, .30), (.89, .97, .66))]
VEIN = [np.array([(.25, .10, .07), (.58, .25, .13), (.93, .52, .22), (1, .87, .58)]),
        np.array([(.06, .20, .24), (.09, .42, .47), (.25, .75, .76), (.76, .97, .93)]),
        np.array([(.02, .13, .18), (.02, .32, .38), (.09, .62, .60), (.64, .92, .80)])]


def load(path):
    a = np.asarray(Image.open(path).convert("RGBA")) / 255.0
    y, x = np.mgrid[0:a.shape[0], 0:a.shape[1]] + 0.5
    return a[..., :3], a[..., 3] >= .1, x, y


def save(path, rgb, keep):
    out = np.zeros(keep.shape + (4,))
    out[..., :3] = np.where(keep[..., None], rgb, 0)
    out[..., 3] = keep
    Image.fromarray((out * 255 + .5).astype("u1"), "RGBA").save(path)
    print(path)


def dissolve_mask(x, y, bright, seed):
    o = order(x, y, 5.0, seed)
    k = .35 * smooth(.35, .9, bright)
    o = o * (1 - k) + k
    return np.clip(o + (rand2(np.floor(x), np.floor(y), seed + 5) - .5) * .09, 0, 1)


def save_mask(path, o, keep):
    # The dragon shader keeps a texel while mask alpha >= progress. Alpha 0 = never drawn.
    a = np.where(keep, 1 + np.round(o * 254), 0).astype("u1")
    rgb = np.full(a.shape + (3,), (184, 61, 23), "u1")
    Image.fromarray(np.dstack([rgb, a]), "RGBA").save(path)
    print(path)


def bake_entity(path, args):
    rgb, solid, x, y = load(path)
    s, stem = seed_of(args.seed), os.path.splitext(path)[0]
    want = lambda n: args.only in (None, n)
    t = tone(rgb, .08, .62)
    if want("dissolve"):
        save_mask(stem + "_dissolve.png", dissolve_mask(x, y, luma(rgb), s), solid)
    for k in range(1, STAGES + 1):
        p = k / STAGES
        if want("frost"):
            o = order(x, y, 5.0, s)
            i = t.copy()
            i[alive(o, p - .07)] = 3
            i[np.abs(noise(x, y, 6.0, s + 211) - .52) < .022] += 1
            save("%s_frost_%d.png" % (stem, k), FROST[np.minimum(i, 3)], solid & ~alive(o, p))
        if want("burn"):
            o = order(x, y, 5.0, s)
            keep = solid & ~alive(o, p)
            front = alive(o, p - .06)
            beat = rand2(np.floor(x / 3) * 61 + np.floor(y / 3) * 17, np.full_like(x, k), s + 101)
            old = ~front & (beat > .80) & (rand2(np.floor(x), np.floor(y), s + 301) > .55)
            i = np.where(front, np.where(alive(o, p - .03), 3, 1), np.where(beat > .92, 2, 0))
            save("%s_burn_%d.png" % (stem, k), CHAR[t], keep)
            save("%s_burn_glow_%d.png" % (stem, k), EMBER[args.palette % 2][i], keep & (front | old))
        if want("shadow"):
            wisp = noise(x * 1.8, y, 6.0, s + 401)
            o = np.clip(order(x, y, 6.0, s) + (wisp - .5) * .18, 0, 1)
            i = np.minimum(t, 2) + (wisp > .66)
            if p < .99:
                i[alive(o, p - .05)] = 0
            save("%s_shadow_%d.png" % (stem, k), DARK[args.palette % 3][i], solid & ~alive(o, p))


def bake_item(path, args):
    rgb, solid, x, y = load(path)
    h, w = solid.shape
    if h != w:
        raise SystemExit("%s: item sprites must be square, one frame" % path)
    s, stem, n = (args.seed % 64) * 131 + 7, os.path.splitext(path)[0], float(w)
    cx, cy = np.floor(x), np.floor(y)
    warm, hot = (np.array(c) for c in SHINE[args.palette % 3])
    rows = []
    for f in range(GLINT_FRAMES):
        head = (f * 2.0 - 2.0) * n / 16
        late = np.floor(rand2((cx + cy) // 2, np.zeros_like(cx), s) * 3) - 1
        d = head - np.floor(cx * .75 + n - 1 - cy) - late
        wide = 2 + np.floor(rand1(0, s + 3) * 2)
        lit, core = luma(rgb) > .16, (d >= 0) & (d < wide)
        tail = ((d >= wide) & (d < wide + 2)) | ((d >= wide + 4) & (d < wide + 5))
        c = np.where((lit & core)[..., None], rgb * .3 + hot * .7, np.where((lit & tail)[..., None], rgb * .5 + warm * .5, rgb))
        rows.append(rgb if f == 0 else c)
    save(stem + "_glint.png", np.vstack(rows), np.vstack([solid] * GLINT_FRAMES))
    rows = []
    for f in range(CHARGE_FRAMES):
        q = f / (CHARGE_FRAMES - 1)
        o = (cx + n - 1 - cy) / (2 * n - 2) * .90 + (noise(cx + .5, cy + .5, 3.0, s) - .5) * .22 + .05
        gap = q - o
        i = tone(rgb, .05, .75)
        if q < 1:
            i = np.where(gap < .07, np.minimum(i + 1, 3), i)
        else:
            i = np.where(rand2(cx, cy, s) > .90, 3, i)
        rows.append(np.where(((gap > 0) & (q > 0))[..., None], HEAT[args.palette % 3][i], rgb))
    save(stem + "_charge.png", np.vstack(rows), np.vstack([solid] * CHARGE_FRAMES))


def bake_block(path, args):
    rgb, _, x, y = load(path)
    keep = np.asarray(Image.open(path).convert("RGBA"))[..., 3] >= 128
    s, o = seed_of(args.seed), rgb[..., 0]
    old = np.where(rand2(np.floor(x), np.floor(y), s) > .70, 0, 1)
    colors, shapes = [], []
    for f in range(FILL_FRAMES + PULSE_FRAMES):
        fill = min(1.0, (f + 1) / FILL_FRAMES)
        gap = fill - o * .98
        head = max(0, f - FILL_FRAMES) / PULSE_FRAMES
        a, b = np.mod(head - o * .7, 1), np.mod(head - o * .7 - .37, 1)
        i = np.where(a < .10, 3, np.where((a < .20) | (b < .05), 2, old))
        if fill < 1:
            i = np.where(gap < .08, 3, i)
        colors.append(VEIN[args.palette % 3][i]); shapes.append(keep & (gap >= 0))
    save(os.path.splitext(path)[0] + "_strip.png", np.vstack(colors), np.vstack(shapes))


def main():
    ap = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    ap.add_argument("kind", choices=("entity", "item", "block", "generic"))
    ap.add_argument("files", nargs="*")
    ap.add_argument("--only", choices=("dissolve", "frost", "burn", "shadow"))
    ap.add_argument("--palette", type=int, default=0)
    ap.add_argument("--seed", type=int, default=12)
    a = ap.parse_args()
    if a.kind == "generic":
        y, x = np.mgrid[0:64, 0:64] + 0.5
        save_mask(a.files[0] if a.files else "dissolve_64.png", dissolve_mask(x, y, np.zeros_like(x), seed_of(a.seed)), np.ones((64, 64), bool))
        return
    if not a.files:
        ap.error("name at least one png")
    for f in a.files:
        {"entity": bake_entity, "item": bake_item, "block": bake_block}[a.kind](f, a)


if __name__ == "__main__":
    main()
