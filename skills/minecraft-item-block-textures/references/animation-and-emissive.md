# Animated textures and emissive layers

## Animated textures (.mcmeta)

An animated item or block texture is a vertical strip of square frames
(16x16 frames → a 16x(16*N) PNG) plus `<name>.png.mcmeta` next to it.

```json
{
  "animation": {
    "frametime": 8,
    "interpolate": false,
    "frames": [0, 1, 2, 1]
  }
}
```

- `frametime`: ticks per frame (20 ticks = 1 second). 2-4 for flicker and fire,
  6-12 for glow and breathing, 20+ for slow shimmer.
- `frames`: optional play order. Lets 3 drawn frames play as 4 (`[0, 1, 2, 1]`), or
  hold one frame longer: `{"index": 0, "time": 40}` (a rune that rests, then pulses).
- `interpolate`: blends between frames every tick. **Leave it false** for anything
  with shapes that move (sparks, flames, gears, eyes): blending makes them smear and
  adds in-between colors. Use true only for a slow liquid or a soft color pulse where
  only the colors change, never the shapes.
- `width`/`height`: only for non-square frames; you rarely need them.
- `pixelgrid.py --strip --frametime N` writes the strip and a basic `.mcmeta`; edit
  it by hand to add `frames`.

How many frames: 2-8. More frames is not better; vanilla fire, portals and
prismarine get their feel from a few strong frames.

What to animate: **only the part that moves.** In `examples/grids/rune_stone.grid`
the stone is identical in all frames and only the rune pixels change (dim → mid →
bright → mid). That is how it stays calm on a wall of 50 copies.

Sync: every copy of a block texture animates in sync across the world. A strong
flash on a common block makes whole walls blink together. Keep block animations
subtle, or use them on rare blocks.

AI does: 30+ frames of smooth noise scrolling, interpolate on everything, hue
cycling, every frame different everywhere (looks like static), sine-driven alpha.

## Emissive (glowing) pixels

Vanilla has no "glow map" for blocks or items. Before reaching for one:

1. **Does the whole block glow?** Give it a light level (`lightLevel`/
   `lightEmission` 10-15 in block properties). Its own faces then render bright
   because the light around it is high. Glowstone, sea lantern and shroomlight
   work this way. No special texture needed.
2. **Only part of it glows** (runes on a dark stone, a machine's status light,
   mob eyes, a crystal core): then an emissive layer makes sense.

Rules for emissive pixels:
- **1-6 pixels per face** on items and blocks, more only on a block that is mostly
  light. They are the brightest pixels of the texture.
- **Hard edges, no halo.** The glow is in the bright pixels and (if any) the block's
  light level, never in a ring of fading alpha drawn into the texture.
- The emissive pixels are part of the normal texture too (so it looks right with
  shaders off, in the inventory and on low settings); the emissive layer only
  repeats those same pixels.
- Combine with animation sparingly: a slow 3-4 frame pulse, not a strobe.

How, per loader (check the exact key for your version, it has changed over time):
- **Forge 1.20.1**: in the block model JSON, give the overlay element light data:
  `"forge_data": { "block_light": 15, "sky_light": 15 }` on the element that uses
  the emissive overlay texture (overlay = same size, transparent except the glowing
  pixels; render type cutout).
- **NeoForge 1.21.x**: same idea, key `"neoforge_data"` with `block_light` /
  `sky_light`.
- **Fabric**: no JSON key in vanilla Fabric API; use a custom baked/unbaked model
  with the Fabric Renderer API material set to emissive, or a library the user
  already depends on. If neither exists, give the block a light level instead.
- **Entities and armor**: an "eyes"-style render layer (`RenderType.eyes(texture)`)
  with a separate emissive texture, like spiders and endermen.
- **MCreator**: use the block's light emission setting; partial glow needs custom
  model JSON or a code edit.

If none of these is set up and the user did not ask, a bright texture plus a light
level is enough. Say so instead of building a render system for 4 pixels.

AI does: the whole item glows; a generated bloom halo baked into the PNG; emissive
on every tier; pulsing glow driven by `Math.sin` in a renderer.
