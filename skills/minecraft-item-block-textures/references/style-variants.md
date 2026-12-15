# Item and block textures per art style

The full style sheets (palettes, GUI frames, particles, words) live in the
`minecraft-art-styles` skill. This file only says what each style changes on items
and blocks. Pick one style per mod (or per clearly separate content group) and keep
it across every texture.

## Vanilla-faithful

- Items: vanilla ramp lengths (4-5 shades), one highlight pixel, simple shapes, the
  diagonal tool skeleton.
- Blocks: soft lumps, low contrast, no borders on natural blocks, bevel borders only
  where vanilla uses them (storage blocks, chiseled).
- Ores: base stone and deepslate drawn to match vanilla's value; clusters only.
- Animation: rare; vanilla-like timings (`frametime` 1-3 for flicker, 6-10 for
  a glow).
- Avoid: borders on everything, saturated "modded" colors.

## Rustic wood-and-iron

- Materials: warm woods, dark iron, leather, rope, a little brass (ramps in
  `references/materials.md`; give the iron's lights a slightly warmer tint).
- Items: dark brown-black outlines; iron bands and rivets as 1 px dots in the
  lightest iron shade; edges worn (a light pixel on the top-left corner of a band).
- Blocks: planks with iron straps across them; crates with a frame and a cross
  brace; worn corners (1-2 px missing or darker); stone with mortar that is warm
  gray, not blue.
- Tiers: wood → iron-bound → brass-fitted.
- Avoid: rust as orange noise; every texture getting rivets.

## Arcane / runic

- Materials: cool stones and dark woods, plus **one** glow hue for the whole mod
  (teal, violet or gold), used only on runes, cores and tips.
- Items: staffs and wands with a gem or crystal head (facets, small core),
  runes as 1 px lines on handles; outlines in the dark of the main material, not
  the glow color.
- Blocks: carved runes with a groove shadow on the upper-left side of each stroke
  (`examples/grids/rune_stone.grid`); framed faces are fine; slow 3-4 frame glow on
  the rune pixels only, plus a light level or an emissive layer.
- Avoid: glowing everything, purple-on-purple, star sparkles, runes copied from
  real alphabets letter by letter (design glyphs from straight strokes).

## Tech / industrial

- Materials: painted steel (one paint color plus steel ramp), copper pipes, rubber
  black-browns, glass.
- Items: hard straight edges, flat planes, a 1-2 px status light (green/amber/red),
  screws as 1 px dark dots with a light pixel above.
- Blocks: panels with a 1-2 px bevel border (`tile_check.py --framed`), grilles
  (alternating 1 px light and dark lines), vents, hazard stripes only on a narrow
  band. Machine fronts animated by 2-4 frames (a fan, a light, a gauge needle).
- Tiers: steel → reinforced (extra plate, more bolts) → advanced (paint color +
  light strip).
- Avoid: neon cyan outlines, circuit-board noise, gradient metal, glowing grids.

## Nature / organic

- Materials: bark, leaves, moss, mushroom caps, petals, vines; ramps lean green and
  warm, shadows lean blue-green.
- Items: irregular outlines (a broken edge, a leaf sticking out); no straight edges
  longer than 3-4 px; seeds, petals and berries as clusters.
- Blocks: moss creeping over stone from the top (uneven lower edge), roots
  crossing the tile edge so they wrap, leaf blocks as cutout clumps with holes.
  Random variants work well here (organic textures tolerate rotation if lit evenly).
- Avoid: single-pixel grass noise, perfect circles, flowers made with radial math.

## Dark / eldritch

- Materials: desaturated purples and blue-grays, bone and teeth off-whites, dark
  flesh reds, one sickly accent (acid green or pale cyan).
- Items: asymmetric silhouettes (a hook, an extra prong), bone parts, a single eye
  or vein pixel line; outlines very dark but still tinted, not black.
- Blocks: veins as 1 px branching lines that wrap across the tile edge; flesh-stone
  mixes as clusters; a slow pulse by frames (`frames` with a long hold, then 2 short
  frames), never a sine pulse.
- Avoid: pure black textures (they become holes in the world), blood-red neon,
  skulls on everything, heavy animation on common blocks.
