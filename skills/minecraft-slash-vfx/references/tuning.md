# Tuning

## A cut in numbers

`new Cut(outer, inner, span, turn, roll, lift, toLeft, delay, life, ramp, air)` in `SlashLook`.

| Value | Unit | Range | Effect |
|---|---|---|---|
| `outer` | texels | 24 to 48 | reach. 16 = 1 block. The hit test uses it too |
| `inner` | texels | 12 to `outer` - 10 | the band between them is the widest part of the stroke |
| `span` | degrees | 110 to 270 | how far round the body it goes |
| `turn` | degrees | -30 to 30 | moves the middle of the swing to the right (+) or left |
| `roll` | degrees | -60 to 60 | right end up (+). 0 is a level swing, which is a thin line in first person: use at least 12 |
| `lift` | degrees | 5 to 18 | tips the far side up, so attacker and followers see the face of the cut |
| `delay` | ticks | 0 to 3 | for the second and third cut |
| `life` | ticks | 7 to 18 | speed |
| `air` | ramp or `null` | | `null` for small marks |

| Weapon | outer, inner, span | roll, lift | life | sparks |
|---|---|---|---|---|
| Dagger | 28, 16, 170 | 28, 10 | 8 | 5 |
| Sword | 42, 19, 250 | 15, 11 | 12 | 12 |
| Katana | 46, 30, 230 | 22, 12 | 10 | 8 |
| Axe | 38, 13, 190 | 40, 12 | 13 | 14 |
| Greatsword | 48, 18, 268 | 12, 9 | 15 | 16 |

Only the sword row is drawn and looked at. Treat the others as starting points.

Over 48 the ring no longer fits the 116-texel frame of the fallback sheet: raise `CELL` in `scripts/slash_scene.py` and in `SlashEffect`.
A look with a longer life than before needs the same life in `VfxKind`.

## Uniforms of `slash_stroke`

In the JSON, F3+T reloads them: `Hot` 1 (0 for a dull weapon; the edge map still needs a value above 0, the three-tick flood one above 0.5),
`Shade` 1 (0 removes the dark inner row), `Eat` 1 (0.5 for a clean energy blade that leaves in larger pieces; it then vanishes at the end of its life).

## The maps

`assets/examplemod/textures/vfx/slash_maps.png`, 128 x 96, only the red channel counts:

| Rows | Map | Values |
|---|---|---|
| 0 to 23 | stroke | 0 empty, 40 dark, 80 body, 120 light, 160 hot |
| 24 to 47 | edge | above 0 = hot |
| 48 to 71 | noise | 1 dies first, 255 last. Must repeat from right to left |
| 72 to 95 | air | 0 empty, else its life |

x is the way along the swing: 0 tail, 127 head. The first row is the outer edge. Open it in a pixel editor and paint, or change the lists in
`scripts/draw_maps.py`: `DEPTH` is the outline of the brush, `EDGE` the hot part, `BRISTLES` the dark hairs.

Ideas that change the character without new code:
- **Teeth**: let the outline jump by 4 to 6 rows every 11 to 17 columns, unevenly. A saw blade or a beast.
- **Petals or feathers**: draw 5 to 7 overlapping shapes along the stroke, the biggest at two thirds.
- **Ink**: a blunt head, two drops cut off from the tail, `Hot` 0, dark ramp.
- **Twin edge**: a second hot strip along the inside for a double-bladed weapon.

## Colours

`slash_ramps.png`: rim, shade, body, light, hot, accent. Sparks and line have a row per ramp, written by `draw_maps.py` from the same list.
A new colour is a line in `RAMPS`, a name in `SlashLook.Ramp` at the same place, `python scripts/draw_maps.py`, then `bake`.
Keep the darkest step darker than grass and the hot step close to white, and shift the hue in between. The air stays `WIND` for clean weapons and `SOOT` for beasts.
