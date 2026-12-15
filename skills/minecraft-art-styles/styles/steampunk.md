# Steampunk  (id: `steampunk`)

Brass pipes, copper flanges with green patina, bolted junction boxes and riveted iron plates.
Mechanical and a bit grimy. For contraptions, airships, steam power and clockwork.

## Fits
- Steam machines, boilers, pressure systems, clockwork automatons.
- Airships, diving suits, goggles-and-gears gadgets, Create-adjacent addons.
- Pressure / steam / fuel resources, heat-and-pressure dual gauges.
- Does NOT fit: clean modern or sci-fi tech (use `tech`) or plain medieval wood (use `rustic`).
- Does NOT fit: magic UIs that only want "gold" (use `celestial`).

## Palette
Brass shifts brown → warm yellow; copper shifts brown-red → orange; patina is a cool teal, the
contrast that keeps it from being one orange blob.

| Ramp | Colors | Used for |
|---|---|---|
| Brass | `#2a1a0c #6b4418 #a9722a #dcaa4c #f6dc94` | outline, shadow, brass, light, pipe highlight |
| Copper | `#7a3a1e #c06a3a` | flanges and end caps (shadow, lit) |
| Patina | `#3e7a6a #6cb49c` | verdigris spots, fluid, ready lamps |
| Iron | `#3a3633 #4e4844 #625a54` | plate seam, plate face, plate lit edge |
| Accent | `#b8322a` (needle red), `#efe3c2` (dial face) | gauges only |

Vanilla copper oxidizes in four stages; borrow their feel, not their pixels:
copper (orange `~#c06a3a`) → exposed (brown-pink `~#a17e68`) → weathered (green-grey
`~#6c9e72`) → oxidized (teal `~#52a385`). Use one patina pixel cluster per flange, more on old
or outdoor machines. Waxed versions look identical, so do not draw "wax".

Text on steampunk panels: label `0xE8C47A` (brass) with shadow on the iron face; numbers in
`0xEFE3C2`. Dark text does not read on the iron.

## Frame construction (panels, slots, buttons)
- The frame is a pipe: 6 px round tube (outline `#2a1a0c`, `#f6dc94` highlight row, `#dcaa4c`,
  `#a9722a`, `#6b4418`, outline) with 1 px transparent margin outside.
- One copper flange per 16 px edge tile, 4 px wide and 8 px tall (taller than the pipe), lit side
  `#c06a3a`, shadow `#7a3a1e`, one `#3e7a6a` patina pixel. Put flanges at different offsets on
  each edge (top 9, bottom 10, left 9, right 2) so they never line up.
- Corners: square brass junction boxes, 7x7, bevel lit top-left, with a 4x4 bolt head in the
  middle (outline ring + lit top-left pixel). Pipes enter them from two sides.
- Face: dark iron plates, 15x15 with a 1 px seam, lit top/left edge, four 2x2 brass rivets
  next to the seams so rivet pairs sit on both sides of every joint.
- Nine-slice border: 8 on every side. 1.20.2+: `{"gui":{"scaling":{"type":"nine_slice","width":32,"height":32,"border":8}}}`.
  Keep flanges away from the first 8 px of an edge tile so a cropped last tile shows no half flange.
- Slots: 18x18 raised brass bezel (lit top/left) around an iron well, four single brass rivets
  inside the corners. Ready frame: the bezel's glass lamps light verdigris green.

## Gauges and HUD language
- Default: a 48x7 glass tube in a brass casing with graduations every 4 px on the top rim and
  copper end caps with a brass bolt. Fill = verdigris-green pressure fluid with bubble pixels
  and a white glass glare streak; empty = dark glass with a dim glare.
- Dials: a 16x16 gauge with a red needle is a great second display (pressure, speed). Change
  the needle by swapping between 5-8 pre-drawn needle sprites, not by rotating a texture.
- Icon row alternative: 9x9 cogs, empty = cold iron cog.
- Overpressure: swap to a sprite with the needle in the red mark and a steam puff particle;
  shake the gauge by whole pixels for 2-3 frames at most.

## Icon language
- Mechanical, man-made shapes: cogs, dials, valves, pipes, rivets, levers. Hard corners with
  1 px rounding.
- Outline `#2a1a0c` for brass and copper, `#3a3633` for iron. Light top-left.
- Mix two metals in most icons (brass + copper, or brass + iron); add one patina pixel.
- 7-10 colors.

## Particle and effect language
- Steam puffs (8x8, 4 frames: jet → billow → splits and rises → wisps), cool greys, not white.
- Sparks from grinding (2-3 frame yellow streaks), oil drips (dark, fall), soot specks.
- Motion: steam rises fast then slows and spreads; sparks shoot and fall. Not full-bright
  except sparks.
- Sounds: `block.piston.extend` / `block.piston.contract` (pitch 0.6-0.9 for heavy machines),
  `block.fire.extinguish` and `block.lava.extinguish` for steam hiss, `block.copper.place`,
  `block.copper.hit`, `block.anvil.place` (low volume, for clanks), `block.chain.place`,
  `block.lever.click`, `block.iron_trapdoor.open`. On 1.21+: `block.copper_bulb.turn_on`,
  `block.crafter.craft`.

## Words
- Engineer's names: part + function. Numbers and units are fine; hype is not.
- Good: "Pressure Valve", "Brass Grapple", "Boiler Gauge".
- Bad: "Ultimate Steam-Powered Mega Cannon of Doom", "⚙ Clockwork Overdrive ⚙".

## Do / Don't
- Do: build frames out of objects (pipes, boxes, plates) instead of lines.
- Do: use the teal patina as the cool accent so warm brass has something to contrast with.
- Do: keep moving parts as frame-swapped sprites (needle, spinning cog in 4 frames).
- Don't: dark box with an orange border and a copper fill (the AI panel in brass colors).
- Don't: rotate textures by arbitrary angles (sub-pixel rotation blurs pixel art).
- Don't: sepia-tint everything; three metals with different hues read better.

## Assets in `assets/steampunk/`
- `panel.grid` 32x32 pipe frame, flanges, junction boxes, riveted plates (border 8).
- `bar.grid` 48x7 pressure tube, empty/full. `resource_icon.grid` 9x9 cog, full/half/empty.
- `slot.grid` 18x18 normal/ready. `ability_icon.grid` 16x16 pressure gauge on a pipe.
- `particle.grid` 8x8 steam puff, 4 frames.
(rendered previews in `assets/steampunk/png/`, see gallery)
