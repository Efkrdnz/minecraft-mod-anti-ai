"""Side-by-side mockup GIF of a ground slam: AI default vs minecraft-game-feel.
1 GIF frame = 1 game tick (50 ms). Drawn at game-pixel scale, upscaled x3 nearest."""
import random, math, sys
from PIL import Image, ImageDraw, ImageFont

OUT = sys.argv[1]
W, H, S = 160, 96, 3
GROUND = 72
SKY = (120, 167, 255)
GRASS = [(89, 140, 48), (110, 164, 58), (74, 118, 40)]
DIRT = [(134, 96, 67), (115, 82, 57), (150, 108, 76)]
TICKS = 46
random.seed(4)

def ground_tex():
    g = Image.new("RGB", (W, H - GROUND))
    px = g.load()
    for x in range(W):
        for y in range(H - GROUND):
            pal = GRASS if y < 3 else DIRT
            px[x, y] = pal[(x * 7 + y * 13 + (x // 8) * 5) % 3 if (x + y) % 5 else 0]
    return g
GTEX = ground_tex()

def draw_player(d, x, y, pose):
    """x = center, y = feet. pose: stand / crouch / air / slam"""
    skin, shirt, pants, hair = (199, 140, 104), (0, 170, 170), (60, 60, 160), (70, 45, 30)
    h = 12 if pose in ("stand", "air") else 9
    top = y - h
    d.rectangle([x - 2, top, x + 1, top + 3], fill=skin)           # head
    d.rectangle([x - 2, top, x + 1, top], fill=hair)
    d.rectangle([x - 2, top + 4, x + 1, top + 7 if h == 12 else top + 5], fill=shirt)
    d.rectangle([x - 2, y - 3 if h == 12 else y - 2, x + 1, y - 1], fill=pants)
    # arms + hammer
    if pose == "stand":
        d.rectangle([x + 2, top + 4, x + 2, top + 7], fill=skin)
        d.rectangle([x + 3, top + 6, x + 3, top + 10], fill=(110, 80, 50))
        d.rectangle([x + 2, top + 10, x + 5, top + 11], fill=(150, 150, 150))
    elif pose in ("crouch", "air"):    # hammer raised overhead
        d.rectangle([x + 2, top + 1, x + 2, top + 4], fill=skin)
        d.rectangle([x + 2, top - 5, x + 2, top], fill=(110, 80, 50))
        d.rectangle([x, top - 7, x + 4, top - 5], fill=(150, 150, 150))
        d.point((x + 4, top - 7), fill=(200, 200, 200))
    else:                               # slam: hammer in the ground in front
        d.rectangle([x + 2, top + 4, x + 4, top + 4], fill=skin)
        d.rectangle([x + 5, top + 4, x + 5, y - 1], fill=(110, 80, 50))
        d.rectangle([x + 3, y - 3, x + 7, y - 1], fill=(150, 150, 150))

def draw_mob(d, x, y, hurt):
    c = (204, 80, 80) if hurt else (68, 140, 60)
    d.rectangle([x - 2, y - 12, x + 1, y - 9], fill=(96, 160, 80) if not hurt else (230, 110, 110))
    d.point((x - 1, y - 11), fill=(20, 20, 20)); d.point((x + 1, y - 11), fill=(20, 20, 20))
    d.rectangle([x - 2, y - 8, x + 1, y - 4], fill=(40, 120, 140) if not hurt else c)
    d.rectangle([x + 2, y - 8, x + 4, y - 8], fill=c)
    d.rectangle([x - 2, y - 3, x + 1, y - 1], fill=(50, 50, 110))

def base():
    im = Image.new("RGB", (W, H), SKY)
    im.paste(GTEX, (0, GROUND))
    return im

MOBS0 = [30.0, 76.0, 96.0]
PX = 56

# ---------------------------------------------------------------- AI version
def ai_frames():
    frames = []
    mobs = [[x, float(GROUND), 0.0, 0.0] for x in MOBS0]
    shake = 0
    ring_r = 0
    for t in range(TICKS):
        if t == 2:
            for m in mobs: m[3] = -1.6               # straight up, no horizontal
            shake = 40; ring_r = 1
        for m in mobs:
            if t >= 2:
                m[3] += 0.02                          # almost no gravity: floaty
                m[1] += m[3]
        im = base(); d = ImageDraw.Draw(im)
        draw_player(d, PX, GROUND, "stand")          # body never moves
        for m in mobs: draw_mob(d, int(m[0]), int(m[1]), t >= 2)
        if ring_r:                                    # perfect ring of dust
            for k in range(28):
                a = k / 28 * 2 * math.pi
                d.point((int(PX + math.cos(a) * ring_r), int(GROUND - 2 + math.sin(a) * ring_r * 0.35)), fill=(255, 140, 0))
            ring_r += 3
            if ring_r > 60: ring_r = 0
        if t >= 2:
            d.rectangle([0, H - 9, W, H], fill=(0, 0, 0))
            d.text((2, H - 9), "[Slam] Ground Slam activated!", fill=(220, 90, 255), font=FONT)
        if shake > 0:                                 # big shake every tick for 2 s
            ox, oy = random.randint(-6, 6), random.randint(-6, 6)
            im = im.transform(im.size, Image.AFFINE, (1, 0, ox, 0, 1, oy), fillcolor=(0, 0, 0))
            shake -= 1
        frames.append(im)
    return frames

# ---------------------------------------------------------------- skill version
RING = [  # hand-drawn shockwave sprite, 3 frames, broken outline
    ["....####....", "..##....##..", ".#........#.", "..##....##..", "....####...."],
    ["...##..###...", ".##.......##.", "#...........#", ".##.......##.", "...###..##..."],
    ["..#...##...#..", "#............#", "..............", "#............#", "..##.....#...."],
]
def skill_frames():
    frames = []
    py, vy, pose = float(GROUND), 0.0, "stand"
    px = float(PX)
    mobs = [[x, float(GROUND), 0.0, 0.0, 0] for x in MOBS0]
    debris = []
    land_t = None
    hitstop = 0
    dip = [2, 1, 1, 1, 0]
    ring_age = -1
    cd = 0
    for t in range(TICKS):
        frozen = hitstop > 0
        if not frozen:
            if 1 <= t <= 6: pose = "crouch"                      # wind-up
            if t == 7: pose, vy = "air", -3.2                    # leap
            if pose == "air":
                vy += 0.55; py += vy; px += 0.4
                if py >= GROUND and vy > 0:
                    py, pose, land_t = GROUND, "slam", t
                    hitstop = 3; ring_age = 0; cd = 1
                    for m in mobs:
                        dist = m[0] - px
                        f = max(0.0, 1 - abs(dist) / 48)
                        m[2] = math.copysign(3.2 * f, dist); m[3] = -2.8 * f; m[4] = 3
                    for k in range(7):
                        debris.append([px + random.uniform(-6, 6), GROUND - 1.0,
                                       random.uniform(-1.2, 1.2), random.uniform(-3, -1.5)])
            for m in mobs:
                if land_t is not None and t > land_t + 3:
                    m[3] += 0.5; m[0] += m[2]; m[1] += m[3]
                    if m[1] >= GROUND: m[1] = GROUND; m[3] = 0; m[2] *= 0.546   # ground friction
                    else: m[2] *= 0.91
                if m[4] and t > (land_t or 0) + 3: m[4] -= 1
            for p in debris:
                if t > land_t + 3:
                    p[3] += 0.4; p[0] += p[2]; p[1] += p[3]
            debris = [p for p in debris if p[1] < GROUND + 1]
        im = base(); d = ImageDraw.Draw(im)
        if land_t is not None:                                    # crack decal
            for dx, dy in [(-4, 0), (-3, 1), (-2, 0), (2, 0), (3, 1), (5, 1), (0, 1)]:
                d.point((int(px) + 5 + dx, GROUND + dy), fill=(60, 45, 35))
        draw_player(d, int(px), int(py), pose)
        for m in mobs: draw_mob(d, int(m[0]), int(m[1]), m[4] > 0)
        for p in debris: d.point((int(p[0]), int(p[1])), fill=(120, 86, 60))
        if ring_age >= 0:
            fr = min(2, ring_age // 2) if ring_age > 0 else 0   # frame 0 held during hit-stop
            spr = RING[fr]; sw = len(spr[0])
            for yy, row in enumerate(spr):
                for xx, ch in enumerate(row):
                    if ch == "#":
                        for s in range(1 + fr):                  # sprite drawn larger per frame
                            d.point((int(px) + 5 - sw * (fr + 1) // 2 + xx * (fr + 1) + s, GROUND - 3 + yy - 1), fill=(230, 220, 190))
            if not frozen:
                ring_age += 1
                if ring_age > 6: ring_age = -1
        # cooldown slot, stepped sweep (bottom right)
        sx, sy = W - 14, H - 14
        d.rectangle([sx, sy, sx + 11, sy + 11], fill=(139, 139, 139))
        d.line([sx, sy, sx + 11, sy], fill=(55, 55, 55)); d.line([sx, sy, sx, sy + 11], fill=(55, 55, 55))
        d.line([sx + 11, sy + 1, sx + 11, sy + 11], fill=(255, 255, 255)); d.line([sx + 1, sy + 11, sx + 11, sy + 11], fill=(255, 255, 255))
        d.rectangle([sx + 3, sy + 3, sx + 8, sy + 5], fill=(150, 150, 150)); d.rectangle([sx + 5, sy + 6, sx + 6, sy + 9], fill=(110, 80, 50))
        if cd:
            left = 10 - min(10, (t - land_t) // 4)
            if left > 0:   # vanilla-style translucent white sweep over the icon
                box = (sx + 1, sy + 11 - left, sx + 11, sy + 11)
                reg = im.crop(box); im.paste(Image.blend(reg, Image.new("RGB", reg.size, (255, 255, 255)), 0.5), box)
        if land_t is not None and t >= land_t:                     # camera dip, stepped
            k = t - land_t
            oy = dip[k] if k < len(dip) else 0
            if oy: im = im.transform(im.size, Image.AFFINE, (1, 0, 0, 0, 1, -oy), fillcolor=SKY)
        if frozen: hitstop -= 1
        frames.append(im)
    return frames

def label_bar(text, w, color):
    im = Image.new("RGB", (w, 26), (30, 30, 30)); d = ImageDraw.Draw(im)
    d.text((8, 4), text, fill=color, font=BIG)
    return im

FONT = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", 7)
BIG = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 15)
SMALL = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", 12)

a, b = ai_frames(), skill_frames()
out = []
pw = W * S
for t in range(TICKS):
    canvas = Image.new("RGB", (pw * 2 + 12, H * S + 26 + 22), (30, 30, 30))
    canvas.paste(label_bar("Without the skill (AI default)", pw, (255, 120, 120)), (0, 0))
    canvas.paste(label_bar("With minecraft-game-feel", pw, (140, 230, 140)), (pw + 12, 0))
    canvas.paste(a[t].resize((pw, H * S), Image.NEAREST), (0, 26))
    canvas.paste(b[t].resize((pw, H * S), Image.NEAREST), (pw + 12, 26))
    d = ImageDraw.Draw(canvas)
    d.text((8, 26 + H * S + 4), f"tick {t:2d}   mockup drawn at game scale, not in-game footage   1 frame = 1 tick (50 ms)", fill=(200, 200, 200), font=SMALL)
    out.append(canvas)
out[0].save(OUT + ".gif", save_all=True, append_images=out[1:], duration=[50] * (TICKS - 1) + [1200], loop=0, optimize=True)
# key-frame strip PNG
keys = [0, 4, 8, 13, 15, 18, 24, 34]
strip = Image.new("RGB", (len(keys) * (W * 2 + 4), 2 * H * 2 + 40), (30, 30, 30))
d = ImageDraw.Draw(strip)
for i, t in enumerate(keys):
    x = i * (W * 2 + 4)
    strip.paste(a[t].resize((W * 2, H * 2), Image.NEAREST), (x, 16))
    strip.paste(b[t].resize((W * 2, H * 2), Image.NEAREST), (x, 16 + H * 2 + 8))
    d.text((x + 4, 1), f"tick {t}", fill=(220, 220, 220), font=SMALL)
d.text((4, 2 * H * 2 + 25), "top: AI default    bottom: with minecraft-game-feel    (mockup at game scale)", fill=(200, 200, 200), font=SMALL)
strip.save(OUT + "_keyframes.png")
print("ok")
