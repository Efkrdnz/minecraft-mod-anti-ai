# Sources

Read on 27 December 2026. Text in this skill is in our own words. The Turkish
wordings are ours, chosen to be clear to Turkish modders; they are not official
translations. Prompt numbers (sizes, chances, counts) are starting points, not
facts from a source, unless the entry says "vanilla".

The Minecraft Wiki pages were read in a November 2025 copy of the wiki, so they
describe a version later than 1.21.1. Version differences were checked against
the Yarn, NeoForge and mappings pages below where possible.

## Minecraft, official or primary
- Terrain adaptation values, jigsaw fields: https://learn.microsoft.com/en-us/minecraft/creator/reference/content/worldgenreference/examples/jigsawjigsawstructures (Bedrock page, same concept names)
- Jigsaw vocabulary: https://learn.microsoft.com/en-us/minecraft/creator/documents/structures/introductiontojigsawstructures
- Processors and predicates, `capped` uses `limit`: https://learn.microsoft.com/en-us/minecraft/creator/reference/content/worldgenreference/examples/jigsawprocessors
- 1.20.1 has four terrain adaptation values: https://maven.fabricmc.net/docs/yarn-1.20.1+build.1/net/minecraft/world/gen/StructureTerrainAdaptation.html
- 1.20 jigsaw fields: https://maven.fabricmc.net/docs/yarn-1.20+build.1/net/minecraft/world/gen/structure/JigsawStructure.html
- `poolAliases`, `liquidSettings`, padding per version: https://mappings.dev/history/8f50765884.html
- Capped processor in 1.20: https://maven.fabricmc.net/docs/yarn-1.20+build.1/net/minecraft/structure/processor/CappedStructureProcessor.html
- Position predicate fields: https://maven.fabricmc.net/docs/yarn-1.20.2+build.1/net/minecraft/structure/rule/AxisAlignedLinearPosRuleTest.html
- Vanilla degradation list names: https://nekoyue.github.io/ForgeJavaDocs-NG/javadoc/1.21.x-neoforge/net/minecraft/data/worldgen/ProcessorLists.html
- Surface rule helpers: https://nekoyue.github.io/ForgeJavaDocs-NG/javadoc/1.21.x-neoforge/net/minecraft/world/level/levelgen/SurfaceRules.html
- Noise threshold state provider: https://maven.fabricmc.net/docs/yarn-1.20.4+build.1/net/minecraft/world/gen/stateprovider/NoiseThresholdBlockStateProvider.html
- Biome modifiers and feature cycle warning: https://docs.neoforged.net/docs/1.21.1/worldgen/biomemodifier
- Loot pools, weight, quality, empty: https://docs.neoforged.net/docs/1.21.1/resources/server/loottables/
- Limit of 116 with terrain adaptation (1.19.3 and later, works as intended): https://bugs-legacy.mojang.com/browse/MC-260561
- Walking speed 4.317 blocks per second: https://minecraft.fandom.com/wiki/Walking
- Jigsaw depth 7 and 20: https://bugs-legacy.mojang.com/browse/MC-267732
- Trial chamber design, atrium as a break: https://www.minecraft.net/tr-tr/article/chamber-secrets
- Seven-block rule, river banks, erosion (BlueNerd's tips): https://www.minecraft.net/en-us/article/tutorial--tips-for-landscaping-and-terraforming
- Depth, recessed doors, panes, mixed stone (Avomance's tips): https://www.minecraft.net/de-de/article/make-your-houses-better

## Minecraft Wiki (November 2025 copy) and other references
- https://wiki.ronlab.site/content/minecraftwiki_en_all_maxi_2025-11/Custom_structure
- https://wiki.ronlab.site/content/minecraftwiki_en_all_maxi_2025-11/Structure_set (vanilla spacing table)
- https://wiki.ronlab.site/content/minecraftwiki_en_all_maxi_2025-11/Processor_list
- https://wiki.ronlab.site/content/minecraftwiki_en_all_maxi_2025-11/Jigsaw_Structure
- https://wiki.ronlab.site/content/minecraftwiki_en_all_maxi_2025-11/Placed_feature
- https://wiki.ronlab.site/content/minecraftwiki_en_all_maxi_2025-11/Density_function
- https://wiki.ronlab.site/content/minecraftwiki_en_all_maxi_2025-11/Noise_router
- https://wiki.ronlab.site/content/minecraftwiki_en_all_maxi_2025-11/Surface_rule
- https://minecraft.fandom.com/wiki/Custom_world_generation/template_pool (legacy and single element, weight 1 to 150, fallback)
- https://minecraft.fandom.com/wiki/Custom_biome
- https://minecraft.wiki/w/Terrain and https://minecraft.wiki/w/Tutorial%3AArchitectural_terms
- https://docs.xenondevs.xyz/nova/addon/worldgen/features/placed-feature/ (modifier order)
- https://docs.xenondevs.xyz/nova/addon/worldgen/features/configurations/vegetation-patch
- https://gist.github.com/ByteZ1337/31f10b0052f44acfc177f40a0f0fe9cd (heightmaps)
- https://github-wiki-see.page/m/Glitchfiend/TerraBlender/wiki/Getting-started (region weight)
- https://dawnosaur.substack.com/p/how-minecraft-generates-worlds-you (summary of Henrik Kniberg's talks)

## Builders
- https://westeroscraft.com/docs/building/fundamentals/gradients and its pages on exteriors, layout and foundation, interiors, research and planning (gradients, "sandwiching", structural reason for depth, foundations)
- https://conquestreforged.com/guides/gradients (cluster, splattering, drip stains, squinting)
- https://craftdex.net/fr/articles/the-architecture-of-builds (massing, silhouette, 60/30/10, odd widths, depth rule for walls over 5 wide)
- https://planetminecraft.com/blog/axewemolgas-building-lessons-2-part-i-detail-flow-amp-texture-for-detail/ (overdetail, detail with a purpose)
- https://www.planetminecraft.com/blog/how-to-become-a-better-builder-basic-depth-and-detail/
- https://bricknerd.com/home/from-noise-to-narrative-detail-distribution-in-lego-mocs-2-2-26 (LEGO, same problem: resting areas)

## Level design, architecture, landscape
- Environmental storytelling, Worch and Smith, GDC 2010: https://slidetodoc.com/level-design-workshop-what-happened-here-environmental-storytelling/ and https://www.gdcvault.com/play/1012647
- Weenie, choked space, narrow and wide, from Scott Rogers' Disneyland talk: https://craphound.com/disneylandleveldesign.txt
- Weenies in Super Mario Odyssey: https://gamedeveloper.com/design/what-mario-learned-from-mickey-mouse---part-3-decision-making-and-weenies
- Triangle rule, reveal: https://gist.github.com/idbrii/e39fe96279aa1670319bfa521d907399 and https://gmtk.substack.com/p/how-nintendo-solved-zeldas-open-world
- Landmark, reward and denial, breadcrumbs: https://unity.com/blog/level-design-basics
- Arrival, circulation: https://gamedeveloper.com/design/excerpts-from-an-architectural-approach-to-level-design
- Focal point, asymmetry: https://gamedeveloper.com/design/composition-in-level-design
- Massing, sightlines: https://methods-and-tools-for-level-design.netlify.app/massing
- Prospect and refuge: https://gamedeveloper.com/design/prospect-and-refuge
- Loops: https://developer.valvesoftware.com/wiki/Loops_(level_design)
- Paths, edges, districts, nodes, landmarks: https://gamedeveloper.com/design/realism-and-legibility-in-open-world-level-design
- 40 second rule: https://www.tweaktown.com/news/59420/witcher-3s-40-second-rule-kept-players-engaged/index.html
- Kit, hero piece, art fatigue: https://gamedeveloper.com/design/skyrim-s-modular-approach-to-level-design
- Loot tables: https://www.gamedeveloper.com/design/defining-loot-tables-in-arpg-game-design
- Motivated light: https://www.studiobinder.com/blog/what-is-motivated-lighting/
- Vernacular style: https://www.ebsco.com/research-starters/architecture/vernacular-architecture
- Domain warping: https://iquilezles.org/articles/warp · fBm, ridged noise: https://thebookofshaders.com/13/
- Minimum distance, jittered grid: https://gamedeveloper.com/business/random-scattering-creating-realistic-landscapes
- Ecotone: https://en.wikipedia.org/wiki/Ecotone · Forest layers: https://en.wikipedia.org/wiki/Stratification_(vegetation)
- Scree: https://en.wikipedia.org/wiki/Scree · Desire path: https://en.wikipedia.org/wiki/Desire_path

## How well-regarded mods describe themselves
- Structory (ruins, quiet stories through structures): https://www.curseforge.com/minecraft/mc-mods/structory
- William Wythers' Overhauled Overworld (sub-biomes, transitions): https://www.curseforge.com/projects/921022
- Tectonic (large landforms): https://modrinth.com/mod/tectonic
- YUNG's Better Strongholds (15+ rooms, true to vanilla themes): https://www.curseforge.com/projects/480684

## Checked at the merge (27 December 2026)
Read in the 1.21.1 game data extract at https://github.com/misode/mcmeta: `outpost_rot` integrity 0.05,
villages 34 / 8 with salt 10387312, pillager outposts 32 / 8 with a 10-chunk exclusion zone around villages.

## Not confirmed: check in your version's files
- Vanilla JSON could not be opened from the game jar here. These come from general knowledge of the game, not from a page read for this skill:
  - `firstOctave` / `amplitudes` in noise files and the `would_survive` predicate name.
  - `random_selector`, `noise_provider`, `dual_noise_provider`, `exploration_map` and `set_damage` field layouts.
  - Eye height of 1.62 blocks.
- `spread_type: triangular`: the wiki lists it for monuments and mansions but does not explain it, so the entry only says that it exists.
- `linear_pos` and `axis_aligned_linear_pos` in Java 1.20.1 and 1.21.1: class pages were listed for 1.20, 1.20.2, 1.21.3 and later, not for the two exact versions.
- The wiki copy says `integrity` is the chance to remove a block and `capped` takes `value`. This skill says share kept and `limit`, as the class fields, Microsoft's page and the skill `minecraft-worldgen-structures` do.
