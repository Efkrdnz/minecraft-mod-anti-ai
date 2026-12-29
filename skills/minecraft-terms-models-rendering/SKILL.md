---
name: minecraft-terms-models-rendering
description: "Vocabulary for Minecraft models, UV, light and rendering: silhouette, texel density, pivot, inflate, cullface, cutout, emissive, BER, shaders. Use to prompt or fix a block, item or mob model that looks AI-made, stretched, flickering, too dark or laggy."
---

# Terms for models, light and rendering

The right professional word, with a number behind it, changes what gets built. "Make a cool
magic altar model" gives 40 small boxes and a glow. "Three primary forms, at most 6
elements, 1:1 texels, emissive only on 4 rune pixels" gives something that could sit in vanilla.

This skill supplies the words. The procedures are in `minecraft-item-block-textures`
(textures and block models), `minecraft-entity-design` (mobs) and `minecraft-ability-vfx`
(effects, shader policy). House rules: `minecraft-anti-ai-style`.

## How to use it

1. Find what the request leaves open: shape, pixels, file setup, light, or performance.
2. Pick **3 to 6 terms** for a fix or a small model, about ten for a whole new block with
   behaviour. Take the ones that decide the result; extra terms pull against each other.
3. Give every term a value: pixels, counts, degrees, light level, blocks.
4. Add one "not" line that names the habit to avoid.
5. Check the result against the same terms. Each one is something you can look at or count.

When the agent works on a vague request by itself, it does steps 1-4 silently, states the
chosen values in one or two lines, then builds. When the user asks for a prompt, return the
finished prompt and one short reason per term. Answer in the user's language and keep the
English term; the Turkish wording is in every entry.

## The terms that change the most

Ranked by how much the output improves.

| # | Term (Turkish) | Say it like this | Habit it replaces |
|---|---|---|---|
| 1 | Silhouette (siluet) | recognisable in solid black from front, side and GUI angle | a box known only by its glow |
| 2 | Element count (küp sayısı) | at most 6 elements; vanilla blocks rarely pass 8 | 40 tiny cubes |
| 3 | Texel density (texel yoğunluğu) | 1 texture pixel = 1 model pixel on every face | 128x texture on a small prop |
| 4 | Painted detail (dokuya çizilmiş detay) | model only what changes the outline | cube rivets and cube teeth |
| 5 | Primary / secondary / tertiary (ana / ikincil / üçüncül form) | 1-2 big, 2-3 medium, 2 small | same-sized boxes everywhere |
| 6 | Areas of rest (sade yüzey) | two thirds of the surface plain | detail on every side |
| 7 | Inset and overhang (girinti, çıkıntı) | body 1 px behind the frame, top 1 px over | flat crate with a drawn front |
| 8 | Emissive vs light level (parlama / ışık seviyesi) | 4 emissive pixels, light level 7 | whole block at 15 with bloom |
| 9 | 22.5 degree step (22,5 derece adımı) | one part, one axis, 22.5 or 45 | curves from rotated cubes |
| 10 | Pivot (pivot noktası) | lid pivot on the back hinge edge | parts that orbit the center |
| 11 | Directional shading and AO (yön gölgesi, ortam gölgesi) | same ramp on top and sides; the engine shades | sides painted almost black |
| 12 | Display transforms (display ayarları) | start from the nearest vanilla numbers | sword floating beside the hand |
| 13 | Random variants (rastgele varyant) | 4 rotations for ground, none for bricks | visible grid on floors |
| 14 | Static / dynamic split (sabit / hareketli parça) | body baked, only the fan in the BER | everything redrawn each frame |
| 15 | Shader pack compatibility (shader uyumu) | vanilla render types, or a vanilla fallback | effect vanishes with Iris |

## Measured in vanilla 1.21.1

Use these as sanity limits (method in `references/sources.md`):

- Elements per block model: median 2, 90% of multi-element models have 8 or fewer, maximum 16.
- Rotated elements: 180 at 45 degrees, 56 at 22.5, nothing else.
- 398 of 1017 elements are zero-thickness planes. Only 33 solid cuboids use a fraction of a pixel.
- 91% of faces have 1:1 texels. 90% of faces on the block boundary have a cullface.
- 34 of 1062 blockstate files use random models, on ground, powder and scattered plants or eggs.

## Trap words

These words push a model toward the AI look. Replace them.

| If the prompt says | Write instead |
|---|---|
| detailed, high quality, intricate | one focal point, areas of rest, at most N elements |
| realistic, PBR, 4K, HD | 16x, 1:1 texels, chunky proportions |
| glowing, magical, energy | emissive mask on N pixels, light level N, no halo |
| smooth, curved, organic | rounding in the texture, one 22.5 degree tilt |
| epic, massive, imposing | wide base, one oversized primary form, size in blocks |
| cool shader, bloom, volumetric | 4-frame texture, vanilla render type, no post-processing |
| transparent | cutout (holes) or translucent (tinted glass), and on which part |
| animated block | flipbook texture, blockstates, or a BER for one named part |

## Choosing between look-alikes

| Question | Answer |
|---|---|
| Holes or see-through color? | Holes: cutout. Tinted: translucent, only on that part. |
| Bright pixels or a lit room? | Pixels: emissive. Room: light level. Often a little of both. |
| JSON model or renderer? | JSON unless it moves smoothly, or shows an item, a fluid level or text. |
| More cubes or more pixels? | If it does not change the outline, pixels. |
| Box UV or per-face UV? | Mobs, armor, wearables: box. Blocks and block-like items: per-face. |
| Overlay layer or new cube? | Hugs the body: overlay, inflate 0.25-0.5. Own outline: new cube. |
| Texture trick or shader? | Texture, unless it must differ per cast, show depth, dissolve a mob or bend what is behind it. Then `minecraft-shader-vfx`. |
| 3D or flat item? | Flat. 3D in the hand only for a few signature tools, with a flat GUI icon. |

## Quick symptom to term

| What the user sees | Term to look up | File |
|---|---|---|
| "Looks AI-made", busy, no idea what it is | silhouette, element count, areas of rest | `references/form.md` |
| Blurry or mixed pixels, smeared sides | texel density, mixels, UV stretching | `references/blockbench-and-uv.md` |
| Flickering faces | z-fighting | `references/blockbench-and-uv.md` |
| Can see through the ground, black patches | occlusion shape, ambient occlusion | `references/block-item-models.md`, `references/render-types-and-light.md` |
| Purple-black break particles | particle texture | `references/block-item-models.md` |
| Floats beside the hand | display transforms | `references/block-item-models.md` |
| Black where it should be clear | cutout, render type per loader | `references/render-types-and-light.md` |
| Glows in a dark cave by accident | lightmap, packed light | `references/render-types-and-light.md` |
| Disappears from behind or at the screen edge | no-cull, render bounding box | `references/render-types-and-light.md`, `references/performance-and-shaders.md` |
| Block with a block entity is invisible | baked model (`RenderShape.MODEL`) | `references/performance-and-shaders.md` |
| Lag in rooms full of the block | static / dynamic split, batching | `references/performance-and-shaders.md` |

## Example

Vague: `Make a 3D model for a crystal grinder block, make it look really cool and magical.`

Sharper: `Crystal grinder, 16x16x16 px, at most 6 elements. Silhouette: wide stone base, narrow
neck, open bowl on top with a 1 px overhang. Focal point: the bowl. Two thirds of the stone
stays plain; bolts and seams are painted, not modelled. 1:1 texels, per-face UV, whole-pixel
grid. The body is a baked model; only the 2-element grinding wheel is drawn by a BER, pivot at
its center. Emissive only on 4 crystal pixels, light level 5 while working, 0 when idle. No
halo, no particles while idle, no shader.`

More pairs with reasons: `references/prompts.md`.

## Files

- `references/form.md`: silhouette, forms, proportions, element count, asymmetry.
- `references/blockbench-and-uv.md`: texels, pivot, UV, inflate, planes, z-fighting.
- `references/block-item-models.md`: parents, cullface, blockstates, display, overrides.
- `references/render-types-and-light.md`: cutout, translucent, emissive, AO, shading.
- `references/performance-and-shaders.md`: baked vs BER, batching, culling, shaders, Iris.
- `references/prompts.md`: vague prompt to sharp prompt, with the reason for each term.
- `references/sources.md`: sources, measurements, and what is not verified.

## Terms owned by other skills

- Palettes, ramps, dithering, connected textures: `minecraft-terms-textures`.
- Keyframes, easing, walk cycles: `minecraft-terms-animation`.
- Particles, trails, screen effects: `minecraft-terms-vfx`.
- Creature silhouettes by role, boss readability: `minecraft-terms-mobs-bosses`.
