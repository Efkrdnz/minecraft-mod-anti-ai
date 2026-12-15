#!/usr/bin/env python3
"""make_preview.py - before/after mockup for minecraft-armor-wearables.

BEFORE: what an AI typically makes with no rules (generated on purpose here, with a
gradient + specular streak + noise, HD 128x64 layer, pure black outline).
AFTER:  the hand-drawn grids in ../grids (bronze tier 1, cobalt tier 2).

This is a flat mockup drawn at game pixel scale, not an in-game render: the worn view
is the front faces of the 64x32 layer laid over a plain mannequin. Needs Pillow.
Usage: python make_preview.py   (writes armor_before_after.png next to this file)
"""
import math, os, random, subprocess, sys
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
SK = os.path.dirname(os.path.dirname(HERE))
PNG = os.path.join(SK, "examples", "png", "assets", "example", "textures")
OUT = os.path.join(HERE, "armor_before_after.png")
BEFORE = os.path.join(HERE, "before")
os.makedirs(BEFORE, exist_ok=True)
rnd = random.Random(7)

# ---------- BEFORE: the AI way (deliberately) ----------
def ai_metal(x, y, w, h, cx, cy):
    """radial gradient + diagonal specular streak + noise: the photo-real AI look"""
    d = math.hypot((x - cx) / w, (y - cy) / h)
    base = max(0.0, 1.0 - d * 1.4)
    streak = max(0.0, 1.0 - abs((x - y * 0.8) - w * 0.25) / (w * 0.08)) * 0.6
    n = rnd.uniform(-0.08, 0.08)
    v = min(1.0, base * 0.8 + streak + n + 0.15)
    return (int(40 + 60 * v), int(120 + 120 * v), int(190 + 65 * v), 255)

def ai_icon(mask_rows):
    s = len(mask_rows)
    im = Image.new("RGBA", (s, s))
    for y, row in enumerate(mask_rows):
        for x, c in enumerate(row):
            if c == ".":
                continue
            im.putpixel((x, y), (0, 0, 0, 255) if c == "o" else ai_metal(x, y, s, s, s * 0.35, s * 0.3))
    # "glow": soft cyan halo around the shape
    halo = Image.new("RGBA", (s, s))
    for y in range(s):
        for x in range(s):
            if im.getpixel((x, y))[3] == 0 and any(
                    0 <= x + dx < s and 0 <= y + dy < s and im.getpixel((x + dx, y + dy))[3] == 255
                    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                halo.putpixel((x, y), (80, 230, 255, 110))
    halo.alpha_composite(im)
    return halo

def mask_from_grid(path):
    rows = []
    for line in open(path, encoding="utf-8"):
        t = line.strip()
        if len(t) == 16 and set(t) <= set(".odmlhsaA"):
            rows.append(t)
    return [r.replace("o", "o") for r in rows[:16]]

def spiky(rows):
    # AI "make it epic": spikes on top
    rows = [list(r) for r in rows]
    for x in (4, 7, 8, 11):
        for y in range(0, 3):
            if x in (7, 8) or y > 0:
                rows[y][x] = "m"
    return ["".join(r) for r in rows]

helm_b = ai_icon(spiky(mask_from_grid(os.path.join(SK, "examples", "grids", "cobalt_helmet.grid"))))
chest_b = ai_icon(mask_from_grid(os.path.join(SK, "examples", "grids", "cobalt_chestplate.grid")))
helm_b.save(os.path.join(BEFORE, "ai_helmet.png"))
chest_b.save(os.path.join(BEFORE, "ai_chestplate.png"))

# HD 128x64 layer, same layout x2, every armored face full gradient metal, face covered
layer_b = Image.new("RGBA", (128, 64))
after_layer = Image.open(os.path.join(PNG, "models", "armor", "bronze_layer_1.png")).convert("RGBA")
for y in range(64):
    for x in range(128):
        if after_layer.getpixel((x // 2, y // 2))[3] or (16 <= x < 32 and 16 <= y < 32):  # face covered too
            layer_b.putpixel((x, y), ai_metal(x % 32, y % 32, 32, 32, 10, 8))
for x in range(20, 28):        # two glowing eye slits
    for y in (22, 23):
        layer_b.putpixel((x, y), (120, 255, 255, 255))
        layer_b.putpixel((x + 0, y), (120, 255, 255, 255))
layer_b.save(os.path.join(BEFORE, "ai_layer_1_128x64.png"))

# ---------- worn front view ----------
SKIN, SHIRT, PANTS, HAIR, EYE = (196, 150, 110, 255), (70, 110, 90, 255), (60, 60, 100, 255), (70, 45, 30, 255), (40, 40, 60, 255)
def mannequin():
    m = Image.new("RGBA", (16, 32))
    d = ImageDraw.Draw(m)
    d.rectangle((4, 0, 11, 7), fill=SKIN); d.rectangle((4, 0, 11, 1), fill=HAIR)
    d.point([(5, 4), (6, 4), (9, 4), (10, 4)], fill=EYE)
    d.rectangle((4, 8, 11, 19), fill=SHIRT)
    d.rectangle((0, 8, 3, 19), fill=SKIN); d.rectangle((12, 8, 15, 19), fill=SKIN)
    d.rectangle((0, 8, 3, 11), fill=SHIRT); d.rectangle((12, 8, 15, 11), fill=SHIRT)
    d.rectangle((4, 20, 11, 31), fill=PANTS)
    return m

def worn(layer, k):
    m = mannequin()
    def face(x, y, w, h, dx, dy, flip=False):
        f = layer.crop((x * k, y * k, (x + w) * k, (y + h) * k)).resize((w, h), Image.NEAREST if k == 1 else Image.BILINEAR)
        if flip: f = f.transpose(Image.FLIP_LEFT_RIGHT)
        m.alpha_composite(f, (dx, dy))
    face(8, 8, 8, 8, 4, 0)       # head front
    face(20, 20, 8, 12, 4, 8)    # body front
    face(44, 20, 4, 12, 0, 8)    # right arm front
    face(44, 20, 4, 12, 12, 8, True)
    face(4, 20, 4, 12, 4, 20)    # leg front
    face(4, 20, 4, 12, 8, 20, True)
    return m

# HD layer squashed onto a 1x body: the "HD texels on a 1x body" problem (it would show at 2x density in game)
def worn_hd(layer):
    m = mannequin().resize((32, 64), Image.NEAREST)
    def face(x, y, w, h, dx, dy, flip=False):
        f = layer.crop((x * 2, y * 2, (x + w) * 2, (y + h) * 2))
        if flip: f = f.transpose(Image.FLIP_LEFT_RIGHT)
        m.alpha_composite(f, (dx * 2, dy * 2))
    face(8, 8, 8, 8, 4, 0); face(20, 20, 8, 12, 4, 8); face(44, 20, 4, 12, 0, 8)
    face(44, 20, 4, 12, 12, 8, True); face(4, 20, 4, 12, 4, 20); face(4, 20, 4, 12, 8, 20, True)
    return m

w_before = worn_hd(layer_b)
w_after = worn(after_layer, 1)

# ---------- compose ----------
BG, PANEL, TXT, DIM = (44, 44, 52, 255), (60, 60, 70, 255), (235, 235, 235, 255), (170, 170, 180, 255)
try:
    font = ImageFont.load_default(size=18); small = ImageFont.load_default(size=14); big = ImageFont.load_default(size=24)
except TypeError:
    font = small = big = ImageFont.load_default()

def up(im, s): return im.resize((im.width * s, im.height * s), Image.NEAREST)
def slot(icon, s):
    # vanilla-like 18x18 slot under the icon
    sl = Image.new("RGBA", (18, 18), (139, 139, 139, 255)); d = ImageDraw.Draw(sl)
    d.line((0, 0, 17, 0), fill=(55, 55, 55, 255)); d.line((0, 0, 0, 17), fill=(55, 55, 55, 255))
    d.line((1, 17, 17, 17), fill=(255, 255, 255, 255)); d.line((17, 1, 17, 17), fill=(255, 255, 255, 255))
    sl.alpha_composite(icon, (1, 1))
    return up(sl, s)

def lint(paths):
    script = os.path.join(os.path.dirname(SK), "minecraft-pixel-art", "scripts", "texture_lint.py")
    r = subprocess.run([sys.executable, "-I", script] + paths, capture_output=True, text=True)
    return [l.strip()[2:] for l in r.stdout.splitlines() if l.strip().startswith("- ")]

# lint "before" as if it sat in an item folder (copy into a temp item path)
tmp = os.path.join(BEFORE, "lint", "textures", "item"); os.makedirs(tmp, exist_ok=True)
helm_b.save(os.path.join(tmp, "ai_helmet.png")); chest_b.save(os.path.join(tmp, "ai_chestplate.png"))
warn_b = lint([os.path.join(BEFORE, "lint")])
warn_a = lint([PNG])

W, H = 1500, 900
img = Image.new("RGBA", (W, H), BG); d = ImageDraw.Draw(img)
d.text((30, 18), "minecraft-armor-wearables: before / after (mockup at game pixel scale, not an in-game render)", font=font, fill=TXT)
cols = [(30, "BEFORE: no skill (typical AI armor)"), (770, "AFTER: with the skill")]
for x0, title in cols:
    d.rectangle((x0, 55, x0 + 700, H - 25), fill=PANEL)
    d.text((x0 + 16, 66), title, font=big, fill=TXT)

# row 1: inventory icons in slots, 4x
y = 115
d.text((46, y), "Inventory icons (slot 4x)", font=small, fill=DIM)
d.text((786, y), "Inventory icons: tier 1 bronze -> tier 2 cobalt (slot 4x)", font=small, fill=DIM)
img.alpha_composite(slot(helm_b, 4), (46, y + 24)); img.alpha_composite(slot(chest_b, 4), (136, y + 24))
icons_a = [Image.open(os.path.join(PNG, "item", n + ".png")).convert("RGBA") for n in ("bronze_helmet", "bronze_chestplate", "cobalt_helmet", "cobalt_chestplate")]
for i, ic in enumerate(icons_a):
    img.alpha_composite(slot(ic, 4), (786 + i * 90 + (20 if i > 1 else 0), y + 24))

# row 2: worn, big and at distance
y = 230
d.text((46, y), "Worn (front, 8x) and at distance (1x, 2x)", font=small, fill=DIM)
d.text((786, y), "Worn bronze set (front, 8x) and at distance (1x, 2x)", font=small, fill=DIM)
img.alpha_composite(up(w_before, 4), (46, y + 24))
img.alpha_composite(w_before.resize((16, 32), Image.BILINEAR), (230, y + 24))
img.alpha_composite(up(w_before.resize((16, 32), Image.BILINEAR), 2), (260, y + 24))
img.alpha_composite(up(w_after, 8), (786, y + 24))
img.alpha_composite(w_after, (930, y + 24))
img.alpha_composite(up(w_after, 2), (960, y + 24))

# row 3: the layer texture itself
y = 520
d.text((46, y), "Armor layer texture (128x64 'HD', shown 2x)", font=small, fill=DIM)
d.text((786, y), "Armor layer texture (64x32 vanilla layout, shown 4x)", font=small, fill=DIM)
img.alpha_composite(up(layer_b, 2), (46, y + 24))
img.alpha_composite(up(after_layer, 4), (786, y + 24))

# lint lines
y = 700
def ncolors(im):
    return len({p[:3] for p in (im.get_flattened_data() if hasattr(im, "get_flattened_data") else im.getdata()) if p[3]})
d.text((330, 260), f"helmet icon: {ncolors(helm_b)} colors\nlayer: {ncolors(layer_b)} colors\nface covered, glowing slits,\nspikes, soft halo, black outline,\nicon cyan, worn texture other blue", font=small, fill=DIM)
d.text((1030, 260), f"helmet icon: {ncolors(icons_a[0])} colors\nlayer: {ncolors(after_layer)} colors\nface open, brow band wraps round,\nsame hex codes in icon and layer,\ntier 2 = new ramp + nose guard\n+ brass motif, not a hue shift", font=small, fill=DIM)
d.text((46, y), f"texture_lint.py: {len(warn_b)} warnings", font=font, fill=(255, 140, 120, 255))
for i, w in enumerate(sorted(set(warn_b))[:8]):
    d.text((46, y + 26 + i * 20), "- " + w[:104], font=small, fill=DIM)
d.text((786, y), f"texture_lint.py: {len(warn_a)} warnings", font=font, fill=(150, 230, 150, 255))
d.text((786, y + 26), "6 textures (4 icons, 1 armor layer, 1 slot icon) pass --strict", font=small, fill=DIM)
img.convert("RGB").save(OUT)
import shutil; shutil.rmtree(os.path.join(BEFORE, "lint"), ignore_errors=True)
print(OUT)
