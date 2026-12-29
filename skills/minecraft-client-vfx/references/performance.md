# Performance

Measure first. The usual order of what costs: draw calls, then large see-through quads close to the camera, then work per
frame that belongs in the tick, then the number of quads.

## Batching

One draw call per render type, not per effect. `VfxManager` keeps effects sorted by layer and grouped by render type, asks for the
buffer once, lets every effect add corners, then calls `endBatch(type)`. In the test, 409 effects of two kinds left as two draws.

What breaks a batch:

- a new `RenderType` built per effect or per frame. Build each once, `static final` or memoized by texture. Two types
  that look the same still count as different
- a uniform per effect. Put step, seed and tint into the vertices
- one texture per frame or per colour. Use a strip, and tint with the vertex colour
- calling `endBatch()` without a type: that flushes everybody's buffers in the middle of the frame

Ask the shared `BufferSource` for **one type at a time**. Types without a fixed buffer share one, and asking for a second type
sends the first away early.

## Buffers

Use Minecraft's shared `renderBuffers().bufferSource()`. Its memory is reused each frame, and Iris knows it. Do not allocate a
`BufferBuilder` per frame. If you must own one, create it once: `MultiBufferSource.immediate(new BufferBuilder(size))` on 1.20.1,
`immediate(new ByteBufferBuilder(size))` on 1.21.1.

A `VertexBuffer` on the GPU pays off for big shapes that never change, thousands of quads. Ability effects change every
other tick and are small. Skip it, and skip instancing.

Per frame avoid `new ArrayList`, streams, string building, `BlockState` lookups, ray casts and light lookups. Do them in
`onTick` and keep the result. A few `Vector3f` per effect are fine.

## Culling

- **Distance** first, it is one subtraction. Beyond the kind's range plus its radius, skip.
- **Frustum**: `frustum.isVisible(AABB)` with a box around the **whole** effect. Too small a box is the classic bug: the beam vanishes when its start
  leaves the screen.
- Entities: grow the entity renderer's culling, or put `noCulling = true` on the effect entity. Block entities: Forge 1.20.1 has
  `getRenderBoundingBox()` on the block entity, NeoForge 1.21.1 on the **renderer** (`getRenderBoundingBox(T)`), default one block.
- Particles: NeoForge 1.21.1 tests `Particle.getRenderBoundingBox(partialTick)`, the collision box plus 1 block. Forge 1.20.1 tests the plain collision
  box unless `shouldCull()` returns false. A particle with a large quad needs one of the two overridden.
- Walls do not hide an effect from the CPU. The depth test takes care of the picture.
- Skip effects in entity and block entity renderers during Iris' shadow pass (`IrisApi.isRenderingShadowPass()`), or a flat
  quad throws a square shadow.

## Detail by distance

At 1080p and FOV 70, a texel of 1/16 block is 2 screen pixels tall at 24 blocks and 1 pixel at 48 (1080 / (2 * tan 35°) / 16 = 48). Past that,
detail is lost and flickers, because effect textures have no mipmaps. So:

| Blocks | Draw |
|---|---|
| to 24 | everything |
| 24 to 48 | half the pieces, no sparks |
| beyond 48 | the one or two pieces that carry the shape |

Drop pieces. Do not shrink them and do not fade them in and out; both change the texel size or add haze.

## Budget

`VfxBudget.MAX_QUADS` limits what all effects may ask for. A newcomer pushes out the least important, then the farthest: decoration,
then normal, then the player's own, then warnings. A warning is never pushed out by anything less important. Whole effects go, never
half of one. An effect pushed out by the client does not come back; that is acceptable for decoration.

Particles have their own ceiling, 16,384 in the particle engine (per render type; verify). One effect that fills it makes other
mods' particles disappear. Stay under 30 per event, as `minecraft-ability-vfx` says.

## Particle setting

Video Settings has All, Decreased, Minimal: `options.particles().get()`, `ParticleStatus`. Vanilla particles follow it by themselves
unless they are sent with `force`. Quads do not, so the manager asks:

| Setting | `decorative = true` | `decorative = false` |
|---|---|---|
| All | full | full |
| Decreased | half the pieces | full |
| Minimal | not started | full |

It asks once at the start, so an effect never thins out halfway. Never mark a zone, a telegraph or a charge state as decorative.
`/particle` and `sendParticles` reach 32 blocks, 512 with `force`. Use `force` only for warnings.

## See-through quads

Cost grows with covered pixels times layers. Ten stacked glow planes in the player's face are worse than 500 sparks. Prefer cutout: hard pixels,
writes depth, needs no sorting, matches the style. Trim the empty border of a sprite instead of drawing a big quad of nothing.
Fancy and Fabulous graphics treat see-through layers differently, so look at both.

## Measure

| Question | Tool |
|---|---|
| Is it the client frame at all? | F3, then the frame time graph: `Alt+F3` on 1.20.1, `F3+2` on 1.21.1 |
| Which part of the frame? | profiler pie: `Shift+F3` on 1.20.1, `F3+1` on 1.21.1. NeoForge gives each render stage its own slice |
| My share? | wrap the call: `mc.getProfiler().push("examplemod_vfx")` ... `pop()` on 1.20.1 and 1.21.1. Later versions changed how you get the profiler (verify) |
| Which method? | spark: `/sparkc profiler start`, play for 30 seconds, `/sparkc profiler stop`. Add `--alloc` for garbage |
| Which draw calls, how much overdraw? | RenderDoc on the development client |

A fair test: same spot, same view, frame limit off and VSync off, no effects for 20 seconds, then 20 effects for 20 seconds. Compare frame
**time**, not FPS: from 200 to 150 FPS is 1.7 ms, from 60 to 45 is 5.6 ms. Do it once with a shader pack, where every quad is drawn
into more targets.

If it is slow, change in this order: fewer draw calls, smaller see-through quads, work moved to the tick, fewer pieces.
