# Ores and placed features

An ore is two JSON files plus a way into the biomes:

| File | Path | Job |
|---|---|---|
| Configured feature | `worldgen/configured_feature/ore_tin.json` | the vein: blocks it replaces, size, air exposure |
| Placed feature | `worldgen/placed_feature/ore_tin.json` | how many per chunk, where in the chunk, which heights |
| Biome modifier / code | see `biomes-and-dimensions.md` | which biomes get it, at step `underground_ores` |

## Configured feature

```json
{
  "type": "minecraft:ore",
  "config": {
    "size": 7,
    "discard_chance_on_air_exposure": 0.3,
    "targets": [
      { "target": { "predicate_type": "minecraft:tag_match",
                    "tag": "minecraft:stone_ore_replaceables" },
        "state": { "Name": "mymod:tin_ore" } },
      { "target": { "predicate_type": "minecraft:tag_match",
                    "tag": "minecraft:deepslate_ore_replaceables" },
        "state": { "Name": "mymod:deepslate_tin_ore" } }
    ]
  }
}
```

- `size`: not the block count. A size-8 vein places roughly 4-8 blocks,
  size 17 (coal) around 10-17. Vanilla uses 3-20.
- `discard_chance_on_air_exposure`: chance that a block touching air is skipped.
  0 for common ores (they should show in caves), 0.5 for diamonds, 1.0 for
  "buried" ores that are never visible from a cave.
- **Always both targets** (stone and deepslate), or the ore stops at y=0 with a
  hard line. For Nether ores use `minecraft:netherrack` as a `block_match`.
- `minecraft:scattered_ore` spreads single blocks (ancient debris). Use it for
  rare loners.

## Placed feature

```json
{
  "feature": "mymod:ore_tin",
  "placement": [
    { "type": "minecraft:count", "count": 12 },
    { "type": "minecraft:in_square" },
    { "type": "minecraft:height_range",
      "height": { "type": "minecraft:trapezoid",
                  "min_inclusive": { "absolute": -24 },
                  "max_inclusive": { "absolute": 72 } } },
    { "type": "minecraft:biome" }
  ]
}
```

- `count`: tries per chunk. `rarity_filter` (`"chance": 9`) = once every 9 chunks
  on average; use it for big rare veins instead of a tiny count.
- `in_square`: spreads tries over the chunk. **Without it every vein spawns at
  the chunk corner** (a column of ore every 16 blocks). Classic AI bug.
- `height_range`: `trapezoid` peaks in the middle of the range (most realistic),
  `uniform` is flat. Heights: `absolute`, `above_bottom`, `below_top`.
  The range may reach past the world (vanilla diamond: -144 to 16, so the peak
  is at -64 and nothing above 16).
- `biome`: keeps the feature to biomes that list it; vanilla adds it to every
  ore. Keep it.
- `minecraft:surface_relative_threshold_filter`, `environment_scan`,
  `block_predicate_filter`: for features that need a surface, a wall or water.

## Vanilla numbers to compare against (1.18+, same in 1.20.1 and 1.21.1)

| Ore | Size | Discard | Per chunk | Heights |
|---|---|---|---|---|
| Coal (upper) | 17 | 0 | 30 | uniform 136 to top |
| Coal (lower) | 17 | 0.5 | 20 | trapezoid 0 to 192 |
| Iron (upper) | 9 | 0 | 90 | trapezoid 80 to 384 (mountains) |
| Iron (middle) | 9 | 0 | 10 | trapezoid -24 to 56 |
| Iron (small) | 4 | 0 | 10 | uniform bottom to 72 |
| Copper | 10 | 0 | 16 | trapezoid -16 to 112 |
| Gold | 9 | 0.5 | 4 | trapezoid -64 to 32 |
| Redstone | 8 | 0 | 4 + 8 | uniform bottom to 15, trapezoid -96 to -32 |
| Lapis | 7 | 0 / 1.0 | 2 + 4 | trapezoid -32 to 32, uniform bottom to 64 (buried) |
| Diamond | 4 | 0.5 | 7 | trapezoid -144 to 16 |
| Diamond (large) | 12 | 0.7 | 1 in 9 chunks | same |
| Emerald | 3 | 0 | 100 | trapezoid -16 to 480, mountains only |
| Ancient debris | 3 / 2 | 1.0 | 1 + 1 | trapezoid 8 to 24, uniform 8 to 119 |

How to place a new ore:
1. Decide its value relative to vanilla (between copper and iron? next to gold?).
2. Copy the numbers of the vanilla ore of that value and change one thing
   (height band, biome, size). Do not invent from zero.
3. Common ores: no discard, broad band. Valuable ores: smaller veins, discard
   0.5+, deeper, fewer.
4. Give it a reason to be somewhere: tin in hills and rivers, a crystal near
   lava, an ore only in one biome (like emerald). One special rule per ore.
5. Never more than one new ore at the same depth and value.

## Ore textures

- Stone (or deepslate) texture underneath, unchanged, plus 3-5 clusters of
  ore specks, each speck 2-4 px, a 3-4 color ramp with a dark edge pixel.
  Exactly how vanilla ores are drawn. See `minecraft-pixel-art`.
- No emissive layer, no glow, no full-saturation colors. Only if the ore is
  a light source by design (like a glowstone-like crystal), and then give it a
  real light level and a reason.
- Raw item, raw block, ingot, nugget, block of the metal: keep the same ramp.

## Other placed features that make places believable

| Want | Feature type | Notes |
|---|---|---|
| Rocks, boulders | vanilla mossy boulders (old growth taiga) as a model | few per chunk, `rarity_filter` |
| Clay, peat, gravel patches by water | `minecraft:disk` | `block_predicate_filter` on water nearby |
| Flowers, grass, mushrooms | `minecraft:random_patch` + `simple_block` | tries 32-96, spread 7 |
| Hanging roots, columns | `minecraft:block_column` | cave ceilings |
| Crystal pockets | `minecraft:geode` | rare (`rarity_filter` 24+), deep |
| Fallen logs (1.20.x) | `minecraft:fallen_tree` exists only from 1.21.5; on 1.20.1/1.21.1 use a small NBT or a custom feature | |
| Buried bones | `minecraft:fossil` | uses structure NBT + processors |

Steps (`GenerationStep.Decoration`), in order: `raw_generation`, `lakes`,
`local_modifications`, `underground_structures`, `surface_structures`,
`strongholds`, `underground_ores`, `underground_decoration`, `fluid_springs`,
`vegetal_decoration`, `top_layer_modification`. Ores go in `underground_ores`,
plants in `vegetal_decoration`, rocks in `local_modifications`.

## AI tells in ores and features
- Ore over the full height with `uniform`, count 30+, size 12+: a striped world.
- Missing `in_square`: ore columns at chunk corners.
- Missing deepslate variant: ore line at y=0.
- Glowing ore texture with emissive overlay.
- Five new ores at once, all at the same depth, all "rare".
- Decoration features placed every chunk at high count: the same rock every
  10 blocks.
