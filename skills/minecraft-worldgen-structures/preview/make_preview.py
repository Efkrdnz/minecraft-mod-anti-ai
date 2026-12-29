# Renders preview/before_after.png from the skill examples (mockup, not a game screenshot).
# Usage: python preview/make_preview.py <skill folder> <out.png>   (needs Pillow)
import sys, random, math, importlib.util
from PIL import Image, ImageDraw, ImageFont
SK = sys.argv[1]; OUT = sys.argv[2]
spec = importlib.util.spec_from_file_location("lint", SK + "/scripts/worldgen_lint.py")
lint = importlib.util.module_from_spec(spec); spec.loader.exec_module(lint)

F = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"; FB = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
f_t = ImageFont.truetype(FB, 26); f_h = ImageFont.truetype(FB, 19); f_s = ImageFont.truetype(F, 14); f_c = ImageFont.truetype(FB, 12)

COL = {
 "grass": "#6aa13f", "dirt": "#866043", "stone": "#7d7d7d", "coarse_dirt": "#6f5034",
 "minecraft:stone_bricks": "#7b7b7b", "minecraft:cracked_stone_bricks": "#737070",
 "minecraft:mossy_stone_bricks": "#677858", "minecraft:cobblestone": "#6d6d6d",
 "minecraft:mossy_cobblestone": "#62704f", "minecraft:stone": "#7d7d7d", "minecraft:andesite": "#8a8a8b",
 "minecraft:spruce_log": "#3d2b18", "minecraft:spruce_planks": "#725431", "minecraft:spruce_trapdoor": "#634a2b",
 "minecraft:spruce_slab": "#725431", "minecraft:barrel": "#8b6a3e", "minecraft:gravel": "#857e7b",
 "minecraft:stone_brick_stairs": "#7b7b7b", "minecraft:stone_brick_slab": "#7b7b7b",
 "minecraft:cobblestone_wall": "#6d6d6d", "minecraft:chest": "#a2722e", "minecraft:jigsaw": "#7b7b7b",
 "campfire": "#4a3a28", "fire": "#e0902a", "log_pile": "#5a4024", "path": "#8f7b4c",
}
def shade(hexc, k):
    c = tuple(int(hexc[i:i+2], 16) for i in (1, 3, 5))
    return tuple(max(0, min(255, int(v * k))) for v in c)

def render_iso(blocks, size, s=13, oy_extra=0):
    W, H = size
    img = Image.new("RGB", (W, H), "#a9c7e8")
    d = ImageDraw.Draw(img)
    # sky gradient-free: two flat bands like vanilla sky/fog
    d.rectangle([0, H * 0.55, W, H], fill="#c3d8ee")
    xs = [p[0] for p in blocks]; zs = [p[2] for p in blocks]
    ox = W // 2 - ((max(xs) - max(zs)) * s) // 2 + ((max(zs)) * s) // 2 - (max(xs) * s) // 2 + (max(xs) - 0) * 0
    ox = W // 2 + (max(zs) - max(xs)) * s // 2
    oy = H - 30 - (max(xs) + max(zs)) * s // 2 + oy_extra
    def P(x, y, z): return (ox + (x - z) * s, oy + (x + z) * s * 0.5 - y * s)
    order = sorted(blocks.items(), key=lambda kv: (kv[0][0] + kv[0][2], kv[0][1], kv[0][0]))
    for (x, y, z), name in order:
        top = name[1] if isinstance(name, tuple) else name
        side = name[0] if isinstance(name, tuple) else name
        n = ((x * 73856093) ^ (y * 19349663) ^ (z * 83492791)) % 7
        j = 0.94 + n * 0.02
        if (x, y + 1, z) not in blocks:
            d.polygon([P(x, y + 1, z), P(x + 1, y + 1, z), P(x + 1, y + 1, z + 1), P(x, y + 1, z + 1)], fill=shade(COL[top], 1.05 * j))
        if (x + 1, y, z) not in blocks:
            d.polygon([P(x + 1, y, z), P(x + 1, y, z + 1), P(x + 1, y + 1, z + 1), P(x + 1, y + 1, z)], fill=shade(COL[side], 0.78 * j))
        if (x, y, z + 1) not in blocks:
            d.polygon([P(x, y, z + 1), P(x + 1, y, z + 1), P(x + 1, y + 1, z + 1), P(x, y + 1, z + 1)], fill=shade(COL[side], 0.62 * j))
    return img

TX, TZ = 24, 20
def terrain_h(x, z):
    return int(round(16 - x * 0.75 + 0.9 * math.sin(z * 0.5) + 0.6 * math.cos(x * 0.7)))
def terrain(hmap):
    b = {}
    for (x, z), h in hmap.items():
        for y in range(0, h + 1):
            if y == h: b[(x, y, z)] = ("dirt", "grass") if h > 0 else ("dirt", "grass")
            elif y >= h - 3: b[(x, y, z)] = "dirt"
            else: b[(x, y, z)] = "stone"
    return b
base_h = {(x, z): terrain_h(x, z) for x in range(TX) for z in range(TZ)}

# BEFORE: 9x9x9 single-block box, terrain_adaptation none, start at surface height at center
nbt = lint.load_nbt(SK + "/examples/ai-bad/data/mymod/structure/ancient_temple.nbt")
names = [p["Name"] for p in nbt["palette"]]
blocks = terrain(base_h)
X0, Z0 = 7, 6
cy = base_h[(X0 + 4, Z0 + 4)] + 1
for b in nbt["blocks"]:
    x, y, z = b["pos"]; n = names[b["state"]]
    p = (X0 + x, cy + y, Z0 + z)
    if n == "minecraft:air": blocks.pop(p, None)
    else: blocks[p] = n
before_struct = render_iso(blocks, (600, 430)); before_blocks = blocks; before_z = Z0 + 4

# AFTER: mixed tower piece, beard_thin, start height -1, camp pieces, ground transition
nbt = lint.load_nbt(SK + "/examples/lint-fixtures/data/mymod/structure/ruined_watchtower/base_a.nbt")
names = [p["Name"] for p in nbt["palette"]]
sx, sy, sz = nbt["size"]
X0, Z0 = 8, 7
y0 = base_h[(X0 + sx // 2, Z0 + sz // 2)]  # -1 sink: foundation layer at surface-1
y0 = y0 - 1 + 1
hm = dict(base_h)
for (x, z), h in base_h.items():
    dx = max(X0 - x, 0, x - (X0 + sx - 1)); dz = max(Z0 - z, 0, z - (Z0 + sz - 1))
    dist = max(dx, dz)
    if dist == 0: hm[(x, z)] = y0 - 1
    elif dist <= 3:
        t = dist / 4.0
        hm[(x, z)] = int(round((y0 - 1) * (1 - t) + h * t))
blocks = terrain(hm)
rnd = random.Random(3)
for (x, z), h in hm.items():  # worn ground near the foot
    dx = max(X0 - x, 0, x - (X0 + sx - 1)); dz = max(Z0 - z, 0, z - (Z0 + sz - 1))
    if 1 <= max(dx, dz) <= 2 and rnd.random() < 0.45:
        blocks[(x, h, z)] = rnd.choice(["coarse_dirt", "minecraft:gravel", "path"])
for b in nbt["blocks"]:
    x, y, z = b["pos"]; n = names[b["state"]]
    p = (X0 + x, y0 - 1 + y, Z0 + z)
    if n == "minecraft:air": blocks.pop(p, None)
    else: blocks[p] = n
# camp piece in front (terrain_matching): fire pit + woodpile
cxp, czp = X0 + sx + 2, Z0 + 2
for dx, dz in ((0, 0), (1, 0), (0, 1), (1, 1)):
    h = hm[(cxp + dx, czp + dz)]
    blocks[(cxp + dx, h, czp + dz)] = "minecraft:cobblestone" if (dx + dz) % 2 else "minecraft:gravel"
h = hm[(cxp, czp)]; blocks[(cxp, h + 1, czp)] = ("campfire", "fire")
wx, wz = X0 + 2, Z0 + sz + 1
for i in range(3):
    h = hm[(wx + i, wz)]; blocks[(wx + i, h + 1, wz)] = "log_pile"
blocks[(wx, hm[(wx, wz)] + 2, wz)] = "log_pile"
after_struct = render_iso(blocks, (600, 430)); after_blocks = blocks; after_z = Z0 + 3

def profile(blocks, zc, s=14):
    xs = range(0, TX); ys = range(0, 26)
    img = Image.new("RGB", (TX * s, 26 * s), "#a9c7e8"); d = ImageDraw.Draw(img)
    for x in xs:
        for y in ys:
            n = blocks.get((x, y, zc))
            if n is None: continue
            c = n[1] if isinstance(n, tuple) and (x, y + 1, zc) not in blocks else (n[0] if isinstance(n, tuple) else n)
            X, Y = x * s, (25 - y) * s
            d.rectangle([X, Y, X + s - 1, Y + s - 1], fill=shade(COL[c], 1.0), outline=shade(COL[c], 0.8))
    return img
# ORE SLICE
def ore_slice(ai):
    WX, YMIN, YMAX, s = 96, -40, 96, 4
    rnd = random.Random(11)
    world = {}
    for x in range(WX):
        for y in range(YMIN, YMAX):
            world[(x, y)] = "deep" if y < 0 or (y < 8 and rnd.random() < (8 - y) / 8) else "stone"
    surf = {x: 70 + int(6 * math.sin(x * 0.09)) for x in range(WX)}
    for x in range(WX):
        for y in range(surf[x], YMAX): world.pop((x, y), None)
        for y in range(surf[x] - 4, surf[x]):
            if y >= YMIN: world[(x, y)] = "dirt"
    cr = random.Random(5)  # caves: same in both
    for start in ((10, 30), (55, -20), (80, 40)):
        x, y = start; a = cr.random() * 6.28
        for _ in range(70):
            r = 2 + cr.random() * 1.5
            for dx in range(-3, 4):
                for dy in range(-3, 4):
                    if dx * dx + dy * dy <= r * r and (int(x + dx), int(y + dy)) in world:
                        world.pop((int(x + dx), int(y + dy)))
            a += (cr.random() - 0.5) * 0.8; x += math.cos(a) * 1.3; y += math.sin(a) * 0.9
    ore = {}
    r = random.Random(21 if ai else 22)
    for chunk in range(WX // 16):
        if ai:
            n, size = 35, 14
            for _ in range(n):
                cx, cy, cz = chunk * 16, r.uniform(-64, 320), 0
                vein(r, ore, world, cx, cy, cz, size, deepslate=False)
        else:
            for _ in range(12):
                cy = r.triangular(-24, 72, 24)
                cx, cz = chunk * 16 + r.uniform(0, 16), r.uniform(0, 16)
                vein(r, ore, world, cx, cy, cz, 7, deepslate=True)
    img = Image.new("RGB", (WX * s, (YMAX - YMIN) * s), "#a9c7e8")
    d = ImageDraw.Draw(img)
    for (x, y), t in world.items():
        c = {"stone": "#7d7d7d", "deep": "#4d4d52", "dirt": "#866043"}[t]
        if t == "dirt" and (x, y + 1) not in world: c = "#6aa13f"
        n = ((x * 7349) ^ (y * 1931)) % 5
        c = shade(c, 0.95 + n * 0.025)
        X, Y = x * s, (YMAX - 1 - y) * s
        d.rectangle([X, Y, X + s - 1, Y + s - 1], fill=c)
    for (x, y), t in ore.items():
        if (x, y) not in world: continue
        X, Y = x * s, (YMAX - 1 - y) * s
        if ai:
            d.rectangle([X - 1, Y - 1, X + s, Y + s], fill="#e07cff")
            d.rectangle([X, Y, X + s - 1, Y + s - 1], fill="#c63bff")
        else:
            base = "#4d4d52" if world[(x, y)] == "deep" else "#7d7d7d"
            d.rectangle([X, Y, X + s - 1, Y + s - 1], fill=base)
            d.point([(X, Y), (X + 1, Y), (X + 2, Y + 1), (X + 1, Y + 2)], fill="#dfe6cf" if t == "s" else "#b9c3a8")
            d.point((X + 2, Y + 2), fill="#3f4636")
    for cx in range(16, WX, 16):  # chunk borders
        for yy in range(0, img.height, 6): d.line([(cx * s, yy), (cx * s, yy + 2)], fill="#3a6ea8")
    for yl in (0, 64):
        Y = (YMAX - 1 - yl) * s
        for xx in range(0, WX * s, 6): d.line([(xx, Y), (xx + 2, Y)], fill="#ffe680")
        d.text((4, Y - 15), "y=%d" % yl, font=f_c, fill="#ffe680")
    return img

def vein(r, ore, world, cx, cy, cz, size, deepslate):
    n = max(2, int(size * r.uniform(0.5, 1.0)))
    x, y, z = cx, cy, cz
    for _ in range(n):
        xi, yi, zi = int(x), int(y), int(z)
        if 0 <= zi <= 3:
            t = world.get((xi, yi))
            if t == "stone": ore[(xi, yi)] = "s"
            elif t == "deep" and deepslate: ore[(xi, yi)] = "d"
        ax = r.randrange(3); st = r.choice((-1, 1))
        if ax == 0: x += st
        elif ax == 1: y += st
        else: z += st
        if abs(x - cx) > size / 5: x = cx
        if abs(y - cy) > size / 4: y = cy

before_ore = ore_slice(True); after_ore = ore_slice(False)

# CHEST
def icon(kind):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    if kind == "diamond":
        d.polygon([(8, 2), (14, 8), (8, 14), (2, 8)], fill="#4ee6d4", outline="#1d8f86"); d.point([(7, 4), (6, 5)], fill="#d9fffa")
    elif kind == "netherite":
        d.polygon([(2, 10), (5, 6), (14, 6), (11, 10)], fill="#4a3c3c", outline="#241c1c"); d.line([(5, 7), (12, 7)], fill="#6d5d5c")
    elif kind == "gapple":
        d.ellipse([3, 4, 13, 14], fill="#e8b829", outline="#8a5a10"); d.line([(8, 1), (8, 4)], fill="#5a3a18"); d.point([(5, 6), (6, 6)], fill="#fff2a8")
    elif kind == "elytra":
        d.polygon([(2, 3), (7, 3), (7, 14), (4, 11)], fill="#8f8fb0", outline="#4d4d6a"); d.polygon([(9, 3), (14, 3), (12, 11), (9, 14)], fill="#8f8fb0", outline="#4d4d6a")
    elif kind == "dsword":
        d.line([(3, 13), (12, 4)], fill="#4ee6d4", width=2); d.line([(3, 9), (7, 13)], fill="#4a3a20", width=1); d.point([(10, 6), (6, 10)], fill="#c070ff")
    elif kind == "arrow":
        d.line([(3, 13), (12, 4)], fill="#7a5a33"); d.polygon([(11, 3), (14, 2), (13, 5)], fill="#bdbdbd"); d.line([(2, 12), (4, 14)], fill="#e8e8e8")
    elif kind == "torch":
        d.rectangle([7, 6, 8, 14], fill="#7a5a33"); d.rectangle([7, 3, 8, 5], fill="#ffd34d"); d.point((7, 2), fill="#fff3b0")
    elif kind == "bread":
        d.ellipse([2, 6, 14, 12], fill="#c08a3e", outline="#7a5020"); d.line([(5, 8), (6, 7)], fill="#e0b070"); d.line([(9, 8), (10, 7)], fill="#e0b070")
    elif kind == "nugget":
        for p in ((5, 6), (9, 8), (6, 10)): d.rectangle([p[0], p[1], p[0] + 2, p[1] + 1], fill="#d8d8d8", outline="#8a8a8a")
    elif kind == "bow":
        d.arc([2, 2, 16, 16], 180, 270, fill="#7a5a33", width=2); d.line([(3, 9), (9, 3)], fill="#e8e8e8")
    elif kind == "map":
        d.rectangle([3, 3, 13, 13], fill="#d9c79a", outline="#7a6a44"); d.line([(5, 9), (8, 6), (11, 8)], fill="#7a8a4a")
    return im.resize((32, 32), Image.NEAREST)

def chest(items, title):
    cols, rows, sl = 9, 3, 36
    W, H = 8 + cols * sl + 8, 26 + rows * sl + 10
    img = Image.new("RGB", (W, H), "#c6c6c6"); d = ImageDraw.Draw(img)
    d.line([(0, 0), (W - 1, 0)], fill="#ffffff", width=2); d.line([(0, 0), (0, H - 1)], fill="#ffffff", width=2)
    d.line([(0, H - 1), (W - 1, H - 1)], fill="#555555", width=2); d.line([(W - 1, 0), (W - 1, H - 1)], fill="#555555", width=2)
    d.text((10, 6), title, font=f_c, fill="#404040")
    for i in range(cols * rows):
        x, y = 8 + (i % cols) * sl, 24 + (i // cols) * sl
        d.rectangle([x, y, x + sl - 1, y + sl - 1], fill="#8b8b8b")
        d.line([(x, y), (x + sl - 1, y)], fill="#373737", width=2); d.line([(x, y), (x, y + sl - 1)], fill="#373737", width=2)
        d.line([(x, y + sl - 1), (x + sl - 1, y + sl - 1)], fill="#ffffff", width=2); d.line([(x + sl - 1, y), (x + sl - 1, y + sl - 1)], fill="#ffffff", width=2)
        if i in items:
            kind, cnt, dmg = items[i]
            img.paste(icon(kind), (x + 2, y + 2), icon(kind))
            if dmg:
                d.rectangle([x + 5, y + 29, x + 30, y + 31], fill="#000000"); d.rectangle([x + 5, y + 29, x + 5 + int(25 * dmg), y + 30], fill="#e0c020")
            if cnt > 1:
                t = str(cnt); tw = d.textlength(t, font=f_c)
                d.text((x + sl - 3 - tw + 1, y + sl - 16 + 1), t, font=f_c, fill="#3f3f3f")
                d.text((x + sl - 3 - tw, y + sl - 16), t, font=f_c, fill="#ffffff")
    return img

r = random.Random(4)
bad_items = {}
slots = r.sample(range(27), 15)
kinds = ["diamond"] * 6 + ["netherite"] * 3 + ["gapple"] * 3 + ["elytra", "dsword", "dsword"]
for sidx, k in zip(slots, kinds):
    bad_items[sidx] = (k, {"diamond": r.choice((32, 48, 64)), "netherite": r.randint(2, 6), "gapple": r.randint(2, 5)}.get(k, 1), None)
good_items = {3: ("arrow", 6, None), 10: ("torch", 3, None), 14: ("bread", 1, None), 20: ("nugget", 4, None), 24: ("bow", 1, 0.45)}
before_chest = chest(bad_items, "Ancient Temple")
after_chest = chest(good_items, "Ruined Watchtower")

# COMPOSE
PW = 620; M = 24
W = M + PW + M + PW + M
prof_b = profile(before_blocks, before_z); prof_a = profile(after_blocks, after_z)
rows = [("Structure", before_struct, after_struct,
         "9x9x9 box of one block, symmetric, terrain_adaptation: none.\nOn a slope one side floats, the other is buried in the hill.",
         "Mixed palette, broken corner, foundation; sits down with beard_thin.\nFire pit and wood pile in front (terrain_matching)."),
        ("Side section of the structure (same slope)", prof_b, prof_a,
         "Lower corner in the air, back wall cuts straight into the hill.\nThe inside is no room, just a cube carved by saved air blocks.",
         "Stone foundation goes into the soil, beard_thin fills below and\nsoftens behind; structure_void around it leaves the terrain alone."),
        ("Ore section (6 chunks, y -40..96, blue lines are chunk borders)", before_ore, after_ore,
         "count 35, size 14, uniform -64..320, no in_square:\npurple veins lined up on chunk borders, none in deepslate, glowing.",
         "Tin: count 12, size 7, trapezoid -24..72, in_square,\nstone + deepslate; specks in the stone, no glow."),
        ("Chest", before_chest, after_chest,
         "15 slots: stacks of diamonds, netherite, enchanted golden\napples, elytra. Two minutes from spawn.",
         "2-4 supplies + sometimes one good item: arrows, torches,\nbread, iron nuggets, a worn bow.")]
H = 96
for _, a, b, ca, cb in rows: H += 34 + max(a.height, b.height) + 54
H += 70
img = Image.new("RGB", (W, H), "#1f2124"); d = ImageDraw.Draw(img)
d.text((M, 18), "minecraft-worldgen-structures: before / after", font=f_t, fill="#f0f0f0")
d.text((M, 56), "BEFORE: no skill (typical AI output)", font=f_h, fill="#ff8a7a")
d.text((M * 2 + PW, 56), "AFTER: with the skill", font=f_h, fill="#8fd18a")
y = 96
for label, a, b, ca, cb in rows:
    d.text((M, y), label, font=f_h, fill="#e0e0e0"); y += 30
    hh = max(a.height, b.height)
    for i, (im, cap) in enumerate(((a, ca), (b, cb))):
        x = M + i * (PW + M)
        d.rectangle([x, y, x + PW - 1, y + hh - 1], fill="#2b2e33")
        img.paste(im, (x + (PW - im.width) // 2, y + (hh - im.height) // 2))
        d.multiline_text((x, y + hh + 8), cap, font=f_s, fill="#c8c8c8", spacing=4)
    y += hh + 58
d.multiline_text((M, y), "Lint (worldgen_lint.py, target 1.21.1): before 4 errors, 27 warnings; after 0 errors, 0 warnings.\n"
                 "Mockup, not an in-game screenshot: Minecraft can't be downloaded here. Blocks are flat colours close to vanilla,\n"
                 "structures come from the skill's example NBT files, ores are simulated from the placed feature settings.",
                 font=f_s, fill="#9a9a9a", spacing=4)
img.save(OUT)
print(img.size)
