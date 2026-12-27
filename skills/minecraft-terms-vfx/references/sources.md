# Sources

Read on 27 December 2026. Everything here is in our own words. No code, text or art was copied.

## Minecraft, primary
- Mojang `bedrock-samples`: official particle files and particle documentation. Counts in `vanilla-numbers.md` come from here. https://github.com/Mojang/bedrock-samples
- NeoForge 1.21.1 particle docs: description files, `setSpriteFromAge`, sprite registration, render types, limiter flag. https://docs.neoforged.net/docs/1.21.1/resources/client/particles
- Forge 1.20.x particle docs: `pickSprite`, `ParticleRenderType` constants, `addAlwaysVisibleParticle`. https://docs.minecraftforge.net/en/1.20.x/gameeffects/particles/
- Fabric 1.21.1 custom particles. https://docs.fabricmc.net/1.21.1/develop/rendering/particles/creating-particles
- NeoForge 1.21.1 and Forge 1.20.1 source patches for `Particle` and `ParticleEngine`: culling hooks and the 16384 limit. https://github.com/neoforged/NeoForge/tree/1.21.1 and https://github.com/MinecraftForge/MinecraftForge/tree/1.20.1
- `RenderLevelStageEvent` stages, same two repositories.
- Class and method names: https://mappings.dev/1.21.1/net/minecraft/client/particle/SingleQuadParticle.html , https://mappings.dev/1.20.1/net/minecraft/client/particle/SingleQuadParticle.html , https://mappings.dev/1.21.1/net/minecraft/client/particle/Particle.html , https://mappings.dev/1.21.1/net/minecraft/client/particle/ParticleRenderType.html , https://mappings.dev/1.21.1/net/minecraft/client/renderer/RenderType.html , https://mappings.dev/1.21.1/net/minecraft/client/Options.html , https://mappings.dev/1.21.1/net/minecraft/world/effect/MobEffect.html (the 1.20.1 pages of `Particle` and `Options` were checked too)
- Full-bright value 15728880 and particle limit: https://maven.fabricmc.net/docs/yarn-1.21.1+build.3/constant-values.html
- Minecraft Wiki, `/particle`: count 0, spread, 32 and 512 blocks. https://minecraft.wiki/w/Commands/particle
- Minecraft Wiki, particle format and particle list: `dust_pillar` version, dust lifetime, frame counts. https://minecraft.wiki/w/Particle_format , https://minecraft.wiki/w/Particles_(Java_Edition)
- Bedrock particle materials: https://learn.microsoft.com/en-us/minecraft/creator/reference/content/particlesreference/particlesintroduction

## How respected mods and Mojang teams do it
- Mojang on Minecraft Dungeons effects (Chris Nordgren): pixel density, simplicity, shape language, avoiding clear circles. https://www.vfxapprentice.com/blog/mojang-vfx-of-minecraft-dungeons
- Iron's Spells 'n Spellbooks source, read only, all rights reserved: flat blast ring, bouncing sparks, path-aligned trace, camera shake. https://github.com/iron431/irons-spells-n-spellbooks
- Lodestone, the library behind Malum: trail points, life delay, falloff shake, additive render type. https://github.com/LodestarMC/Lodestone

## Game VFX craft
- League of Legends VFX style guide, summarized by VFX Apprentice: primary and secondary, value range, saturation, dominant and accent, three stages, short effects. https://www.vfxapprentice.com/blog/10-league-of-legends-vfx-design-tips
- Riot, Clarity in League: hitbox match, telegraph, hierarchy, noise. https://www.leagueoflegends.com/en-us/news/dev/clarity-in-league/
- Riot, behind the scenes of VFX updates: indicators first, noise removal. https://leagueoflegends.com/en-au/news/dev/dev-behind-the-scenes-of-vfx-updates
- Constructing League-style VFX, 80 Level: projectile kit, hit frame around 0.1 s. https://80.lv/articles/constructing-vfx-worthy-of-league-of-legends/
- VFX staples, 80 Level: anticipation, climax, dissipation. https://80.lv/articles/vfx-staples-shape-color-and-motion/
- What is timing in VFX, VFX Apprentice: wind-up, fall-off, block-in, rhythm. https://www.vfxapprentice.com/blog/the-soul-of-effects-what-is-timing-in-vfx
- Six artistic principles, VFX Apprentice. https://www.vfxapprentice.com/blog/five-artistic-principles-gaming-vfx
- VFX as game design tools, Game Developer: diegetic, shape, timing, scale. https://www.gamedeveloper.com/design/vfx-as-game-design-tools-the-ludology-of-vfx-in-god-of-war-ragnarok-and-halo-infinite
- VFXDoc: lexicon, emission rhythm, three sizes-speeds-rhythms, 0.25 s and 0.65 s anticipation. https://vfxdoc.readthedocs.io/en/latest/vfx/lexicon/ , https://vfxdoc.readthedocs.io/en/latest/vfx/authoringvfx/ , https://vfxdoc.readthedocs.io/en/latest/vfx/particlesystems/
- Real Time VFX dictionary: alpha erosion, emitter, flipbook, trail. https://realtimevfx.com/t/realtime-vfx-dictionary-project/570
- Additive and alpha blending discussion. https://realtimevfx.com/t/trying-to-grasp-textures-blend-modes-additive-alpha-blended/20914
- 2D effects fundamentals: asymmetry, no parallel lines, big-medium-small. https://le289293.blogspot.com/2020/12/fx-blog-general-fundamentals-part-1.html
- Pixel art effects, VFX Apprentice: low frame counts, silhouettes, negative space. https://www.vfxapprentice.com/blog/pixel-art-game-effects-animated
- SLYNYRD Pixelblog 9, melee attacks: holds, one smear frame. https://slynyrd.com/blog/2018/9/8/pixelblog-9-melee-attacks
- Telegraph and decal definitions. https://gamedesignskills.com/game-art/make-vfx/
- Xbox Accessibility Guideline 118: three flashes per second, 20% of the screen, saturated red. https://learn.microsoft.com/en-us/gaming/accessibility/xbox-accessibility-guidelines/118

## Not confirmed, marked "verify" or worth a check
- The exact gravity pull and the default friction inside Java's `Particle#tick`.
- That Bedrock's `smash_ground_particle` files are the mace smash. The name suggests it.
- Riot's original 2017 PDF could not be opened, so its points come from the summary above.
- Whether an effect is easier to read on your players' screens. No number replaces looking at it in game.
- Entries without a named source (such as overlay counts, decal limits or shake length) are our working defaults, not rules from a document.

## Turkish wording
The Turkish terms are our own everyday translations, not an official glossary. Keep the English
word in the prompt when in doubt. It is the one the documentation uses.
