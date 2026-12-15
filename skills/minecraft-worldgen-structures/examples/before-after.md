# Before / after: things in the world

## 1. "Ancient Temple" vs "Ruined Watchtower"

### Before (AI default)
- One NBT: 9x9x9 hollow box of `stone_bricks`, door hole centered on the south
  wall, chest in the exact middle with 64 diamonds saved in its `Items`.
- Saved with air everywhere, so it carves a cube out of hills.
- `terrain_adaptation: none`, so on a slope it floats on one side and is buried
  on the other.
- Structure set `spacing 8, separation 4, salt 0`: one every ~100 blocks, and on
  top of anything else with salt 0.
- Biomes: `["minecraft:plains", "minecraft:forest"]` written out.
- Name: "Ancient Temple". Lang: "Ancient Temple of the Forgotten Ones".

### After (hand-made)
- Story: a border watchtower, abandoned for decades, used by travelers for a camp.
- Pieces built in game: three base variants (intact, one corner collapsed,
  overgrown), two top variants and an empty option, camp pieces (fire pit,
  woodpile) on side connectors that may stay empty.
- Palette: stone bricks with cracked and mossy, cobblestone foundation, spruce
  log corners, spruce plank floors, stone brick stairs under window ledges,
  trapdoor shutters. Outside filled with `structure_void`.
- `terrain_adaptation: beard_thin`, start height -1 so the floor sits in the ground.
- Processors: 25% cracked, 20% mossy, some planks missing; the top piece rots
  harder; 1-3 suspicious gravel with archaeology loot.
- Set: `spacing 36, separation 12`, unique salt, 6 chunks away from villages,
  biome tag of taiga, plains, meadow, windswept hills.
- Loot: arrows, torches, bread, iron nuggets, sometimes a worn bow or a map.
- Files: `examples/ruined_watchtower/`.

## 2. "Mystic Ore" vs "Tin Ore"

### Before
```json
{ "type": "minecraft:ore", "config": { "size": 14, "discard_chance_on_air_exposure": 0.0,
  "targets": [ { "target": { "predicate_type": "minecraft:tag_match", "tag": "minecraft:stone_ore_replaceables" },
                 "state": { "Name": "mymod:glowing_mystic_ore" } } ] } }
```
Placed with `count` 30-40, `uniform` from -64 to 320, no `in_square`, no
`biome`. Texture: stone with a bright purple emissive overlay. Result: purple
columns at every chunk corner, visible from every cave, stopping in a line at
y=0, and the ore is also "rare and powerful".

### After
- Value: between copper and iron, used for bronze tools.
- Common band: size 7, count 12, trapezoid -24 to 72 (iron-middle numbers).
- Hills band: size 10, count 20, trapezoid 48 to 192, only in hill biomes.
  One special rule: "more tin in the hills".
- Stone and deepslate variants, `in_square`, `biome`.
- Texture: vanilla stone with four clusters of pale gray-green specks, a dark
  edge pixel on each, no glow.
- Files: `examples/ores/`.

## 3. Chest loot

### Before
15 rolls; diamonds (16-64), netherite ingots, enchanted golden apples, an elytra,
a level-50 diamond sword. Every chest the same, found two minutes from spawn.

### After
2-4 rolls of supplies (arrows, torches, bread, nuggets, with empty entries),
1 roll for one useful thing (a damaged bow, a map, a spyglass, or nothing).
Better loot only in guarded or deep places. One item with a story now and then.

## 4. A new biome

### Before
"Ethereal Crystal Forest": `grass_color` pure magenta, `fog_color` cyan,
`water_color` pink, particle probability 0.2, `#minecraft:is_overworld`
spawns of a new mob at weight 100, the same amethyst block scattered everywhere.

### After
"Ashen Woods": a burned forest after an old fire. Grass and foliage desaturated
olive-gray close to each other, water a dull blue-gray, fog slightly warm gray,
ash particle at 0.008, a quiet crackle as `additions_sound`. Charred log trees
(dark oak log + coal block tops) and fresh saplings coming back, one native
mob (a beetle) at weight 10, vanilla monster list kept. Placed with TerraBlender
next to dark forest at low weight.
