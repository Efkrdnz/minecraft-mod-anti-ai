# Structures: jigsaw, template pools, sets, processors, NBT

Paths below are for 1.21.1 (`data/<ns>/...`). For 1.20.1 the worldgen folders
are the same, but structure NBT lives in `structures/` (plural) instead of
`structure/`. See `version-differences.md`.

## The five files of a structure

| File | Path | Job |
|---|---|---|
| Structure | `worldgen/structure/<id>.json` | what it is: type, biomes, start pool, terrain fit |
| Structure set | `worldgen/structure_set/<id>.json` | where and how often |
| Template pool(s) | `worldgen/template_pool/<id>/*.json` | which pieces, with what weight and processors |
| Processor list | `worldgen/processor_list/<id>.json` | weathering and block swaps at placement |
| Pieces | `structure/<id>/*.nbt` | the saved builds (structure block output) |
| Biome tag | `tags/worldgen/biome/has_structure/<id>.json` | where it may spawn |

## Structure (`type: minecraft:jigsaw`)

```json
{
  "type": "minecraft:jigsaw",
  "biomes": "#mymod:has_structure/ruined_watchtower",
  "step": "surface_structures",
  "spawn_overrides": {},
  "terrain_adaptation": "beard_thin",
  "start_pool": "mymod:ruined_watchtower/base",
  "size": 3,
  "start_height": { "absolute": 0 },
  "project_start_to_heightmap": "WORLD_SURFACE_WG",
  "max_distance_from_center": 48,
  "use_expansion_hack": false
}
```

- `biomes`: always a tag, never a hand list. The tag can contain vanilla tags
  (`#minecraft:is_forest`).
- `step`: `surface_structures` for buildings, `underground_structures` for
  dungeons and mines, `strongholds` etc. only for their vanilla meanings.
- `terrain_adaptation`:
  - `none`: only for structures in the air, under water with a flat sea floor,
    or fully inside stone. Default AI choice and the main cause of floating.
  - `beard_thin`: terrain is raised and lowered under and around the piece
    bounding boxes. Villages, outposts. Best default for buildings.
  - `beard_box`: stronger, boxy fill. Ancient cities. Heavy or wide buildings.
  - `bury`: terrain grows over the structure. Half-buried ruins (trail ruins).
  - `encapsulate` (1.21.x only): solid terrain around the whole structure.
    Trial chambers. Underground rooms that must not break into caves.
- `size`: jigsaw depth. 1.20.1 allows 0-7, 1.21.1 up to 20. A single building
  is 1-3; a village 6.
- `start_height` + `project_start_to_heightmap`: for surface buildings use
  absolute 0 projected to `WORLD_SURFACE_WG`. For underground, drop the
  projection and give a range: `{"type":"minecraft:uniform","min_inclusive":{"absolute":-40},"max_inclusive":{"absolute":10}}`.
  Some surface builds want a 1-block sink: start height `{"absolute": -1}` so
  the floor sits in the ground, not on it.
- `max_distance_from_center`: 1-128; keep it close to the real size (16-80).
- 1.21.1 adds optional `pool_aliases`, `dimension_padding` and
  `liquid_settings` (`apply_waterlogging` / `ignore_waterlogging`). Leave them
  out for 1.20.1.

## Structure set

```json
{
  "structures": [ { "structure": "mymod:ruined_watchtower", "weight": 1 } ],
  "placement": {
    "type": "minecraft:random_spread",
    "spacing": 36,
    "separation": 12,
    "salt": 1849203341,
    "exclusion_zone": { "other_set": "minecraft:villages", "chunk_count": 6 }
  }
}
```

- `spacing`: grid cell size in chunks; one attempt per cell. `separation`:
  minimum chunks between two of them; must be smaller than spacing.
- `salt`: any large random int, unique per set. Never 0, never copied.
- `frequency` (0-1, optional): extra chance to skip. Good for "rare but
  evenly spread".
- `exclusion_zone`: keeps the set away from another set (1-16 chunks).
- Several structures in one set (weighted) never overlap each other: a good
  way to make 3 variants of "ruin" that share one rarity.
- `concentric_rings` is for stronghold-like placement only.

### Vanilla spacing for reference (chunks, spacing/separation)

| Structure | Spacing / separation |
|---|---|
| Village (all) | 34 / 8 |
| Desert pyramid, jungle temple, igloo, swamp hut | 32 / 8 |
| Pillager outpost | 32 / 8, plus exclusion from villages (10) |
| Ancient city | 24 / 8 (deep dark only, so still rare) |
| Trail ruins | 34 / 8 |
| Trial chambers (1.21) | 34 / 12 |
| Ruined portal | 40 / 15 |
| Shipwreck | 24 / 4 |
| Ocean ruin | 20 / 8 |
| Ocean monument | 32 / 5 |
| Woodland mansion | 80 / 20 |

Rule of thumb: a small decoration (a well, a camp) can go down to ~12-20, a
house 28-40, a dungeon with good loot 40+, a unique boss place 80+ or a
`concentric_rings`-like few per world. If the player can see two from one spot,
it is too common.

## Template pools

```json
{
  "fallback": "minecraft:empty",
  "elements": [
    { "weight": 3, "element": {
        "element_type": "minecraft:single_pool_element",
        "location": "mymod:ruined_watchtower/base_a",
        "processors": "mymod:ruined_watchtower/weathering",
        "projection": "rigid" } },
    { "weight": 2, "element": {
        "element_type": "minecraft:single_pool_element",
        "location": "mymod:ruined_watchtower/base_b_collapsed",
        "processors": "mymod:ruined_watchtower/weathering",
        "projection": "rigid" } }
  ]
}
```

- **At least two pieces per pool** that the player will see; a start pool with
  one element is the same building every time.
- `single_pool_element` respects `structure_void`; `legacy_single_pool_element`
  is the old behavior (used by some vanilla pieces). Use single.
- `list_pool_element` stacks several templates in one slot; `feature_pool_element`
  places a feature (a tree, a lamp); `empty_pool_element` (with weight) lets a
  connector end with nothing.
- `projection`: `rigid` for buildings (keeps its shape, gets beardified),
  `terrain_matching` for paths, fields and flat decor (each column follows the
  ground). Never `terrain_matching` on walls.
- Weights are relative. Damaged variants should often outweigh the intact one.

### Jigsaw blocks inside pieces
Each connection is a jigsaw block saved in the NBT: `name` (this end), `target`
(the name it connects to), `pool` (where the next piece comes from),
`final_state` (what it turns into, usually the block that should be there, not
air), `joint` (`rollable` or `aligned`). Point side pieces at pools that include
an `empty_pool_element` so not every connector grows something. That alone breaks
most of the symmetry.

## Processor lists

```json
{ "processors": [
  { "processor_type": "minecraft:rule", "rules": [
    { "input_predicate": { "predicate_type": "minecraft:random_block_match",
        "block": "minecraft:stone_bricks", "probability": 0.3 },
      "location_predicate": { "predicate_type": "minecraft:always_true" },
      "output_state": { "Name": "minecraft:cracked_stone_bricks" } },
    { "input_predicate": { "predicate_type": "minecraft:random_block_match",
        "block": "minecraft:stone_bricks", "probability": 0.2 },
      "location_predicate": { "predicate_type": "minecraft:always_true" },
      "output_state": { "Name": "minecraft:mossy_stone_bricks" } } ] },
  { "processor_type": "minecraft:block_rot", "integrity": 0.88,
    "rottable_blocks": "#mymod:ruin_rottable" },
  { "processor_type": "minecraft:protected_blocks",
    "value": "#minecraft:features_cannot_replace" }
] }
```

Useful processors (both versions):
- `rule`: swap blocks by chance (`random_block_match`, `random_blockstate_match`,
  `tag_match`, `blockstate_match`), optionally only where the world already has
  something (`location_predicate`, e.g. water → waterlogged). Can attach loot
  with `"block_entity_modifier": {"type": "minecraft:append_loot", "loot_table": "..."}`
  (used for suspicious sand/gravel).
- `block_rot`: removes blocks with chance `1 - integrity`. Limit it to a tag
  (`rottable_blocks`) so floors and chests survive.
- `block_age`: `mossiness` turns some stone blocks mossy/cracked and stairs to
  slabs; quick vanilla-style ageing.
- `gravity`: drops each column to the heightmap; for path pieces.
- `capped`: applies a delegate processor to at most N blocks (e.g. exactly 2-4
  suspicious gravel in a ruin).
- `protected_blocks`: never overwrite bedrock, spawners, end portals.
- `lava_submerged_block`, `blackstone_replace`, `jigsaw_replacement`: niche.

The order matters: swaps first, rot after, protection last.

## The NBT pieces

Saved by a structure block (`SAVE` mode) into
`<world>/generated/<ns>/structure/` (1.21) or `.../structures/` (1.20.1). Copy
the file into the mod's data folder.

Rules when saving:
- **Fill the outside with `structure_void`** (the structure block saves air as
  air, and air carves the terrain). Air only inside rooms.
- **Include a foundation** below the floor: 2-4 blocks of cobblestone / stone /
  dirt that run into the ground. Beardifier will fill the rest.
- **Keep pieces small**: one room or tower section per piece. Many small pieces
  in a pool beat one large build.
- **Chests**: give them a loot table (`LootTable` tag), or let a processor add
  one. An empty chest or a chest with fixed contents is an AI tell.
- **Entities**: only if the place needs them (an armor stand, an item frame
  with a map). Mobs come from `spawn_overrides` or spawners, not saved entities.
- Each NBT stores `DataVersion` (1.20.1 = 3465, 1.21.1 = 3955). Vanilla
  upgrades old pieces at load, so save in the oldest version you support.

## Fitting the terrain: checklist
1. `terrain_adaptation` is not `none` for anything on the surface.
2. Foundation in the NBT; `structure_void` outside.
3. Start height `-1` or `-2` if the floor should sit in the ground.
4. Biome tag avoids steep or ocean biomes unless the build is made for them
   (a cliff house is a different structure, not the same one forced on a cliff).
5. Paths use `terrain_matching` and `gravity`.
6. Test with `/place structure` on a hill, at a river, in snow, in a jungle.

## Non-jigsaw structures
Vanilla's `minecraft:*` structure types other than jigsaw (`mineshaft`,
`fortress`, `ocean_ruin`...) take fixed config; you cannot add pieces to them.
Custom Java structure types (`StructureType` + `StructurePiece`) are only worth
it for generated shapes (mazes, caves). Prefer jigsaw.
