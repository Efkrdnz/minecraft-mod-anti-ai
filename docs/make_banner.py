"""Draws docs/banner.png for the README from the art-styles assets.

Left: the generic AI HUD kit (drawn with fills, the way AI code does it).
Right: the same kit in six of the drawn styles. Run: python docs/make_banner.py
"""
import os
from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "skills", "minecraft-art-styles", "assets")
S = 4  # GUI scale
BG = (30, 31, 36, 255)
CARD = (42, 43, 50, 255)
FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
FONT_R = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
MONO = "/usr/share/fonts/truetype/dejavu/DejaVuSansMono-Bold.ttf"


def font(path, size):
    try:
        return ImageFont.truetype(path, size)
    except OSError:
        return ImageFont.load_default()


def tex(style, kind, name):
    return Image.open(os.path.join(ASSETS, style, "png", "textures", kind, name + ".png")).convert("RGBA")


def nine(img, w, h, b=8):
    out = Image.new("RGBA", (w, h))
    iw, ih = img.size
    xs = [(0, b, 0, b), (b, iw - b, b, w - b), (iw - b, iw, w - b, w)]
    ys = [(0, b, 0, b), (b, ih - b, b, h - b), (ih - b, ih, h - b, h)]
    for sx0, sx1, dx0, dx1 in xs:
        for sy0, sy1, dy0, dy1 in ys:
            if dx1 > dx0 and dy1 > dy0:
                part = img.crop((sx0, sy0, sx1, sy1)).resize((dx1 - dx0, dy1 - dy0), Image.NEAREST)
                out.alpha_composite(part, (dx0, dy0))
    return out


def up(img):
    return img.resize((img.width * S, img.height * S), Image.NEAREST)


def style_card(style):
    """A mini HUD at GUI scale 1, returned scaled up."""
    w, h = 72, 52
    c = Image.new("RGBA", (w, h))
    c.alpha_composite(nine(tex(style, "gui", "panel"), 32, 32), (0, 0))
    bar_bg, bar_fg = tex(style, "gui", "bar_0"), tex(style, "gui", "bar_1")
    bar = bar_bg.crop((0, 0, 32, bar_bg.height))
    fill = bar_fg.crop((0, 0, 21, bar_fg.height))
    c.alpha_composite(bar, (37, 2))
    c.alpha_composite(fill, (37, 2))
    full, half, empty = (tex(style, "gui", f"resource_icon_{i}") for i in range(3))
    for i, ic in enumerate([full, full, half, empty]):
        c.alpha_composite(ic, (37 + i * 8, 12))
    slot = tex(style, "gui", "slot_1")
    c.alpha_composite(slot, (37, 24))
    c.alpha_composite(tex(style, "item", "ability_icon"), (38, 25))
    for i in range(3):
        p = tex(style, "particle", f"particle_{i}")
        c.alpha_composite(p, (58 + (i % 2) * 4, 22 + i * 9))
    c.alpha_composite(tex(style, "gui", "slot_0"), (0, 34))
    c.alpha_composite(tex(style, "gui", "slot_0"), (18, 34))
    return up(c)


def ai_card(color):
    w, h = 72, 52
    c = Image.new("RGBA", (w, h))
    d = ImageDraw.Draw(c)
    dark = (14, 14, 16, 235)
    d.rectangle([0, 0, 31, 31], fill=dark, outline=color)
    d.rectangle([37, 2, 68, 8], fill=dark, outline=color)
    d.rectangle([38, 3, 57, 7], fill=color)
    for i in range(4):
        d.rectangle([38 + i * 8, 14, 41 + i * 8, 17], fill=color if i < 3 else (14, 14, 16, 255))
    d.rectangle([37, 24, 54, 41], fill=dark, outline=color)
    for i in range(3):
        d.rectangle([59 + (i % 2) * 4, 24 + i * 9, 60 + (i % 2) * 4, 25 + i * 9], fill=color)
    d.rectangle([0, 34, 17, 51], fill=dark, outline=color)
    d.rectangle([18, 34, 35, 51], fill=dark, outline=color)
    big = up(c)
    dd = ImageDraw.Draw(big)
    f = font(MONO, 40)
    dd.text((37 * S + 22, 24 * S + 10), "F", fill=color, font=f)
    return big


def main():
    styles = ["rustic", "arcane", "tech", "nature", "infernal", "system"]
    cw, ch = 72 * S, 52 * S
    W = 1600
    top = 190
    row = ch + 52
    H = top + 2 * row + 60
    img = Image.new("RGBA", (W, H), BG)
    d = ImageDraw.Draw(img)
    d.text((48, 34), "minecraft-mod-anti-ai", fill=(240, 240, 240), font=font(FONT, 48))
    d.text((50, 98), "Claude Code and Codex skills that stop AI-made Minecraft mods from looking AI-made",
           fill=(170, 175, 185), font=font(FONT_R, 24))
    # before
    bx1 = 40 + cw + 40
    d.rounded_rectangle([40, top - 40, bx1, top + ch + 70], 14, fill=CARD)
    d.text((60, top - 30), "BEFORE: every AI mod", fill=(255, 140, 60), font=font(FONT, 20))
    img.alpha_composite(ai_card((255, 140, 30, 255)), (60, top + 10))
    d.text((60, top + ch + 26), "box + border + flat fill", fill=(150, 150, 160), font=font(FONT_R, 18))
    d.text((60, H - 112), "31 skills", fill=(240, 240, 240), font=font(FONT, 30))
    d.text((60, H - 74), "12 art styles", fill=(240, 240, 240), font=font(FONT, 22))
    d.text((60, H - 44), "Forge · NeoForge · Fabric · MCreator", fill=(150, 150, 160), font=font(FONT_R, 16))
    # arrow
    ax = bx1 + 20
    d.polygon([(ax, top + 60), (ax + 32, top + 80), (ax, top + 100)], fill=(120, 190, 255))
    # after
    x0 = ax + 52
    d.rounded_rectangle([x0, top - 40, W - 40, H - 30], 14, fill=CARD)
    d.text((x0 + 24, top - 30), "AFTER: the same kit, drawn in the style your mod picks",
           fill=(120, 190, 255), font=font(FONT, 20))
    inner = (W - 40) - x0 - 48
    gap = (inner - 3 * cw) // 2
    for i, sid in enumerate(styles):
        cx = x0 + 24 + (i % 3) * (cw + gap)
        cy = top + 10 + (i // 3) * row
        img.alpha_composite(style_card(sid), (cx, cy))
        d.text((cx, cy + ch + 6), sid, fill=(210, 210, 215), font=font(FONT, 18))
    out = os.path.join(ROOT, "docs", "banner.png")
    img.convert("RGB").save(out, optimize=True)
    print(out, img.size)


if __name__ == "__main__":
    main()
