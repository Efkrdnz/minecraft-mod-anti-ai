# Ground marks

## A. Sigil: a drawing that is drawn (`ground_sigil`)

Reads as: somebody writes on the floor. Preview: `preview/zones.png`.

The shader does not know the shape. It plays a **map texture**: red = in which order the texels appear, green =
which of the 4 colours, blue = which stroke they belong to. That is why it can never turn into concentric rings,
unless you draw them.

**Make the map**: write a `.strokes` file and run `python scripts/draw_map.py my_mark.strokes`. Each line is a
stroke with a colour step, a width and points set by hand. `scripts/art/sigil_hook.strokes` is the example: one
long blade, a heavy hook round one side, a leaning frame whose corners do not meet, four small notes. It is an
original design and may be used as is. For the user's own mod, draw a new one that fits the ability.

How to draw one that looks made by a person:
- Start with **one big stroke that is not in the middle**, at an angle.
- Never close the outer line. Leave a quarter to a half of it open.
- 8 to 12 groups of strokes, three widths, no part repeated. No text, no known alphabet, no pentagram.
- 64x64 for 4 blocks. Texels stay 1/16 block.
- Two or three dots beside it, as if from a shaken brush.

**Bytes**: `r` = drawn so far 0..255, `g` = seed, `b` = erased so far 0..255, `a` = 1 for the ticks in which the ability pays out.

**Ramp**: `5B3222 A4592B DD9A45 FBE6A6`. Others: ink on stone `16141D 3A3444 7A6A7C D8C8BE`, chalk `5C6470 8E98A0 C2C8C4 F2F0E2`.

**Timing**

| Tick | What |
|---|---|
| 0 to 17 | drawn stroke by stroke, the pen tip is bright. Use uneven steps: 3 ticks for the blade, then a pause of 2 |
| 18 on | idle: about every 11 ticks one stroke warms up or dims, some beats nothing happens |
| payoff, 3 ticks | `a` = 1: everything one step brighter |
| 10 ticks | erased in clumps, dark edges first |

**What breaks the symmetry**: the drawing. The shader adds worn spots that differ per cast. Turn the mark by the
caster's yaw (rounded to 45 degrees keeps the texels cleaner). **Never spin it.**

**First person**: it lies at your feet and is read at a slant. Put the heavy strokes in the far half.

**Fallback**: `textures/vfx/fallback/ground_sigil.png`, 8 cells of 64x64: 5 drawing, 3 erasing,
`ZoneSheets.sigilColumn(drawn, erased)`.

**Sprite is better when** the mark should look the same each time. Then an 8-frame texture is the whole effect.

## B. Zone marker (`zone_rim`, `zone_wall`)

Reads as: these blocks are dangerous. Preview: `preview/zones.png`.

**The edge follows blocks, and the patch is lopsided.** Byte `a` picks the shape:

| `a` | Shape | Use |
|---|---|---|
| 1 `PATCH` | a small body, one big lobe, one small lobe. The seed turns and mirrors it, 8 ways | default |
| 2 `DISC` | every block whose centre is within the radius | the area must be the same on all sides. Close to a mirrored cross, so only the loose rim breaks it |
| 0 `ROUND` | a true circle with a loose inner side | abilities that already use a distance check |

The drawing is exact: `ZoneMeshes.inZone` is the shader's own whole-number test in Java. Use it for the damage, on the
server too, with the zone's origin on a **block centre** and the seed from the start packet:

```java
int dx = target.getBlockX() - originBlock.getX(), dz = target.getBlockZ() - originBlock.getZ();
boolean inside = ZoneMeshes.inZone(dx, dz, 34, seed, ZoneMeshes.PATCH);        // 34 = 4.25 blocks in eighths
```

The radius is the reach of the big lobe. A patch covers a bit less than half the blocks of the full disc, so take a larger radius
for the same danger. Use a little over a whole number, such as 3.25 or 4.25: a whole number leaves single blocks sticking out.

**Layers**

| Layer | On what |
|---|---|
| rim 2 to 9 texels with a dark inner line, barbs, hatching | `ZoneMeshes.ground`, half size = radius + 0.5, `originX` = `originZ` = 0.5 (the block centre) |
| loose strips on the rim, up to 0.9 blocks high | `ZoneMeshes.wallOnBlocks` with the same radius, seed and shape, or `wall` for the round edge |
| 1 mote every 5 ticks inside | particle |

**Bytes, rim**: `r` = open 0..15 + warning 0..15 * 16, `g` = seed, `b` = radius in 1/8 blocks, `a` = shape.
**Bytes, wall**: `r` = open, `g` = seed, `b` = half length, `a` = height, in texels.

**Ramp**: danger `5E2430 A63A37 DD6F45 F8CF86`. Friendly `1F4A44 3C8068 8CC08A EFF2C4`. Keep hostile warm and friendly
cool in the whole mod, and do not rely on colour alone: friendly zones get no barbs (set `barb` to 0).

**Timing**

| Tick | What |
|---|---|
| 0 to 9 | the rim is drawn from three starting points at different speeds |
| idle | parts of the rim light up on their own 9 tick beat, strips change every 9 ticks |
| last 24 ticks | warning 0 to 15: hatching creeps from the rim to the middle, one step brighter in every other 4 ticks |
| end | 3 ticks: rim off in pieces, the payoff effect takes over |

The warning must be readable without colour and without sound: it is the hatching that fills the floor.

**What breaks the symmetry**: the patch itself. The rim is 7 to 9 texels thick on the big lobe and 2 on the far side, where most
of the gaps are too. Barbs on half of the pieces all lean one way, hatching follows the block grid and ignores the shape.

**From inside**: the floor under you stays empty until the warning. The strips tell you where the edge is without
looking down. Drop strips within 1.5 blocks of the camera.

**Fallback**: `textures/vfx/fallback/zone_rim_r3.png`, `_r4`, `_r5` (radius 3.25, 4.25, 5.25): normal and warning side by side, 16 texels per block,
`ZoneSheets.rimColumn(warning, age)`. They show the patch of seed 0; write them with `ZoneSheets.rim(out, file, column, seed)`, which
turns them to the seed, so both paths mark the same blocks. Strips: `zone_wall.png`, 4 frames across, 4 kinds down, cells 16x16. It fits
`wallOnBlocks` only: the strips of the round `wall` are longer than a cell.

**Sprite is better when** the radius never changes. Then use those textures and skip the shader.
