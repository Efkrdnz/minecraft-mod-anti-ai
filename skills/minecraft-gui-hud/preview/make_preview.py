#!/usr/bin/env python3
"""make_preview.py - before/after MOCKUP for the minecraft-gui-hud skill.

Row 1, HUD:   BEFORE = corner box with orange border, flat fill, "Mana: 13/20",
              text cooldown "Dash: 3.2s".
              AFTER  = 9x9 mana orbs in the vanilla right-hand HUD stack, a Dash
              ability slot left of the hotbar with the vanilla cooldown overlay
              (50% white, 0x7FFFFFFF, over the part still cooling).
Row 2, ability screen:
              BEFORE = dimmed screen, centered black box with a neon border, text list.
              AFTER  = beveled container with 18px slots, locked sprites, hover
              highlight 0x80FFFFFF and a vanilla tooltip.

Drawn with Pillow at GUI scale 4, nearest-neighbor. Sprites come from .grid files
(art/*.grid here, ../../minecraft-art-styles/assets/*/ability_icon.grid) read with
minecraft-pixel-art/scripts/pixelgrid.py. The 5x7 font, tooltip, container and slot
helpers are reused from minecraft-books-tooltips/examples/before_after/make_mockup.py.
World, hotbar, hearts, food and font are stand-ins, not Minecraft's textures.

Usage: python make_preview.py      (writes before_after.png next to this file)
Needs Pillow.
"""
import importlib.util
import os
import sys

from PIL import Image, ImageDraw, ImageFont

sys.dont_write_bytecode = True  # importing sibling scripts must not leave __pycache__ in the repo
HERE = os.path.dirname(os.path.abspath(__file__))
SKILLS = os.path.dirname(os.path.dirname(HERE))
OUT = os.path.join(HERE, "before_after.png")
S = 4  # GUI scale


def _load(name, path):
    spec = importlib.util.spec_from_file_location(name, path)
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod


pixelgrid = _load("pixelgrid", os.path.join(SKILLS, "minecraft-pixel-art", "scripts", "pixelgrid.py"))
mock = _load("bt_mock", os.path.join(SKILLS, "minecraft-books-tooltips", "examples", "before_after", "make_mockup.py"))
draw_text, text_width, container, slot, tooltip = (mock.draw_text, mock.text_width, mock.container,
                                                   mock.slot, mock.tooltip)


def grid(path):
    pal, frames, w, h = pixelgrid.parse_grid(path)
    return [pixelgrid.render(f, pal, w, h) for f in frames]


ART = os.path.join(HERE, "art")
MANA = grid(os.path.join(ART, "mana.grid"))          # full, half, empty, blink
DASH = grid(os.path.join(ART, "dash.grid"))[0]
SLOT = grid(os.path.join(ART, "slot.grid"))          # normal, ready
HEART, FOOD = grid(os.path.join(ART, "icons.grid"))[:2]
LOCK = grid(os.path.join(ART, "lock.grid"))[0]
ICONS = {s: grid(os.path.join(SKILLS, "minecraft-art-styles", "assets", s, "ability_icon.grid"))[0]
         for s in ("vanilla", "frost", "infernal", "nature", "celestial", "arcane")}

WHITE = (255, 255, 255, 255)
GRAY_TXT = (64, 64, 64, 255)


# ---------------------------------------------------------------- stand-in world
def world(w, h, horizon, crosshair=True):
    img = Image.new("RGBA", (w, h), (122, 166, 255, 255))
    d = ImageDraw.Draw(img)
    d.rectangle([0, horizon, w, h], fill=(121, 85, 58, 255))
    d.rectangle([0, horizon, w, horizon + 2], fill=(96, 168, 64, 255))
    for y in range(horizon + 5, h, 4):
        for x in range((y * 7) % 9, w, 9):
            img.putpixel((x, y), (100, 70, 48, 255))
    if not crosshair:  # screens hide the crosshair
        return img
    cx, cy = w // 2, horizon // 2
    d.line([cx - 4, cy, cx + 4, cy], fill=(230, 230, 230, 255))
    d.line([cx, cy - 4, cx, cy + 4], fill=(230, 230, 230, 255))
    return img


def vanilla_hud(img, x0, y_hot):
    """Stand-in hotbar, XP bar, hearts and food; returns (left, right, rows_top)."""
    d = ImageDraw.Draw(img)
    d.rectangle([x0, y_hot, x0 + 181, y_hot + 21], fill=(28, 28, 28, 255))
    for i in range(9):
        sx = x0 + 1 + i * 20
        d.rectangle([sx, y_hot + 1, sx + 19, y_hot + 20], fill=(70, 70, 70, 255))
        d.rectangle([sx + 1, y_hot + 2, sx + 18, y_hot + 19], fill=(52, 52, 52, 255))
    d.rectangle([x0 - 1, y_hot - 1, x0 + 22, y_hot + 22], outline=(235, 235, 235, 255), width=2)
    yx = y_hot - 6
    d.rectangle([x0, yx, x0 + 181, yx + 4], fill=(30, 44, 22, 255))
    d.rectangle([x0 + 1, yx + 1, x0 + 70, yx + 3], fill=(112, 200, 60, 255))
    yr = yx - 10
    for i in range(10):
        img.alpha_composite(HEART, (x0 + i * 8, yr))
        img.alpha_composite(FOOD, (x0 + 181 - 9 - i * 8, yr))
    return yr


def hud_before(W=240, H=110):
    img = world(W, H, 60)
    x0 = (W - 182) // 2
    vanilla_hud(img, x0, H - 22)
    d = ImageDraw.Draw(img)
    # the AI panel: translucent black box, 1px orange border, flat orange fill, numbers
    bx, by, bw, bh = 4, 4, 92, 13
    box = Image.new("RGBA", (W, H))
    bd = ImageDraw.Draw(box)
    bd.rectangle([bx, by, bx + bw, by + bh], fill=(0, 0, 0, 170))
    img.alpha_composite(box)
    d.rectangle([bx, by, bx + bw, by + bh], outline=(255, 136, 0, 255))
    d.rectangle([bx + 2, by + 2, bx + 2 + int((bw - 4) * 13 / 20), by + bh - 2], fill=(255, 136, 0, 255))
    t = "Mana: 13/20"
    draw_text(img, bx + (bw - text_width(t)) // 2 + 1, by + 3, t, WHITE)
    draw_text(img, 5, by + bh + 5, "Dash: 3.2s", (255, 170, 0, 255))
    return img


def hud_after(W=240, H=110):
    img = world(W, H, 60)
    x0 = (W - 182) // 2
    yr = vanilla_hud(img, x0, H - 22)
    # mana orbs: right stack, one row above food, 13/20 -> 6 full, 1 half, 3 empty
    units = 13
    right = x0 + 182
    for i in range(10):
        s = MANA[0] if units >= i * 2 + 2 else MANA[1] if units == i * 2 + 1 else MANA[2]
        img.alpha_composite(s, (right - i * 8 - 9, yr - 10))
    # ability slot left of the hotbar (offhand side) with the vanilla cooldown overlay
    sx, sy = x0 - 26, H - 20
    img.alpha_composite(SLOT[0], (sx, sy))
    img.alpha_composite(DASH, (sx + 1, sy + 1))
    f = 0.6  # 60 % of the cooldown left: bottom 60 % stays covered, shrinks downward
    k = sy + 1 + int(16 * (1 - f))
    ov = Image.new("RGBA", img.size)
    ImageDraw.Draw(ov).rectangle([sx + 1, k, sx + 16, sy + 16], fill=(255, 255, 255, 127))
    img.alpha_composite(ov)
    return img


# ---------------------------------------------------------------- ability screen
def dim_world(W, H):
    img = world(W, H, 70, crosshair=False)
    img.alpha_composite(Image.new("RGBA", (W, H), (0, 0, 0, 120)))
    return img


def screen_before():
    W, H = 240, 170
    img = dim_world(W, H)
    # fillGradient over the whole screen, then a centered black box with neon border
    g = Image.new("RGBA", (W, H))
    gd = ImageDraw.Draw(g)
    for y in range(H):
        a = int(0xC0 + (0xD0 - 0xC0) * y / H)
        gd.line([0, y, W, y], fill=(16, 16, 16, a))
    img.alpha_composite(g)
    bw, bh = 150, 126
    bx, by = (W - bw) // 2, (H - bh) // 2
    d = ImageDraw.Draw(img)
    d.rectangle([bx, by, bx + bw, by + bh], fill=(8, 8, 10, 255))
    glow = Image.new("RGBA", (W, H))
    ImageDraw.Draw(glow).rectangle([bx - 1, by - 1, bx + bw + 1, by + bh + 1], outline=(190, 70, 255, 110))
    img.alpha_composite(glow)
    d.rectangle([bx, by, bx + bw, by + bh], outline=(190, 70, 255, 255))
    t = "ABILITIES"
    draw_text(img, bx + (bw - text_width(t)) // 2, by + 7, t, (200, 110, 255, 255))
    d.line([bx + 10, by + 19, bx + bw - 10, by + 19], fill=(190, 70, 255, 255))
    rows = [("Dash", "READY", (85, 255, 85, 255), False),
            ("Fireball", "3.2s", (255, 170, 0, 255), True),
            ("Frost Nova", "READY", (85, 255, 85, 255), False),
            ("Blink", "LOCKED", (255, 85, 85, 255), False),
            ("Meteor", "LOCKED", (255, 85, 85, 255), False),
            ("Soul Drain", "LOCKED", (255, 85, 85, 255), False)]
    for i, (name, state, col, hover) in enumerate(rows):
        y = by + 27 + i * 14
        ncol = (220, 140, 255, 255) if hover else WHITE
        if hover:
            hl = Image.new("RGBA", (W, H))
            ImageDraw.Draw(hl).rectangle([bx + 4, y - 3, bx + bw - 4, y + 9], fill=(190, 70, 255, 60))
            img.alpha_composite(hl)
        draw_text(img, bx + 10, y, "▶ " + name, ncol)
        draw_text(img, bx + bw - 10 - text_width(state), y, state, col)
    return img


def screen_after():
    W, H = 240, 170
    img = dim_world(W, H)
    cw, ch = 176, 100
    cx, cy = (W - cw) // 2, 34
    container(img, cx, cy, cw, ch)
    draw_text(img, cx + 8, cy + 6, "Abilities", GRAY_TXT, shadow=False)
    order = ["vanilla", "frost", "infernal", "nature", "celestial", "arcane", None, None, None]
    learned = [ICONS[s] for s in order if s] + [DASH]
    for i in range(9):
        r, c = divmod(i, 9)
        x, y = cx + 7 + c * 18, cy + 17 + r * 18
        slot(img, x, y)
        if i < len(learned):
            img.alpha_composite(learned[i], (x + 1, y + 1))
    for i in range(9):  # second row: locked abilities
        x, y = cx + 7 + i * 18, cy + 35
        slot(img, x, y)
        img.alpha_composite(LOCK, (x + 1, y + 1))
        ov = Image.new("RGBA", img.size)
        ImageDraw.Draw(ov).rectangle([x + 1, y + 1, x + 16, y + 16], fill=(0, 0, 0, 70))
        img.alpha_composite(ov)
    draw_text(img, cx + 8, cy + 58, "Equipped", GRAY_TXT, shadow=False)
    eq = [ICONS["frost"], ICONS["infernal"], DASH]
    for i, ic in enumerate(eq):
        x, y = cx + 7 + i * 18, cy + 69
        img.alpha_composite(SLOT[1] if i == 0 else SLOT[0], (x, y))  # frame 1 = "ready" flash
        img.alpha_composite(ic, (x + 1, y + 1))
        if i == 1:  # still cooling: vanilla 50 % white overlay over the remaining part
            k = y + 1 + int(16 * (1 - 0.4))
            ov = Image.new("RGBA", img.size)
            ImageDraw.Draw(ov).rectangle([x + 1, k, x + 16, y + 16], fill=(255, 255, 255, 127))
            img.alpha_composite(ov)
    # hover on the equipped Dash: vanilla slot highlight + vanilla tooltip beside the cursor
    hx, hy = cx + 7 + 36, cy + 69
    ov = Image.new("RGBA", img.size)
    ImageDraw.Draw(ov).rectangle([hx + 1, hy + 1, hx + 16, hy + 16], fill=(255, 255, 255, 128))
    img.alpha_composite(ov)
    tooltip(img, hx + 22, hy - 2, [("Dash", WHITE, False),
                                   ("Lunges you forward", (170, 170, 170, 255), False)])
    return img


# ---------------------------------------------------------------- canvas
def font(size, bold=False):
    name = "DejaVuSans-Bold.ttf" if bold else "DejaVuSans.ttf"
    return ImageFont.truetype(os.path.join("/usr/share/fonts/truetype/dejavu", name), size)


def main():
    pad = 24
    cells = [(hud_before(), hud_after()), (screen_before(), screen_after())]
    row_titles = ["HUD: mana bar and an ability cooldown", "Ability selection screen"]
    notes = [("Corner box, 1 px orange border, flat fill, numbers, text timer.",
              "Mana orbs in the HUD stack. Ability slot, vanilla white cooldown overlay."),
             ("Full-screen gradient, black box, neon border, text list.",
              "Beveled background, 18 px slots, locked sprites, vanilla tooltip.")]
    cw = 240 * S
    W = pad * 3 + cw * 2
    H = 80 + sum(c[0].height * S + 110 for c in cells) + 70
    canvas = Image.new("RGBA", (W, H), (30, 30, 34, 255))
    d = ImageDraw.Draw(canvas)
    d.text((pad, 20), "Before (typical AI)", font=font(36, True), fill=(255, 140, 60, 255))
    d.text((pad * 2 + cw, 20), "After (with this skill)", font=font(36, True), fill=(110, 190, 255, 255))
    y = 80
    for (a, b), title, (na, nb) in zip(cells, row_titles, notes):
        d.text((pad, y), title, font=font(26, True), fill=(225, 225, 225, 255))
        y += 40
        for k, img in enumerate((a, b)):
            x = pad + k * (cw + pad)
            canvas.alpha_composite(img.resize((img.width * S, img.height * S), Image.NEAREST), (x, y))
        y += a.height * S + 12
        d.text((pad, y), na, font=font(22), fill=(200, 200, 200, 255))
        d.text((pad * 2 + cw, y), nb, font=font(22), fill=(200, 200, 200, 255))
        y += 58
    d.text((pad, H - 56), "Mockup drawn from the skill's own assets, not an in-game screenshot.",
           font=font(22), fill=(225, 225, 225, 255))
    d.text((pad, H - 28), "World, hotbar, hearts, food and font are simple stand-ins. GUI scale 4.",
           font=font(18), fill=(150, 150, 150, 255))
    canvas.convert("RGB").save(OUT)
    print(OUT)


if __name__ == "__main__":
    main()
