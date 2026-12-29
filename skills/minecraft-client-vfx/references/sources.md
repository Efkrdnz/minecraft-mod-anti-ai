# Sources, checks, open points

Read on 2026-12-29. API facts and ideas only: Java and textures here are our own, nothing was copied.

## Checked

| What | Result |
|---|---|
| shape code compiled with the real JOML 1.10.5 and run, 767 quads | all flat, 16 texels per block, facing right |
| the same code drawn: `preview/shapes.png`, `preview/ground_slam.gif` | looked at |
| timing and budget maths, run as unit tests | pass |
| the real `VfxManager` on hand-written stand-in classes, Forge and NeoForge folders | passes: packets, one draw per type, duplicates, pack switched mid-effect, dimension change, delayed start, late or missing owner, invisible owner, death, both stops, first and third person, particle setting, budget, latecomers, rejoin |
| a test mod in the real game, NeoForge 21.1.269 and Forge 47.4.0 | builds, also against a recompiled Minecraft; manager, packets and examples work. Software renderer, flat world, noon, one player |
| Java for Fabric | no syntax or type error between our own classes. Not built, not run |

**Not checked:** Fabric in the game, a shader pack, Sodium, Embeddium, Fabulous graphics, a real graphics card, two players, a dedicated
server, night, uneven ground. No frame time was measured.

## Verify in the game first

1. `CUT_MARK` and `GROUND_SLAM` through water, at night and on slopes.
2. All limits in `references/performance.md` are starting values, not measurements.
3. `getGameTimeDeltaPartialTick(false)` under `/tick freeze`.
4. Model-view state at `AFTER_LEVEL` and the terrain stages. The stages used here are the safe ones.
5. That 16,384 is the particle limit per render type.
6. How the guardian beam, beacon beam and entity shadow are built is general knowledge, not read here.
7. Library statements about shader packs come from issue lists and documentation. "No statement found" is not "works".

## Game and loaders

- NeoForge 1.21.1: https://github.com/neoforged/NeoForge , payloads: https://docs.neoforged.net/docs/1.21.1/networking/payload , sides: https://docs.neoforged.net/docs/1.21.1/concepts/sides
- Forge 1.20.1: https://github.com/MinecraftForge/MinecraftForge , sides: https://docs.minecraftforge.net/en/1.20.1/concepts/sides/
- Fabric API 1.21.1: https://github.com/FabricMC/fabric-api
- Method names and parameters: https://github.com/ParchmentMC/Parchment , https://mappings.dev
- Later rewrites: https://github.com/neoforged/.github/tree/main/primers
- Which stages large mods use: https://github.com/Creators-of-Create/Create , https://github.com/LodestarMC/Lodestone , https://github.com/VazkiiMods/Botania
- A port that turned effects twice because of the model-view matrix: https://github.com/BCCE-team/BuildCraft/pull/71
- Debug charts: https://minecraft.wiki/w/Debug_screen , spark: https://spark.lucko.me/docs/Command-Usage

## Libraries

Versions, licences and issues in `references/libraries.md` come from each project's own page, licence file or linked issue. The licence
files of Lodestone, Photon 1 and 2, Veil, Satin, Flywheel, ParticleStorm, AAA Particles, MadParticle and Cascade were read in their
repositories on 2026-12-29. ParticleAnimationLib's licence is from its project page only.
