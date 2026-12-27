# Structure generation terms

How a finished build gets into the world: fit, variation, rarity. JSON recipes
and full files live in the skill `minecraft-worldgen-structures`; this file only
gives the words and the numbers worth putting in a prompt.

Start with: terrain adaptation, structure void, spacing and separation, position predicate, empty pool element.

Contents: terrain adaptation, structure void, start height and heightmap,
projection, jigsaw, template pool, fallback and terminators, empty pool element,
processor list, degradation, position predicate, capped processor, block rot,
overlay piece, spacing and separation, salt, frequency, exclusion zone, biome
tag, pool alias, spawn override.

All field names are vanilla data pack JSON, the same on Forge, NeoForge and
Fabric, unless a line says otherwise.

## Fit with the ground

### Terrain adaptation
`minecraft` · TR: araziye uyum, zemine oturtma
- **Meaning**: the game adds or removes ground around the structure while the terrain is being shaped. Community name for the fill under a floating building: "beard".
- **Changes**: the building stands on ground instead of on a floating slab or inside a square crater. Replaces the AI default of leaving the field out, which means `none`.
- **Prompt**: "Set `terrain_adaptation` to `beard_thin`, then test on flat ground, a slope of 6+ blocks and a river bank; no floating corners."
- **In Minecraft**: structure field `terrain_adaptation`. `beard_thin` adds ground below and clears a little just above it (villages, outposts); `beard_box` adds below and clears the whole box (ancient city); `bury` adds ground around the pieces (strongholds, trail ruins); `encapsulate` adds it on every side (trial chambers). 1.20.1 has no `encapsulate`. With any value but `none`, `max_distance_from_center` may be at most 116, not 128.
- **Overuse**: `beard_box` under a small hut makes an obvious flat pad. On cliffs no value saves the build; choose other biomes.

### Structure void
`minecraft` · TR: yapı boşluğu
- **Meaning**: a marker block that means "leave whatever the world has here". Air means "delete what is here".
- **Changes**: grass, trees and hillside stay right up to the wall. Without it the saved air cuts a cube out of the hill.
- **Prompt**: "Fill everything outside the outer walls with structure void before saving; keep air only inside rooms and doorways."
- **In Minecraft**: block `minecraft:structure_void`. `single_pool_element` places saved air, so it needs the voids. `legacy_single_pool_element` does not overwrite with air.
- **Overuse**: void inside rooms leaves dirt and stone in the living room when the piece is sunk into a hill.

### Start height and heightmap projection
`minecraft` · TR: başlangıç yüksekliği, yükseklik haritasına oturtma
- **Meaning**: a heightmap stores the top block of each column. Projecting the start onto it puts the building on the surface; the start height then becomes an offset from there.
- **Changes**: the floor is level with the grass, or one step above it, instead of sitting on top like a dropped box.
- **Prompt**: "Project to `WORLD_SURFACE_WG` with start height absolute -1 so the floor replaces the grass layer; put the door sill at ground level."
- **In Minecraft**: `project_start_to_heightmap` and `start_height`. `WORLD_SURFACE_WG` counts water as surface, `OCEAN_FLOOR_WG` ignores water, so use it for wrecks and sunken ruins.
- **Overuse**: do not project underground structures; give them a height range instead.

### Rigid and terrain-matching projection
`minecraft` · TR: sabit parça / araziyi izleyen parça
- **Meaning**: a rigid piece keeps its shape. A terrain-matching piece lets each column follow the ground.
- **Changes**: paths, fields and fences roll with the hill while houses stay straight. AI output often makes both rigid, so roads become floating planks.
- **Prompt**: "Houses use `rigid`; road, field and fence pieces use `terrain_matching` and are one block thick."
- **In Minecraft**: `projection` on a pool element. Terrain matching adds a gravity processor with offset -1.
- **Overuse**: on walls or roofs it shears them into steps.

## Variation

### Jigsaw structure
`minecraft` · TR: yapboz yapı (jigsaw)
- **Meaning**: a structure put together at generation time from small saved pieces that join at jigsaw blocks.
- **Changes**: two finds differ in outline, not only in chest contents. Replaces one big NBT that is the same everywhere.
- **Prompt**: "Split the farm into 1 start piece with 4 connectors, 3 house pieces, 3 yard pieces and 4 path pieces; depth 3; no two copies next to each other should share an outline."
- **In Minecraft**: `type: minecraft:jigsaw`, `start_pool`, `size` (depth; up to 7 in 1.20.1, up to 20 in 1.21.1), `max_distance_from_center`. From 1.20.3 jigsaw blocks also have selection and placement priority.
- **Overuse**: a small shrine does not need it. Random room chains with no plan feel like a maze, see "circulation" in `level-design-terms.md`.

### Template pool and weight
`minecraft` · TR: parça havuzu, ağırlık
- **Meaning**: the list of pieces that can fill one connector, each with a relative chance.
- **Changes**: common pieces feel normal and rare ones feel found.
- **Prompt**: "House pool: 4 plain houses weight 6 each, 1 workshop weight 3, 1 burned house weight 1."
- **In Minecraft**: `worldgen/template_pool/*.json`; weight is 1 to 150.
- **Overuse**: equal weights everywhere make every village average. Ten near-identical variants cost work and nobody notices.

### Fallback pool and terminator
`minecraft` · TR: yedek havuz, bitiş parçası
- **Meaning**: the pool used when the chain has reached full depth or nothing fits. Terminators are the short end pieces in it.
- **Changes**: roads fade out and corridors end in a collapse or a wall. Without them you get a corridor cut open to the void or raw stone.
- **Prompt**: "Give the corridor pool a fallback with 3 terminators: rubble collapse, bricked-up door, half-dug tunnel."
- **In Minecraft**: `fallback` in the template pool; `minecraft:empty` if nothing should appear. An `empty_pool_element` that is picked does not trigger the fallback.
- **Overuse**: if most branches end after one piece, raise `size` before adding more terminators.

### Empty pool element
`minecraft` · TR: boş parça
- **Meaning**: a weighted "nothing" in a pool.
- **Changes**: not every side grows an annex, so symmetry breaks by itself.
- **Prompt**: "Side connectors draw from a pool with an `empty_pool_element` at about 40% of the total weight."
- **In Minecraft**: `minecraft:empty_pool_element`.
- **Overuse**: above about 60% most copies look bare and the pieces you built go unseen.

### Pool alias
`minecraft` · TR: havuz takma adı
- **Meaning**: one choice made per structure that redirects a pool name everywhere inside it.
- **Changes**: a whole site commits to one theme (all spider rooms, or all spruce) instead of mixing themes room by room.
- **Prompt**: "Use a `random` pool alias so each camp picks one of three trades (fisher, tanner, charcoal burner) and every hut follows it."
- **In Minecraft**: `pool_aliases` with `direct`, `random` or `random_group`; added in 1.20.3, so not in 1.20.1. There, make one structure per theme and put them in one structure set.
- **Overuse**: needs real pieces for each theme; two themes done well beat five recolours.

## Wear and damage at placement

### Processor list
`minecraft` · TR: işlemci listesi, yerleştirme kuralları
- **Meaning**: rules that change blocks while a piece is being placed.
- **Changes**: every copy weathers differently and the saved build stays clean. Replaces hand-placed random mossy blocks that repeat in each copy.
- **Prompt**: "Three processor lists: walls, roofs, paths. Walls 25% cracked and 15% mossy; roofs lose 20%; paths turn 10% to grass."
- **In Minecraft**: `worldgen/processor_list/*.json`. In a `rule` processor only the first matching rule applies to a block, so order rules from rare to common.
- **Overuse**: one list on everything gives the same grain on roof, wall and floor.

### Degradation
`minecraft` · TR: yıpranma, bozulma
- **Meaning**: the name vanilla uses for processors that age a structure, split by part.
- **Changes**: damage follows the part of the building. Vanilla has separate lists for ancient city start, walls and general pieces, and for bastion ramparts, roofs and side walls.
- **Prompt**: "Write separate degradation lists for foundation, walls and roof; the foundation is almost intact and the roof is worst."
- **In Minecraft**: `ProcessorLists` keys such as `ANCIENT_CITY_WALLS_DEGRADATION`, and `MOSSIFY_10_PERCENT`, `_20_`, `_70_`.
- **Overuse**: a building still in use should have none.

### Position predicate (height-graded decay)
`minecraft` · TR: konuma bağlı kural, yüksekliğe göre yıpranma
- **Meaning**: a rule whose chance changes with distance from the structure start, along one axis or in all directions.
- **Changes**: moss thick near the ground and thinning upward, or holes that grow toward the top. Replaces even salt-and-pepper noise.
- **Prompt**: "Remove wall blocks with chance 0.02 at 3 blocks up rising to 0.5 at 14 blocks up, using `axis_aligned_linear_pos` on y."
- **In Minecraft**: `position_predicate` in a rule: `minecraft:axis_aligned_linear_pos` (`axis`, `min_dist`, `max_dist`, `min_chance`, `max_chance`) or `linear_pos` (distance on all axes added up). In Java both exist in 1.20.1 and 1.21.1.
- **Overuse**: distance has no sign, so blocks far below the start count as "far" too. Check cellars.

### Capped processor
`minecraft` · TR: sınırlı işlemci
- **Meaning**: applies another processor to at most N random blocks in the piece.
- **Changes**: exactly a few special blocks per room instead of a percentage that gives 0 in one copy and 14 in the next.
- **Prompt**: "Turn at most 3 gravel blocks per piece into suspicious gravel with a loot table."
- **In Minecraft**: `minecraft:capped` with `delegate` and `limit`; exists since 1.20.
- **Overuse**: do not use it for wear. A fixed number of cracks per piece looks counted.

### Block rot and integrity
`minecraft` · TR: blok çürümesi, sağlamlık oranı
- **Meaning**: drops random blocks. Integrity is the share that stays.
- **Changes**: broken edges and gaps. Missing blocks keep the world block that was there, not air.
- **Prompt**: "Use `block_rot` at integrity 0.85 on roof pieces only, limited to a tag of planks, stairs and slabs."
- **In Minecraft**: `minecraft:block_rot` with `integrity` and optional `rottable_blocks`.
- **Overuse**: single random holes in a stone wall look like missing textures. For collapse, build a collapsed piece; see "ruin logic" in `building-style-terms.md`.

### Overlay piece
`minecraft` · TR: üst katman parçası
- **Meaning**: a second template placed over the first in the same slot, usually with heavy rot, so only scraps of it remain.
- **Changes**: patches of vine, moss or scaffolding that differ per copy without redoing the base.
- **Prompt**: "Place the clean tower, then an overgrown version of it with integrity 0.05 on top, as one list element."
- **In Minecraft**: `minecraft:list_pool_element`; later elements overwrite earlier ones. The vanilla pillager watchtower is made this way with `outpost_rot`, whose `block_rot` integrity is 0.05, so 5% of the blocks are placed.
- **Overuse**: both templates must line up exactly, or the overlay floats.

## Rarity and place

### Spacing and separation
`minecraft` · TR: aralık ve en az mesafe
- **Meaning**: the world is a grid of squares `spacing` chunks wide with one try in each. `separation` is the smallest gap between neighbours.
- **Changes**: how often a player meets it. AI output uses values like 8/4 and the map fills up.
- **Prompt**: "Spacing 36, separation 12: about 580 blocks apart on average, never closer than 190."
- **In Minecraft**: `random_spread` placement in the structure set, both in chunks (16 blocks). Vanilla: village 34/8, trial chambers 34/12, ruined portal 40/15, mansion 80/20. Separation must be lower than spacing. The largest possible gap is 2 x spacing - separation. `spread_type: triangular` (monuments, mansions) also exists.
- **Overuse**: a high separation close to spacing makes a visible grid. Above about 100 most players never find it without a map.

### Salt
`minecraft` · TR: tuz (tohum kaydırma sayısı)
- **Meaning**: a number that shifts the random positions of one structure set.
- **Changes**: two sets with the same salt and spacing try the same chunks and pile up. A unique salt spreads them.
- **Prompt**: "Give each structure set its own random salt of 8+ digits; list them so none repeats."
- **In Minecraft**: `salt`, a non-negative int.
- **Overuse**: none, but changing it after release moves every structure in ungenerated chunks.

### Frequency
`minecraft` · TR: sıklık çarpanı
- **Meaning**: the chance that a grid try really runs.
- **Changes**: leaves empty stretches, so finds feel uneven like in nature.
- **Prompt**: "Keep spacing 32 but set frequency 0.4, so some regions have none."
- **In Minecraft**: `frequency` 0 to 1 in placement. Vanilla outposts use 0.2.
- **Overuse**: combined with a narrow biome tag it can make the structure almost impossible to find.

### Exclusion zone
`minecraft` · TR: yasak bölge
- **Meaning**: keeps a structure set away from another one.
- **Changes**: a bandit camp no longer sits in the village square.
- **Prompt**: "Exclude 6 chunks around `minecraft:villages`."
- **In Minecraft**: `exclusion_zone` with `other_set` and `chunk_count` (1 to 16). One set per zone.
- **Overuse**: it cannot attract, only push away.

### Biome tag for a structure
`minecraft` · TR: yapı biyom etiketi
- **Meaning**: the list of biomes where the structure may appear, kept as a tag.
- **Changes**: a place that makes sense: a fishing hut by water, a sawmill in taiga. Pack makers can edit it.
- **Prompt**: "Create `#mymod:has_structure/sawmill` with taiga and old growth taiga only; exclude ocean, river and peaks."
- **In Minecraft**: `tags/worldgen/biome/has_structure/<id>.json`, used in the `biomes` field.
- **Overuse**: one tiny biome plus high spacing equals never.

### Spawn override
`minecraft` · TR: yapıya özel canavar doğuşu
- **Meaning**: replaces the natural mob list inside the structure.
- **Changes**: the place has its own inhabitants all the time, not only when the chunk loads. An empty list makes a safe place.
- **Prompt**: "Override `monster` in the piece boxes only: skeleton weight 3, stray weight 1, groups of 1 to 2."
- **In Minecraft**: `spawn_overrides` with `bounding_box` `piece` or `full`. Mob choice belongs to `minecraft-terms-mobs-bosses`.
- **Overuse**: `full` also covers the empty yard between pieces and turns it into a mob farm.
