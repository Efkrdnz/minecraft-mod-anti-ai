#!/usr/bin/env python3
"""boss_model.py - from one description of a boss to its model and textures. Needs numpy and Pillow.

    python boss_model.py giant.json --preview OUT.png                        look first: front, side, back, three quarters, and the black shape
    python boss_model.py giant.json --poses OUT.png --close FACE.png         the kit's poses with this body, and the head big
    python boss_model.py giant.json --into PATH_TO_MOD                       writes the textures and, for a vanilla model, the cubes in Java
    python boss_model.py giant.json --into PATH_TO_MOD --geckolib            the textures and geo/entity/NAME.geo.json, which Blockbench opens too

The description (examples/frost_giant/frost_giant.json is a complete one):
  name        as in Bosses.java
  texture     [width, height] in texels, powers of two. The script says when it is too small
  materials   name: {"tile": one of art/materials.txt or of a materials.txt beside this file, "ramp": [5 colours, dark to light]}. Shift the hue: dark cooler, light warmer
  colors      single letters for things painted on by hand: {"e": "#e9a33c"}
  bones       name, parent, pivot [x, y, z], optional rot [x, y, z] in degrees, cubes. Units are texels, 16 = one block, y goes up from the ground,
              the front is negative z, its own right is negative x. A positive rot x tips the top to the front, a positive rot z tips it to its own left
              (to positive x), a positive rot y turns the front to its own right; z is applied last. from and size are those before the turning. The kit moves: body (pivot at the hips), head, right_arm, left_arm (children of body),
              right_leg, left_leg. With more legs: right_leg_1, right_leg_2 ... from the front, no parent, a second part right_leg_1_shin. Every other bone just comes along with its parent
  cubes       name, from [x, y, z] the lowest corner, size [w, h, d] in whole texels, mat, optional shade -1 or 1,
              phase: 2 (it is only there from that phase on: another crystal, a wound that opens),
              fringe: 3 (a torn lower edge, so many texels deep, for fur, cloth and icicles),
              paint: {"front": {"at": [column, row], "rows": ["..e.."]}}  letters of colors, "." = leave, "_" = a hole. Faces: front back left right top bottom
  phases      {"2": [{"cube": ..., "mat": ..., "cover": 0.4, "from": "right"}], "3": [...]}: another material spreads over a cube, each phase on top of the
              last one. Or {"cube": ..., "paint": {...}}. "glow": {"2": "ce"}: letters that shine from that phase on
"""
import argparse
import json
import re
import sys
from pathlib import Path

try:
    import numpy as np
    from PIL import Image, ImageDraw
except ImportError:
    sys.exit("boss_model.py needs numpy and Pillow: python -m pip install numpy pillow")

HERE = Path(__file__).resolve().parent
FACES = ("right", "front", "left", "back", "top", "bottom")


def stop(text):
    sys.exit("boss_model.py: " + text)


def rgb(c):
    c = c.lstrip("#")
    return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4))


def tiles(own):
    """The tiles of the kit, and those in a file materials.txt beside the description."""
    out, name = {}, None
    text = "\n".join(p.read_text(encoding="utf-8") for p in (HERE / "art/materials.txt", own) if p.is_file())
    for line in text.splitlines():
        line = line.strip()
        if not line or line.startswith("#"):
            continue
        if line.endswith(":"):
            name = line[:-1]
            out[name] = []
        else:
            out[name].append([int(c) for c in line])
    return {k: np.array(v) for k, v in out.items()}


def noise(x, y, seed):
    h = (x * 374761393 + y * 668265263 + seed * 1442695041) & 0xFFFFFFFF
    h = ((h ^ h >> 13) * 1274126177) & 0xFFFFFFFF
    return ((h ^ h >> 16) & 255) / 255


# ---------------------------------------------------------------- where each cube lies on the texture

def rects(u, v, w, h, d):
    """Box UV, as vanilla: name -> x, y, width, height."""
    return {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d), "right": (u, v + d, d, h), "front": (u + d, v + d, w, h),
            "left": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h)}


def pack(cubes, width, height):
    """Tallest first, into the lowest place where it fits."""
    line = [0] * width
    for c in sorted(cubes, key=lambda c: (-(c["size"][2] + c["size"][1]), -c["size"][0])):
        w, h, d = c["size"]
        wide, high = 2 * (w + d), h + d
        best = min(((max(line[x:x + wide]), x) for x in range(0, width - wide + 1)), default=None)
        if best is None or best[0] + high > height:
            stop(f"the texture {width}x{height} is too small, {c['name']} finds no place. Double the smaller side, and change texture in the description")
        y, x = best
        c["uv"] = (x, y)
        for i in range(x, x + wide):
            line[i] = y + high


# ---------------------------------------------------------------- painting

class Painter:
    def __init__(self, spec, own=Path("materials.txt")):
        self.spec, self.tiles, self.wrong = spec, tiles(own), set()
        self.colors = {k: rgb(v) for k, v in spec.get("colors", {}).items()}
        for name, m in spec["materials"].items():
            if m["tile"] not in self.tiles:
                stop(f"material {name}: there is no tile {m['tile']}. There are {', '.join(self.tiles)}")
            if len(m["ramp"]) != 5:
                stop(f"material {name}: the ramp needs 5 colours")

    def texel(self, mat, face, x, y, w, h, seed, shade):
        """The step on the ramp for one texel: the tile, the light, worn edges, dirt at the bottom."""
        tile = self.tiles[self.spec["materials"][mat]["tile"]]
        ox, oy = int(noise(seed, 1, 5) * 16), int(noise(seed, 2, 5) * 16)
        flip = noise(seed, 3, 5) > 0.5
        tx = -x if flip else x
        v = int(tile[(y + oy) % 16][(tx + ox) % 16]) + shade
        v += {"top": 1, "bottom": -2, "back": 0, "left": 0, "right": 0, "front": 0}[face]
        clump = noise((x + seed * 3) // 3, (y + seed * 5) // 2, seed)
        if face not in ("top", "bottom"):
            if y == 0 and clump > 0.3:
                v += 1
            low = h - 1 - y
            if h > 5 and low < 2 + int(noise((x + seed) // 3, 7, seed) * 3):
                v -= 1
            if h > 5 and low == 0:
                v -= 1
            if w > 4 and (x == 0 or x == w - 1) and clump > 0.35:
                v -= 1
            if h > 14 and y > h * 0.55 + noise((x + seed) // 4, 9, seed) * 6:
                v -= 1 if clump > 0.45 else 0
        else:
            if (x in (0, w - 1) or y in (0, h - 1)) and clump > 0.4:
                v -= 1
        return max(0, min(4, v))

    def base(self, image, cubes):
        for c in cubes:
            for face, (u, v, w, h) in rects(*c["uv"], *c["size"]).items():
                ramp = [rgb(x) for x in self.spec["materials"][c["mat"]]["ramp"]]
                seed = c["seed"] * 7 + FACES.index(face)
                for y in range(h):
                    for x in range(w):
                        image[v + y, u + x] = (*ramp[self.texel(c["mat"], face, x, y, w, h, seed, c.get("shade", 0))], 255)

    def fringe(self, image, c):
        """Torn lower edge, cloth and fur and icicles: teeth of unequal width and length. The bottom is open."""
        for face, (u, v, w, h) in rects(*c["uv"], *c["size"]).items():
            if face == "bottom":
                image[v:v + h, u:u + w] = 0
            if face in ("top", "bottom"):
                continue
            seed, x = c["seed"] * 7 + FACES.index(face), 0
            while x < w:
                wide = 1 + int(noise(x, 3, seed) * 3)
                gone = int(noise(x, 5, seed) * (c["fringe"] + 1))
                for i in range(x, min(w, x + wide)):
                    n = max(0, gone - (1 if i == x and wide > 2 else 0))
                    if n:
                        image[v + h - n:v + h, u + i] = 0
                x += wide

    def cover(self, image, c, mat, share, side, faces, level):
        """Another material grows over the cube, from one side, in clumps, with a dark seam."""
        ramp = [rgb(x) for x in self.spec["materials"][mat]["ramp"]]
        w0, h0, d0 = c["size"]
        for face, (u, v, w, h) in rects(*c["uv"], *c["size"]).items():
            if faces and face not in faces:
                continue
            seed = c["seed"] * 7 + FACES.index(face)
            on = np.zeros((h, w), bool)
            for y in range(h):
                for x in range(w):
                    # where this texel is on the cube, 0 to 1: to its left, up, to the back
                    px = {"front": x / w, "back": 1 - x / w, "right": 0, "left": 1, "top": x / w, "bottom": x / w}[face]
                    pz = {"front": 0, "back": 1, "right": 1 - x / w, "left": x / w, "top": 1 - y / h, "bottom": 1 - y / h}[face]
                    py = {"top": 1, "bottom": 0}.get(face, 1 - y / h)
                    way = {"right": px, "left": 1 - px, "bottom": py, "top": 1 - py, "front": pz, "back": 1 - pz}[side]
                    rough = noise((x + seed) // 3, (y + seed) // 3, level + 40) * 0.5 + noise((x + seed) // 6, (y + seed) // 6, level + 50) * 0.5
                    on[y, x] = way + (rough - 0.5) * 0.55 < share
            for y in range(h):
                for x in range(w):
                    if not on[y, x] or image[v + y, u + x][3] == 0:
                        continue
                    seam = any(0 <= x + a < w and 0 <= y + b < h and not on[y + b, x + a] for a, b in ((1, 0), (0, 1)))
                    lit = any(0 <= x + a < w and 0 <= y + b < h and not on[y + b, x + a] for a, b in ((-1, 0), (0, -1)))
                    step = 0 if seam else self.texel(mat, face, x, y, w, h, seed, 1 if lit else 0)
                    image[v + y, u + x] = (*ramp[step], 255)

    def paint(self, image, glow, shining, c, paint):
        where = rects(*c["uv"], *c["size"])
        for face, art in paint.items():
            if face not in where:
                stop(f"{c['name']}: there is no face {face}")
            u, v, w, h = where[face]
            for one in art if isinstance(art, list) else [art]:
                ax, ay = one.get("at", [0, 0])
                for j, row in enumerate(one["rows"]):
                    for i, letter in enumerate(row):
                        x, y = ax + i, ay + j
                        if letter == ".":
                            continue
                        if not (0 <= x < w and 0 <= y < h):
                            self.wrong.add(f"{c['name']}, {face}: the face is {w} x {h}, the painting starts at {ax}, {ay} and is {max(map(len, one['rows']))} x {len(one['rows'])}")
                            continue
                        if letter == "_":
                            image[v + y, u + x] = (0, 0, 0, 0)
                            continue
                        if letter not in self.colors:
                            stop(f"{c['name']}, {face}: {letter} is not in colors")
                        image[v + y, u + x] = (*self.colors[letter], 255)
                        if letter in shining:
                            glow[v + y, u + x] = (*self.colors[letter], 255)

    def all(self, cubes):
        """[(suffix, picture)], one per phase, and the glowing texels where there are any."""
        width, height = self.spec["texture"]
        phases = self.spec.get("phases", {})
        out, by = [], {c["name"]: c for c in cubes}
        for last in range(1, max([1] + [int(p) for p in phases] + [c.get("phase", 1) for c in cubes]) + 1):
            image, glow = np.zeros((height, width, 4), np.uint8), np.zeros((height, width, 4), np.uint8)
            shining = "".join(v for p, v in self.spec.get("glow", {}).items() if int(p) <= last)
            self.base(image, cubes)
            steps = [s for p in range(2, last + 1) for s in phases.get(str(p), [])]
            for i, s in enumerate(steps):
                if s["cube"] not in by:
                    stop(f"phases: there is no cube {s['cube']}")
                if "mat" in s:
                    self.cover(image, by[s["cube"]], s["mat"], s.get("cover", 0.5), s.get("from", "bottom"), s.get("faces"), i)
            for c in cubes:
                if c.get("fringe"):
                    self.fringe(image, c)
            for c in cubes:                                             # the hand has the last word
                self.paint(image, glow, shining, c, c.get("paint", {}))
            for s in steps:
                self.paint(image, glow, shining, by[s["cube"]], s.get("paint", {}))
            for c in cubes:                                             # not there yet: empty texels are not drawn
                if c.get("phase", 1) > last:
                    for u, v, w, h in rects(*c["uv"], *c["size"]).values():
                        image[v:v + h, u:u + w] = 0
                        glow[v:v + h, u:u + w] = 0
            out.append(("" if last == 1 else f"_{last}", Image.fromarray(image)))
            if glow.any():
                out.append(("_glow" if last == 1 else f"_glow_{last}", Image.fromarray(glow)))
        if self.wrong:
            stop("a painting does not fit\n  " + "\n  ".join(sorted(self.wrong)))
        return out


# ---------------------------------------------------------------- output for the game

def java(spec, package, cls):
    lines = []
    width, height = spec["texture"]
    var = {}
    for b in spec["bones"]:
        parent, p = b.get("parent"), b["pivot"]
        if parent:
            q = next(x for x in spec["bones"] if x["name"] == parent)["pivot"]
            at = [p[0] - q[0], q[1] - p[1], p[2] - q[2]]
        else:
            at = [p[0], 24 - p[1], p[2]]
        n = lambda v: f"{v:g}F" if v == int(v) else f"{v}F"
        parts = []
        for c in b.get("cubes", []):
            (x, y, z), (w, h, d), (u, v) = c["from"], c["size"], c["uv"]
            parts.append(f".texOffs({u}, {v}).addBox({n(x - p[0])}, {n(p[1] - y - h)}, {n(z - p[2])}, {w}, {h}, {d})")
        rot = b.get("rot")
        pose = f"PartPose.offset({', '.join(map(n, at))})" if not rot else \
            f"PartPose.offsetAndRotation({', '.join(map(n, at))}, {', '.join('%.4fF' % np.radians(r) for r in rot)})"
        var[b["name"]] = re.sub(r"_(\w)", lambda m: m.group(1).upper(), b["name"])
        head = f"        PartDefinition {var[b['name']]} = " if any(x.get("parent") == b["name"] for x in spec["bones"]) else "        "
        lines.append(f"{head}{var.get(parent, 'root')}.addOrReplaceChild(\"{b['name']}\", CubeListBuilder.create()" + "".join("\n                " + s for s in parts) + f",\n                {pose});")
    body = "\n".join(lines)
    return f"""package {package};

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The cubes of {spec['name']}, written by boss_model.py from {spec['name']}.json. Change them there. A boss moves by BossModel, a helper by BossHelperRenderer. */
public final class {cls} {{
    private {cls}() {{
    }}

    public static LayerDefinition create() {{
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
{body}
        return LayerDefinition.create(mesh, {width}, {height});
    }}
}}
"""


def geo(spec):
    width, height = spec["texture"]
    bones = []
    for b in spec["bones"]:
        one = {"name": b["name"], "pivot": b["pivot"]}
        if b.get("parent"):
            one["parent"] = b["parent"]
        if b.get("rot"):
            one["rotation"] = b["rot"]
        if b.get("cubes"):
            one["cubes"] = [{"origin": c["from"], "size": c["size"], "uv": list(c["uv"])} for c in b["cubes"]]
        bones.append(one)
    tall = max(c["from"][1] + c["size"][1] for b in spec["bones"] for c in b.get("cubes", [])) / 16
    return {"format_version": "1.12.0", "minecraft:geometry": [{"description": {
        "identifier": "geometry." + spec["name"], "texture_width": width, "texture_height": height,
        "visible_bounds_width": 6, "visible_bounds_height": round(tall + 2, 1), "visible_bounds_offset": [0, round(tall / 2, 1), 0]}, "bones": bones}]}


# ---------------------------------------------------------------- a look at it, without the game

def turn(rot):
    x, y, z = np.radians(rot)
    cx, sx, cy, sy, cz, sz = np.cos(x), np.sin(x), np.cos(y), np.sin(y), np.cos(z), np.sin(z)
    rx = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])
    ry = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
    rz = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
    return rz @ ry @ rx


def points(spec, texture, fine, pose=None):
    """Every texel as a few points in space (y down, as in the game's models), with colour and light."""
    tex, all_at, all_color = np.asarray(texture), [], []
    pose = pose or {}
    frame = {}
    for b in spec["bones"]:
        p, parent = b["pivot"], b.get("parent")
        extra = pose.get(b["name"], {})
        rot = np.array(b.get("rot", [0, 0, 0]), float) + np.array(extra.get("rot", [0, 0, 0]), float)
        if parent:
            q = next(x for x in spec["bones"] if x["name"] == parent)["pivot"]
            base, at = frame[parent], np.array([p[0] - q[0], q[1] - p[1], p[2] - q[2]], float)
        else:
            base, at = pose.get("root", (np.eye(3), np.zeros(3))), np.array([p[0], 24 - p[1], p[2]], float)
        at[1] += extra.get("down", 0)
        m = base[0] @ turn(rot)
        o = base[0] @ at + base[1]
        frame[b["name"]] = (m, o)
        for c in b.get("cubes", []):
            (x, y, z), (w, h, d) = c["from"], c["size"]
            x0, y0, z0 = x - p[0], p[1] - y - h, z - p[2]
            for face, (u, v, fw, fh) in rects(*c["uv"], w, h, d).items():
                s = (np.arange(fw * fine) + 0.5) / fine
                t = (np.arange(fh * fine) + 0.5) / fine
                s, t = (a.ravel() for a in np.meshgrid(s, t))
                color = tex[(v + t).astype(int), (u + s).astype(int)]
                o1 = np.zeros_like(s)
                where, normal = {
                    "front": ((x0 + s, y0 + t, o1 + z0), (0, 0, -1)), "back": ((x0 + w - s, y0 + t, o1 + z0 + d), (0, 0, 1)),
                    "right": ((o1 + x0, y0 + t, z0 + d - s), (-1, 0, 0)), "left": ((o1 + x0 + w, y0 + t, z0 + s), (1, 0, 0)),
                    "top": ((x0 + s, o1 + y0, z0 + d - t), (0, -1, 0)), "bottom": ((x0 + s, o1 + y0 + h, z0 + d - t), (0, 1, 0))}[face]
                keep = color[:, 3] > 0
                at3 = np.stack(where, 1)[keep] @ m.T + o
                n = m @ np.array(normal, float)
                light = min(1.0, 0.4 + 0.6 * (max(0, n @ np.array([0.16, -0.81, -0.57])) + max(0, n @ np.array([-0.16, -0.81, 0.57]))))
                all_at.append(at3)
                all_color.append(color[keep][:, :3] * light)
    return np.concatenate(all_at), np.concatenate(all_color)


def view(at, color, yaw, pitch, scale, size, black=False, ground=(122, 128, 118), middle=(0, 0)):
    a, b = np.radians(yaw), np.radians(pitch)
    x, y, z = at[:, 0] - middle[0], at[:, 1] - 24, at[:, 2] - middle[1]
    # looking along +z at its face: its own right hand is on the left of the picture
    x1, z1 = x * np.cos(a) - z * np.sin(a), x * np.sin(a) + z * np.cos(a)
    y1, z2 = y * np.cos(b) - z1 * np.sin(b), y * np.sin(b) + z1 * np.cos(b)
    px = (size[0] / 2 + x1 * scale).astype(int)
    py = (size[1] - 14 + y1 * scale).astype(int)
    out = np.zeros((size[1], size[0], 3), np.uint8)
    out[:] = ground
    ok = (px >= 0) & (px < size[0]) & (py >= 0) & (py < size[1])
    order = np.argsort(-z2[ok])
    out[py[ok][order], px[ok][order]] = 24 if black else color[ok][order]
    return Image.fromarray(out)


def kit_poses():
    """The angles of BossPose.java, by name: rest, sit, and raise 0 (wound up), raise 1 (hit) ..."""
    text = (HERE.parent / "kit/common/BossPose.java").read_text(encoding="utf-8")
    number = lambda row: [float(x.strip().rstrip("f")) for x in row.split(",") if x.strip()]
    out = {name.lower(): number(row) for name, row in re.findall(r"float\[\] (REST|SIT|KNEEL|FALLEN) = \{(.*?)\}", text)}
    for name, rows in re.findall(r'"(\w+)", new float\[\]\[\]\{(.*?)\}\}', text, re.S):
        for i, row in enumerate(re.findall(r"\{([^{}]+)", rows)):
            out[f"{name} {i}"] = number(row)
    return out


def posed(spec, angles):
    bones = {b["name"]: b for b in spec["bones"]}
    out = {n: {"rot": angles[i * 3:i * 3 + 3]} for i, n in enumerate(("body", "head", "right_arm", "left_arm", "right_leg", "left_leg"))}
    leg = bones["right_leg"]["pivot"][1] if "right_leg" in bones else 0
    for n in ("body", "right_leg", "left_leg"):
        out[n]["down"] = angles[18] * leg
    return out


def grid(cells, columns, ground=(122, 128, 118)):
    w, h = max(c.width for c, _ in cells), max(c.height for c, _ in cells)
    out = Image.new("RGB", (w * columns, h * -(-len(cells) // columns)), ground)
    pen = ImageDraw.Draw(out)
    for i, (c, name) in enumerate(cells):
        x, y = i % columns * w, i // columns * h
        out.paste(c, (x, y))
        pen.text((x + 6, y + 4), name, fill=(236, 238, 230))
    return out


def reach(at):
    """Half the width and the height that a figure needs from all sides, in texels."""
    return float(np.hypot(at[:, 0], at[:, 2]).max()), float(24 - at[:, 1].min())


def sheet(spec, pictures, scale=5):
    plain = [p for s, p in pictures if "glow" not in s]
    at, color = points(spec, plain[0], scale + 2)
    wide, tall = reach(at)
    scale = scale if tall > 24 else 9
    at, color = points(spec, plain[0], scale + 2)
    cell = (int(wide * 2 * scale) + 24, int(tall * scale) + 50)
    cells = [(view(at, color, yaw, pitch, scale, cell, black), name) for yaw, pitch, black, name in
             ((0, 4, False, "front"), (90, 4, False, "its right"), (180, 4, False, "back"), (-38, 12, False, "phase 1"), (0, 4, True, "shape"))]
    for i, p in enumerate(plain[1:]):
        at, color = points(spec, p, scale + 2)
        cells += [(view(at, color, yaw, 10, scale, cell), f"phase {i + 2}") for yaw in (-38, 30)]
    return grid(cells, 5)


def poses(spec, pictures, scale=5):
    """How the kit will hold it: standing, asleep, and wound up and hitting in every pose. In the last phase. More than two legs stand still here, in the game they bend."""
    last = [p for s, p in pictures if "glow" not in s][-1]
    cells, cell = [], None
    for name, angles in kit_poses().items():
        if name[-1] == "2" or name == "fallen":
            continue
        at, color = points(spec, last, scale + 2, posed(spec, angles))
        cell = cell or (int(reach(at)[0] * 2.7 * scale) + 40, int(reach(at)[1] * 1.5 * scale) + 50)
        cells.append((view(at, color, -48, 6, scale, cell), name.replace(" 0", ": wound up").replace(" 1", ": hit").replace("sit", "asleep").replace("kneel", "stunned")))
    return grid(cells, 6)


def close(spec, pictures, scale=13):
    """The head, big, in every phase."""
    head = next((b for b in spec["bones"] if b["name"] == "head"), None) or next(b for b in spec["bones"] if b["name"] == "body")
    x0, y0, x1, y1 = (f(c["from"][k] + d * c["size"][k] for c in head["cubes"]) for f, k, d in ((min, 0, 0), (min, 1, 0), (max, 0, 1), (max, 1, 1)))
    cell = (int((x1 - x0 + 14) * scale), int((y1 - y0 + 12) * scale))
    cells = []
    for i, p in enumerate(p for s, p in pictures if "glow" not in s):
        at, color = points(spec, p, scale + 2)
        at = at + np.array([-(x0 + x1) / 2, y0 - 5, 0])
        cells += [(view(at, color, yaw, 2, scale, cell), f"phase {i + 1}") for yaw in (0, -32)]
    return grid(cells, 2 if len(cells) < 6 else 4)


def flicker(spec):
    """Faces of two cubes that look the same way from the same plane and overlap: the game cannot decide which one to show."""
    turned, where, bad = {}, {}, []
    for b in spec["bones"]:
        parent = b.get("parent")
        turned[b["name"]] = b["name"] if any(b.get("rot", ())) else turned.get(parent, "") if parent else ""
        for c in b.get("cubes", []):
            where.setdefault(turned[b["name"]] if b["name"] not in ("head", "right_arm", "left_arm", "right_leg", "left_leg") else b["name"], []).append(c)
    for cubes in where.values():
        for i, a in enumerate(cubes):
            for b in cubes[i + 1:]:
                for axis in range(3):
                    others = [k for k in range(3) if k != axis]
                    if any(min(a["from"][k] + a["size"][k], b["from"][k] + b["size"][k]) - max(a["from"][k], b["from"][k]) <= 0 for k in others):
                        continue
                    for far, face in ((0, ("right", "bottom", "front")), (1, ("left", "top", "back"))):
                        if a["from"][axis] + far * a["size"][axis] == b["from"][axis] + far * b["size"][axis]:
                            hidden = any(c is not a and c is not b and all(c["from"][k] <= max(a["from"][k], b["from"][k]) and
                                         c["from"][k] + c["size"][k] >= min(a["from"][k] + a["size"][k], b["from"][k] + b["size"][k]) for k in others)
                                         and c["from"][axis] < a["from"][axis] + far * a["size"][axis] < c["from"][axis] + c["size"][axis] for c in cubes)
                            if not hidden:
                                bad.append(f"{a['name']} and {b['name']}, {face[axis]}")
    return bad


def main():
    ap = argparse.ArgumentParser(description="Model and textures of a boss from one description.")
    ap.add_argument("spec", type=Path)
    ap.add_argument("--preview", type=Path)
    ap.add_argument("--poses", type=Path, help="picture: the kit's poses with this body")
    ap.add_argument("--close", type=Path, help="picture: the head, big, in every phase")
    ap.add_argument("--into", type=Path, help="the folder of the mod, with install.py run before")
    ap.add_argument("--geckolib", action="store_true")
    ap.add_argument("--out", type=Path, help="textures, Java and geo.json into this folder, without a mod")
    a = ap.parse_args()
    spec = json.loads(a.spec.read_text(encoding="utf-8"))
    names, cubes = set(), []
    for b in spec["bones"]:
        if b.get("parent") and b["parent"] not in names:
            stop(f"bone {b['name']}: its parent {b['parent']} must stand before it")
        names.add(b["name"])
        for i, c in enumerate(b.get("cubes", [])):
            c.setdefault("name", b["name"] if i == 0 else f"{b['name']}{i + 1}")
            c["seed"] = len(cubes) + 1
            if any(v != int(v) or v < 1 for v in c["size"]):
                stop(f"cube {c['name']}: the size must be whole texels")
            if c["mat"] not in spec["materials"]:
                stop(f"cube {c['name']}: there is no material {c['mat']}")
            cubes.append(c)
    for wanted in ("body", "head", "right_arm", "left_arm", "right_leg", "left_leg"):
        if wanted not in names and not spec.get("helper") and not ("leg" in wanted and wanted + "_1" in names):
            print(f"note: no bone {wanted}. The kit's poses leave it out" + (", and it cannot crouch. A body with more legs: right_leg_1 ..., see references/model.md" if "leg" in wanted else ""))
    if len({c["name"] for c in cubes}) != len(cubes):
        stop("two cubes have the same name")
    pack(cubes, *spec["texture"])
    pictures = Painter(spec, a.spec.parent / "materials.txt").all(cubes)
    cls = "".join(w.capitalize() for w in spec["name"].split("_")) + "Cubes"
    trunk = [c for b in spec["bones"] if b["name"] in ("body", "head", "right_leg", "left_leg") for c in b.get("cubes", []) if c.get("phase", 1) == 1]
    if trunk:
        wide = max(c["from"][0] + c["size"][0] for c in trunk) - min(c["from"][0] for c in trunk)
        print(f"a hit box that fits (body, head and legs; no arms, horns, tail): {min(2.4, wide * 1.2 / 16):.1f} wide, {max(c['from'][1] + c['size'][1] for c in trunk) / 16 + 0.1:.1f} high. It stands in Bosses.java")
    bad = flicker(spec)
    if bad:
        print("These lie in one plane and will flicker in the game. Move one by a texel, or make it a texel bigger. Tilted bones are not compared with others, look at those yourself:\n  " + "\n  ".join(bad))
    for target, make in ((a.preview, sheet), (a.poses, poses), (a.close, close)):
        if target:
            target.parent.mkdir(parents=True, exist_ok=True)
            make(spec, pictures).save(target)
            print("look at", target)
    if a.out:
        a.out.mkdir(parents=True, exist_ok=True)
        for suffix, p in pictures:
            p.save(a.out / f"{spec['name']}{suffix}.png")
        (a.out / f"{cls}.java").write_text(java(spec, "com.example.examplemod.boss", cls), encoding="utf-8")
        (a.out / f"{spec['name']}.geo.json").write_text(json.dumps(geo(spec), indent=1), encoding="utf-8")
    if a.into:
        there = list((a.into / "src/main/java").rglob("BossSettings.java"))
        if not there:
            stop("run install.py for this mod first")
        text = (there[0].parent / "BossLoader.java").read_text(encoding="utf-8")
        modid = re.search(r'MOD_ID = "([a-z0-9_]+)"', text).group(1)
        assets = a.into / "src/main/resources/assets" / modid
        folder = assets / "textures/entity"
        folder.mkdir(parents=True, exist_ok=True)
        for old in folder.glob(spec["name"] + "*.png"):
            if re.fullmatch(re.escape(spec["name"]) + r"(_glow)?(_\d)?\.png", old.name):
                old.unlink()
        for suffix, p in pictures:
            p.save(folder / f"{spec['name']}{suffix}.png")
        print("wrote", len(pictures), "textures to", folder.relative_to(a.into))
        if a.geckolib:
            target = assets / "geo/entity" / f"{spec['name']}.geo.json"
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_text(json.dumps(geo(spec), indent=1), encoding="utf-8")
            clips = assets / "animations/entity" / f"{spec['name']}.animation.json"
            if not clips.exists():
                clips.parent.mkdir(parents=True, exist_ok=True)
                clips.write_text('{"format_version": "1.8.0", "animations": {}}\n', encoding="utf-8")
        else:
            target = there[0].parent / f"{cls}.java"
            package = re.search(r"(?m)^\s*package\s+([\w.]+)\s*;", there[0].read_text(encoding="utf-8")).group(1)
            target.write_text(java(spec, package, cls), encoding="utf-8")
        print("wrote", target.relative_to(a.into))


if __name__ == "__main__":
    main()
