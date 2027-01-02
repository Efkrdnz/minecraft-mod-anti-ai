---
name: minecraft-pixel-art
description: "Draw any PNG for a Minecraft mod: item, block, entity, armor, GUI sprite, icon, particle or animation frames. Use before generating a texture with code. Pixel grids, small palette, lint scripts."
---

# Pixel art for mods, the hand-made way

## Why AI textures look AI-made
- Generated with code: `Random` noise, `sin` gradients, radial falloff, HSV lerps.
  Result: 100+ colors in a 16x16, smooth airbrush shading, no readable shape.
- Downscaled AI images: mushy, semi-transparent edges, colors that almost repeat.
- Recolored vanilla: a purple diamond sword, a "ruby" that is a tinted emerald.
- Flat shapes with a pure black outline and one highlight color.

## What vanilla-style pixel art is
- **16x16 per item/block face**, 1 texel = 1/16 block. Particles 8x8. GUI icons 9x9
  or 16x16. Do not mix resolutions (no 64x64 item in a 16x mod).
- **Small ramps**: 3-5 shades per material, 4-10 colors per item in total.
- **Hue shifting**: shadows shift toward cool (blue/purple), highlights toward warm
  (yellow). Darkening by multiplying RGB toward black is the AI look.
- **Light from the top-left.** Highlights on top-left edges, shadows bottom-right.
- **Outline = darkest shade of the object's own color**, not `#000000`, and often
  broken (no outline where light hits). Vanilla tools use dark brown for handles,
  dark teal for diamond.
- **Clusters, not noise.** Shade in small clumps of 2-4 pixels. Avoid single
  random pixels ("pillow shading" and checkerboard dithering are also tells).
- **Readable silhouette at 1x.** If it reads as a blob at 16x16, simplify.
- **Hard alpha.** Items and particles are fully opaque or fully transparent per
  pixel. Partial alpha only for glass, ice, ghost-like things, on purpose.
- **Animation by frames**, 2-8 frames, `interpolate: false` in the `.mcmeta`
  unless it is a slow liquid shimmer.

## How you (the AI) should make a texture

1. **Plan in words first**: silhouette, material, light direction, the 3-5 colors
   of each ramp (write the hex codes), where the 1-2 highlight pixels go.
2. **Write the pixel grid by hand** in a `.grid` file (format in `scripts/pixelgrid.py`,
   example in `examples/ember.grid`). One character per pixel. This forces
   deliberate placement.
3. **Render**: `python scripts/pixelgrid.py my_item.grid -o <assets>/textures/item/my_item`
   - animation strip for blocks/items: add `--strip --frametime 2`
   - particle frames: default output `name_0.png ... name_N.png`
   - add `--preview 16 -o /tmp/...` to look at it enlarged (keep previews out of
     the assets folder).
4. **Look at the preview** (open the image). Fix the silhouette first, then ramps.
5. **Lint**: `python scripts/texture_lint.py <assets>/textures`. Fix every warning or
   explain why it is intentional.
6. **Be honest**: tell the user which textures are AI-made placeholders and would
   benefit from a pass in Aseprite / LibreSprite / Pixelorama / Blockbench.

### Never
- Never fill a texture with `Random`, Perlin/simplex noise, gradients, blur,
  anti-aliasing, or `Image.resize` with bilinear/bicubic. Only `NEAREST` scaling.
- Never recolor a vanilla texture with a hue shift and call it new.
- Never ship a texture you have not looked at as an enlarged preview.
- Never copy textures from other mods or resource packs.

## Material ramps to start from (adjust, don't reuse blindly)

| Material | Ramp dark → light |
|---|---|
| Warm wood | `#3b2412 #5c3a1e #8a5a2b #b07c3f #c99a5b` |
| Iron-like metal | `#2c2f3a #4e5363 #8a8f9e #c4c8d2 #f0f2f5` |
| Gold-like | `#5a3a0a #9c6a12 #d9a520 #f5d35a #fff3b0` |
| Crimson gem | `#3a0a1e #74122e #b81f3c #ec4f5e #ffc2c2` |
| Teal gem | `#0b2f33 #12585b #1f9a8f #5ed6c0 #d6fff4` |
| Void / shadow | `#120a1e #2b1245 #4f2380 #8a4fc4 #e0c2ff` |
| Frost | `#14213d #23498a #4a8fd4 #9fd2f2 #f2fbff` |
| Leaf / nature | `#1a2e12 #2e5220 #4a7d2c #7cae3a #c3e07a` |

Darks lean blue/purple, lights lean yellow. Pick at most two ramps per item plus
one accent pixel.

## GUI sprites
A whole screen, HUD or boss bar is drawn in `minecraft-gui-art`, with its own script. Here: single small sprites and plain panels.
- Panels: draw one small panel (for example 32x32 or 64x32) with corners and edges
  you care about, declare it nine-slice (`../minecraft-gui-hud/references/loader-apis.md`).
- Bevel: light top-left 1-2px, dark bottom-right 1-2px, outermost outline dark.
- Bar fills are textured: a light top row, base color, darker bottom row, maybe a
  repeating notch every few pixels, like the XP bar.

## Entity and block models
- Keep Blockbench models on the 16-per-block grid, boxes not smooth meshes, and
  texel density equal to vanilla (1 texel = 1/16 block, no "HD" textures on a small mob).
- Emissive parts as a separate eyes/emissive layer texture.

## Files
- `scripts/pixelgrid.py`: ASCII grid + palette → PNG frames, strips, `.mcmeta`, previews.
- `scripts/texture_lint.py`: flags generated-looking textures.
- `examples/ember.grid`: a 4-frame 8x8 particle drawn this way.

## See also

- `minecraft-shader-vfx`: shaders that read drawn masks and ramps.
- `minecraft-art-styles`: style ramps and ready asset grids to start from.
- `minecraft-item-block-textures`: material recipes for items, blocks, ores and tiling.
- `minecraft-entity-design`: mob models, entity textures and UV layout.
- `minecraft-armor-wearables`: armor layers, trims and Curios/Trinkets items.
- `minecraft-terms-textures`: pixel art words (clusters, hue shifting, selout) to prompt and review a texture.
