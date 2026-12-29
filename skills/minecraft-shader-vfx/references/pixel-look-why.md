# Why each step is there

Pictures: `preview/what_goes_wrong_1.png` and `preview/what_goes_wrong_2.png`, left without the
step, right with it. They are drawn in a stand-in scene, not in
Minecraft. Each left picture is the real demo shader with one line changed.

## Grid

**Missing:** smooth curves and a blurred ramp, about 430 colours in the demo instead of 5.

**Fixed 16x16 grid on every quad:** a 3x2 block quad then gets texels three times too wide and twice
too tall. This is the most common half-fix (`floor(uv * 16.0) / 16.0`). Work the grid out from the
size in blocks.

**Snapping `gl_FragCoord`:** the picture looks fine, but these are screen pixels. They stay upright
when the camera tilts, do not grow when you walk closer, and the effect slides through them when it
moves. Keep screen grids for full-screen effects (`references/screen.md`). There, use a whole multiple of the GUI
scale as the block size, so the pixels match the HUD.

**Half texels at the rim:** size x 16 is not a whole number, or a centred quad grows by an odd number
of texels, so the grid jumps half a texel every step. Use `px_step_size`.

**Rotation:** a turned billboard has turned texels. Vanilla does the same with particles and thrown
items, so leave it. Only avoid a slow continuous spin of a big quad: turn the shape inside a still
grid, in held steps, instead.

**Beams and ribbons:** give the length in blocks as `v` (0 to length), not 0 to 1, then
`px_cell_tiled(vec2(u * widthBlocks, v), vec2(16.0))`. Stretching a 0 to 1 `v` stretches the pixels.

## World-anchored grids

For decals and effects that lie on several faces, use `px_cell_world(localPos, normal, 16.0)`.

- `localPos` is relative to the effect's origin. Camera-relative positions slide. Absolute world
  positions run out of float precision: at one million blocks a 32-bit float only has steps of 1/16
  block, exactly one texel.
- A flat face at a whole height lies exactly on the line between two cells, and float error throws
  each pixel to one side or the other. In the test, plain `floor` gave two layers mixed on one face.
  The function first moves half a texel into the surface along the normal, which gives one.

## Values that are not uv

World light, a gradient or a distance can also come in as a varying and change smoothly across a
texel. `pxf_to_texel(value, rawUv, grid)` moves such a value to the middle of its texel by asking how
fast both change on screen. Limits: it only knows the current triangle, so a texel that crosses a
diagonal or an edge can split; and it costs a few derivatives, so prefer working things out from the
cell when you can. On a tilted quad in perspective it landed on the texel middle within 0.01 texel.

## Distance

At field of view 70 on a 1080p screen, a 16 per block texel becomes smaller than a screen pixel at
about 48 blocks. From there each screen pixel picks one texel at random and the choice changes as you
move: sparkle. Block textures avoid this with mipmaps. `pxf_lod_grid` halves the grid at each step in
the same way. In the test scene (320 pixels high) it cut frame-to-frame flicker while strafing
by about a fifth at 30 to 50 blocks and by more than half at 75 to 110.

For an effect that is never seen beyond 32 blocks you can leave it out. `pxf_detail` fades only the
noise instead, when the outline should stay.

## Time

**Smooth time:** scrolling by less than a texel makes the noise boil inside a still grid. It reads as
video noise. Hold frames and move whole texels.

- `px_ticks` adds 0.01 before rounding down. `GameTime` is a 32-bit float between 0 and 1. Turned back
  into ticks without the 0.01, 1383 of the 24000 whole ticks came out one too low, which shows
  as a single wrong frame now and then.
- `GameTime` jumps back to 0 every 24000 ticks. Loops of 2, 3, 4, 5, 6, 8, 10, 12, 15 or 16 ticks fit
  that exactly. Loops of 7, 9, 11 or 13 ticks jump once every 20 minutes. Nobody notices in a small
  aura, but keep it in mind for a portal.
- The quad itself may move smoothly. Entities do. Only what is drawn on it is held.
- Give each effect a different whole-tick offset, or ten auras change frame together like a metronome.
- Uneven holds look more drawn than even ones. For a one-shot effect use a small table, for example
  frames held 1, 1, 2, 3, 4 ticks.

## Shades and palette

**Rounding red, green and blue separately** gives colours nobody chose: brown, pink and yellow in the
fire demo, 11 colours from a 5-colour ramp. Round one brightness number, then look the colour up.

**One hue made darker** (`color * 0.2`, `color * 0.4`) looks dirty in the shadows and flat overall.
Shift the hue: fire goes from dark plum through red to pale yellow, frost from navy to near-white.
Draw the ramp by hand: `python scripts/make_ramp.py out.png 3a1420,7d1f1e,c9441c,f08a2a,ffe08a`. The
script says when shades are too close, the hue barely turns, or an end is pure black or white. Add rows
for variants and pick one with the `row` argument, so one shader serves five elements.

**Even cuts** (`px_index`) make bands of equal width, which reads as a contour map. Hand-set cuts
(`px_index5`) let the middle shade cover most of the shape and keep the brightest one rare: about 10%
of the texels is plenty.

**Ramp in the shader or in a texture?** A texture can be changed by a resource pack and shared by
effects, so use it. `px_ramp4` is for a shader with no free sampler.

**Recolouring something you did not draw** (a player skin, the screen): `px_nearest` finds the closest
ramp colour. It loops over the ramp for each pixel, so keep the ramp under about 16 colours.

## Dither

Off by default. Dither exists to fake a missing colour, and here you can simply add that colour to
the ramp. It looks wrong in Minecraft when:

- the pattern covers whole bands. The demo turns into a chequered flag;
- the effect moves or its shade changes over time. The checkerboard then crawls;
- the shape is less than about 10 texels wide. Nothing but the pattern is left;
- it is seen far away, where the pattern turns to sparkle;
- it stands in for transparency on a big quad. It reads as a screen door.

It is fine on a big, slow surface, such as a dark portal, on **one** seam between two dark shades:
`px_index_dither(v, 5, px_bayer2(cell), 0.3)`. Always feed it the texel cell. With `gl_FragCoord` the
pattern stays on the screen while the effect moves under it, the "swimming" known from 1-bit games.

## Alpha

**Soft edges** turn the shape to mist, and give 150 or so blended colours. Cut hard with `discard`.
It also solves sorting: a cutout effect can write depth and needs no draw order.

To make an effect vanish, remove pieces (raise a noise threshold over its life) instead of fading it.
For things you must see through, such as a shield or a ghost, use `px_alpha_steps(a, 3.0)` and keep the
alpha of one shade the same everywhere. Below about 0.1 many vanilla shaders discard anyway.

Additive blending: skip it in most cases. The ramp colours stop being the ones you chose, they wash out
to white on snow and sky, and overlapping quads add up. If you do use it, fog must fade the colour to
black (`px_fog_additive`), or the effect adds the fog colour a second time.

## Light and fog

**No light:** at night the whole shape glows evenly, like a sticker on the screen. Let only the
brightest one or two shades ignore world light, and light the rest from the lightmap. For fire, two of
five is a good start; three if the body looks too dead at night. Do not blend halfway: a texel glows or
it does not.

**No fog:** the effect stays crisp in front of a hill that is half gone. It shows most under water, in
lava, in the Nether and with blindness.

Reading the lightmap once per vertex is enough on a quad of a few blocks. A bigger decal should be cut
into one quad per block, so that each gets its own light.

Light and fog add colours after the ramp. That is correct: block textures get them too. Leave the
result alone, and do not posterize again at the end.
