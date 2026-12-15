#!/usr/bin/env python3
"""make_preview.py - overview poster for the minecraft-anti-ai-style skill.

Four rows, each BEFORE (typical AI) vs AFTER (following the skill set):
  1. UI:       corner "AI panel" with "Mana: 13/20"  vs  mana orbs in the HUD stack
               (drawn by ../../minecraft-gui-hud/preview/make_preview.py).
  2. Effect:   one frame of a perfect 360-degree ring of dust dots  vs  a few drawn
               sprites (shockwave ring, smoke, sparks, ember) from
               minecraft-ability-vfx/examples/particles/*.grid and
               minecraft-pixel-art/examples/ember.grid.
  3. Texture:  a 16x16 sword filled with a noisy gradient (generated with random
               noise, soft edges, black outline)  vs  art/void_blade.grid, hand-placed.
  4. Tooltip:  "* Ethereal Blade of the Void *" with purple italic lore  vs
               "Void Blade" and one gray line.

Pixel art is read with minecraft-pixel-art/scripts/pixelgrid.py. The 5x7 font and the
vanilla slot/tooltip look come from minecraft-books-tooltips/examples/before_after/
make_mockup.py. Nearest-neighbor scaling, GUI scale 3. World, figure and font are
stand-ins, not Minecraft's textures.

Usage: python make_preview.py      (writes before_after.png next to this file)
Needs Pillow.
"""
import importlib.util
import os
import sys
import random

from PIL import Image, ImageDraw, ImageFilter, ImageFont

sys.dont_write_bytecode = True  # importing sibling scripts must not leave __pycache__ in the repo
HERE = os.path.dirname(os.path.abspath(__file__))
SKILLS = os.path.dirname(os.path.dirname(HERE))
OUT = os.path.join(HERE, "before_after.png")
S = 3  # GUI scale


def _load(name, path):
    spec = importlib.util.spec_from_file_location(name, path)
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod


pixelgrid = _load("pixelgrid", os.path.join(SKILLS, "minecraft-pixel-art", "scripts", "pixelgrid.py"))
mock = _load("bt_mock", os.path.join(SKILLS, "minecraft-books-tooltips", "examples", "before_after", "make_mockup.py"))
hud = _load("gui_hud_preview", os.path.join(SKILLS, "minecraft-gui-hud", "preview", "make_preview.py"))

# a crisp 7x7 four-point star, so the symbol draws as pixels instead of a blurry fallback
mock.G["✦"] = ("...X...", "...X...", "..XXX..", "XXXXXXX", "..XXX..", "...X...", "...X...")


def grid(path):
    pal, frames, w, h = pixelgrid.parse_grid(path)
    return [pixelgrid.render(f, pal, w, h) for f in frames]


VFX = os.path.join(SKILLS, "minecraft-ability-vfx", "examples", "particles")
RING = grid(os.path.join(VFX, "shockwave_ring.grid"))
SMOKE = grid(os.path.join(VFX, "smoke_puff.grid"))
SPARK = grid(os.path.join(VFX, "spark.grid"))
EMBER = grid(os.path.join(SKILLS, "minecraft-pixel-art", "examples", "ember.grid"))
BLADE = grid(os.path.join(HERE, "art", "void_blade.grid"))[0]

WHITE = (255, 255, 255, 255)
CELL_BG = (46, 46, 52, 255)


# ---------------------------------------------------------------- 2. effect
def night_scene(W=300, H=100):
    img = Image.new("RGBA", (W, H), (34, 38, 72, 255))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 70, W, H], fill=(92, 84, 76, 255))
    d.rectangle([0, 70, W, 71], fill=(70, 120, 56, 255))
    for y in range(74, H, 4):
        for x in range((y * 5) % 11, W, 11):
            img.putpixel((x, y), (78, 70, 64, 255))
    return img


def figure(img, cx, feet):
    """Plain stand-in player: head, body, arms, legs."""
    d = ImageDraw.Draw(img)
    d.rectangle([cx - 4, feet - 10, cx + 3, feet - 1], fill=(52, 54, 110, 255))      # legs
    d.line([cx, feet - 10, cx, feet - 1], fill=(40, 42, 90, 255))
    d.rectangle([cx - 4, feet - 22, cx + 3, feet - 11], fill=(64, 128, 160, 255))    # body
    d.rectangle([cx - 8, feet - 22, cx - 5, feet - 11], fill=(190, 140, 100, 255))   # arms
    d.rectangle([cx + 4, feet - 22, cx + 7, feet - 11], fill=(170, 124, 88, 255))
    d.rectangle([cx - 4, feet - 30, cx + 3, feet - 23], fill=(196, 150, 110, 255))   # head
    d.rectangle([cx - 4, feet - 30, cx + 3, feet - 28], fill=(70, 46, 30, 255))      # hair
    d.point([(cx - 2, feet - 26), (cx + 1, feet - 26)], fill=(40, 40, 80, 255))


def effect_before():
    import math
    img = night_scene()
    cx, cy, rx, ry = 150, 74, 74, 13
    pts = [(cx + rx * math.cos(2 * math.pi * i / 48), cy + ry * math.sin(2 * math.pi * i / 48)) for i in range(48)]
    d = ImageDraw.Draw(img)
    col = (255, 140, 30, 255)
    for x, y in pts:                      # back half behind the player
        if y < cy:
            d.rectangle([round(x) - 1, round(y) - 1, round(x), round(y)], fill=col)
    figure(img, cx, 76)
    d = ImageDraw.Draw(img)
    for x, y in pts:
        if y >= cy:
            d.rectangle([round(x) - 1, round(y) - 1, round(x), round(y)], fill=col)
    return img


def put(img, sprite, x, y, k=2):
    img.alpha_composite(sprite.resize((sprite.width * k, sprite.height * k), Image.NEAREST), (x, y))


def effect_after():
    img = night_scene()
    put(img, RING[2], 150 - 24, 62 - 24, 3)       # shockwave, behind the player
    figure(img, 150, 76)
    put(img, SMOKE[2], 116, 58)                   # uneven: big puff left, small right
    put(img, SMOKE[3], 170, 62)
    put(img, SMOKE[1], 186, 64, 1)
    put(img, SPARK[1], 126, 40)
    put(img, SPARK[2], 172, 34)
    put(img, SPARK[0], 184, 48, 1)
    put(img, EMBER[0], 138, 62, 1)
    put(img, EMBER[1], 160, 66, 1)
    return img


# ---------------------------------------------------------------- 3. texture
def noisy_sword():
    """What generated art looks like: same silhouette, gradient + random noise,
    soft (antialiased) edges, pure black outline."""
    rnd = random.Random(7)
    mask = BLADE.split()[3].point(lambda a: 255 if a else 0)
    big = mask.resize((64, 64), Image.NEAREST).filter(ImageFilter.GaussianBlur(2.2))
    col = Image.new("RGBA", (64, 64))
    px = col.load()
    for y in range(64):
        for x in range(64):
            t = (x + (63 - y)) / 126.0
            n = rnd.randint(-45, 45)
            r = int(40 + 200 * (1 - t)) + n
            g = int(220 * t) + n
            b = 255 + n // 2
            px[x, y] = (max(0, min(255, r)), max(0, min(255, g)), max(0, min(255, b)), 255)
    col.putalpha(big)
    small = col.resize((16, 16), Image.BILINEAR)
    sp = small.load()
    out = small.copy()
    op = out.load()
    for y in range(16):
        for x in range(16):
            if sp[x, y][3] < 40:
                near = any(0 <= x + dx < 16 and 0 <= y + dy < 16 and sp[x + dx, y + dy][3] >= 40
                           for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                op[x, y] = (0, 0, 0, 255) if near else (0, 0, 0, 0)
    return out


def colors(img):
    data = img.get_flattened_data() if hasattr(img, "get_flattened_data") else img.getdata()
    return sorted({p for p in data if p[3] > 0}, key=lambda c: (c[3] < 255, sum(c[:3])))


def texture_cell(sprite):
    W, H = 900, 300
    img = Image.new("RGBA", (W, H), CELL_BG)
    d = ImageDraw.Draw(img)
    big = 16 * 16
    d.rectangle([36, 20, 36 + big + 7, 20 + big + 7], fill=(139, 139, 139, 255))
    img.alpha_composite(sprite.resize((big, big), Image.NEAREST), (40, 24))
    # game size: in a vanilla slot at GUI scale 4
    sx, sy = 360, 40
    slot = Image.new("RGBA", (18, 18))
    mock.slot(slot, 0, 0)
    slot.alpha_composite(sprite, (1, 1))
    img.alpha_composite(slot.resize((72, 72), Image.NEAREST), (sx, sy))
    f = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", 22)
    d.text((sx + 90, sy + 22), "in a slot, GUI scale 4", font=f, fill=(190, 190, 190, 255))
    cs = colors(sprite)
    d.text((sx, 150), f"{len(cs)} colors" + ("" if len(cs) <= 20 else ", 20 shown"), font=f,
           fill=(230, 230, 230, 255))
    for i, c in enumerate(cs[:20]):
        x = sx + (i % 10) * 46
        y = 186 + (i // 10) * 46
        d.rectangle([x, y, x + 39, y + 39], fill=(80, 80, 86, 255))
        swatch = Image.new("RGBA", (36, 36), c)
        img.alpha_composite(swatch, (x + 2, y + 2))
    return img


# ---------------------------------------------------------------- 4. tooltip
def tooltip_scene(lines, sprite, W=300, H=70):
    img = Image.new("RGBA", (W, H), (106, 90, 70, 255))
    d = ImageDraw.Draw(img)
    for yy in range(0, H, 16):
        for xx in range(0, W, 16):
            if (xx // 16 + yy // 16) % 2:
                d.rectangle([xx, yy, xx + 15, yy + 15], fill=(98, 82, 64, 255))
    img.alpha_composite(Image.new("RGBA", (W, H), (0, 0, 0, 110)))
    mock.slot(img, 10, 24)
    img.alpha_composite(sprite, (11, 25))
    x, y = 40, 12
    widths = [mock.text_width(t) + (len(t) if b else 0) + (2 if it else 0) for t, _, b, it in lines]
    w = max(widths) + 2
    h = 8 + (len(lines) - 1) * 10 + (2 if len(lines) > 1 else 0)
    # vanilla tooltip box (mock.tooltip with no text), then the lines, italic ones sheared
    mock.tooltip(img, x, y, [(" " * max(1, (w + 1) // 4), WHITE, False)] + [("", WHITE, False)] * (len(lines) - 1))
    cy = y
    for i, (t, col, bold, italic) in enumerate(lines):
        if italic:
            layer = Image.new("RGBA", (w + 8, 10))
            mock.draw_text(layer, 0, 0, t, col, shadow=True)
            sheared = Image.new("RGBA", layer.size)
            for ry in range(10):
                row = layer.crop((0, ry, layer.width, ry + 1))
                sheared.alpha_composite(row, ((8 - ry) // 4, ry))
            img.alpha_composite(sheared, (x, cy))
        else:
            mock.draw_text(img, x, cy, t, col, shadow=True, bold=bold)
        cy += 10 + (2 if i == 0 else 0)
    return img


def tooltip_before(sprite):
    lp, dp = (255, 85, 255, 255), (170, 0, 170, 255)
    return tooltip_scene([
        ("✦ Ethereal Blade of the Void ✦", lp, True, False),
        ("Forged in the heart of a dying star,", dp, False, True),
        ("it hungers for the souls of the fallen.", dp, False, True),
        ("Unleash the power of the Void!", dp, False, True),
    ], sprite)


def tooltip_after(sprite):
    return tooltip_scene([
        ("Void Blade", WHITE, False, False),
        ("Heals you a little on each hit", (170, 170, 170, 255), False, False),
    ], sprite)


# ---------------------------------------------------------------- canvas
def font(size, bold=False):
    name = "DejaVuSans-Bold.ttf" if bold else "DejaVuSans.ttf"
    return ImageFont.truetype(os.path.join("/usr/share/fonts/truetype/dejavu", name), size)


def up(img):
    return img.resize((img.width * S, img.height * S), Image.NEAREST)


def main():
    noisy = noisy_sword()
    rows = [
        ("1  UI", up(hud.hud_before(300, 100)), up(hud.hud_after(300, 100)),
         "Corner box, orange border, flat fill, numbers.",
         "Mana orbs in the vanilla HUD stack, no numbers."),
        ("2  Ability effect (one frame)", up(effect_before()), up(effect_after()),
         "48 dust particles placed with cos/sin: a perfect ring.",
         "A few drawn, frame-animated sprites, placed unevenly."),
        ("3  Item texture", texture_cell(noisy), texture_cell(BLADE),
         "Gradient + random noise, soft edges, black outline.",
         "Hand-placed pixels, one hue-shifted ramp, own-color outline."),
        ("4  Item name and tooltip", up(tooltip_before(noisy)), up(tooltip_after(BLADE)),
         "Epic name, ✦ symbols, purple italic lore.",
         "Plain name, one gray line that says what it does."),
    ]
    pad, cw = 24, 300 * S
    W = pad * 3 + cw * 2
    H = 84 + sum(40 + r[1].height + 50 for r in rows) + 70
    canvas = Image.new("RGBA", (W, H), (30, 30, 34, 255))
    d = ImageDraw.Draw(canvas)
    d.text((pad, 20), "Before (typical AI)", font=font(36, True), fill=(255, 140, 60, 255))
    d.text((pad * 2 + cw, 20), "After (with this skill)", font=font(36, True), fill=(110, 190, 255, 255))
    y = 84
    for title, a, b, na, nb in rows:
        d.text((pad, y), title, font=font(26, True), fill=(225, 225, 225, 255))
        y += 40
        canvas.alpha_composite(a, (pad, y))
        canvas.alpha_composite(b, (pad * 2 + cw, y))
        y += a.height + 8
        d.text((pad, y), na, font=font(22), fill=(200, 200, 200, 255))
        d.text((pad * 2 + cw, y), nb, font=font(22), fill=(200, 200, 200, 255))
        y += 42
    d.text((pad, H - 58), "Mockup drawn from the skill's own assets, not an in-game screenshot.",
           font=font(22), fill=(225, 225, 225, 255))
    d.text((pad, H - 30), "World, player figure, hotbar, hearts, food and font are simple stand-ins. GUI scale 3.",
           font=font(18), fill=(150, 150, 150, 255))
    canvas.convert("RGB").save(OUT)
    print(OUT)


if __name__ == "__main__":
    main()
