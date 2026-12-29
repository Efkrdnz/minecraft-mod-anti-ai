#!/usr/bin/env python3
"""mcglsl.py - shared code for shader_check.py, shader_preview.py and style_lint.py.

Loads Minecraft core shader programs (the 1.17 to 1.21.1 JSON format), resolves
#moj_import, fills in the vanilla files that are not shipped here with own stand-ins,
compiles with the machine's OpenGL driver and draws frames off screen.

Python 3.8+. Needs: pip install moderngl numpy pillow
"""
import ast
import glob
import json
import math
import os
import random
import re
import shutil
import subprocess
import sys

MC_VERSIONS = ("1.20.1", "1.21.1")
HERE = os.path.dirname(os.path.abspath(__file__))


INCLUDE_DIRS = []        # extra folders for #moj_import, from --include


class ShaderError(Exception):
    pass


# ---------------------------------------------------------------- stand-ins
# Same function names and arguments as the vanilla include files, own bodies.
FOG = """
vec4 linear_fog(vec4 c, float d, float s, float e, vec4 fc) {
    float k = d <= s ? 0.0 : (d < e ? smoothstep(s, e, d) : 1.0);
    return vec4(mix(c.rgb, fc.rgb, k * fc.a), c.a);
}
float linear_fog_fade(float d, float s, float e) {
    return d <= s ? 1.0 : (d >= e ? 0.0 : smoothstep(e, s, d));
}
"""
FOG_DISTANCE = {
    "1.20.1": """
float fog_distance(mat4 mv, vec3 p, int shape) {
    if (shape == 0) return length((mv * vec4(p, 1.0)).xyz);
    return max(length((mv * vec4(p.x, 0.0, p.z, 1.0)).xyz), length((mv * vec4(0.0, p.y, 0.0, 1.0)).xyz));
}
""",
    "1.21.1": """
float fog_distance(vec3 p, int shape) {
    if (shape == 0) return length(p);
    return max(length(p.xz), abs(p.y));
}
""",
}
LIGHT = """
vec4 minecraft_mix_light(vec3 a, vec3 b, vec3 n, vec4 c) {
    float k = min(1.0, (max(0.0, dot(a, n)) + max(0.0, dot(b, n))) * 0.6 + 0.4);
    return vec4(c.rgb * k, c.a);
}
vec4 minecraft_sample_lightmap(sampler2D lm, ivec2 uv) {
    return texture(lm, clamp(uv / 256.0, vec2(0.5 / 16.0), vec2(15.5 / 16.0)));
}
"""
MATRIX = """
mat2 mat2_rotate_z(float r) { return mat2(cos(r), -sin(r), sin(r), cos(r)); }
"""
PROJECTION = """
vec4 projection_from_position(vec4 p) {
    vec4 h = p * 0.5;
    return vec4(h.x + h.w, h.y + h.w, p.zw);
}
"""


def vanilla_include(name, mc):
    return {"fog.glsl": FOG + FOG_DISTANCE[mc], "light.glsl": LIGHT,
            "matrix.glsl": MATRIX, "projection.glsl": PROJECTION}.get(name)


# uniforms the game sets by itself; name -> (json type, count)
GAME_UNIFORMS = {
    "ModelViewMat": ("matrix4x4", 16), "ProjMat": ("matrix4x4", 16), "TextureMat": ("matrix4x4", 16),
    "IViewRotMat": ("matrix3x3", 9), "ColorModulator": ("float", 4), "Light0_Direction": ("float", 3),
    "Light1_Direction": ("float", 3), "GlintAlpha": ("float", 1), "FogStart": ("float", 1),
    "FogEnd": ("float", 1), "FogColor": ("float", 4), "FogShape": ("int", 1), "LineWidth": ("float", 1),
    "ScreenSize": ("float", 2), "GameTime": ("float", 1), "ChunkOffset": ("float", 3),
}
# set by the post chain for its programs
POST_UNIFORMS = {"ProjMat", "InSize", "OutSize", "Time", "ScreenSize"}
ATTRIBUTES = {"Position", "Color", "UV0", "UV1", "UV2", "Normal"}
GLSL_COMPONENTS = {"float": 1, "int": 1, "vec2": 2, "vec3": 3, "vec4": 4, "ivec2": 2, "ivec3": 3,
                   "ivec4": 4, "mat2": 4, "mat3": 9, "mat4": 16}
BLEND_NAMES = {"alpha": ("srcalpha", "1-srcalpha", "one", "1-srcalpha"),
               "additive": ("srcalpha", "one", "one", "zero"),
               "additive_one": ("one", "one", "one", "one"),
               "none": None}


# ---------------------------------------------------------------- loading
def read(path):
    with open(path, encoding="utf-8-sig") as f:
        return f.read()


def assets_root(path):
    """Nearest .../assets above path, or None."""
    p = os.path.abspath(path)
    while os.path.dirname(p) != p:
        if os.path.basename(p) == "assets":
            return p
        p = os.path.dirname(p)
    return None


def find_file(ref, ext, base, kinds):
    """'ns:name' -> path. Looks in the assets tree, then beside the JSON file."""
    ns, _, name = ref.rpartition(":")
    name = name or ref
    root = assets_root(base)
    tries = []
    if root:
        for kind in kinds:
            tries.append(os.path.join(root, ns or "minecraft", "shaders", kind, name + ext))
    here = os.path.dirname(os.path.abspath(base))
    leaf = os.path.basename(name) + ext
    for d in (here, os.path.join(here, "include"), os.path.join(here, "..", "include"),
              os.path.join(here, "..", "core"), os.path.join(here, "..", "program"), os.path.join(here, "..")):
        tries.append(os.path.join(d, leaf))
    for t in tries:
        if os.path.isfile(t):
            return os.path.normpath(t)
    return None


IMPORT = re.compile(r'^[ \t]*#moj_import[ \t]*(?:<([^>]+)>|"([^"]+)")[^\n]*$', re.M)


def search_includes(name):
    """An import that lives in another folder, for example a shared library of another mod module."""
    leaf = name.split(":")[-1].split("/")[-1]
    for root in INCLUDE_DIRS:
        for d, dirs, files in os.walk(root):
            dirs.sort()
            if leaf in files:
                return os.path.join(d, leaf)
    return None


def resolve_imports(text, path, mc, notes, seen=None):
    seen = set() if seen is None else seen

    def sub(m):
        name = (m.group(1) or m.group(2)).strip()
        if name in seen:
            return ""
        seen.add(name)
        found = find_file(name, "", path, ("include", "core", "program")) or search_includes(name)
        if found:
            body = re.sub(r"(?m)^\s*#version.*$", "", read(found))
            return resolve_imports(body, found, mc, notes, seen)
        if ":" not in name or name.startswith("minecraft:"):
            body = vanilla_include(name.split(":")[-1], mc)
            if body is not None:
                return body
        raise ShaderError("%s: #moj_import %s not found" % (os.path.basename(path), name))

    return IMPORT.sub(sub, text)


def strip_comments(src):
    src = re.sub(r"/\*.*?\*/", lambda m: "\n" * m.group(0).count("\n"), src, flags=re.S)
    return re.sub(r"//[^\n]*", "", src)


def declared(src, kind):
    """{name: type} for 'uniform' / 'in' / 'out' declarations at the top level."""
    out = {}
    text = strip_comments(src)
    pat = r"(?m)^\s*(?:layout\s*\([^)]*\)\s*)?(?:flat\s+|smooth\s+|noperspective\s+|centroid\s+)*%s\s+" \
          r"(?:lowp\s+|mediump\s+|highp\s+)?(\w+)\s+([^;(){}]+);" % kind
    for m in re.finditer(pat, text):
        for name in m.group(2).split(","):
            out[re.split(r"[=\[]", name)[0].strip()] = m.group(1)
    return out


VERT_KNOWN = {  # fragment input -> how a vanilla vertex shader fills it
    "texCoord0": "UV0", "texCoord": "UV0", "uv": "UV0", "vUv": "UV0", "texCoord1": "UV0", "texCoord2": "UV0",
    "vertexColor": "Color * ColorModulator", "lightMapColor": "vec4(1.0)", "overlayColor": "vec4(1.0)",
    "vertexDistance": "length((ModelViewMat * vec4(Position, 1.0)).xyz)",
    "normal": "ProjMat * ModelViewMat * vec4(Normal, 0.0)", "oneTexel": "vec2(1.0) / InSize",
}
ZERO = {"float": "0.0", "int": "0", "vec2": "vec2(0.0)", "vec3": "vec3(0.0)", "vec4": "vec4(0.0)"}


def stand_in_vertex(frag_src, post, notes):
    """A vertex shader that feeds every input the fragment shader asks for."""
    head = "#version 150\n"
    body = []
    outs = declared(frag_src, "in")
    flat = set(re.findall(r"\bflat\s+in\s+\w+\s+(\w+)", strip_comments(frag_src)))
    if post:
        head += "in vec4 Position;\nuniform mat4 ProjMat;\nuniform vec2 InSize;\nuniform vec2 OutSize;\n"
        body += ["vec4 o = ProjMat * vec4(Position.xy, 0.0, 1.0);",
                 "gl_Position = vec4(o.xy, 0.2, 1.0);"]
    else:
        head += "in vec3 Position;\nin vec2 UV0;\nin vec4 Color;\nin vec3 Normal;\n" \
                "uniform mat4 ModelViewMat;\nuniform mat4 ProjMat;\nuniform vec4 ColorModulator;\n"
        body += ["gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);"]
    for name, typ in outs.items():
        head += "%sout %s %s;\n" % ("flat " if name in flat else "", typ, name)
        expr = "Position.xy / OutSize" if post and name.lower().startswith(("texcoord", "uv")) else VERT_KNOWN.get(name)
        if expr is None:
            notes.append("stand-in vertex shader sets '%s' to zero (no rule for it)" % name)
            expr = ZERO.get(typ, typ + "(0)")
        if name == "vertexColor":
            expr = "Color"
        if typ == "vec3" and name == "normal":
            expr = "Normal"
        body.append("%s = %s;" % (name, expr))
    return head + "void main() {\n    " + "\n    ".join(body) + "\n}\n"


def lent_settings(name):
    """NAME.preview.json in the assets of this skill or of a skill beside it, or None."""
    here = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    tail = os.path.join("assets", "*", "shaders", "core", name + ".preview.json")
    found = glob.glob(os.path.join(here, tail)) or sorted(glob.glob(os.path.join(os.path.dirname(here), "*", tail)))
    return found[0] if found else None


class Program:
    """One shader program: sources with imports resolved, JSON data, preview settings."""

    def __init__(self, path, mc="1.21.1"):
        self.path = os.path.abspath(path)
        self.mc = mc
        self.notes = []
        self.json = None
        self.vert_is_stand_in = False
        stem, ext = os.path.splitext(self.path)
        if ext == ".json":
            try:
                self.json = json.loads(read(self.path))
            except ValueError as e:
                raise ShaderError("%s: not valid JSON: %s" % (os.path.basename(path), e))
            for key in ("vertex", "fragment"):
                if not isinstance(self.json.get(key), str):
                    raise ShaderError("%s: no \"%s\" entry" % (os.path.basename(path), key))
            self.fsh = find_file(self.json["fragment"], ".fsh", self.path, ("core", "program"))
            self.vsh = find_file(self.json["vertex"], ".vsh", self.path, ("core", "program"))
            if not self.fsh:
                raise ShaderError("fragment shader '%s' not found" % self.json["fragment"])
        elif ext == ".fsh":
            self.fsh = self.path
            self.vsh = stem + ".vsh" if os.path.isfile(stem + ".vsh") else None
            if os.path.isfile(stem + ".json"):
                raise ShaderError("pass the .json file instead: %s.json" % os.path.basename(stem))
        else:
            raise ShaderError("expected a program .json or a .fsh file: %s" % path)
        self.name = os.path.splitext(os.path.basename(self.path))[0]
        self.fsrc_raw = read(self.fsh)
        self.fsrc = resolve_imports(self.fsrc_raw, self.fsh, mc, self.notes)
        inputs = declared(self.fsrc, "in")
        uniforms = declared(self.fsrc, "uniform")
        parts = self.path.replace("\\", "/").split("/")
        # a core shader that reads a copy of the screen: full-screen (clip space) or on a quad in the world
        self.on_quad = "SceneSampler" in uniforms and self.vsh is not None and "ViewProj" in read(self.vsh)
        self.clip = "SceneSampler" in uniforms and not self.on_quad
        self.post = "program" in parts[:-1] or "DiffuseSampler" in uniforms or "InSize" in uniforms or self.clip
        if self.vsh:
            self.vsrc_raw = read(self.vsh)
            self.vsrc = resolve_imports(self.vsrc_raw, self.vsh, mc, self.notes)
        else:
            if self.json and ":" in self.json["vertex"] and not self.json["vertex"].startswith("minecraft:"):
                raise ShaderError("vertex shader '%s' not found" % self.json["vertex"])
            self.vert_is_stand_in = True
            self.vsrc_raw = self.vsrc = stand_in_vertex(self.fsrc, self.post, self.notes)
            if self.json:
                self.notes.append("vertex '%s' is a vanilla file: used a stand-in" % self.json["vertex"])
        self.inputs = inputs
        self.settings = {}
        self.lent_dir = None
        for side in (stem + ".preview.json", os.path.join(os.path.dirname(self.fsh), self.name + ".preview.json")):
            if os.path.isfile(side):
                try:
                    self.settings = json.loads(read(side))
                except ValueError as e:
                    raise ShaderError("%s: not valid JSON: %s" % (os.path.basename(side), e))
                self.settings_dir = os.path.dirname(side)
                break
        else:
            self.settings_dir = os.path.dirname(self.path)
            lent = lent_settings(self.name)                 # a mod leaves *.preview.json out: use the skill's copy
            if lent:
                self.lent_dir = os.path.dirname(lent)
                self.settings = json.loads(read(lent))      # its textures come from the mod's own folder first
                self.notes.append("preview settings from %s" % os.path.relpath(lent))

    def beside(self, path):
        """A file named in the preview settings: next to the program, else next to the skill's settings file."""
        own = os.path.join(self.settings_dir, path)
        if not os.path.isfile(own) and self.lent_dir:
            return os.path.join(self.lent_dir, path)
        return own

    def json_uniforms(self):
        return {u.get("name"): u for u in (self.json or {}).get("uniforms", []) if isinstance(u, dict)}

    def json_samplers(self):
        return [s.get("name") for s in (self.json or {}).get("samplers", []) if isinstance(s, dict)]


# ---------------------------------------------------------------- small expressions
FUNCS = {"sin": math.sin, "cos": math.cos, "floor": math.floor, "ceil": math.ceil, "abs": abs, "min": min,
         "max": max, "sqrt": math.sqrt, "round": round, "clamp": lambda x, a, b: max(a, min(b, x)),
         "step": lambda e, x: 0.0 if x < e else 1.0, "mix": lambda a, b, k: a + (b - a) * k,
         "steps": lambda x, n: math.floor(x * n) / n}


def evaluate(expr, names):
    """Number, list, or arithmetic text using t, p and FUNCS. No attribute access, no builtins."""
    if isinstance(expr, (int, float)):
        return [float(expr)]
    if isinstance(expr, list):
        return [v for e in expr for v in evaluate(e, names)]

    def go(n):
        if isinstance(n, ast.Expression):
            return go(n.body)
        if isinstance(n, ast.Constant) and isinstance(n.value, (int, float)):
            return n.value
        if isinstance(n, ast.Name) and n.id in names:
            return names[n.id]
        if isinstance(n, ast.UnaryOp) and isinstance(n.op, (ast.USub, ast.UAdd)):
            return -go(n.operand) if isinstance(n.op, ast.USub) else go(n.operand)
        if isinstance(n, ast.BinOp):
            a, b = go(n.left), go(n.right)
            ops = {ast.Add: lambda: a + b, ast.Sub: lambda: a - b, ast.Mult: lambda: a * b,
                   ast.Div: lambda: a / b, ast.Mod: lambda: a % b, ast.FloorDiv: lambda: a // b,
                   ast.Pow: lambda: a ** b}
            if type(n.op) in ops:
                return ops[type(n.op)]()
        if isinstance(n, ast.Call) and isinstance(n.func, ast.Name) and n.func.id in FUNCS and not n.keywords:
            return FUNCS[n.func.id](*[go(a) for a in n.args])
        if isinstance(n, (ast.List, ast.Tuple)):
            return [go(e) for e in n.elts]
        raise ShaderError("cannot read expression: %s" % expr)

    try:
        v = go(ast.parse(str(expr).strip(), mode="eval"))
    except SyntaxError:
        raise ShaderError("cannot read expression: %s" % expr)
    return [float(x) for x in v] if isinstance(v, list) else [float(v)]


# ---------------------------------------------------------------- OpenGL
_ctx = None


def context():
    """Off-screen OpenGL 3.3 context. Uses a virtual display on a Linux box without a screen."""
    global _ctx
    if _ctx is not None:
        return _ctx
    try:
        import moderngl
    except ImportError:
        raise ShaderError("moderngl is missing. Run: python -m pip install moderngl numpy pillow")
    errors = []
    for kw in ({}, {"backend": "egl"}) if sys.platform.startswith("linux") else ({},):
        try:
            _ctx = moderngl.create_context(standalone=True, require=330, **kw)
            return _ctx
        except Exception as e:
            errors.append(str(e))
    if sys.platform.startswith("linux") and shutil.which("xvfb-run") and not os.environ.get("MCGLSL_XVFB"):
        env = dict(os.environ, MCGLSL_XVFB="1")
        sys.stdout.flush()
        sys.exit(subprocess.call(["xvfb-run", "-a", sys.executable] + sys.argv, env=env))
    raise ShaderError("no OpenGL 3.3 context: " + "; ".join(errors))


def compile_program(prog):
    ctx = context()
    try:
        return ctx.program(vertex_shader=prog.vsrc, fragment_shader=prog.fsrc)
    except Exception as e:
        raise ShaderError(str(e).strip())


def ident(n):
    import numpy as np
    return np.eye(n, dtype="f4")


def ortho(l, r, b, t, n, f):
    import numpy as np
    m = np.eye(4, dtype="f4")
    m[0, 0], m[1, 1], m[2, 2] = 2 / (r - l), 2 / (t - b), -2 / (f - n)
    m[0, 3], m[1, 3], m[2, 3] = -(r + l) / (r - l), -(t + b) / (t - b), -(f + n) / (f - n)
    return m


def perspective(fov, aspect, n, f):
    import numpy as np
    k = 1 / math.tan(math.radians(fov) / 2)
    m = np.zeros((4, 4), "f4")
    m[0, 0], m[1, 1] = k / aspect, k
    m[2, 2], m[2, 3], m[3, 2] = (f + n) / (n - f), 2 * f * n / (n - f), -1
    return m


def rotation(yaw, pitch):
    """World -> view rotation, camera looks along -Z at yaw 0. Degrees, pitch down is positive."""
    import numpy as np
    y, p = math.radians(yaw), math.radians(pitch)
    ry = np.array([[math.cos(y), 0, math.sin(y)], [0, 1, 0], [-math.sin(y), 0, math.cos(y)]], "f4")
    rx = np.array([[1, 0, 0], [0, math.cos(p), -math.sin(p)], [0, math.sin(p), math.cos(p)]], "f4")
    return rx @ ry


def mat4(m3):
    m = ident(4)
    m[:3, :3] = m3
    return m


# ---------------------------------------------------------------- meshes
def quad(a, b, c, d, uv=((0, 0), (0, 1), (1, 1), (1, 0)), n=(0, 0, 1)):
    """Corners: top left, bottom left, bottom right, top right."""
    return [(a, uv[0], n), (b, uv[1], n), (c, uv[2], n), (d, uv[3], n)]


def mesh(kind, w, h, cam_rot=None):
    """List of quads around the origin: [(pos, uv, normal) x 4]. Unit: blocks."""
    x, y = w / 2, h / 2
    flat = quad((-x, y, 0), (-x, -y, 0), (x, -y, 0), (x, y, 0))
    if kind in ("quad", "wall"):
        return [flat]
    if kind == "billboard":
        if cam_rot is None:
            return [flat]
        inv = cam_rot.T
        return [[(tuple(inv @ list(p)), uv, tuple(inv[:, 2])) for p, uv, _ in flat]]
    if kind == "ground":
        return [quad((-x, 0, -y), (-x, 0, y), (x, 0, y), (x, 0, -y), n=(0, 1, 0))]
    if kind == "beam":     # along X, w = thickness, h = length, V runs along the beam
        uv = ((0, 0), (1, 0), (1, 1), (0, 1))
        return [quad((-y, x, 0), (-y, -x, 0), (y, -x, 0), (y, x, 0), uv),
                quad((-y, 0, x), (-y, 0, -x), (y, 0, -x), (y, 0, x), uv, (0, 1, 0))]
    if kind == "cross":
        k = x * math.sqrt(0.5)
        return [quad((-k, y, -k), (-k, -y, -k), (k, -y, k), (k, y, k)),
                quad((-k, y, k), (-k, -y, k), (k, -y, -k), (k, y, -k))]
    if kind == "box":
        out = []
        for ax, az in ((0, 1), (1, 0), (0, -1), (-1, 0)):
            r = (az, -ax)
            c = lambda s, v: (ax * x + r[0] * s * x, v * y, az * x + r[1] * s * x)
            out.append(quad(c(-1, 1), c(-1, -1), c(1, -1), c(1, 1), n=(ax, 0, az)))
        out.append(quad((-x, y, -x), (-x, y, x), (x, y, x), (x, y, -x), n=(0, 1, 0)))
        return out
    if kind in ("cylinder", "sphere"):
        out, sides, rows = [], 16, 1 if kind == "cylinder" else 8

        def at(i, j):
            a, v = 2 * math.pi * i / sides, j / rows
            if kind == "cylinder":
                p, n = (x * math.sin(a), y - h * v, x * math.cos(a)), (math.sin(a), 0, math.cos(a))
            else:
                b = math.pi * v
                n = (math.sin(b) * math.sin(a), math.cos(b), math.sin(b) * math.cos(a))
                p = (x * n[0], y * n[1], x * n[2])
            return p, (i / sides, v), n
        for i in range(sides):
            for j in range(rows):
                out.append([at(i, j), at(i, j + 1), at(i + 1, j + 1), at(i + 1, j)])
        return out
    if kind == "ribbon":   # uneven sword arc: w = reach, h = band width, U along the arc
        out, n = [], 14

        def edge(i, outer):
            k = i / n
            a = math.radians(-75 + 165 * k)
            r = w / 2 - (0 if outer else h * math.sin(math.pi * min(1, 0.15 + k)) * 0.9)
            return (r * math.sin(a), 0.35 * (k - 0.4), r * math.cos(a)), (k, 0 if outer else 1), (0, 1, 0)
        for i in range(n):
            out.append([edge(i, True), edge(i, False), edge(i + 1, False), edge(i + 1, True)])
        return out
    if os.path.isfile(kind):
        # [{"pos": [[x,y,z] x4], "uv": [[u,v] x4]}, ...] corners: top left, bottom left, bottom right, top right
        out = []
        for q in json.loads(read(kind)):
            out.append([(tuple(p), tuple(uv), (0, 0, 1)) for p, uv in zip(q["pos"], q["uv"])])
        return out
    raise ShaderError("unknown mesh '%s'" % kind)


MESHES = ("quad", "billboard", "wall", "ground", "beam", "cross", "box", "cylinder", "sphere", "ribbon")


# ---------------------------------------------------------------- textures
def noise_tile(base, spread, seed):
    """16x16 block texture made from a few shades, so the scene has real texels in it."""
    from PIL import Image
    rng = random.Random(seed)
    im = Image.new("RGBA", (16, 16))
    shades = [tuple(max(0, min(255, c + d)) for c in base) + (255,) for d in spread]
    im.putdata([rng.choice(shades) for _ in range(256)])
    return im


def to_texture(im, repeat=True):
    ctx = context()
    im = im.convert("RGBA")
    tex = ctx.texture(im.size, 4, im.tobytes())
    tex.filter = (ctx.NEAREST, ctx.NEAREST)
    tex.repeat_x = tex.repeat_y = repeat
    return tex


FACTORS = {"zero": 0, "one": 1, "0": 0, "1": 1, "srccolor": 0x0300, "1-srccolor": 0x0301, "srcalpha": 0x0302,
           "1-srcalpha": 0x0303, "dstalpha": 0x0304, "1-dstalpha": 0x0305, "dstcolor": 0x0306, "1-dstcolor": 0x0307}


def blend_factors(spec):
    """'alpha' / 'additive' / 'none' or the "blend" object of a program JSON -> 4 GL factors or None."""
    if isinstance(spec, dict):
        def f(key, default):
            return re.sub(r"[ _]", "", str(spec.get(key, default)).lower()).replace("oneminus", "1-")
        a, b = f("srcrgb", "one"), f("dstrgb", "zero")
        names = (a, b, f("srcalpha", a), f("dstalpha", b))
    else:
        if spec not in BLEND_NAMES:
            raise ShaderError("unknown blend '%s'" % spec)
        names = BLEND_NAMES[spec]
    if names is None or names == ("one", "zero", "one", "zero"):
        return None
    try:
        return tuple(FACTORS[n] for n in names)
    except KeyError as e:
        raise ShaderError("unknown blend factor %s" % e)


# ---------------------------------------------------------------- drawing
class Effect:
    """A compiled program with its preview settings, ready to draw at any tick."""

    def __init__(self, prog, overrides=None):
        self.prog = prog
        s = dict(prog.settings)
        for k, v in (overrides or {}).items():
            if v is not None:
                if k in ("uniforms", "textures"):
                    v = dict(s.get(k, {}), **v)
                s[k] = v
        self.s = s
        self.ticks = int(s.get("ticks", 20))
        self.size = [float(v) for v in s.get("quad", [2, 2])]
        self.texels = float(s.get("texels", 16))
        # a post effect covers a 640x360 screen; its default "texel" is 4 screen pixels
        self.grid = [int(v) for v in s["grid"]] if "grid" in s else [160, 90] if prog.post else \
            [max(1, int(round(v * self.texels))) for v in self.size]
        spec = s.get("blend")
        if spec is None:
            spec = (prog.json or {}).get("blend", "alpha")
            if isinstance(spec, dict) and set(spec) <= {"func"}:
                spec = "alpha"
        self.blend = blend_factors(spec)
        self.gl = compile_program(prog)
        self.samplers = [n for n, t in {**declared(prog.vsrc, "uniform"), **declared(prog.fsrc, "uniform")}.items()
                         if t == "sampler2D" and n in self.gl]
        self.tex = {}
        for name, path in s.get("textures", {}).items():
            from PIL import Image
            full = prog.beside(path)
            if not os.path.isfile(full):
                raise ShaderError("texture for %s not found: %s" % (name, path))
            self.tex[name] = to_texture(Image.open(full))
        self.missing = [n for n in self.samplers if n not in self.tex
                        and n not in ("Sampler1", "Sampler2", "DiffuseSampler", "DiffuseDepthSampler", "MainDepthSampler", "SceneSampler", "SceneDepthSampler")]
        self._white = self._grey = None

    def white(self):
        if self._white is None:
            from PIL import Image
            self._white = to_texture(Image.new("RGBA", (16, 16), (255, 255, 255, 255)))
        return self._white

    def names(self, t):
        return {"t": float(t), "p": min(1.0, t / float(self.ticks)), "T": float(self.ticks), "pi": math.pi,
                "seed": float(self.s.get("seed", 7))}

    def uniform_values(self, t, extra):
        base = float(self.s.get("start_tick", 1000))
        v = {"ColorModulator": [1, 1, 1, 1], "Light0_Direction": [0.16, 0.81, -0.56],
             "Light1_Direction": [-0.16, 0.81, 0.56], "GlintAlpha": [1], "FogStart": [48], "FogEnd": [64],
             "FogColor": [0.75, 0.85, 1, 0], "FogShape": [0], "LineWidth": [1], "ScreenSize": [640, 360],
             "GameTime": [((base + t) % 24000) / 24000.0], "ChunkOffset": [0, 0, 0],
             "Time": [(t % 20) / 20.0], "InSize": [640, 360], "OutSize": [640, 360]}
        for name, u in self.prog.json_uniforms().items():
            if name not in v and isinstance(u.get("values"), list):
                v[name] = [float(x) for x in u["values"]]
        v.update(extra)
        names = self.names(t)
        for name, expr in self.s.get("uniforms", {}).items():
            v[name] = evaluate(expr, names)
        return v

    def draw(self, target, quads, mats, t, tint=(1, 1, 1, 1), inputs=None, blend=True, extra=None):
        import numpy as np
        ctx = context()
        vals = self.uniform_values(t, extra or {})
        for name in self.gl:
            m = self.gl[name]
            kind = type(m).__name__
            if kind != "Uniform" or name in self.samplers:
                continue
            if name in mats:
                m.write(np.asarray(mats[name], "f4").T.tobytes())
                continue
            if name not in vals:
                continue
            # moderngl: matrices have dimension 4 / 9 / 16, vectors 1 to 4
            n = m.dimension * m.array_length
            data = (list(vals[name]) + [0] * n)[:n]
            is_int = declared(self.prog.vsrc + "\n" + self.prog.fsrc, "uniform").get(name, "").startswith(("int", "ivec"))
            m.write(np.array(data, "i4" if is_int else "f4").tobytes())
        for unit, name in enumerate(self.samplers):
            (dict(self.tex, **(inputs or {})).get(name) or self.white()).use(unit)
            self.gl[name].value = unit
        order = (0, 1, 2, 0, 2, 3)
        # vertex data the mod would write; every entry may be an expression
        now = self.names(t)
        color = evaluate(self.s.get("color", [1, 1, 1, 1]), now)
        us, vs = evaluate(self.s.get("uv_scale", [1, 1]), now)
        # "uv": [[u, v] at the top left, [u, v] at the bottom right], for quads that do not run 0 to 1
        (u0, v0), (u1, v1) = self.s.get("uv", [[0, 0], [us, vs]])
        uv1 = self.s.get("uv1", [0, 10])            # one pair, or [top left, bottom right]
        uv1 = [evaluate(v, now) for v in uv1] if isinstance(uv1[0], list) else [evaluate(uv1, now)] * 2
        uv2 = [int(v) for v in evaluate(self.s.get("uv2", [240, 240]), now)]
        normal = evaluate(self.s["normal"], now) if "normal" in self.s else None
        cols = [c * k for c, k in zip(color, tint)]
        # "color_top": other data on the two upper corners, for a value that runs up the quad
        tops = [c * k for c, k in zip(evaluate(self.s["color_top"], now), tint)] if "color_top" in self.s else cols
        data = {"Position": [], "UV0": [], "UV1": [], "UV2": [], "Color": [], "Normal": []}
        for q in quads:
            for i in order:
                p, uv, n = q[i]
                data["Position"].append(tuple(p) + (1.0,))
                data["UV0"].append((u0 + (u1 - u0) * uv[0], v0 + (v1 - v0) * uv[1]))
                data["UV1"].append([int(round(uv1[0][k] + (uv1[1][k] - uv1[0][k]) * uv[k])) for k in (0, 1)])
                data["UV2"].append(uv2)
                data["Color"].append(tops if uv[1] == 0 else cols)
                data["Normal"].append(normal or n)
        content, keep = [], []
        for name in self.gl:
            a = self.gl[name]
            if type(a).__name__ != "Attribute":
                continue
            if name not in data:
                raise ShaderError("vertex input '%s' is not a Minecraft vertex element" % name)
            ints = name in ("UV1", "UV2")
            arr = np.array(data[name], "i4" if ints else "f4")
            dim = a.dimension
            if arr.shape[1] < dim:
                raise ShaderError("vertex input '%s' has %d parts, the game gives %d" % (name, dim, arr.shape[1]))
            buf = ctx.buffer(arr[:, :dim].astype("i4" if ints else "f4").tobytes())
            keep.append(buf)
            content.append((buf, "%d%s" % (dim, "i" if ints else "f"), name))
        target.use()
        ctx.disable(ctx.CULL_FACE)
        if blend and self.blend:
            ctx.enable(ctx.BLEND)
            ctx.blend_func = self.blend
        else:
            ctx.disable(ctx.BLEND)
        vao = ctx.vertex_array(self.gl, content)
        vao.render(ctx.TRIANGLES, vertices=len(data["Position"]))
        vao.release()
        for b in keep:
            b.release()

    def scene_inputs(self, picture):
        """The copied screen for every sampler that wants one. Depth is all "far away"."""
        return {n: self.white() if "Depth" in n else picture for n in self.samplers
                if n not in self.tex and n.startswith(("Diffuse", "Scene"))}

    def screen(self, w, h):
        # 160 x 90 big pixels, whatever the picture size
        return {"InSize": [w, h], "OutSize": [w, h], "ScreenSize": [w, h], "PixelSize": [w / float(self.grid[0])]}

    # -- raw output of the fragment shader, scale x scale screen pixels per texel, no blending
    def flat(self, t, scale=8, grey=False):
        """grey: give a post effect a plain grey screen and return only what it changed."""
        import numpy as np
        ctx = context()
        w, h = self.grid[0] * scale, self.grid[1] * scale
        fbo = ctx.framebuffer([ctx.texture((w, h), 4)])
        fbo.use()
        ctx.disable(ctx.DEPTH_TEST)
        fbo.clear(0, 0, 0, 0)
        if grey and self._grey is None:
            from PIL import Image
            self._grey = to_texture(Image.new("RGBA", (w, h), (128, 128, 128, 255)))
        if self.prog.post:
            inputs = self.scene_inputs(self._grey if grey else Scene.get().still(w, h))
            self.draw(fbo, post_quad(w, h, self.prog.clip), {"ProjMat": ortho(0, w, 0, h, 0.1, 1000)}, t, inputs=inputs,
                      blend=False, extra=self.screen(w, h))
        else:
            x, y = self.size[0] / 2, self.size[1] / 2
            mats = {"ModelViewMat": ident(4), "ProjMat": ortho(-x, x, -y, y, -10, 10), "TextureMat": ident(4),
                    "IViewRotMat": ident(3), "ViewProj": ortho(-x, x, -y, y, -10, 10)}
            inputs = self.scene_inputs(self._grey if grey else Scene.get().still(w, h)) if self.prog.on_quad else None
            self.draw(fbo, mesh("quad", *self.size), mats, t, inputs=inputs, blend=False, extra={"ScreenSize": [w, h]})
        a = np.frombuffer(fbo.read(components=4), "u1").reshape(h, w, 4)[::-1].copy()
        fbo.color_attachments[0].release()
        fbo.release()
        if grey and (self.prog.post or self.prog.on_quad):
            same = np.abs(a[..., :3].astype("i4") - 128).max(axis=2) <= 3
            a[..., 3] = np.where(same, 0, 255)
        return a


def post_quad(w, h, clip=False):
    if clip:        # drawn by the mod itself: corners in clip space, no matrices
        return [quad((-1, 1, 0), (-1, -1, 0), (1, -1, 0), (1, 1, 0), ((0, 1), (0, 0), (1, 0), (1, 1)))]
    return [quad((0, h, -500), (0, 0, -500), (w, 0, -500), (w, h, -500), ((0, 1), (0, 0), (1, 0), (1, 1)))]


def over(raw, bg, additive=False):
    """Composite raw RGBA (uint8 array) on a background colour, the way the blend mode would."""
    import numpy as np
    a = raw[..., 3:4] / 255.0
    rgb = raw[..., :3].astype("f4")
    base = np.array(bg, "f4")
    out = base + rgb * a if additive else base * (1 - a) + rgb * a
    return np.clip(out, 0, 255).astype("u1")


class Scene:
    """A small block scene (grass floor, stone wall, a 1.8 block tall dummy) to judge scale and colour."""
    _one = None
    CAM = (0.0, 2.1, 5.2)
    YAW, PITCH, FOV = 0.0, 8.0, 70.0

    @classmethod
    def get(cls):
        if cls._one is None:
            cls._one = cls()
        return cls._one

    def __init__(self):
        ctx = context()
        self.prog = ctx.program(
            vertex_shader="#version 150\nin vec3 P; in vec2 T; in float S; uniform mat4 M; out vec2 uv; out float sh;"
                          "void main(){ gl_Position = M * vec4(P, 1.0); uv = T; sh = S; }",
            fragment_shader="#version 150\nuniform sampler2D A; uniform vec3 L; in vec2 uv; in float sh; out vec4 c;"
                            "void main(){ c = vec4(texture(A, uv).rgb * L * sh, 1.0); }")
        self.parts = [
            (to_texture(noise_tile((96, 146, 62), (-14, -6, 0, 0, 7, 12), 3)), self.box(-8, -1, -8, 8, 0, 6)),
            (to_texture(noise_tile((126, 126, 126), (-16, -8, 0, 0, 6, 10), 5)),
             self.box(-8, 0, -6, -3, 3, -4) + self.box(3, 0, -6, 8, 2, -4) + self.box(-3, 0, -7, 3, 1, -6)),
            (to_texture(noise_tile((92, 74, 128), (-10, 0, 0, 8), 9)), self.box(-1.9, 0, -0.15, -1.3, 1.8, 0.15)),
        ]
        self.stills = {}

    @staticmethod
    def box(x0, y0, z0, x1, y1, z1):
        import numpy as np
        out = []

        def face(a, b, c, d, w, h, s):
            for p, uv in ((a, (0, 0)), (b, (0, h)), (c, (w, h)), (a, (0, 0)), (c, (w, h)), (d, (w, 0))):
                out.append(tuple(p) + uv + (s,))
        w, h, d = x1 - x0, y1 - y0, z1 - z0
        face((x0, y1, z0), (x0, y1, z1), (x1, y1, z1), (x1, y1, z0), w, d, 1.0)
        face((x0, y1, z1), (x0, y0, z1), (x1, y0, z1), (x1, y1, z1), w, h, 0.8)
        face((x0, y1, z0), (x0, y0, z0), (x0, y0, z1), (x0, y1, z1), d, h, 0.6)
        face((x1, y1, z1), (x1, y0, z1), (x1, y0, z0), (x1, y1, z0), d, h, 0.6)
        return np.array(out, "f4").tobytes()

    def camera(self, w, h):
        rot = rotation(self.YAW, self.PITCH)
        return rot, perspective(self.FOV, w / float(h), 0.05, 100)

    def draw(self, fbo, w, h, night):
        import numpy as np
        ctx = context()
        fbo.use()
        sky = (0.04, 0.05, 0.11) if night else (0.47, 0.65, 1.0)
        fbo.clear(*sky, 1.0, depth=1.0)
        ctx.enable(ctx.DEPTH_TEST)
        ctx.disable(ctx.BLEND)
        ctx.disable(ctx.CULL_FACE)
        rot, proj = self.camera(w, h)
        view = mat4(rot)
        move = ident(4)
        move[:3, 3] = [-c for c in self.CAM]
        self.prog["M"].write((proj @ view @ move).astype("f4").T.tobytes())
        self.prog["L"].value = (0.22, 0.24, 0.36) if night else (1.0, 1.0, 1.0)
        self.prog["A"].value = 0
        for tex, data in self.parts:
            tex.use(0)
            buf = ctx.buffer(data)
            vao = ctx.vertex_array(self.prog, [(buf, "3f 2f 1f", "P", "T", "S")])
            vao.render(ctx.TRIANGLES)
            vao.release()
            buf.release()

    def still(self, w, h, night=False):
        key = (w, h, night)
        if key not in self.stills:
            ctx = context()
            tex = ctx.texture((w, h), 4)
            tex.filter = (ctx.NEAREST, ctx.NEAREST)
            tex.repeat_x = tex.repeat_y = False
            fbo = ctx.framebuffer([tex], ctx.depth_renderbuffer((w, h)))
            self.draw(fbo, w, h, night)
            self.stills[key] = tex
        return self.stills[key]

    def render(self, effect, t, w=640, h=360, night=False, kind=None, at=None):
        """The scene with the effect in it, as an RGB array."""
        import numpy as np
        ctx = context()
        prog = effect.prog
        tex = ctx.texture((w, h), 4)
        fbo = ctx.framebuffer([tex], ctx.depth_renderbuffer((w, h)))
        if prog.post:
            inputs = effect.scene_inputs(self.still(w, h, night))
            fbo.use()
            ctx.disable(ctx.DEPTH_TEST)
            fbo.clear(0, 0, 0, 1)
            effect.draw(fbo, post_quad(w, h, prog.clip), {"ProjMat": ortho(0, w, 0, h, 0.1, 1000)}, t, inputs=inputs,
                        blend=False, extra=effect.screen(w, h))
        else:
            self.draw(fbo, w, h, night)
            rot, proj = self.camera(w, h)
            kind = kind or effect.s.get("mesh", "billboard")
            if kind.endswith(".json") and not os.path.isabs(kind):
                kind = prog.beside(kind)
            default = {"ground": [0, 0.02, 0.5], "ribbon": [0, 1.1, 0], "billboard": [0.6, 1.4, 0]}
            pos = at or effect.s.get("at") or default.get(kind, [0.6, max(0.3, effect.size[1] / 2 + 0.05)
                                                                if kind != "beam" else 1.2, 0])
            quads = []
            for q in mesh(kind, effect.size[0], effect.size[1], rot):
                out = []
                for p, uv, n in q:
                    rel = [p[i] + pos[i] - self.CAM[i] for i in range(3)]
                    if prog.mc == "1.20.1":      # camera rotation is already in the vertices
                        rel, n = tuple(rot @ rel), tuple(rot @ list(n))
                    out.append((rel, uv, n))
                quads.append(out)
            # far quads first, like the game sorts translucent quads
            quads.sort(key=lambda q: -sum(sum(c * c for c in v[0]) for v in q))
            mv = ident(4) if prog.mc == "1.20.1" else mat4(rot)
            iv = rot.T if prog.mc == "1.20.1" else ident(3)
            ctx.enable(ctx.DEPTH_TEST)
            fbo.depth_mask = False
            inputs = effect.scene_inputs(self.still(w, h, night)) if prog.on_quad else None
            effect.draw(fbo, quads, {"ModelViewMat": mv, "ProjMat": proj, "TextureMat": ident(4), "IViewRotMat": iv,
                                     "ViewProj": proj @ mv}, t, inputs=inputs, extra={"ScreenSize": [w, h]})
            fbo.depth_mask = True
        a = np.frombuffer(fbo.read(components=3, alignment=1), "u1").reshape(h, w, 3)[::-1].copy()
        tex.release()
        fbo.release()
        return a


# ---------------------------------------------------------------- finding files
def collect(paths):
    """Program JSON files, and .fsh files that no program JSON names, under the given files or folders."""
    found, chains = [], []
    for path in paths:
        if os.path.isfile(path):
            (chains if path.endswith(".json") and "passes" in json_or_empty(path) else found).append(path)
            continue
        if not os.path.isdir(path):
            raise ShaderError("no such file or folder: %s" % path)
        progs, frags, used = [], [], set()
        for d, dirs, files in os.walk(path):
            dirs.sort()
            for f in sorted(files):
                full = os.path.join(d, f)
                if f.endswith(".fsh"):
                    frags.append(full)
                elif f.endswith(".json") and not f.endswith(".preview.json"):
                    j = json_or_empty(full)
                    if "passes" in j:
                        chains.append(full)
                    elif "fragment" in j or "vertex" in j:
                        progs.append(full)
                        hit = find_file(str(j.get("fragment", "")), ".fsh", full, ("core", "program"))
                        if hit:
                            used.add(os.path.abspath(hit))
                    elif "broken" in j:
                        progs.append(full)
        found += progs + [f for f in frags if os.path.abspath(f) not in used]
    return found, chains


def json_or_empty(path):
    try:
        j = json.loads(read(path))
        return j if isinstance(j, dict) else {}
    except (ValueError, OSError):
        # keep a broken file visible when it sits in a shader folder
        return {"broken": True} if "shaders" in path.replace("\\", "/").split("/") else {}
