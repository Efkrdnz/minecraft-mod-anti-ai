"""Draws docs/banner.png for the README.

Left: the generic AI HUD kit (drawn with fills, the way AI code does it).
Right: pieces made with minecraft-gui-art (docs/banner-art). Run: python docs/make_banner.py
"""
import os
from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ART = os.path.join(ROOT, "docs", "banner-art")
BG, CARD = (30, 31, 36), (42, 43, 50)
DIR = "/usr/share/fonts/truetype/dejavu/"


def font(name, size):
    try:
        return ImageFont.truetype(DIR + name, size)
    except OSError:
        return ImageFont.load_default(size)


BOLD, REG, MONO = "DejaVuSans-Bold.ttf", "DejaVuSans.ttf", "DejaVuSansMono-Bold.ttf"
im = Image.new("RGB", (1600, 770), BG)
d = ImageDraw.Draw(im)
d.text((48, 34), "minecraft-mod-anti-ai", "#f2f2f2", font(BOLD, 48))
d.text((50, 98), "Claude Code and Codex skills that stop AI-made Minecraft mods from looking AI-made", "#a8a9b0", font(REG, 24))
d.rounded_rectangle((40, 150, 368, 468), 14, CARD)
d.rounded_rectangle((388, 150, 1560, 740), 14, CARD)
d.text((60, 160), "BEFORE: every AI mod", "#ff8f33", font(BOLD, 20))
d.text((412, 160), "AFTER: drawn for one mod, and a different one each time", "#6fb7ff", font(BOLD, 20))

# the AI kit: box, border, flat fill
O, K = "#ff8f1f", "#101013"
for x0, y0, x1, y1 in ((60, 200, 187, 327), (60, 336, 131, 407), (132, 336, 203, 407), (208, 296, 279, 367), (208, 208, 335, 235)):
    d.rectangle((x0, y0, x1, y1), K, O, 4)
d.rectangle((212, 212, 292, 231), O)
d.text((230, 303), "F", O, font(MONO, 44))
for i in range(4):
    d.rectangle((212 + i * 32, 256, 227 + i * 32, 271), O if i < 3 else K)
d.text((60, 426), "box + border + flat fill", "#8a8a92", font(REG, 18))

for name, x, y, k in (("boss", 412, 204, 3), ("blade", 420, 372, 3), ("serpent", 890, 390, 3), ("hand", 420, 516, 2),
                      ("whale", 590, 590, 1), ("kiln", 1134, 236, 2)):
    a = Image.open(os.path.join(ART, name + ".png")).convert("RGBA")
    if name == "whale":
        k, x, y = 1, 588, 640
    a = a.resize((a.width * k, a.height * k), Image.NEAREST)
    im.paste(a, (x, y), a)

count = len([n for n in os.listdir(os.path.join(ROOT, "skills")) if os.path.isfile(os.path.join(ROOT, "skills", n, "SKILL.md"))])
d.text((60, 660), f"{count} skills", "#f2f2f2", font(BOLD, 30))
d.text((60, 700), "Forge · NeoForge · Fabric · MCreator", "#8a8a92", font(REG, 16))
im.save(os.path.join(ROOT, "docs", "banner.png"))
