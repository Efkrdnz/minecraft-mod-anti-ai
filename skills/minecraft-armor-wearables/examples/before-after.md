# Before / after: armor and wearables

## 1. "Make a cobalt armor set"

**AI version**
- `cobalt_layer_1.png` at 128x64, painted with a blue radial gradient and a white
  specular streak across the chest; 180 colors.
- GeckoLib model with 14 spikes, rotated 22.5° and 45°, cubes 0.25 units thick.
- Icons: four glowing cyan items on a dark outline; worn armor is a different,
  duller blue.
- Tier 2 "Void Cobalt" = the same textures hue-shifted to purple.
- Tooltip: "✦ Forged in the heart of a dying star ✦".

**Hand-made version**
- `cobalt_layer_1.png` / `_layer_2.png` at 64x32, vanilla model, 5-shade cobalt ramp
  (darks toward navy-purple, lights toward pale sky) + 2 brass accent shades.
- Set motif: a brass crest line on the helmet, brass belt buckle, brass rivets on
  boots. Same hex codes in the layers and in the four icons.
- Trimmable: in `minecraft:trimmable_armor`, chest center kept to 2 shades so trims read.
- Tier progression from bronze: new ramp, nose guard, pauldrons, motif appears.
- Name: "Cobalt Helmet". No lore line.

See `grids/bronze_helmet.grid` → `grids/cobalt_helmet.grid` and
`grids/bronze_chestplate.grid` → `grids/cobalt_chestplate.grid`: same base shape, the
tier shows through coverage and the accent, not a hue shift.

## 2. Worn helmet

**AI version**: head front fully covered with a metal plate and two glowing slits;
sides stretched from the front texture; back blank; hat layer filled with a second
copy of the helmet, so it sits 2 units off the head.

**Hand-made version** (`grids/bronze_layer_1.grid`): brow band wraps all four sides
at the same row, cheek guards sit on the side faces next to the front, the face stays
open, the back has the neck guard, the hat region is empty.

## 3. Accessories

**AI version**: a ring rendered as a spinning 3D torus next to the hand; an amulet
with a pulsing glow; a cape as a flat quad with smooth shading that clips through
the elytra; a backpack that floats when the player sneaks.

**Hand-made version**: ring = no on-body render (or a 1px band on the hand), the
16x16 icon does the work; amulet = 2x3 pendant on the chest; cape = 10x16x1 box,
2-3 shades, hidden under an elytra; backpack = box on the body part, using the
Curios/Trinkets "follow body" and sneak helpers.

## 4. Dyeable cloak

**AI version**: full-color texture tinted by the dye, so red dye gives a muddy brown;
the clasp gets tinted too.

**Hand-made version**: cloth drawn in a 4-step light gray ramp on the dyeable layer,
the metal clasp on an `_overlay` layer that keeps its own colors; checked with black
and white dye.
