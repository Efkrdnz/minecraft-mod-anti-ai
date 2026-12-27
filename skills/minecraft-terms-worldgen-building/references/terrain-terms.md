# Terrain and noise terms

Words for shaping land and its surface. Most mods should not write new noise:
reuse vanilla noise settings and spend the effort on surface rules and features.
These terms matter when you do make a dimension or a terrain mod.

Start with: spline, stone depth, steep slope exposure, noise threshold patches, 3D noise and overhangs.

Contents: density function, final density, continentalness / erosion / peaks and
valleys, spline, 3D noise, octaves, domain warping, ridged noise, surface rule,
stone depth, noise threshold, steep slope, vertical gradient, strata, scree,
noise caves and carvers.

## Shape

### Density function
`minecraft` · TR: yoğunluk fonksiyonu
- **Meaning**: a formula that gives a number for each position. Terrain, caves and climate are all built from them.
- **Changes**: terrain becomes data you can combine, instead of a Java loop over `Math.sin` or one Perlin height.
- **Prompt**: "Describe the terrain as density functions in JSON: a base height spline, a 3D noise added near the surface, a top and bottom fade."
- **In Minecraft**: `worldgen/density_function/*.json`, same on all loaders in 1.20.1 and 1.21.1.
- **Overuse**: a full custom router is weeks of tuning. For one odd valley use a structure or feature.

### Final density and noise router
`minecraft` · TR: son yoğunluk, gürültü yönlendirici
- **Meaning**: the router names which function does what job. `final_density` decides solid or empty: above 0 is stone, otherwise air or fluid.
- **Changes**: a change goes to the right place: hills in `final_density`, biome layout in the climate fields.
- **Prompt**: "Copy vanilla `overworld` noise settings, change only `final_density`, and keep `depth`, `continents`, `erosion` and `ridges` matching so biomes still line up with the land."
- **In Minecraft**: `noise_router` in `worldgen/noise_settings`. It holds `initial_density_without_jaggedness` up to 1.21.8; 1.21.9 replaced it with `preliminary_surface_level`.
- **Overuse**: if land and climate fields drift apart you get beaches on mountain tops.

### Continentalness, erosion, peaks and valleys
`minecraft` · TR: karasallık, erozyon, zirve-vadi değeri
- **Meaning**: three large maps. Continentalness: how far inland. Erosion: how flat. Peaks and valleys (made from "weirdness", the `ridges` field): local highs and lows.
- **Changes**: big readable regions (coast, plain, foothill, range) instead of the same bumps everywhere.
- **Prompt**: "High continentalness and low erosion give one long range; everywhere else erosion is high, so at least half the land is walkable plain."
- **In Minecraft**: router fields `continents`, `erosion`, `ridges`, and the same names in a biome's multi-noise parameters.
- **Overuse**: adding extremes to all three makes every place dramatic, so none is.

### Spline
`minecraft` · TR: eğri (spline)
- **Meaning**: a curve that turns a noise value into a height, with flat parts and steep parts where you want them.
- **Changes**: plateaus, shelves and sudden cliffs. Raw noise only gives soft rolling hills.
- **Prompt**: "Use a spline from continentalness to height: -0.2 to y 40, -0.1 to y 62, 0.0 to 0.3 almost flat at y 66 to 72, 0.5 to y 120."
- **In Minecraft**: density function `minecraft:spline` with `coordinate` and `points` (`location`, `value`, `derivative`).
- **Overuse**: many tight points make terraces that look like stairs.

### 3D noise and overhangs
`general` · TR: üç boyutlu gürültü, çıkıntı
- **Meaning**: noise that also changes with height, so land can curl over itself.
- **Changes**: overhangs, arches and undercut cliffs. A height map alone can never make these.
- **Prompt**: "Add 3D noise only between 20 blocks below and 30 above the surface, and only where erosion is low; overhangs on cliffs, none on plains."
- **In Minecraft**: `minecraft:old_blended_noise` or `minecraft:noise` added to a `y_clamped_gradient`.
- **Overuse**: strong 3D noise everywhere makes floating crumbs, the most common AI "floating island" look.

### Octaves (fractal noise, fBm)
`general` · TR: oktav, katmanlı gürültü
- **Meaning**: several noises added together, each finer and weaker.
- **Changes**: large hills with small roughness. One octave looks like smooth jelly.
- **Prompt**: "4 octaves, each half as strong and twice as fine as the one before."
- **In Minecraft**: `worldgen/noise/*.json` with `firstOctave` and `amplitudes`; one amplitude per octave, 0 skips one.
- **Overuse**: detail smaller than 2 to 3 blocks only makes single-block noise that is annoying to walk on.

### Domain warping
`general` · TR: alan bükme
- **Meaning**: shifting the coordinates with one noise before reading another.
- **Changes**: borders, ridges and rivers bend and fold instead of forming round blobs.
- **Prompt**: "Warp x and z by up to 30 blocks with a low-frequency noise before sampling the ridge noise."
- **In Minecraft**: `minecraft:shifted_noise` with `shift_x`, `shift_y`, `shift_z`; vanilla climate maps use it.
- **Overuse**: strong warp makes marble swirls that look like an effect, not land.

### Ridged noise
`general` · TR: sırt gürültüsü
- **Meaning**: the absolute value of a noise turned upside down, which gives sharp lines.
- **Changes**: connected mountain ridges or canyon networks instead of separate cones.
- **Prompt**: "Build the range from ridged noise so peaks join along a crest 200+ blocks long, with 2 passes."
- **In Minecraft**: combine `minecraft:abs`, `minecraft:mul` by -1 and `minecraft:add`. The `ridges` router field is folded in a similar way for peaks and valleys.
- **Overuse**: used at one scale only, it looks like cracked mud from above.

## Surface

### Surface rule
`minecraft` · TR: yüzey kuralı
- **Meaning**: the ordered list that decides which block covers the stone: grass, sand, gravel, bare rock.
- **Changes**: a biome with its own ground. Replaces "same grass, other sky colour" or a flat sheet of one custom block.
- **Prompt**: "Surface rules for the fen: mud on 30% of the floor in noise patches, grass elsewhere, mud 3 deep under water, bare stone on steep faces."
- **In Minecraft**: `surface_rule` in noise settings; classes `SurfaceRules` (Mojang) / `MaterialRules` (Yarn). First match wins. For new overworld biomes, add rules through TerraBlender instead of replacing vanilla noise settings.
- **Overuse**: more than about 3 surface blocks in one biome reads as noise.

### Stone depth (soil layers)
`minecraft` · TR: yüzey derinliği, toprak katmanı
- **Meaning**: how many blocks below the surface a rule still applies.
- **Changes**: cliffs and holes show topsoil, subsoil, then rock. AI output often has one block of cover right on stone.
- **Prompt**: "1 block podzol, 3 to 4 blocks coarse dirt, then stone; no grass on cave floors."
- **In Minecraft**: condition `stone_depth` with `offset`, `add_surface_depth`, `secondary_depth_range`, `surface_type` floor or ceiling. In code: `SurfaceRules.ON_FLOOR`, `UNDER_FLOOR`, `DEEP_UNDER_FLOOR`. `above_preliminary_surface` keeps grass out of caves.
- **Overuse**: very deep custom soil hides ores and annoys miners.

### Noise threshold patches
`minecraft` · TR: gürültü eşiği, yama yama yüzey
- **Meaning**: use block A where a noise lies between two values, block B elsewhere.
- **Changes**: ground cover in connected patches with soft shapes, not single random blocks.
- **Prompt**: "Coarse dirt where the surface noise is above 0.2, so patches are 5 to 15 blocks wide and cover about a third."
- **In Minecraft**: surface condition `noise_threshold` (`noise`, `min_threshold`, `max_threshold`).
- **Overuse**: a very fine noise turns back into salt and pepper.

### Steep slope exposure
`general` · TR: dik yamaçta çıplak kaya
- **Meaning**: soil cannot stay on steep faces, so rock shows.
- **Changes**: cliffs read as cliffs. Replaces grass blocks stacked up a vertical wall.
- **Prompt**: "Faces that rise 3+ blocks in 1 show stone and andesite; grass only on ledges 2+ wide."
- **In Minecraft**: surface condition `minecraft:steep`. It only detects north and east facing slopes, so also cover cliffs with a noise band or a height rule.
- **Overuse**: on low hills it leaves grey scars.

### Vertical gradient
`minecraft` · TR: dikey geçiş
- **Meaning**: a random mix between two heights, from always A to always B.
- **Changes**: a snow line, moss line or stone change that fades. A hard Y line is a typical script mark.
- **Prompt**: "Change stone to deepslate between y 8 and y 0; start the ash layer fully at y 90 and fade it out by y 104."
- **In Minecraft**: `vertical_gradient` with `random_name`, `true_at_and_below`, `false_at_and_above`. Vanilla uses it for bedrock and deepslate. It works on fixed heights, not on distance from the surface.
- **Overuse**: a fade over 40 blocks looks like static.

### Strata
`general` · TR: kaya katmanları
- **Meaning**: visible layers of different rock.
- **Changes**: a cliff gets a history and a sense of scale.
- **Prompt**: "Bands of 2 to 6 blocks: stone, tuff, stone, calcite 1 block, andesite; every band drifts 1 to 3 blocks up or down along the cliff."
- **In Minecraft**: `minecraft:bandlands` gives the badlands terracotta bands only. For your own, use several `y_above` conditions or noise in the rules; on small cliffs, place it as structure pieces.
- **Overuse**: equal thickness and strong contrast make a striped sweater. Keep neighbours close in brightness.

### Scree (talus)
`general` · TR: yamaç molozu, döküntü
- **Meaning**: broken rock gathered at the foot of a cliff.
- **Changes**: the cliff meets the ground through a slope instead of a clean right angle.
- **Prompt**: "At cliff feet add a gravel and cobble slope 3 to 6 blocks long, less steep than the cliff, larger boulders at the bottom edge."
- **In Minecraft**: `disk` for gravel, `forest_rock` for boulders, or a terraced piece. No vanilla rule finds cliff feet; a custom feature or hand-built piece does it best.
- **Overuse**: on every hill it looks like a quarry.

## Underground

### Noise caves and carvers
`minecraft` · TR: gürültü mağaraları, oyucular
- **Meaning**: noise caves come from the density itself: "cheese" (big rooms), "spaghetti" (long tunnels), "noodle" (thin tunnels). Carvers are the older dug tunnels and ravines.
- **Changes**: naming the type gives the right space: a hall for a boss, a crawl for tension.
- **Prompt**: "In this dimension keep cheese caves with pillars, remove canyons, and keep noodle caves only below y 0."
- **In Minecraft**: cave density functions in the router; carvers in the biome's `carvers` (`minecraft:cave`, `cave_extra_underground`, `canyon`). NeoForge 1.21.1 has `neoforge:add_carvers` and `neoforge:remove_carvers`.
- **Overuse**: too much cave under the surface breaks structures and makes sinkholes.
