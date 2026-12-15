"""Draws preview/before_after.png for the minecraft-pixel-art skill.

Before: the same 16x16 gem made the way AI code usually makes textures
(noise + radial gradient + pure black outline + soft alpha, and an AI image
downscaled with bilinear). After: examples/crimson_gem.grid, a hand-placed grid
with a 5-color hue-shifted ramp. The texture_lint.py output shown in the image is
the real output, run on these files in a temp folder.

Needs Pillow. Run: python make_preview.py
"""
import math, os, random, subprocess, sys, tempfile, textwrap
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
SKILL = os.path.dirname(HERE)
sys.dont_write_bytecode = True   # keep __pycache__ out of the skill folders
sys.path.insert(0, os.path.join(SKILL, 'scripts'))
from pixelgrid import parse_grid, render  # noqa: E402

FONT = '/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf'
FONTB = '/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
MONO = '/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf'
def F(p, s):
    try: return ImageFont.truetype(p, s)
    except OSError: return ImageFont.load_default()
H1, H2, TX, SM, MO = F(FONTB, 34), F(FONTB, 22), F(FONT, 20), F(FONT, 17), F(MONO, 17)
BG, PANEL, LINE = (30, 30, 36), (42, 42, 50), (70, 70, 82)
C_BEFORE, C_AFTER, GREY, WHITE = (240, 140, 60), (110, 200, 240), (150, 150, 160), (230, 230, 235)

# ---------- textures ----------
pal, frames, gw, gh = parse_grid(os.path.join(SKILL, 'examples', 'crimson_gem.grid'))
after = render(frames[0], pal, gw, gh)
mask = [[ch != '.' for ch in row] for row in frames[0]]   # same silhouette for the "AI" version

def ai_noise():
    """How generated code usually does it: radial gradient + Random noise + black outline + soft alpha."""
    rnd = random.Random(3)
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); px = im.load()
    cx, cy = 7.5, 7.0
    for y in range(16):
        for x in range(16):
            if not mask[y][x]:
                continue
            edge = any(not (0 <= x + dx < 16 and 0 <= y + dy < 16) or not mask[y + dy][x + dx]
                       for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            if edge:
                px[x, y] = (0, 0, 0, 255); continue
            t = min(1.0, math.hypot(x - cx, y - cy) / 7.5)
            n = rnd.randint(-28, 28)
            r = int(255 - 150 * t) + n; g = int(70 - 55 * t) + n // 2; b = int(110 - 60 * t) + n // 2
            a = int(255 - 110 * t ** 1.5)
            px[x, y] = (max(0, min(255, r)), max(0, min(255, g)), max(0, min(255, b)), a)
    return im

def ai_downscaled():
    """An 'AI image' of a gem (smooth gradients, soft edges) shrunk to 16x16 with bilinear."""
    S = 512; big = Image.new('RGBA', (S, S), (0, 0, 0, 0))
    poly = [(150, 96), (362, 96), (470, 200), (256, 470), (42, 200)]
    m = Image.new('L', (S, S), 0); ImageDraw.Draw(m).polygon(poly, fill=255)
    px = big.load(); mp = m.load()
    for y in range(S):
        for x in range(S):
            if mp[x, y]:
                t = min(1.0, math.hypot(x - 200, y - 190) / 300)
                px[x, y] = (int(250 - 140 * t), int(80 - 60 * t), int(120 - 70 * t), 255)
    glow = Image.new('RGBA', (S, S), (0, 0, 0, 0)); gd = ImageDraw.Draw(glow)
    gd.ellipse([150, 130, 260, 210], fill=(255, 230, 240, 200))
    from PIL import ImageFilter
    glow = glow.filter(ImageFilter.GaussianBlur(30)); big.alpha_composite(Image.composite(glow, Image.new('RGBA', (S, S)), m))
    big = big.filter(ImageFilter.GaussianBlur(6))
    return big.resize((16, 16), Image.BILINEAR)

before_a, before_b = ai_noise(), ai_downscaled()

# ---------- real lint output ----------
def lint(files):
    tmp = tempfile.mkdtemp()
    d = os.path.join(tmp, 'textures', 'item'); os.makedirs(d)
    for name, im in files: im.save(os.path.join(d, name))
    out = subprocess.run([sys.executable, '-I', os.path.join(SKILL, 'scripts', 'texture_lint.py'), './textures', '--strict'],
                         cwd=tmp, capture_output=True, text=True)
    return '$ python texture_lint.py ./textures --strict\n' + out.stdout.strip() + f'\n$ echo $?\n{out.returncode}'
lint_before = lint([('gem_noise.png', before_a), ('gem_downscaled.png', before_b)])
lint_after = lint([('crimson_gem.png', after)])

def colors(im):
    return sorted({p[:3] for p in (im.get_flattened_data() if hasattr(im, 'get_flattened_data') else im.getdata()) if p[3] > 0}, key=lambda c: (sum(c), c))

# ---------- drawing helpers ----------
W, H = 1800, 1180
img = Image.new('RGBA', (W, H), BG + (255,)); d = ImageDraw.Draw(img)
COLW, X0, X1 = 855, 30, 30 + 855 + 30

def checker(x, y, w, h, cell):
    for j in range(0, h, cell):
        for i in range(0, w, cell):
            c = (64, 64, 72) if ((i // cell) + (j // cell)) % 2 else (52, 52, 60)
            d.rectangle([x + i, y + j, x + min(w, i + cell) - 1, y + min(h, j + cell) - 1], fill=c)

def show(im, x, y, label):
    """12x view on a per-texel checker (shows soft alpha), and the 1x texture in a vanilla-grey slot."""
    d.text((x, y), label, font=TX, fill=WHITE)
    y += 32
    checker(x, y, 192, 192, 12)
    img.alpha_composite(im.resize((192, 192), Image.NEAREST), (x, y))
    d.text((x, y + 198), '12x', font=SM, fill=GREY)
    sx, sy = x + 212, y + 70                      # 1x inside an 18x18 slot
    d.rectangle([sx, sy, sx + 17, sy + 17], fill=(139, 139, 139))
    d.line([sx, sy, sx + 17, sy], fill=(55, 55, 55)); d.line([sx, sy, sx, sy + 17], fill=(55, 55, 55))
    d.line([sx, sy + 17, sx + 17, sy + 17], fill=(255, 255, 255)); d.line([sx + 17, sy, sx + 17, sy + 17], fill=(255, 255, 255))
    img.alpha_composite(im, (sx + 1, sy + 1))
    d.text((sx - 2, sy + 24), '1x', font=SM, fill=GREY)
    return y + 230

def swatch_grid(cols, x, y, per_row, size):
    for i, c in enumerate(cols):
        cx, cy = x + (i % per_row) * size, y + (i // per_row) * size
        d.rectangle([cx, cy, cx + size - 2, cy + size - 2], fill=c)
    return y + math.ceil(len(cols) / per_row) * size

def term(text, x, y, w, h):
    d.rounded_rectangle([x, y, x + w, y + h], radius=8, fill=(18, 18, 22), outline=LINE)
    ty = y + 12
    cols = int((w - 28) // MO.getlength('M'))
    for raw in text.split('\n'):
        indent = len(raw) - len(raw.lstrip())
        for k, part in enumerate(textwrap.wrap(raw.strip(), cols - indent, subsequent_indent='  ') or ['']):
            col = (120, 220, 120) if raw.startswith('$') else (255, 170, 90) if raw.strip().startswith('-') else (210, 210, 215)
            d.text((x + 14, ty), (' ' * indent if k == 0 else '') + part, font=MO, fill=col)
            ty += 22

# ---------- layout ----------
d.text((X0, 22), 'Before (typical AI)', font=H1, fill=C_BEFORE)
d.text((X1, 22), 'After (with this skill)', font=H1, fill=C_AFTER)
d.text((X0, 66), 'Texture made with code: noise, gradients, black outline, a shrunk AI image', font=SM, fill=GREY)
d.text((X1, 66), 'examples/crimson_gem.grid: pixels placed by hand, one 5-color ramp', font=SM, fill=GREY)
for x in (X0, X1):
    d.rounded_rectangle([x, 100, x + COLW, 1100], radius=10, fill=PANEL)

y = 116
ya = show(before_a, X0 + 20, y, 'Noise + gradient + black outline')
yb = show(before_b, X0 + 440, y, 'AI image, bilinear downscale')
ca, cb = colors(before_a), colors(before_b)
d.text((X0 + 20, ya), f'{len(ca)} colors', font=H2, fill=C_BEFORE)
d.text((X0 + 440, ya), f'{len(cb)} colors', font=H2, fill=C_BEFORE)
ys = max(swatch_grid(ca, X0 + 20, ya + 34, 24, 16), swatch_grid(cb, X0 + 440, ya + 34, 24, 16))

yr = show(after, X1 + 20, y, 'Crimson gem, hand-placed grid')
# 6x copy at the side so the clusters read on a phone
d.text((X1 + 440, y), 'Ramp, dark to light', font=TX, fill=WHITE)
names = {'d': 'outline, leans purple', 'm': 'shadow side', 'r': 'base crimson', 'l': 'lit facets', 'w': 'highlight, 3 px'}
yy = y + 34
for k in 'dmrlw':
    c = pal[k][:3]
    d.rectangle([X1 + 440, yy, X1 + 480, yy + 34], fill=c)
    d.text((X1 + 492, yy + 6), '#%02x%02x%02x  %s' % (c + (names[k],)), font=MO, fill=(210, 210, 215))
    yy += 42
d.text((X1 + 440, yy + 4), 'Darks lean purple, lights lean warm.', font=SM, fill=GREY)
d.text((X1 + 440, yy + 28), 'Outline is the darkest crimson, not black,', font=SM, fill=GREY)
d.text((X1 + 440, yy + 52), 'and opens up at the top-left where light hits.', font=SM, fill=GREY)
d.text((X1 + 20, yr), f'{len(colors(after))} colors', font=H2, fill=C_AFTER)
swatch_grid(colors(after), X1 + 20, yr + 34, 24, 16)

ty = max(ys, yr + 60) + 30
d.text((X0 + 20, ty), 'texture_lint.py output (real run)', font=H2, fill=WHITE)
d.text((X1 + 20, ty), 'texture_lint.py output (real run)', font=H2, fill=WHITE)
term(lint_before, X0 + 20, ty + 36, COLW - 40, 1100 - ty - 56)
term(lint_after, X1 + 20, ty + 36, COLW - 40, 1100 - ty - 56)

d.text((X0, 1120), "Mockup drawn from the skill's own assets, not an in-game screenshot.", font=TX, fill=GREY)
d.text((X0, 1146), 'Left textures are generated by this script on purpose to show the tells; lint text is the real output of scripts/texture_lint.py.', font=SM, fill=(120, 120, 130))
out = os.path.join(HERE, 'before_after.png')
img.convert('RGB').save(out)
print(out)
print(lint_before); print(lint_after)
