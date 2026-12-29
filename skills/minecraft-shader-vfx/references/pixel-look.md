# Make a shader look like pixels

For Forge 1.20.1, NeoForge 1.21.1 and Fabric 1.21.1. Applies to every custom effect shader:
quads, beams, decals, auras. Loading and registering is in `references/pipeline.md`, quad geometry in
`minecraft-client-vfx` (its `quads.md`), irregular shapes in `references/uneven.md`, full-screen effects in `references/screen.md`.

## The rule

A shader effect fits Minecraft when a screenshot of it could be a drawn texture. So decide
everything **once per texel**, not once per screen pixel: position, shape, shade, alpha and time.
The GPU still runs per pixel. You throw the extra precision away on purpose, in the right order.

Do not start here if a drawn sprite sheet does the job (`minecraft-ability-vfx`). A shader earns
its place when the effect must change shape or size at run time, follow a target, cover a large or
stretched quad, or look different on every cast. If it only plays the same 6 frames, draw them.

## Drop-in files

| File | Holds | Use in |
|---|---|---|
| `assets/examplemod/shaders/include/pixel_look.glsl` | grid, time, shade, palette, alpha, light, fog | vertex and fragment |
| `assets/examplemod/shaders/include/pixel_look_frag.glsl` | the parts that need `fwidth` and `dFdx` | fragment only |
| `scripts/make_ramp.py` | writes ramp PNGs from hex colours and warns about dull ones | any time |

Copy both includes to `assets/<modid>/shaders/include/`, then right after `#version 150`:

```glsl
#moj_import <examplemod:pixel_look.glsl>
#moj_import <examplemod:pixel_look_frag.glsl>
```

Never import `pixel_look_frag.glsl` in a vertex shader: `fwidth` does not exist there and it will
not compile. Function names start with `px_` or `pxf_`, so they do not clash with vanilla includes.

## Order of steps

The order matters more than any single step. Do them like this, every time:

| # | Step | Function | Start with |
|---|---|---|---|
| 1 | Grid from the quad's size in blocks | `px_grid(QuadSize, 16.0)` | 16 texels per block |
| 2 | Coarser grid far away | `pxf_lod_grid(rawUv, grid)` | always on |
| 3 | Whole texel number | `px_cell(rawUv, grid)` | `px_cell_tiled` for beams and ribbons |
| 4 | Held time | `px_frame(px_ticks(GameTime), 2.0, offset)` | 2 ticks per frame |
| 5 | Scroll in whole texels | `px_scroll(cell, texelsPerFrame, frame)` | 1 to 2 texels per frame |
| 6 | Shape and noise, at the texel middle | your code, `drawn_shape.glsl` | noise blobs 3 to 8 texels wide |
| 7 | One brightness number to a shade number | `px_index5(heat, cuts)` | cuts `0.12, 0.34, 0.62, 0.86` |
| 8 | Shade number to a colour | `px_ramp(Sampler0, shade, row)` | 4 or 5 shades |
| 9 | Hard alpha | `discard`, or `px_cut` | no partial alpha |
| 10 | World light on the dark shades | `px_light(color, lightColor, px_emissive(shade, 3))` | top 2 shades glow |
| 11 | Fog, last | `px_fog` or vanilla `linear_fog` | same fog as the world |

Three order mistakes that are easy to make:

- **Polar before snap.** `atan` and `length` come after step 3, on the texel middle. Snapping an
  angle or a radius gives curved wedges, not pixels.
- **Palette before light.** Pick the shade first, then darken. If light changes `heat`, the effect
  switches colours when a torch is placed.
- **`fwidth` of a snapped value.** Pass the raw interpolated uv to every `pxf_` function. A snapped,
  scrolled or polar uv jumps, and each jump draws a line.

## Skeleton

```glsl
void main() {
    vec2 full = px_grid(QuadSize, 16.0);
    vec2 grid = pxf_lod_grid(texCoord0, full);
    vec2 cell = px_cell(texCoord0, grid);
    vec2 t = px_center(cell, grid) * full;           // texel middle, always counted at 16 per block

    float frame = px_frame(px_ticks(GameTime), 2.0, mod(Seed, 7.0));
    vec2 flow = px_scroll(t, vec2(-1.5, 0.0), frame);

    float heat = /* shape and noise from t and flow, 0..1 */;
    if (heat < 0.05) discard;

    int shade = px_index5(heat, vec4(0.12, 0.34, 0.62, 0.86));
    vec3 color = px_ramp(Sampler0, shade, 0).rgb;
    color = px_light(color, lightColor, px_emissive(shade, 3));
    color = px_fog(color, px_fog_amount(fogDist, FogStart, FogEnd), FogColor);
    fragColor = vec4(color, 1.0) * vertexColor * ColorModulator;
}
```

`t` is in the units `drawn_shape.glsl` wants (texels, middle of the cell), so its functions can be
called directly. `uv` runs downward like a texture: flip `y` if you think in "up".

## What the Java side must do

- **Send the size.** Declare `QuadSize` (2 floats, blocks) in the program JSON and set it to the real
  size of the quad. If the quad is scaled by the pose stack, send the scaled size.
- **Grow in whole texels.** A centred quad should change size by 2/16 block at a time, or half texels
  appear at the rim. `px_step_size` does it in the vertex shader. In Java:
  `size = Math.max(1, Math.round(size * 8f)) / 8f`. Better still, keep the quad at its largest size
  and let the shape grow inside it: the grid then never moves.
- **Use the effect's own age** for anything that starts and ends. `GameTime` is only for loops. Send
  `Progress` already held (`px_progress` shows the maths).
- **Anchor on the effect, not on the camera.** Positions in the vertex shader are relative to the
  camera. A grid made from them slides as the player walks. Send positions relative to the effect's
  origin, and for ground decals snap that origin to 1/16 block.
- **Load the ramp unblurred:** `new RenderStateShard.TextureStateShard(ramp, false, false)`
  (blur off, mipmap off). `px_ramp` uses `texelFetch` and is exact even on a blurred sampler, but
  other reads are not.
- **Many effects at once:** a uniform holds one value per draw call, so effects drawn in one batch
  share it. Put what differs per effect (seed, progress) in the vertex colour instead, and pass it to
  the fragment shader with `flat out` / `flat in`. It is then no longer a tint.

## Starting values

| Choice | Default | Range | Outside it |
|---|---|---|---|
| Density | 16 per block | 32 only for effects under half a block | mixed pixel sizes next to blocks |
| Shades | 5 | 3 to 6 | above 6 reads as a gradient |
| Hue change per shade | 15 degrees | 10 to 20 | less looks like one colour dimmed |
| Frame length | 2 ticks (10 fps) | impacts 1, fire and slash 2, ambient 3 to 5 | per-frame motion looks like another game |
| Scroll | 1.5 texels per frame | 1 to 3 | above half a noise blob it flickers |
| Alpha levels | 1 (cutout) | up to 3 for ghosts and shields | soft edges read as haze |
| Dither | off | one seam, width 0.3, 2x2 | checkerboard static |
| Glowing shades | top 2 of 5 | 1 to 3 | all glowing looks pasted on |

Keep these the same for all effects of a mod. One effect at 32 per block or 60 fps makes the others
look broken.

## Check before you call it done

1. Stand 3 blocks away beside a full block. One texel of the effect is as big as one texel of the block.
2. Strafe. The pixels stay on the effect. Nothing crawls inside a texel.
3. Count the frames of a loop in a slow recording: each one holds for its 2 ticks, then changes at once.
4. Count colours in a daylight screenshot: ramp size, plus darker copies where light and fog act.
5. Look at it at night, in fog and under water. Dark parts go dark, the core still reads.
6. Walk 60 blocks away. It gets coarser. It does not sparkle.
7. Run `scripts/style_lint.py` on the program.

`references/pixel-look-why.md` shows what goes wrong without each step, with pictures.

## Versions

- **1.20.1 and 1.21.1:** the shaders work as written. Forge and Fabric both accept
  `#moj_import <examplemod:file.glsl>`; NeoForge 1.21.1 has the same hook as Forge (see `references/sources.md`).
  The program JSON is the same, except that `attributes` was dropped in 24w05a (1.20.5): keep it for
  1.20.1, it should be ignored in 1.21.1 (verify).
- **1.21.2 to 1.21.5:** program files and registration change (24w34a, 25w07a). The includes do not.
- **1.21.6 and later:** built-in uniforms live in uniform blocks, and `FogStart`, `FogEnd` and
  `FogShape` are gone, replaced by separate environmental and render-distance fog.
  `px_fog_amount` takes plain numbers, so call it once per pair and keep the larger result (verify).
  `minecraft_sample_lightmap` is gone too: sample the lightmap directly.
- **Snapshot 25w37a and later:** `#version 330`. The includes also compile there.
- **26.3:** `#moj_import` is now `#include`, and every `in` and `out` needs a `layout(location = N)`.
  The include files declare neither, so only the shader that uses them changes.

## Shader packs

Iris and Oculus may replace or skip custom core shaders. See `references/pipeline.md` for detection. The
pixel look has a cheap fallback: draw the same quad with a small sprite sheet made with
`minecraft-pixel-art`, using the same ramp colours and the same frame length.
