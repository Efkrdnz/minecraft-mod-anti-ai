# Examples

Hand-written pixel grids for `../minecraft-pixel-art/scripts/pixelgrid.py`. Each file's
header says where the sprite goes, its size and pitch, and what each frame is for.
`png/` holds each grid rendered as a vertical strip (`<name>.png`, frames top to
bottom) and a 12x preview (`<name>_preview.png`, frames side by side).

| Grid | Pattern | Style | Size | Frames |
|---|---|---|---|---|
| `orb_row_eldritch` | icon row | dark/eldritch | 9x9 | full, half, empty |
| `gauge_cell_rustic` | segmented gauge cell | rustic | 7x9 | full, empty |
| `tube_tech` | thin bar, 4 cells | tech/industrial | 33x5 | empty, full |
| `vial_nature` | vertical vial | nature/organic | 9x16 | empty, full |
| `cooldown_hourglass` | stepped cooldown | vanilla-faithful | 7x8 | 100%, 75%, 50%, 25%, ready |
| `combo_pip_arcane` | combo / charge pip | arcane/runic | 5x5 | lit, unlit |
| `crosshair_pills` | crosshair-side charge | vanilla-faithful | 21x9 | 0, 1/3, 2/3, full |
| `target_marker` | in-world marker | vanilla-faithful | 7x7 | up, down |

`preview/before_after.png` (with `before.png`, `after.png`): one game screen with a
typical AI HUD and the same information done with these patterns. It is a mockup
drawn at GUI scale 3, not an in-game screenshot; world, mob, hotbar, hearts, food and
font are stand-ins, and it mixes example sprites from several styles.

Render as GUI sprites (one PNG per frame, 1.20.2+ sprite folder):
```bash
python ../../minecraft-pixel-art/scripts/pixelgrid.py grids/orb_row_eldritch.grid \
  -o <mod>/src/main/resources/assets/<modid>/textures/gui/sprites/hud/soul
# -> soul_0.png (full), soul_1.png (half), soul_2.png (empty); rename to taste
```
For 1.20.1, render with `--strip` and copy the frames into your `textures/gui/hud.png`
sheet at the UVs your code uses. The marker is a world texture: `--strip` into
`textures/misc/`.

Check (all 22 frames pass with 0 warnings when placed under `textures/gui/`):
```bash
python ../../minecraft-pixel-art/scripts/texture_lint.py <assets>/textures/gui --strict
```
These are examples and starting points. Recolor them to your mod's ramp with care
(keep the hue shift) or redraw them; tell the user they are AI-drawn placeholders.
