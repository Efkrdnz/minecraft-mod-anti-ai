#!/usr/bin/env python3
"""zone_scene.py - draw the zone effects in a block scene, from outside and in first person.

    python zone_scene.py SHADERS_DIR OUT_DIR [effect ...]
    python zone_scene.py --bake SHADERS_DIR OUT_DIR      fallback sheets for shader packs
    python zone_scene.py --gif SHADERS_DIR OUT_DIR       six effects moving, one GIF

SHADERS_DIR is ../assets/examplemod/shaders, or the same folder in your mod.
The geometry comes from the real ZoneMeshes.java through ZoneDump.java, so javac must be on the path.
Needs: pip install moderngl numpy pillow, and OpenGL 3.2 (on a server: run under Xvfb).
"""
import json, math, os, re, subprocess, sys, tempfile
import numpy as np
import moderngl
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
W, H = 560, 380
CLS = []


def source(root, name, seen=None):
    seen = set() if seen is None else seen
    text = open(os.path.join(root, name), encoding="utf-8").read()
    def sub(m):
        inc = m.group(1).split(":")[-1]
        if inc in seen: return ""
        seen.add(inc)
        return source(root, os.path.join("include", inc), seen)
    return re.sub(r'^#moj_import\s*[<"]([^>"]+)[>"].*$', sub, text, flags=re.M)


def persp(fov, asp, n=0.05, f=200.0):
    t = 1 / math.tan(math.radians(fov) / 2)
    return np.array([[t / asp, 0, 0, 0], [0, t, 0, 0], [0, 0, (f + n) / (n - f), 2 * f * n / (n - f)], [0, 0, -1, 0]], "f4")


def look(eye, yaw, pitch):
    """Minecraft angles: yaw 0 = +z, pitch down is positive."""
    y, p = math.radians(yaw), math.radians(pitch)
    f = np.array([-math.sin(y) * math.cos(p), -math.sin(p), math.cos(y) * math.cos(p)])
    r = np.cross(f, [0, 1, 0]); r /= np.linalg.norm(r); u = np.cross(r, f)
    m = np.eye(4, dtype="f4"); m[0, :3], m[1, :3], m[2, :3] = r, u, -f
    m[:3, 3] = -m[:3, :3] @ np.array(eye, "f4")
    return m, r, u


def aim(eye, at):
    d = np.array(at, float) - np.array(eye, float)
    return math.degrees(math.atan2(-d[0], d[2])), -math.degrees(math.atan2(d[1], math.hypot(d[0], d[2])))


class Scene:
    def __init__(self, root):
        try: self.gl = moderngl.create_standalone_context(require=320)
        except Exception: self.gl = moderngl.create_standalone_context(require=320, backend="egl")
        self.root = root
        self.fbo = self.gl.framebuffer([self.gl.texture((W, H), 4)], self.gl.depth_renderbuffer((W, H)))
        self.block = self.gl.program(
            vertex_shader="#version 150\nin vec3 p;in vec3 c;in vec2 t;uniform mat4 M;out vec3 C;out vec2 T;void main(){gl_Position=M*vec4(p,1);C=c;T=t;}",
            fragment_shader="""#version 150
in vec3 C;in vec2 T;uniform vec3 sun;out vec4 o;
float h(ivec2 p){uint n=uint(p.x)*1597334677u^uint(p.y)*3812015801u;n=(n^(n>>15))*2246822519u;return float((n^(n>>13))>>8)/16777216.0;}
void main(){float k=h(ivec2(floor(T*16.0)));k=k<.25?.82:(k<.6?.92:(k<.88?1.0:1.1));o=vec4(C*k*sun,1);}""")
        self.progs, self.cache = {}, {}
        self.blocks = self.world()

    def world(self):
        v = []
        def face(o, a, b, col, shade):
            o, a, b = map(np.array, (o, a, b)); la, lb = np.linalg.norm(a), np.linalg.norm(b); c = np.array(col) * shade
            q = [(o, (0, 0)), (o + a, (la, 0)), (o + a + b, (la, lb)), (o + b, (0, lb))]
            off = (o[0] * 7.0 // 1, o[2] * 5.0 // 1)
            for i in (0, 1, 2, 0, 2, 3): v.append([*q[i][0], *c, q[i][1][0] + off[0], q[i][1][1] + off[1]])
        def box(x, y, z, w, h, d, col):
            face((x, y + h, z), (w, 0, 0), (0, 0, d), col, 1.0); face((x, y, z), (w, 0, 0), (0, h, 0), col, .8)
            face((x, y, z + d), (w, 0, 0), (0, h, 0), col, .8); face((x, y, z), (0, 0, d), (0, h, 0), col, .62)
            face((x + w, y, z), (0, 0, d), (0, h, 0), col, .62)
        face((-48., 0., -48.), (96., 0, 0), (0, 0, 96.), (.42, .60, .30), 1)
        for x, z, h in ((-7, 9, 3), (-6, 9, 1), (8, 6, 2), (9, -5, 4), (-10, -3, 2), (4, 14, 5), (5, 14, 3), (-3, -12, 3), (16, 3, 6), (-17, 6, 5)):
            box(float(x), 0., float(z), 1., float(h), 1., (.52, .52, .53))
        ground = np.array(v, "f4"); v.clear()
        s = 1 / 16.
        skin, shirt, legs = (.72, .53, .42), (.25, .50, .55), (.24, .24, .46)
        box(-4 * s, 0., -2 * s, 8 * s, 12 * s, 4 * s, legs); box(-4 * s, 12 * s, -2 * s, 8 * s, 12 * s, 4 * s, shirt)
        box(-8 * s, 12 * s, -2 * s, 4 * s, 12 * s, 4 * s, skin); box(4 * s, 12 * s, -2 * s, 4 * s, 12 * s, 4 * s, skin)
        box(-4 * s, 24 * s, -4 * s, 8 * s, 8 * s, 8 * s, skin)
        return {"ground": ground, "dummy": np.array(v, "f4")}

    def prog(self, name):
        if name not in self.progs:
            p = self.gl.program(vertex_shader=source(self.root, "core/zone.vsh"), fragment_shader=source(self.root, "core/%s.fsh" % name))
            js = json.load(open(os.path.join(self.root, "core", name + ".json")))
            tex = None
            if js["samplers"]:
                im = Image.open(os.path.join(self.root, "..", "textures", "vfx", "sigil_hook.png")).convert("RGBA")
                tex = self.gl.texture(im.size, 4, im.tobytes()); tex.filter = (moderngl.NEAREST, moderngl.NEAREST)
            self.progs[name] = (p, {u["name"]: u["values"] for u in js["uniforms"]}, tex)
        return self.progs[name]

    def draw_blocks(self, arr, m, sun):
        self.block["M"].write(m.T.astype("f4").tobytes()); self.block["sun"].value = sun
        b = self.gl.buffer(arr.tobytes()); a = self.gl.vertex_array(self.block, [(b, "3f 3f 2f", "p", "c", "t")]); a.render(); a.release(); b.release()

    def sheet(self, png, verts, origin, m):
        """Stand-in for vanilla's entity_cutout_no_cull at full light."""
        g = self.gl
        if "sheet" not in self.cache:
            self.cache["sheet"] = g.program(vertex_shader="#version 150\nin vec3 p;in vec2 t;uniform mat4 M;out vec2 T;void main(){gl_Position=M*vec4(p,1);T=t;}",
                fragment_shader="#version 150\nuniform sampler2D S;in vec2 T;out vec4 o;void main(){o=texture(S,T);if(o.a<0.1)discard;}")
        if png not in self.cache:
            im = Image.open(os.path.join(self.root, "..", "textures", "vfx", "fallback", png + ".png")).convert("RGBA")
            t = g.texture(im.size, 4, im.tobytes()); t.filter = (moderngl.NEAREST, moderngl.NEAREST); self.cache[png] = t
        p = self.cache["sheet"]; mv = np.eye(4, dtype="f4"); mv[:3, 3] = origin; p["M"].write((m @ mv).T.astype("f4").tobytes()); self.cache[png].use(0)
        idx = np.arange(len(verts)).reshape(-1, 4)[:, [0, 1, 2, 2, 3, 0]].astype("i4")
        g.vertex_array(p, [(g.buffer(verts[:, :5].astype("f4").tobytes()), "3f 2f", "p", "t")], g.buffer(idx.tobytes())).render()

    def shot(self, eye, yaw, pitch, items, ticks, day=True, dummy=((0, 0, 0),), fov=70):
        g = self.gl; self.fbo.use(); sky = (.55, .72, .95) if day else (.03, .04, .09)
        self.fbo.clear(*sky, 1.0, depth=1.0); g.enable(moderngl.DEPTH_TEST); g.disable(moderngl.CULL_FACE); g.disable(moderngl.BLEND)
        sun = (1., 1., 1.) if day else (.20, .24, .38)
        view, _, _ = look(eye, yaw, pitch); proj = persp(fov, W / H)
        self.draw_blocks(self.blocks["ground"], proj @ view, sun)
        for d in dummy:
            mv = np.eye(4, dtype="f4"); mv[:3, 3] = d; self.draw_blocks(self.blocks["dummy"], proj @ view @ mv, sun)
        for name, verts, origin, extra in items:
            if len(verts) == 0: continue
            if name.startswith(("sheet:", "rim:", "lid:", "side:")): self.sheet(extra["png"], verts, origin, proj @ view); continue
            p, uni, tex = self.prog(name); mv = np.eye(4, dtype="f4"); mv[:3, 3] = origin
            vals = dict(uni); vals.update(extra); vals.update(GameTime=[(ticks % 24000) / 24000.0], FogStart=[60.], FogEnd=[90.], FogColor=[*sky, 1.])
            for k, val in vals.items():
                if k not in p: continue
                if k == "ModelViewMat": p[k].write((view @ mv).T.astype("f4").tobytes())
                elif k == "ProjMat": p[k].write(proj.T.astype("f4").tobytes())
                else: p[k].value = val[0] if len(val) == 1 else tuple(val)
            if tex: tex.use(0); p["Sampler0"].value = 0
            pos, uv, col = verts[:, :3].astype("f4"), verts[:, 3:5].astype("f4"), np.clip(verts[:, 5:], 0, 255).astype("u1")
            raw = np.zeros(len(verts), dtype=[("p", "3f4"), ("t", "2f4"), ("c", "4u1")]); raw["p"], raw["t"], raw["c"] = pos, uv, col
            idx = np.arange(len(verts)).reshape(-1, 4)[:, [0, 1, 2, 2, 3, 0]].astype("i4")
            b = g.buffer(raw.tobytes()); ib = g.buffer(idx.tobytes())
            a = g.vertex_array(p, [(b, "3f 2f 4f1", "Position", "UV0", "Color")], ib); a.render(); a.release(); b.release(); ib.release()
        im = Image.frombytes("RGBA", (W, H), self.fbo.read(components=4)).transpose(Image.FLIP_TOP_BOTTOM)
        return im.convert("RGB")


def meshes(lines):
    if not CLS:
        CLS.append(tempfile.mkdtemp(prefix="zonefx_"))
        subprocess.check_call(["javac", "-d", CLS[0], os.path.join(HERE, "..", "java", "common", "ZoneMeshes.java"), os.path.join(HERE, "..", "java", "common", "ZoneSheets.java"), os.path.join(HERE, "ZoneDump.java")])
    out = subprocess.run(["java", "-cp", CLS[0], "ZoneDump"], input="\n".join(lines), capture_output=True, text=True, check=True).stdout
    res, cur = [], None
    for l in out.splitlines():
        if l.startswith("MESH"): cur = []; res.append(cur)
        else: cur.append([float(x) for x in l.split()])
    return [np.array(r, "f8").reshape(-1, 9) for r in res]


# ---------------------------------------------------------------- the shots
def cam_out(d=5.0, yaw=28, h=2.4, at=(0, 1.0, 0)):
    a = math.radians(yaw); eye = (at[0] + math.sin(a) * d, h, at[2] + math.cos(a) * d)
    return (eye, *aim(eye, at))

def cam_fp(yaw=0, pitch=8): return ((0, 1.62, 0), yaw, pitch)


def build():
    S = {}
    seed = 23
    def add(effect, label, cam, items, ticks, **kw): S.setdefault(effect, []).append((label, cam, items, ticks, kw))
    far, fp = cam_out(3.6, 24, 1.9), cam_fp(0, 10)
    tocam = -24
    for lab, age, close, hp, ha in (("t3", 3, -1, -1, 0), ("t30", 30, -1, -1, 0), ("hit +1", 40, -1, 0, 1), ("hit +5", 44, -1, 0, 5), ("close +4", 60, 4, -1, 0)):
        add("ward_plate", lab, far, [("ward_plate", f"plates {seed} 0 {age} {close} {hp} {ha} nan", (0, 0, 0), {})], 1000 + age)
    add("ward_plate", "own view", fp, [("ward_plate", f"plates {seed} 0 30 -1 -1 0 0", (0, 0, 0), {})], 1030, dummy=())
    add("ward_plate", "own view, looking left", cam_fp(-60, 25), [("ward_plate", f"plates {seed} 0 30 -1 -1 0 -60", (0, 0, 0), {})], 1030, dummy=())
    dome = cam_out(8.5, 30, 3.4, (0, 1.4, 0))
    for lab, pr, ev in (("t6", 90, -1), ("t60", 255, -1), ("hit +2", 255, 2), ("hit +6", 255, 6)):
        add("ward_dome", lab, dome, [("ward_dome", f"shell {seed} 4 6 0.04 0.1 {pr} {ev} 0.5 0.35 0.79 0", (0, 0, 0), {})], 2000 + pr)
    add("ward_dome", "own view", cam_fp(20, 0), [("ward_dome", f"shell {seed} 4 6 0.04 0.1 255 -1 0 0 0 0", (0, 0, 0), {})], 2060, dummy=())
    add("ward_dome", "own view, 1.5 blocks from it", ((1.6, 1.62, 1.8), -40, 0), [("ward_dome", f"shell {seed} 4 6 0.04 0.1 255 -1 0 0 0 0", (0, 0, 0), {})], 2060, dummy=())
    for i, t in enumerate((3000, 3004, 3008, 3012)):
        add("aura_flame", f"loop +{i*4}", cam_out(3.8, 24, 1.8), [("aura_flame", f"aura {seed} 0 {0.5 if i==0 else 1} {tocam}", (0, 0, 0), {})], t, day=i % 2 == 0)
    add("aura_flame", "own view", cam_fp(0, 20), [("aura_flame", f"aura {seed} 0 1 nan", (0, 0, 0), {})], 3012, dummy=())
    rift = lambda op, s=seed: ("void_rift", f"facing 1.0 1.75 1 0 0 0 1 0 {op} {s} 16 28", (0, 1.9, 0), {})
    rc = cam_out(4.2, 180 + 14, 1.7, (0, 1.7, 0))
    for op, t in ((3, 4000), (8, 4004), (15, 4040)): add("void_rift", f"open {op}/15", rc, [rift(op)], t, dummy=((1.9, 0, 0.4),))
    add("void_rift", "seed 5", rc, [rift(15, 5)], 4080, dummy=((1.9, 0, 0.4),))
    add("void_rift", "seed 71, from the side", cam_out(3.6, 180 + 52, 1.7, (0, 1.7, 0)), [rift(15, 71)], 4080, dummy=(), day=False)
    up = cam_out(5.6, 24, 4.2, (0, 0.2, 0))
    pool = lambda op, s=seed, R=2.0: ("void_pool", f"ground {R} 0.3 0.4 0.02 {op} {s} {int(R*8)} 0", (0.3, 0, 0.4), {})
    for op, s in ((5, seed), (15, seed), (15, 5)): add("void_pool", f"open {op}/15 seed {s}", up, [pool(op, s)], 5000 + op, dummy=())
    add("void_pool", "own view", cam_fp(0, 48), [pool(15)], 5020, dummy=())
    sig = lambda pr, er=0, pay=0: ("ground_sigil", f"ground 2 0.3 0.4 0.02 {pr} {seed} {er} {pay}", (0.3, 0, 0.4), {})
    for lab, a in (("drawing 90/255", (90,)), ("drawn", (255,)), ("pays out", (255, 0, 1)), ("erasing", (255, 130))): add("ground_sigil", lab, up, [sig(*a)], 6000 + a[0], dummy=())
    add("ground_sigil", "own view", cam_fp(0, 45), [sig(255)], 6300, dummy=())
    zo = cam_out(9.5, 28, 6.0, (0, 0, 0))
    def zone(R, op, w, s=seed, sq=1): return [("zone_rim", f"ground {R + 0.5} 0 0 0.02 {op | w << 4} {s} {int(R*8) + 2} {sq}", (0, 0, 0), {}), ("zone_wall", f"blocks {s} {int(R*8) + 2} {sq} 0.9 {op}" if sq else f"wall {s} {R} 0.9 {op}", (0, 0, 0), {})]
    for lab, op, w in (("open 7/15", 7, 0), ("t60", 15, 0), ("warning 8/15", 15, 8), ("warning 15/15", 15, 15)): add("zone", lab, zo, zone(4, op, w), 7000 + op)
    add("zone", "own view", cam_fp(0, 22), zone(4, 15, 0), 7060, dummy=())
    add("zone", "seed 5, radius 2.5", cam_out(6.5, 28, 4.2, (0, 0, 0)), zone(2.5, 15, 0, 5), 7060)
    add("zone", "round edge", zo, zone(4, 15, 0, seed, 0), 7060)
    add("zone", "seed 2", zo, zone(4, 15, 0, 2), 7060); add("zone", "every block", zo, zone(4, 15, 0, seed, 2), 7060)
    R = 12
    def dom(sh, pr, ev=-1): return (sh, f"shell {seed} {R} 10 0.03 0.5 {pr} {ev} 0 0 0 1", (0, 0, 0), {"Radius": [R]} if sh == "domain_sky" else {})
    df = lambda sp, br=0: ("domain_floor", f"ground {R} 0 0 0.03 {sp} {seed} {R*8} {br}", (0, 0, 0), {})
    do = cam_out(27, 28, 9, (0, 4, 0))
    for lab, pr, ev in (("closing 120/255", 120, 0), ("closed", 255, 0), ("break +7", 255, 7), ("break +16", 255, 16)): add("domain", lab, do, [dom("domain_shell", pr, ev), df(255)], 8000 + pr, dummy=())
    add("domain", "inside, opening 110/255", cam_fp(20, 2), [dom("domain_sky", 110), df(110)], 8010, dummy=((-2, 0, 6),))
    add("domain", "inside", cam_fp(20, -4), [dom("domain_sky", 255), df(255)], 8060, dummy=((-2, 0, 6),))
    add("domain", "inside, at the sun", cam_fp(0, -12), [dom("domain_sky", 255), df(255)], 8060, dummy=((-1.5, 0, 6),))
    add("domain", "inside, away from it", cam_fp(200, -4), [dom("domain_sky", 255), df(255)], 8060, dummy=((2, 0, -6),))
    add("domain", "inside, looking up", cam_fp(20, -55), [dom("domain_sky", 255), df(255)], 8060, dummy=())
    add("domain", "inside, third person", cam_out(6, 150, 3.2, (0, 1.2, 0)), [dom("domain_sky", 255), df(255)], 8060)
    cc = cam_out(3.0, 24, 1.5, (0.4, 1.1, 0.3)); _, r, u = look(*cc)
    def core(st, rel=0, s=seed): return ("charge_core", "facing 1.5 1.5 " + " ".join("%f" % x for x in (*r, *u)) + f" {st} {s} 0 {rel}", (0.55, 1.0, 0.45), {})
    for st, rel, t in ((0, 0, 9000), (1, 0, 9017), (2, 0, 9031), (3, 0, 9044), (3, 0, 9047), (3, 3, 9050)): add("charge_core", f"stage {st}" + (f" release +{rel}" if rel else f" t{t-9000}"), cc, [core(st, rel)], t)
    def summon(rise, torn, op, dum): return ([pool(op, seed, 1.6)] if op else []) + [("summon_curtain", f"curtain {seed} 20 1 {rise} {torn}", (0.3, 0, 0.4), {})]
    for lab, a in (("t10", (0, 0, 15, 0)), ("t15", (5, 0, 15, 0)), ("t20", (11, 0, 15, 1)), ("t26", (15, 6, 10, 1))): add("summon", lab, cam_out(4.8, 24, 2.6, (0.3, 0.9, 0.4)), summon(*a), 9500 + a[0], dummy=((0.3, 0, 0.4),) if a[3] else ())
    def sh(png, col, line, origin=(0, 0, 0), kind=None): return (kind or f"sheet:{png}:{col}", line, origin, {"png": png})
    far2 = cam_out(3.8, 24, 1.8)
    add("fallback", "ward_plate", cam_out(3.6, 24, 1.9), [sh("ward_plate", 0, "plates 0 0 40 -1 -1 0 nan")], 0)
    add("fallback", "ward_dome", dome, [sh("ward_dome_side_r4", 0, "shell 23 4 6 0.04 0.1 255 -1 0 0 0 0", kind="side:4:255"), sh("ward_dome_top_r4", 0, "shell 23 4 6 0.04 0.1 255 -1 0 0 0 0", kind="lid:4:255")], 0)
    add("fallback", "aura_flame", far2, [sh("aura_flame", 2, f"aura 0 0 1 {tocam}")], 0)
    add("fallback", "void_rift", rc, [sh("void_rift", 4, "facing 1.0 1.75 1 0 0 0 1 0 15 5 16 28", (0, 1.9, 0))], 0, dummy=((1.9, 0, 0.4),))
    add("fallback", "ground_sigil", up, [sh("ground_sigil", 4, "ground 2 0.3 0.4 0.03 255 0 0 0", (0.3, 0, 0.4))], 0, dummy=())
    add("fallback", "zone_rim, zone_wall", zo, [sh("zone_rim_r4", 0, "ground 4.5 0 0 0.03 15 3 34 1", kind="rim:zone_rim_r4:0"), sh("zone_wall", 1, "blocks 3 34 1 0.9 15")], 0)
    add("fallback", "summon", cam_out(4.8, 24, 2.6, (0.3, 0.9, 0.4)), [sh("void_pool", 4, "ground 2 0.3 0.4 0.03 15 0 16 0", (0.3, 0, 0.4)), sh("summon_curtain", 2, "curtain 0 20 1 12 0", (0.3, 0, 0.4))], 0, dummy=((0.3, 0, 0.4),))
    add("fallback", "charge_core stage 3", cc, [("sheet:charge_core:1", core(3)[1], core(3)[2], {"png": "charge_core"})], 0)
    dl = lambda ev: f"shell 23 12 10 0.03 0.5 255 {ev} 0 0 0 1"
    fl_ = lambda sp: sh("domain_floor_r12", 0, f"ground 12.6 0 0 0.03 255 23 96 0 spread={sp}")
    for lab, ev, sp in (("domain, tick 20 of closing", 8, 230), ("domain", -1, 255)):
        add("fallback", lab, cam_fp(12, -6), [sh("domain_sky_side_r12", 0, dl(ev), kind="side:12:0"), sh("domain_sky_top_r12", 0, dl(ev), kind="lid:12:0"), fl_(sp)], 0, dummy=((-1.5, 0, 6),))
    add("fallback", "domain, outside", do, [sh("domain_shell_side_r12", 0, dl(-1), kind="side:12:0"), sh("domain_shell_top_r12", 0, dl(-1), kind="lid:12:0")], 0, dummy=())
    return S


class Flat:
    """Draws a mesh unrolled: every quad lands where its uv says. px pixels per texel."""
    def __init__(self, sc): self.sc = sc

    def draw(self, name, verts, u0, v0, wt, ht, ticks, px=1, extra=None):
        """u0, v0: uv (blocks) of the lower left corner. wt, ht: size in texels. Returns RGBA."""
        gl = self.sc.gl; W_, H_ = int(wt * px), int(ht * px)
        fbo = gl.framebuffer([gl.texture((W_, H_), 4)]); fbo.use(); fbo.clear(0, 0, 0, 0)
        gl.disable(moderngl.DEPTH_TEST); gl.disable(moderngl.CULL_FACE); gl.disable(moderngl.BLEND)
        p, uni, tex = self.sc.prog(name); wb, hb = wt / 16, ht / 16
        for k, val in {**uni, "GameTime": [ticks / 24000], **(extra or {})}.items():
            if k in p and not k.endswith("Mat"): p[k].value = val[0] if len(val) == 1 else tuple(val)
        proj = np.diag([2 / wb, 2 / hb, 0.01, 1]).astype("f4")          # eye 2.5 blocks in front of the middle
        p["ModelViewMat"].write(np.eye(4, dtype="f4").tobytes()); p["ProjMat"].write(proj.T.tobytes())
        raw = np.zeros(len(verts), dtype=[("p", "3f4"), ("t", "2f4"), ("c", "4u1")])
        raw["t"] = verts[:, 3:5]; raw["c"] = np.clip(verts[:, 5:], 0, 255)
        raw["p"] = np.stack([verts[:, 3] - u0 - wb / 2, verts[:, 4] - v0 - hb / 2, np.full(len(verts), -2.5)], 1)
        if tex: tex.use(0)
        idx = np.arange(len(verts)).reshape(-1, 4)[:, [0, 1, 2, 2, 3, 0]].astype("i4")
        gl.vertex_array(p, [(gl.buffer(raw.tobytes()), "3f 2f 4f1", "Position", "UV0", "Color")], gl.buffer(idx.tobytes())).render()
        return Image.frombytes("RGBA", (W_, H_), fbo.read(components=4)).transpose(Image.FLIP_TOP_BOTTOM)


def one_quad(u0, v0, w, h, r, g, b, a):
    """b = None: a height ramp, as on a shell."""
    return np.array([[0, 0, 0, u0 + x * w, v0 + y * h, r, g, int(200 * y) if b is None else b, a] for x, y in ((0, 0), (1, 0), (1, 1), (0, 1))], "f8")


def bake(root, out):
    """Fallback art for shader packs: the shader's own pictures, one pixel per texel, cells side by side."""
    fl = Flat(Scene(root)); seed = 0
    def sheet(name, cols, rows, cw, ch, cell):
        im = Image.new("RGBA", (cols * cw, rows * ch))
        for r in range(rows):
            for c in range(cols):
                got = cell(c, r)
                if got is not None: im.paste(got, (c * cw, r * ch))
        im.save(os.path.join(out, name + ".png")); print(name, im.size)
    quads = lambda line: meshes([line])[0].reshape(-1, 4, 9)
    plates = quads(f"p plates {seed} 0 40 -1 -1 0 nan")
    sheet("ward_plate", 1, len(plates), 32, 32, lambda c, r: fl.draw("ward_plate", plates[r], -1, -1, 32, 32, 40))
    aura = quads(f"a aura {seed} 0 1 0")
    sheet("aura_flame", 6, len(aura), 32, 48, lambda c, r: fl.draw("aura_flame", aura[r], -1, 0, 32, 48, 200 + 3 * c))
    phases = [(3, 0), (6, 0), (12, 0), (12, 4), (12, 6)]
    def curtain(c, r):
        q = one_quad(-1, 0, 2, 4, 0, 60 + 37 * r, (10, 8, 14, 9, 6)[r], (36, 30, 52, 39, 23)[r])
        rise, torn = min(15, phases[c][0] * 2), min(15, phases[c][1] * 2); q[:, 5] = rise | torn << 4
        return fl.draw("summon_curtain", q, -1, 0, 32, 64, 300 + 4 * c)
    sheet("summon_curtain", 5, 5, 32, 64, curtain)
    opens = (3, 6, 9, 12, 15, 15, 15, 15)
    sheet("void_rift", 8, 1, 32, 56, lambda c, r: fl.draw("void_rift", one_quad(-1, -1.75, 2, 3.5, opens[c], 5, 16, 28), -1, -1.75, 32, 56, 400 + 7 * c))
    sheet("void_pool", 8, 1, 64, 64, lambda c, r: fl.draw("void_pool", one_quad(-2, -2, 4, 4, opens[c], 23, 16, 0), -2, -2, 64, 64, 400 + 7 * c))
    draws = ((50, 0), (110, 0), (170, 0), (225, 0), (255, 0), (255, 90), (255, 150), (255, 200))
    sheet("ground_sigil", 8, 1, 64, 64, lambda c, r: fl.draw("ground_sigil", one_quad(-2, -2, 4, 4, draws[c][0], 23, draws[c][1], 0), -2, -2, 64, 64, 500 + 11 * c))
    for R in (3, 4, 5):          # radius 3.25, 4.25, 5.25: a whole number leaves single blocks sticking out
        n = 2 * R * 16 + 16
        sheet("zone_rim_r%d" % R, 2, 1, n, n, lambda c, r: fl.draw("zone_rim", one_quad(-n / 32, -n / 32, n / 16, n / 16, 15 | (9 << 4 if c else 0), 0, R * 8 + 2, 1), -n / 32, -n / 32, n, n, 604))
    sheet("zone_wall", 4, 4, 16, 16, lambda c, r: fl.draw("zone_wall", one_quad(-.5, 0, 1, 1, 15, 31 * r + 7, 8, (14, 8, 11, 6)[r]), -.5, 0, 16, 16, 700 + 9 * c))
    sheet("charge_core", 4, 4, 48, 48, lambda c, r: fl.draw("charge_core", one_quad(-1.5, -1.5, 3, 3, r, 23, 0, 0), -1.5, -1.5, 48, 48, 800 + 4 * c))
    sheet("domain_floor_r12", 1, 1, 384, 384, lambda c, r: fl.draw("domain_floor", one_quad(-12, -12, 24, 24, 255, 23, 96, 0), -12, -12, 384, 384, 900))
    q = math.pi; dome = meshes(["s shell 23 4 6 0.04 0.1 255 -1 0 0 0 0"])[0]
    fl.draw("ward_dome", dome[dome[:, 3] < 200], -q, 0, 402, 50, 900).save(os.path.join(out, "ward_dome_side_r4.png"))
    fl.draw("ward_dome", dome[dome[:, 3] > 200], 256 - q, -q, 101, 101, 900).save(os.path.join(out, "ward_dome_top_r4.png"))
    R = 12; q = math.pi / 4 * R
    shell = meshes([f"s shell 23 {R} 10 0.03 0.5 255 -1 0 0 0 1"])[0]
    side = shell[shell[:, 3] < 200]; top = shell[shell[:, 3] > 200]
    for n in ("domain_sky", "domain_shell"):
        ex = {"Radius": [R]} if n == "domain_sky" else {}
        fl.draw(n, side, -q, 0, 1206, 151, 900, extra=ex).save(os.path.join(out, n + "_side_r12.png"))
        fl.draw(n, top, 256 - q, -q, 302, 302, 900, extra=ex).save(os.path.join(out, n + "_top_r12.png"))


def animate(root, out):
    """One GIF, six effects, one frame per tick. The timing is the one in the recipes."""
    global W, H
    W, H = 320, 220; sc = Scene(root); T = 64; seed = 23
    up = lambda t, a, n, top=15: max(0, min(top, int(top * (t - a) / n)))
    side = cam_out(4.2, 180 + 14, 1.7, (0, 1.7, 0))
    def plate(t): return [("ward_plate", f"plates {seed} 0 {t} {t - 52 if t >= 52 else -1} {0 if t >= 26 else -1} {t - 26} nan", (0, 0, 0), {})]
    def aura(t): return [("aura_flame", f"aura {seed} 0 {min(1, t / 6) if t < 56 else (64 - t) / 8} -24", (0, 0, 0), {})]
    def rift(t): return [("void_rift", f"facing 1.0 1.75 1 0 0 0 1 0 {min(up(t, 2, 12), 15 - up(t, 52, 10))} 5 16 28", (0, 1.9, 0), {})]
    def summon(t): return [("void_pool", f"ground 1.6 0.3 0.4 0.02 {min(up(t, 0, 10), 15 - up(t, 40, 10))} {seed} 13 0", (0.3, 0, 0.4), {}), ("summon_curtain", f"curtain {seed} 20 1 {max(0, t - 10)} {max(0, t - 22)}", (0.3, 0, 0.4), {})]
    def zone(t):
        o = up(t, 0, 9); return [("zone_rim", f"ground 4.5 0 0 0.02 {o | up(t, 36, 24) << 4} {seed} 34 1", (0, 0, 0), {}), ("zone_wall", f"blocks {seed} 34 1 0.9 {o}", (0, 0, 0), {})]
    def domain(t): return [("domain_sky", f"shell {seed} 12 10 0.03 0.5 {up(t, 8, 24, 255)} {t - 48 if t >= 48 else -1} 0 0 0 1", (0, 0, 0), {"Radius": [12]}), ("domain_floor", f"ground 12 0 0 0.03 {up(t, 0, 20, 255)} {seed} 96 {up(t, 54, 10)}", (0, 0, 0), {})]
    views = [(plate, cam_out(3.6, 24, 1.9), ((0, 0, 0),)), (aura, cam_out(3.8, 24, 1.8), ((0, 0, 0),)), (rift, side, ((1.9, 0, .4),)),
             (summon, cam_out(4.8, 24, 2.6, (.3, .9, .4)), ((.3, 0, .4),)), (zone, cam_out(9.5, 28, 6.0, (0, 0, 0)), ((0, 0, 0),)), (domain, cam_fp(12, -6), ((-1.5, 0, 6),))]
    plan = [[f(t) for f, _, _ in views] for t in range(T)]
    got = iter(meshes([f"{n} {line}" for fr in plan for v in fr for n, line, _, _ in v])); frames = []
    for t, fr in enumerate(plan):
        im = Image.new("RGB", (3 * W, 2 * H))
        for i, items in enumerate(fr):
            who = views[i][2] if views[i][0] is not summon or t >= 18 else ()
            im.paste(sc.shot(*views[i][1], [(n, next(got), o, x) for n, _, o, x in items], 5000 + t, dummy=who), (i % 3 * W, i // 3 * H))
        frames.append(im)
    pal = frames[30].quantize(128, dither=0)
    fr = [f.quantize(palette=pal, dither=0) for f in frames]
    fr[0].save(os.path.join(out, "zone_effects.gif"), save_all=True, append_images=fr[1:], duration=50, loop=0)
    frames[34].save(os.path.join(out, "zone_effects_t34.png"))


def main():
    if sys.argv[1] in ("--bake", "--gif"):
        os.makedirs(sys.argv[3], exist_ok=True)
        return {"--bake": bake, "--gif": animate}[sys.argv[1]](sys.argv[2], sys.argv[3])
    root, out, want = sys.argv[1], sys.argv[2], sys.argv[3:]
    os.makedirs(out, exist_ok=True)
    S = build(); sc = Scene(root)
    flat = [(e, it) for e, shots in S.items() if not want or e in want for s in shots for it in s[2]]
    got = iter(meshes([f"{it[0]} {it[1]}" for e, it in flat]))
    for e, shots in S.items():
        if want and e not in want: continue
        ims = []
        for label, cam, items, ticks, kw in shots:
            im = sc.shot(*cam, [(n, next(got), o, x) for n, _, o, x in items], ticks, **kw)
            d = ImageDraw.Draw(im); d.rectangle((0, 0, 8 + 6.2 * len(label), 14), fill=(20, 20, 24)); d.text((4, 1), label, fill=(240, 240, 230)); ims.append(im)
        cols = 2 if len(ims) <= 4 else 3; rows = -(-len(ims) // cols)
        sheet = Image.new("RGB", (cols * (W + 6), rows * (H + 6)), (30, 30, 34))
        for i, im in enumerate(ims): sheet.paste(im, (i % cols * (W + 6), i // cols * (H + 6)))
        sheet.save(os.path.join(out, e + ".png")); print(e, len(ims))


if __name__ == "__main__":
    main()
