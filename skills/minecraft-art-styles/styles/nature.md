# Organic / druidic  (id: `nature`)

Bark branches wrapped in vine, leaves breaking the frame's edge, moss hanging onto a pale sage face. Grown, not built: nothing is perfectly straight or symmetric.

## Fits
- Druids, herbalism, plants, gardens, tree spirits, forest biomes.
- Growth and seasons mechanics, beasts and companions.
- Alchemy that uses plants (seeds, sap, spores).
- Does NOT fit: industrial or arcane-precise themes.
- Does NOT fit: dark horror nature (rot, fungus horror); use `eldritch` colors there.

## Palette
Bark goes red-brown in the darks; leaves go blue-green in the shadow and yellow-green in the light. Pink blossom is the only extra accent.

| Ramp | Colors | Used for |
|---|---|---|
| Bark | `#1e170c #3d2a1a #5e4128 #84603a` | outline, grooves and shadow, bark, lit bark (top/left) |
| Leaf | `#1f3a14 #3c6a22 #6a9a2e #a8cc4a` | leaf outline, vine and shadow side, lit side and moss, vein highlight |
| Face | `#8a9a58 #aab873` | sprouts and shadow, pale sage face |
| Dry / accent | `#3d2a1a #6a5434 #7a6a3a #a89458`; blossom `#f0b8d0` | withered leaves and empty states; 1 px flowers on "ready" |

Text on the sage face: `0x26351A` (deep green), no shadow. HUD: white with shadow.

## Frame construction (panels, slots, buttons)
- Outline: 1 px `#1e170c`, but leaves break it: at each corner a leaf lies over the joint and its tip replaces the outline (the silhouette is not a rectangle).
- Branches: 5 px deep, bark grooves as 2-3 px dark dashes. Top and left branches get a lit row/column.
- A vine winds over every branch as a 1 px wave (period 8) with a leaf poking out every 16 px. Moss tufts hang 1 px onto the face under the top branch; grass blades grow up from the bottom branch through its outline.
- Corners: one leaf each (7x7 lens, lit side up-right, vein highlight), mirrored per corner with the lit side kept on top.
- Face: pale sage `#aab873` with tiny 3 px sprouts, two per 16x16 (tiles). No grass noise.
- Nine-slice border: 8 on every side. 1.20.2+: `{"gui":{"scaling":{"type":"nine_slice","width":32,"height":32,"border":8}}}`; 1.20.1: `blitNineSliced` with 8.
- Slots: 18x18 sunken twig rim on dark soil, two grass blades in the bottom corners.
- Buttons: bark face with the lit top-left; hover grows one leaf pixel at the top-right corner, pressed reverses the bevel.
- Large screens: split areas with a twig, not a straight 1 px line; its knots break the line every 10-14 px.

## Gauges and HUD language
- Default: no box. The bar is a vine stalk (48x7) with leaves alternating up and down every 6 px. Empty = the same vine dried brown; full = green. Cropping the full sprite reads as the vine greening from the root.
- Icon row: 9x9 leaves (green / left half green / dried brown), spaced 8 px.
- Low: the last green leaf swaps to a 2-frame "wilting" sprite (tip droops 1 px). Regen: a 1 px bud appears on the next leaf for 2 ticks before it turns green. No pulsing.
- Sits in the right stack above hunger (life-like resources) or as a thin vine under the hotbar.
- Cooldown: a seed in the slot sprouts over 4 sprite steps; the ability is ready when the leaf opens.

## Icon language
- Living shapes: leaves are pointed lenses, stems bend, nothing is centered and mirrored.
- Leaf outline dark green `#1f3a14`, soil and wood outline dark brown. Lit side up and to the left, vein as a lighter line.
- 6-9 colors; one pink pixel at most for a flower.
- Seasons or growth stages: the same silhouette in 3-4 color sets (green, flowering, gold, bare), not 4 different shapes.

## Particle and effect language
- Falling leaves (tumble: small, full, edge-on, scrap), pollen dots, seed fluff that drifts up, petals. 8x8, 4 frames.
- Not full-bright (except glowing spores at night). Slow fall with sideways drift, lifetime 20-40 ticks, 3-8 particles.
- Sounds: `block.grass.break` / `block.grass.place` for UI and casting, `item.bone_meal.use` (1.0-1.3) for growth, `block.azalea_leaves.place` and `block.cherry_leaves.place` (1.20+) for leaf bursts, `block.moss.place` for roots and moss, `block.sweet_berry_bush.pick_berries` for gathering, `block.big_dripleaf.tilt_down` for a stagger effect.
- Roots and vines that rise from the ground are block-display or model parts that grow in 3-4 steps, not particle lines.

## Words
- Plant and craft words a gardener would use.
- Good: "Sprout", "Rootbind", "Mossy Satchel".
- Bad (AI-ish): "Verdant Fury of Gaia", "Nature's Eternal Embrace".

## Do / Don't
- Do: let leaves and grass break the frame's outline.
- Do: use a dried/withered version for empty states instead of gray.
- Do: keep vines thin (1 px) and wavy in steps, never a smooth curve.
- Don't: green box with a glowing green border and a green gradient bar.
- Don't: hundreds of `HAPPY_VILLAGER` particles in a circle.
- Don't: leaf textures from noise, or every leaf the same mirrored shape.

## Assets in `assets/nature/`
`panel.grid` (vine-wrapped branches, corner leaves, moss, sage face, nine-slice 8), `bar.grid` (vine stalk dry / green), `resource_icon.grid` (leaf green/half/dried), `slot.grid` (twig rim / blossoms), `ability_icon.grid` (Sprout: sapling in soil), `particle.grid` (falling leaf).
(rendered previews in `assets/nature/png/`, see gallery)
