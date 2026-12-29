#!/usr/bin/env python3
"""irregularity.py - is an effect too regular, or irregular to the point of static?

    python irregularity.py path/to/shaders            draws each program with 4 seeds and measures it
    python irregularity.py a_0.png a_1.png --grid 16 16      frames of one sprite, in order
    python irregularity.py ../assets --table                 one line per effect

Adds to style_lint.py (which knows mirror, half turn, quarter turn and ring) these checks:
    turns      likeness to itself after 1/2 .. 1/12 of a turn. Needs no axis along the pixels.
    mirror     likeness to its mirror image over any of 24 axes, not only the two of the quad
    spokes     repeats at equal angle steps: 3 to 12 equal spikes, runes or gaps
    specks     share of drawn texels in islands of 1 or 2 texels: irregularity gone wrong
    static     share of drawn texels that match none of their 8 neighbours
    lockstep   share of the 8 directions that vanish on the same tick
    casts      likeness between two seeds. High = the seed does nothing visible

Likeness is a soft Jaccard index, sum(min) / sum(max), with one texel of tolerance.
Python 3.8+, numpy, Pillow. For shaders it needs mcglsl.py beside it.
Exit code: 0 clean, 1 something failed, 2 wrong usage. Import measure(clips) to use it elsewhere.
"""
import argparse
import os
import sys

import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
#           check: (warn above, fail above, what to change)
LIMITS = {
    "turns": (0.80, 0.90, "give it one heavy side, unequal gaps or a hero part"),
    "mirror": (0.86, 0.90, "make the two halves differ in length and thickness"),
    "spokes": (0.18, 0.30, "asy_sector with jitter 0.8, one hero spike"),
    "specks": (0.08, 0.16, "noise cell of 3 texels or more, fewer layers"),
    "static": (0.15, 0.35, "noise cell of 3 texels or more, fewer colours"),
    "lockstep": (0.80, 0.95, "directed erosion or a start delay per part"),
    "casts": (0.80, 0.92, "feed the seed into the shape, not only into a flicker"),
}


def tone(tex):
    """RGBA texels -> one number per texel: 0 empty, 0.5 to 1 drawn (dark to light)."""
    lum = (tex[..., :3].astype("f4") @ np.array([0.3, 0.55, 0.15], "f4")) / 255.0
    return (0.5 + 0.5 * lum) * (tex[..., 3].astype("f4") / 255.0)


def soften(a):
    """Small blur, so a line that lands one texel beside itself still counts as the same line."""
    p = np.pad(a, 1)
    p = p[:-2] + 2 * p[1:-1] + p[2:]
    return (p[:, :-2] + 2 * p[:, 1:-1] + p[:, 2:]) / 16.0


def likeness(a, b):
    top = float(np.maximum(a, b).sum())
    return float(np.minimum(a, b).sum()) / top if top > 1e-6 else 0.0


def centred(a, focus):
    """Copy on a square canvas with `focus` (y, x) in the exact middle, to the nearest half texel."""
    h, w = a.shape
    n = 2 * max(h, w) + 1
    out = np.zeros((n, n), "f4")
    y, x = int(round(n // 2 - focus[0])), int(round(n // 2 - focus[1]))
    y, x = max(0, min(n - h, y)), max(0, min(n - w, x))
    out[y:y + h, x:x + w] = a
    return out


def remap(a, m):
    """Nearest-texel copy of the square picture a through the 2x2 matrix m about its middle."""
    n = a.shape[0]
    c = (n - 1) / 2.0
    y, x = np.mgrid[:n, :n] - c
    sx = np.rint(m[0][0] * x + m[0][1] * y + c).astype(int)
    sy = np.rint(m[1][0] * x + m[1][1] * y + c).astype(int)
    ok = (sx >= 0) & (sx < n) & (sy >= 0) & (sy < n)
    out = np.zeros_like(a)
    out[ok] = a[sy[ok], sx[ok]]
    return out


def turned(a, turns):
    s, c = np.sin(2 * np.pi * turns), np.cos(2 * np.pi * turns)
    return remap(a, ((c, -s), (s, c)))


def mirrored(a, turns):
    s, c = np.sin(4 * np.pi * turns), np.cos(4 * np.pi * turns)
    return remap(a, ((c, s), (s, -c)))


def shape_checks(tex):
    """turns, mirror and spokes of one frame, around the quad centre and around its own centre."""
    a = tone(tex)
    if (a > 0.03).sum() < 24:
        return {}
    yy, xx = np.mgrid[:a.shape[0], :a.shape[1]]
    own = ((a * yy).sum() / a.sum(), (a * xx).sum() / a.sum())
    mid = ((a.shape[0] - 1) / 2.0, (a.shape[1] - 1) / 2.0)
    best = {"turns": 0.0, "mirror": 0.0, "spokes": 0.0}
    for focus in (mid, own):
        sq = centred(a, focus)
        base = soften(turned(sq, 0.0))
        same = {}
        for k in range(2, 13):
            same[k] = likeness(base, soften(turned(sq, 1.0 / k)))
            if k > 2:       # a spoke pattern fits after a full step and not after half a step
                half = likeness(base, soften(turned(sq, 0.5 / k)))
                best["spokes"] = max(best["spokes"], same[k] - half)
        # 1/9 of a turn and less overlaps with itself in any solid shape, so it is left out here
        best["turns"] = max([best["turns"]] + [same[k] for k in range(2, 9)])
        for i in range(24):
            best["mirror"] = max(best["mirror"], likeness(base, soften(mirrored(sq, i / 48.0))))
    return best


def islands(seen):
    """Size of the 8-connected island each drawn texel belongs to."""
    h, w = seen.shape
    size, done = np.zeros((h, w), int), ~seen
    for y in range(h):
        for x in range(w):
            if done[y, x]:
                continue
            todo, found = [(y, x)], []
            done[y, x] = True
            while todo:
                cy, cx = todo.pop()
                found.append((cy, cx))
                for ny in range(max(0, cy - 1), min(h, cy + 2)):
                    for nx in range(max(0, cx - 1), min(w, cx + 2)):
                        if not done[ny, nx]:
                            done[ny, nx] = True
                            todo.append((ny, nx))
            for p in found:
                size[p] = len(found)
    return size


def noise_checks(tex):
    seen = tex[..., 3] > 5
    n = int(seen.sum())
    if n < 24:
        return {}
    same = np.zeros(seen.shape, int)
    pad = np.pad(tex.astype(int), ((1, 1), (1, 1), (0, 0)), constant_values=-99)
    for dy in (-1, 0, 1):
        for dx in (-1, 0, 1):
            if dy or dx:
                near = pad[1 + dy:pad.shape[0] - 1 + dy, 1 + dx:pad.shape[1] - 1 + dx]
                same += np.abs(near - tex.astype(int)).max(axis=2) <= 6
    return {"specks": float((islands(seen)[seen] <= 2).sum()) / n,
            "static": float((same[seen] == 0).sum()) / n}


def lockstep(frames):
    """Share of the 8 directions whose last ink falls on the most common tick."""
    last = [-1] * 8
    for i, tex in enumerate(frames):
        seen = tex[..., 3] > 5
        h, w = seen.shape
        y, x = np.mgrid[:h, :w]
        part = np.floor((np.arctan2(y - (h - 1) / 2.0, x - (w - 1) / 2.0) / (2 * np.pi) % 1.0) * 8).astype(int) % 8
        for k in range(8):
            if (seen & (part == k)).any():
                last[k] = i
    used = [v for v in last if v >= 0]
    if len(used) < 5:       # a thrown cone or a stroke has a direction already
        return None
    if used.count(len(frames) - 1) == len(used):       # loops, or is cut off at the end: cannot tell
        return None
    return max(used.count(v) for v in used) / float(len(used))


def measure(clips):
    """clips: one list of frames per seed; a frame is a (H, W, 4) array with one entry per TEXEL.
    Returns {check: value}. Shape values are the median over the frames that hold enough ink."""
    got = {}
    for frames in clips:
        for tex in frames:
            for part in (shape_checks(tex), noise_checks(tex)):
                for k, v in part.items():
                    got.setdefault(k, []).append(v)
        v = lockstep(frames)
        if v is not None:
            got.setdefault("lockstep", []).append(v)
    out = {k: float(np.median(v)) for k, v in got.items()}
    if len(clips) > 1:
        pairs = []
        for i in range(len(clips[0])):
            now = [soften(tone(c[i])) for c in clips if i < len(c) and (c[i][..., 3] > 5).sum() >= 24]
            pairs += [likeness(now[a], now[b]) for a in range(len(now)) for b in range(a)]
        if pairs:
            out["casts"] = float(np.median(pairs))
    return out


def judge(values):
    """{check: (0 ok / 1 warn / 2 fail, value, advice)}"""
    return {k: (2 if v > LIMITS[k][1] else 1 if v > LIMITS[k][0] else 0, v, LIMITS[k][2]) for k, v in values.items()}


def texels_of(a, gw, gh):
    h, w = a.shape[:2]
    return a[(np.arange(gh) * 2 + 1) * h // (2 * gh)][:, (np.arange(gw) * 2 + 1) * w // (2 * gw)]


def shader_clips(path, seeds, mc):
    prog = mc.Program(path)
    clips, uses_seed = [], False
    first = None
    for s in seeds:
        e = mc.Effect(prog, {"seed": s})
        uses_seed = uses_seed or "seed" in str(e.s.get("uniforms", {}))
        step = max(1, e.ticks // 16)
        clips.append([texels_of(e.flat(t), *e.grid) for t in range(0, max(1, e.ticks), step)])
        if not uses_seed:
            break
    return clips, uses_seed


def main():
    ap = argparse.ArgumentParser(description="Measure regularity and static in an effect.")
    ap.add_argument("paths", nargs="+")
    ap.add_argument("--grid", nargs=2, type=int, metavar=("W", "H"), help="texels per picture, default: its own size")
    ap.add_argument("--seeds", nargs="+", type=int, default=[7, 1931, 40503, 77777])
    ap.add_argument("--table", action="store_true")
    a = ap.parse_args()
    jobs = []
    pics = [p for p in a.paths if p.lower().endswith(".png")]
    rest = [p for p in a.paths if p not in pics]
    if pics:
        from PIL import Image
        frames = [np.array(Image.open(p).convert("RGBA")) for p in pics]
        jobs.append((os.path.basename(pics[0]), [[texels_of(f, *(a.grid or f.shape[1::-1])) for f in frames]], None))
    if rest:
        for d in (HERE, os.path.join(HERE, "..", "..", "tools")):
            if os.path.isfile(os.path.join(d, "mcglsl.py")):
                sys.path.insert(0, d)
                break
        try:
            import mcglsl as mc
        except ImportError:
            print("mcglsl.py not found: put this file beside it, or measure PNG frames instead")
            return 2
        for p in mc.collect(rest)[0]:
            try:
                jobs.append((os.path.splitext(os.path.basename(p))[0],) + shader_clips(p, a.seeds, mc))
            except mc.ShaderError as e:
                print("skipped %s: %s" % (os.path.basename(p), str(e).strip().splitlines()[-1]))
    if not jobs:
        print("nothing to measure")
        return 2
    worst = 0
    if a.table:
        print("%-24s" % "" + "".join("%10s" % k for k in LIMITS))
    for name, clips, seeded in jobs:
        res = judge(measure(clips))
        level = max([r[0] for r in res.values()] + [0])
        if a.table:
            print("%-24s" % name[:24] + "".join(
                "%10s" % ("%.2f%s" % (res[k][1], (" ", "?", "!")[res[k][0]]) if k in res else "-") for k in LIMITS))
        else:
            print("%-4s %s" % (("ok", "warn", "FAIL")[level], name))
            for k in LIMITS:
                if k in res:
                    r, v, tip = res[k]
                    print("     %-5s %-9s %.2f%s" % (("ok", "warn", "FAIL")[r], k, v, "   fix: " + tip if r else ""))
            if seeded is False:
                print("     hint  no uniform is set from 'seed': every cast looks the same")
        worst = max(worst, level)
    return 1 if worst == 2 else 0


if __name__ == "__main__":
    sys.exit(main())
