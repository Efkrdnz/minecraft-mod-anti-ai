"""scene.py - look at GUI art where it will be seen: over a world, beside the hotbar.

    from scene import *
    s = Scene('day', scale=3)          # day, dusk, night, cave or snow; window 1280x720
    s.hud()                            # stand-in hotbar, hearts, food, XP, crosshair
    s.gui.paste(art, x, y)             # s.w x s.h GUI pixels, whole numbers only
    s.save('look.png')                 # or look(draw, 'look.png', box): two worlds and a close view at once

The worlds and the HUD are stand-ins drawn for this skill, not game files. Positions
and sizes are the game's.
"""
import os, sys
import numpy as np
from PIL import Image, ImageFilter
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from paint import *
from lettering import plain, width
HERE = os.path.dirname(os.path.abspath(__file__))
ICON = {
 'heart': ["..kk.kk..", ".krrkrrk.", "krwrrrrrk", "krrrrrrrk", "krrrrrrdk", ".krrrrdk.", "..krrdk..", "...kdk...", "....k...."],
 'food':  [".....kkk.", "....kooyk", "...kooook", "...kooodk", "...kdodk.", "..kwkkk..", ".kwwk....", "kwkk.....", ".k......."],
}
KEY = {'k': '#1a0d10', 'r': '#e0202c', 'w': '#ffd9d0', 'd': '#8f1420', 'o': '#a8642c', 'y': '#d69a54'}
class Scene:
    def __init__(self, world='day', scale=3, size=(1280, 720)):
        im = Image.open(os.path.join(HERE, '..', 'preview', f'world_{world}.png')).convert('RGB'); W, H = size
        k = max(W / im.width, H / im.height); im = im.resize((round(im.width * k), round(im.height * k)), 0)
        x, y = (im.width - W) // 2, (im.height - H) // 2; self.world = im.crop((x, y, x + W, y + H)); self.scale = scale
        self.w, self.h = -(-W // scale), -(-H // scale); self.gui = Canvas(self.w, self.h); self.size = size
    def dim(self, container=False):
        """What the game puts behind an open screen. Container screens: only a dark veil.
        Other screens: 1.21.1 blurs the world, 1.20.1 uses the veil (container=True).
        Call hud() first, then dim(), then put the screen on top."""
        im = self.world if container else self.world.filter(ImageFilter.GaussianBlur(5)); k, add = (.26, 12) if container else (.42, 0)
        self.world = Image.fromarray((np.asarray(im) * k + add).astype(np.uint8)); self.gui.px[..., :3] = (self.gui.px[..., :3] * k).astype(np.uint8)
    def place(self, art, where='bottom left', dx=0, dy=0):
        """Anchor art the way the code will: any of top, bottom, left, right; else centred."""
        x = dx if 'left' in where else self.w - art.w - dx if 'right' in where else (self.w - art.w) // 2 + dx
        y = dy if 'top' in where else self.h - art.h - dy if 'bottom' in where else (self.h - art.h) // 2 + dy
        self.gui.paste(art, x, y); return x, y
    def items(self, slots, x, y, seed=1, share=.45):
        """Stand-in items with counts in slots [(sx, sy), ...] of art that lies at x, y."""
        from items import item, count, KINDS
        r = np.random.default_rng(seed)
        for sx, sy in slots:
            if r.random() < share: n = int(r.integers(1, 65)); self.gui.paste(item(KINDS[r.integers(len(KINDS))]), x + sx, y + sy); n > 1 and count(self.gui, x + sx, y + sy, n)
    def hud(self, hearts=10, food=10, xp=.45, sel=0, cross=True, offhand=True):
        g, w, h = self.gui, self.w, self.h; x = w // 2 - 91; y = h - 22
        if offhand: o = g.rect(x - 29, y, 22, 22); g.flat(o, '#1b1b1e', 190); g.outline(o, '#000000', inside=True); g.flat(g.rect(x - 26, y + 3, 16, 16), '#56565c', 150)
        g.flat(g.rect(x, y, 182, 22), '#1b1b1e', 190); g.outline(g.rect(x, y, 182, 22), '#000000', inside=True)
        for i in range(9): r = g.rect(x + 3 + i * 20, y + 3, 16, 16); g.flat(r, '#56565c', 150); g.flat(g.rect(x + 2 + i * 20, y + 2, 18, 1), '#8b8b90', 200)
        g.outline(g.rect(x - 1 + sel * 20, y - 1, 24, 24), '#f2f2f2', inside=True)
        for i in range(10):
            if i < hearts: g.letters(ICON['heart'], KEY, x + i * 8, h - 39)
            if i < food: g.letters(ICON['food'], KEY, x + 182 - 9 - i * 8, h - 39)
        g.flat(g.rect(x, h - 29, 182, 5), '#11210b'); g.flat(g.rect(x + 1, h - 28, int(180 * xp), 3), '#7cd63c'); g.flat(g.rect(x + 1, h - 28, int(180 * xp), 1), '#b6f27a')
        if cross:
            for m in (g.rect(w // 2 - 4, h // 2, 9, 1), g.rect(w // 2, h // 2 - 4, 1, 9)): g.flat(m, '#e6e6e6')
    def image(self):
        u = self.gui.image(self.scale).crop((0, 0, *self.size)); return Image.alpha_composite(self.world.convert('RGBA'), u).convert('RGB')
    def save(self, path): self.image().save(path)

def look(draw, path, box, world=('snow', 'cave'), zoom=6, screen=False, strip=()):
    """One picture to judge by, in place of four: the thing in two worlds as the player sees it, and
    beside them the part box = (x, y, w, h) in GUI pixels at zoom times the size. draw(scene) paints.
    strip: canvases of other states (empty, half, hover), put in a row underneath."""
    ims = []
    for w in world[:1] if screen else world: s = Scene(w); draw(s); ims.append(s.image())
    x, y, w, h = box; gui = s.gui.crop(max(0, x), max(0, y), min(w, s.w - max(0, x)), min(h, s.h - max(0, y))); k = max(1, min(zoom, 760 // gui.h, 1000 // gui.w))
    g = Image.new('RGB', (gui.w * k, gui.h * k), '#5f7f52'); g.paste('#241f2c', (g.width // 2, 0, g.width, g.height)); big = gui.image(k); g.paste(big, (0, 0), big)
    ims = [i.resize((640, 360), Image.BOX if i.width > 640 else 0) for i in ims]; o = Image.new('RGB', (650 + g.width, max(g.height, 370 * len(ims) - 10)), '#17171b')
    for n, i in enumerate(ims): o.paste(i, (0, n * 370))
    o.paste(g, (650, 0))
    if strip:
        k = max(1, min(4, 1200 // sum(c.w + 6 for c in strip))); r = Image.new('RGB', (max(o.width, sum((c.w + 6) * k for c in strip)), o.height + (max(c.h for c in strip) + 6) * k), '#5f7f8a'); r.paste(o, (0, 0)); x = 3 * k
        for c in strip: im = c.image(k); r.paste(im, (x, r.height - im.height - 3 * k), im); x += (c.w + 6) * k
        o = r
    o.save(path)

WINDOWS = {'320x240': ((960, 720), 3), '427x240': ((1280, 720), 3), '480x270': ((1920, 1080), 4), '640x270': ((2560, 1080), 4), '640x360': ((1920, 1080), 3)}
def windows(draw, path, world='day'):
    """The same thing in five window shapes that players have. draw(scene) does all
    the painting: hud(), dim() if it is a screen, then the art."""
    T = []
    for n, (size, k) in WINDOWS.items():
        s = Scene(world, k, size); draw(s); im = s.image(); T.append((im.resize((im.width * 3 // k // 2, im.height * 3 // k // 2), Image.BOX), f'{n} GUI pixels'))
    sheet(T, path, 3)

def sheet(tiles, path, cols=3, title='', crop=None, gap=14, size=20):
    """Pictures side by side with a line of text under each: [(image, label), ...]"""
    from PIL import ImageDraw, ImageFont
    f, F = ImageFont.load_default(size), ImageFont.load_default(int(size * 1.6)); ims = [(i.crop(crop) if crop else i, t) for i, t in tiles]
    w, h = max(i.width for i, _ in ims), max(i.height for i, _ in ims); rows = -(-len(ims) // cols); top = int(size * 2.6) if title else gap
    o = Image.new('RGB', (cols * (w + gap) + gap, top + rows * (h + size * 2 + gap)), '#17171b'); d = ImageDraw.Draw(o)
    if title: d.text((gap, size * .5), title, '#ffffff', font=F)
    for k, (i, t) in enumerate(ims):
        x, y = gap + k % cols * (w + gap), top + k // cols * (h + size * 2 + gap); o.paste(i, (x, y)); d.text((x + 2, y + h + 6), t, '#d8d4cc', font=f)
    o.save(path)
