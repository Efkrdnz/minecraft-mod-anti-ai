# Sources

Read in December 2026 unless noted. Text in this skill is in our own words.

## Game design
- Jens Bergensten, Minecraft Game Design, Complete Edition, 2019 (scanned copy, marked for internal use; its origin was not confirmed separately): https://archive.org/stream/minecraft-game-design/Minecraft_Game_Design_-_Complete_Edition_djvu.txt (multi-purpose items, no HUD text, player builds the world)
- Quark, project goal: https://quarkmod.net/ (vanilla-plus)
- Create, project page: https://www.curseforge.com/minecraft/mc-mods/create (design choices left to the player, not played inside UIs)
- Balance, power curve, dominant strategy, counterplay, hits to kill: https://gamedesignskills.com/game-design/game-balance/
- Taps and sinks: https://gamedesignskills.com/game-design/economy-design/
- Game balance, feedback loops, cost curve: https://en.wikipedia.org/wiki/Buff_(gaming)
- Soren Johnson, Water Finds a Crack: https://www.designer-notes.com/game-developer-column-17-water-finds-a-crack/
- Sidegrades: https://game-wisdom.com/?p=8499
- Interesting decisions (Sid Meier, GDC 2012): https://gamedeveloper.com/design/gdc-2012-sid-meier-on-how-to-see-games-as-sets-of-interesting-decisions
- Complexity versus depth: https://www.gamedeveloper.com/design/design-101-complexity-vs-depth
- Distinct function of units (Harvey Smith): https://www.witchboy.net/?p=23
- Design pillars: https://gamedeveloper.com/design/design-pillars-the-core-of-your-game
- Core loops: https://create.roblox.com/docs/production/game-design/core-loops
- Emergent gameplay: https://en.wikipedia.org/wiki/Emergent_gameplay
- Feature creep: https://en.wikipedia.org/wiki/Feature_creep
- Vertical slice: https://hacknplan.com/blog/understanding-vertical-slicing
- Tutorials (George Fan, GDC 2012): https://gamedeveloper.com/design/gdc-2012-10-tutorial-tips-from-i-plants-vs-zombies-i-creator-george-fan
- Bad luck mitigation: https://oldschool.runescape.wiki/w/Dry_Protection
- Power creep: https://hearthstone.wiki.gg/wiki/Power_creep
- Diminishing returns: https://math.vu.nl/~eliens/demo/pattern-diminishingreturns.html
- Double or halve: https://notesbylex.com/doubling-or-halving-as-a-game-balancing-technique
- Health from time to kill, armor and DPS formulas: https://gamedeveloper.com/design/the-craft-of-game-systems-practical-examples
- Count hits, not numbers: https://unity.com/blog/difficulty-and-balancing-in-video-games
- Modpack gating and unification: https://ggservers.com/blog/how-to-make-your-mixed-minecraft-modpack-cohesive-balanced-and-built-to-last/

## Vanilla data
- https://minecraft.wiki/w/Tiers, https://minecraft.wiki/w/Sword, https://minecraft.wiki/w/Armor
- https://minecraft.wiki/w/Loot_table, https://minecraft.wiki/w/Advancement_definition
- Armor formula: https://www.minecraftmaps.com/tools/armor-protection-calculator (the page leaves out the limit of 20, which we added from known vanilla behaviour)
- Attributes and operations: https://minecraft.fandom.com/wiki/Attribute, old operation names from the 1.16.5 Forge javadoc (same names in 1.20.1 by our knowledge): https://nekoyue.github.io/ForgeJavaDocs-NG/javadoc/1.16.5/net/minecraft/entity/ai/attributes/AttributeModifier.Operation.html
- Bow: https://minecraft.wiki/w/Bow
- Renewable resources: https://minecraft.fandom.com/wiki/Renewable_resource

## NeoForge 1.21.1
- Base: https://docs.neoforged.net/docs/1.21.1/ with pages `concepts/registries`, `concepts/events`, `items/datacomponents`, `items/mobeffects`, `datastorage/attachments`, `datastorage/saveddata`, `datastorage/codecs`, `networking/payload`, `resources/`, `resources/server/tags`, `resources/server/datamaps/`, `resources/server/recipes/`, `resources/server/conditions/`, `resources/server/loottables/`, `resources/server/loottables/glm`, `resources/server/damagetypes`, `resources/server/advancements/`, `inventories/capabilities/`, `blockentities/`, `misc/config/`, `misc/gametest/`, `advanced/accesstransformers/`, `gettingstarted/modfiles/`
- Sides, structure, versioning: https://docs.neoforged.net/docs/concepts/sides, https://docs.neoforged.net/docs/gettingstarted/structuring/, https://docs.neoforged.net/docs/gettingstarted/versioning/
- Folder renames and ResourceLocation changes in 1.21: https://docs.neoforged.net/primer/docs/1.21/
- PayloadRegistrar, GameRules, RecipeManager: https://nekoyue.github.io/ForgeJavaDocs-NG/javadoc/1.21.x-neoforge/

## Forge 1.20.1
- https://docs.minecraftforge.net/en/1.20.1/ with `misc/config/`, `datastorage/saveddata/`, `resources/server/tags/`, `advanced/accesstransformers/`, `datagen/`, `gettingstarted/modfiles/`
- Newer page versions, same topic: https://docs.minecraftforge.net/en/latest/networking/simpleimpl/, https://docs.minecraftforge.net/en/latest/datastorage/capabilities/, https://docs.minecraftforge.net/en/latest/resources/server/glm/, https://docs.minecraftforge.net/en/latest/concepts/sides/, https://docs.minecraftforge.net/en/1.20.x/misc/gametest/
- Soft dependency pattern: https://forums.minecraftforge.net/topic/99156-116-soft-dependency-for-a-mod-running-code-if-a-mod-is-loaded

## Fabric
- 1.21.1 API docs: https://maven.fabricmc.net/docs/fabric-api-0.110.0+1.21.1/net/fabricmc/fabric/api/networking/v1/ServerPlayNetworking.html, https://maven.fabricmc.net/docs/fabric-api-0.110.0+1.21.1/net/fabricmc/fabric/api/loot/v3/LootTableEvents.html, https://maven.fabricmc.net/docs/fabric-api-0.110.0+1.21.1/net/fabricmc/fabric/api/gamerule/v1/GameRuleRegistry.html, https://maven.fabricmc.net/docs/fabric-api-0.116.17+1.21.1/net/fabricmc/fabric/api/attachment/v1/AttachmentRegistry.html
- Also https://maven.fabricmc.net/docs/fabric-api-0.110.0+1.21.1/net/fabricmc/fabric/api/attachment/v1/AttachmentRegistry.Builder.html, https://maven.fabricmc.net/docs/fabric-api-0.110.0+1.21.1/net/fabricmc/fabric/api/gamerule/v1/GameRuleFactory.html, https://maven.fabricmc.net/docs/fabric-api-0.97.9+1.21/net/fabricmc/fabric/api/event/registry/DynamicRegistries.html
- Damage type tags: https://wiki.fabricmc.net/tutorial:damagetypes
- Guides for the current version (names can differ from 1.21.1): https://docs.fabricmc.net/develop/networking, https://docs.fabricmc.net/develop/events/, https://docs.fabricmc.net/develop/saved-data, https://docs.fabricmc.net/develop/serialization/data-attachments, https://docs.fabricmc.net/develop/data-generation/setup, https://docs.fabricmc.net/develop/automatic-testing, https://docs.fabricmc.net/develop/resource-conditions, https://docs.fabricmc.net/develop/class-tweakers/access-widening
- Mixins: https://wiki.fabricmc.net/tutorial:mixin_choosing_the_right_mixin, https://wiki.fabricmc.net/tutorial:modding_tips
- Access widening: https://wiki.fabricmc.net/tutorial:accesswidening
- Common tags: https://wiki.fabricmc.net/community:common_tags

## Mixins, tools, code quality
- MixinExtras: https://www.github.com/LlamaLad7/MixinExtras
- Mixin callback injectors: https://github.com/SpongePowered/Mixin/wiki/Advanced-Mixin-Usage---Callback-Injectors
- Mixin compatibility advice: https://gist.github.com/TelepathicGrunt/3784f8a8b317bac11039474012de5fb4
- JEI plugin system: https://deepwiki.com/mezz/JustEnoughItems/3-plugin-system
- spark, the tick loop: https://spark.lucko.me/docs/guides/The-tick-loop
- MultiLoader Template: https://github.com/jaredlll08/MultiLoader-Template
- MCreator performance: https://mcreator.net/wiki/how-make-high-performance-minecraft-mods
- MCreator and custom code: https://mcreator.net/wiki/combining-mcreator-generated-code-custom-code
- Large class, speculative generality: https://refactoring.guru/smells/large-class, https://refactoring.guru/smells/speculative-generality
- GitClear duplication numbers: https://thenewstack.io/ai-coding-duplication-rose/
- How a mod reviewer spots AI mods (The Sims, not Minecraft): https://www.patreon.com/waffle_mix_ins/posts/spotting-ai-mods-173180667

## Not confirmed (check before relying on it)
Written from general knowledge, with no source page read for this pass:
- (Confirmed at the merge in the loaders' source: NeoForge `DeferredRegister#addAlias`, Forge `MissingMappingsEvent`, and that both loaders open `GameRules.BooleanValue.create` through their access transformers.)
- The JEI entrypoint name on Fabric.
- `level.scheduleTick`, `player.getCooldowns()`, and the helper classes named in the duplicate code entry.
- "15%", "300 lines", "0.5 ms" and similar limits in prompt lines are starting values we chose, not published rules.
