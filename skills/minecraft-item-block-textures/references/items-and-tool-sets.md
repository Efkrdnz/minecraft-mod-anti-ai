# Items: outlines, silhouettes, tool sets and tiers

## Outline rules

**Items get an outline. Blocks don't.**

- An item sits on any background: the hotbar, the dark inventory slot, a white
  wall in an item frame, the sky when dropped. A 1 px outline keeps it readable on
  all of them.
- **Color**: the darkest shade of the item's own ramp, usually darker than any
  shade inside. Dark brown for wood and bronze, dark navy for blue metals, dark
  green for leafy things. Never `#000000` (`texture_lint.py` flags it).
- **Thickness**: 1 px. On diagonals the outline is 8-connected: one pixel per row
  per side, so a diagonal edge is a clean staircase, not a 2 px thick wall. (An
  automatic "outline every empty 4-neighbour" pass gives the thick version.)
- **Selective outline** (optional, more hand-made): on the top-left side, where
  light hits, use a lighter outline color (the item's dark-mid shade) or break the
  outline for 1-2 px. Keep the full dark outline bottom-right.
- **Multi-material items** (sword with wooden grip): each part uses its own
  darkest shade as outline, or the whole item uses the darkest overall.
- Blocks: no outline. A dark rim on a block texture draws a grid on every wall.
  Only framed blocks (machines, chiseled, lamps) have a drawn border, and that
  border is a bevel (light top-left, dark bottom-right), not a black ring.
- Block items (the block in your hand / inventory) are rendered from the block
  model, so they get no outline either. Only flat "item/generated" items do.

## Silhouette at 1x

1. Draw the shape in one flat color, no shading.
2. Look at it at 1x and 2x (`pixelgrid.py --preview 2`) on dark gray and on white.
3. Ask: can you tell the item type without color? A sword, a pickaxe, an ingot, a
   gem, a scroll, a bottle?
4. Typical fixes: make the head of a tool bigger than feels right; leave 1 px of
   empty space between parts that touch (guard and blade, bottle and cork);
   remove details smaller than 2 px that only blur the edge.

Size habits from vanilla (habits, not copies):
- Tools and weapons run diagonally, bottom-left (handle) to top-right (head/tip).
- Most items use the middle 12-14 px; small items (nuggets, seeds) use 6-10 px.
- Leave a transparent margin of 1-2 px on most sides; nothing touches all 4 edges.

AI does: items centered and symmetric, filling the whole 16x16 square, tiny
details everywhere, tools held straight up.

## Tool and weapon sets (one family)

A set reads as one family when the **skeleton** is shared and only the material
changes. Decide the skeleton once per tool type for the whole mod:

- Blade/head angle and length (for example 45°, tip at the top-right corner).
- Handle length, width (1-2 px) and wood ramp.
- Where the guard/collar sits, and its shape.
- Pommel or handle-end shape.

Then every tier of that tool uses the same skeleton grid, with a different
material ramp on the head. In practice: copy the tier-1 `.grid`, change the palette
lines, then add the tier's upgrades (below). See `examples/grids/bronze_sword.grid`
and `examples/grids/cobalt_sword.grid`: same tip, angle, grip and pommel.

Across tool types (sword, pickaxe, axe, shovel, hoe) of one material:
- Same head ramp and same outline color.
- Same handle ramp and handle width.
- Same accent (if the material has a gem or a band, it appears on all of them in
  the same place relative to the handle).

AI does: each tool drawn from scratch with its own angle and colors; or a single
sprite tinted per tier.

## Tiers that progress visibly

The player must tell tier 1 from tier 3 in the hotbar at a glance. Change these, in
order of strength:

1. **Material ramp**: value and saturation go up with tier (dull bronze → bright
   steel → saturated cobalt → near-white with a colored core). Not just hue.
2. **One shape upgrade per tier, small**: a longer guard, a second guard prong, a
   pommel gem, a fuller line on the blade, a serrated edge pixel, a band on the
   handle. 1-4 pixels each.
3. **Accent color** for the top tier only (a gem pixel, a gold guard).
4. **Highlight count**: low tiers 1 highlight pixel, high tiers 2-3.

Don't: change the whole silhouette per tier (breaks the set), add glow/emissive
to every high-tier tool, add sparkle animation to everything above tier 2.

Armor icons follow the same rule: one icon skeleton per slot (helmet, chestplate,
leggings, boots), material swaps per tier, small trim upgrades.

## Item layers and tinting

- `layer0` base, `layer1` overlay in `item/generated`. Use a second layer for parts
  that are tinted in code (potion liquid, dyed leather) via an item color handler
  with `tintindex`.
- Draw the tinted layer in grays (light to dark) so the tint multiplies cleanly;
  keep the untinted parts (cork, glass rim, buckle) in `layer0`.
- Tinted layers are for variants that really differ by color (dyes, potions). Do
  not use tinting to make "new" items out of one gray sprite.

## Handheld vs generated

- `item/handheld`: tools and weapons (rotated in hand like vanilla tools).
- `item/generated`: everything else (ingots, gems, food, materials).
- A sword drawn on `item/generated` is held flat like a stick: a common AI miss.

Templates: `references/models-and-blockstates.md`.
