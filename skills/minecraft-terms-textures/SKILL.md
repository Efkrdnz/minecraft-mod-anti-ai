---
name: minecraft-terms-textures
description: "Pixel art vocabulary for Minecraft textures: hue shifting, clusters, selout, pillow shading, material read, tiling, variants, trims, .mcmeta. Use to prompt or review item, block, ore or armor textures that look noisy, flat, recolored or AI-made."
---

# Texture and pixel art terms

The right word makes a texture prompt checkable. "Make it look better" gets noise
and glow. "Hue-shift the ramp, shade in clusters of 2-6 px, no pillow shading" gets
a decision for every pixel.

This skill supplies the words. The drawing procedure, scripts and ramps are in
`minecraft-pixel-art`, `minecraft-item-block-textures`, `minecraft-armor-wearables`
and `minecraft-art-styles`; the house rules are in `minecraft-anti-ai-style`. Use
them together if they are installed. This skill also works without them.

## How to use it

**Making a texture**
1. Name the subject, its job (item, filler block, hero block, armor) and its material.
2. Pick 5-8 terms with the recipe below. More than 10 terms fight each other.
3. Put a number on each: pixels, shades, ticks, percent. A term with no number is
   only a mood.
4. Add 2-3 bans by name (no pillow shading, no noise, no banding).
5. Draw, then review the result with the same terms.

**Improving a user's vague prompt**: rewrite it, show the rewritten version in one
short block, then work from it. Do not send the user a list of terms to choose from.
If the user writes Turkish, use the Turkish wording from the entries and keep the
English term in brackets.

**Reviewing**: go through the fault table, name the fault, say where it is (row and
column), and fix it.

If the user's own wishes go against a term here, the user wins.

## Prompt recipe

`[subject + job] + [silhouette or structure] + [material] + [ramp] + [light] + [pixel rule] + [bans] + [check]`

Vague: "make a cool void sword texture"

Precise: "16x16 item, tier 3 of the mod's sword **skeleton**, handheld pose. **Silhouette**
first, in one flat color. Polished black metal: 3 **planes**, 1 **specular** pixel. Ramp
`#121530 #2c2252 #59408c #a07fc4 #ecd6ea`, **hue-shifted**, leather grip in 3
shades, 8 colors in total. Light from the top-left. **Selective outline** in each
part's darkest shades. One **accent**, 3 px, in the guard. No pillow shading, no
halo, no orphan pixels except the glint. Check at 1x on slot gray, near-black and
white."

More pairs: [references/prompts.md](references/prompts.md)

## The terms that change the most

In order of effect on typical AI output.

| Term | Turkish | Say it like this |
|---|---|---|
| **Pixel cluster** | piksel kümesi | shade in clusters of 2-6 px, at most 3 single pixels |
| **Hue shifting** | renk tonu kaydırma | shadows 10-20 degrees per step toward blue/purple, lights toward yellow |
| **No pillow shading** | yastık gölgeleme yok | lightest area touches the top-left edge, darkest the bottom-right |
| **Silhouette, read at 1x** | siluet, gerçek boyutta okunurluk | one flat color first; must be nameable at 16x16 |
| **Material read** | malzeme okunurluğu | must read as metal or wood in gray, without color |
| **Planes / facets** | yüzeyler / fasetler | 3 planes, one flat shade each, hard edges |
| **Selective outline** | seçici dış çizgi | own dark shades, lighter where light hits, no black |
| **Value contrast** | açık-koyu farkı | low on filler blocks, high on items and ores |
| **Limited palette** | sınırlı palet | 8 colors or fewer, hex codes listed first |
| **Seamless, no tiling artifact** | kusursuz döşeme, tekrar izi yok | clusters cross the edges; check an 8x8 wall |
| **Random variants** | rastgele varyant | 2-3 variants with weights 10 / 2 / 1, plus rotations |
| **Negative space** | boş alan | half of the face stays in the base shade |
| **Shared skeleton** | ortak iskelet | same angle, grip and guard in every tier |
| **Texel density, no mixels** | piksel yoğunluğu | 16 px per block everywhere, nearest neighbour only |

## Fault table: what you see, what it is called, what to ask for

| You see | Its name | Ask for |
|---|---|---|
| Speckled like TV static | noise, orphan pixels | clusters; every pixel group has a meaning |
| Puffy, dark all round, light centre | pillow shading | top-left light, planes |
| Light one side, dark the other, shape ignored | pancake shading | planes, core shadow |
| Neat parallel stripes of shades | banding | bands of varied width, offset ends |
| Dirty or dead shadows | straight ramp | hue shifting |
| Smooth like an airbrush | gradient, too many shades | 3-5 shade ramp, hard steps |
| Black line like clip-art | black outline | colored, selective outline |
| Thick, stepped diagonals | doubles, jaggies | pixel-perfect line |
| Checkerboard patches | dithering | one more shade, or interlocked clusters |
| Everything looks like plastic | no material read | matte or specular, grain, facets, weave |
| Shouting colors | no midtone saturation peak | muted ramp plus one accent |
| Grid visible on the wall | seam, edge ring | seamless tiling, no outer rim |
| Same spot repeats on the wall | tiling artifact | tone the feature down, random variants |
| Detail everywhere, nothing stands out | no focal point | negative space, visual hierarchy |
| "It's just a purple diamond sword" | hue rotation | own silhouette, hand-picked ramp |
| Pixels of different sizes | mixels | one texel density |
| Gray or white fringe on edges | soft alpha, alpha bleed | hard alpha, fill hidden RGB |
| Glow like fog around the item | halo | emissive mask on 1-6 px |
| Set looks like four different mods | no motif | shared skeleton, design motif |

## Words to avoid in prompts

They pull the output toward the generic AI look because they name no decision:
epic, stunning, ultra-detailed, high quality, realistic, 4K, HD, glowing, magical
aura, intricate, professional. Replace each with a term: "magical" becomes "one
accent hue on 3 px and a 4-frame glowmask pulse"; "detailed" becomes "2 plates, 1
seam, 4 rivets"; "realistic metal" becomes "3 planes, tinted steel ramp, 1 specular
pixel".

Two words have two meanings, so spell them out:
- **Selout**: today mostly "outline follows the light"; in older guides "outline
  smoothed into the background", which you do not want.
- **Dithering**: a checkerboard in general pixel art; resource pack artists also use
  it for any rough, interlocked border.

## Where to look

Read only the file you need. Each entry gives meaning, visible change, a prompt line
with numbers, the Minecraft side, and when the term does harm.

| Working on | Read |
|---|---|
| Palette, shadows, highlights, light | [references/color-and-light.md](references/color-and-light.md) |
| How pixels are placed, outlines, common faults | [references/pixel-craft.md](references/pixel-craft.md) |
| Item icons, tools, tiers, tinted or changing items | [references/items.md](references/items.md) |
| Metal, gem, wood, stone, cloth, wear, bevels | [references/materials.md](references/materials.md) |
| Tiling, variants, ores, connected textures, tint, cutout | [references/blocks.md](references/blocks.md) |
| Armor, trims, dye, palette swap, .mcmeta, glow | [references/armor-and-animation.md](references/armor-and-animation.md) |
| Vague prompt to precise prompt, copyable templates | [references/prompts.md](references/prompts.md) |
| Where facts come from, what is unverified | [references/sources.md](references/sources.md) |

Other domains: particles `minecraft-terms-vfx`; model, UV and render terms
`minecraft-terms-models-rendering`; keyframes `minecraft-terms-animation`; screens and
HUD `minecraft-terms-gui-hud`; building palettes `minecraft-terms-worldgen-building`;
mob design `minecraft-terms-mobs-bosses`.

## Before calling it done

- [ ] The prompt had 5-8 terms, each with a number, and 2-3 bans.
- [ ] You looked at the texture enlarged and at 1x, and blocks as an 8x8 wall.
- [ ] You ran the fault table over it and named what you fixed.
- [ ] Textures you made are marked as placeholders where an artist should redo them.
