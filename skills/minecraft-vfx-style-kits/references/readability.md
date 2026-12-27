# Readability: numbers and fixes

Effects have to read in a fight at 10-20 blocks, on snow and in the nether, with
particles on Decreased, with other players' effects on screen. Fewer, drawn,
well-timed sprites read. Clouds don't.

## Budgets

| Thing | Count | Lifetime (ticks) | quadSize | Notes |
|---|---|---|---|---|
| Spark / fleck | 3-10 per event | 5-10 | 0.08-0.15 | fast, short |
| Mote / wisp / glint | 2-6 per event, ≤ 2/tick sustained | 10-20 | 0.10-0.20 | slow, few |
| Smoke / steam / soot | 1-4 per event | 15-30 | 0.20-0.40 | world-lit |
| Hero sprite (burst, slash, rift) | 1 per event | 4-10 | 0.5-1.0 (16x16) | one per impact, never more than two |
| Trail | 1 per 1-2 ticks | 6-12 | 0.10-0.20 | none if the projectile sprite already reads |
| Aura | 1-2 per tick | 8-14 | 0.10-0.20 | random points on the hitbox |
| Ground decal | 1 per impact or 1 per boundary block | 40-100 | 0.5 (one block) | or client-state render |
| **One ability, total on screen** | **≤ ~40** | | | a crowd fight multiplies this |

Rules of thumb:
- Speed × lifetime keeps a particle within 1-2 blocks of where it spawned.
- Randomize lifetime ±1-3 ticks and size ±15%, never more than that.
- If two phases overlap, the second one's budget comes out of the first's.

## Contrast

- **Bright sprite** (fire, holy, lightning): keep a darker rim/outline pixel of its own
  ramp on at least half the edge, so it reads on snow, sand and sky.
- **Dark sprite** (void, shadow, eldritch, blood): give it a pale rim on one side
  (top-left) or 1-2 bright accent pixels, so it reads at night and in caves.
- Test the four backgrounds: snow at noon, a dark cave, the nether, the end/sky.
- At most 1-2 pixels of the lightest color per frame. A sprite that is mostly the
  light color looks like a white blob at a distance.

## AI tells and their fixes

| The AI version | Why it reads as AI | Do instead |
|---|---|---|
| **360-particle ring** (`for angle 0..360` spawning dust/END_ROD) | perfect math circle, even spacing, same lifetime, every spell looks the same | one drawn **ring sprite** (16x16 or 32x32, broken, uneven thickness, see `../minecraft-ability-vfx/examples/particles/shockwave_ring.grid`); for big areas a **block-grid ring of ground tiles** (stepped circle) |
| **Perfect circles** (cast circles, halos, shields) | no hand-made pixel art is a perfect circle | octagon or square of glyph segments with 1-2 gaps; halos become a 4-point glint; shields a few hex pulse sprites where hit |
| **Helix / spiral / sphere** of particles | parametric curve, screensaver look | random spawn points in a rough volume + kit motion (rise, sink, pull-in) |
| **Glowing shader-only blob** (bloom sphere, fresnel, noise energy) | no shape inside the glow, wrong art style, breaks with Iris/Sodium | a full-bright sprite with a drawn shape, dark rim pixels and 3-6 colors; for "glow" use `FULL_BRIGHT` and an emissive layer |
| **Hyper-real** (smoke sims, 100-color fire, soft alpha edges, HD textures) | different resolution and style from the game | 8x8/16x16, 3-6 colors, hard alpha, frame animation; lint with `--strict` |
| **Dust lines** (particles every 0.1 block for lasers, chains, dashes) | dotted line, costs hundreds of particles | textured quad strip (beam), 2-3 speed-line sprites (dash), entity sprite (projectile) |
| **Smooth fades and scales** (alpha lerp, quadSize lerp) | pixels swim and blur | last frames drawn smaller; size changes in 2-3 discrete steps on frame changes |
| **Same vanilla particle everywhere** | `END_ROD`/`ENCHANT`/`WITCH`/`SOUL_FIRE_FLAME` in every ability | one sprite set per kit; vanilla particles only as secondary dust/block bits |
| **Rainbow lerps** | HSV interpolation, no palette | 3-5 color hue-shifted ramp, stepped by frames |
| **Constant sound per particle** | noise wall | one sound per phase, pitch ±0.1 random |

## Particle setting and accessibility

- Decorative particles respect Decreased/Minimal (`overrideLimiter = false`).
- Gameplay information (zone edges, AoE warnings, charge state of an enemy) never
  depends on particles: decals, client-state rendering, sound.
- Screen shake, flashes and impact frames: user's own heavy abilities only, short,
  scaled by `options.screenEffectScale()`, with a config toggle.
- Blood and gore: config toggle with a neutral fallback.
