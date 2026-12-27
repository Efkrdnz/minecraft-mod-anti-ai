# Vague prompt, precise prompt

Each pair shows the request as people write it, the rewritten version, and why each
term is there. Bold words have entries in the other reference files. All hex ramps
are starting points and pass `ramp_check.py`; take yours from the mod's own style.

## Contents
1 Ore · 2 Sword · 3 Wall block · 4 Gem · 5 Armor set · 6 Machine · 7 Glowing rune
block · 8 Leaves · 9 Food · 10 Tool tiers · 11 "It looks AI-made" review ·
12 Dyeable bag · Templates · Turkish versions

## 1. Ore
**Vague**: "Make a mythril ore texture, make it look magical."

**Precise**: "Mythril ore, 16x16, on stone and on deepslate. **Host rock match**: the
base must vanish in a vanilla wall. 4 mineral **clusters** of 3-7 px, different
shapes, none on the edge, 1 px of rock around each. Ramp `#1b2a4a #2f5f8a #5fa8b8
#b9ecd9`, **hue-shifted**. Each cluster lit from the top-left, 1 glint in the whole
texture. No glow, no **noise**, no **orphan pixels** except the glint. Show 3x3
between vanilla-like stone."

**Why**: *host rock match* removes the visible square; *clusters* replace dots; one
glint says "metal" without glow; the 3x3 view shows the repeat.

## 2. Sword
**Vague**: "Cool void sword, epic."

**Precise**: "Void sword, 16x16, `item/handheld`, **diagonal composition**.
**Silhouette** first: broad blade with one notch, short guard. Dark polished metal in 3
**planes**, ramp `#121530 #2c2252 #59408c #a07fc4 #ecd6ea`. **Rim light** of 5-7 px on
the top-left edge so it reads on dark backgrounds. Grip in 3 leather shades. **Accent**:
3 px `#e8b04a` in the guard. **Selective outline**, no black. No halo, no **pillow
shading**. Check **at 1x** on gray, near-black, white."

**Why**: the notch makes the silhouette its own; rim light solves dark on dark; the
accent gives a **focal point** where "epic" gave glow.

## 3. Wall block
**Vague**: "Nice stone bricks for my dungeon."

**Precise**: "Dungeon brick, a **filler** block, 16x16, **seamless**. **Running bond**, 4
courses of 4 px, mortar 1 px in the darkest shade. Ramp `#28293a #44485a #5f6470
#7d7f7a`, **value contrast** low (steps of 30 or less). **Edge highlight** broken, on the top-left of
about half the bricks. Vary 2 bricks only. **Random variants**: plain 10, chipped 2,
mossy 1. Render an 8x8 wall; tone down whatever I notice first."

**Why**: *filler* sets the detail level; weights keep the special bricks rare; the 8x8
wall catches the **tiling artifact** that a single tile hides.

## 4. Gem
**Vague**: "Shiny ruby item."

**Precise**: "Ruby, 16x16, own cut: a tall hexagon, not vanilla's diamond or emerald
shape. 5 **facets**, one flat shade each, hard edges, top-left lightest. Ramp `#33102e
#7a1a3a #c22f3f #f0705a #ffd2a8`. 1 **specular** pixel, 1-2 px **reflected light** at the
bottom-right inside. All pixels opaque: **translucency cues**, no alpha. No gradient, no
star sparkle, no **dithering**."

**Why**: *facets* give hardness; reflected light gives transparency without alpha; its
own cut prevents the recolor look.

## 5. Armor set
**Vague**: "Full armor set, dark knight style."

**Precise**: "Dark knight set, layers 64x32, same **texel density** as the skin. **Value
blocks** in the front view: mid helmet, dark chest, mid legs. **Design motif**: a 2 px
brass notch, once per piece and on all 4 icons. **Seams and rivets** show 2 plates on the
chest. **Box UV continuity**: belt on all four sides. **Trim-friendly area** in the
chest centre. 2 ramps, blackened steel and brass. Face stays open. No spikes, no glow. Show front, side,
back."

**Why**: the motif turns four items into a set; trim area keeps a vanilla feature
working; naming all sides stops blank backs.

## 6. Machine
**Vague**: "Crusher machine texture, techy."

**Precise**: "Crusher, one 16x16 texture per **face role**: front with the mouth
(**focal point**), sides with one **panel line** and 4 **rivets**, top with the hopper,
bottom plain. 1 px **bevel** frame. Tinted steel ramp `#1f2433 #3d4660 #6f7a92 #b3b9bf`
plus hazard yellow on 6 px. **Edge wear** only around the mouth. Seams line up at the
corners. On state: only the 2 px status lamp changes, as a **state variant**. No
glowing lines, no hologram screen."

**Why**: *face roles* make it an object; wear at the mouth tells its use; the lamp
shows the state without a glow effect.

## 7. Glowing rune block
**Vague**: "Rune block with animated glow."

**Precise**: "Stone block with one carved rune. The stone is identical in all frames.
**Flipbook**: 3 frames (dim, mid, bright) played dim, mid, bright, mid; **frame hold** 50 ticks on
dim, 3-4 on the others; `interpolate` false. **Emissive mask**: only the 8 rune pixels. **Occlusion shadow** 1 px on the
upper inner side of the carving. No halo in the PNG."

**Why**: the hold gives a heartbeat instead of a blinker; the mask lights only the rune.

## 8. Leaves
**Vague**: "Custom tree leaves."

**Precise**: "Leaves in 4 grays for **biome tint** (`tintindex` 0). Clusters of 3-5 px like
overlapping leaf groups, 20-25% holes, **hard alpha**, render type **cutout_mipped**. Fill
the hidden RGB of the holes with leaf gray against **alpha bleed**. Lightest clusters
towards the top-left of each group. Show with plains, swamp and savanna colors, and
from 40 blocks away."

**Why**: gray plus tint fits every biome; hidden RGB stops dark fringes; the distance
check is where leaves fail.

## 9. Food
**Vague**: "Baklava item."

**Precise**: "Baklava slice, 16x16, low resting pose, clear diamond **silhouette**.
**Strata** in the side: 4 thin layers, pastry and filling alternating, runs broken once.
Two ramps: pastry `#7a3f1d #b86f2a #e2a74a #f7dc94`, pistachio in 3 greens. **Matte**
pastry, only the syrup gets 2 **specular** pixels. Outline in dark red-brown. No steam,
no sparkle."

**Why**: *strata* is what makes baklava recognisable; two highlights say "sticky"
because the rest is matte.

## 10. Tool tiers
**Vague**: "Make 4 tiers of my pickaxe."

**Precise**: "One **shared skeleton** for the pickaxe. **Material tier progression**: T1 dull
bronze, 1 highlight; T2 iron-like, 2 highlights, band on the handle; T3 blue steel,
longer tip; T4 near-black with a brass **accent**. A separate hand-picked ramp per tier,
not a hue rotation. Put all four side by side **at 1x**, in color and in grayscale: I must
be able to sort them."

**Why**: the skeleton makes a family; the grayscale row proves tiers differ in **value**.

## 11. "It looks AI-made" review
**Vague**: "This texture looks AI, fix it."

**Precise**: "Review this texture for: **noise**, **orphan pixels**, **pillow shading**,
**banding**, **doubles**, **jaggies**, straight **ramp**, black outline, soft alpha,
**mixels**, **false lines**. For each fault you find give row and column and one fix. Then
fix at most the 3 worst and show before and after at the same scale. Don't add detail;
remove first."

**Why**: named faults can be found and counted; "remove first" stops the usual reflex
to add more.

## 12. Dyeable bag
**Vague**: "Backpack in 16 colors."

**Precise**: "One backpack, not 16. **Tint layer**: `layer0` cloth in 4 light grays, darkest
`#7a7a7a`, 2 **folds**; `layer1` leather straps and a brass buckle in full color. **Occlusion
shadow** under the flap. Preview in white, black, red, lime."

**Why**: the game makes the colors; undyed straps keep the item recognisable.

## Templates to copy

Item:
```
16x16 item: <name>, <job/tier>. Silhouette first, flat color, nameable at 1x.
Material: <matte/specular>, structure: <planes/facets/grain/folds>.
Ramp (dark to light): <4-5 hex>, hue-shifted. Second ramp: <3 hex>. Accent: <hex>, <2-6> px at <place>.
Light top-left. Selective outline in own dark shades. Clusters of 2-6 px.
No pillow shading, no noise, no halo. Max <8> colors. Check at 1x on gray, near-black, white.
```

Block:
```
16x16 block: <name>, role: <filler/trim/hero>. Seamless, no edge ring.
Structure: <lumps/strata/running bond/planks>, value contrast <low/high>, steps of <15-25>.
Ramp: <hex>. Half of the face stays in the base shade.
Variants: <plain 10, a 2, b 1>, rotations: <yes/no, why>.
Render 3x3 and 8x8; tone down the first thing the eye finds.
```

Review:
```
Name the faults in this texture with their pixel art terms, with row and column.
Fix the worst three by moving or removing pixels, not by adding colors.
```

## Turkish versions (Türkçe örnekler)

**Item**: "16x16 eşya: gök çeliği kılıç, 2. kademe. Önce tek renk **siluet** (silhouette),
gerçek boyutta tanınsın. Metal 3 düz **yüzey** (planes), tek **parlak nokta** (specular).
**Renk tonu kaydırılmış rampa** (hue shifting): gölgeler maviye, ışıklar sarıya. Pikselleri
2-6'lık **kümeler** (clusters) hâlinde koy. **Seçici dış çizgi** (selective outline), siyah yok.
**Yastık gölgeleme** (pillow shading), **gürültü** (noise) ve parlama halesi yok. En fazla 8 renk."

**Blok**: "16x16 zindan tuğlası, **dolgu bloğu** (filler). **Kusursuz döşensin** (seamless),
kenarda koyu çerçeve olmasın. **Şaşırtmalı örgü** (running bond), 4 sıra. Açık-koyu farkı
düşük. 3 **rastgele varyant** (weight 10, 2, 1). 8x8 duvar olarak göster; ilk göze batan
yeri sadeleştir."

**İnceleme**: "Bu dokudaki hataları adıyla söyle: gürültü, yetim piksel, yastık gölgeleme,
bantlaşma, çift piksel, tırtık, siyah dış çizgi. Satır ve sütun ver. En kötü üçünü piksel
silerek ya da taşıyarak düzelt, yeni renk ekleme."
