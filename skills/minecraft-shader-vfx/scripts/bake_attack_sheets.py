#!/usr/bin/env python3
"""Render the attack shaders outside the game, tick by tick.

  python bake_attack_sheets.py fallback    transparent sprite sheets at 1 texel = 1 pixel, for shader packs
  python bake_attack_sheets.py fallback slash_arc=frost,rose beam=tide       only these, in these ramp rows
  python bake_attack_sheets.py preview slash_arc beam     contact sheets on day, night and sand grounds, in ./preview_out

Needs: pip install moderngl numpy pillow. Uses the real .vsh and .fsh files; #moj_import is
resolved from shaders/include. It checks shape and timing, not the Minecraft side.
"""
import re
import sys
from pathlib import Path

import moderngl
import numpy as np
from PIL import Image, ImageDraw
import json

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "assets" / "examplemod"
CORE, INC = ASSETS / "shaders" / "core", ASSETS / "shaders" / "include"
ROW = dict(steel=0, ember=1, frost=2, storm=3, void=4, venom=5, rose=6, gold=7, ink=8, tide=9, dust=10, moss=11)

# name: quad size in texels, life in ticks, ticks to show, ramp rows to show
FX = {
    "slash_arc":    dict(size=(56, 36), life=6, ticks=range(6), rows=["frost", "rose", "steel"]),
    "cut_line":     dict(size=(96, 14), life=10, ticks=[0, 1, 3, 5, 6, 8, 9], rows=["steel", "void", "gold"]),
    "orb_core":     dict(size=(20, 16), life=40, ticks=[0, 2, 4, 6, 8, 10], rows=["ember", "void", "tide"]),
    "trail":        dict(size=(200, 10), life=56, ticks=[0, 1, 2, 3, 4, 5], rows=["ember", "void", "tide"], span=(140, 200)),
    "beam":         dict(size=(112, 32), life=20, ticks=[0, 1, 2, 6, 9, 16, 17, 18, 19], rows=["tide", "gold"]),
    "bolt":         dict(size=(96, 28), life=6, ticks=range(6), rows=["storm", "gold", "venom"]),
    "dash_streaks": dict(size=(80, 28), life=8, ticks=range(8), rows=["steel", "void"]),
    "impact_burst": dict(size=(40, 40), life=6, ticks=range(6), rows=["ember", "frost", "ink"]),
    "ground_crack": dict(size=(64, 64), life=60, ticks=[0, 1, 2, 6, 10, 20, 46, 54], rows=["ember", "void", "dust"]),
    "slam_wave":    dict(size=(96, 96), life=8, ticks=range(8), rows=["dust", "steel"]),
}
GROUNDS = [((126, 170, 90), 1.0), ((34, 38, 58), 0.35), ((219, 207, 163), 1.0)]


def load(path):
    def imp(m):
        return load(INC / m.group(1).split(":")[-1])
    return re.sub(r'(?m)^#moj_import\s*[<"]([^>"]+)[>"]', imp, path.read_text(encoding="utf-8"))


class Renderer:
    def __init__(self):
        for backend in ("egl", None):
            try:
                kw = {"backend": backend} if backend else {}
                self.ctx = moderngl.create_context(standalone=True, **kw)
                break
            except Exception:
                continue
        ramps = Image.open(ASSETS / "textures" / "vfx" / "ramps.png").convert("RGBA")
        self.ramps = self.ctx.texture(ramps.size, 4, ramps.tobytes())
        self.ramps.filter = (moderngl.NEAREST, moderngl.NEAREST)
        self.progs = {}

    def prog(self, name):
        if name not in self.progs:
            p = self.ctx.program(vertex_shader=load(CORE / "attack_quad.vsh"), fragment_shader=load(CORE / f"{name}.fsh"))
            spec = json.loads((CORE / f"{name}.json").read_text())
            for u in spec["uniforms"]:
                if u["name"] in p:
                    v = u["values"]
                    p[u["name"]].value = v[0] if len(v) == 1 else tuple(v)
                else:
                    print(f"  note: {name}.json lists {u['name']}, which the shader does not use")
            self.progs[name] = p
        return self.progs[name]

    def draw(self, name, size, age, life, seed, row, light=1.0, span=None, knob=0.0):
        p = self.prog(name)
        x0, x1 = span or (0, size[0])
        w, h = x1 - x0, size[1]
        fbo = self.ctx.framebuffer([self.ctx.texture((w, h), 4)])
        fbo.use()
        fbo.clear(0, 0, 0, 0)
        if "ProjMat" in p:
            p["ProjMat"].value = (1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1)
        if "FogStart" in p:
            p["FogStart"].value, p["FogEnd"].value = 100.0, 200.0
        lv = int(light * 255)
        lm = self.ctx.texture((16, 16), 4, bytes([lv, lv, min(255, lv + 12), 255]) * 256)
        self.ramps.use(0)
        lm.use(2)
        for s, n in (("Sampler0", 0), ("Sampler2", 2)):
            if s in p:
                p[s].value = n
        col = (age / 255, seed / 255, life / 255, row / 255)
        f, i = [], []
        for sx, sy in ((-1, -1), (1, -1), (-1, 1), (1, 1)):
            f += [sx, sy, 0, *col, x0 if sx < 0 else x1, 0 if sy < 0 else h, knob, 0, 1]
            i += [size[0], size[1], 240, 240]
        vf = self.ctx.buffer(np.array(f, "f4").tobytes())
        vi = self.ctx.buffer(np.array(i, "i4").tobytes())
        fmt = [("Position", "3f"), ("Color", "4f"), ("UV0", "2f"), ("Normal", "3f")]
        fs = " ".join(s if n in p else {"3f": "12x", "4f": "16x", "2f": "8x"}[s] for n, s in fmt)
        content = [(vf, fs, *[n for n, _ in fmt if n in p])]
        ints = [n for n in ("UV1", "UV2") if n in p]
        if ints:
            content.append((vi, " ".join("2i" if n in p else "8x" for n in ("UV1", "UV2")), *ints))
        self.ctx.vertex_array(p, content).render(moderngl.TRIANGLE_STRIP)
        img = Image.frombytes("RGBA", (w, h), fbo.read(components=4)).transpose(Image.FLIP_TOP_BOTTOM)
        return img


def preview(r, names):
    out = Path("preview_out")
    out.mkdir(exist_ok=True)
    for name in names:
        d = FX[name]
        x0, x1 = d.get("span", (0, d["size"][0]))
        w, h, ticks = x1 - x0, d["size"][1], list(d["ticks"])
        z = 4 if w <= 64 else 3
        cell = (w * z + 8, h * z + 8)
        cols = len(ticks) if cell[0] * len(ticks) < 2200 else (len(ticks) + 1) // 2
        lines = -(-len(ticks) // cols)
        sheet = Image.new("RGB", (cols * cell[0], len(d["rows"]) * lines * cell[1]), (20, 20, 20))
        for ri, rn in enumerate(d["rows"]):
            bg, light = GROUNDS[ri % len(GROUNDS)]
            for ti, t in enumerate(ticks):
                tile = Image.new("RGBA", (w * z + 6, h * z + 6), bg + (255,))
                img = r.draw(name, d["size"], t, d["life"], 23 + ri * 41, ROW[rn], light, d.get("span"), 1.0 - ri % 2)
                big = img.resize((w * z, h * z), Image.NEAREST)
                tile.alpha_composite(big, (3, 3))
                ImageDraw.Draw(tile).text((4, 2), f"t{t}", fill=(255, 255, 255) if light < .5 else (0, 0, 0))
                sheet.paste(tile.convert("RGB"), ((ti % cols) * cell[0], (ri * lines + ti // cols) * cell[1]))
        sheet.save(out / f"{name}.png")
        print("preview", name, sheet.size)


def fallback(r, names):
    out = ASSETS / "textures" / "vfx" / "fallback"
    out.mkdir(exist_ok=True)
    for name in names:
        name, _, rows = name.partition("=")
        d = FX[name]
        w = min(d["size"][0], 200) if not d.get("span") else d["span"][1] - d["span"][0]
        ticks, h = list(d["ticks"]), d["size"][1]
        for rn in rows.split(",") if rows else ROW:
            sheet = Image.new("RGBA", (w * 3, h * len(ticks)))
            for s in range(3):
                for ti, t in enumerate(ticks):
                    sheet.paste(r.draw(name, d["size"], t, d["life"], 23 + s * 41, ROW[rn], 1.0, d.get("span")), (s * w, ti * h))
            sheet.save(out / f"{name}_{rn}.png")
            print("fallback", name, sheet.size, "3 seeds across, ticks", ticks, "down")


if __name__ == "__main__":
    mode = sys.argv[1] if len(sys.argv) > 1 else "preview"
    pick = sys.argv[2:] or list(FX)
    {"preview": preview, "fallback": fallback}[mode](Renderer(), pick)
