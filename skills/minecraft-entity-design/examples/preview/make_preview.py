#!/usr/bin/env python3
"""make_preview.py - before/after mockup for the minecraft-entity-design skill.

Draws the same request ("a scary swamp mob") twice, as a flat front view at game
scale (1 model pixel = S screen pixels), next to a zombie-sized reference:
  BEFORE: the typical AI result (small head, 1 px arms, mixed texel density,
          noisy texture, black outline, red glowing eyes, random spikes).
  AFTER:  the bog lurker built with the skill (vanilla head size, 4 px limbs,
          1 texel = 1 model pixel, hand-placed ramps, painted eyes + eyes layer).
Below: flat silhouettes, which is the first test the skill asks for.

This is a MOCKUP (orthographic front view drawn with Pillow), not an in-game
screenshot. The "after" head texture is examples/png/bog_lurker_head.png.

Usage: python make_preview.py   (writes before_after_preview.png next to it)
"""
import os
import random
from PIL import Image, ImageDraw, ImageFilter, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
HEAD_PNG = os.path.join(HERE, "..", "png", "bog_lurker_head.png")
OUT = os.path.join(HERE, "before_after_preview.png")
S = 8                       # screen px per model px
BG = (60, 60, 60, 255)
GROUND = (44, 40, 36, 255)
TXT = (230, 230, 230, 255)
DIM = (170, 170, 170, 255)

PAL = {
    "a": "#1e2618", "b": "#2f3b22", "c": "#4a5a2c", "d": "#6b7a3a", "h": "#94a04f",
    "m": "#2b1d14", "n": "#4a3221", "k": "#b9ad8a", "K": "#7d7258", ".": None,
}

BODY = """dhddddcc
dccdcccb
cddcccbb
ccdccbcb
cccccbcb
cnccccbb
cnnccbnb
nmnnbnmb
nmmnnmmb
mmnmmmmb""".split()
ARM = """dccb
dccb
cdcb
ccbb
cccb
cbcb
ccbb
cccb
cnbb
cnnb
nmnb
nnmb
kmkb
KbKb""".split()
LEG = """cccb
ccbb
cbcb
nccb
nnbb
mnnb
mmnb
amma""".split()
HORN = ["k", "k", "K"]


def hexc(s):
    s = s.lstrip("#")
    return (int(s[0:2], 16), int(s[2:4], 16), int(s[4:6], 16), 255)


def grid_img(rows, mirror=False):
    h, w = len(rows), len(rows[0])
    im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if PAL[ch]:
                im.putpixel((w - 1 - x if mirror else x, y), hexc(PAL[ch]))
    return im


def paste_px(canvas, tex, x, y):
    """paste a texture where 1 texel = 1 model px = S screen px."""
    big = tex.resize((tex.width * S, tex.height * S), Image.NEAREST)
    canvas.alpha_composite(big, (x, y))


def zombie_ref(canvas, ox, ground):
    """grey zombie-sized reference: head 8, body 8x12, legs 4x12 (front view)."""
    d = ImageDraw.Draw(canvas)
    col = (110, 110, 110, 255)
    top = ground - 32 * S
    d.rectangle([ox, top, ox + 8 * S - 1, top + 8 * S - 1], fill=col)
    d.rectangle([ox, top + 8 * S, ox + 8 * S - 1, top + 20 * S - 1], fill=col)
    d.rectangle([ox - 4 * S, top + 8 * S, ox - 1, top + 20 * S - 1], fill=(95, 95, 95, 255))
    d.rectangle([ox + 8 * S, top + 8 * S, ox + 12 * S - 1, top + 20 * S - 1], fill=(95, 95, 95, 255))
    d.rectangle([ox, top + 20 * S, ox + 8 * S - 1, ground - 1], fill=(100, 100, 100, 255))
    d.line([ox + 4 * S, top + 20 * S, ox + 4 * S, ground - 1], fill=(80, 80, 80, 255), width=2)


def draw_after(canvas, cx, ground):
    head_tex = Image.open(HEAD_PNG).convert("RGBA").crop((8, 8, 16, 16))   # FRONT strip
    # front view, model px: legs 4x8, body 8x10, head 8x8 (hunched: sits 1 px into body), arms 4x14
    x0 = cx - 4 * S
    paste_px(canvas, grid_img(LEG), x0, ground - 8 * S)
    paste_px(canvas, grid_img(LEG, mirror=True), x0 + 4 * S, ground - 8 * S)
    body_top = ground - 18 * S
    paste_px(canvas, grid_img(BODY), x0, body_top)
    paste_px(canvas, grid_img(ARM), x0 - 4 * S, body_top + 1 * S)
    paste_px(canvas, grid_img(ARM, mirror=True), x0 + 8 * S, body_top + 1 * S)
    head_top = body_top - 7 * S
    paste_px(canvas, head_tex, x0, head_top)
    paste_px(canvas, grid_img(HORN), x0 + 6 * S, head_top - 3 * S)       # one crooked horn, asymmetric


def noise_tex(w, h, rng):
    """the AI way: 4 texels per model px, random greens, 100+ colors."""
    im = Image.new("RGBA", (w * 4, h * 4))
    for y in range(h * 4):
        for x in range(w * 4):
            g = rng.randint(60, 150)
            im.putpixel((x, y), (rng.randint(20, 70), g, rng.randint(10, 60), 255))
    return im


def draw_before(canvas, cx, ground, rng):
    d = ImageDraw.Draw(canvas)
    parts = []                       # (x, y, w, h) in model px, y from ground up (top-left)
    # realistic: legs 2x14, thin body 6x13, tiny head 5x5, 1 px arms 22 long
    parts.append((-3, 14, 2, 14)); parts.append((1, 14, 2, 14))
    parts.append((-3, 27, 6, 13))
    parts.append((-2.5, 32, 5, 5))
    parts.append((-5, 26, 1, 22)); parts.append((4, 26, 1, 22))
    for (mx, my, mw, mh) in parts:
        x = cx + int(mx * S)
        y = ground - int(my * S)
        tex = noise_tex(max(1, int(mw)), int(mh), rng)          # mixed density: 4x texels
        big = tex.resize((int(mw * S), int(mh * S)), Image.NEAREST)
        canvas.alpha_composite(big, (x, y))
        d.rectangle([x, y, x + int(mw * S) - 1, y + int(mh * S) - 1], outline=(0, 0, 0, 255), width=2)
    # random 0.5 px spikes at odd angles
    for i in range(24):
        sx = cx + rng.randint(-3 * S, 3 * S)
        sy = ground - rng.randint(18 * S, 32 * S)
        ln = rng.randint(2 * S, 3 * S)
        dx, dy = rng.uniform(-1, 1), rng.uniform(-1, -0.2)
        d.line([sx, sy, sx + int(dx * ln), sy + int(dy * ln)], fill=(20, 20, 20, 255), width=max(1, S // 2))
    # red glowing eyes: soft glow + pure red
    glow = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
    gd = ImageDraw.Draw(glow)
    ey = ground - 30 * S
    for ex in (cx - int(1.5 * S), cx + int(0.5 * S)):
        gd.ellipse([ex - S, ey - S, ex + 2 * S, ey + 2 * S], fill=(255, 0, 0, 180))
    glow = glow.filter(ImageFilter.GaussianBlur(S))
    canvas.alpha_composite(glow)
    for ex in (cx - int(1.5 * S), cx + int(0.5 * S)):
        d.rectangle([ex, ey, ex + S - 1, ey + S - 1], fill=(255, 0, 0, 255))


def silhouette(src, scale):
    a = src.split()[3]
    sil = Image.new("RGBA", src.size, (0, 0, 0, 0))
    sil.paste((20, 20, 20, 255), mask=a)
    return sil.resize((src.width // scale, src.height // scale), Image.NEAREST)


def font(size):
    for p in ("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",):
        if os.path.exists(p):
            return ImageFont.truetype(p, size)
    return ImageFont.load_default()


def main():
    rng = random.Random(7)
    PW, PH = 520, 360                      # one mob panel
    W, H = PW * 2 + 60, 820
    img = Image.new("RGBA", (W, H), BG)
    d = ImageDraw.Draw(img)
    f_title, f_head, f_txt = font(26), font(20), font(15)
    d.text((30, 18), "minecraft-entity-design: same request, \"a scary swamp mob\"", font=f_title, fill=TXT)
    d.text((30, 54), "Front view mockup at game scale (1 model pixel = 8 screen px), grey = vanilla zombie for size.",
           font=f_txt, fill=DIM)

    for i, label in enumerate(("BEFORE: without the skill", "AFTER: with the skill")):
        px = 30 + i * (PW + 0)
        d.text((px, 90), label, font=f_head, fill=(236, 120, 100, 255) if i == 0 else (150, 210, 120, 255))
        ground = 120 + PH
        d.rectangle([px, ground, px + PW - 30, ground + 10], fill=GROUND)
        # mobs drawn on their own layers so we can make silhouettes
        layer = Image.new("RGBA", img.size, (0, 0, 0, 0))
        cx = px + 330
        zombie_ref(img, px + 70, ground)
        d.text((px + 50, ground + 16), "zombie", font=f_txt, fill=DIM)
        if i == 0:
            draw_before(layer, cx, ground, rng)
        else:
            draw_after(layer, cx, ground)
        img.alpha_composite(layer)
        # silhouette inset
        bbox = layer.getbbox()
        sil = silhouette(layer.crop(bbox), 3)
        sy = ground + 50
        d.text((px, sy), "silhouette (first test):", font=f_txt, fill=DIM)
        img.alpha_composite(sil, (px + 200, sy))

    notes_before = [
        "- tiny 5 px head, 1 px arms: \"realistic\", reads as imported",
        "- 4 texels per model pixel, 100+ noise colors",
        "- pure black outline on every cube",
        "- red glowing eyes with a soft blur halo",
        "- 24 random half-pixel spikes at odd angles",
        "- silhouette: a thin stick figure that vanishes at range",
    ]
    notes_after = [
        "- 8x8x8 head, 4 px limbs, hunched: vanilla scale",
        "- 1 texel = 1 model pixel, 12 hand-placed colors",
        "- outlines are dark olive and brown, never #000000",
        "- 1 px painted eyes; glow only via an eyes layer",
        "- one crooked horn: one asymmetric signature shape",
        "- silhouette: solid mass, clear head, horn and long arms",
    ]
    for i, notes in enumerate((notes_before, notes_after)):
        px = 30 + i * PW
        for j, t in enumerate(notes):
            d.text((px, 620 + j * 24), t, font=f_txt, fill=TXT)
    d.text((30, H - 34), "Mockup drawn with Pillow from the skill's example texture; not an in-game screenshot.",
           font=f_txt, fill=DIM)
    img.convert("RGB").save(OUT)
    print(OUT)


if __name__ == "__main__":
    main()
