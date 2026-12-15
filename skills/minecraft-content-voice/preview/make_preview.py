"""Draws preview/before_after.png for the minecraft-content-voice skill.

Vanilla-style item tooltips (background 0xF0100010, border gradient
0x505000FF -> 0x5028007F, text shadow) and a chat / action bar strip, at GUI
scale 4. Before: the overblown AI wording from SKILL.md's before/after table.
After: the plain version from the same table. Uses GNU Unifont (Minecraft's own
fallback font) when it is installed, otherwise PIL's default font, always
scaled with NEAREST.

Needs Pillow. Run: python make_preview.py
"""
import os
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
def F(paths, s):
    for p in paths:
        try: return ImageFont.truetype(p, s)
        except OSError: pass
    return ImageFont.load_default()
UNI = F(['/usr/share/fonts/opentype/unifont/unifont.otf', '/usr/share/fonts/truetype/unifont/unifont.ttf'], 16)
H1 = F(['/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'], 34)
H2 = F(['/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'], 22)
TX = F(['/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf'], 20)
SM = F(['/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf'], 17)
BG, PANEL = (30, 30, 36), (42, 42, 50)
C_BEFORE, C_AFTER, GREY, WHITE = (240, 140, 60), (110, 200, 240), (150, 150, 160), (230, 230, 235)

# Minecraft formatting colors (§ codes)
MC = {'0': 0x000000, '1': 0x0000AA, '2': 0x00AA00, '3': 0x00AAAA, '4': 0xAA0000, '5': 0xAA00AA, '6': 0xFFAA00,
      '7': 0xAAAAAA, '8': 0x555555, '9': 0x5555FF, 'a': 0x55FF55, 'b': 0x55FFFF, 'c': 0xFF5555, 'd': 0xFF55FF,
      'e': 0xFFFF55, 'f': 0xFFFFFF}
def rgb(v): return ((v >> 16) & 255, (v >> 8) & 255, v & 255)

U = 2            # native pixels per GUI pixel (Unifont 16 px = 8 GUI px tall)
SCALE = 2        # final NEAREST upscale -> 4 screen px per GUI px (GUI scale 4)

def parse(s):
    """'§6§lHi §rthere' -> [(text, color, bold, italic)]"""
    out, col, bold, ital, buf, i = [], 0xFFFFFF, False, False, '', 0
    while i < len(s):
        if s[i] == '§' and i + 1 < len(s):
            if buf: out.append((buf, col, bold, ital)); buf = ''
            c = s[i + 1].lower()
            if c in MC: col, bold, ital = MC[c], False, False
            elif c == 'l': bold = True
            elif c == 'o': ital = True
            elif c == 'r': col, bold, ital = 0xFFFFFF, False, False
            i += 2; continue
        buf += s[i]; i += 1
    if buf: out.append((buf, col, bold, ital))
    return out

def seg_width(t, bold): return int(UNI.getlength(t)) + (len(t) if bold else 0)
def line_width(s): return sum(seg_width(t, b) for t, _, b, _ in parse(s))

def draw_line(im, x, y, s, base=0xFFFFFF, shadow=True):
    for t, col, bold, ital in parse(s if s.startswith('§') else '§r' + s if base == 0xFFFFFF else s):
        w = seg_width(t, bold) + 8
        layer = Image.new('RGBA', (w, 20), (0, 0, 0, 0)); ld = ImageDraw.Draw(layer); ld.fontmode = '1'
        c = rgb(col); sh = (c[0] // 4, c[1] // 4, c[2] // 4)
        for dx in ((0, 1) if bold else (0,)):
            if shadow: ld.text((dx + U, U), t, font=UNI, fill=sh)
        for dx in ((0, 1) if bold else (0,)):
            ld.text((dx, 0), t, font=UNI, fill=c)
        if ital:   # Minecraft italic is a shear, not a different font
            layer = layer.transform(layer.size, Image.AFFINE, (1, 0.25, -4, 0, 1, 0), resample=Image.NEAREST)
        im.alpha_composite(layer, (x, y - 2))
        x += seg_width(t, bold)

def tooltip(im, x, y, lines):
    """Vanilla tooltip box (1.20+ look), coordinates in native px; returns its rect."""
    w = max(line_width(l) for l in lines)
    h = len(lines) * 10 * U + (2 * U if len(lines) > 1 else 0) - 2 * U
    o = Image.new('RGBA', im.size, (0, 0, 0, 0)); od = ImageDraw.Draw(o)
    bgc = (0x10, 0x00, 0x10, 0xF0)
    g = U
    od.rectangle([x - 3 * g, y - 4 * g, x + w + 3 * g - 1, y - 3 * g - 1], fill=bgc)
    od.rectangle([x - 3 * g, y + h + 3 * g, x + w + 3 * g - 1, y + h + 4 * g - 1], fill=bgc)
    od.rectangle([x - 3 * g, y - 3 * g, x + w + 3 * g - 1, y + h + 3 * g - 1], fill=bgc)
    od.rectangle([x - 4 * g, y - 3 * g, x - 3 * g - 1, y + h + 3 * g - 1], fill=bgc)
    od.rectangle([x + w + 3 * g, y - 3 * g, x + w + 4 * g - 1, y + h + 3 * g - 1], fill=bgc)
    im.alpha_composite(o)   # background first, then the border blends over it (as in vanilla)
    o = Image.new('RGBA', im.size, (0, 0, 0, 0)); od = ImageDraw.Draw(o)
    top, bot = (0x50, 0x00, 0xFF, 0x50), (0x28, 0x00, 0x7F, 0x50)
    y0, y1 = y - 3 * g, y + h + 3 * g
    for yy in range(y0, y1):
        t = (yy - y0) / max(1, y1 - y0 - 1)
        c = tuple(int(top[i] + (bot[i] - top[i]) * t) for i in range(4))
        od.rectangle([x - 3 * g, yy, x - 2 * g - 1, yy], fill=c)
        od.rectangle([x + w + 2 * g, yy, x + w + 3 * g - 1, yy], fill=c)
    od.rectangle([x - 3 * g, y0, x + w + 3 * g - 1, y0 + g - 1], fill=top)
    od.rectangle([x - 3 * g, y1 - g, x + w + 3 * g - 1, y1 - 1], fill=bot)
    im.alpha_composite(o)
    ty = y
    for i, l in enumerate(lines):
        draw_line(im, x, ty, l)
        ty += 10 * U + (2 * U if i == 0 else 0)
    return (x - 4 * g, y - 4 * g, x + w + 4 * g, y + h + 4 * g)

# ---------- scene pieces (native px) ----------
NW = 430   # native column width -> 860 on screen

def inventory_bg(h):
    im = Image.new('RGBA', (NW, h), (0, 0, 0, 255)); d = ImageDraw.Draw(im)
    # dimmed world behind an open container screen
    d.rectangle([0, 0, NW, h], fill=(36, 44, 58))
    px, py, pw = 8 * U, 6 * U, 200 * U
    d.rectangle([px, py, px + pw, h + 10], fill=(198, 198, 198))
    d.rectangle([px, py, px + pw, py + U - 1], fill=(255, 255, 255)); d.rectangle([px, py, px + U - 1, h], fill=(255, 255, 255))
    d.rectangle([px + pw - U + 1, py, px + pw, h], fill=(85, 85, 85))
    for r in range(2):
        for c in range(9):
            sx, sy = px + 8 * U + c * 18 * U, py + 8 * U + r * 18 * U
            d.rectangle([sx, sy, sx + 18 * U - 1, sy + 18 * U - 1], fill=(139, 139, 139))
            d.rectangle([sx, sy, sx + 17 * U - 1, sy + U - 1], fill=(55, 55, 55)); d.rectangle([sx, sy, sx + U - 1, sy + 17 * U - 1], fill=(55, 55, 55))
            d.rectangle([sx + U, sy + 17 * U, sx + 18 * U - 1, sy + 18 * U - 1], fill=(255, 255, 255)); d.rectangle([sx + 17 * U, sy + U, sx + 18 * U - 1, sy + 18 * U - 1], fill=(255, 255, 255))
    # the hovered item: a small hand-drawn blade icon in slot 1, with the hover highlight
    sx, sy = px + 8 * U + U, py + 8 * U + U
    blade = ["..........dd....", ".........dlwd...", "........dlwd....", ".......dlwd.....", "......dlwd......",
             ".....dlwd.......", "..b.dlwd........", "...bmwd.........", "....bd..........", "...hbb..........",
             "..hh..b.........", ".hh.............", "................", "................", "................", "................"]
    colsmap = {'d': (36, 22, 56), 'l': (110, 70, 170), 'w': (200, 170, 240), 'b': (70, 50, 40), 'm': (150, 120, 60), 'h': (90, 60, 40)}
    for yy, row in enumerate(blade):
        for xx, ch in enumerate(row):
            if ch in colsmap: d.rectangle([sx + xx * U, sy + yy * U, sx + xx * U + U - 1, sy + yy * U + U - 1], fill=colsmap[ch])
    hl = Image.new('RGBA', im.size, (0, 0, 0, 0)); ImageDraw.Draw(hl).rectangle([sx, sy, sx + 16 * U - 1, sy + 16 * U - 1], fill=(255, 255, 255, 0x80))
    im.alpha_composite(hl)
    return im, (sx + 16 * U, sy)

def world_strip(h):
    im = Image.new('RGBA', (NW, h), (0, 0, 0, 255)); d = ImageDraw.Draw(im)
    gy = h - 46 * U
    d.rectangle([0, 0, NW, gy], fill=(120, 167, 255))
    for x in range(0, NW, 16 * U):
        d.rectangle([x, gy, x + 16 * U - 1, gy + 3 * U - 1], fill=(92, 148, 52))
        d.rectangle([x, gy + 3 * U, x + 16 * U - 1, h], fill=(121, 85, 58))
        d.rectangle([x + 3 * U, gy + 7 * U, x + 5 * U - 1, gy + 8 * U - 1], fill=(96, 68, 44))
        d.rectangle([x + 10 * U, gy + 13 * U, x + 12 * U - 1, gy + 14 * U - 1], fill=(96, 68, 44))
    # hotbar (182 x 22 GUI px), centered at the bottom
    hx, hy = (NW - 182 * U) // 2, h - 23 * U
    d.rectangle([hx, hy, hx + 182 * U - 1, hy + 22 * U - 1], fill=(60, 60, 60))
    d.rectangle([hx, hy, hx + 182 * U - 1, hy + U - 1], fill=(20, 20, 20))
    for i in range(9):
        sx = hx + U + i * 20 * U
        d.rectangle([sx, hy + U, sx + 20 * U - 1, hy + 21 * U - 1], fill=(139, 139, 139))
        d.rectangle([sx + U, hy + 2 * U, sx + 19 * U - 1, hy + 20 * U - 1], fill=(110, 110, 110))
    d.rectangle([hx - U, hy - U, hx + 23 * U, hy + 22 * U], outline=(240, 240, 240), width=U)
    return im, hy

def up(im): return im.resize((im.width * SCALE, im.height * SCALE), Image.NEAREST)

# ---------- content ----------
BEFORE_TIP = [
    '§6✦ §d§lEthereal Blade of the Void §6✦',
    '§5§oForged in the heart of a dying star,',
    '§5§othis blade hungers for souls.',
    '',
    '§c⚔ Damage: §f12.5 §8| §e⚡ Speed: §f1.6',
    '§b✦ Crit: §f15% §8| §9❖ Mana Cost: §f20',
    '§a★ Rarity: §6§lLEGENDARY',
    '§8➤ §7§oRight-click to unleash the Void!',
]
AFTER_TIP = [
    'Void Blade',
    '§7Hits harder at night',
    '',
    '§7When in Main Hand:',
    '§2 8 Attack Damage',
    '§2 1.6 Attack Speed',
]
BEFORE_CHAT = [
    '§6[MyMod]§r §bYou have unleashed Shadow Extraction!',
    '§6[MyMod]§r §aAbility activated! ✦',
    '§6[MyMod]§r §eCooldown: 3.2s',
    '§6[MyMod]§r §cNot enough mana! (12/20)',
    '§6[MyMod]§r §cNot enough mana! (12/20)',
    '§6[MyMod]§r §eCooldown: 2.9s',
]

def tooltip_panel(lines, h):
    im, (cx, cy) = inventory_bg(h)
    tooltip(im, cx + 12 * U, cy + 6 * U, lines)
    return im

def chat_panel(h, before):
    im, hy = world_strip(h)
    if before:
        o = Image.new('RGBA', im.size, (0, 0, 0, 0)); od = ImageDraw.Draw(o)
        n = len(BEFORE_CHAT); top = hy - 14 * U - n * 9 * U
        w = max(line_width(l) for l in BEFORE_CHAT) + 4 * U
        od.rectangle([2 * U, top, 2 * U + w, top + n * 9 * U - 1], fill=(0, 0, 0, 128))
        im.alpha_composite(o)
        for i, l in enumerate(BEFORE_CHAT):
            draw_line(im, 3 * U, top + i * 9 * U + U // 2, l)
    else:
        t = 'Not enough mana'
        draw_line(im, (NW - line_width(t)) // 2, hy - 13 * U, t)
    return im

# ---------- page ----------
W, X0 = 1800, 30
X1 = X0 + 860 + 20
TIP_H = 114 * U    # native
CHAT_H = 100 * U
img = Image.new('RGBA', (W, 1240), BG + (255,)); d = ImageDraw.Draw(img)
d.text((X0, 22), 'Before (typical AI)', font=H1, fill=C_BEFORE)
d.text((X1, 22), 'After (with this skill)', font=H1, fill=C_AFTER)
d.text((X0, 68), 'Item tooltip', font=H2, fill=WHITE)
d.text((X1, 68), 'Item tooltip', font=H2, fill=WHITE)
d.text((X0 + 18 + d.textlength('Item tooltip', font=H2), 72), 'epic name, symbols, purple lore, stat wall', font=SM, fill=GREY)
d.text((X1 + 18 + d.textlength('Item tooltip', font=H2), 72), 'plain name, one gray line, vanilla attribute lines', font=SM, fill=GREY)
y = 104
img.alpha_composite(up(tooltip_panel(BEFORE_TIP, TIP_H)), (X0, y))
img.alpha_composite(up(tooltip_panel(AFTER_TIP, TIP_H)), (X1, y))
y += TIP_H * SCALE + 28
d.text((X0, y), 'Feedback', font=H2, fill=WHITE)
d.text((X1, y), 'Feedback', font=H2, fill=WHITE)
d.text((X0 + 18 + d.textlength('Feedback', font=H2), y + 4), 'every action logged to chat with a mod prefix', font=SM, fill=GREY)
d.text((X1 + 18 + d.textlength('Feedback', font=H2), y + 4), 'one quiet action bar line, plus a fizzle sound', font=SM, fill=GREY)
y += 36
img.alpha_composite(up(chat_panel(CHAT_H, True)), (X0, y))
img.alpha_composite(up(chat_panel(CHAT_H, False)), (X1, y))
y += CHAT_H * SCALE + 24
d.text((X0, y), "Mockup drawn from the skill's own assets, not an in-game screenshot.", font=TX, fill=GREY)
d.text((X0, y + 28), "Wording from SKILL.md's before/after table. GUI scale 4; text in GNU Unifont (Minecraft's fallback font), vanilla tooltip colors 0xF0100010 / 0x505000FF to 0x5028007F.",
       font=SM, fill=(120, 120, 130))
img = img.crop((0, 0, W, y + 64))
out = os.path.join(HERE, 'before_after.png')
img.convert('RGB').save(out)
print(out, img.size)
