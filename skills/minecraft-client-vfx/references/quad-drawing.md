# Where and how to draw the quads

Contents: choose the place, stages of a frame, PoseStack, render types, blending, depth, culling, order,
z-fighting, partial ticks, light, bounds, particles with an own render type, custom shaders on these quads.

## Choose the place

| Effect belongs to | Draw in | You get | Watch out |
|---|---|---|---|
| a projectile or summoned entity | `EntityRenderer#render` | position, light, tracking, removal | bounds are the hitbox; widen them |
| a block (altar, totem) | `BlockEntityRenderer#render` | position, light | bounds are one block; see Bounds |
| a player's action, a link between two things, a place | level render hook + a synced list | free positions | you send the data and remove it |
| a cosmetic spark | particle | everything | the player can turn it off |

Server code never draws. It sends type, positions, seed and start tick (`references/manager.md`).

## Stages of a frame

Read from the Forge 1.20.1 and NeoForge 1.21.1 patches to `LevelRenderer` and the Fabric 1.21.1 mixin:

sky, solid and cutout terrain, **entities**, **block entities**, block cracks and outline, water and other
see-through terrain, tripwire, **particles**, clouds, weather, then the hand.

| Hook | When | Use for |
|---|---|---|
| Forge / NeoForge `AFTER_BLOCK_ENTITIES` | before water | **default**: every cutout effect |
| Forge / NeoForge `AFTER_PARTICLES` | after water and particles | additive cores and see-through quads |
| Fabric `WorldRenderEvents.AFTER_ENTITIES` | before block entities | **default** on Fabric; `consumers()` is ready |
| Fabric `LAST` | after particles, clouds and weather | additive and see-through; its documentation says the camera transform is still set |

Why before water: water writes depth. An effect drawn later fails the depth test behind it and disappears.
NeoForge moved its solid particles before the water for this reason (its comment names MC-161917).
A cutout effect writes depth itself, so water in front and behind both come out right.

Both loaders note that `AFTER_TRANSLUCENT_BLOCKS` is a bad place for see-through quads. Skip it. In Fabulous
graphics, `AFTER_PARTICLES` runs while the particle target is bound; a type with the default output draws into it.

## PoseStack and camera

The shapes want the camera at the origin.

| Where | What the PoseStack holds | Do |
|---|---|---|
| Forge 1.20.1, level stages | camera **rotation**, no position | subtract the camera position, use `last()` |
| NeoForge 1.21.1, `AFTER_BLOCK_ENTITIES`, `AFTER_PARTICLES` | nothing; the rotation is in `RenderSystem`'s model-view | subtract the camera position, use `last()` |
| Fabric 1.21.1, `AFTER_ENTITIES`, `LAST` | same as NeoForge | same |
| any entity renderer | moved to the entity (feet) | `translate(-(entity - camera))`, as `OrbRenderer` does, or build around 0,0,0 |
| any block entity renderer | moved to the block corner | `translate(camera - blockPos)` |

So one line of code is the same everywhere: position minus camera, into `pose.last()`.

- In 1.21.1 do not multiply `getModelViewMatrix()` into the stack at these stages. The rotation would count twice.
- At terrain stages and at `AFTER_LEVEL` the event creates an empty PoseStack, and the model-view state is
  not the same as above (**verify** if you must use them).
- Do not use `camera.rotation()` in shared code. For a camera-facing quad, 1.20.1 code turned another 180 degrees
  around Y and 1.21.1 code does not. `look cross up` gives screen right in both.
- Pair every `pushPose` with `popPose`, also on an early `return`.

## Render types

| Look | Type | Blend | Writes depth | Culls |
|---|---|---|---|---|
| hard pixels, both sides (default) | `RenderType.entityCutoutNoCull(tex)` | none | yes | no |
| hard pixels, closed shapes and shells | `RenderType.entityCutout(tex)` | none | yes | yes |
| ground decal | `VfxRenderTypes.decal(tex)` | none | no | yes |
| light core | `VfxRenderTypes.additive(tex)` | source alpha + one | no | no |
| real see-through (ghost, thin ice) | `RenderType.entityTranslucent(tex)` | alpha | yes | no |
| a glowing part on a model | `RenderType.eyes(tex)` | additive | no | **verify** |

Vanilla keeps the settings of its types in private code. The rows for `entityCutout` and `entityTranslucent`
follow the copies in Forge's `ForgeRenderTypes`; the `eyes` row follows a copy quoted in an Epic Fight issue;
`entityCutoutNoCull` follows its name and known behaviour. If a detail matters, open the class in your workspace,
or write your own type like `VfxRenderTypes`, where every setting is in view.

Textures: keep blur and mipmap off (`new TextureStateShard(tex, false, false)`).

## Blending

- Cutout is the vanilla look and removes sorting problems. Make a thing look thin with holes in the drawing.
- See-through: 2 alpha steps, for example 110 and 200. More steps read as a gradient.
- Additive cannot make anything darker. In daylight it washes out. Use it for a 2 to 4 texel core over cutout art.
- Two additive quads over each other are already white. Offset them, or drop one.

## Depth

- **Test** stays on. An effect seen through walls reads as an overlay or a cheat.
- **Write** on for cutout. Off for decals and additive quads, or their empty parts hide things behind them.
- Without depth write, whatever is drawn later paints over the quad: water drawn after an additive beam covers
  it even when the beam is in front. That is why additive goes after particles.

## Culling

Flat things seen from both sides need no-cull (trails, crossed planes, beams) or two quads. Closed things need
culling (shells, boxes). Camera-facing quads never show their back, so either works.

## Order of see-through quads

- Inside one batch: a render type made with `sortOnUpload = true` sorts its quads by distance when it is drawn.
- Between batches: nothing sorts. Draw far things first, or use cutout.
- A `BufferSource` keeps one open buffer for types it has no fixed buffer for. Asking for another type ends
  the first. Do not hold two `VertexConsumer`s and switch between them. Fill, `endBatch(type)`, then the next.
- Draw inside before outside: dark sheath, then bright core.

## Z-fighting

Two surfaces at one depth flicker. In this order:

1. lift by 1/64 block (`lift` in `DecalPatches.emit`),
2. polygon offset layering, as in `VfxRenderTypes.decal`, which holds at a distance and at flat angles,
3. a second decal on the same spot: 2/64, or no depth write and draw it later.

Vanilla also has `VIEW_OFFSET_Z_LAYERING`, which pulls the whole draw slightly toward the camera. Above about
0.1 block a mark visibly floats.

## Partial ticks

- `position = lerp(partialTick, old, now)` for everything that moves.
- Forge 1.20.1: `event.getPartialTick()` is a float. NeoForge 1.21.1:
  `event.getPartialTick().getGameTimeDeltaPartialTick(false)`. Fabric 1.21.1: the same call on `context.tickCounter()`.
- `false` is what NeoForge's own debug renderers pass in level rendering. With `true` the value keeps running
  while `/tick freeze` holds the world (**verify**).
- Do not feed the partial tick to: frame index, seed, stamp radius, texture scroll, decal size.
- Two ends of a tether are interpolated separately, each with its own old and new position.

## Light

- `LightTexture.FULL_BRIGHT` (0xF000F0) for energy. World light for dust, stone, blood, smoke, cloth.
- In a renderer, pass on the light you are given. In a level hook:
  `LevelRenderer.getLightColor(level, BlockPos.containing(pos))`. If it is black, the position is inside a solid block.
- Long things: light at each end and per piece, or the far end glows in a cave.
- Entity shaders also shade by the normal. `BufferSink` sends straight up for every corner, so an effect is
  evenly lit from all sides.
- A full-bright quad does not light the room.

## Bounds: why effects vanish at the screen edge

| Drawn by | Version | Change |
|---|---|---|
| entity | 1.20.1 and 1.21.1 | override `getBoundingBoxForCulling()`, or `shouldRender` in the renderer |
| block entity | Forge 1.20.1 | `getRenderBoundingBox()` on the **block entity** |
| block entity | NeoForge 1.21.1 | `getRenderBoundingBox(blockEntity)` on the **renderer**; default is one block |
| block entity | Fabric 1.21.1 | no such box; `shouldRenderOffScreen` and the view distance decide |
| particle | NeoForge 1.21.1 | `getRenderBoundingBox(partialTick)` |
| level hook | all | nothing culls it. Test `frustum.isVisible(aabb)` yourself and skip beyond about 64 blocks |

Use the real size, not an infinite box.

## Particles with an own render type

Only when the thing is short, cosmetic and needs another texture or blend.

- 1.20.1: `ParticleRenderType` has `begin(BufferBuilder, TextureManager)` and `end(Tesselator)`.
- 1.21.1: only `begin(Tesselator, TextureManager)`, and it returns the `BufferBuilder`.
- Forge and NeoForge draw custom types. The vanilla engine goes through a fixed list, so on **Fabric a custom type
  is never drawn**. Draw in a level hook there.
- NeoForge draws types with `isTranslucent() == false` before the water. The default is `true`.
- A flat ground particle: turn the quad to lie down in `render`. Code: `minecraft-vfx-style-kits`.

## Custom shaders on these quads

- Measured UVs give a shader the texel grid for free: `ivec2 cell = ivec2(floor(texCoord0 * sheetSize))`.
- Pass seed and progress per quad in the vertex colour, not in uniforms. A uniform is one value for the whole
  batch, so two effects of the same type would share it.
- Keep the texture as the shape. The shader may remove cells, step the palette or shift cells.
- Shapes and fragment work: `minecraft-shader-vfx` (its `pixel-look.md`), `minecraft-shader-vfx` (its `uneven.md`). Loading and formats: `minecraft-shader-vfx` (its `pipeline.md`).
