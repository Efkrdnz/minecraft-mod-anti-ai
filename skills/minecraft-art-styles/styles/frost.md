# Frost  (id: `frost`)

Cold, quiet and sharp: a thin pale-steel frame with snow heaped on top, ice crystals
growing out of the corners, packed-ice glass behind. For ice magic, winter and northern mods.

## Fits
- Ice and snow magic, cryomancers, frost giants, blizzard events.
- Winter biomes, northern/viking-adjacent settlements (pair with `rustic` wood for halls).
- Temperature / body-heat systems, freezing meters, cold-resistance gear.
- Does NOT fit: generic "mana blue" UI with nothing cold about it (use `arcane`).
- Does NOT fit: water / ocean mods (snow caps and rime make no sense underwater).

## Palette
Darks lean navy/indigo, lights lean toward a warm white. Steel and ice share the navy outline.

| Ramp | Colors | Used for |
|---|---|---|
| Steel | `#16213f #3b4a66 #6b7b96 #a3b2c8` | outline, frame shadow, frame, lit frame row |
| Ice | `#2b5c9e #4f8fd0 #8cc8ee #c4e2f5` | ice outline, ice body, rime and streaks, packed-ice face |
| Snow | `#7d9cc4 #b4cde4 #f4fbff` | snow outline, snow shadow, snow / glint |
| Accent | `#f4fbff` | 1-2 glint pixels on steel and crystal tips |

Text on frost panels: the face is light, so labels are dark: `0x1E3358`, no shadow (like vanilla
`0x404040` on the inventory). Values can use `0x2B5C9E`. White text with shadow is unreadable here.

## Frame construction (panels, slots, buttons)
- Outline `#16213f`, solid. Steel frame is thin: 4 px (outline, lit `#a3b2c8`, `#6b7b96`, outline)
  on the top and left; outline, `#6b7b96`, `#3b4a66`, outline on the bottom and right.
- Inside the steel: a 1 px rime line `#8cc8ee` with an occasional `#4f8fd0` drip, then 3 px of
  face inside the border. The thin frame plus face margin is what makes it look cold and light.
- Top edge only: snow heaped 3 px high on the steel, two humps of different widths per 16 px
  (outline `#7d9cc4`, `#f4fbff`, shadow `#b4cde4` on the right side of each hump).
- Corners: top-left grows a diagonal ice shard (outline `#2b5c9e`, `#8cc8ee` lit side,
  `#4f8fd0` shadow side, `#f4fbff` tip) that breaks through the steel corner. One frost bloom
  on the inside of the bottom-left. The other corners stay plain: asymmetry on purpose.
- Face: packed ice `#c4e2f5` with 3-5 px diagonal streaks of `#8cc8ee`, one `#f4fbff` pixel at
  the start of some streaks. 2-3 streaks per 16x16 tile, broken, never a ruled pattern.
- Nine-slice border: 8 on every side. 1.20.2+: `{"gui":{"scaling":{"type":"nine_slice","width":32,"height":32,"border":8}}}`.
- Slots: 18x18 steel well (`#3b4a66` center, dark top/left, lit bottom/right) with a 3-pixel
  rime crystal in the top-left. Ready frame: the rim frosts over (`#4f8fd0`/`#8cc8ee`/`#f4fbff`).

## Gauges and HUD language
- Default: a 48x7 steel tube with chamfered (45-degree) ends. Ice fill is split by diagonal
  fracture lines every 8 px, with two `#f4fbff` glint pixels right after each fracture.
- Empty = dark frosted glass (`#16213f` top row, `#3b4a66` body, a few `#6b7b96` frost specks).
- Icon row alternative: 9x9 snowflakes; empty = the same flake in steel greys.
- Freezing / low: add rime pixels to the casing frame (sprite swap), or crack the fill sprite.
- Temperature meters read left (cold) to right (warm) or as a vertical tube; never a smooth
  blue-to-red gradient.

## Icon language
- Crystalline: straight edges, 45-degree facets, points. Each crystal has a lit left facet
  (`#8cc8ee`/`#f4fbff`) and a shadow right facet (`#4f8fd0`), outlined in `#2b5c9e`.
- Snow is soft and lumpy (rounded humps) to contrast with the ice. Use both in one icon.
- 5-8 colors per icon. Snowflakes may be thin (1 px arms) at 9x9; give tips the darker ice.

## Particle and effect language
- Snowflake shards (8x8, 4 frames: seed → full flake → arms snap off → last specks).
- Ice chips that fall and bounce once, frost breath puffs (2-3 frames), rime decals on blocks.
- Motion: flakes fall slowly with sideways drift (0.01-0.02 blocks/tick), shards burst out and
  drop. Not full-bright: ice is lit by the world.
- Sounds: `block.glass.break` (pitch 1.4-1.8 for shards), `block.powder_snow.step`,
  `block.powder_snow.break`, `entity.player.hurt_freeze`, `block.amethyst_block.chime`
  (pitch 1.2-1.6 for crystal growth), `entity.snow_golem.shoot`, `block.snow.break`.

## Words
- Plain cold nouns and verbs: what freezes, what breaks.
- Good: "Rime Lance", "Frost Spike", "Packed Ice Ward".
- Bad: "Glacial Annihilation of the Eternal Winter", "❄ Absolute Zero Frostbite ❄".

## Do / Don't
- Do: keep the face light and the frame thin; cold reads as pale, not dark blue.
- Do: mix soft snow shapes with hard ice shapes.
- Do: put frost on one or two corners only, like it actually grew there.
- Don't: dark navy box with a cyan 1 px border and a cyan fill (the AI panel in ice colors).
- Don't: glow, bloom, white sine pulse, or a ring of `SNOWFLAKE` particles from `cos/sin`.
- Don't: tint vanilla ice/packed ice and call it a frame.

## Assets in `assets/frost/`
- `panel.grid` 32x32 steel frame, snow cap, ice shard corner, packed-ice face (border 8).
- `bar.grid` 48x7 fractured ice gauge, empty/full. `resource_icon.grid` 9x9 snowflake, full/half/empty.
- `slot.grid` 18x18 normal/ready. `ability_icon.grid` 16x16 ice spikes from a snow drift.
- `particle.grid` 8x8 snowflake, 4 frames.
(rendered previews in `assets/frost/png/`, see gallery)
