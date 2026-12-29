# RenderType, vertex format, and drawing at the right place

## Building the type

`java/client/ScarType.java` is the pattern. Points that matter:

- The class extends `RenderType` only to reach protected constants such as `TRANSLUCENT_TRANSPARENCY`.
  NeoForge 1.21.1 opens them, Forge 1.20.1 does not. The subclass works everywhere.
- Use the 7-argument `create(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, state)`.
  All three loaders open it (Fabric through Fabric API). The 5-argument one is package-private on
  Forge 1.20.1.
- Build a type **once**. For a type per texture, wrap the builder in `Util.memoize(...)`. A new type
  every frame leaks buffers and breaks batching, because types are compared by identity here.
- Prefix the name with the mod id.
- `new ShaderStateShard(() -> VfxShaders.get("scar"))`, never a method reference to an already stored instance.

| State | Usual choice for an effect |
|---|---|
| `setTransparencyState` | `TRANSLUCENT_TRANSPARENCY`. `LIGHTNING_TRANSPARENCY` adds light; use it for one small core at most, stacked quads turn white |
| `setTextureState` | `new TextureStateShard(tex, false, false)`: blur off, mipmaps off |
| `setCullState` | `NO_CULL`, seen from both sides |
| `setLightmapState` | `LIGHTMAP` if the shader reads `Sampler2` |
| `setOverlayState` | `OVERLAY` only if it reads `Sampler1` |
| `setWriteMaskState` | cutout shaders that `discard`: leave it, they may write depth. Blended ones: `COLOR_WRITE`, or empty corners cut holes into what is behind |
| `setDepthTestState` | leave it. `NO_DEPTH_TEST` shows through walls, only for a deliberate marker |
| `setLayeringState` | `VIEW_OFFSET_Z_LAYERING` or `POLYGON_OFFSET_LAYERING` for decals on a block face |
| `setOutputState` | leave it, the event has already bound the right target |

`sortOnUpload = true` sorts quads inside one batch by distance. It does not sort between two types.

## Vertex format

| Format | Attributes in order | Use |
|---|---|---|
| `NEW_ENTITY` | Position, Color, UV0, UV1, UV2, Normal | default for world quads, same as the vanilla fallback types |
| `PARTICLE` | Position, UV0, Color, UV2 | custom particles, must match when the particle engine draws them |
| `POSITION_TEX_COLOR` | Position, UV0, Color | GUI and unlit quads |
| `POSITION_COLOR` | Position, Color | shapes computed fully in the shader; format of `RenderType.lightning()` |

GLSL input types: `vec3 Position`, `vec4 Color`, `vec2 UV0`, `ivec2 UV1`, `ivec2 UV2`, `vec3 Normal`.
`UV1` and `UV2` are integers; declaring them `vec2` gives garbage.

The format passed at registration, the format of the `RenderType` and the vertices you write must agree.
- 1.20.1: call the setters in the format's order, all of them, then `endVertex()`.
- 1.21.1: any order, no `endVertex()`, but every element of the format must be set.

| 1.20.1 | 1.21.1 | Yarn 1.21.1 |
|---|---|---|
| `vertex(matrix, x, y, z)` | `addVertex(pose, x, y, z)` | `vertex(entry, x, y, z)` |
| `color(r, g, b, a)` | `setColor(...)` | `color(...)` |
| `uv(u, v)` | `setUv(u, v)` | `texture(u, v)` |
| `overlayCoords(...)` | `setOverlay(packed)`, `setUv1(u, v)` | `overlay(...)` |
| `uv2(packed)` | `setLight(packed)`, `setUv2(u, v)` | `light(...)` |
| `normal(matrix3f, x, y, z)` | `setNormal(pose, x, y, z)` | `normal(entry, x, y, z)` |

### Free slots for per-quad data

| Slot | Room | Free when |
|---|---|---|
| `Color` | four values 0 to 255 | **always used first here**: `r` time, `g` seed, `b` and `a` free |
| `UV1` | two whole numbers | the shader does not use the hurt overlay. Quad size in the attack shaders |
| `Normal` | three values -1 to 1, coarse | the shader does no entity lighting |

Fill them with real overlay, colour and normal values on the fallback path, because the vanilla shader
reads them.

## What `Position` means

| | 1.20.1 | 1.21.1 |
|---|---|---|
| Position in entity and effect shaders | already rotated into view space | relative to the camera, axes of the world |
| `ModelViewMat` | mostly identity | the camera rotation |

`ProjMat * ModelViewMat * vec4(Position, 1.0)` is right on both. Anything else is not: world-axis tricks
such as "fade toward the ground" work directly in 1.21.1, and in 1.20.1 need `IViewRotMat * Position`.
To snap to the world grid, pass local coordinates in through `UV0` instead.

## When and where to draw

**Attached to an entity, block entity or particle:** draw inside its renderer with the `MultiBufferSource`
and pose it gives you. No event needed.

**Free in the world:** `VfxManager` from `minecraft-client-vfx` calls you at the right stage. By hand: use one of these, and end your own batch there.

| Loader | Stage | Why |
|---|---|---|
| Forge 1.20.1, NeoForge 1.21.1 | `AFTER_BLOCK_ENTITIES` | **cutout effects**. They write depth, so water in front and behind comes out right |
| Forge 1.20.1, NeoForge 1.21.1 | `AFTER_PARTICLES` | blended and additive. After water and particles, and inside the particles target on Fabulous |
| Fabric 1.21.1 | `WorldRenderEvents.AFTER_ENTITIES` | cutout effects |
| Fabric 1.21.1 | `WorldRenderEvents.LAST` | blended and additive. After water, clouds and weather, with the view matrix set |

- On these events `context.consumers()` (Fabric) can be null, so take
  `Minecraft.getInstance().renderBuffers().bufferSource()` and call `endBatch(type)` yourself.
  Without `endBatch` the quads are drawn later with the wrong target or matrix, or not at all.
- NeoForge 1.21.1: `AFTER_SKY`, `AFTER_LEVEL` and the block-layer stages get a **fresh** pose stack.
- Forge 1.20.1: at `AFTER_LEVEL` the stack is the projection stack, not the view (read from Forge's
  patch). At `AFTER_WEATHER` the view already sits in `RenderSystem` as well, so it would apply twice
  (inferred). `AFTER_PARTICLES` avoids both.
- Never subtract the camera position in floats after building large world coordinates. Subtract in
  doubles first, as the example does, or the effect jitters far from spawn.
- Partial ticks: Forge 1.20.1 `event.getPartialTick()` is a float, NeoForge 1.21.1 returns a
  `DeltaTracker` (`getGameTimeDeltaPartialTick(false)`), Fabric has `context.tickCounter()`. Use it for
  position only. The frames of the drawing stay stepped.

**In a GUI:** `RenderSystem.setShader(() -> shader)`, then `Tesselator`/`BufferBuilder` and
`BufferUploader.drawWithShader`. Shader packs leave this alone, since the world is not being drawn.

## Yarn names for the Fabric example

Trap in Yarn: inside a class that extends `RenderLayer`, the short name `ShaderProgram` means the inherited
`RenderPhase.ShaderProgram`. Write `net.minecraft.client.gl.ShaderProgram` in full there.

| Mojang | Yarn 1.21.1 |
|---|---|
| `ShaderInstance` | `net.minecraft.client.gl.ShaderProgram` |
| `RenderType`, `RenderType.create` | `RenderLayer`, `RenderLayer.of` |
| `RenderStateShard` | `RenderPhase` |
| `CompositeState.builder()` | `MultiPhaseParameters.builder()` |
| `setShaderState`, `setTextureState`, `setTransparencyState` | `program`, `texture`, `transparency` |
| `setCullState(NO_CULL)` | `cull(DISABLE_CULLING)` |
| `setLightmapState(LIGHTMAP)` | `lightmap(ENABLE_LIGHTMAP)` |
| `setWriteMaskState(COLOR_WRITE)` | `writeMaskState(COLOR_MASK)` |
| `createCompositeState(false)` | `build(false)` |
| `DefaultVertexFormat.NEW_ENTITY` | `VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL` |
| `entityTranslucent` | `getEntityTranslucent` |
| `safeGetUniform` | `getUniformOrDefault` |
| `bufferSource().endBatch(type)` | `getEntityVertexConsumers().draw(layer)` |
