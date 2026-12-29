# Shapes that look drawn, not computed

For any shader that draws a shape on a quad: ring, burst, orb, slash, decal, shield, cloud.
Snap to texels first (`references/pixel-look.md`), then use this. The code is one include file,
`assets/examplemod/shaders/include/drawn_shape.glsl`.

## Decide first

1. **Is the outline the point of the effect?** (slash, claw, rune, skull, crack.) Draw a mask PNG
   by hand. Let the shader only colour it, time it and eat it away: `core/mask_erosion.fsh`.
2. **Must it look different each cast, or grow and change size?** Use the shape functions with a
   seed: `core/broken_ring.fsh`, `core/ragged_burst.fsh`.
3. **Same small shape every time, 8 frames or fewer?** No shader. A sprite sheet is less work, works
   with every shader pack and looks better (`minecraft-ability-vfx`).

## Why computed effects look computed

Each cause has one replacement. Look for the left column in your own code before you finish.

| In the code | What the eye sees | Replace with |
|---|---|---|
| `length(uv - 0.5)` used alone | perfect circle, same on all sides | `asy_ring`, or `asy_warp` before `length` |
| `sin(angle * 8.0)`, `mod(angle, step)` | a gear, a wheel, a snowflake | `asy_sector` / `asy_burst`: unequal widths, one hero |
| `1.0 - length(d) / r` for brightness | a ball lit from inside | `asy_offcentre` with the focus toward the aim |
| constant thickness | a pipe, a UI ring | thickness from `asy_around` times `asy_lean` |
| one `sin(time)` for size, glow and alpha | breathing screensaver | a frame table for size, `asy_flicker` for light |
| every part starts and ends together | a stamp switched on and off | `asy_part_age`, directed erosion |
| `alpha = 1.0 - progress` | a layer fading in an editor | `asy_order` + `asy_alive` |
| noise with no seed | the same "random" shape every cast | `Seed` per cast |
| three octaves of scrolling noise | generic energy, plasma | one layer, blobs of 3 to 6 texels, re-rolled every 2 to 3 ticks |
| `fract(sin(dot(...)) * 43758.5)` | differs between graphics cards | `asy_rand`, integer only |

## Build order

Do these in order and stop as soon as it looks right. Each step is stronger than the next one.

1. **Direction.** Give the effect a heavy side. Pass the caster's aim and use `asy_lean`: 1.6 to 2.4
   times thicker or longer in front than behind. This alone removes most of the computed look, and
   it also tells the player where the attack goes.
2. **Hierarchy.** One big, a few medium, the rest small. One spike of nine is the hero and reaches
   full length, the others 25 to 75 percent. Never nine equal ones.
3. **Missing pieces.** Leave 10 to 20 percent of a ring open, in unequal gaps, with some gaps skipped.
4. **Off-centre light.** Move the hottest point 0.25 to 0.4 of the radius toward the aim.
5. **Wandering edge.** Radius wanders by 4 to 10 percent, 3 to 5 bumps around the circle.
6. **Chips.** Bites 1 to 3 texels deep.
7. **Uneven end.** It leaves from one side, in clumps, not everywhere at once.

If an effect needs all seven, the shape idea is weak. Draw a mask instead.

## Numbers that work (16 texels per block)

| Property | Right | Turns to static or mush |
|---|---|---|
| Noise blob size | 3 to 6 texels | 1 to 2: static. Over a third of the shape: one bite, no texture |
| Noise layers | 1, or 75 / 25 of two sizes | 3 or more octaves |
| Warp | 1 texel on 16 to 32, 1 to 2 on 48 | above 12 percent of the shape's width |
| Radius wander | 4 to 10 percent | above 15 percent the circle is gone |
| Thickness, thin to thick | 1 : 2 to 1 : 4 | thin part under 1.5 texels breaks into dots |
| Pieces around a circle | 5 to 9, jitter 0.8 | 12 or more reads as a gear or fur |
| Erosion band in a darker step | 10 to 20 percent of progress | more than 30: two effects |
| Start delay between parts | 0 to 2 ticks | above 4 they stop belonging together |

`preview/dial_amount.png` shows one ring at 0, 0.33, 0.66, 1, 1.5, 2 and 3 times these values, and
`preview/dial_cell.png` shows holes with blobs of 1, 2, 3, 4, 6, 9 and 14 texels.
**0.66 to 1 looks drawn. At 1.5 it is damaged. At 3 nobody can tell it was a ring.**

**The squint test:** shrink the effect to 25 percent. You must still be able to name the shape in one
word. If you cannot, there is too much irregularity. If you would call it "a perfect circle", too little.

## When symmetry is right

- Things a person or a machine made: seals, rune circles, portals with a frame, shields with panels,
  targeting marks, clocks, GUI. Keep the geometry exact and break only the **state**: one unlit
  rune, a worn corner, segments that light up in uneven order.
- **Telegraphs that show a hit area.** The outer edge must match the hitbox exactly. Put gaps and
  chips on the inside of the line and keep the outer edge true.
- Very small things. A 5-texel dot can be round. Shift its highlight by one texel and stop.
- Left and right wings or eyes on one creature.

## Rules

- Snap, then shape. All functions take texel centres. Raw `uv` gives smooth curves again.
- Decide the randomness once per cast. A shape that is re-rolled every tick boils. If it must live,
  re-roll every 2 to 3 ticks: `seed + uint(floor(Age / 3.0)) * 977u`.
- Different use, different number: `seed + 1u`, `seed + 2u`. The same number twice makes the gap
  always sit on the thick part.
- Keep the quad upright and pass the aim to the shader. A quad turned by 37 degrees has texels turned
  by 37 degrees. Only a drawn mask must turn with its quad.
- Dust, stone, smoke and blood take world light. Only the hot parts are full bright.
- No irregularity by moving colour channels, blur or glow. It has to be in the silhouette.

## Check it

```
python scripts/irregularity.py path/to/shaders/core --table
```

It draws the effect with 4 seeds and reports both failures: too regular (`turns`, `mirror`, `spokes`,
`lockstep`, `casts`) and too noisy (`specks`, `static`). What the numbers mean is in
`references/uneven-how-much.md`. The numbers find problems. They do not say that it looks good: look at it.

## Files

| Need | Read |
|---|---|
| Every function, its arguments and typical values | `references/uneven-functions.md` |
| Seed, age and aim from Java, and the batching trap | `references/uneven-seeds.md` |
| Drawing masks, erosion, noise textures | `references/uneven-masks.md` |
| The measurements, and how the lint can use them | `references/uneven-how-much.md` |
| Vague prompt to exact prompt, Turkish terms | `references/prompts.md` |
| Sources and open points | `references/sources.md` |

The five example effects are short. Read the one nearest your effect before writing your own. They are building blocks, not
finished effects: they take uniforms (one draw call each), are not in `VfxShaders`, and have **no baked sheet, so with a shader pack on
they draw nothing**. To see them in the game copy `java/samples/SampleShapes.java`. For an ability that ships, move seed and age into the
vertex colour (`references/uneven-seeds.md`, path B) and add a sheet from the frames of `scripts/shader_preview.py`.

| Example | Quad | Life | What breaks the symmetry |
|---|---|---|---|
| `broken_ring` | ground, 3 x 3 blocks, 48 texels | 12 ticks | heavy toward the aim, unequal gaps, back side goes first |
| `ragged_burst` | upright to camera, 2 x 2, 32 texels | 7 ticks | one hero spike, core off centre, cools in one step |
| `leaning_orb` | upright to camera, 1 x 1, 16 texels | loop, new drawing every 3 ticks | hot spot in front, torn tail |
| `shard_scatter` | upright to camera, 2 x 2, 32 texels | 14 ticks | 1 big, 3 medium, 5 small, a cone, two clocks |
| `mask_erosion` | along the swing, 2 x 1, 32 x 16 texels | 8 ticks | the drawing itself, appears and leaves along the stroke |
