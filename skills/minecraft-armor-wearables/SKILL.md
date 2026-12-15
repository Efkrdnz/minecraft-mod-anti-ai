---
name: minecraft-armor-wearables
description: Use when a Minecraft mod adds or restyles anything the player wears - armor sets (layer_1/layer_2 textures, 3D GeckoLib or Blockbench armor), armor trims, dyeable armor, helmets, hats, capes, backpacks, rings, amulets, belts and other Curios / Trinkets / Accessories items, plus their inventory icons and tier progression - on Forge 1.20.1, NeoForge 1.21.1, Fabric 1.21.1 or nearby versions. Stops the photo-real, gradient-shaded, spiky AI armor look and keeps worn texture, icon and set identity consistent.
---

# Armor and wearables, the hand-made way

Armor is the content players look at most: on themselves in F5, on friends, in
screenshots and on the mod page. It is also where AI-made mods are easiest to spot.

## What AI-made armor looks like

1. **Photo-real metal**: airbrushed gradients, specular streaks, 40+ colors per
   face, "brushed steel" noise. On a 64x32 layer it turns into mush.
2. **Spiky everything**: horns, blades and spikes on every piece, cubes rotated
   22.5°, half-unit and quarter-unit boxes, wings on a tier-2 set.
3. **HD texels on a 1x body**: 128x128 or 256x256 armor textures on a 64x32 player,
   so the armor has 4x the detail of the skin under it.
4. **Icon and worn look don't match**: the item is a cyan glowing blade-helmet, the
   worn helmet is a gray box. Or icon and layer use different palettes.
5. **No set identity**: four pieces that could each belong to a different mod; tier 2
   is tier 1 hue-shifted to purple.
6. **Wrong UV**: helmet texture painted as if the head were a flat front, sides
   stretched, back left blank, face fully covered (the player loses their face).
7. **Glow and shimmer by code**: pulsing emissive overlays, a custom "enchanted"
   shine on top of the vanilla glint.
8. **Accessories as floating meshes**: a 3D ring hovering beside the hand, capes as
   flat planes with smooth shading, backpacks that don't follow sneaking.

## What hand-made armor does instead

- **Same texel density as the skin.** Layer textures are 64x32 (vanilla layout,
  `references/armor-layer-uv.md`). A 3D armor model uses 1 texture pixel per model
  unit, on the 16-units-per-block grid. If the player wears it, it is drawn at the
  skin's resolution.
- **Flat-ish metal in 3-5 hard shades**, hue-shifted (warm lights, cool darks), light
  from the top. One or two highlight pixels per face, not a shine streak. Plate
  seams and rivets as single dark or light pixels, placed on purpose.
- **Silhouette stays close to the body.** Vanilla armor adds 1 unit (outer layer)
  or 0.5 unit (leggings layer) all round and nothing else. A custom set may add a
  crest, pauldrons or a hood: at most 1-2 units past the vanilla armor box for
  normal tiers, 3-4 for one late-game "statement" piece. Spikes are a theme choice,
  not a default.
- **The face stays readable.** Vanilla helmets leave the face open (or show it
  through a visor). Cover it only when the set is meant to be faceless.
- **Icon = worn piece.** Same ramp, same hex codes, same signature detail, drawn
  from the front like vanilla icons. If the chestplate has a brass buckle, the icon
  has the same brass buckle.
- **A set has one motif** repeated across helmet, chest, legs, boots and their
  icons: a gem color, a stripe, a rivet pattern, a cloth color. That is what makes
  four items read as a set from 20 blocks away.
- **Tiers progress like vanilla**: leather → chain → iron → gold → diamond →
  netherite changes material and coverage, not the base shape. Next tier = new ramp
  + a bit more coverage (nose guard, pauldron, greaves) + the set motif gets bolder.
  Never "same texture, new hue".

## Reads at a distance

Armor is seen at 1x on a 2-block-tall player, often 10-30 blocks away. Plan for it:

- Squint test: at 1x the set should read as 2-3 value blocks (helmet, chest, legs).
  If it reads as one noisy smear, simplify.
- Strong value contrast between armor and the skin parts it leaves visible (face,
  hands), and between chest and legs, so the player's pose still reads.
- One accent color, a few pixels, in the same place on every piece.
- Check it on the default skins (Steve, Alex) and a dark skin; a helmet that only
  works over one skin is wrong.
- Look at it in-game in F5 and from below and behind, not only in a UV preview.

## How you (the AI) should make armor

1. **Write the plan**: theme, art style (see `minecraft-art-styles`), tier, the set
   motif, the 1-2 ramps with hex codes (shared by layer textures and icons),
   coverage per piece (what stays open).
2. **Pick the tech** (details per loader in `references/loader-notes.md`):
   - Plain vanilla model (best default, works with trims, skins, other mods):
     `<material>_layer_1.png` + `<material>_layer_2.png`, 64x32.
   - Custom 3D shape (crests, hoods, pauldrons): GeckoLib armor or a vanilla
     `HumanoidModel` subclass built in Blockbench. Box UV, whole-unit cubes, texture
     64x64 or 64x32, never HD.
   - Wearable that is not armor (ring, amulet, cape, backpack): Curios
     (Forge/NeoForge), Trinkets or Accessories (Fabric), with a renderer that follows
     the body part.
3. **Draw the textures as pixel grids** with `minecraft-pixel-art/scripts/pixelgrid.py`.
   Paint faces in the order front → sides → top → back, then the leg/boot rows.
   Use `references/armor-layer-uv.md` for which pixels land where.
4. **Draw the icons with the same palette lines** copied from the layer grid.
5. **Preview** both enlarged, then **lint**:
   `python minecraft-pixel-art/scripts/texture_lint.py <assets>/textures`.
6. **Check in-game** in F5, with and without a trim, on two skins.
7. **Be honest**: say which textures are AI-drawn placeholders that would gain from
   a pass in Aseprite / Blockbench.

## Trims, dye and glint

- **Trims (1.20+)**: if your armor uses the vanilla armor model, add it to the
  `minecraft:trimmable_armor` item tag and trims work on the body for free. Leave
  some calm, mid-value areas on chest and helmet so trim patterns stay readable;
  a busy layer texture fights every trim. A custom 3D (GeckoLib) model does not get
  vanilla trims: either leave it out of the tag or render trims yourself. Icons need
  trim overrides in the item model (`trim_type` predicate) to show the trim in the
  inventory. Custom trim patterns use only the gray key colors of
  `trim_palette.png`, or they won't be recolored.
- **Dyeable armor**: draw the dyed part as a light, gray-only ramp (it is
  multiplied by the dye color), and put buckles, metal and gems in an undyed
  `_overlay` layer, like leather. Test the darkest and lightest dye, not just red.
- **Glint**: enchanted armor already gets the vanilla glint. Don't add your own
  shimmer. Emissive parts (eyes, runes) go on a separate, small emissive layer, as
  sprite pixels, never a pulsing alpha.

## Wearables

- **Hats and helmets**: fit the 8x8x8 head; use the outer hat region (32,0) of the
  helmet layer for brims and hoods, like a skin's hat layer.
- **Capes**: 10x16x1 box at the skin's density, flat 2-3 shade cloth with one
  emblem. Use the vanilla cape motion; no smooth cloth physics.
- **Backpacks and quivers**: a box on the back (8-10 wide, 10-12 tall, 3-4 deep
  units), straps as 1-unit-wide strips over the shoulders. Follows body rotation and
  sneaking.
- **Rings, amulets, belts, charms**: tiny on the body (2-4 pixels), or not rendered
  at all. A ring is a 1-2 pixel band on the hand, an amulet a 2x3 pendant on the
  chest. Readability lives in the 16x16 icon, not in a 3D mesh.
- **Slot icons** (Curios / Trinkets / Accessories empty-slot icons): 16x16 flat
  gray silhouette; match the gray values of vanilla's empty armor slot icons.

## Art style variants

Each style has a different armor language. Summary here, full table with palettes
and do/don't in `references/style-variants.md`; base palettes and frames come from
`minecraft-art-styles`.

| Style | Armor reads as |
|---|---|
| vanilla-faithful | vanilla's own shapes and shading; a new ramp and one small signature detail |
| rustic | leather, padded cloth, riveted bronze/iron, rope and fur trim; warm, scuffed |
| arcane / runic | cloth robes over light plate, 1-3 px rune pixels, gem in the circlet or chest |
| tech / industrial | panels, bolts, hazard stripe or indicator pixel, visor; flat shading, no chrome |
| nature / organic | bark, leaves, shells, scales; layered shapes, organic edges, no neat plates |
| dark / eldritch | near-black hue-shifted purples/greens, bone and chitin, a few sick-glow pixels |

## Checklist (before calling a set done)

- [ ] Layer textures are 64x32 in the vanilla layout, or a 3D model at 1 px per unit.
- [ ] Every face is painted (sides and back too), face of the player stays readable.
- [ ] 3-5 shades per material ramp, hue-shifted, no gradients or noise; lint passes.
- [ ] Icons use the same hex codes and the same signature detail as the worn pieces.
- [ ] One set motif, visible on all four pieces and all four icons.
- [ ] Next tier changes ramp and coverage, not just hue.
- [ ] Silhouette within 1-2 units of the vanilla armor box (one statement piece aside).
- [ ] Reads as 2-3 value blocks at 1x from 20 blocks; tested on two skins in F5.
- [ ] Trims: in `trimmable_armor` (vanilla model) or left out on purpose (3D model).
- [ ] Dyeable: gray base + undyed overlay, tested with dark and light dyes.
- [ ] No custom shimmer or pulse on top of the enchant glint.
- [ ] Accessories follow body rotation and sneaking; rings/amulets stay tiny.
- [ ] Placeholders named as placeholders to the user.

## Files

- `references/armor-layer-uv.md`: pixel map of layer_1/layer_2 (64x32), which piece
  uses which region, inflation, face order, hat layer, trim texture layout.
- `references/loader-notes.md`: Forge 1.20.1, NeoForge 1.21.1, Fabric 1.21.1 (and
  1.21.2+ equipment assets): armor materials, custom models, GeckoLib, trims, dye,
  Curios / Trinkets / Accessories.
- `references/style-variants.md`: armor and wearables per art style.
- `examples/before-after.md`: AI version vs hand-made version, in words and grids.
- `examples/grids/`: bronze (tier 1) and cobalt (tier 2) helmet and chestplate icons,
  a full `bronze_layer_1` armor layer, and a back-slot icon. Rendered PNGs and
  previews in `examples/png/`; all pass `texture_lint.py`.
- `examples/preview/armor_before_after.png`: before/after mockup (typical AI armor vs
  this skill's set) drawn at game pixel scale, made by `examples/preview/make_preview.py`.
  The textures in `examples/preview/before/` are bad on purpose and fail the lint.
