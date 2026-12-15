# Block palettes, wear and ruin, per art style

## Palette mixing: the 60/30/10 habit

Builders who make good structures use a few habits. Copy them.

- **Main block about 50-60%** of solid blocks (stone bricks, spruce planks).
- **2-4 variants about 30%**: the cracked, mossy, chiseled or cobbled versions,
  plus a close neighbor (andesite with stone, tuff with deepslate, stripped log
  with planks).
- **Accents under 10%**: a trim material (dark oak, polished blackstone,
  copper), a few lanterns, a banner, a pot.
- **Shape blocks for depth**: stairs upside down under roof edges and windows,
  slabs for half steps, walls and fences for thin posts, trapdoors as shutters
  and ledges, buttons as rivets or nails. A wall with no shape blocks looks flat
  even with a good palette.
- **Frame and fill**: logs or a darker stone at corners and floor lines, lighter
  fill between. One line of a different block at floor level gives scale.
- **Roof is not the wall**: different material, overhang by one block, stairs.
- **Ground transition**: coarse dirt, gravel, path blocks, moss and grass
  around the foot, so the building does not sit on perfect grass.

The lint flags a structure when one block is over 60% of solid blocks, or when
it has fewer than 3 different solid blocks.

## How things decay

Pick the story, then the damage:

| Story | Damage pattern | Processors |
|---|---|---|
| Abandoned (decades) | moss, cracks, missing glass, cobwebs in corners | `block_age` 0.3, rule stone → mossy/cracked 20-30%, rule glass → air 50% |
| Ruined (centuries) | top floors gone, walls stepped down, roots | collapsed piece variants + `block_rot` 0.8 on upper pieces only + `bury` |
| Burned | blackstone/coal blocks, missing wood, no roof | rule planks → air/coal 40%, `capped` campfire or fire few |
| Flooded | waterlogged lower part, sand/gravel floor, kelp | rule air → water at low y (location predicate), `liquid_settings` in 1.21.x |
| Overgrown | leaves through windows, vines, moss carpet | feature pieces with vines, rule cobble → mossy 40% |
| Still in use | clean, lit, beds, crops | no rot, light swaps only |

Decay should be **uneven**: more at the top and on the weather side, less near
the floor and inside. Do that with different processor lists on different
pieces (roof pieces rot more), not with one global value.

## Six art styles

`minecraft-art-styles` defines each style's look (palette, icons, UI). Here is
what each means for things in the world. Use one per mod.

### Vanilla-faithful
- **Palette**: vanilla blocks only, used the way vanilla structures use them:
  cobblestone + mossy cobble + oak logs; stone bricks + cracked + mossy;
  sandstone + cut + smooth.
- **Shapes**: vanilla scale (doors 2 high, rooms 5-7 wide), simple pitched roofs.
- **Decay**: `block_age` and a light `block_rot`, like trail ruins and ruined portals.
- **Ores**: one new ore that sits between existing ones in value and height;
  texture is gray stone with specks, 3-4 color ramp, no glow.
- **Loot**: vanilla items with a small chance of one mod item.
- **Biomes**: no new biomes, or one that could pass as vanilla (colors close to
  neighbors).
- **Names**: "Ruined Watchtower", "Hunter's Camp", "Tin Ore".

### Rustic
- **Palette**: spruce and dark oak, stripped logs, cobble, mud bricks, packed
  mud, hay, barrels, composters, wool carpet.
- **Shapes**: low, wide, heavy roofs, lean-tos, fences, smoke from campfires.
- **Decay**: wood → air and coarse dirt floors; overgrown farms.
- **Ores**: practical metals (tin, copper-like) near the surface, clay or peat
  `disk` features by water.
- **Loot**: food, tools, seeds, leather, a recipe or a map.
- **Biomes**: warm greens, brown water, light fog; foxes, sheep, rabbits.
- **Names**: "Woodcutter's Lodge", "Old Mill", "Peat".

### Arcane / runic
- **Palette**: polished deepslate, deepslate tiles, calcite, amethyst, chiseled
  variants as rune stones, purple or blue glass in a few places, soul lanterns.
- **Shapes**: circles of standing stones (not perfect: 5-7 stones, some fallen),
  narrow towers, a library room.
- **Decay**: missing stones, broken glass, amethyst clusters growing through.
- **Ores**: crystals as clusters on cave walls (like amethyst) rather than
  blocks in stone; a geode-type feature for the rare one, deep and uncommon.
- **Loot**: books (low level), lapis, a mod reagent, a page of lore, no gear sets.
- **Biomes**: cooler colors, slight purple fog, `ambient_sound` low hum, a
  particle in the air at low density.
- **Names**: "Standing Stones", "Scribe's Tower", "Rune Shard" (not "Arcane
  Sanctum of Eternity").

### Tech / industrial
- **Palette**: iron blocks sparingly, copper in all weathering stages (exposed,
  weathered, oxidized mixed), smooth stone, polished andesite, chains, iron bars,
  tuff bricks (1.21), cut copper stairs.
- **Shapes**: rectangular but broken by pipes (walls, chains), catwalks of
  trapdoors, tanks of glass.
- **Decay**: copper weathered unevenly (a `rule` swapping 30% to the next stage),
  rust colors, broken glass, flooded lower floors.
- **Ores**: bulk ores (lead, tin, bauxite) in large but low-value veins, some
  as surface `disk` or `ore` in clay; rare metals deep.
- **Loot**: parts, ingots in small stacks, a schematic item, redstone, no diamonds.
- **Biomes**: rarely new biomes; if so, gray-green grass, dull water.
- **Names**: "Abandoned Pump Station", "Mine Office", "Bauxite".

### Nature / organic
- **Palette**: moss, mud, rooted dirt, mangrove roots, logs with leaves, flowering
  azalea, stone with vines.
- **Shapes**: grown not built: hollow logs, root arches, nests, burrows. Use
  features (trees, boulders like the mossy rocks of old growth taiga, `random_patch`) more than NBT.
- **Decay**: does not decay, it grows: add leaves and vines with processors.
- **Ores**: few. Resources come from plants and drops. If an ore, an "earthy"
  one in dirt or clay with `tag_match` on dirt.
- **Loot**: seeds, saplings, honey, a rare plant item.
- **Biomes**: the main tool here. Strong grass and foliage colors that match the
  leaves, `grass_color_modifier` (`dark_forest`, `swamp`), birds as ambient,
  native mobs.
- **Names**: "Hollow Log", "Fern Hollow", "Mossy Boulder".

### Dark / eldritch
- **Palette**: deepslate, blackstone, basalt, sculk (sparingly), crying obsidian
  as an accent, soul sand, bone blocks, dark prismarine.
- **Shapes**: wrong but not random: an arch that does not lead anywhere, stairs
  into nothing, a room too tall. Keep them small and rare.
- **Decay**: sculk or a mod "corruption" block spreading from one point (a rule
  processor with a `location_predicate`, or features around the structure),
  not evenly.
- **Ores**: one deep, rare ore near lava or in the deep dark, with high
  `discard_chance_on_air_exposure` so it is found by digging, not seen.
- **Loot**: little, odd: a single item with a story, echo shards, a mod
  curse item. Danger first, reward second.
- **Biomes**: dark fog, desaturated colors, `mood_sound`, no friendly mobs, a
  slow ash or spore particle.
- **Names**: "Sunken Chapel", "The Hollow", "Gloomstone" (not "Abyssal Temple
  of the Void Lord").

## AI version vs hand-made, one line each
- AI: `stone_bricks` box 9x9x9, door centered. Hand: L-shaped, stone brick
  with cracked and mossy, cobble foundation, spruce roof with overhang, one
  corner fallen.
- AI: every copy identical. Hand: 2-3 piece variants and a processor list.
- AI: glowing purple "void" blocks for a dark theme. Hand: blackstone and
  deepslate, one soul lantern, darkness from the build.
