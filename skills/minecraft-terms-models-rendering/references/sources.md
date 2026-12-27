# Sources

Checked on 2026-12-27. Entries are written in our own words. `general` and `minecraft` in the entries
say whether a term comes from game development and art, or from Minecraft itself.

## Measurements

Counted by script from the vanilla 1.21.1 model and blockstate JSON (misode/mcmeta, branch
`1.21.1-summary`, a public extract of the game's data): 308 block models that define their own
`elements`, 1017 elements, 1062 blockstate files. Model inheritance was not multiplied, so a
template used by 16 colors counts once. A face counts as 1:1 when its UV size is within 0.5 of
its size in pixels. The 1.20.1 data gives the same median (2) and maximum (16) for elements.
Mobs, chests, beds and other code-drawn models are not in these numbers.
- https://github.com/misode/mcmeta

Shader behaviour (alpha cut at 0.1 and 0.5, no light and no hurt tint in `eyes`, direction
shading kept in `entity_translucent_emissive`, 0.4 ambient and 0.6 light power for entities) was
read in the 1.21.1 `shaders/core` and `shaders/include` files of the same extract.

## Official documentation and source code

- NeoForge 1.21.1, models, blockstates, render types, extra face data: https://docs.neoforged.net/docs/1.21.1/resources/client/models/
- NeoForge 1.21.1, model loaders: https://docs.neoforged.net/docs/1.21.1/resources/client/models/modelloaders
- NeoForge 1.21.1, baked models and perspectives: https://docs.neoforged.net/docs/1.21.1/resources/client/models/bakedmodel
- NeoForge 1.21.1, block entity renderers: https://github.com/neoforged/Documentation/blob/main/versioned_docs/version-1.21.1/blockentities/ber.md
- NeoForge 1.21.4, entity models and CubeDeformation: https://docs.neoforged.net/docs/1.21.4/entities/renderer
- NeoForge source 1.21.1 (AO rule in `ModelBlockRenderer.java.patch`, face shade in `QuadLighter`,
  `IBlockEntityRendererExtension`, `NamedRenderTypeManager`): https://github.com/neoforged/NeoForge/tree/1.21.1
- NeoForge, new light pipeline: https://neoforged.net/news/enhanced-ao/
- Forge 1.20.x, render types: https://docs.minecraftforge.net/en/1.20.x/rendering/modelextensions/rendertypes/
- Forge 1.20.x, face data: https://github.com/MinecraftForge/Documentation/blob/1.20.x/docs/rendering/modelextensions/facedata.md
- Forge source 1.20.1 (`IForgeBlockEntity`, `SeparateTransformsModel`, `ForgeHooksClient`): https://github.com/MinecraftForge/MinecraftForge/tree/1.20.1
- Fabric docs 1.21.1, block entity renderers and block entities: https://github.com/FabricMC/fabric-docs/tree/main/versions/1.21.1/develop/blocks
- Fabric wiki, block appearance: https://wiki.fabricmc.net/tutorial:blockappearance
- Fabric API source 1.21.1 (`BlockRenderLayerMap`, `MaterialFinder`, `CoreShaderRegistrationCallback`,
  `BuiltinItemRendererRegistry`, `ModelLoadingPlugin`): https://github.com/FabricMC/fabric-api/tree/1.21.1
- Minecraft Wiki, model format and its version history: https://minecraft.wiki/w/Model
- Minecraft Wiki, light and light-emitting blocks: https://minecraft.wiki/w/Light , https://minecraft.wiki/w/Light-emitting_blocks
- Class and method names 1.21.1: https://mappings.dev/1.21.1/net/minecraft/client/renderer/RenderType.html ,
  https://mappings.dev/1.21.1/net/minecraft/world/level/block/state/BlockBehaviour.html
- `FULL_BRIGHT` value and element limits: https://nekoyue.github.io/ForgeJavaDocs-NG/javadoc/1.20.6-neoforge/constant-values.html
- Known gap bug: https://bugs-legacy.mojang.com/browse/MC-73186

## Modelling and art

- Blockbench, Minecraft style guide (few elements, detail in the texture, 1:1 pixels, mixels, no
  stepped curves): https://www.blockbench.net/wiki/guides/minecraft-style-guide/
- Blockbench, overview and tips (box UV, inflate, pivots, z-fighting, views): https://www.blockbench.net/wiki/guides/blockbench-overview-tips
- Blockbench, formats (22.5 degree rule): https://www.blockbench.net/wiki/blockbench/formats
- Bedrock Wiki, modelling (cubes under 1 px, small inflate): https://wiki.bedrock.dev/visuals/bedrock-modeling
- Wanderers of the Rift mod, its own art guide (simple models, texture does the work): https://wanderers-of-the-rift.github.io/wotr-docs/art/style-guide/index.html
- Warframe, basic art guide (primary, secondary, tertiary forms, areas of rest): https://www.warframe.com/steamworkshop/basic-art-guide
- Valve's Dota 2 character guide, as summarised by CG Channel (silhouette, value, rest and detail): https://www.cgchannel.com/2012/06/valve-releases-useful-character-design-guide
- Rocketbrush, shape language: https://rocketbrush.com/blog/shape-language-in-game-character-design-how-to-make-characters-readable-and-consistent
- Creative Bloq, game character models (blockout, spend geometry where it is seen): https://www.creativebloq.com/how-create-character-models-games-18-top-tips-9113050
- RMCAD, blockout to final pass: https://www.rmcad.edu/blog/environment-artist-playbook-from-blockout-to-final-pass/
- Foundry, texel density: https://learn.foundry.com/modo/content/help/pages/uving/texel_density.html
- Z-fighting: https://en.wikipedia.org/wiki/Z-fighting

## Rendering, performance, shader packs

- Iris, why custom shaders are ignored with a pack: https://github.com/IrisShaders/Iris/blob/1.21.1/docs/development/compatibility/core-shaders.md
- Iris API (`isShaderPackInUse`): https://github.com/IrisShaders/Iris/tree/1.21.1/common/src/api/java/net/irisshaders/iris/api/v0
- Iris docs, which program draws what: https://shaders.properties/current/reference/programs/gbuffers/
- Sodium 0.6.0 for 1.21.1 (Fabric renderer API built in): https://modrinth.com/mod/sodium/version/mc1.21.1-0.6.0-fabric
- What Flywheel and instancing are: https://djefrey.github.io/colorwheel/whatis/flywheel
- Enhanced Block Entities (baked models instead of block entity models): https://github.com/HarvelsX/EnhancedBlockEntities/blob/1.19/README.md
- Model Gap Fix: https://modrinth.com/mod/modelfix
- Veil library: https://github.com/FoundryMC/Veil
- GeckoLib 4 emissive textures: https://github.com/bernie-g/geckolib/wiki/Emissive-Textures-(Geckolib4)
- labPBR 1.3: https://shaderlabs.org/wiki/LabPBR_Materials
- OptiFine emissive textures: https://optifine.readthedocs.io/emissive_textures.html
- Face brightness and AO, 1.14.4 write-up: https://greyminecraftcoder.blogspot.com/2020/04/lighting-1144.html

## Not verified, check before relying on it

- **Blend mode of `RenderType.eyes`** in 1.20.1 and 1.21.1 (described as additive). The shader file was
  read, the blend state in the class was not.
- **Default `getViewDistance()` of 64 blocks.** From a mod page, not from the game class.
- **Decal offset of 0.005-0.02 blocks** in renderers. Practice value. Test at 32 and 64 blocks.
- **Flywheel with shader packs** for each loader and version. Look at its current page.
- **Emissive share of 5-10%**, "two thirds plain", inflate limit of 1.0 and similar ratios: rules
  of thumb from this skill, not vanilla measurements.
- **Oculus** (the Forge port of Iris) was not checked separately; it is expected to behave like Iris.
- Nothing here was tested in a running game.
