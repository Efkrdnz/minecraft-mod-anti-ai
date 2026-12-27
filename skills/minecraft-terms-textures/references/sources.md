# Sources and what is unverified

Read on 27 December 2026. Everything here is written in our own words. No text or
artwork was copied.

## Pixel art and color
- Pixel Joint, "The Pixel Art Tutorial": clusters, independent pixels, noise, jaggies, banding, pillow shading, selout (older meaning), ramps, hue shifting. https://pixeljoint.com/forum/forum_posts.asp?TID=11299
- Pixel Parmesan, "Anti-Aliasing Fundamentals": AA, selout (newer meaning), broken lines, sub-pixel. https://pixelparmesan.com/anti-aliasing-fundamentals-for-pixel-artists
- Pixel Parmesan, "Dithering for Pixel Artists". https://pixelparmesan.com/blog/dithering-for-pixel-artists
- Pixel Parmesan, "Color Theory for Pixel Artists": value, relative color, saturation peak, accents. https://pixelparmesan.com/blog/color-theory-for-pixel-artists-its-all-relative
- SLYNYRD Pixelblog 1, 2, 20, 24: ramps (up to 20 degrees of hue per step), texture clusters, tiles, items. https://www.slynyrd.com/blog/2018/1/10/pixelblog-1-color-palettes , https://www.slynyrd.com/blog/2018/2/15/pixelblog-2-texture , https://www.slynyrd.com/blog/2019/8/27/pixelblog-20-top-down-tiles , https://www.slynyrd.com/blog/2019/12/21/pixelblog-24-items
- Pixel Grimoire 4: terminator, specular, rim and bounce light, flat faces. https://medium.com/pixel-grimoire/how-to-start-making-pixel-art-4-f57f51dcfa02
- OpenGameArt pixel art tutorial, chapters 4 and 7: light, materials. https://opengameart.org/content/chapter-4-shadow-and-light , https://opengameart.org/content/chapter-7-textures-and-dithering
- Pixnote glossary: outline, selout, readability, silhouette test, palette swap. https://pixnote.net/en/learn/glossary
- 80 Level, hand-painted tavern: edge highlights, wear, rest areas. https://80.lv/articles/using-hand-painting-techniques-to-texture-a-d-d-inspired-tavern
- Foundry Modo docs: texel density. https://learn.foundry.com/modo/content/help/pages/uving/texel_density.html
- Adrian Courreges, "Beware of Transparent Pixels": alpha bleed, padding. https://www.adriancourreges.com/blog/2017/05/09/beware-of-transparent-pixels

## Minecraft style
- Blockbench, Minecraft Style Guide: mixels, top-left item light, entity light, pancake shading, tiling artifacts, 3x3 test. https://www.blockbench.net/wiki/guides/minecraft-style-guide/
- Faithful docs, glossary and 32x guidelines: linear dithering, false lines, material habits, Programmer Art. https://docs.faithfulpack.net/pages/textures/glossary , https://docs.faithfulpack.net/pages/textures/f32-texturing-guidelines
- Mojang, interview with the texture artist: consistency, less anti-aliasing. https://minecraft.net/en-us/article/try-new-minecraft-textures

## Formats and code
- Minecraft Wiki: Resource pack (animation, `texture` fields, colormaps), Atlas, Tutorial:Models, Tutorial:Adding custom trims, 25w43a. https://minecraft.wiki/w/Resource_pack , https://minecraft.wiki/w/Atlas , https://minecraft.wiki/w/Tutorial:Models , https://minecraft.wiki/w/Tutorial:Adding_custom_trims , https://minecraft.wiki/w/Java_Edition_25w43a
- Mojang, 1.21.11 Pre-Release 1: `alpha_cutoff_bias`. https://minecraft.net/en-us/article/minecraft-1-21-11-pre-release-1
- NeoForge 1.21.1: textures; models (render types, `neoforge_data`, weights, overrides, tint). https://docs.neoforged.net/docs/1.21.1/resources/client/textures , https://docs.neoforged.net/docs/1.21.1/resources/client/models/
- Forge 1.20: render types; face data. https://docs.minecraftforge.net/en/1.20.x/rendering/modelextensions/rendertypes/ , https://docs.minecraftforge.net/en/1.20.x/rendering/modelextensions/facedata/
- Fabric: transparency and tinting. https://docs.fabricmc.net/develop/blocks/transparency-and-tinting
- Vanilla JSON (MC Assets): stone, sand, netherrack, deepslate blockstates; magma, sea lantern, prismarine, lantern `.mcmeta`; `item/handheld`; atlases; trim overrides. https://mcasset.cloud/1.21.1/assets/minecraft/blockstates/netherrack.json and neighbours
- Mappings: `BlockBehaviour.Properties` (`offsetType`, `emissiveRendering`) in 1.20.1 and 1.21.1. https://mappings.dev/1.21.1/net/minecraft/world/level/block/state/BlockBehaviour$Properties.html
- MC-106708: plant offset depends on x and z. https://mojira.dev/MC-106708
- Fusion wiki: connecting, random, continuous types. https://github.com/SuperMartijn642/Fusion/wiki
- Continuity and Athena pages. https://modrinth.com/mod/continuity , https://www.curseforge.com/minecraft/mc-mods/Athena
- OptiFine CTM docs. https://optifine.readthedocs.io/ctm.html
- GeckoLib 4: `_glowmask`, `AutoGlowingGeoLayer`. https://github.com/bernie-g/geckolib/wiki/Emissive-Textures-(Geckolib4)

## Unverified, or our own guides
- **Pixel, color and percent counts in the prompt lines** (cluster sizes, 8 colors, 50% rest area, fill of 90-130 px, contrast steps, saturation ranges) are working guides, not measured from vanilla textures. The vanilla PNG files could not be reached for measuring.
- **Slot gray `#8b8b8b`**: well-known value, not checked against the file.
- **Alpha bleed on 1.20.1 and 1.21.1**: the general mechanism is sourced; how much it shows on each vanilla-style block was not tested in game.
- **Fusion, Continuity and Athena builds** change often: check the file list for the exact version and loader.
- **`DyeableLeatherItem`, `dyed_color`, `RenderType.eyes`, Fabric color providers for 1.20.1 and 1.21.1** follow the existing skills in this set and were not checked again here.
- **Turkish wording**: palette, hue shift, outline, anti-aliasing, dithering, value, tile and seam follow a Turkish course page (https://gusanmaz.github.io/comp-graphs/pixel-art/video-notes.html). The rest are our translations. Turkish modders often use the English word, so entries give both.
- **No in-game test**: prompt lines were not run in Minecraft.
