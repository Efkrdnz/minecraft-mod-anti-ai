# Vague prompt to precise prompt

Copy the second version and change the nouns and numbers. Terms are bold so you
can look them up. State loader and version first; it is left out here to save space.

## 1. A ruin
**Vague**: "Make an ancient ruined temple with lots of detail."
**Precise**: "Make a small ruined shrine for savanna and badlands edge. **Footprint** 9x11, **symmetrical plan** broken by a collapsed left side. **Ruin logic**: roof gone except one beam, left wall steps from 5 to 1, rubble of the same sandstone in a slope. **Gradient** in 3 steps, darkest at the base. **Negative space**: back wall plain except one niche. **Focal point**: the empty statue base, lit by the hole in the roof. **Themed loot**: 1 pot with clay and a bowl. Three hand-built variants plus light `block_rot` 0.92 on the top rows."
**Why**: ruin logic replaces random holes. Focal point and negative space stop detail on every wall. A shrine may be symmetrical, so the damage does the breaking.

## 2. A village house
**Vague**: "Build a nice medieval house."
**Precise**: "Build a cooper's house for plains. **Massing**: main house 7x9, open workshop lean-to half as high. **Bays** of 3 between log posts, posts 1 block forward (**relief**). **Plinth** of cobble 1 high above ground and 3 below. Roof 45 degrees, **eaves** 1 block, chimney off centre. **Palette** 60% white terracotta and birch, 30% dark oak, 10% cobble. **Functional interior**: work floor with barrels, bed upstairs. At most 3 detail block types per wall."
**Why**: the trade decides rooms and props. Bays and relief give order and shadow. The last line is the limit against overdetail.

## 3. A dungeon
**Vague**: "Create a big dungeon with many rooms, traps and treasure."
**Precise**: "Create a flooded salt mine, 9 to 14 rooms by jigsaw, depth 6. **Arrival**: timber gate and a 2-wide **choke point**. **Kit**: 7x7 rooms, connector 3 wide, 4 room types, 12 prop pieces. **Loop**: the lift shaft in the start piece reaches both levels. **Pacing**: a quiet room after every 2 fights. **Fallback** pool with 3 **terminators** (rubble, flooded dip, boarded wall). **Risk-reward**: supplies in open barrels, one hidden cache behind the pump. `encapsulate`, y -30 to 10 (on 1.20.1 use `bury`)."
**Why**: a jigsaw cannot close loops itself, so the start piece does it. Terminators stop cut-open corridors.

## 4. Too many structures
**Vague**: "Make my structures rarer but still easy to find."
**Precise**: "List all structure sets with **spacing**, **separation**, **salt**, **frequency** and biome tag. Target a **discovery interval** of one small site per 5 minutes and one major site per 20 minutes of walking (4.3 blocks per second). Unique salts. **Exclusion zone** of 6 chunks around villages. Make the major site a **landmark** 20 blocks above the trees, and place 3 to 5 **breadcrumb** cairns around it."
**Why**: rarity and visibility are two separate controls. The interval turns "rarer" into a number.

## 5. A biome
**Vague**: "Add a mystical forest biome that looks natural."
**Precise**: "Add an alder fen. **Biome identity**: mud and moss ground, leaning alders, grey-green fog, frogs at dusk, one heron. **Vegetation layers**: canopy 8 to 11, shrubs under a third of the trees, ferns, moss carpet. **Clumping**: groves of 8 per chunk and clearings 40+ blocks wide. **Random selector**: 60% normal, 25% leaning, 10% broken, 5% large. **Surface rules**: mud in noise patches on a third of the floor, 3 deep under water. **Ecotone** 24 blocks to forest. Grass colour within 10% of vanilla swamp."
**Why**: "mystical" gives purple fog and glowing plants. Five identity items are enough to name the place.

## 6. Terrain for a dimension
**Vague**: "Make cool terrain with floating islands and mountains."
**Precise**: "Start from vanilla `overworld` noise settings. One mountain chain per about 3000 blocks from **ridged noise**, bent by **domain warping** of 30 blocks. A **spline** keeps 60% of the land between y 64 and 80. **3D noise** only on slopes, so **overhangs** appear on cliffs and never on plains. **Steep slope exposure** with **strata** of stone, tuff and andesite, and **scree** at cliff feet. No loose floating blocks smaller than 30."
**Why**: naming where the drama is not allowed makes the mountains matter.

## 7. An ore
**Vague**: "Add a rare glowing crystal ore."
**Precise**: "Add tin between copper and iron in value. Vein size 9, 10 tries per chunk, **triangular height** -24 to 72, **air exposure** discard 0. One large vein per 40 chunks with a calcite **host rock** halo as the clue. Stone and deepslate variants, no glow. Add it by **biome modifier** in `underground_ores`."
**Why**: a host rock gives a reason to look at cave walls. Glow is replaced by a readable clue.

## 8. Decoration that repeats
**Vague**: "Scatter some rocks and logs around for detail."
**Precise**: "Boulders: 3 variants, 1 in 12 chunks on plains, 2 per chunk on windswept hills, in step `local_modifications`. Logs: **rarity filter** 1 in 6 chunks, forest only, 4 lengths, half with moss on top. Both with `in_square`, heightmap without leaves, `biome` last. Large trees use **minimum distance** 8 so trunks never touch. Leave half of all chunks with nothing."
**Why**: empty chunks make the filled ones readable. The modifier order avoids chunk-corner stacks.

## 9. A wall that looks AI-made
**Vague**: "The wall looks flat, add more variety."
**Precise**: "Fix this wall without new materials. First **relief**: posts 1 forward, windows 1 back with a stair sill. Then replace **splatter** with **clusters**: mossy groups of 3 to 7 on the lowest 2 rows and under the windows. Keep the middle third plain (**negative space**). Add a **string course** at the floor line. Show me a grayscale picture for the **value** check."
**Why**: variety was already the problem. Depth comes first, then fewer and grouped variants.

## 10. A story without text
**Vague**: "Add lore to the abandoned camp."
**Precise**: "Tell this with objects only: 3 trappers, one fell ill, two left for help and did not return. **Environmental storytelling**: 3 beds, one with a bucket and stew bowl beside it; 2 empty armour stands; a **desire path** leading out and fading after 20 blocks; a cold campfire. One **vignette** 40 blocks along the path: a dropped pack. **Themed loot**: string, 2 rabbit hides, a worn crossbow. No books, no signs, no skeletons."
**Why**: events in order give each object a reason. The bans remove the usual shortcuts.

## 11. A forest village
**Vague**: "Add a natural looking village to the forest."
**Precise**: "Add a woodcutters' village for the taiga. **Siting**: in a felled clearing, no stream needed. **Node**: the saw yard in the middle. 5 to 8 houses; **vernacular style**: spruce, broken stone, moss. **Projection**: houses `rigid`, paths `terrain_matching`. **Desire path** 1 to 2 blocks wide, its end fading into grass. **Empty pool element** around 40%, so that each village has its own plan. **Spacing** 38 / 12, **exclusion zone** of 8 chunks to vanilla villages. Never two of the same house side by side; prepare at least 5 house pieces."
**Why**: "natural" becomes a reason for the place, a centre and uneven paths. The terms match the JSON fields.

## Fill-in template

```
Loader and version:
What it is, who used it, why here:            (siting)
How often, which biomes, near or away from:   (spacing / separation, biome tag, exclusion zone)
How it meets the ground:                      (terrain adaptation, foundation, void)
Volumes and outline:                          (massing, footprint, silhouette)
Palette with shares, wear and where:          (60/30/10, clusters, weathering or ruin logic)
How it is noticed, what it tells:             (landmark or reveal, storytelling, loot)
What differs between copies:                  (pools, empty element, processors)
Limit:                                        (one "no more than")
Test:                                         (slope, two copies, silhouette)
```
