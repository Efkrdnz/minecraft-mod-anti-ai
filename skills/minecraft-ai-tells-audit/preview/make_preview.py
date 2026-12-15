"""Draws preview/before_after.png for the minecraft-ai-tells-audit skill.

Writes a tiny fake mod twice into a temp folder: once the way AI code usually
does it (fill() HUD, sine pulsing, 360-degree dust ring, chat spam, hype lang,
noisy textures) and once fixed with the skill set. Then it runs the real
scripts/find_tells.sh and minecraft-pixel-art/scripts/texture_lint.py on both
and renders their actual output.

Needs bash, grep (or ripgrep) and Pillow. Run: python make_preview.py
"""
import math, os, random, re, subprocess, sys, tempfile
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
SKILL = os.path.dirname(HERE)
SKILLS = os.path.dirname(SKILL)
FIND = os.path.join(SKILL, 'scripts', 'find_tells.sh')
LINT = os.path.join(SKILLS, 'minecraft-pixel-art', 'scripts', 'texture_lint.py')
sys.dont_write_bytecode = True   # keep __pycache__ out of the skill folders
sys.path.insert(0, os.path.join(SKILLS, 'minecraft-pixel-art', 'scripts'))
from pixelgrid import parse_grid, render  # noqa: E402

# ---------------- the fake mod, before ----------------
BEFORE = {
'src/main/java/vm/ManaHud.java': '''package vm;

public class ManaHud {
    public static void render(GuiGraphics g, float partialTick) {
        int x = 10, y = 10;
        float pulse = 0.5f + 0.5f * Mth.sin((tickCount + partialTick) * 0.2f);
        g.fill(x, y, x + 102, y + 12, 0xAA000000);
        g.fillGradient(x + 1, y + 1, x + 1 + (int) (100 * mana / max), y + 11, 0xFF00FFFF, 0xFF0088FF);
        g.renderOutline(x, y, 102, 12, 0xFF00FFFF);
        g.drawString(font, String.format("%.1f", mana) + " / " + max, x + 30, y + 2, 0xFFFFFF);
        g.drawString(font, "Mana: " + (int) mana, x, y + 16, 0x55FFFF);
    }
}
''',
'src/main/java/vm/FireNova.java': '''package vm;

public class FireNova {
    public static void cast(ServerPlayer player, ServerLevel level, double x, double y, double z) {
        if (Mana.get(player) < 20) {
            player.displayClientMessage(Component.literal("§cNot enough mana! (" + Mana.get(player) + "/20)"), false);
            return;
        }
        for (int i = 0; i < 360; i += 5) {
            double rad = Math.toRadians(i);
            for (double r = 0.5; r < 5; r += 0.25) {
                level.sendParticles(new DustParticleOptions(new Vector3f(1f, 0.5f, 0f), 1.5f),
                    x + Math.cos(rad) * r, y + 0.1, z + Math.sin(rad) * r, 1, 0, 0, 0, 0);
            }
        }
        level.sendParticles(ParticleTypes.END_ROD, x, y + 1, z, 50, 0.5, 0.5, 0.5, 0.1);
        player.sendSystemMessage(Component.literal("§6[VoidMagic]§r §bYou have unleashed Fire Nova!"));
    }
}
''',
'src/main/resources/assets/vm/lang/en_us.json': '''{
  "item.vm.void_blade": "✦ Ethereal Blade of the Void ✦",
  "item.vm.void_blade.lore": "Forged in the heart of a dying star, this legendary blade hungers for souls.",
  "ability.vm.fire_nova": "⚡ Fire Nova ⚡",
  "ability.vm.fire_nova.desc": "Unleash the primordial flames of the ancient nexus!"
}
''',
}

# ---------------- the same mod, fixed ----------------
AFTER = {
'src/main/java/vm/ManaHud.java': '''package vm;

public class ManaHud {
    private static final ResourceLocation BAR_BG = ResourceLocation.fromNamespaceAndPath("vm", "hud/mana_bar_background");
    private static final ResourceLocation BAR_FILL = ResourceLocation.fromNamespaceAndPath("vm", "hud/mana_bar_progress");
    private static final ResourceLocation BAR_FLASH = ResourceLocation.fromNamespaceAndPath("vm", "hud/mana_bar_flash");
    static int flashTicks;

    public static void render(GuiGraphics g, DeltaTracker delta) {
        int x = g.guiWidth() / 2 + 10, y = g.guiHeight() - 49;      // a row above the food bar, like vanilla rows
        int filled = Math.round(81 * mana / max);                   // whole pixels, no smooth lerp
        g.blitSprite(BAR_BG, x, y, 81, 5);
        g.blitSprite(BAR_FILL, 81, 5, 0, 0, x, y, filled, 5);
        if (flashTicks > 0 && flashTicks % 4 < 2) {                 // 2-frame blink when a cast fails
            g.blitSprite(BAR_FLASH, x, y, 81, 5);
        }
    }
}
''',
'src/main/java/vm/FireNova.java': '''package vm;

public class FireNova {
    public static void cast(ServerPlayer player, ServerLevel level, double x, double y, double z) {
        if (Mana.get(player) < 20) {
            level.playSound(null, player.blockPosition(), ModSounds.FIZZLE.get(), SoundSource.PLAYERS, 0.6f, 0.9f);
            VmNetwork.sendManaFlash(player);                       // client blinks the bar, no chat
            return;
        }
        level.sendParticles(ModParticles.FIRE_BURST.get(), x, y + 0.6, z, 1, 0, 0, 0, 0);
        level.sendParticles(ModParticles.EMBER.get(), x, y + 0.5, z, 10, 1.8, 0.3, 1.8, 0.08);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + 0.4, z, 3, 1.0, 0.2, 1.0, 0.01);
        level.playSound(null, x, y, z, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.0f, 0.8f);
    }
}
''',
'src/main/java/vm/ClientEvents.java': '''package vm;

public class ClientEvents {
    public static void onManaFlash() {
        ManaHud.flashTicks = 8;
        Minecraft.getInstance().gui.setOverlayMessage(Component.translatable("vm.mana.low"), false);
    }
}
''',
'src/main/resources/assets/vm/lang/en_us.json': '''{
  "item.vm.void_blade": "Void Blade",
  "item.vm.void_blade.desc": "Hits harder at night",
  "ability.vm.fire_nova": "Fire Nova",
  "vm.mana.low": "Not enough mana"
}
''',
}

# hand-placed grids for the fixed textures (void ramp from minecraft-pixel-art)
VOID_BLADE = '''palette:
  .  transparent
  d  #120a1e
  m  #2b1245
  p  #4f2380
  l  #8a4fc4
  w  #e0c2ff
  h  #3b2412
  b  #8a5a2b
frame:
............ddd.
...........dwld.
..........dwlpd.
.........dwlpd..
........dwlpd...
.......dwlpd....
......dwlpd.....
..dd.dwlpd......
..dldwlpd.......
...dlppd........
....dpmd........
...hbdlmd.......
..hbh.dmmd......
.hbh...dd.......
.dh.............
................
'''
MANA_BG = '''palette:
  d  #1a1030
  m  #2b2050
frame:
''' + '\n'.join([('dm' * 41)[:81], ('d' + 'm' * 79 + 'd'), ('d' + 'm' * 79 + 'd'), ('d' + 'm' * 79 + 'd'), 'd' * 81]) + '\n'
MANA_FILL = '''palette:
  .  transparent
  b  #2e5fc4
  l  #5ea8f0
  w  #c8ecff
  d  #1d3a8a
frame:
''' + '\n'.join(['.' + ('w' * 8 + 'l') * 9 + 'l' * 0 if False else '.' + ''.join('w' if i % 10 else 'l' for i in range(79)) + '.',
                 '.' + ''.join('l' if i % 10 else 'b' for i in range(79)) + '.',
                 '.' + ''.join('b' if i % 10 else 'd' for i in range(79)) + '.',
                 '.' + 'd' * 79 + '.', '.' * 81]) + '\n'

def grid_png(text, path):
    tmpg = path + '.grid'
    with open(tmpg, 'w') as f: f.write(text)
    pal, fr, w, h = parse_grid(tmpg); os.remove(tmpg)
    render(fr[0], pal, w, h).save(path)

def noisy_item(path):
    rnd = random.Random(5); im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); px = im.load()
    for y in range(16):
        for x in range(16):
            dd = abs((x - y))                       # a diagonal "blade" band
            if dd <= 2 and 1 <= x <= 14:
                if dd == 2: px[x, y] = (0, 0, 0, 255); continue
                t = (x + y) / 30; n = rnd.randint(-30, 30)
                px[x, y] = (max(0, min(255, int(120 + 100 * t) + n)), max(0, int(40 + 30 * t) + n // 3), max(0, min(255, int(200 + 50 * t) + n)), int(150 + 100 * t))
    im.save(path)

def flat_panel(path):
    im = Image.new('RGBA', (102, 12), (0, 0, 0, 0xAA)); d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 101, 11], outline=(0, 255, 255, 255))
    im.save(path)

def build(root, files, fixed):
    for rel, text in files.items():
        p = os.path.join(root, rel); os.makedirs(os.path.dirname(p), exist_ok=True)
        with open(p, 'w', encoding='utf-8') as f: f.write(text)
    tex = os.path.join(root, 'src/main/resources/assets/vm/textures')
    for sub in ('item', 'gui/sprites/hud'): os.makedirs(os.path.join(tex, sub), exist_ok=True)
    if fixed:
        grid_png(VOID_BLADE, os.path.join(tex, 'item/void_blade.png'))
        grid_png(MANA_BG, os.path.join(tex, 'gui/sprites/hud/mana_bar_background.png'))
        grid_png(MANA_FILL, os.path.join(tex, 'gui/sprites/hud/mana_bar_progress.png'))
    else:
        noisy_item(os.path.join(tex, 'item/void_blade.png'))
        flat_panel(os.path.join(tex, 'gui/sprites/hud/mana_bar.png'))

def run(cmd, cwd):
    r = subprocess.run(cmd, cwd=cwd, capture_output=True, text=True)
    return (r.stdout + r.stderr).rstrip('\n')

tmp = tempfile.mkdtemp()
out = {}
for key, files, fixed in (('before', BEFORE, False), ('after', AFTER, True)):
    parent = os.path.join(tmp, key); root = os.path.join(parent, 'voidmagic')
    build(root, files, fixed)
    tells = run(['bash', FIND, 'voidmagic'], parent)
    lint = run([sys.executable, '-I', LINT, './voidmagic/src/main/resources/assets/vm/textures'], parent)
    out[key] = ('$ bash find_tells.sh voidmagic\n' + tells,
                '$ python texture_lint.py ./voidmagic/.../assets/vm/textures\n' + lint.replace('./voidmagic/src/main/resources/assets/vm/textures/', '.../textures/'),
                sum(int(n) for n in re.findall(r'\((\d+) hits\)', tells)),
                int(re.search(r'(\d+) warnings', lint).group(1)))
    print(key, out[key][2], 'leads,', out[key][3], 'texture warnings')

# ---------------- render ----------------
def F(p, s):
    try: return ImageFont.truetype(p, s)
    except OSError: return ImageFont.load_default()
H1 = F('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', 34)
H2 = F('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', 24)
TX = F('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 20)
SM = F('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 17)
MO = F('/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf', 15)
BG, PANEL, LINE = (30, 30, 36), (42, 42, 50), (70, 70, 82)
C_BEFORE, C_AFTER, GREY, WHITE = (240, 140, 60), (110, 200, 240), (150, 150, 160), (230, 230, 235)
LH = 20
COLW = 855
X0, X1 = 30, 30 + COLW + 30
CW = MO.getlength('M'); MAXC = int((COLW - 2 * 20 - 28) // CW)

def tidy(text):
    lines = []
    for l in text.split('\n'):
        l = re.sub(r'^(\S+?:\d+:)\s+', r'\1 ', l)          # drop the source indentation after "file:line:"
        l = l.replace('voidmagic/src/main/java/vm/', '').replace('voidmagic/src/main/resources/assets/vm/', '')
        if len(l) > MAXC: l = l[:MAXC - 1] + '…'
        lines.append(l)
    return lines

def term_height(lines): return 24 + len(lines) * LH

def term(lines, x, y, w):
    h = term_height(lines)
    d.rounded_rectangle([x, y, x + w, y + h], radius=8, fill=(16, 16, 20), outline=LINE)
    ty = y + 12
    for l in lines:
        if l.startswith('$'): col = (120, 220, 120)
        elif l.startswith('=='):
            m = re.search(r'\((\d+) hits\)', l)
            col = (255, 170, 90) if m and m.group(1) != '0' else (110, 200, 140) if m else (210, 210, 215)
        elif l.strip().startswith('- '): col = (255, 170, 90)
        elif re.search(r'\b0 warnings', l): col = (110, 200, 140)
        elif re.search(r'\d+ warnings', l): col = (255, 170, 90)
        elif re.match(r'^\S+:\d+:', l): col = (200, 200, 210)
        else: col = (160, 160, 170)
        d.text((x + 14, ty), l, font=MO, fill=col)
        ty += LH
    return y + h

cols = {k: (tidy(out[k][0]), tidy(out[k][1])) for k in out}
need = max(term_height(a) + term_height(b) for a, b in cols.values())
H = need + 400
img = Image.new('RGBA', (1800, H), BG + (255,)); d = ImageDraw.Draw(img)
d.text((X0, 22), 'Before (typical AI)', font=H1, fill=C_BEFORE)
d.text((X1, 22), 'After (with this skill)', font=H1, fill=C_AFTER)
d.text((X0, 68), 'Small AI-made mod: fill() HUD, sine pulse, 360-degree dust ring, chat spam', font=SM, fill=GREY)
d.text((X1, 68), 'Same mod after the audit: sprites, drawn particles, quiet feedback', font=SM, fill=GREY)
for x, key, col in ((X0, 'before', C_BEFORE), (X1, 'after', C_AFTER)):
    d.rounded_rectangle([x, 100, x + COLW, H - 110], radius=10, fill=PANEL)
    leads, warns = out[key][2], out[key][3]
    d.text((x + 20, 116), f'{leads} code leads   {warns} texture warnings', font=H2, fill=col)
    y = 160
    d.text((x + 20, y), 'scripts/find_tells.sh (real output)', font=TX, fill=WHITE)
    y = term(cols[key][0], x + 20, y + 30, COLW - 40) + 18
    d.text((x + 20, y), 'minecraft-pixel-art/scripts/texture_lint.py (real output)', font=TX, fill=WHITE)
    yb = term(cols[key][1], x + 20, y + 30, COLW - 40)
    if key == 'after':   # empty room on this side: show the fixed textures the lint just passed
        tex = os.path.join(tmp, 'after', 'voidmagic', 'src/main/resources/assets/vm/textures')
        d.text((x + 20, yb + 24), 'The fixed textures (hand-placed grids, 12x / 7x)', font=TX, fill=WHITE)
        blade = Image.open(os.path.join(tex, 'item/void_blade.png')).convert('RGBA')
        img.alpha_composite(blade.resize((192, 192), Image.NEAREST), (x + 20, yb + 62))
        by = yb + 62
        for name in ('mana_bar_background', 'mana_bar_progress'):
            t = Image.open(os.path.join(tex, 'gui/sprites/hud', name + '.png')).convert('RGBA')
            img.alpha_composite(t.resize((t.width * 7, t.height * 7), Image.NEAREST), (x + 240, by))
            d.text((x + 240, by + t.height * 7 + 6), name + '.png', font=SM, fill=GREY)
            by += t.height * 7 + 40
        d.text((x + 20, yb + 262), 'void_blade.png', font=SM, fill=GREY)
d.text((X0, H - 92), "Mockup drawn from the skill's own assets, not an in-game screenshot.", font=TX, fill=GREY)
d.text((X0, H - 62), 'Both mods are small fakes written by make_preview.py; the terminal text is the real output of the two scripts on them.', font=SM, fill=(120, 120, 130))
d.text((X0, H - 38), 'Display only: source paths shortened, indentation after "file:line:" removed, long lines cut short.', font=SM, fill=(120, 120, 130))
p = os.path.join(HERE, 'before_after.png')
img.convert('RGB').save(p)
print(p, img.size)
