---
name: minecraft-worldgen-structures
description: Use when a Minecraft mod (Forge, NeoForge, Fabric, MCreator; 1.20.1, 1.21.x) adds anything that generates in the world - structures (jigsaw, template pools, structure sets, processor lists, structure NBT), custom ores and their configured/placed features, surface decorations, biome modifiers, custom biomes, dimensions and dimension types, or chest/archaeology loot for those places. Stops the AI look (perfect one-block boxes, floating or buried buildings, structures every 200 blocks, glowing ore everywhere, diamond chests, "Ancient Temple") and gives version and loader notes.
---

# World generation that looks like it belongs

## Why AI worldgen is easy to spot

Ask a model for "a ruined tower" or "a new ore" and you usually get:

- a **perfect, symmetric box of one block** (all stone bricks, all cobblestone),
  hollow, with a door hole in the middle of one wall;
- placed with no terrain adaptation, so it **floats on a hillside or is cut in
  half by a cliff**, and its saved air carves a cube into the hill;
- a structure set with `spacing: 8, separation: 4`, so **one every few chunks**;
- an ore with `count: 40, size: 12` over the whole height, **visible in every
  cave wall**, often with a bright emissive texture;
- a chest with **diamonds, netherite and an enchanted golden apple** in a
  shack two minutes from spawn;
- names like "Ancient Temple of Shadows", "Mystic Ore", "Ethereal Biome".

Hand-made mods do the opposite: mixed palettes with stairs and slabs for depth,
weathering and missing blocks, foundations that reach the ground, rare and
reasoned placement, ore that hides like vanilla ore, and loot that fits the
people who lived there. Players should find a structure and think "someone
lived here", not "a script placed this".

## Rules

### Must
- **Mix the palette.** No single block should be more than about 60% of a
  structure's solid blocks. Main block + 2-4 variants (cracked, mossy, cobbled,
  a second wood) + stairs/slabs/walls/trapdoors for edges and depth.
  See `references/palettes-and-ruin.md`.
- **Break the symmetry.** Different window heights, one corner collapsed, an
  extension on one side, a lean-to, a path that bends. Vanilla villages and
  outposts are asymmetric on purpose.
- **Fit the terrain.** Set `terrain_adaptation` (`beard_thin` for most surface
  buildings, `beard_box` for heavy ones, `bury` for half-buried ruins,
  `encapsulate` in 1.21.x for fully underground rooms). Save templates with
  `structure_void` where the terrain should stay, not air. Give buildings a
  foundation that goes down 2-4 blocks. Use `terrain_matching` projection only
  for paths and flat decoration pieces. See `references/structures-jigsaw.md`.
- **Weather it with processors, not by hand-deleting blocks in every copy.**
  `rule` processors swap a share of blocks for cracked/mossy variants,
  `block_rot` removes some, `block_age` mosses stone, `gravity` drops path
  pieces onto the ground. One processor list per structure family.
- **Make it rare and reasoned.** Use structure sets with real spacing (vanilla
  overworld structures sit between 20 and 80 chunks of spacing), a unique
  `salt`, biome tags that match the story, and exclusion zones around villages
  where it would clash.
- **Ores like vanilla ores.** A believable vein size (vanilla: 4-17), a height
  band with a peak (`trapezoid`), `discard_chance_on_air_exposure` for rare
  ores so they hide behind cave walls, both stone and deepslate variants,
  `in_square` in the placement so veins spread across the chunk, and a texture
  that reads like vanilla ore (specks in stone, not a glowing block).
  See `references/ores-and-features.md`.
- **Loot fits the place and the distance from spawn.** A shepherd's hut has
  wool, bread and shears. Treasure belongs deep, guarded, or far.
  See `references/loot.md`.
- **Biomes get an identity, not just a color.** Sky, fog, water, grass and
  foliage colors that agree with each other, a sound, one or two native mobs,
  and decoration features. See `references/biomes-and-dimensions.md`.
- **Plain names**, like vanilla: "Ruined Watchtower", "Tin Ore", "Ashen Wood".
  (Voice rules: `minecraft-content-voice`.)
- **Copy vanilla JSON of the same version** as your starting point (from the
  generated data in the client jar, or a vanilla data pack dump) instead of
  writing it from memory. Field names and folder names changed between 1.20.1
  and 1.21.1. See `references/version-differences.md`.

### Must not
- No single-block, axis-aligned, perfectly symmetric boxes as final structures.
- No structures that float, sit in a crater of their own air, or cut through
  hills with sharp walls.
- No `spacing` under ~16 chunks for anything bigger than a decoration, and never
  `separation >= spacing` (the game rejects it).
- No reused or zero `salt` (sets with the same salt and spacing land on top of
  each other).
- No ore spread evenly from bedrock to build limit, no emissive or glowing ore
  textures by default, no ore that is common AND valuable.
- No endgame loot (netherite, elytra, totems, enchanted golden apples, high-level
  books) in common surface structures.
- No generic "ancient / mystic / forgotten / temple of X" naming.

## Art style variants

The same structure changes with the mod's art style. `minecraft-art-styles`
defines the styles; `references/palettes-and-ruin.md` has a table per style
(vanilla-faithful, rustic, arcane/runic, tech/industrial, nature/organic,
dark/eldritch) with block palettes, how it decays, ore look, loot flavor and
biome colors. Pick one style per mod and stay in it.

## Procedure

1. **Decide the story**: who built it, when, why it is here, how it ended.
   This picks the biome tags, palette, damage and loot.
2. **Build in game** (or sketch with the user), with a mixed palette and a
   foundation. Save pieces with structure blocks; use `structure_void` around
   the outside. Keep pieces small (one room, one tower top) for jigsaw variety.
3. **Write the data**: structure, structure set, template pools, processor
   list, loot table, biome tag. Start from `examples/ruined_watchtower/`.
4. **Ores / features / biome changes**: configured feature + placed feature +
   biome modifier (Forge/NeoForge JSON, Fabric API code).
5. **Lint**: `python scripts/worldgen_lint.py --target 1.21.1 <data folder or files>`
   (or `--target 1.20.1`). Pure Python 3, no dependencies; reads structure
   `.nbt` too.
6. **Test in game**: `/locate structure <id>` and `/place structure <id>` in
   several biomes, on slopes, by water. Fly around a new world for ore at
   different heights (spectator mode). Check the distance between finds.
7. Run `minecraft-ai-tells-audit` for the rest of the mod.

## Loader notes (short; details in references)

| | Forge 1.20.1 | NeoForge 1.21.1 | Fabric 1.21.1 |
|---|---|---|---|
| Structures, pools, sets, processors, ores, biomes, dimensions | data pack JSON, same as vanilla | same | same |
| Add features/spawns to existing biomes | `data/<ns>/forge/biome_modifier/*.json` (`forge:add_features`) | `data/<ns>/neoforge/biome_modifier/*.json` (`neoforge:add_features`) | `BiomeModifications.addFeature(...)` in code |
| Add loot to vanilla chests | global loot modifier (`data/forge/loot_modifiers/`) | global loot modifier (`data/neoforge/loot_modifiers/`) | `LootTableEvents.MODIFY` |
| Custom overworld biomes in the noise | TerraBlender | TerraBlender | TerraBlender (Fabric API has Nether/End helpers only) |
| Folder names | plural (`structures`, `loot_tables`, `tags/blocks`) | singular (`structure`, `loot_table`, `tags/block`) | singular |
| Jigsaw `size` max | 7 | 20 | 20 |

MCreator: its structure element only places one NBT with simple rules. For
anything bigger, add the JSON files above to the workspace's data pack folder
(Workspace > Resources) and keep MCreator's element for small decorations.

## Files
- `references/structures-jigsaw.md`: structure, structure set, template pools,
  processors, NBT, terrain fit, vanilla spacing table.
- `references/palettes-and-ruin.md`: palette mixing, weathering recipes, the six
  art styles.
- `references/ores-and-features.md`: ores with vanilla numbers, surface features.
- `references/biomes-and-dimensions.md`: biome modifiers per loader, custom
  biomes, dimensions.
- `references/loot.md`: loot that fits, chest and archaeology loot, loot modifiers.
- `references/version-differences.md`: 1.20.1 vs 1.21.1, per loader.
- `examples/before-after.md`: AI version vs hand-made, for a tower, an ore, a chest.
- `examples/ruined_watchtower/`: a complete jigsaw structure (1.21.1 layout).
- `examples/ores/`: a believable tin ore, configured + placed + biome modifiers.
- `examples/ai-bad/`: AI-style files for testing the lint.
- `examples/lint-fixtures/`: a small NBT piece that passes the lint (test piece, not art).
- `examples/README.md`: what each example shows and how to adapt it to 1.20.1.
- `scripts/worldgen_lint.py`: checks structure NBT and worldgen/loot JSON.

## Checklist
- [ ] No block over ~60% of solid blocks; stairs/slabs/walls used for edges.
- [ ] Not symmetric on both axes; has damage or wear that tells its story.
- [ ] `terrain_adaptation` set; foundation reaches the ground; `structure_void`
      outside the walls; tested on a slope and by water.
- [ ] Processor list weathers the build; different every time it spawns.
- [ ] Spacing in line with similar vanilla structures; unique salt; biome tag fits.
- [ ] Ore: vein size, height band with a peak, air-exposure discard if rare,
      deepslate variant, `in_square`, `biome` filter, non-glowing texture.
- [ ] Loot fits the builders and the danger; no endgame items in common places.
- [ ] Biome colors, sound and mobs agree with each other.
- [ ] Folder names, field names and jigsaw size match the target version.
- [ ] Plain names in the lang file.
- [ ] `worldgen_lint.py` shows no errors; warnings are explained or fixed.
