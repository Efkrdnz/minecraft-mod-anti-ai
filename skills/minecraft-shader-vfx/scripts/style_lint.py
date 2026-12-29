#!/usr/bin/env python3
"""style_lint.py - does a shader look like Minecraft, or like a smooth demo effect?

    python style_lint.py slash.json                 draw it and measure the pixels
    python style_lint.py assets/                    every program under a folder
    python style_lint.py frame.png --grid 32 32     measure a picture or GIF instead

Takes the same options and NAME.preview.json files as shader_preview.py.

Measures, over the whole life of the effect:
    texels     every texel is one flat colour (nothing changes inside a texel)
    colours    how many colours and alpha levels it uses
    gradient   how many neighbouring texels differ by a tiny step, which reads as a smooth ramp
    haze       how much of it is a faint see-through glow
    symmetry   mirror, half-turn, quarter-turn and all-round (perfect ring) likeness, 0 to 1
    arms       3 to 16 equal spokes, spikes or petals around the middle
    motion     whether it moves in steps or slides on every rendered frame

A full-screen (post) effect is measured on a plain grey screen, in cells of 4 screen pixels unless
its preview JSON says "grid".

An effect that breaks a rule on purpose lists it in its preview JSON with the reason:
    "lint_allow": {"symmetry": "drawn as a lens, the edge is broken by the noise mask"}
Exit code: 0 clean, 1 fails, 2 wrong usage. The numbers find problems; they do not say it looks good.
"""
import argparse
import os
import re
import sys

import mcglsl as mc
from shader_preview import add_options, overrides

LIMITS = {  # check: (warn above, fail above)
    "texels": (0.005, 0.03), "colours": (12, 24), "alphas": (5, 9), "gradient": (0.25, 0.45),
    "haze": (0.35, 0.60), "symmetry": (0.85, 0.95), "arms": (0.55, 0.75),
}


def cells(a, gw, gh):
    """Split a frame into texels. Returns (texel colours, share of drawn texels that are not flat)."""
    import numpy as np
    h, w = a.shape[:2]
    sy, sx = h // gh, w // gw
    b = a[:gh * sy, :gw * sx].reshape(gh, sy, gw, sx, 4).transpose(0, 2, 1, 3, 4).reshape(gh, gw, sy * sx, 4).astype("i4")
    spread = (b.max(axis=2) - b.min(axis=2)).max(axis=2)
    seen = b[..., 3].max(axis=2) > 5
    mid = b[:, :, (sy // 2) * sx + sx // 2]
    flat = float((spread[seen] > 6).mean()) if seen.any() else 0.0
    return mid, flat


def corr(x, y):
    import numpy as np
    x, y = x - x.mean(), y - y.mean()
    d = float(np.sqrt((x * x).sum() * (y * y).sum()))
    return float((x * y).sum()) / d if d > 1e-6 else 0.0


def crop_to(lum):
    """Crop to the drawn part, so an off-centre shape is still compared with itself."""
    import numpy as np
    ys, xs = np.nonzero(lum > 0.03)
    return lum[ys.min():ys.max() + 1, xs.min():xs.max() + 1]


def symmetry(tex, aspect=1.0):
    """Likeness of a frame to its own mirror images and turns. 1.0 means computed, exact symmetry."""
    import numpy as np
    lum = (tex[..., :3] @ np.array([0.3, 0.55, 0.15])) / 255.0 * 0.5 + 0.5
    lum = lum * (tex[..., 3] / 255.0)
    if (lum > 0.03).sum() < 24:
        return {}
    out = {}
    for view in (lum, crop_to(lum)):
        if view.shape[0] < 5 or view.shape[1] < 5 or view.std() < 0.02:
            continue
        got = {"mirror left-right": corr(view, view[:, ::-1]), "mirror top-bottom": corr(view, view[::-1]),
               "half turn": corr(view, view[::-1, ::-1])}
        h, w = view.shape
        if abs(h - w) <= 1:
            k = min(h, w)
            sq = view[:k, :k]
            got["quarter turn"] = corr(sq, np.rot90(sq))
            got["perfect ring"] = ring(sq)
            got.update(arms(sq))
        for k, v in got.items():
            out[k] = max(out.get(k, 0), v)
    return out


def ring(sq):
    """Share of the picture that a function of the radius alone explains."""
    import numpy as np
    n = sq.shape[0]
    c = (n - 1) / 2.0
    y, x = np.mgrid[:n, :n]
    r = np.sqrt((x - c) ** 2 + (y - c) ** 2)
    inside = r <= n / 2.0
    idx = r[inside].round().astype(int)
    v = sq[inside]
    mean = np.bincount(idx, v) / np.maximum(np.bincount(idx), 1)
    total = ((v - v.mean()) ** 2).sum()
    return float(1 - ((v - mean[idx]) ** 2).sum() / total) if total > 1e-6 else 0.0


def arms(sq):
    """Likeness to itself after a turn by 1/n, with the plain ring part taken out: equal arms, spokes, petals."""
    import numpy as np
    n = sq.shape[0]
    if n < 12:
        return {}
    c = (n - 1) / 2.0
    radii = np.arange(2.0, n / 2.0, 1.0)
    steps = 720
    a = np.arange(steps) * 2 * np.pi / steps
    x = np.clip((c + radii[:, None] * np.cos(a)).round().astype(int), 0, n - 1)
    y = np.clip((c + radii[:, None] * np.sin(a)).round().astype(int), 0, n - 1)
    pol = sq[y, x] * np.sqrt(radii)[:, None]
    rest = pol - pol.mean(axis=1, keepdims=True)
    energy = float((rest ** 2).sum())
    if energy < 0.05 * float(((pol - pol.mean()) ** 2).sum()) or energy < 1e-3:
        return {}
    out = {}
    # one texel of slack: a turned pixel edge never lands exactly on itself
    soft = sum(np.roll(rest, k, axis=1) for k in range(-6, 7)) / 13.0
    for k in range(3, 17):
        shift = steps / float(k)
        turned = [np.roll(soft, int(round(shift * j)), axis=1) for j in range(1, k)]
        # the least alike turn counts, so four of five arms is not "five equal arms"
        out["%d equal arms" % k] = min(corr(soft, t) for t in turned)
    return out


def gradient(tex):
    """Among neighbouring drawn texels that differ, the share that differs by a barely visible step."""
    import numpy as np
    a = tex.astype("f4")
    seen = a[..., 3] > 5
    small = big = 0
    for d in ((0, 1), (1, 0)):
        p, q = a[:a.shape[0] - d[0], :a.shape[1] - d[1]], a[d[0]:, d[1]:]
        both = seen[:seen.shape[0] - d[0], :seen.shape[1] - d[1]] & seen[d[0]:, d[1]:]
        diff = np.abs(p - q).max(axis=2)[both]
        small += int(((diff > 0.5) & (diff <= 14)).sum())
        big += int((diff > 14).sum())
    return small / float(small + big) if small + big >= 20 else 0.0


def source_notes(p):
    """Habits in the code that usually end in a demo look. Hints only."""
    src = mc.strip_comments(p.fsrc_raw)
    out = []
    if not re.search(r"\bfloor\s*\(|\btexelFetch\s*\(|\bround\s*\(", src):
        out.append("no floor(), round() or texelFetch(): nothing snaps to texels")
    if re.search(r"dot\s*\(\s*\w*[nN]orm\w*\s*,|\bfresnel\b", src) and "pow(" in src:
        out.append("looks like fresnel rim light")
    if re.search(r"\bexp2?\s*\(\s*-", src):
        out.append("exp(-x) falloff: a glow haze unless it is cut into steps afterwards")
    if re.search(r"\b(?:sin|cos)\s*\([^;]*(?:GameTime|Time)\b", src) and "floor" not in src:
        out.append("smooth sine wave on time: step the time first")
    if re.search(r"\batan\s*\(", src) and not re.search(r"hash|noise|rand|Seed|texture\s*\(|texelFetch", src):
        out.append("angle pattern with no noise, seed or drawn mask: comes out as a perfect wheel")
    return out


def measure(frames, gw, gh, subframes=None):
    """frames: list of RGBA arrays. Returns {check: (value, text)}."""
    import numpy as np
    texels, colours, alphas, grads, hazes, sym = [], set(), set(), [], [], []
    used = 0
    per_frame = 0
    for a in frames:
        tex, flat = cells(a, gw, gh)
        seen = tex[..., 3] > 5
        if seen.sum() < 4:
            continue
        used += 1
        texels.append(flat)
        now = {tuple(c) for c in (tex[seen] // 4).tolist()}     # 4/255 apart counts as the same colour
        per_frame = max(per_frame, len({c[:3] for c in now}))
        colours |= {c[:3] for c in now}
        alphas |= {c[3] for c in now}
        grads.append(gradient(tex))
        hazes.append(float((tex[..., 3][seen] < 70).mean()))
        s = symmetry(tex)
        if s:
            sym.append(s)
    if not used:
        return None
    res = {"texels": (max(texels), "%.0f%% of the drawn texels are not flat" % (100 * max(texels))),
           "colours": (len(colours), "%d colours over its life, at most %d at once" % (len(colours), per_frame)),
           "alphas": (len(alphas), "%d alpha levels" % len(alphas)),
           "gradient": (float(np.mean(grads)), "%.0f%% of the colour changes are tiny steps" % (100 * np.mean(grads))),
           "haze": (float(np.mean(hazes)), "%.0f%% of it is a faint glow (alpha under 70 of 255)" % (100 * np.mean(hazes)))}
    if sym:
        kinds = {k for s in sym for k in s}
        # the likeness it has for half of its life or more
        score = {k: float(np.median([s.get(k, 0) for s in sym])) for k in kinds}
        for key, group in (("symmetry", [k for k in score if "arms" not in k]), ("arms", [k for k in score if "arms" in k])):
            if group:
                k = max(group, key=score.get)
                res[key] = (score[k], "%s %.2f" % (k, score[k]))
    return res


def load_picture(path):
    import numpy as np
    from PIL import Image, ImageSequence
    return [np.array(f.convert("RGBA")) for f in ImageSequence.Iterator(Image.open(path))]


def slides(e):
    """Share of moments where the picture changes between two rendered frames of one tick."""
    import numpy as np
    moved = total = 0
    for i in range(6):
        t = int(i * e.ticks / 6.0)
        a, b, c = [e.flat(t + d, 2, grey=True) for d in (0, 0.34, 0.67)]
        total += 1
        moved += bool(np.abs(a.astype("i4") - b).max() > 6 and np.abs(b.astype("i4") - c).max() > 6)
    return moved / float(total)


def report(name, res, allow, notes, move=None):
    level = 0
    lines = []
    for key, (warn, fail) in LIMITS.items():
        if key not in res:
            continue
        v, text = res[key]
        rank = 2 if v > fail else (1 if v > warn else 0)
        rule = {"alphas": "colours", "arms": "symmetry"}.get(key, key)
        if rank and rule in allow:
            lines.append("     allowed %s: %s (%s)" % (rule, text, allow[rule]))
            continue
        level = max(level, rank)
        lines.append("     %-5s %s: %s" % (("ok", "warn", "FAIL")[rank], key, text))
    if move is not None and move > 0.5:
        if "motion" in allow:
            lines.append("     allowed motion: slides on every rendered frame (%s)" % allow["motion"])
        else:
            level = max(level, 1)
            lines.append("     warn  motion: slides on every rendered frame; step the time (8 to 12 changes a second)")
    print("%-4s %s" % (("ok", "warn", "FAIL")[level], name))
    for l in lines:
        print(l)
    for n in notes:
        print("     hint  source: " + n)
    return level


def main():
    ap = argparse.ArgumentParser(description="Measure whether an effect looks like Minecraft.")
    ap.add_argument("paths", nargs="+")
    ap.add_argument("--strict", action="store_true", help="warnings also fail")
    add_options(ap)
    a = ap.parse_args()
    mc.INCLUDE_DIRS += a.include
    pictures = [p for p in a.paths if os.path.splitext(p)[1].lower() in (".png", ".gif")]
    rest = [p for p in a.paths if p not in pictures]
    worst = count = failed = skipped = 0
    for path in pictures:
        frames = load_picture(path)
        h, w = frames[0].shape[:2]
        gw, gh = a.grid or (w, h)
        res = measure(frames, gw, gh)
        count += 1
        if res is None:
            print("FAIL %s\n     FAIL  nothing is drawn" % path)
            level = 2
        else:
            level = report(path, res, {}, [])
        worst, failed = max(worst, level), failed + (level == 2)
    programs = mc.collect(rest)[0] if rest else []
    for path in programs:
        count += 1
        try:
            e = mc.Effect(mc.Program(path, a.mc), overrides(a))
            step = max(1, e.ticks // 24)
            times = range(0, max(1, e.ticks), step)
            hints = source_notes(e.prog)
            if e.prog.post or e.prog.on_quad:      # on a plain grey screen only the effect itself is measured
                res = measure([e.flat(t, 4, grey=True) for t in times], *e.grid)
                if res is None:
                    print("look %s\n     it changes nothing on a plain screen (a distortion?): judge it from the preview"
                          % os.path.relpath(path))
                    continue
                share = cells(e.flat(e.ticks // 2, 4), *e.grid)[1]
                if e.prog.post: hints.append("post effect: with a real scene behind it, %.0f%% of its %dx%d cells are not flat"
                             % (100 * share, e.grid[0], e.grid[1]))
            else:
                res = measure([e.flat(t) for t in times], *e.grid)
            if res is None and not e.prog.settings:
                print("skip %s\n     nothing is drawn, and there is no %s.preview.json that sets its data: NOT checked"
                      % (os.path.relpath(path), e.prog.name))
                skipped += 1
                level = 1
            elif res is None:
                print("FAIL %s\n     FAIL  nothing is drawn. Set its uniforms in the preview JSON" % os.path.relpath(path))
                level = 2
            else:
                allow = e.s.get("lint_allow", {})
                if not isinstance(allow, dict) or not all(isinstance(v, str) and len(v) > 9 for v in allow.values()):
                    raise mc.ShaderError("lint_allow must be {\"check\": \"the reason\"}")
                level = report(os.path.relpath(path), res, allow, hints, slides(e))
        except mc.ShaderError as err:
            print("FAIL %s\n     %s" % (os.path.relpath(path), "\n     ".join(str(err).splitlines())))
            level = 2
        worst, failed = max(worst, level), failed + (level == 2)
    if not count:
        print("nothing to check")
        return 2
    print("%d checked, %d failed%s" % (count - skipped, failed, ", %d skipped" % skipped if skipped else ""))
    return 1 if worst == 2 or (a.strict and worst) else 0


if __name__ == "__main__":
    try:
        sys.exit(main())
    except mc.ShaderError as e:
        print("error: %s" % e)
        sys.exit(2)
