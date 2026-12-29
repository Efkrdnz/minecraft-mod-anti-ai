#!/usr/bin/env python3
"""slash_scene.py - draw the layered slash in a small block scene, with the real Java geometry and the real shaders.

    python slash_scene.py shots OUT_DIR      every look, from outside and in first person, by day and night
    python slash_scene.py gif OUT_DIR        slash.gif: three looks, outside and first person, at game speed and slow
    python slash_scene.py bake               writes the fallback sheets into ../assets/.../fallback/
    python slash_scene.py layers OUT_DIR     layers.png: what each layer adds, tick by tick
    python slash_scene.py fallback OUT_DIR   shader and baked sheet side by side

Needs java and javac, python packages moderngl numpy pillow, and the skill folders minecraft-shader-vfx and
minecraft-client-vfx beside this one (or --set DIR, the folder that holds them). On a server: xvfb-run -a python ...
"""
import json
import math
import os
import subprocess
import sys
import tempfile

import numpy as np
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
SKILL = os.path.dirname(HERE)
SET = os.path.dirname(SKILL)
if "--set" in sys.argv:
    i = sys.argv.index("--set")
    SET = os.path.abspath(sys.argv[i + 1])
    del sys.argv[i:i + 2]
sys.path.insert(0, os.path.join(SET, "minecraft-shader-vfx", "scripts"))
import zone_scene as zs                                                                            # noqa: E402
import moderngl                                                                                    # noqa: E402

OWN = os.path.join(SKILL, "assets", "examplemod")
BASE = os.path.join(SET, "minecraft-shader-vfx", "assets", "examplemod", "shaders")
VFX = os.path.join(OWN, "textures", "vfx")
CLASSES = []


def dump(lines):
    """One list of (header, vertices) per line."""
    if not CLASSES:
        CLASSES.append(tempfile.mkdtemp(prefix="slash_"))
        common = os.path.join(SKILL, "java", "common")
        subprocess.check_call(["javac", "-d", CLASSES[0]] + [os.path.join(common, f) for f in sorted(os.listdir(common))]
                              + [os.path.join(SET, "minecraft-client-vfx", "java", "common", "VfxTiming.java"),
                                 os.path.join(HERE, "SlashDump.java")], stderr=subprocess.DEVNULL)
    text = subprocess.run(["java", "-cp", CLASSES[0], "SlashDump"], input="\n".join(lines) + "\n",
                          capture_output=True, text=True, check=True).stdout
    shots = []
    for line in text.splitlines():
        if line == "SHOT":
            shots.append([])
        elif line.startswith(("MESH", "CUT")):
            shots[-1].append((line.split()[1:], []))
        else:
            shots[-1][-1][1].append([float(v) for v in line.split()])
    return shots


def source(name):
    """Like the game: imports are looked up, here first in this skill and then in minecraft-shader-vfx."""
    seen = set()

    def load(rel):
        for root in (os.path.join(OWN, "shaders"), BASE):
            path = os.path.join(root, rel)
            if os.path.isfile(path):
                out = []
                for line in open(path, encoding="utf-8"):
                    if line.startswith("#moj_import"):
                        inc = line.split(":")[1].strip().rstrip('>"')
                        if inc not in seen:
                            seen.add(inc)
                            out.append(load("include/" + inc))
                    else:
                        out.append(line)
                return "".join(out)
        raise SystemExit("missing " + rel)
    return load(name)


class Scene(zs.Scene):
    def __init__(self):
        super().__init__(BASE)
        self.slash = {}
        for n in ("slash_stroke", "slash_wind"):
            js = json.load(open(os.path.join(OWN, "shaders", "core", n + ".json")))
            self.slash[n] = (self.gl.program(vertex_shader=source("core/attack_quad.vsh"),
                                             fragment_shader=source("core/" + n + ".fsh")),
                             {u["name"]: u["values"] for u in js["uniforms"]})
        self.files = {}
        self.light = {}
        self.plain = self.gl.program(
            vertex_shader="#version 150\nin vec3 p;in vec2 t;uniform mat4 M;out vec2 T;void main(){gl_Position=M*vec4(p,1);T=t;}",
            fragment_shader="#version 150\nuniform sampler2D S;in vec2 T;out vec4 o;void main(){o=texture(S,T);if(o.a<0.1)discard;}")

    def tex(self, path):
        if path not in self.files:
            im = Image.open(path).convert("RGBA")
            t = self.gl.texture(im.size, 4, im.tobytes())
            t.filter = (moderngl.NEAREST, moderngl.NEAREST)
            self.files[path] = t
        return self.files[path]

    def lightmap(self, day):
        if day not in self.light:
            c = (255, 255, 255, 255) if day else (92, 98, 130, 255)
            self.light[day] = self.gl.texture((16, 16), 4, bytes(c) * 256)
        return self.light[day]

    def layers(self, meshes, mv, proj, day=True, sheets=False, tune=None):
        g = self.gl
        for head, verts in meshes:
            if not verts:
                continue
            layer, v = head[0], np.array(verts, "f4")
            idx = np.arange(len(v)).reshape(-1, 4)[:, [0, 1, 2, 2, 3, 0]].astype("i4")
            ib = g.buffer(idx.tobytes())
            if layer in ("sparks", "line") or sheets:
                if sheets and layer == "stroke" and any(h[0] == "wind" and h[8] == head[8] for h, _ in meshes):
                    continue                                       # the sheet holds stroke and air; it rides on the air's mesh
                name = {"sparks": "slash_sparks.png", "line": "slash_line.png"}.get(layer, "fallback/%s.png" % head[8])
                if layer in ("stroke", "wind"):
                    v = v.copy()
                    f = stage(int(head[1]), int(head[3]))
                    v[:, 3] = (f % 4 * CELL + CELL / 2 + v[:, 3]) / (4 * CELL)
                    v[:, 4] = (f // 4 * CELL + CELL / 2 - v[:, 4]) / (3 * CELL)
                self.plain["M"].write((proj @ mv).T.astype("f4").tobytes())
                self.tex(os.path.join(VFX, name)).use(0)
                g.vertex_array(self.plain, [(g.buffer(v.tobytes()), "3f 2f", "p", "t")], ib).render()
                continue
            p, uni = self.slash["slash_" + layer]
            vals = dict(uni, FogStart=[60.0], FogEnd=[90.0], **(tune or {}))
            for k, val in vals.items():
                if k in p:
                    if k == "ModelViewMat":
                        p[k].write(mv.T.astype("f4").tobytes())
                    elif k == "ProjMat":
                        p[k].write(proj.T.astype("f4").tobytes())
                    else:
                        p[k].value = val[0] if len(val) == 1 else tuple(val)
            for i, t in enumerate((self.tex(os.path.join(VFX, "slash_ramps.png")), self.tex(os.path.join(VFX, "slash_maps.png")),
                                   self.lightmap(day))):
                t.use(i)
                if "Sampler%d" % i in p:
                    p["Sampler%d" % i].value = i
            age, seed, life, row, outer, inner, span = (int(x) for x in head[1:8])
            raw = np.zeros(len(v), dtype=[("p", "3f4"), ("t", "2f4"), ("c", "4u1"), ("q", "2i4"), ("l", "2i4"), ("n", "3f4")])
            raw["p"], raw["t"], raw["c"], raw["q"], raw["l"] = v[:, :3], v[:, 3:], (age, seed, life, row), (outer, inner), (240, 240)
            raw["n"][:, 0] = round(span / 360 * 127) / 127          # a normal travels as one signed byte
            g.vertex_array(p, [(g.buffer(raw.tobytes()), "3f 2f 4f1 2i 2i 3f", "Position", "UV0", "Color", "UV1", "UV2", "Normal")],
                           ib).render()

    def picture(self, meshes, eye, yaw, pitch, size, day=True, dummies=(), sheets=False, fov=70):
        g = self.gl
        fbo = self.target(size)
        fbo.use()
        sky = (.55, .72, .95) if day else (.03, .04, .09)
        fbo.clear(*sky, 1.0, depth=1.0)
        g.enable(moderngl.DEPTH_TEST)
        g.disable(moderngl.CULL_FACE)
        g.disable(moderngl.BLEND)
        sun = (1., 1., 1.) if day else (.20, .24, .38)
        view, _, _ = zs.look(eye, yaw, pitch)
        proj = zs.persp(fov, size[0] / size[1])
        self.draw_blocks(self.blocks["ground"], proj @ view, sun)
        for x, y, z, ang in dummies:
            m = np.eye(4, dtype="f4")
            a = math.radians(-ang)
            m[0, 0], m[0, 2], m[2, 0], m[2, 2], m[:3, 3] = math.cos(a), math.sin(a), -math.sin(a), math.cos(a), (x, y, z)
            self.draw_blocks(self.blocks["dummy"], proj @ view @ m, sun)
        rot = view.copy()
        rot[:3, 3] = 0                                             # the meshes are relative to the camera already
        self.layers(meshes, rot, proj, day, sheets)
        return self.grab(fbo, size).convert("RGB")

    def target(self, size):
        if size not in self.files:
            self.files[size] = self.gl.framebuffer([self.gl.texture(size, 4)], self.gl.depth_renderbuffer(size))
        return self.files[size]

    def grab(self, fbo, size):
        return Image.frombytes("RGBA", size, fbo.read(components=4)).transpose(Image.FLIP_TOP_BOTTOM)


CELL = 116                                                         # texels per frame of a fallback sheet
LIFE = 18


def stage(age, life):
    return min(11, age * 12 // life)


# ---------------------------------------------------------------- views: the attacker stands at 0,0,0 and looks to +z
ANCHOR = 1.8 * 0.55
MOB = (0.35, 0.0, 2.2)


def outside(yaw=205, dist=4.6, high=2.9, at=(0, 1.0, 0.5)):
    a = math.radians(yaw)
    eye = (at[0] + math.sin(a) * dist, high, at[2] + math.cos(a) * dist)
    return (eye,) + zs.aim(eye, at)


VIEWS = {"behind": (((0.0, 2.55, -3.9), 0, 12), [(0, 0, 0, 0), MOB + (180,)]),
         "front": (outside(38, 5.0, 2.6), [(0, 0, 0, 0), MOB + (180,)]),
         "above": (((0.0, 7.0, 0.4), 0, 89), [(0, 0, 0, 0)]),
         "hero": (((-1.7, 3.5, -2.7),) + zs.aim((-1.7, 3.5, -2.7), (0, 0.8, 0.45)), [(0, 0, 0, 0), MOB + (180,)]),
         "eyes": (((0.0, 1.62, 0.0), 0, 6), [MOB + (180,)])}


def line(look, view, time, seed=7, hit=0.55, pitch=0.0):
    (eye, _, _), _ = VIEWS[view]
    return "%s 0 %s %s %s %s %s %d %s" % (look, pitch, -eye[0], ANCHOR - eye[1], -eye[2], time, seed, hit)


def shoot(sc, plan, size, **kw):
    """plan: list of (look, view, time, options)."""
    out = []
    for (look, view, time, o), meshes in zip(plan, dump([line(l, v, t, **o) for l, v, t, o in plan])):
        cam, who = VIEWS[view]
        out.append(sc.picture(meshes, *cam, size, dummies=who, **kw))
    return out


def label(im, text):
    d = ImageDraw.Draw(im)
    d.rectangle((0, 0, 8 + 6.2 * len(text), 14), fill=(20, 20, 24))
    d.text((4, 1), text, fill=(240, 240, 230))
    return im


def grid(ims, cols, gap=4):
    w, h = ims[0].size
    rows = -(-len(ims) // cols)
    s = Image.new("RGB", (cols * (w + gap), rows * (h + gap)), (30, 30, 34))
    for i, im in enumerate(ims):
        s.paste(im, (i % cols * (w + gap), i // cols * (h + gap)))
    return s


LOOKS = ("LEVEL", "BACKHAND", "RISING", "CRIT", "CLAW", "RAKE")


def shots(sc, out):
    times = (0, 1, 2, 3, 5, 7, 9, 11)
    for look in LOOKS:
        ims = []
        for view in ("behind", "front", "eyes"):
            got = shoot(sc, [(look, view, t, {}) for t in times], (360, 260))
            ims += [label(im, "%s %s t%d" % (look, view, t)) for im, t in zip(got, times)]
        grid(ims, len(times)).save(os.path.join(out, "shot_%s.png" % look.lower()))
        print("shot", look)
    got = shoot(sc, [(l, "eyes", t, {}) for l in LOOKS for t in (2, 5)], (360, 260), day=False)
    grid(got, 4).save(os.path.join(out, "shot_night.png"))


def bake(sc):
    """One pixel per texel: stroke over air, 12 stages, 4 x 3 frames."""
    cuts, done = dump(["CUTS"])[0], set()
    os.makedirs(os.path.join(VFX, "fallback"), exist_ok=True)
    n = CELL / 2.0
    for (look, outer, inner, span, life, ramp, air, ao, ai, asp, name), _ in cuts:
        if name in done:
            continue
        done.add(name)
        sheet = Image.new("RGBA", (4 * CELL, 3 * CELL))
        fbo = sc.target((CELL, CELL))
        for f in range(12):
            fbo.use()
            fbo.clear(0, 0, 0, 0, depth=1.0)
            sc.gl.enable(moderngl.DEPTH_TEST)
            q = lambda z: [[-n, -n, z, -n, -n], [n, -n, z, n, -n], [n, n, z, n, n], [-n, n, z, -n, n]]
            meshes = [(["stroke", f, 23, 12, ramp, outer, inner, span, name], q(0.2))]
            if air != "-1":
                meshes.append((["wind", f, 23, 12, air, ao, ai, asp, name], q(0.0)))
            sc.layers(meshes, np.eye(4, dtype="f4"), zs_ortho(n))
            sheet.paste(sc.grab(fbo, (CELL, CELL)), (f % 4 * CELL, f // 4 * CELL))
        sheet.save(os.path.join(VFX, "fallback", name + ".png"))
        print("baked", name)


def zs_ortho(n):
    m = np.eye(4, dtype="f4")
    m[0, 0] = m[1, 1] = 1 / n
    m[2, 2] = -1
    return m


def gif(sc, out, name="slash.gif", looks=("LEVEL", "CRIT", "CLAW"), size=(300, 240), slow=3):
    """Top row from outside, bottom row through the attacker's eyes. Once at game speed, then slower."""
    frames, times = [], []
    ages = list(range(0, LIFE))
    plan = [(l, v, t, {"seed": 7 + 13 * k}) for t in ages for v in ("hero", "eyes") for k, l in enumerate(looks)]
    got = iter(shoot(sc, plan, size))
    for t in ages:
        frames.append(grid([next(got) for _ in range(2 * len(looks))], len(looks)))
    seq = [(f, 50) for f in frames] + [(frames[-1], 250)] + [(f, 50 * slow) for f in frames] + [(frames[-1], 250)]
    pal = grid([frames[1], frames[3], frames[5]], 1).quantize(255, dither=0)
    fr = [f.quantize(palette=pal, dither=0) for f, _ in seq]
    fr[0].save(os.path.join(out, name), save_all=True, append_images=fr[1:], duration=[d for _, d in seq], loop=0)
    print(name, len(fr), frames[0].size)


def layers(sc, out):
    """One row per step of the technique, seen from straight above on a dark floor."""
    times, size = (0, 1, 2, 3, 5, 7, 9, 10), (232, 190)
    cam = (0.0, 6.0, 0.25)
    got = dump(["BACKHAND 0 0 %s %s %s %s 7 .5" % (-cam[0], ANCHOR - cam[1], -cam[2], t) for t in times])
    rows = [("mesh, unrolled map", ("stroke",), {"Hot": [0.0], "Eat": [0.0]}), ("+ erosion", ("stroke",), {"Hot": [0.0]}),
            ("+ hot edge", ("stroke",), {}), ("+ air", ("wind", "stroke"), {}), ("+ sparks", ("wind", "stroke", "sparks"), {}),
            ("+ impact line", ("wind", "stroke", "sparks", "line"), {})]
    ims = []
    for name, keep, tune in rows:
        for t, meshes in zip(times, got):
            fbo = sc.target(size)
            fbo.use()
            fbo.clear(.13, .14, .18, 1, depth=1.0)
            sc.gl.enable(moderngl.DEPTH_TEST)
            view, _, _ = zs.look(cam, 180, 89.9)
            view[:3, 3] = 0
            view = np.diag([-1, -1, 1, 1]).astype("f4") @ view         # ahead is up in the picture
            sc.layers([m for m in meshes if m[0][0] in keep], view, zs.persp(66, size[0] / size[1]), tune=tune)
            ims.append(label(sc.grab(fbo, size).convert("RGB"), "%s  t%d" % (name, t)))
    grid(ims, len(times)).save(os.path.join(out, "layers.png"))


def fallback(sc, out):
    ims = []
    for look in ("LEVEL", "CRIT", "CLAW", "RAKE"):
        plan = [(look, "behind", t, {}) for t in (1, 3, 6, 9)]
        ims += shoot(sc, plan, (320, 240)) + shoot(sc, plan, (320, 240), sheets=True)
    grid(ims, 8).save(os.path.join(out, "fallback_check.png"))


def same_clock():
    """HEAD stands in the shader and in the Java. The picture and the damage part ways when they differ."""
    import re
    got = []
    for path in (("assets", "examplemod", "shaders", "include", "slash_ring.glsl"), ("java", "common", "SlashTimeline.java")):
        text = open(os.path.join(SKILL, *path), encoding="utf-8").read()
        row = re.search(r"HEAD(?:\[12\])? = (?:float\[12\]\(|\{)([^)}]*)", text).group(1)
        got.append([float(v.strip().rstrip("f")) for v in row.split(",")])
    if got[0] != got[1]:
        raise SystemExit("HEAD differs: shader %s, Java %s" % tuple(got))


def main():
    same_clock()
    what = sys.argv[1] if len(sys.argv) > 1 else "shots"
    out = sys.argv[2] if len(sys.argv) > 2 else "."
    os.makedirs(out, exist_ok=True)
    sc = Scene()
    {"shots": lambda: shots(sc, out), "gif": lambda: gif(sc, out), "bake": lambda: bake(sc), "layers": lambda: layers(sc, out),
     "fallback": lambda: fallback(sc, out)}[what]()


if __name__ == "__main__":
    main()
