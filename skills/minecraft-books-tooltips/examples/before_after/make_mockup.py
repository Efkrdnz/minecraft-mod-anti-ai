#!/usr/bin/env python3
"""Draw a before/after MOCKUP of this skill: an item tooltip and a guide-book spread,
first the way an AI writes them without the skill, then with it.

Not a game screenshot. It is drawn at GUI scale 3 with a small hand-made 5x7 pixel
font (a stand-in for the vanilla font) and the skill's own example textures. Symbols
the vanilla bitmap font lacks are drawn with a fallback system font on purpose,
because that is how they look in game (Unifont fallback).

Usage: python make_mockup.py <rendered-textures-dir> <out.png>
  rendered-textures-dir = the OUT folder of ../render_examples.sh
Needs Pillow.
"""
import os
import sys
from PIL import Image, ImageDraw, ImageFont, ImageFilter

S = 3  # GUI scale

# ---------- 5x7 pixel font (stand-in for the vanilla font, 9 px line height) ----------
G = {}
def g(ch, *rows):
    G[ch] = rows
g('A', ".XXX.", "X...X", "X...X", "XXXXX", "X...X", "X...X", "X...X")
g('B', "XXXX.", "X...X", "XXXX.", "X...X", "X...X", "X...X", "XXXX.")
g('C', ".XXX.", "X...X", "X....", "X....", "X....", "X...X", ".XXX.")
g('D', "XXXX.", "X...X", "X...X", "X...X", "X...X", "X...X", "XXXX.")
g('E', "XXXXX", "X....", "XXX..", "X....", "X....", "X....", "XXXXX")
g('F', "XXXXX", "X....", "XXX..", "X....", "X....", "X....", "X....")
g('G', ".XXXX", "X....", "X..XX", "X...X", "X...X", "X...X", ".XXX.")
g('H', "X...X", "X...X", "XXXXX", "X...X", "X...X", "X...X", "X...X")
g('I', "XXX", ".X.", ".X.", ".X.", ".X.", ".X.", "XXX")
g('J', "....X", "....X", "....X", "....X", "....X", "X...X", ".XXX.")
g('K', "X...X", "X..X.", "XXX..", "X..X.", "X...X", "X...X", "X...X")
g('L', "X....", "X....", "X....", "X....", "X....", "X....", "XXXXX")
g('M', "X...X", "XX.XX", "X.X.X", "X...X", "X...X", "X...X", "X...X")
g('N', "X...X", "XX..X", "X.X.X", "X..XX", "X...X", "X...X", "X...X")
g('O', ".XXX.", "X...X", "X...X", "X...X", "X...X", "X...X", ".XXX.")
g('P', "XXXX.", "X...X", "XXXX.", "X....", "X....", "X....", "X....")
g('Q', ".XXX.", "X...X", "X...X", "X...X", "X...X", "X..X.", ".XX.X")
g('R', "XXXX.", "X...X", "XXXX.", "X...X", "X...X", "X...X", "X...X")
g('S', ".XXXX", "X....", ".XXX.", "....X", "....X", "X...X", ".XXX.")
g('T', "XXXXX", "..X..", "..X..", "..X..", "..X..", "..X..", "..X..")
g('U', "X...X", "X...X", "X...X", "X...X", "X...X", "X...X", ".XXX.")
g('V', "X...X", "X...X", "X...X", "X...X", "X...X", ".X.X.", "..X..")
g('W', "X...X", "X...X", "X...X", "X...X", "X.X.X", "XX.XX", "X...X")
g('X', "X...X", ".X.X.", "..X..", ".X.X.", "X...X", "X...X", "X...X")
g('Y', "X...X", ".X.X.", "..X..", "..X..", "..X..", "..X..", "..X..")
g('Z', "XXXXX", "....X", "...X.", "..X..", ".X...", "X....", "XXXXX")
g('a', ".....", ".....", ".XXX.", "....X", ".XXXX", "X...X", ".XXXX")
g('b', "X....", "X....", "X.XX.", "XX..X", "X...X", "X...X", "XXXX.")
g('c', ".....", ".....", ".XXX.", "X...X", "X....", "X...X", ".XXX.")
g('d', "....X", "....X", ".XX.X", "X..XX", "X...X", "X...X", ".XXXX")
g('e', ".....", ".....", ".XXX.", "X...X", "XXXXX", "X....", ".XXXX")
g('f', "..XX", ".X..", "XXXX", ".X..", ".X..", ".X..", ".X..")
g('g', ".....", ".....", ".XXXX", "X...X", "X...X", ".XXXX", "....X", "XXXX.")
g('h', "X....", "X....", "X.XX.", "XX..X", "X...X", "X...X", "X...X")
g('i', "X", ".", "X", "X", "X", "X", "X")
g('j', "....X", ".....", "....X", "....X", "....X", "....X", "X...X", ".XXX.")
g('k', "X...", "X...", "X..X", "X.X.", "XX..", "X.X.", "X..X")
g('l', "X.", "X.", "X.", "X.", "X.", "X.", ".X")
g('m', ".....", ".....", "XX.X.", "X.X.X", "X.X.X", "X...X", "X...X")
g('n', ".....", ".....", "X.XX.", "XX..X", "X...X", "X...X", "X...X")
g('o', ".....", ".....", ".XXX.", "X...X", "X...X", "X...X", ".XXX.")
g('p', ".....", ".....", "X.XX.", "XX..X", "X...X", "XXXX.", "X....", "X....")
g('q', ".....", ".....", ".XX.X", "X..XX", "X...X", ".XXXX", "....X", "....X")
g('r', ".....", ".....", "X.XX.", "XX..X", "X....", "X....", "X....")
g('s', ".....", ".....", ".XXXX", "X....", ".XXX.", "....X", "XXXX.")
g('t', ".X..", ".X..", "XXXX", ".X..", ".X..", ".X..", "..XX")
g('u', ".....", ".....", "X...X", "X...X", "X...X", "X...X", ".XXXX")
g('v', ".....", ".....", "X...X", "X...X", "X...X", ".X.X.", "..X..")
g('w', ".....", ".....", "X...X", "X...X", "X.X.X", "X.X.X", ".XXXX")
g('x', ".....", ".....", "X...X", ".X.X.", "..X..", ".X.X.", "X...X")
g('y', ".....", ".....", "X...X", "X...X", "X...X", ".XXXX", "....X", "XXXX.")
g('z', ".....", ".....", "XXXXX", "...X.", "..X..", ".X...", "XXXXX")
g('0', ".XXX.", "X...X", "X..XX", "X.X.X", "XX..X", "X...X", ".XXX.")
g('1', "..X..", ".XX..", "..X..", "..X..", "..X..", "..X..", "XXXXX")
g('2', ".XXX.", "X...X", "....X", "..XX.", ".X...", "X....", "XXXXX")
g('3', ".XXX.", "X...X", "....X", "..XX.", "....X", "X...X", ".XXX.")
g('4', "...XX", "..X.X", ".X..X", "X...X", "XXXXX", "....X", "....X")
g('5', "XXXXX", "X....", "XXXX.", "....X", "....X", "X...X", ".XXX.")
g('6', "..XX.", ".X...", "X....", "XXXX.", "X...X", "X...X", ".XXX.")
g('7', "XXXXX", "X...X", "....X", "...X.", "..X..", "..X..", "..X..")
g('8', ".XXX.", "X...X", "X...X", ".XXX.", "X...X", "X...X", ".XXX.")
g('9', ".XXX.", "X...X", "X...X", ".XXXX", "....X", "...X.", ".XX..")
g('.', ".", ".", ".", ".", ".", ".", "X")
g(',', ".", ".", ".", ".", ".", ".", "X", "X")
g(':', ".", ".", "X", ".", ".", ".", "X")
g('!', "X", "X", "X", "X", "X", ".", "X")
g("'", "X", "X", ".", ".", ".", ".", ".")
g('"', "X.X", "X.X", "...", "...", "...", "...", "...")
g('-', ".....", ".....", ".....", "XXXXX", ".....", ".....", ".....")
g('/', "....X", "...X.", "...X.", "..X..", ".X...", ".X...", "X....")
g('?', ".XXX.", "X...X", "....X", "...X.", "..X..", ".....", "..X..")
g('(', "..X", ".X.", "X..", "X..", "X..", ".X.", "..X")
g(')', "X..", ".X.", "..X", "..X", "..X", ".X.", "X..")
g(' ', "...", "...")

FALLBACK = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", 9)


def text_width(s):
    w = 0
    for ch in s:
        if ch in G:
            w += len(G[ch][0]) + 1
        else:
            w += int(FALLBACK.getlength(ch)) + 1
    return w


def draw_text(img, x, y, s, color, shadow=True, bold=False):
    """Draw at GUI resolution. Vanilla shadow = same color at 1/4 brightness, +1,+1."""
    passes = []
    if shadow:
        sc = tuple(c // 4 for c in color[:3]) + (255,)
        passes.append((1, 1, sc))
    passes.append((0, 0, color))
    for dx, dy, col in passes:
        cx = x + dx
        for ch in s:
            if ch in G:
                rows = G[ch]
                for ry, row in enumerate(rows):
                    for rx, c in enumerate(row):
                        if c == 'X':
                            img.putpixel((cx + rx, y + dy + ry), col)
                            if bold:
                                img.putpixel((cx + rx + 1, y + dy + ry), col)
                cx += len(rows[0]) + 1 + (1 if bold else 0)
            else:  # not in the bitmap font: system fallback, like Unifont in game
                layer = Image.new("RGBA", img.size)
                ImageDraw.Draw(layer).text((cx, y + dy - 2), ch, font=FALLBACK, fill=col)
                img.alpha_composite(layer)
                cx += int(FALLBACK.getlength(ch)) + 1
    return text_width(s)


# ---------- vanilla-like pieces drawn as stand-ins ----------
def container(img, x, y, w, h):
    d = ImageDraw.Draw(img)
    d.rectangle([x + 1, y, x + w - 2, y + h - 1], fill=(0, 0, 0, 255))
    d.rectangle([x, y + 1, x + w - 1, y + h - 2], fill=(0, 0, 0, 255))
    d.rectangle([x + 1, y + 1, x + w - 2, y + h - 2], fill=(198, 198, 198, 255))
    d.rectangle([x + 1, y + 1, x + w - 4, y + 2], fill=(255, 255, 255, 255))
    d.rectangle([x + 1, y + 1, x + 2, y + h - 4], fill=(255, 255, 255, 255))
    d.rectangle([x + 3, y + h - 3, x + w - 2, y + h - 2], fill=(85, 85, 85, 255))
    d.rectangle([x + w - 3, y + 3, x + w - 2, y + h - 2], fill=(85, 85, 85, 255))


def slot(img, x, y):
    d = ImageDraw.Draw(img)
    d.rectangle([x, y, x + 17, y + 17], fill=(139, 139, 139, 255))
    d.line([x, y, x + 16, y], fill=(55, 55, 55, 255))
    d.line([x, y, x, y + 16], fill=(55, 55, 55, 255))
    d.line([x + 1, y + 17, x + 17, y + 17], fill=(255, 255, 255, 255))
    d.line([x + 17, y + 1, x + 17, y + 17], fill=(255, 255, 255, 255))


STAFF = [  # 16x16 frost staff stand-in item
    "............ccC.",
    "...........cWCc.",
    "..........cCWCc.",
    "..........ccCc..",
    ".........Kwcc...",
    "........Kwh.....",
    ".......Kwh......",
    "......Kwh.......",
    ".....Kwh........",
    "....Kwh.........",
    "...Kwh..........",
    "..Kwh...........",
    ".Kwh............",
    ".Kh.............",
    "................",
    "................",
]
STAFF_PAL = {'K': (42, 20, 12), 'w': (168, 90, 44), 'h': (110, 58, 30),
             'c': (74, 143, 212), 'C': (159, 210, 242), 'W': (242, 251, 255)}


def item(img, x, y):
    for ry, row in enumerate(STAFF):
        for rx, c in enumerate(row):
            if c in STAFF_PAL:
                img.putpixel((x + rx, y + ry), STAFF_PAL[c] + (255,))


def tooltip(img, x, y, lines):
    """lines: list of (text, color, bold). Vanilla tooltip background and border."""
    w = max(text_width(t) + (len(t) if b else 0) for t, _, b in lines) - 1
    h = 8 + (len(lines) - 1) * 10 + (2 if len(lines) > 1 else 0)
    d = ImageDraw.Draw(img)
    bg = (16, 0, 16, 240)
    d.rectangle([x - 3, y - 4, x + w + 2, y + h + 3], fill=bg)
    d.rectangle([x - 4, y - 3, x + w + 3, y + h + 2], fill=bg)
    for i in range(h + 4):  # border gradient top->bottom, 1 px, inset
        t = i / max(1, h + 3)
        col = (int(0x50 + (0x28 - 0x50) * t), 0, int(0xFF + (0x7F - 0xFF) * t), 255)
        img.putpixel((x - 3, y - 2 + i - 1), col)
        img.putpixel((x + w + 2, y - 2 + i - 1), col)
    d.line([x - 3, y - 3, x + w + 2, y - 3], fill=(0x50, 0, 0xFF, 255))
    d.line([x - 3, y + h + 2, x + w + 2, y + h + 2], fill=(0x28, 0, 0x7F, 255))
    cy = y
    for i, (t, col, b) in enumerate(lines):
        draw_text(img, x, cy, t, col, shadow=True, bold=b)
        cy += 10 + (2 if i == 0 else 0)


def nine_slice(src, w, h, b=8):
    out = Image.new("RGBA", (w, h))
    sw, sh = src.size
    def tile(box, dx, dy, dw, dh):
        part = src.crop(box)
        pw, ph = part.size
        for yy in range(0, dh, ph):
            for xx in range(0, dw, pw):
                out.paste(part.crop((0, 0, min(pw, dw - xx), min(ph, dh - yy))), (dx + xx, dy + yy))
    tile((b, b, sw - b, sh - b), b, b, w - 2 * b, h - 2 * b)
    tile((b, 0, sw - b, b), b, 0, w - 2 * b, b)
    tile((b, sh - b, sw - b, sh), b, h - b, w - 2 * b, b)
    tile((0, b, b, sh - b), 0, b, b, h - 2 * b)
    tile((sw - b, b, sw, sh - b), w - b, b, b, h - 2 * b)
    out.paste(src.crop((0, 0, b, b)), (0, 0))
    out.paste(src.crop((sw - b, 0, sw, b)), (w - b, 0))
    out.paste(src.crop((0, sh - b, b, sh)), (0, h - b))
    out.paste(src.crop((sw - b, sh - b, sw, sh)), (w - b, h - b))
    return out


def wrap(s, width):
    out, cur = [], ""
    for word in s.split():
        t = (cur + " " + word).strip()
        if text_width(t) - 1 <= width:
            cur = t
        else:
            out.append(cur)
            cur = word
    if cur:
        out.append(cur)
    return out


W, H = 330, 236
DARK = (24, 22, 30, 255)
WHITE = (255, 255, 255, 255)


def backdrop():
    img = Image.new("RGBA", (W, H), (106, 90, 70, 255))
    d = ImageDraw.Draw(img)
    for yy in range(0, H, 16):  # dim dirt-ish stand-in world behind the screens
        for xx in range(0, W, 16):
            if (xx // 16 + yy // 16) % 2:
                d.rectangle([xx, yy, xx + 15, yy + 15], fill=(98, 82, 64, 255))
    img.alpha_composite(Image.new("RGBA", (W, H), (0, 0, 0, 110)))
    return img


def scene_before(tex):
    img = backdrop()
    container(img, 8, 6, 176, 44)
    draw_text(img, 16, 12, "Staff Rack", (64, 64, 64, 255), shadow=False)
    for i in range(9):
        slot(img, 15 + i * 18, 24)
    item(img, 16, 25)
    tooltip(img, 40, 14, [
        ("✦ Frostbite Staff ✦", (255, 85, 255, 255), True),
        ('"The cold of a thousand winters..."', (85, 255, 255, 255), False),
        ("⚡ Mana Cost: 25", (255, 170, 0, 255), False),
        ("❄ Freeze Duration: 3.5s", (255, 170, 0, 255), False),
        ("⚔ Damage: 8", (255, 85, 85, 255), False),
        ("➤ Right-click to unleash a freezing blast!", (85, 255, 85, 255), False),
        ("★ Tip: Combine with Frost Armor!", (255, 255, 85, 255), False),
        ("EPIC", (255, 85, 255, 255), True),
    ])
    # guide book as a flat modern card
    x, y, w, h = 8, 126, 314, 102
    d = ImageDraw.Draw(img)
    d.rounded_rectangle([x, y, x + w, y + h], radius=4, fill=(10, 10, 18, 215), outline=(176, 64, 255, 255))
    d.rounded_rectangle([x + 1, y + 1, x + w - 1, y + 13], radius=3, fill=(110, 30, 170, 255))
    title = "✦ ARCANE CODEX ✦"
    draw_text(img, x + (w - text_width(title)) // 2, y + 4, title, (255, 200, 60, 255), bold=True)
    body = ["Welcome, brave adventurer! Within", "these ancient pages lie the secrets",
            "of the mystical arts. \u2727",
            "• Harness the power of mana", "• Forge legendary artifacts",
            "• Become the ultimate sorcerer!"]
    for i, line in enumerate(body):
        draw_text(img, x + 8, y + 20 + i * 10, line, WHITE)
    # "pasted render": smooth, blurry, wrong resolution
    blob = Image.new("RGBA", (120, 120))
    bd = ImageDraw.Draw(blob)
    for r in range(56, 0, -2):
        c = int(80 + (56 - r) * 3)
        bd.ellipse([60 - r, 60 - r, 60 + r, 60 + r], fill=(c // 2, c // 3, min(255, c + 40), 255))
    blob = blob.filter(ImageFilter.GaussianBlur(3)).resize((52, 52), Image.BILINEAR)
    img.alpha_composite(blob, (x + w - 64, y + 20))
    d.rounded_rectangle([x + w - 74, y + h - 18, x + w - 8, y + h - 7], radius=5, fill=(200, 40, 40, 255))
    draw_text(img, x + w - 68, y + h - 16, "LOCKED \u2716", WHITE, shadow=False)
    draw_text(img, x + 8, y + h - 14, "Page 1/40", (170, 170, 170, 255))
    return img


def scene_after(tex):
    img = backdrop()
    container(img, 8, 6, 176, 44)
    draw_text(img, 16, 12, "Staff Rack", (64, 64, 64, 255), shadow=False)
    for i in range(9):
        slot(img, 15 + i * 18, 24)
    item(img, 16, 25)
    tooltip(img, 40, 14, [
        ("Frost Staff", (255, 255, 85, 255), False),
        ("Freezes the first mob it hits", (170, 170, 170, 255), False),
        ("Hold Shift for details", (85, 85, 85, 255), False),
        ("", WHITE, False),
        ("When in Main Hand:", (170, 170, 170, 255), False),
        (" 8 Attack Damage", (0, 170, 0, 255), False),
        (" 1.2 Attack Speed", (0, 170, 0, 255), False),
    ])
    # guide book: the skill's rustic nine-slice frame, two pages, ink without shadow
    frame = Image.open(os.path.join(tex, "gui/sprites/book/frame.png")).convert("RGBA")
    x, y, w, h = 8, 126, 314, 102
    book = nine_slice(frame, w, h)
    img.alpha_composite(book, (x, y))
    d = ImageDraw.Draw(img)
    mid = x + w // 2
    d.line([mid - 1, y + 7, mid - 1, y + h - 8], fill=(0x3f, 0x20, 0x14, 255))
    d.line([mid, y + 7, mid, y + h - 8], fill=(0xc8, 0xb4, 0x8a, 255))
    INK, HEAD = (0x3B, 0x2A, 0x1A, 255), (0x5A, 0x3A, 0x1E, 255)
    lx, rx, ty = x + 12, mid + 8, y + 12
    draw_text(img, lx, ty, "Mana Altar", HEAD, shadow=False)
    icon = Image.open(os.path.join(tex, "item/book_icons/icon_2.png")).convert("RGBA")
    img.alpha_composite(icon, (lx + 52, ty + 12))
    for i, line in enumerate(wrap("Place it on stone and right-click it with a mana crystal to charge it.", 132)):
        draw_text(img, lx, ty + 32 + i * 9, line, INK, shadow=False)
    for i, line in enumerate(wrap("A charged altar refills nearby staves. Any stone works for the base.", 132)):
        draw_text(img, rx, ty + i * 9, line, INK, shadow=False)
    arrow = Image.open(os.path.join(tex, "gui/sprites/book/page_forward.png")).convert("RGBA")
    img.alpha_composite(arrow, (x + w - 36, y + h - 24))
    draw_text(img, rx, y + h - 20, "2 / 5", INK, shadow=False)
    return img


def label(canvas, x, y, s, col, size=26):
    f = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", size)
    ImageDraw.Draw(canvas).text((x, y), s, font=f, fill=col)


def main():
    tex, out = sys.argv[1], sys.argv[2]
    tex = os.path.join(tex, "assets/mymod/textures")
    a, b = scene_before(tex), scene_after(tex)
    a, b = a.resize((W * S, H * S), Image.NEAREST), b.resize((W * S, H * S), Image.NEAREST)
    pad = 20
    cw, ch = W * S * 2 + pad * 3, H * S + 150
    canvas = Image.new("RGBA", (cw, ch), DARK)
    label(canvas, pad, 16, "Without the skill (typical AI)", (255, 140, 60, 255))
    label(canvas, pad * 2 + W * S, 16, "With minecraft-books-tooltips", (110, 190, 255, 255))
    canvas.alpha_composite(a, (pad, 60))
    canvas.alpha_composite(b, (pad * 2 + W * S, 60))
    f = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", 18)
    note = ("MOCKUP, not an in-game screenshot: Minecraft could not be downloaded here. Drawn at GUI scale 3. "
            "Book frame, page arrow and rune icon are the skill's real example textures.")
    note2 = ("The font, slots, item and background are simple stand-ins I drew. Symbols are drawn with a "
             "system font on purpose: in game they fall back to Unifont and look just as out of place.")
    dr = ImageDraw.Draw(canvas)
    dr.text((pad, 60 + H * S + 24), note, font=f, fill=(225, 225, 225, 255))
    dr.text((pad, 60 + H * S + 52), note2, font=f, fill=(160, 160, 160, 255))
    canvas.convert("RGB").save(out)
    print(out)


if __name__ == "__main__":
    main()
