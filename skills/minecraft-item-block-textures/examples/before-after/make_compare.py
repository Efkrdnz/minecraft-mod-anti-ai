#!/usr/bin/env python3
"""make_compare.py - build the before/after sheet for this skill.

"Before" = textures made the way an AI usually makes them, generated in code here
(noise, gradients, black outlines, hue-rotated tiers, a blurred glow).
"After"  = the hand-drawn examples in ../textures/, made with this skill.

Both sides are real 16x16 PNGs shown enlarged with nearest-neighbour. They are not
in-game screenshots: this is a texture-scale comparison, plus a 4x3 wall view for
blocks and a dark and a light slot for items.

Usage (from this folder):  python make_compare.py
Writes: ai/textures/{item,block}/*.png, compare.png, compare_walls.png
Needs Pillow.
"""
import colorsys
import os
import random
import subprocess
import sys

from PIL import Image, ImageDraw, ImageFilter, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
SKILL = os.path.dirname(os.path.dirname(HERE))
AFTER = os.path.join(SKILL, "examples", "textures")
AI = os.path.join(HERE, "ai", "textures")
LINT = os.path.join(os.path.dirname(SKILL), "minecraft-pixel-art", "scripts", "texture_lint.py")
TILE = os.path.join(SKILL, "scripts", "tile_check.py")


# ---------- the "before": what AI code usually produces ----------
def ai_ore(seed=42):
    r = random.Random(seed)
    im = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            g = 110 + r.randrange(40)
            im.putpixel((x, y), (g, g, g, 255))
            if r.random() < 0.12:
                im.putpixel((x, y), (0x5E, 0xE0, 0xFF, 255))
    return im


def ai_ingot():
    im = Image.new("RGBA", (16, 16))
    for y in range(5, 12):
        for x in range(2, 14):
            t = (y - 5) / 6
            v = int(230 - 120 * t)  # smooth top-to-bottom gradient
            im.putpixel((x, y), (v, v, min(255, v + 15), 255))
    for x in range(2, 14):
        im.putpixel((x, 4), (0, 0, 0, 255)); im.putpixel((x, 12), (0, 0, 0, 255))
    for y in range(4, 13):
        im.putpixel((1, y), (0, 0, 0, 255)); im.putpixel((14, y), (0, 0, 0, 255))
    for x in range(4, 12):
        im.putpixel((x, 6), (255, 255, 255, 255))
    return im


def ai_sword(color=(205, 127, 50)):
    im = Image.new("RGBA", (16, 16))
    d = ImageDraw.Draw(im)
    d.rectangle((6, 1, 9, 10), fill=color + (255,), outline=(0, 0, 0, 255))      # blade
    d.line((7, 2, 7, 9), fill=(255, 255, 255, 255))                               # white stripe
    d.rectangle((3, 10, 12, 11), fill=(120, 120, 120, 255), outline=(0, 0, 0, 255))  # guard
    d.rectangle((7, 12, 8, 14), fill=(110, 70, 30, 255), outline=(0, 0, 0, 255))     # handle
    return im


def hue_rotate(im, deg):
    out = im.copy()
    px = out.load()
    for y in range(im.size[1]):
        for x in range(im.size[0]):
            r, g, b, a = px[x, y]
            h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            r2, g2, b2 = colorsys.hsv_to_rgb((h + deg / 360) % 1, s, v)
            px[x, y] = (int(r2 * 255), int(g2 * 255), int(b2 * 255), a)
    return out


def ai_bricks():
    im = Image.new("RGBA", (16, 16), (40, 40, 48, 255))
    d = ImageDraw.Draw(im)
    for row in range(4):
        for col in range(2):
            d.rectangle((col * 8, row * 4, col * 8 + 6, row * 4 + 2), fill=(112, 112, 128, 255))
    d.rectangle((0, 0, 15, 15), outline=(20, 20, 24, 255))  # "depth" ring
    return im


def ai_rune_frames(n=4):
    frames = []
    for f in range(n):
        r = random.Random(f)
        base = Image.new("RGBA", (16, 16))
        for x in range(16):
            for y in range(16):
                v = 60 + r.randrange(50)
                base.putpixel((x, y), (v, v - 15, v + 30, 255))  # purple noise, new every frame
        glow = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        g = ImageDraw.Draw(glow)
        g.line((7, 3, 7, 12), fill=(200, 120, 255, 255))
        g.line((7, 3, 11, 7), fill=(200, 120, 255, 255))
        glow = glow.filter(ImageFilter.GaussianBlur(1.2))
        base.alpha_composite(glow)
        frames.append(base)
    return frames


def strip(frames):
    s = Image.new("RGBA", (16, 16 * len(frames)))
    for i, f in enumerate(frames):
        s.paste(f, (0, i * 16))
    return s


def write_ai():
    os.makedirs(os.path.join(AI, "item"), exist_ok=True)
    os.makedirs(os.path.join(AI, "block"), exist_ok=True)
    sw = ai_sword()
    out = {
        "block/tin_ore.png": ai_ore(),
        "block/deepslate_tin_ore.png": ai_ore(),  # AI reuses the same texture
        "item/tin_ingot.png": ai_ingot(),
        "item/bronze_sword.png": sw,
        "item/cobalt_sword.png": hue_rotate(sw, 180),
        "block/slate_bricks.png": ai_bricks(),
        "block/rune_stone.png": strip(ai_rune_frames()),
    }
    for k, im in out.items():
        im.save(os.path.join(AI, k))
    with open(os.path.join(AI, "block/rune_stone.png.mcmeta"), "w") as f:
        f.write('{"animation": {"frametime": 2, "interpolate": true}}\n')


# ---------- counting warnings with the set's own tools ----------
def warnings(path, block):
    n = 0
    for script, extra in ((LINT, []), (TILE, ["--framed"] if "rune" in path else [])):
        if script == TILE and not block:
            continue
        res = subprocess.run([sys.executable, script, path] + extra, capture_output=True, text=True)
        n += sum(1 for line in res.stdout.splitlines() if line.strip().startswith("- "))
    return n


# ---------- drawing the sheet ----------
def font(size):
    # a font with Turkish letters (ç ğ ı ö ş ü); falls back to Pillow's default
    for name in ("DejaVuSans.ttf", "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
                 "arial.ttf", "C:/Windows/Fonts/segoeui.ttf", "/System/Library/Fonts/Helvetica.ttc"):
        try:
            return ImageFont.truetype(name, size)
        except OSError:
            continue
    try:
        return ImageFont.load_default(size=size)
    except TypeError:
        return ImageFont.load_default()


BG = (34, 34, 38, 255)
TXT = (230, 230, 230, 255)
BAD = (235, 110, 100, 255)
GOOD = (120, 210, 130, 255)
S = 8  # 16 px -> 128 px


def first_frame(im):
    return im.crop((0, 0, 16, 16)) if im.size[1] > 16 else im


def frames_of(im):
    return [im.crop((0, i * 16, 16, i * 16 + 16)) for i in range(im.size[1] // 16)]


def big(im, s=S):
    return im.resize((im.size[0] * s, im.size[1] * s), Image.NEAREST)


def wall(tile, cols=4, rows=3, s=4):
    w = Image.new("RGBA", (16 * cols, 16 * rows))
    for x in range(cols):
        for y in range(rows):
            w.paste(tile, (x * 16, y * 16))
    return big(w, s)


def item_cell(im):
    """item on a dark inventory slot and on a light background, enlarged"""
    cell = Image.new("RGBA", (18 * 2 + 4, 18), (0, 0, 0, 0))
    dark = Image.new("RGBA", (18, 18), (139, 139, 139, 255))
    ImageDraw.Draw(dark).rectangle((0, 0, 17, 17), outline=(55, 55, 55, 255))
    light = Image.new("RGBA", (18, 18), (236, 236, 228, 255))
    for i, b in enumerate((dark, light)):
        b.alpha_composite(im, (1, 1))
        cell.paste(b, (i * 22, 0))
    return big(cell, 5)


ROWS = [
    ("tin_ore", "block", "Cevher / ore"),
    ("deepslate_tin_ore", "block", "Deepslate cevher"),
    ("tin_ingot", "item", "Külçe / ingot"),
    ("bronze_sword", "item", "Kılıç tier 1"),
    ("cobalt_sword", "item", "Kılıç tier 2"),
    ("slate_bricks", "block", "Tuğla / bricks"),
    ("rune_stone", "block", "Animasyonlu rün"),
]


def main():
    write_ai()
    f_big, f_mid, f_small = font(26), font(18), font(15)
    label_w, col_w, row_h = 230, 560, 230
    W = label_w + 2 * col_w + 40
    H = 120 + row_h * len(ROWS)
    sheet = Image.new("RGBA", (W, H), BG)
    d = ImageDraw.Draw(sheet)
    d.text((20, 18), "minecraft-item-block-textures: önce / sonra", font=f_big, fill=TXT)
    d.text((20, 54), "Gerçek 16x16 PNG'ler, 8x büyütülmüş (oyun içi ekran görüntüsü değil). "
           "Sayılar: texture_lint + tile_check uyarı sayısı.", font=f_small, fill=(180, 180, 180, 255))
    d.text((label_w, 84), "ÖNCE: yapay zekâ varsayılanı (kodla üretilmiş)", font=f_mid, fill=BAD)
    d.text((label_w + col_w + 20, 84), "SONRA: bu skill ile, elle yerleştirilmiş pikseller", font=f_mid, fill=GOOD)
    walls = []
    for i, (name, kind, label) in enumerate(ROWS):
        y = 120 + i * row_h
        d.line((20, y - 6, W - 20, y - 6), fill=(60, 60, 66, 255))
        d.text((20, y + 10), label, font=f_mid, fill=TXT)
        for j, root in enumerate((AI, AFTER)):
            path = os.path.join(root, kind, name + ".png")
            im = Image.open(path).convert("RGBA")
            x = label_w + j * (col_w + 20)
            if name == "rune_stone":
                fr = frames_of(im)
                for k, f in enumerate(fr[:4]):
                    sheet.alpha_composite(big(f, 6), (x + k * 102, y))
                note = f"{len(fr)} kare" + (", interpolate açık, her kare yeni gürültü" if root == AI
                                            else ", 0-1-2-1 sırası, sadece rün değişiyor")
            elif kind == "block":
                sheet.alpha_composite(big(im), (x, y))
                sheet.alpha_composite(wall(im, 4, 3, 3), (x + 140, y))
                note = "tek blok + duvar görünümü"
            else:
                sheet.alpha_composite(big(im), (x, y))
                sheet.alpha_composite(item_cell(im), (x + 140, y + 20))
                note = "koyu slot ve açık zemin, 5x"
            n = warnings(path, kind == "block")
            d.text((x, y + 196), f"{n} uyarı  ·  {note}", font=f_small, fill=BAD if n else GOOD)
            if kind == "block" and name != "rune_stone":
                walls.append((label, j, wall(first_frame(im), 6, 4, 4)))
    sheet.convert("RGB").save(os.path.join(HERE, "compare.png"))

    # second sheet: just the walls, larger, since blocks are seen as walls
    pairs = [w for w in walls]
    wh = pairs[0][2].size[1]
    ww = pairs[0][2].size[0]
    Wl = 40 + 2 * ww + 40
    Hl = 90 + (wh + 50) * (len(pairs) // 2)
    sh = Image.new("RGBA", (Wl, Hl), BG)
    dd = ImageDraw.Draw(sh)
    dd.text((20, 18), "Duvar görünümü (blok 6x4 döşenmiş, 4x): önce / sonra", font=f_big, fill=TXT)
    for k in range(0, len(pairs), 2):
        y = 70 + (k // 2) * (wh + 50)
        dd.text((20, y), pairs[k][0], font=f_mid, fill=TXT)
        sh.alpha_composite(pairs[k][2], (20, y + 26))
        sh.alpha_composite(pairs[k + 1][2], (40 + ww, y + 26))
    sh.convert("RGB").save(os.path.join(HERE, "compare_walls.png"))
    print(os.path.join(HERE, "compare.png"))
    print(os.path.join(HERE, "compare_walls.png"))


if __name__ == "__main__":
    main()
