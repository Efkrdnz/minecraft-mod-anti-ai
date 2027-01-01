---
name: minecraft-client-vfx
description: "Client-side VFX code for Minecraft mods: textured quads, billboards, trails, decals, effect manager, packets, FPS. Use when drawing an effect in the world by code, or when it desyncs, lags or vanishes."
---

# Client-side effects on quads

The server says that something began. Each player's game draws it. The picture is a drawn texture or a small shader on a
few quads, at 16 texels per block, changing on whole ticks.

Targets: Forge 1.20.1, NeoForge 1.21.1, Fabric 1.21.1 (Mojang names). Later versions: `references/quad-versions.md`.

## 1. Which tool?

| Need | Use |
|---|---|
| a few small sprites that fly off | particles, `minecraft-ability-vfx` |
| a shape with a place, a direction or a length: slash, trail, beam, crack, ring, orb | quads, this skill |
| quads whose pixels must change per cast, dissolve or show depth | quads here plus a program from `minecraft-shader-vfx` |
| a solid thing players can hit or watch for long | an entity with a renderer |
| something fixed to one block | a block entity renderer |

## 2. Rules

1. **One packet starts it, at most one stops it.** Kind, place, direction, seed, start tick. Never a packet per tick, never
   hundreds of `sendParticles`. Damage stays on the server and does not wait for the picture.
2. **All random choices of the shape come from the seed**, so everybody sees the same crack.
3. **Positions use the partial tick. Pictures do not.** Frame, radius and seed change on ticks, held 2 or more.
4. **16 texels per block on every quad.** A thin part crops the texture, it never squashes it. Points on a ring or a
   ribbon sit on whole texels.
5. **Break the regularity** in the geometry too: unequal pieces, one missing, one heavier side, a lean per cast.
6. **Cutout first.** `VfxRenderTypes.cutout` writes depth, needs no sorting, is drawn before water and keeps working with shader
   packs. Additive only for a small core over cutout art.
7. **Vertices relative to the camera**, computed as doubles first. Do not multiply `getModelViewMatrix()` on top at the
   stages used here: the effect would turn with the camera twice.
8. **Every effect ends**: owner dead, gone, invisible, other dimension, logout. `VfxManager` handles these, so do not keep a
   private static list beside it.
9. **Have a number.** 20 casts at once: how many quads, how many draw calls, what is skipped far away.

## 3. Read what you need

| Question | File |
|---|---|
| Which quad shape, and the shape code with sizes | `references/quads.md`, `references/quad-shapes.md` |
| Stages, matrices, buffers, blending, light, z-fighting | `references/quad-drawing.md` |
| The manager, the lifecycle, adding an effect | `references/manager.md` |
| Packets, late joiners, who sees it | `references/network-and-sync.md` |
| Ticks, holds, hands and moving anchors | `references/timing-and-anchors.md` |
| Frame time, culling, budgets | `references/performance.md` |
| Is a library worth it | `references/libraries.md` |
| A vague request | `references/prompts.md` |
| What was read, what is not confirmed | `references/sources.md` |

## 4. Add an effect

1. Write it in numbers: shape, size in texels, frames and their holds, life, what is uneven, sound.
2. Draw the sheet (`minecraft-pixel-art`), one column per frame. `assets/examplemod/textures/vfx/cut_mark.png` is an example.
3. Add a line to `VfxKind`: life, range, whether it follows, whether it loops.
4. Copy the nearest example: `CutMark` (one billboard), `EmberAura` (follows an owner, loops, closes), `GroundSlam` (decal on uneven ground
   plus a broken ring), `TrailBuffer` (sword trail), `OrbRenderer` (projectile).
5. Return it from the switch in `VfxEffects`.
6. Start it on the server: `ServerVfx.play(level, VfxKind.CUT_MARK, pos, yaw, pitch)`.
7. Check with two clients: same shape on both, owner dies, owner changes dimension, late joiner, 20 at once, a shader pack on.

## 5. Files

| Folder | Take |
|---|---|
| `java/common/` | always. Shapes, decal patches, timing, budget. No Minecraft classes |
| `java/both-sides/` | always. Kinds, packets, `ServerVfx`. No client import, so a dedicated server can load it |
| `java/client/` | always. `VfxManager`, `VfxEffect`, `VfxRenderTypes`, `ShaderPacks`, the examples |
| `java/mc-1.20.1/` or `java/mc-1.21.1/` | the one of your version |
| `java/forge-1.20.1/`, `java/neoforge-1.21.1/` or `java/fabric-1.21.1/` | the one of your loader |

Package `com.example.examplemod.vfx`. Set `VfxIds.MOD_ID` and the `modid` in the event classes. In MCreator, put it all in a package of
your own outside the generated one.

`preview/shapes.png` and `preview/ground_slam.gif` show the shape code drawn to pictures.

## Tested so far

**Ran in the real game on 2026-12-29:** a test mod made of this skill and its two sisters was built and started on NeoForge 21.1.269 (1.21.1) and
Forge 47.4.0 (1.20.1). The manager, the packets of a single-player world and the example effects worked there. Late joiners,
dimension change, death and the budget ran only on stand-in classes.

**Not tried:** Fabric, a shader pack (Iris, Oculus), a real graphics card (it ran on a software renderer), two players or a dedicated
server, night, uneven ground, frame time. Say that to the user, and give them the
checks of step 7.

## See also

- `minecraft-ability-kits`, `minecraft-boss-kit`, `minecraft-impact-frame`: finished kits with their own sync. They do not use this skill's manager and can stand beside it.
- `minecraft-shader-vfx`: pixelated core shaders that run on these quads.
- `minecraft-slash-vfx`: a finished weapon slash on this manager, with its server side.
- `minecraft-ability-vfx`: the rules for effects, and sprite particles.
- `minecraft-vfx-style-kits`: what to draw per style, element and anime ability.
- `minecraft-game-feel`: timing, hit-stop and shake.
- `minecraft-sound-design`: the sound on the same tick.
