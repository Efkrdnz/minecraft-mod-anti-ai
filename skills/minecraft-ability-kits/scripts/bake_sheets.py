#!/usr/bin/env python3
"""bake_sheets.py [NAME ...] - draws the pictures that stand in for the world programs while a shader pack is on.

Only needed after a change to a .fsh file in kit/assets. Needs: pip install moderngl numpy pillow, and an OpenGL 3.3 driver.
The layout of each sheet stands in kit/parts.json. The pictures hold shade numbers as grey; the mod gives them their colour.
"""
import json
import re
import sys
from pathlib import Path
import moderngl
import numpy as np
from PIL import Image

KIT = Path(__file__).resolve().parent.parent / "kit"
SHADERS, OUT = KIT / "assets/examplemod/shaders", KIT / "assets/examplemod/textures/ability"
SEEDS = (23, 71, 148)
VERTEX = """#version 150
in vec2 at; out vec2 texel; out vec3 viewPos; out vec4 soft; flat out ivec4 data; uniform vec2 Size;
void main() { gl_Position = vec4(at * 2.0 - 1.0, 0.0, 1.0); texel = at * Size; viewPos = vec3(0.0); soft = vec4(0.0); data = ivec4(0); }"""


def program(ctx, name):
    text = (SHADERS / "core" / (name + ".fsh")).read_text(encoding="utf-8")
    text = re.sub(r"#moj_import <examplemod:([^>]+)>", lambda m: (SHADERS / "include" / m.group(1)).read_text(encoding="utf-8"), text)
    values = {u["name"]: u["values"] for u in json.loads((SHADERS / "core" / (name + ".json")).read_text(encoding="utf-8"))["uniforms"]}
    return ctx.program(vertex_shader=VERTEX, fragment_shader=text), values


def main():
    parts = json.loads((KIT / "parts.json").read_text(encoding="utf-8"))["programs"]
    ctx = moderngl.create_standalone_context(**({"backend": "egl"} if sys.platform.startswith("linux") else {}))
    corners = ctx.buffer(np.array([0, 0, 1, 0, 0, 1, 1, 1], "f4").tobytes())
    OUT.mkdir(parents=True, exist_ok=True)
    for name in sys.argv[1:] or parts:
        part = parts[name]
        if part.get("sheet") is False:
            continue
        w, h = part["cell"]
        rows = part.get("rows") or [[t, {"Age": t}] for t in part["ticks"]]
        prog, start = program(ctx, name)
        sheet = Image.new("LA", (w * part["seeds"], h * len(rows)))
        for y, (_, own) in enumerate(rows):
            for x in range(part["seeds"]):
                values = {**start, "Seed": SEEDS[x], "Size": [w, h], "Indexed": 1, **part["uniforms"], **own}
                for key, value in values.items():
                    if key in prog:
                        prog[key].write(np.array(value if isinstance(value, list) else [value], "f4").tobytes())
                target = ctx.framebuffer([ctx.texture((w, h), 4)])
                target.use()
                target.clear()
                ctx.vertex_array(prog, corners, "at").render(moderngl.TRIANGLE_STRIP)
                cell = np.frombuffer(target.read(components=4), "u1").reshape(h, w, 4)      # row 0 is texel y 0
                sheet.paste(Image.fromarray(np.dstack([cell[..., 0], cell[..., 3]]), "LA"), (x * w, y * h))
        sheet.save(OUT / (name + ".png"), optimize=True)
        print(name, sheet.size)


if __name__ == "__main__":
    main()
