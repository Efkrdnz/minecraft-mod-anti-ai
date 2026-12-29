# Rift and void pool

Both show a place behind a surface. Previews: `preview/zones.png`, `preview/zones.png`.

## What makes the depth (`z_void` in `zone_fx.glsl`)

Three flat layers lie 0.5, 1.6 and 4 blocks behind the surface. For every texel the shader follows the view
ray to each layer and looks up a star or a dark cloud there. Walk past and near stars slide faster than far
ones. It is asked once per surface texel, so the depth itself moves in whole texels.

The vanilla end portal also stacks layers of the same star picture, but it fixes them to the screen and
adds them up. Here the layers have a real depth and only four colours.

Do not put a swirl inside. A rotating spiral is the first thing that makes a portal look generated.

## A. Rift: a tear in the air (`void_rift`)

**Layers**: one upright quad, 2 x 3.5 blocks. Plus 3 to 4 torn 8x8 scraps as particles, pulled slowly into the tear.

**Mesh**: `ZoneMeshes.facing(out, 1f, 1.75f, right, up, open, seed, 16, 28)` with `up` = (0, 1, 0). Two choices for `right`:
- a gate you walk through: fixed, across the caster's view at cast time
- a hole a projectile or mob comes out of: turn towards the camera around the Y axis, in steps of 15 degrees

The quad must be larger than the tear. `b` and `a` are its half size in texels, 16 and 28 here.

**Bytes**: `r` = open 0..15, `g` = seed, `b` = half width, `a` = half height, in texels.

**Ramp**: `120C1D 34204A 8D4F9E F0C4D8`. Others: deep sea `0A1420 173A4C 3F8E8A D9F0C0`, furnace
`1C0B12 4E1A22 C2452E FBD98A`.

**Timing**

| Tick | What |
|---|---|
| 0 to 4 | a hairline runs from the middle to full length (open 0 to 6). Quiet crack sound |
| 5 to 12 | it is pulled apart (open 7 to 15). Low sound on tick 5 |
| idle | single stretches of the lip twitch by one texel, each on a 6 tick beat |
| close, 10 ticks | backwards. End on a line, then 3 scraps fall |

**What breaks the symmetry**: a crooked spine of 6 unequal pieces, a lean of 6 to 12 degrees, the widest point above
the middle, left and right lip with their own profiles, one bright lip and one darker one, side cracks mostly
to the left. Seeds 5, 23 and 71 are good ones. Try 10 seeds and keep the ones you like in a list.

**First person**: when the camera is closer than 0.6 blocks, cut to the target place. Do not let the quad fill the view.

**Fallback**: `textures/vfx/fallback/void_rift.png`, 8 cells of 32x56 (4 opening, 4 idle). `ZoneSheets.voidColumn(open, age)`
picks the cell, 7 ticks each while idle. The depth is gone, the shape and the lips stay.

**Sprite is better when** the rift is small (under 1 block) or gone within 10 ticks.

## B. Pool: a hole or shadow on the ground (`void_pool`)

**Layers**: one quad per block on the ground (`ZoneMeshes.ground`), so it lies on stairs and slabs too. Lift 0.02 blocks.

**Bytes**: `r` = open 0..15, `g` = seed, `b` = radius in 1/8 blocks.

**Ramp**: `0F0D1A 2A2145 6A4A93 D9B6E6`. For a plain shadow without a glow: `0B0A12 1A1826 2B2A3C 3D3B52`.

**Timing**: spreads 10 ticks, the fingers follow from tick 5. Shrinks 10 ticks, fingers first. Pause 2 ticks at the smallest
size before it is gone.

**What breaks the symmetry**: 4 lobes of different size, a centre that is not the middle, 3 to 5 fingers of
which one is long, a rim that is thicker on one side and missing in places.

**On snow or sand** the dark middle does the work and the rim can stay. **On deepslate** the rim is all you see: use
the second brightest colour for it, not the brightest.

**Fallback**: `textures/vfx/fallback/void_pool.png`, 8 cells of 64x64 for radius 2, same `voidColumn`. Other sizes: bake
again with `scripts/zone_scene.py --bake`. Lift 0.03, because the vanilla type has no polygon offset.

**Uses**: floor of a summon, a trap, a place to sink into. For sinking, move the player's model down 0.1 blocks per tick
and let the pool's depth write nothing, so the legs vanish into the ground, not into the drawing.

```java
ZoneFx.draw("void_pool", ZoneFx.flat("void_pool"), stack, buffers, camera, centre, 0f, ramp,
        out -> ZoneMeshes.ground(out, radius, (float) frac(centre.x), (float) frac(centre.z), 0.02f,
                open, seed, Math.round(radius * 8), 0, (bx, bz) -> groundTop(bx, bz)));
// else, with a shader pack on:
int col = ZoneSheets.voidColumn(open, age);
if (col >= 0) ZoneFx.drawSheet(sheet("void_pool"), stack, buffers, camera, centre, 0f,
        out -> ZoneMeshes.ground(ZoneSheets.cells(out, "void_pool", col), 2f, (float) frac(centre.x),
                (float) frac(centre.z), 0.03f, open, 0, 16, 0, (bx, bz) -> groundTop(bx, bz)));
```

`ground(...)` works in block columns. Pass the position inside the block (`x - floor(x)`) as `originX` and `originZ`, and
let `groundTop(bx, bz)` look up the block at `floor(centre.x) + bx`. It returns the height relative to `centre.y`, or
`NaN` to leave that block out. Scan the blocks once when the effect starts, not every frame. `minecraft-client-vfx` has a scanner (`DecalScanner`).
