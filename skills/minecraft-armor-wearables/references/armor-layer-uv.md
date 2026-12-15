# Armor layer textures: where every pixel goes

Vanilla armor (and any modded armor that uses the vanilla armor model) is drawn from
two 64x32 textures per material. The layout is the old 64x32 player-skin layout.

| File | Used by | Model inflation |
|---|---|---|
| `<material>_layer_1.png` | helmet (head + hat), chestplate (body + both arms), boots (both legs) | +1.0 unit on every side |
| `<material>_layer_2.png` | leggings (body + both legs) | +0.5 unit on every side |

Paths: 1.20.1 and 1.21.1 use `assets/<ns>/textures/models/armor/<name>_layer_1.png`.
1.21.2+ moved them (see `loader-notes.md`), but the 64x32 layout is the same.

Because layer_1 is inflated by 1 unit, each armor texel is drawn a little larger than
a skin texel (the 8-pixel head face covers 10 units). That is fine and is why armor
must stay at 64x32: going higher makes the armor look sharper than the body.

## Map

One character = 2x2 pixels. Lowercase = top/bottom faces, uppercase = the four side
faces. `h`/`H` head, `o`/`O` hat (outer helmet layer), `b`/`B` body, `a`/`A` arm,
`l`/`L` leg, `.` unused.

```
x: 0       16      32      48     64
   ....hhhhhhhh........oooooooo....   y 0
   ....hhhhhhhh........oooooooo....
   ....hhhhhhhh........oooooooo....
   ....hhhhhhhh........oooooooo....
   HHHHHHHHHHHHHHHHOOOOOOOOOOOOOOOO   y 8
   HHHHHHHHHHHHHHHHOOOOOOOOOOOOOOOO
   HHHHHHHHHHHHHHHHOOOOOOOOOOOOOOOO
   HHHHHHHHHHHHHHHHOOOOOOOOOOOOOOOO
   ..llll....bbbbbbbb....aaaa......   y 16
   ..llll....bbbbbbbb....aaaa......
   LLLLLLLLBBBBBBBBBBBBAAAAAAAA....   y 20
   LLLLLLLLBBBBBBBBBBBBAAAAAAAA....
   LLLLLLLLBBBBBBBBBBBBAAAAAAAA....
   LLLLLLLLBBBBBBBBBBBBAAAAAAAA....
   LLLLLLLLBBBBBBBBBBBBAAAAAAAA....
   LLLLLLLLBBBBBBBBBBBBAAAAAAAA....   y 30
```

Exact rectangles (x, y, w, h):

| Part | top | bottom | right/outer side | front | left/inner side | back |
|---|---|---|---|---|---|---|
| Head (box 8x8x8 at 0,0) | 8,0,8,8 | 16,0,8,8 | 0,8,8,8 | 8,8,8,8 | 16,8,8,8 | 24,8,8,8 |
| Hat (box at 32,0) | 40,0,8,8 | 48,0,8,8 | 32,8,8,8 | 40,8,8,8 | 48,8,8,8 | 56,8,8,8 |
| Body (box 8x12x4 at 16,16) | 20,16,8,4 | 28,16,8,4 | 16,20,4,12 | 20,20,8,12 | 28,20,4,12 | 32,20,8,12 |
| Arm (box 4x12x4 at 40,16) | 44,16,4,4 | 48,16,4,4 | 40,20,4,12 | 44,20,4,12 | 48,20,4,12 | 52,20,4,12 |
| Leg (box 4x12x4 at 0,16) | 4,16,4,4 | 8,16,4,4 | 0,20,4,12 | 4,20,4,12 | 8,20,4,12 | 12,20,4,12 |

- The four side faces of a box sit in a strip: **side, front, other side, back**. So
  the right edge of the first side face touches the left edge of the front face.
  Put cheek guards next to the front, neck guards next to the back.
- **One arm and one leg region serve both limbs**: the left arm/leg is the right one
  mirrored. Asymmetric armor (one pauldron) needs a custom model.
- **Bottom faces** are seen from below (looking up a ladder, a player jumping). Fill
  body and boot bottoms with a dark shade; leave the head bottom empty.
- **Hat region** (32..63, 0..15) is the outer helmet layer, inflated further. Use it
  for brims, hoods, plumes and crests sticking out. Most vanilla helmets leave it
  empty; don't fill it by default, because it hides the skin's own hat layer.
- **Columns 56..63, rows 16..31** are unused.

## Which rows each piece usually covers

Layer_1:
- Helmet: head top fully, sides about rows 0-5 plus a cheek strip near the front
  and a neck strip near the back, front only the brow (rows 0-2) and the cheek edges.
  The middle of the front face stays transparent so the player's face shows.
- Chestplate: body front/back/sides nearly full height, body top (shoulders) full,
  arms rows 0-7 (shoulder and upper arm), arm tops full.
- Boots: leg faces rows 7-11 (lowest 5 pixels), leg bottom (the sole) full.

Layer_2:
- Leggings: body faces lowest 3-5 rows (belt and hips), legs rows 0-8 or so, leaving
  the boot area to the boots. Leg tops empty.

Keep the boots' top rows and the leggings' bottom rows overlapping by one pixel row
in value and color, so the leg doesn't show a gap or a hard seam.

## Painting order that works

1. Front faces (head front, body front, leg front): they define the set.
2. Side faces, continuing every horizontal band (brow, belt, plate seam) from the
   front so it wraps round the box.
3. Tops: lightest, they catch the top light.
4. Backs: simpler than fronts, same bands.
5. Bottoms: one dark shade.

## Trim textures (1.20+)

Trim patterns are separate 64x32 textures in the same layout:
`textures/trims/models/armor/<pattern>.png` (layer_1 pieces) and
`<pattern>_leggings.png` (layer_2). They are grayscale, using only the key colors of
`textures/trims/color_palettes/trim_palette.png`; the game swaps those keys for each
trim material's palette. Your armor layer is drawn under them, so:

- keep busy detail away from where most trims sit (chest center, helmet sides, leg
  fronts), or at least keep that area to one or two shades;
- don't use a trim-material color (gold, emerald, redstone red) as your set's only
  accent, or a trimmed piece loses its identity.

## Capes and elytra (for reference)

- Player cape: 64x32 texture, a 10x16x1 box at (0,0): front face at 1,1 (10x16),
  back face at 12,1, edges 1 pixel wide. Same density as the skin.
- Elytra: its own 64x32 texture; wings drawn as 10x20x2 boxes starting at 22,0.
