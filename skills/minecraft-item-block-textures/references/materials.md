# Material recipes

Each recipe: a starting ramp (dark → light, every one passes `scripts/ramp_check.py`),
how the material is built on 16x16, what AI-made textures do wrong, and what to do.
Ramps are starting points: adjust them to the mod's style sheet
(`minecraft-art-styles`) and never reuse one ramp for two different materials.

General rule for every material: **structure, then shade, then 1-3 highlight pixels.**
If you are about to "add texture" with random pixels, stop: pick the structure
from the list below instead.

---

## Metals (ingots, plates, tool heads, armor)

| Metal | Ramp |
|---|---|
| Bronze / copper-like | `#351519 #6e3a22 #a8682e #d89a52 #f6d08c` |
| Tin / silver-like | `#262b3a #4a5468 #7d8aa0 #b4bfcc #e6ecef` |
| Dark steel | `#12173d #33374a #565c73 #8b92a8 #d2d4d6` |
| Cobalt | `#141c3d #2c4fa3 #5b8fe0 #b6d6ff #effaff` |

Build:
- **Big flat planes.** A metal surface is 2-3 large areas of one shade each, split
  by a hard edge: top face light, front face mid, underside dark.
- **One specular line or pixel pair** on the edge that faces top-left, in the
  lightest shade. Not spread over the surface.
- **Contrast is high**: metals jump from dark to bright in few steps. That is what
  separates metal from stone, which has low contrast.
- Wear and scratches (rustic style): 1-2 px marks in the next-darker shade along
  edges, never all over.

AI does: a smooth top-to-bottom gradient ("brushed metal"), noise speckle,
reflection blobs in the middle, white `#ffffff` everywhere.
Do: planes plus one highlight. See `examples/grids/tin_ingot.grid`.

## Gems and crystals (cut gems, shards, ore drops)

| Gem | Ramp |
|---|---|
| Jade / green gem | `#0e2a1f #1d5a3a #2f9254 #6fd07a #d4f7b5` |
| Sapphire | `#0a1438 #1a307a #2f5fc4 #6fa6f0 #d8ecff` |
| Amethyst-like | `#160f3a #3a1f70 #7240a8 #b36fcf #f2c8e8` |
| Amber | `#3d1a04 #8a4206 #d4820f #f7bd3c #fff0b0` |
| Magic crystal | `#1a0f3d #3a1f8a #6b3fd6 #a98cf5 #e9dcff` (+ one core accent) |

Build:
- **Facets.** Split the gem into 3-5 flat triangles or quads, each one shade.
  The top-left facet is the lightest, the bottom-right the darkest, the table
  (center) mid-light.
- **The highlight is a sharp glint**: 1-2 pixels of the lightest shade on the
  top-left facet edge, sometimes a second 1 px glint opposite.
- **Inner reflection**: one pixel of a light shade on the bottom-right inner edge
  makes the gem read as transparent, without using alpha.
- Crystals (shards): long thin facets, 2 shades per shard (lit side, shadow side),
  shards of different lengths, never symmetric fans.

AI does: a radial gradient from the center (a "glowing ball"), a halo of
semi-transparent pixels, sparkle stars (✦) drawn onto the item, a recolored vanilla
diamond or emerald.
Do: facets with hard edges, your own cut (oval, pear, hexagon, rough nugget).

## Wood (planks, logs, handles, crates)

| Wood | Ramp |
|---|---|
| Light planks | `#3f2420 #6e4a26 #94683a #c4a060` |
| Dark wood | `#1a1018 #3b2616 #5a3c22 #8a6a34` |
| Bark | `#2a1c12 #47321f #6b4c2e #93773f` |

Build:
- **Planks**: boards running one way (horizontal on block sides). Board seams are a
  1 px line in the darkest shade, with the row above it in a lighter shade (the edge
  catching light). Boards are not equal width; end joints are offset like bricks.
- **Grain**: 2-5 px streaks in the next shade along the board, a knot as a 2x2
  clump at most once per texture.
- **Log side**: vertical bark with ridges (dark grooves 1 px wide, irregular spacing).
  **Log top**: rings, drawn as concentric squarish loops, not circles; 2-3 rings
  plus the bark rim.
- **Handles** on tools: 1-2 px wide, 2 shades plus the outline, darker than the head.

AI does: brown noise, perfectly straight equal stripes, grain made with `sin()`, a
log top with smooth circles.
Do: boards, seams and a few grain streaks. Vary board widths.

## Stone (natural, cut, bricks)

| Stone | Ramp |
|---|---|
| Gray stone | `#5f5f66 #74747a #8a8a8c #a19f9b` |
| Deepslate-like | `#2b2b33 #3c3c44 #4f4f56 #66666a` |
| Sandstone-like | `#8a6a3c #b38f55 #d1b072 #e8d39a` |
| Slate bricks | `#2a2c36 #474a58 #5d6172 #777b8a #9296a0` |

Build:
- **Natural stone**: mostly one base shade with soft lumps: a 2-3 px light run on
  top of a lump, a 2-3 px dark run below and right of it. Low contrast (steps of
  about 20). Deepslate: horizontal layer streaks instead of lumps.
- **Cut stone / bricks**: courses with 1 px mortar in the darkest shade; each brick
  lit top-left (light row on top, light column on the left), shaded bottom-right.
  Running bond (offset every other course). See `examples/grids/slate_bricks.grid`.
- **Polished**: a large flat center plus a bevel border (the "smooth stone" habit).

AI does: per-pixel noise (looks like static), Voronoi cells, bricks drawn with a
`fill()` loop that are all identical, mortar in pure black.
Do: lumps or courses, low contrast, small variation between bricks.

## Cloth and wool (banners, bags, armor padding, beds)

| Cloth | Ramp |
|---|---|
| Red cloth | `#4a1220 #7d1f2c #b3343a #d9614f` |
| Blue cloth | `#151c40 #24357a #3a58b0 #6c9ad6` |

Build:
- **Weave** for blocks: a small repeating 2x2 or 4x2 pattern of two adjacent shades
  (low contrast, it must not read as a checkerboard from a distance).
- **Folds** for items (bags, capes): 2-3 diagonal or vertical fold lines in the
  dark shade with a light edge beside each one.
- Stitching: a dashed line of 1 px dots in a lighter shade, along edges only.

AI does: flat fill with dots, or a full-texture checkerboard dither.
Do: weave with neighbouring shades, or folds.

## Leather (armor, bags, book covers, saddles)

Ramp: `#2e1a10 #54301b #7d4a2a #a8703f #c99a62`

Build: like cloth but stiffer: big flat areas, edges worn lighter (top-left) or
darker (bottom-right), stitching dots, a buckle in a metal ramp (2-3 px).

## Bone (bone items, skulls, tusks, horns)

Ramp: `#4a4136 #7a6e5c #b0a48a #ddd3b8 #f7f1e0`

Build: warm off-white, never pure white; rounded ends (knobs) as 2x2 or 3x3 clumps
with a light top-left pixel; cracks as 1 px dark lines of 2-4 px. Shadows lean
gray-brown, not blue, to keep it from looking like snow.

## Magic crystals and charged materials

Build: as gems, plus **one** core color that is the brightest pixel, 1-4 px in the
center or along a fracture. That core is the part that may be emissive and may
animate (`references/animation-and-emissive.md`). Everything else stays a normal
lit material.

AI does: the whole item glows, rainbow hue cycling, sparkle overlays every frame.
Do: a lit crystal with a small bright core.

## Food (if your mod adds any)

Build: a clear silhouette first (bread loaf, berry cluster, pie slice); 2 ramps
(crust and filling, skin and flesh); a bite mark as missing pixels with the cut
edge in the inner color. Saturated but not neon.

---

## Picking ramps quickly

- 3 shades for small parts (handles, buckles), 4-5 for the main material.
- Steps of 20+ in the strongest RGB channel. Under 13 reads as one color at 1x
  and `texture_lint.py` calls it a gradient.
- Shadows toward blue/purple, lights toward yellow (for very warm materials, darks
  toward red/purple). Gray materials: a slight cool tint in darks, slight warm in
  lights is enough.
- Run `python scripts/ramp_check.py "#.. #.. #.."` on every new ramp.
