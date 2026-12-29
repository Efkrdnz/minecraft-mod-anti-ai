#!/usr/bin/env python3
"""shader_preview.py - run a Minecraft shader off screen and write pictures of it.

    python shader_preview.py slash.json -o out/
    python shader_preview.py slash.fsh -o out/ --quad 3 2 --ticks 8 --set Progress=p --set Seed=3
    python shader_preview.py assets/ -o out/              every program under a folder

Writes, per program:
    NAME_sheet.png   8 moments of its life, on daylight grass, on night and as raw alpha
    NAME_world.png   the effect in a small block scene, day and night, next to a player-size dummy
    NAME.gif         the block scene, one frame per tick (20 per second)

Settings can live in NAME.preview.json beside the program (see README.md); options win over it.
Look at the pictures. A shader that compiles can still look wrong.
"""
import argparse
import os
import sys

import mcglsl as mc

DAY, NIGHT = (106, 150, 74), (20, 22, 34)


def overrides(a):
    o = {"quad": a.quad, "texels": a.texels, "grid": a.grid, "ticks": a.ticks, "mesh": a.mesh, "blend": a.blend,
         "seed": a.seed, "color": a.color}
    for key, items in (("uniforms", a.set), ("textures", a.tex)):
        if items:
            d = {}
            for it in items:
                k, eq, v = it.partition("=")
                if not eq:
                    raise mc.ShaderError("write --%s NAME=VALUE" % ("set" if key == "uniforms" else "tex"))
                d[k] = os.path.abspath(v) if key == "textures" else v
            o[key] = d
    return o


def add_options(ap):
    ap.add_argument("--quad", nargs=2, type=float, metavar=("W", "H"), help="size in blocks (default 2 2)")
    ap.add_argument("--texels", type=float, help="texels per block (default 16)")
    ap.add_argument("--grid", nargs=2, type=int, metavar=("W", "H"), help="texels on the whole quad, instead of --texels")
    ap.add_argument("--ticks", type=int, help="life of the effect in ticks (default 20)")
    ap.add_argument("--mesh", help=", ".join(mc.MESHES) + " or a JSON file with quads")
    ap.add_argument("--blend", choices=sorted(mc.BLEND_NAMES), help="default: from the program JSON, else alpha")
    ap.add_argument("--set", action="append", metavar="NAME=EXPR", help="uniform, may use t (tick), p (0 to 1), seed")
    ap.add_argument("--tex", action="append", metavar="SAMPLER=FILE", help="texture for a sampler")
    ap.add_argument("--color", nargs=4, type=float, metavar=("R", "G", "B", "A"), help="vertex colour 0 to 1")
    ap.add_argument("--seed", type=float, help="value of 'seed' in expressions (default 7)")
    ap.add_argument("--include", action="append", default=[], metavar="DIR", help="also look for #moj_import files here")
    ap.add_argument("--mc", choices=mc.MC_VERSIONS, default="1.21.1")


def sheet(e, path):
    import numpy as np
    from PIL import Image
    n = min(8, max(1, e.ticks))
    scale = max(1, min(8, 200 // max(e.grid)))
    add = e.blend is not None and e.blend[1] == 1
    w, h, gap = e.grid[0] * scale, e.grid[1] * scale, 6
    out = np.full((3 * h + 4 * gap, n * w + (n + 1) * gap, 3), 48, "u1")
    for i in range(n):
        t = int(i * e.ticks / n)
        raw = e.flat(t, scale)
        rows = (mc.over(raw, DAY, add), mc.over(raw, NIGHT, add), np.repeat(raw[..., 3:4], 3, axis=2))
        x = gap + i * (w + gap)
        for r, img in enumerate(rows):
            y = gap + r * (h + gap)
            out[y:y + h, x:x + w] = img
    Image.fromarray(out).save(path)


def world(e, path, t):
    import numpy as np
    from PIL import Image
    s = mc.Scene.get()
    Image.fromarray(np.vstack([s.render(e, t), s.render(e, t, night=True)])).save(path)


def gif(e, path, night):
    from PIL import Image
    s = mc.Scene.get()
    frames = [Image.fromarray(s.render(e, t, 480, 270, night=night)) for t in range(e.ticks)]
    # one palette for all frames, so colours do not flicker between them
    strip = Image.new("RGB", (480, 270 * min(8, len(frames))))
    for i in range(min(8, len(frames))):
        strip.paste(frames[i * len(frames) // min(8, len(frames))], (0, 270 * i))
    pal = strip.quantize(256, dither=Image.Dither.NONE)
    q = [f.quantize(palette=pal, dither=Image.Dither.NONE) for f in frames]
    q[0].save(path, save_all=True, append_images=q[1:], duration=50, loop=0, disposal=1)


def main():
    ap = argparse.ArgumentParser(description="Preview Minecraft shaders off screen.")
    ap.add_argument("paths", nargs="+")
    ap.add_argument("-o", "--out", default="shader-preview")
    ap.add_argument("--night", action="store_true", help="make the GIF at night")
    ap.add_argument("--no-gif", action="store_true")
    add_options(ap)
    a = ap.parse_args()
    mc.INCLUDE_DIRS += a.include
    programs, _ = mc.collect(a.paths)
    if not programs:
        print("no shader programs found")
        return 2
    mc.context()
    os.makedirs(a.out, exist_ok=True)
    failed = 0
    names = {}
    for path in programs:
        try:
            e = mc.Effect(mc.Program(path, a.mc), overrides(a))
            name = e.prog.name
            names[name] = names.get(name, 0) + 1
            if names[name] > 1:
                name += "_%d" % names[name]
            base = os.path.join(a.out, name)
            sheet(e, base + "_sheet.png")
            world(e, base + "_world.png", int(e.s.get("still_tick", e.ticks // 3)))
            if not a.no_gif and e.ticks > 1:
                gif(e, base + ".gif", a.night)
            print("ok   %s -> %s_*" % (os.path.relpath(path), base))
            for n in e.missing:
                print("     note: no texture given for %s, drew plain white" % n)
            for n in e.prog.notes:
                print("     note: " + n)
        except mc.ShaderError as err:
            failed += 1
            print("FAIL %s\n     %s" % (os.path.relpath(path), "\n     ".join(str(err).splitlines())))
    return 1 if failed else 0


if __name__ == "__main__":
    try:
        sys.exit(main())
    except mc.ShaderError as e:
        print("error: %s" % e)
        sys.exit(2)
