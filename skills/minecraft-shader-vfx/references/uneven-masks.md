# Drawn masks and erosion

## A drawn mask is the strongest tool here

A 32 x 16 mask drawn with intent beats every formula here for slashes, claws, cracks, runes,
smoke rolls and splashes. The shader then does what a PNG cannot: recolour, a new variation per
cast, smooth control over time.

Pack the mask as data, one meaning per channel. Hard steps, no soft greys at the outline.

| Channel | Meaning | How to paint it |
|---|---|---|
| red | palette step: 0 empty, 85 dark, 170 mid, 255 light | the drawing itself, in 3 or 4 flat tones |
| green | when it appears: 0 first, 255 last | along the stroke, in 6 to 10 flat steps |
| blue (free) | own erosion order, or which part it belongs to | clumps by hand, big ones last |
| alpha | 255 wherever there is ink | |

- File: `textures/vfx/<name>_mask.png`, drawn as a grid with `minecraft-pixel-art`. Example:
  `scripts/art/slash_mask.grid`, rendered to `slash_mask.png`.
- Load it with nearest filtering and no mipmaps: `new RenderStateShard.TextureStateShard(id, false, false)`.
- Sample at the texel centre: `texture(Sampler0, t / GRID)`, or `texelFetch(Sampler0, ivec2(t), 0)`.
- Read steps by rounding: `int tone = int(floor(m.r * 3.0 + 0.5));`.
- One mask, more variety: `asy_flip_side` for strokes, `asy_orient` for round things. With 2 masks and 8
  orientations nobody sees a repeat. Do not warp a drawn mask by more than 1 texel: it breaks lines
  that somebody placed on purpose.
- Mask times noise is the classic pairing: the mask holds the silhouette, the noise only eats into it.

## Erosion instead of fading

Each texel has an order. When progress passes it, the texel is gone. It never becomes half transparent.

```glsl
float order = asy_order(t, 5.0, seed);                                   // clumps of 5 texels
order = asy_order_along(order, asy_lean(d, aim, 0.0, 1.0), 0.4);         // back first
if (!asy_alive(order, gone)) discard;
if (gone > 0.0 && asy_dying(order, gone, 0.12)) shade = DARKEST;         // rim that goes next
```

What to use as direction (`along`, 0 leaves first):

| Effect | `along` | Reads as |
|---|---|---|
| slash, dash trail | place along the stroke | the swing has passed |
| burst, fire | `1.0 - length(d) / r` | the tips burn away first |
| ring, shockwave | `asy_lean(d, aim, 0.0, 1.0)` | energy went forward |
| ghost, teleport | height, plus noise | rises away |
| shield breaking | distance from the hit point | cracks spread from the hit |

- Weight 0.3 to 0.5. At 0 it is moth holes everywhere. At 1 it is a curtain, a straight wipe.
- Blob size 4 to 6 texels on a 32 to 48 grid. Below 3 it is television static.
- Darker rim for ash, dust, blood and smoke. A brighter rim only for things that burn or cut, and one
  palette step, not a glow. A bright orange edge on every dissolve is a well-known AI habit.
- Hold the full shape for 2 or 3 ticks before erosion starts, so that the player sees it once complete.
- The last 10 percent looks like crumbs. End the life when `gone` reaches about 0.9 if they distract.

## Noise from the shader or from a texture?

| | `asy_noise` in the shader | Small tiling PNG |
|---|---|---|
| Variation per cast | any seed | offset by whole texels: `t + floor(vec2(asy_pick(5, 0.0, 16.0, seed), asy_pick(6, 0.0, 16.0, seed)))` |
| Look | round-ish blobs | what you paint: flakes, scratches, scales, leaves |
| Threshold spread | even, built in | even only if every grey covers the same number of texels |
| Cost | 4 to 8 hashes | one texture read |
| Best for | dust, fire, dissolves | ice, bark, runes, cloth, anything with a material |

A painted noise tile: 16 x 16, 6 to 8 flat greys, clumps of 3 to 5 texels, `GL_REPEAT`-safe edges.
Scroll it only by whole texels. Two tiles that scroll at different speeds and are multiplied give a
moving, never repeating pattern: keep one at 1x and the other at 2x scale, not 1x and 1.2x, which
drift into a visible beat. For Minecraft one tile is usually enough.
