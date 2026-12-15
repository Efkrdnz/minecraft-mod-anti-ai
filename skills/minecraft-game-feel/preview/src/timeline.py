"""Before/after tick timelines for 5 abilities (from SKILL.md timing table)."""
import sys
from PIL import Image, ImageDraw, ImageFont
OUT = sys.argv[1]
F = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", 13)
FB = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 14)
FT = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 18)
T = 50; X0 = 250; PX = 16; ROW = 26
C = dict(wind=(240, 200, 70), act=(220, 70, 60), rec=(140, 140, 150), sus=(230, 130, 90),
         shake=(170, 90, 220), hit=(255, 255, 255), inactive=(90, 130, 200))
# segments: (start, len, kind) ; marks: (tick, kind)
AB = [
 ("Slash", dict(seg=[(0, 1, "act")], shake=(0, 20, 6), note="damage on key press, shake 6 deg x 20"),
           dict(seg=[(0, 3, "wind"), (3, 2, "act"), (5, 5, "rec")], hit=[(4, 2)], shake=(4, 2, 0.5), note="hit-stop 2 on crit, 0.5 deg roll")),
 ("Dash", dict(seg=[(0, 1, "act")], nodmg=1, note="setPos +8 blocks: through walls, fall damage"),
          dict(seg=[(0, 1, "wind"), (1, 4, "act"), (5, 5, "rec")], nodmg=1, note="velocity 1.0 b/t x4, slide-out, FOV +6%, no shake")),
 ("Ground slam", dict(seg=[(0, 1, "act")], shake=(0, 40, 6), note="instant AoE, mobs float up, 2 s shake"),
                 dict(seg=[(0, 6, "wind"), (6, 9, "air"), (15, 1, "act"), (16, 12, "rec")], hit=[(15, 3)], shake=(15, 5, 1.5), note="leap, land, hit-stop 3, 1.5 deg dip")),
 ("Beam", dict(seg=[(0, 40, "sus")], dmg_every=1, shake=(0, 40, 3), note="damage every tick, shakes the whole time"),
          dict(seg=[(0, 10, "wind"), (10, 30, "sus"), (40, 8, "rec")], dmg=[10, 20, 30, 40], hit=[(10, 1)], shake=(10, 1, 0.5), note="3 charge stages, pulse every 10 ticks")),
 ("Summon", dict(seg=[(0, 1, "act")], dmg=[1], note="minion appears and attacks at once"),
            dict(seg=[(0, 20, "wind"), (20, 2, "act"), (22, 15, "rec")], inactive=(20, 16), note="20-tick circle, minion idle 16 ticks"))]
H = 90 + len(AB) * (ROW * 2 + 44) + 70
im = Image.new("RGB", (X0 + T * PX + 400, H), (28, 28, 32)); d = ImageDraw.Draw(im)
d.text((16, 14), "Ability timing: AI default vs minecraft-game-feel   (1 cell = 1 tick = 50 ms)", fill=(235, 235, 235), font=FT)
y = 56
for t in range(0, T + 1, 5):
    d.text((X0 + t * PX - 4, y), str(t), fill=(170, 170, 170), font=F)
y += 22
def bar(y, spec):
    for t in range(T):
        d.rectangle([X0 + t * PX, y, X0 + t * PX + PX - 2, y + ROW - 6], fill=(45, 45, 52))
    for s, n, k in spec["seg"]:
        col = (120, 170, 230) if k == "air" else C[k]
        for t in range(s, min(T, s + n)):
            d.rectangle([X0 + t * PX, y, X0 + t * PX + PX - 2, y + ROW - 6], fill=col)
    if "inactive" in spec:
        s, n = spec["inactive"]
        for t in range(s, s + n): d.rectangle([X0 + t * PX + 3, y + ROW - 10, X0 + t * PX + PX - 5, y + ROW - 7], fill=C["inactive"])
    ticks = list(range(spec["seg"][0][0], spec["seg"][0][1])) if spec.get("dmg_every") else spec.get("dmg", [])
    if not ticks and not spec.get("dmg_every") and not spec.get("nodmg"):
        ticks = [s for s, n, k in spec["seg"] if k == "act"]
    for t in ticks:
        if t < T: d.polygon([(X0 + t * PX + 2, y - 5), (X0 + t * PX + PX - 4, y - 5), (X0 + t * PX + PX // 2 - 1, y + 1)], fill=(255, 80, 80))
    for s, n in spec.get("hit", []):
        for t in range(s, s + n): d.rectangle([X0 + t * PX + 4, y + 5, X0 + t * PX + PX - 6, y + 9], fill=C["hit"])
    if "shake" in spec:
        s, n, a = spec["shake"]; hgt = max(2, int(a * 2))
        for t in range(s, min(T, s + n)): d.rectangle([X0 + t * PX, y + ROW - 4, X0 + t * PX + PX - 2, y + ROW - 4 + hgt], fill=C["shake"])
    d.text((X0 + T * PX + 12, y + 2), spec["note"], fill=(200, 200, 200), font=F)
for name, ai, sk in AB:
    d.text((16, y + 14), name, fill=(240, 240, 240), font=FB)
    d.text((140, y + 2), "AI default", fill=(255, 130, 130), font=F); bar(y, ai)
    y += ROW + 18
    d.text((140, y + 2), "with skill", fill=(140, 230, 140), font=F); bar(y, sk)
    y += ROW + 26
lx = 16
for lab, col in [("wind-up", C["wind"]), ("action", C["act"]), ("in the air", (120, 170, 230)), ("sustain", C["sus"]),
                 ("recovery", C["rec"]), ("hit-stop", C["hit"]), ("camera shake (height = strength)", C["shake"]), ("summon idle", C["inactive"])]:
    d.rectangle([lx, y + 4, lx + 14, y + 16], fill=col); d.text((lx + 20, y + 2), lab, fill=(210, 210, 210), font=F)
    lx += 40 + int(d.textlength(lab, font=F))
d.polygon([(lx, y + 4), (lx + 12, y + 4), (lx + 6, y + 12)], fill=(255, 80, 80)); d.text((lx + 18, y + 2), "damage", fill=(210, 210, 210), font=F)
im.save(OUT); print(im.size)
