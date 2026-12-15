"""Draws preview/before_after.png (+ before_after.gif) for the minecraft-ability-vfx skill.

"Fire nova" from examples/before-after.md, at game scale (32 px per block, seen
from the side and a bit above):
  Before: the 360-degree loop of orange DustParticleOptions (1,296 dots in rings).
  After:  preview/fire_burst.grid (6 frames) + 10 embers (minecraft-pixel-art/examples/ember.grid)
          + 3 smoke puffs (examples/particles/smoke_puff.grid) + a ground ring decal
          (examples/particles/shockwave_ring.grid), 14 particles.
Second row: a dust-dot "laser" vs a textured beam quad (preview/beam.grid, scrolling UV).

Needs Pillow. Run: python make_preview.py
"""
import math, os, random, sys
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
SKILL = os.path.dirname(HERE)
SKILLS = os.path.dirname(SKILL)
sys.dont_write_bytecode = True   # keep __pycache__ out of the skill folders
sys.path.insert(0, os.path.join(SKILLS, 'minecraft-pixel-art', 'scripts'))
from pixelgrid import parse_grid, render  # noqa: E402

def frames(path):
    p, fr, w, h = parse_grid(path)
    return [render(f, p, w, h) for f in fr]
PART = os.path.join(SKILL, 'examples', 'particles')
S = {
    'burst': frames(os.path.join(HERE, 'fire_burst.grid')),
    'beam': frames(os.path.join(HERE, 'beam.grid'))[0],
    'ember': frames(os.path.join(SKILLS, 'minecraft-pixel-art', 'examples', 'ember.grid')),
    'smoke': frames(os.path.join(PART, 'smoke_puff.grid')),
    'ring': frames(os.path.join(PART, 'shockwave_ring.grid')),
    'spark': frames(os.path.join(PART, 'spark.grid')),
}

def F(p, s):
    try: return ImageFont.truetype(p, s)
    except OSError: return ImageFont.load_default()
H1 = F('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', 34)
H2 = F('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', 22)
TX = F('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 20)
SM = F('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 17)
MO = F('/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf', 16)
BG, PANEL = (30, 30, 36), (42, 42, 50)
C_BEFORE, C_AFTER, GREY, WHITE = (240, 140, 60), (110, 200, 240), (150, 150, 160), (230, 230, 235)

BL = 32            # px per block
SQ = 0.33          # depth squash of the ground plane (view from a bit above)

# ---------------- scene ----------------
def scene(w, h, feet):
    im = Image.new('RGBA', (w, h), (0, 0, 0, 255)); d = ImageDraw.Draw(im)
    top = feet - int(5.6 * BL * SQ)          # far edge of the ground plane
    d.rectangle([0, 0, w, top // 2], fill=(120, 160, 220)); d.rectangle([0, top // 2, w, top], fill=(150, 185, 235))
    face = h - 34                            # front face of the ground (dirt)
    row_h = BL * SQ
    r = 0; y = top
    while y < face:
        y2 = min(face, int(top + (r + 1) * row_h))
        for bx in range(-1, w // BL + 1):
            x = bx * BL + (8 if r % 2 else 0)
            c = (92, 148, 52) if (bx * 7 + r * 3) % 5 else (84, 138, 48)
            d.rectangle([x, int(y), x + BL - 1, y2 - 1], fill=c)
            if (bx + r) % 3 == 0: d.rectangle([x + 9, int(y) + 3, x + 12, int(y) + 4], fill=(110, 168, 60))
            if (bx * 5 + r) % 4 == 1: d.rectangle([x + 21, int(y) + 5, x + 24, int(y) + 6], fill=(70, 118, 40))
        y = y2; r += 1
    d.rectangle([0, face, w, face + 4], fill=(70, 118, 40))
    d.rectangle([0, face + 5, w, h], fill=(120, 86, 56))
    for x in range(0, w, BL):
        d.rectangle([x + 6, face + 12, x + 11, face + 16], fill=(96, 68, 44)); d.rectangle([x + 20, face + 22, x + 25, face + 25], fill=(96, 68, 44))
    return im

def person(im, x, feet, body=(60, 110, 160), skin=(198, 150, 110)):
    d = ImageDraw.Draw(im); top = feet - 2 * BL
    d.rectangle([x - 8, top, x + 7, top + 15], fill=skin); d.rectangle([x - 8, top + 16, x + 7, top + 39], fill=body)
    d.rectangle([x - 8, top + 40, x - 1, feet - 1], fill=(50, 50, 90)); d.rectangle([x, top + 40, x + 7, feet - 1], fill=(44, 44, 80))
    d.rectangle([x - 4, top + 6, x - 3, top + 7], fill=(40, 30, 30)); d.rectangle([x + 2, top + 6, x + 3, top + 7], fill=(40, 30, 30))
def mob(im, x, feet): person(im, x, feet, body=(70, 120, 90), skin=(90, 140, 90))

def put(im, spr, cx, cy, sx, sy=None, anchor='center'):
    sy = sy or sx
    s = spr.resize((spr.width * sx, spr.height * sy), Image.NEAREST)
    y = int(cy - s.height) if anchor == 'bottom' else int(cy - s.height / 2)
    im.alpha_composite(s, (int(cx - s.width / 2), y))

def proj(cx, feet, x, y, z):   # world offset in blocks -> screen
    return cx + x * BL, feet + z * BL * SQ - y * BL * 0.95

def dust_dot(d, sx, sy, size, col):
    s = max(1, int(size)); d.rectangle([int(sx - s / 2), int(sy - s / 2), int(sx - s / 2) + s - 1, int(sy - s / 2) + s - 1], fill=col)

# ---------------- fire nova: before ----------------
PW, PH = 338, 270
FEET = 175
rnd = random.Random(11)
DUST = []
for i in range(0, 360, 5):
    rad = math.radians(i)
    r = 0.5
    while r < 5:
        life = int(8 / (rnd.random() * 0.8 + 0.2) * 1.5) // 2   # vanilla-like dust lifetime, scale 1.5
        b = rnd.uniform(0.6, 1.0)
        DUST.append((math.cos(rad) * r, 0.1, math.sin(rad) * r, life, (int(255 * b), int(128 * b), 0),
                     rnd.uniform(-0.02, 0.02), rnd.uniform(0.0, 0.03), rnd.uniform(-0.02, 0.02), rnd.uniform(4.5, 6.5)))
        r += 0.25

def nova_before(t):
    im = scene(PW, PH, FEET); cx = PW // 2
    person(im, cx, FEET)
    d = ImageDraw.Draw(im)
    live = [p for p in DUST if t <= p[3]]
    for x, y, z, life, col, vx, vy, vz, size in sorted(live, key=lambda p: p[2]):
        grow = min(1.0, (t + 1) / life * 32)
        sx, sy = proj(cx, FEET, x + vx * t, y + vy * t, z + vz * t)
        if z < 0 or abs(x) > 0.3:      # dots behind the player are hidden by him only roughly; fine for a mockup
            dust_dot(d, sx, sy, size * grow, col)
    person_overlay = Image.new('RGBA', im.size, (0, 0, 0, 0)); person(person_overlay, cx, FEET)
    # dots in front of the player (z > 0) are drawn over him
    d2 = ImageDraw.Draw(person_overlay)
    for x, y, z, life, col, vx, vy, vz, size in live:
        if z > 0.15 and abs(x) < 0.5:
            sx, sy = proj(cx, FEET, x + vx * t, y + vy * t, z + vz * t); dust_dot(d2, sx, sy, size, col)
    im.alpha_composite(person_overlay)
    return im, len(live)

# ---------------- fire nova: after ----------------
r2 = random.Random(4)
EMBERS = [dict(x=r2.gauss(0, 1.4), y=0.5 + abs(r2.gauss(0, 0.3)), z=r2.gauss(0, 0.8), vx=r2.uniform(-0.08, 0.08),
               vy=r2.uniform(0.05, 0.14), vz=r2.uniform(-0.04, 0.04), life=r2.randint(6, 9), born=1) for _ in range(10)]
SMOKE = [dict(x=r2.uniform(-1.0, 1.0), y=0.6, z=r2.uniform(-0.4, 0.4), life=12, born=3) for _ in range(3)]

def nova_after(t):
    im = scene(PW, PH, FEET); cx = PW // 2
    ring_f = t // 2
    if 1 <= ring_f < 5: put(im, S['ring'][ring_f], cx, FEET, 9, 3)  # flat ground decal, squashed like the ground plane
    behind = [e for e in EMBERS if e['z'] < 0]
    front = [e for e in EMBERS if e['z'] >= 0]
    def embers(lst):
        for e in lst:
            a = t - e['born']
            if 0 <= a < e['life']:
                f = min(3, a * 4 // e['life'])
                y = e['y'] + e['vy'] * a - 0.012 * a * a
                sx, sy = proj(cx, FEET, e['x'] + e['vx'] * a, max(0.05, y), e['z'] + e['vz'] * a)
                put(im, S['ember'][f], sx, sy, 2)
    embers(behind)
    person(im, cx, FEET)
    bf = min(5, t * 6 // 10)
    if t < 11: put(im, S['burst'][bf], cx, FEET + 10, 5, anchor='bottom')
    embers(front)
    for s in SMOKE:
        a = t - s['born']
        if 0 <= a < s['life']:
            f = min(4, a * 5 // s['life'])
            sx, sy = proj(cx, FEET, s['x'], s['y'] + 0.06 * a, s['z'])
            put(im, S['smoke'][f], sx, sy, 3)
    n = 1 + (1 if 1 <= ring_f < 5 else 0) + sum(1 for e in EMBERS if 0 <= t - e['born'] < e['life']) + sum(1 for s in SMOKE if 0 <= t - s['born'] < s['life'])
    return im, n

# ---------------- beam row ----------------
BW, BH = 854, 210
BFEET = 150
def beam_scene():
    im = scene(BW, BH, BFEET); person(im, 80, BFEET); mob(im, BW - 90, BFEET); return im
HAND_Y = BFEET - int(1.25 * BL)
X_FROM, X_TO = 96, BW - 98

def beam_before():
    im = beam_scene(); d = ImageDraw.Draw(im); rr = random.Random(2); n = 0
    x = X_FROM
    while x < X_TO:                                   # a dust particle every 0.1 block
        b = rr.uniform(0.6, 1.0); dust_dot(d, x, HAND_Y + rr.uniform(-1, 1), rr.uniform(4.5, 6), (int(255 * b), int(128 * b), 0))
        x += 0.1 * BL; n += 1
    cx, cy = X_TO, HAND_Y
    for a in range(0, 360, 15):                        # and the "impact ring"
        dust_dot(d, cx + 26 * math.cos(math.radians(a)), cy + 26 * math.sin(math.radians(a)), 5, (255, 150, 30)); n += 1
    return im, n

def beam_after(scroll=5):
    im = beam_scene()
    tile = S['beam']; th = tile.height * 2
    length = X_TO - X_FROM
    strip = Image.new('RGBA', (length + tile.width * 2, th), (0, 0, 0, 0))
    big = tile.resize((tile.width * 2, th), Image.NEAREST)
    for x in range(0, strip.width, big.width): strip.alpha_composite(big, (x, 0))
    strip = strip.crop((scroll * 2, 0, scroll * 2 + length, th))
    im.alpha_composite(strip, (X_FROM, HAND_Y - th // 2))
    put(im, S['spark'][1], X_FROM + 2, HAND_Y, 3)                  # muzzle glint
    put(im, S['spark'][1], X_TO, HAND_Y, 4)                         # impact
    put(im, S['ember'][1], X_TO - 14, HAND_Y - 22, 2); put(im, S['ember'][2], X_TO + 18, HAND_Y - 30, 2)
    put(im, S['smoke'][1], X_TO + 6, HAND_Y - 44, 3)
    return im, 4

# ---------------- page ----------------
W = 1800; M = 31; GAP = 12
TICKS_B = [0, 2, 5, 9, 14]
TICKS_A = [0, 2, 4, 6, 9]
img = Image.new('RGBA', (W, 1600), BG + (255,)); d = ImageDraw.Draw(img)

def badge(x, y, text, col):
    w = d.textlength(text, font=SM) + 16
    d.rounded_rectangle([x, y, x + w, y + 26], radius=6, fill=(20, 20, 24))
    d.text((x + 8, y + 3), text, font=SM, fill=col)

y = 20
d.text((M, y), 'Fire nova', font=H1, fill=WHITE)
d.text((M + 20 + d.textlength('Fire nova', font=H1), y + 12), 'frames at game scale (32 px per block), caster in the middle', font=TX, fill=GREY)
y += 60
d.text((M, y), 'Before (typical AI)', font=H2, fill=C_BEFORE)
d.text((M + 20 + d.textlength('Before (typical AI)', font=H2), y + 3), 'for angle 0..360 step 5, r 0.5..5 step 0.25: one orange DustParticleOptions each', font=SM, fill=GREY)
y += 34
for i, t in enumerate(TICKS_B):
    x = M + i * (PW + GAP)
    im, n = nova_before(t)
    img.alpha_composite(im, (x, y))
    badge(x + 8, y + 8, f'{n:,} particles', (255, 150, 120))
    d.text((x, y + PH + 6), f'tick {t}', font=SM, fill=GREY)
y += PH + 44
d.text((M, y), 'After (with this skill)', font=H2, fill=C_AFTER)
d.text((M + 20 + d.textlength('After (with this skill)', font=H2), y + 3), '1 drawn fire_burst (6 frames) + 10 embers + 3 smoke + 1 ground ring decal, plus a sound pair', font=SM, fill=GREY)
y += 34
for i, t in enumerate(TICKS_A):
    x = M + i * (PW + GAP)
    im, n = nova_after(t)
    img.alpha_composite(im, (x, y))
    badge(x + 8, y + 8, f'{n} particle' + ('' if n == 1 else 's'), (150, 220, 150))
    d.text((x, y + PH + 6), f'tick {t}', font=SM, fill=GREY)
y += PH + 50

# beam row
d.text((M, y), 'Beam', font=H1, fill=WHITE)
d.text((M + 20 + d.textlength('Beam', font=H1), y + 12), 'caster to target, one frame', font=TX, fill=GREY)
y += 56
BX1 = M + BW + 30
d.text((M, y), 'Before: dust particle every 0.1 block', font=H2, fill=C_BEFORE)
d.text((BX1, y), 'After: textured quad, scrolling texture', font=H2, fill=C_AFTER)
y += 34
im, n = beam_before(); img.alpha_composite(im, (M, y)); badge(M + 8, y + 8, f'{n} particles every tick', (255, 150, 120))
im, n = beam_after(); img.alpha_composite(im, (BX1, y)); badge(BX1 + 8, y + 8, f'1 quad + {n} particles', (150, 220, 150))
y += BH + 30

# sprites used
d.text((M, y), 'Sprites used on the right (drawn grids, 4x)', font=H2, fill=WHITE)
y += 36
x = M
def sheet(name, lst, label):
    global x
    d.text((x, y), label, font=SM, fill=GREY)
    x0 = x
    for f in lst:
        s = f.resize((f.width * 4, f.height * 4), Image.NEAREST)
        d.rectangle([x, y + 26, x + s.width - 1, y + 26 + 63], fill=(52, 52, 60))
        img.alpha_composite(s, (x, y + 26 + (64 - s.height)))
        x += s.width + 6
    x = max(x, x0 + int(d.textlength(label, font=SM))) + 28
sheet('burst', S['burst'], 'preview/fire_burst.grid')
sheet('ember', S['ember'], 'ember.grid')
sheet('smoke', S['smoke'], 'smoke_puff.grid')
y2 = y
y += 26 + 64 + 14
x = M
sheet('ring', S['ring'][:5], 'shockwave_ring.grid (ground decal)')
sheet('beam', [S['beam']] * 1, 'preview/beam.grid (tiled)')
sheet('spark', S['spark'], 'spark.grid')
y += 26 + 64 + 30

d.text((M, y), "Mockup drawn from the skill's own assets, not an in-game screenshot.", font=TX, fill=GREY)
d.text((M, y + 28), 'Left: the dust loop from examples/before-after.md, drawn as vanilla-like dust dots. Right: the same event with drawn sprites. World and figures are stand-ins.',
       font=SM, fill=(120, 120, 130))
img = img.crop((0, 0, W, y + 64))
img.convert('RGB').save(os.path.join(HERE, 'before_after.png'))
print('png', img.size)

# ---------------- animated gif: both versions side by side, tick by tick ----------------
gif = []
for t in range(0, 18):
    fr = Image.new('RGBA', (PW * 2 + 36, PH + 70), BG + (255,)); fd = ImageDraw.Draw(fr)
    fd.text((12, PH + 42), "Mockup drawn from the skill's own assets, not an in-game screenshot.", font=SM, fill=GREY)
    fd.text((12, 8), 'Before (typical AI)', font=SM, fill=C_BEFORE)
    fd.text((PW + 24, 8), 'After (with this skill)', font=SM, fill=C_AFTER)
    a, na = nova_before(t); b, nb = nova_after(t)
    fr.alpha_composite(a, (12, 34)); fr.alpha_composite(b, (PW + 24, 34))
    fd.text((PW - 120, 8), f'tick {t:2d}', font=SM, fill=GREY)
    gif.append(fr.convert('RGB').convert('P', palette=Image.ADAPTIVE, colors=128))
gif[0].save(os.path.join(HERE, 'before_after.gif'), save_all=True, append_images=gif[1:], duration=[90] * 17 + [700], loop=0)
print('gif', os.path.getsize(os.path.join(HERE, 'before_after.gif')))
