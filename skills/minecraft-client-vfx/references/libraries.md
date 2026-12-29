# VFX libraries

State on 2026-12-29, from project pages, licence files, source and issues. **None was run in a game.** Statements about look are read
from documentation and shader source. Versions move: check the page before you add a dependency.

Asked by the user? Then use it. Otherwise offer one only when the "use when" line fits, and name the catch in the same sentence.

## Versions and licence

| Library | Forge 1.20.1 | NeoForge 1.21.1 | Fabric 1.21.1 | Licence | Upkeep |
|---|---|---|---|---|---|
| [ParticleStorm](https://www.curseforge.com/minecraft/mc-mods/particle-storm) | 1.7.2.1 | 1.7.2 | 1.4.3.1 (behind) | LGPL-3.0 | active, Dec 2026 |
| [Photon](https://modrinth.com/mod/photon-editor) + LDLib | 1.1.17 | 2.2.15, needs LDLib2 | none | 1.x GPL-3.0; **2.x CC BY-NC-SA 4.0 with extra terms, non-commercial** | 1.21.1 very active; 1.20.1 quiet since Jan 2026 |
| [Veil](https://modrinth.com/mod/veil) + Quasar | none public | 4.6.2 | 4.6.2 | LGPL-3.0 | very active, Dec 2026 |
| [AAA Particles](https://www.curseforge.com/minecraft/mc-mods/aaa-particles) | 2.3.4 | 2.3.4 | 2.3.4 | MIT | active, Oct 2026 |
| [Lodestone](https://modrinth.com/mod/lodestonelib) | 1.6.4.1 | 1.8.2 | 1.7.0.5 beta | LGPL-3.0 file, build file says GPLv3 | slow |
| [Cascade](https://modrinth.com/mod/cascademc) | none | 1.0.0 | 1.0.0 | MIT | new, few users |
| [Satin](https://modrinth.com/mod/satin-api) | none | none | 2.0.0 | LGPL-3.0 | dormant since 2024 |
| [Flywheel](https://github.com/Engine-Room/Flywheel) | 1.0.6 in source | 1.0.7 in source | 1.0.7 in source | MIT | in use by Create |
| [ParticleAnimationLib](https://www.curseforge.com/minecraft/mc-mods/particleanimationlib) | 0.1.2 | 0.1.2 | 0.1.3 | MIT | alpha, active |
| [MadParticle](https://www.curseforge.com/minecraft/mc-mods/mad-particle) | 0.5.3 (2024) | 0.8.21 (Jan 2025) | none | GPL-3.0 with an exception for API use | newer versions only |

Photon 2's licence in short: no commercial use without permission, bundling only in mods that are not sold or directly monetized, effects
you author stay yours, ports outside 1.21.x need consent. Whether CurseForge or Modrinth payouts count as "monetized" is not
stated: **ask the author before using it in a mod that earns.**

## Look and behaviour

| Library | Gives | Pixel look | Iris or Oculus pack on | Sodium, Embeddium | Players install |
|---|---|---|---|---|---|
| ParticleStorm | Bedrock particle JSON, made in the free Snowstorm editor | natural: small sprites | no statement found | no statement found | under 1 MB |
| Photon 2 | in-game editor, particles, trails, beams, timeline | documented: Pixelate module, nearest sampling | documented: drawn over the finished picture by default | built against Sodium 0.6.13 | 9 MB plus LDLib2 |
| Veil | framebuffers, post, own GLSL, Quasar particles from data | yours to write; Quasar draws plain textured quads | support added in 2026; its lights do not work ([#83](https://github.com/FoundryMC/Veil/issues/83)) | **refuses Embeddium**, wants Sodium 0.8.14-beta.3 or newer | 3.3 MB |
| AAA Particles | plays Effekseer files | possible with nearest filter and hard flipbooks (verify); stock effects are smooth | own code path for Iris and Oculus, no promise | handled in code | 5 to 6 MB, native code |
| Lodestone | glow particles, screen particles, trails, screen shake | leans to soft additive glow; own hard sprites possible | particles missing in 2024 ([#23](https://github.com/LodestarMC/Lodestone/issues/23), closed), loading hang open ([#77](https://github.com/LodestarMC/Lodestone/issues/77)) | built against Sodium 0.6.13 | under 1 MB, 9 MB on Fabric |
| Cascade | emitters, trails, beams, timelines sent by the server | own sprites; bloom can stay off | no statement found | no statement found | small |
| Satin | full-screen shaders with uniforms | yours to write | crash fixes only | crash fix only | 0.1 MB |
| Flywheel | instancing for block entities | neutral | turns itself off | supported | inside the mod |
| ParticleAnimationLib | shapes from existing particles, server side | vanilla particles in **perfect** shapes, the thing to avoid | like vanilla (inferred) | like vanilla (inferred) | 0.1 MB |

With a pack on, a mod's own core shader is invisible in the world (`minecraft-shader-vfx` has the details). A library escapes that in one of three ways: it
draws after the pack has finished (Photon 2), it hooks into Iris (Veil), or it only uses vanilla shaders. Ask which one before you trust
"supports shaders". Drawn afterwards means: no pack light, no pack fog, and on top of water.

## Which one

- **ParticleStorm**: pixel sprites, effects as JSON, all three targets. Catch: no own shaders, and the Fabric 1.21.1 build is older.
- **Photon 2**: many effects built by eye, on NeoForge 1.21.1, in a free mod. Catch: the licence and a second library.
- **Veil**: you write your own GLSL for both 1.21.1 loaders and need framebuffers or post effects. Catch: nothing for 1.20.1, no Embeddium.
- **AAA Particles**: an artist already works in Effekseer. Catch: native code, and most ready effects are far from vanilla.
- **Lodestone**: Forge 1.20.1, soft magic look wanted, or the mod already uses it. Catch: against this set's style by default.
- **Satin**: one full-screen effect on Fabric 1.21.1. Otherwise the screen effects of `minecraft-shader-vfx`.
- **Flywheel**: hundreds of moving machines. Never for abilities.
- **GeckoLib's glow layer**: when the mob already uses GeckoLib. It is full-bright, not bloom, and stays pixelated.
- **Own code**: one to ten effects, a slash, a beam, a ground mark, an aura. The code here is about 1,100 lines per loader, comments and three examples included, with
  nothing to install and nothing to wait for on a port.

Leave out: NebulaFX (archived), CooParticlesAPI (its own README advises other developers against it, and its licence differs between
pages), LumenFX (its author says earlier versions reused Photon's code without permission).

## If you add one

1. Read the licence of the exact version, and the one of its dependencies.
2. Mark it as a **client** dependency if the server does not need it.
3. Keep `VfxKind`, the packet and `ServerVfx` as they are, and start the library's effect from `VfxEffects`. Then it can be replaced later.
4. Apply the style limits to its effects too: nearest sampling, few colours, stepped frames, no bloom, uneven shapes.
5. Test the list in `references/manager.md`, above all with a shader pack and with Sodium or Embeddium.
