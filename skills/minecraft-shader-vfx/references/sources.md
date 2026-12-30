# Sources, checks, open points

Read on 2026-12-29. Ideas and API facts only: shaders, textures and Java here are our own, nothing was copied.

## What was checked, and what was not

| Checked | Result |
|---|---|
| every core and post program, with the includes of 1.20.1 and 1.21.1 (`scripts/shader_check.py`, Mesa llvmpipe) | compile and link, JSON and GLSL agree |
| every program drawn off screen, tick by tick, on grass, night or a small block scene | looked at |
| `scripts/style_lint.py` and `scripts/irregularity.py` | pass, exceptions below |
| fallback sheets against the shaders | baked from them, texel for texel |
| `ZoneMeshes.inZone` against `zone_rim`, 5 radii, 8 seeds | the same blocks, texel for texel |
| the hash in `drawn_shape.glsl` | equals an integer model on 65,536 cells, no visible bias |
| every method of `ZoneRecipes`, 8 seeds, 100 ticks, both draw paths, on stand-in classes | data bytes 0 to 255, sheet coordinates inside the sheet, no missing file |
| a test mod put together by following the steps of the three VFX skills | found ten gaps, fixed on 2026-12-29 |
| **that mod in the real game**, NeoForge 21.1.269 (1.21.1) and Forge 47.4.0 (1.20.1) | builds, also against a recompiled Minecraft. All core programs load. 52 entries drawn with shaders and again with the sheets. Three more faults found and fixed: fog in hand and GUI, charge core inside the body, black screen on Forge during screen effects |
| the heavy hit in the same mod, 2026-12-30, both loaders | filmed from three sides with the sound the game played. `HeavyScreen`, `screen_contrast` and `screen_blow` here are that code with other names. `HeavyBlow` and `HeavyClock` in `minecraft-game-feel` are cut down from it and ran on stand-in classes only |
| Java for Fabric | no syntax or type error between our own classes. Names looked up in Fabric sources and mappings. Not built, not run |

The game ran on a software renderer (Mesa llvmpipe), in one flat world at noon, fancy graphics, GUI scale 2, one player.

**Not checked:** the post chain (`screen-post-chain.md`) and the GeckoLib classes, Fabric in the game, a real graphics card, Iris, Oculus, Sodium, Embeddium, two players, a dedicated server, night, uneven
ground, other GUI scales. Speed was not measured.

Known exceptions: `domain_floor` reads as mirrored because it fills its square; `zone_rim` with
`DISC` or `ROUND` keeps a regular outline, because it must be exact; `cut_line` looks alike for some seeds.

## Verify in the game first

1. Everything about shader packs: read from Iris and Oculus source, not seen. Also the screen effects drawn after the pack.
2. Fabric: one namespaced `#moj_import`, the mixins, `END` beside Iris.
3. Water in front of and behind a cutout effect, and Fabulous graphics.
4. GeckoLib: a dissolve and one overlay on a Gecko mob.
5. `UV1` on quads with Sodium or Embeddium.
6. `PostChain.process` and the rest of `screen-post-chain.md`: names from general knowledge, never built.
7. `RenderGuiEvent.Pre` with the HUD hidden on Forge 1.20.1. On NeoForge 1.21.1 the screen effects were still drawn with F1.
8. Cover passes on mobs (same model drawn twice) on real cards. Vanilla does the same for its own layers.
9. The Fabric mixins and the access lines: written from mappings, not loaded. `register` of `CoreShaderRegistrationCallback` throws `IOException`, read in
   the 1.21.1 source.
10. Shade counts, frame lengths and percentages are style choices, not measured facts.

## Game and loaders

- Vanilla shader files 1.20.1 to 26.4: https://github.com/misode/mcmeta
- NeoForge 1.21.1: https://github.com/neoforged/NeoForge and its primers https://docs.neoforged.net/primer/docs/1.21.2 (also 1.21.5, 1.21.6, 26.3)
- Forge 1.20.1: https://github.com/MinecraftForge/MinecraftForge
- Fabric API 1.21.1: https://github.com/FabricMC/fabric-api , Yarn: https://github.com/FabricMC/yarn
- Iris: https://github.com/IrisShaders/Iris , Oculus: https://github.com/Asek3/Oculus , Sodium: https://github.com/CaffeineMC/sodium , Embeddium: https://github.com/FiniteReality/embeddium
- Class and field names: https://mappings.dev
- Shader history and uniforms: https://minecraft.wiki/w/Shader , https://github.com/DartCat25/Minecraft-Shaders-Wiki , https://github.com/McTsts/Minecraft-Shaders-Wiki
- World border, end portal, conduit, beacon: https://minecraft.wiki
- GeckoLib: https://github.com/bernie-g/geckolib , Satin: https://github.com/Ladysnake/Satin , Veil: https://github.com/FoundryMC/Veil
- Custom render type walkthrough: https://gist.github.com/gigaherz/b8756ff463541f07a644ef8f14cb10f5
- MCreator and hand-written code: https://mcreator.net/wiki/combining-mcreator-generated-code-custom-code

## Pixel look

- Per-texel lighting idea: https://discussions.unity.com/t/the-quest-for-efficient-per-texel-lighting/700574
- When detail gets smaller than a pixel: https://iquilezles.org/articles/bandlimiting/
- Dither that stays on the surface: https://runevision.com/tech/dither3d
- Hue-shifted ramps: https://www.slynyrd.com/blog/2018/1/10/pixelblog-1-color-palettes

## Uneven shapes and timing

- Gilland's *Elemental Magic*, from a summary, not the book: https://le289293.blogspot.com/2020/12/fx-blog-general-fundamentals-part-1.html
- Rule of three sizes, alpha erosion: https://vfxdoc.readthedocs.io/en/latest/vfx/authoringvfx/
- League of Legends VFX guide, from a summary: https://www.vfxapprentice.com/blog/10-league-of-legends-vfx-design-tips
- Domain warping: https://iquilezles.org/articles/warp , noise terms: https://thebookofshaders.com/13/
- Hashes on the GPU: https://reedbeta.com/blog/hash-functions-for-gpu-rendering

## Attacks, zones, screen

- Slash: https://www.cyanilux.com/tutorials/sword-slash-shader-breakdown/ , https://slynyrd.com/blog/2018/9/8/pixelblog-9-melee-attacks
- Impact frames: https://particlefx.studio/guides/anime-impact-frame , animation without in-betweens: https://www.ggxrd.com/Motomura_Junya_GuiltyGearXrd.pdf
- Beams: https://realtimevfx.com/t/breakdown-stylized-energy-beam/21866 , lightning: https://krazydad.com/bestiary/bestiary_lightning.html
- Zelda-style combat effects: https://80.lv/articles/creating-stylized-combat-vfx-in-the-zelda-style/
- Shields: https://gamedeveloper.com/production/how-we-made-our-shield-fx-for-jurassic-snap-with-unity-shader-graph
- Flash limits: https://www.w3.org/WAI/WCAG22/Understanding/three-flashes-or-below-threshold.html
