# Feature, vegetation, ore and biome terms

Small things the generator scatters, and what makes a biome feel like a place.
File recipes: skill `minecraft-worldgen-structures`.

Start with: clumping, vegetation layers, ecotone, biome identity, placement modifier.

Contents: configured and placed feature, placement modifier, count and rarity
filter, clumping, minimum distance, vegetation patch, state provider, random
selector, vegetation layers, environment scan, generation step, feature cycle,
biome modifier, triangular height, air exposure, host rock, biome identity,
sub-biome, ecotone, region weight.

## Scattering

### Configured feature and placed feature
`minecraft` · TR: yapılandırılmış özellik / yerleştirilmiş özellik
- **Meaning**: the configured feature says what is built (this boulder). The placed feature says where and how often.
- **Changes**: one boulder can be rare on plains and common on slopes without copying it. AI often writes one Java class with random numbers inside.
- **Prompt**: "One configured feature `granite_boulder`, two placed features: 1 in 12 chunks on plains, 2 per chunk on windswept hills."
- **In Minecraft**: `worldgen/configured_feature`, `worldgen/placed_feature`; same on all loaders.
- **Overuse**: anything larger than about 16 blocks to a side should be a structure; features can only safely reach into neighbouring chunks.

### Placement modifier
`minecraft` · TR: yerleştirme kuralı
- **Meaning**: a step in a chain that copies, moves or removes positions. They run in list order.
- **Changes**: bugs you can see: missing `in_square` puts everything at the chunk corner; `biome` too early lets plants leak over the border.
- **Prompt**: "Modifiers in this order: rarity or count, `in_square`, heightmap `MOTION_BLOCKING_NO_LEAVES`, block predicate for the ground, `biome` last."
- **In Minecraft**: the `placement` list. Useful filters: `surface_water_depth_filter` (no trees in deep water), `block_predicate_filter` (`would_survive`).
- **Overuse**: each filter lowers the real rate; raise the count after adding filters, then measure in game.

### Count and rarity filter
`minecraft` · TR: deneme sayısı ve nadirlik filtresi
- **Meaning**: count is tries per chunk. Rarity filter is one try in N chunks.
- **Changes**: sets the rhythm. AI tends to put a decoration in every chunk, so the same rock shows every 10 blocks.
- **Prompt**: "Fallen log 1 in 6 chunks, berry bush patch 1 in 20, standing stone 1 in 200."
- **In Minecraft**: `count` (0 to 256), `rarity_filter` (`chance`).
- **Overuse**: five features at 1 in 4 chunks together are again something in every chunk.

### Clumping (noise-driven count)
`general` · TR: kümelenme, öbeklenme
- **Meaning**: many here, none there, following a smooth noise.
- **Changes**: groves and clearings. Replaces an even carpet of trees or flowers.
- **Prompt**: "Dense groves of 8 trees per chunk where the noise is high, 0 to 1 elsewhere; clearings 40+ blocks wide."
- **In Minecraft**: `noise_threshold_count` (`noise_level`, `below_noise`, `above_noise`; noise read at x/200, z/200) and `noise_based_count` (`noise_to_count_ratio`, `noise_factor`, `noise_offset`; negative noise gives none).
- **Overuse**: large unique objects should not clump.

### Minimum distance (Poisson disk, jittered grid)
`general` · TR: en az mesafe, titretilmiş ızgara
- **Meaning**: random, but never closer than a set distance. A jittered grid is the cheap version: a grid whose points are nudged.
- **Changes**: removes overlapping big trees and pairs of identical boulders that pure random always makes.
- **Prompt**: "Giant trees: one per 24x24 block cell, moved up to 8 blocks, so two trunks are never closer than 8."
- **In Minecraft**: no vanilla modifier. Structure sets are a jittered grid already, so make very large trees single-piece structures, or write a custom `PlacementModifier`.
- **Overuse**: perfect spacing looks like an orchard. Use it for big things only and let small plants clump.

### Vegetation patch
`minecraft` · TR: bitki yaması
- **Meaning**: a blob of changed ground with plants on it, placed as one unit.
- **Changes**: moss, mud or ash comes with its own plants, and the edge is ragged. Replaces a perfect circle of one block.
- **Prompt**: "Moss patch radius 4 to 7, depth 1, plants on 60% of it, 30% chance of extra edge columns."
- **In Minecraft**: `minecraft:vegetation_patch`, `waterlogged_vegetation_patch`; fields `ground_state`, `vegetation_feature`, `vegetation_chance`, `xz_radius`, `extra_edge_column_chance`, `surface` floor or ceiling.
- **Overuse**: overlapping patches fill the whole floor; keep half of it plain.

### State provider
`minecraft` · TR: blok durumu sağlayıcı
- **Meaning**: decides which block is placed: fixed, weighted random, or chosen by noise.
- **Changes**: flowers sort into drifts by kind instead of a confetti mix.
- **Prompt**: "Use a noise provider for 4 flowers so each forms its own drift, and a weighted provider for grass 8, fern 2, dead bush 1."
- **In Minecraft**: `weighted_state_provider`, `noise_provider`, `noise_threshold_provider`, `dual_noise_provider`.
- **Overuse**: more than about 5 plant kinds in one biome loses its identity.

### Random selector (variants)
`minecraft` · TR: rastgele seçici, varyant
- **Meaning**: a feature that picks one of several others.
- **Changes**: 3 to 5 tree shapes with different height and lean instead of one cloned tree.
- **Prompt**: "Ash tree: 60% normal 7 to 9 tall, 25% leaning, 10% broken top, 5% large with a hollow base."
- **In Minecraft**: `random_selector`, `simple_random_selector`. Do not use the `biome` modifier inside the inner entries; it crashes generation.
- **Overuse**: if every tree is special, the forest looks messy. Keep one shape at half or more.

### Vegetation layers (canopy, understory, herb, moss)
`general` · TR: orman katmanları
- **Meaning**: real forests have plants at several heights: tall trees, young trees and shrubs, herbs, ground moss.
- **Changes**: depth at eye level. AI forests are trunks on a clean lawn.
- **Prompt**: "Canopy 9 to 13 blocks, understory shrubs of 2 to 3 blocks under a third of the trees, ferns and grass, leaf litter or moss carpet patches, one fallen log per 6 chunks."
- **In Minecraft**: one placed feature per layer, all in `vegetal_decoration`, tallest first.
- **Overuse**: a full understory everywhere blocks walking and fighting. Leave paths and clearings.

### Environment scan
`minecraft` · TR: ortam taraması
- **Meaning**: walks up or down from a point until it finds a wanted block.
- **Changes**: roots hang from real ceilings and mushrooms stand on real floors, not in mid-air.
- **Prompt**: "Scan up to 12 blocks for a solid ceiling through air only, then place hanging roots one block below."
- **In Minecraft**: `environment_scan` (`direction_of_search`, `max_steps` 1 to 32, `target_condition`, `allowed_search_condition`), then `random_offset`.
- **Overuse**: many tries with long scans cost generation time.

## Order and compatibility

### Generation step
`minecraft` · TR: üretim adımı
- **Meaning**: the 11 fixed phases in which features and structures are placed.
- **Changes**: rocks go in before plants, so grass grows around them and not under them.
- **Prompt**: "Boulders in `local_modifications`, ore in `underground_ores`, plants in `vegetal_decoration`."
- **In Minecraft**: `GenerationStep.Decoration`; `step` in biome modifiers.
- **Overuse**: do not pick `top_layer_modification` to "win"; it is for snow and ice.

### Feature order cycle
`minecraft` · TR: özellik sıra döngüsü hatası
- **Meaning**: a crash when two biomes list the same two features in opposite order in one step.
- **Changes**: naming it in the prompt prevents the most common biome-mod crash.
- **Prompt**: "Do not add vanilla placed features through biome modifiers; copy them under our namespace, and keep the vanilla order in our biome files."
- **In Minecraft**: NeoForge docs warn about it by name ("feature cycle violation"); the rule is vanilla, so it applies on every loader.
- **Overuse**: none.

### Biome modifier
`minecraft` · TR: biyom değiştirici
- **Meaning**: adds or removes features, spawns and carvers in existing biomes without replacing them.
- **Changes**: works beside other worldgen mods. AI often overwrites vanilla biome JSON and breaks them.
- **Prompt**: "Add it with a biome modifier on `#minecraft:is_taiga`; no vanilla biome file may be overwritten."
- **In Minecraft**: `data/<ns>/forge/biome_modifier` (Forge 1.20.1, types `forge:`), `data/<ns>/neoforge/biome_modifier` (NeoForge 1.21.1, types `neoforge:`), `BiomeModifications` in code on Fabric.
- **Overuse**: a modifier on all overworld biomes is a sign the content has no home.

## Ore

### Triangular height distribution
`minecraft` · TR: üçgen dağılım
- **Meaning**: most veins near one height, fewer above and below.
- **Changes**: gives players a "best level" to learn, as in vanilla. Uniform has none.
- **Prompt**: "Trapezoid from -40 to 40 so the peak is at y 0."
- **In Minecraft**: height provider `minecraft:trapezoid`; with no plateau it is a triangle.
- **Overuse**: common stone-like blobs are better uniform.

### Discard on air exposure
`minecraft` · TR: havaya açık blokları atma
- **Meaning**: the chance that an ore block touching air is not placed.
- **Changes**: valuable ore hides behind walls and mining pays off. Without it caves glitter.
- **Prompt**: "Common ore 0, valuable ore 0.5, buried ore 1.0."
- **In Minecraft**: `discard_chance_on_air_exposure` in `minecraft:ore`.
- **Overuse**: 1.0 on a starter ore makes new players think it is missing.

### Host rock
`general` · TR: yan kayaç, ana kaya
- **Meaning**: the rock an ore sits in. Vanilla large veins mark copper with granite and iron with tuff.
- **Changes**: players read the wall and follow the clue. Replaces ore dots with no context.
- **Prompt**: "Around each large tin vein put a calcite halo 1 to 3 blocks thick, visible in caves; about 1 vein in 40 chunks."
- **In Minecraft**: a second `minecraft:ore` feature with the filler block, or the vein fields `vein_toggle`, `vein_ridged`, `vein_gap` in a custom router. Vanilla's vein blocks are not configurable in JSON.
- **Overuse**: one clue per special ore. Do not give every ore a halo.

## Biomes

### Biome identity
`general` · TR: biyom kimliği
- **Meaning**: the few things that let a player name the place at a glance: a ground, a tree shape, a light colour, one sound, one creature.
- **Changes**: replaces a recolour, or a biome with ten new things at once.
- **Prompt**: "Identity in 5 lines: ground mud and moss, leaning alder, grey-green fog, frog sound at dusk, heron. Everything else stays vanilla."
- **In Minecraft**: biome `effects` colours, `grass_color_modifier` (`none`, `dark_forest`, `swamp`), features, `spawners`; sound goes to `minecraft-terms-sound`.
- **Overuse**: more than 5 signature items cancel each other.

### Sub-biome
`minecraft` · TR: alt biyom, biyom varyantı
- **Meaning**: a small variant inside a larger biome, like a clearing, a burned patch or an old-growth core.
- **Changes**: a long walk through one biome keeps changing.
- **Prompt**: "Two sub-biomes: burned alder (10%) and alder with ponds (15%); same trees and fog, one change each."
- **In Minecraft**: neighbouring climate parameters, usually split on `weirdness`; with TerraBlender put them in the same region.
- **Overuse**: tiny patches under about 60 blocks read as errors.

### Ecotone (transition zone)
`general` · TR: geçiş kuşağı
- **Meaning**: the strip where two plant communities overlap.
- **Changes**: borders fade over a distance. Replaces a line where all grass and trees switch at once.
- **Prompt**: "Between fen and forest: for 16 to 32 blocks mix both grounds in patches, thin the trees to a third, keep shrubs from both sides."
- **In Minecraft**: a small in-between biome (like vanilla sparse and windswept variants), or shared features at lower counts on both sides. Grass colour already blends by the player's biome blend setting.
- **Overuse**: some borders should be sharp: a cliff, a river, a cursed ring.

### Region weight
`minecraft` · TR: bölge ağırlığı
- **Meaning**: in TerraBlender, how much of the world uses your biome layout compared with vanilla and other mods.
- **Changes**: your biomes appear as a find and not as half the world.
- **Prompt**: "One overworld region, weight 2; replace only the climate slots next to swamp."
- **In Minecraft**: TerraBlender `Region` (Forge, NeoForge, Fabric). A higher weight means more of the world.
- **Overuse**: weight 10+ pushes vanilla and other mods out.
