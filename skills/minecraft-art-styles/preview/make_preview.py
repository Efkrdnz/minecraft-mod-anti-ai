#!/usr/bin/env python3
"""make_preview.py - before/after MOCKUP for the minecraft-art-styles skill.

BEFORE: the generic AI UI kit (translucent black box, 1 px accent border, flat fill
        bar, "Mana: 13/20" text, bordered boxes for slots, square dust dots),
        recolored orange, cyan and purple. It still looks like one overlay.
AFTER:  the same kit - nine-sliced panel, gauge cropped to 60 %, icon row with a
        half icon, slot + ready slot with the style's ability icon, 4 particle
        frames - built from assets/<style>/*.grid for all 12 styles.

Uses load() and nine_slice() from ../scripts/render_gallery.py (which reads the grids
with minecraft-pixel-art/scripts/pixelgrid.py). Nearest-neighbor scaling, GUI scale 4.

Usage: python make_preview.py      (writes before_after.png next to this file)
Needs Pillow.
"""
import importlib.util
import os
import sys
import re

from PIL import Image, ImageDraw, ImageFont

sys.dont_write_bytecode = True  # importing sibling scripts must not leave __pycache__ in the repo
HERE = os.path.dirname(os.path.abspath(__file__))
SKILL = os.path.dirname(HERE)
SKILLS = os.path.dirname(SKILL)
OUT = os.path.join(HERE, "before_after.png")
S = 4


def _load(name, path):
    spec = importlib.util.spec_from_file_location(name, path)
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod


gallery = _load("render_gallery", os.path.join(SKILL, "scripts", "render_gallery.py"))
mock = _load("bt_mock", os.path.join(SKILLS, "minecraft-books-tooltips", "examples", "before_after", "make_mockup.py"))

CW, CH = 156, 56          # one kit cell in GUI px
CELL_BG = (46, 46, 52, 255)
STYLES = ["vanilla", "rustic", "arcane", "tech", "nature", "eldritch",
          "infernal", "frost", "celestial", "steampunk", "system", "cozy"]


def style_title(sid):
    try:
        with open(os.path.join(SKILL, "styles", sid + ".md"), encoding="utf-8") as f:
            m = re.match(r"#\s*(.+?)\s+\(id:", f.readline())
            return m.group(1) if m else sid
    except OSError:
        return sid


def kit_after(sid):
    a = {n: gallery.load(sid, n) for n in gallery.FILES}
    img = Image.new("RGBA", (CW, CH), CELL_BG)
    img.alpha_composite(gallery.nine_slice(a["panel"][0], 60, 48), (3, 4))
    empty, full = a["bar"][0], a["bar"][1]
    img.alpha_composite(empty, (70, 5))
    img.alpha_composite(full.crop((0, 0, 29, 7)), (70, 5))           # 60 %, whole pixels
    fi, hi, ei = a["resource_icon"][:3]
    for i in range(10):
        img.alpha_composite(fi if i < 6 else hi if i == 6 else ei, (70 + i * 8, 16))
    for k, sx in enumerate((70, 92)):
        img.alpha_composite(a["slot"][k], (sx, 29))
        img.alpha_composite(a["ability_icon"][0], (sx + 1, 30))
    for i, fr in enumerate(a["particle"][:4]):
        img.alpha_composite(fr, (114 + i * 10, 34))
    return img


def kit_before(accent):
    img = Image.new("RGBA", (CW, CH), CELL_BG)
    ov = Image.new("RGBA", (CW, CH))
    od = ImageDraw.Draw(ov)
    od.rectangle([3, 4, 62, 51], fill=(0, 0, 0, 170))
    od.rectangle([70, 5, 117, 11], fill=(0, 0, 0, 200))
    for sx in (70, 92):
        od.rectangle([sx, 29, sx + 17, 46], fill=(0, 0, 0, 170))
    img.alpha_composite(ov)
    d = ImageDraw.Draw(img)
    a = accent + (255,)
    d.rectangle([3, 4, 62, 51], outline=a)
    d.rectangle([70, 5, 117, 11], outline=a)
    d.rectangle([72, 7, 72 + 26, 9], fill=a)                          # flat fill
    mock.draw_text(img, 70, 17, "Mana: 13/20", (255, 255, 255, 255))
    for sx, ch in ((70, "F"), (92, "D")):
        d.rectangle([sx, 29, sx + 17, 46], outline=a)
        mock.draw_text(img, sx + 7, 34, ch, a)
    for i, r in enumerate((3, 3, 2, 1)):                               # dust dot shrinking
        cx, cy = 114 + i * 10 + 4, 38
        x0, y0 = cx - r // 2, cy - r // 2
        d.rectangle([x0, y0, x0 + r - 1, y0 + r - 1], fill=a)
    return img


def font(size, bold=False):
    name = "DejaVuSans-Bold.ttf" if bold else "DejaVuSans.ttf"
    return ImageFont.truetype(os.path.join("/usr/share/fonts/truetype/dejavu", name), size)


def main():
    pad = 24
    cw, ch = CW * S, CH * S
    W = pad * 4 + cw * 3
    rows = (len(STYLES) + 2) // 3
    H = 140 + 40 + ch + 70 + 130 + rows * (40 + ch + 16) + 80
    canvas = Image.new("RGBA", (W, H), (30, 30, 34, 255))
    d = ImageDraw.Draw(canvas)

    d.text((pad, 20), "Before (typical AI)", font=font(36, True), fill=(255, 140, 60, 255))
    d.text((pad, 72), "One generic AI kit, recolored three times. Different color, same look.",
           font=font(24), fill=(215, 215, 215, 255))
    y = 120
    for k, (name, col) in enumerate((("orange", (255, 136, 0)), ("cyan", (0, 230, 255)),
                                     ("purple", (190, 70, 255)))):
        x = pad + k * (cw + pad)
        d.text((x, y), name, font=font(24, True), fill=col + (255,))
        canvas.alpha_composite(kit_before(col).resize((cw, ch), Image.NEAREST), (x, y + 38))
    y += 38 + ch + 14
    d.text((pad, y), "Flat box + 1 px border, flat fill, numbers instead of icons, letters in boxes, square dots.",
           font=font(22), fill=(170, 170, 170, 255))
    y += 60
    d.line([pad, y, W - pad, y], fill=(70, 70, 78, 255), width=2)
    y += 24
    d.text((pad, y), "After (with this skill)", font=font(36, True), fill=(110, 190, 255, 255))
    d.text((pad, y + 52), "The same kit in all 12 styles: nine-slice panel, gauge, icon row, slot + icon, "
           "4 particle frames.", font=font(24), fill=(215, 215, 215, 255))
    y += 104
    for i, sid in enumerate(STYLES):
        r, c = divmod(i, 3)
        x = pad + c * (cw + pad)
        yy = y + r * (40 + ch + 16)
        d.text((x, yy), style_title(sid), font=font(24, True), fill=(235, 235, 235, 255))
        tw = d.textlength(style_title(sid), font=font(24, True))
        d.text((x + tw + 12, yy + 3), sid, font=font(20), fill=(150, 150, 150, 255))
        canvas.alpha_composite(kit_after(sid).resize((cw, ch), Image.NEAREST), (x, yy + 38))
    d.text((pad, H - 62), "Mockup drawn from the skill's own assets, not an in-game screenshot.",
           font=font(22), fill=(225, 225, 225, 255))
    d.text((pad, H - 32), "After: every pixel comes from assets/<style>/*.grid. Before: drawn with fill() "
           "and text, the way the AI code does it. GUI scale 4.", font=font(18), fill=(150, 150, 150, 255))
    canvas.convert("RGB").save(OUT)
    print(OUT)


if __name__ == "__main__":
    main()
