# Renderers, performance, shaders

Read this when deciding how a thing is drawn, when it lags, or when someone asks for a
shader. Look rules for shaders are in `../minecraft-ability-vfx/references/shader-policy.md`.

Contents: Baked model, Block entity renderer, Static / dynamic split, Partial tick, Draw
call, Instancing, Render bounding box, Render distance, Core shader, Post-processing,
Shader pack compatibility, Fallback path, PBR maps.

### Baked model (baked model, önceden pişmiş model) `minecraft`
- **Meaning:** a model turned into quads once and built into the chunk mesh.
- **What it changes:** a hundred of them cost almost nothing per frame, and they get smooth
  lighting. Replaces a renderer that redraws a motionless block every frame.
- **Prompt line:** `Render the block as a normal JSON baked model. No block entity renderer unless something moves between states.`
- **In Minecraft:** the default for blocks. A block that extends `BaseEntityBlock` is invisible
  until `getRenderShape` returns `RenderShape.MODEL`. Per-block data goes through
  `ModelData` (Forge, NeoForge) or the Fabric renderer API; Sodium 0.6 supports that API without Indium.
- **Overuse:** changing blockstates every tick to animate a baked model rebuilds the chunk.

### Block entity renderer, BER (BER, block entity renderer) `minecraft`
- **Meaning:** code that draws a block every frame.
- **What it changes:** needed for smooth motion, held items, fluid levels and text.
- **Prompt line:** `Use a BER only for the spinning gear and the displayed item. State why a baked model cannot do it.`
- **In Minecraft:** `EntityRenderersEvent.RegisterRenderers` on Forge and NeoForge,
  `BlockEntityRenderers.register` (Yarn `BlockEntityRendererFactories`) on Fabric 1.21.1.
  Items in 3D: `BlockEntityWithoutLevelRenderer`, or Fabric `BuiltinItemRendererRegistry`.
- **Overuse:** storage walls and decoration. Mods such as Enhanced Block Entities exist to
  turn vanilla's own ones back into baked models.

### Static / dynamic split (sabit ve hareketli parça ayrımı) `general`
- **Meaning:** the body is baked, only the moving part is drawn by the renderer.
- **What it changes:** best look and speed together; the body keeps AO. Replaces an all-BER
  machine with flat lighting.
- **Prompt line:** `Split it: housing in the blockstate model, only the 3-element fan in the BER. Both use the same texture and the same texel density.`
- **In Minecraft:** load the moving part as an extra model: `ModelEvent.RegisterAdditional` (Forge,
  NeoForge) or `ModelLoadingPlugin` with `addModels` (Fabric 1.21.1). Keep `RenderShape.MODEL`.
- **Overuse:** splitting when the "moving" part only has two positions; use blockstates.

### Partial tick, interpolation (partialTick, ara kare) `minecraft`
- Full entry: `../minecraft-terms-animation/references/minecraft-tools.md`. In a renderer: keep the previous and current
  value, draw `Mth.lerp(partialTick, prev, current)`, never use `System.currentTimeMillis()`.

### Draw call, batching (draw call, toplu çizim) `general`
- **Meaning:** each separate order to the graphics card costs time, whatever its size.
- **What it changes:** many small parts share one buffer. Replaces a buffer flush per cube.
- **Prompt line:** `Batch it: one texture and one RenderType per renderer, take the VertexConsumer once from the given MultiBufferSource, no Tesselator and no endBatch() inside the loop.`
- **In Minecraft:** same `RenderType` = same batch. Alternating two types for each part breaks batching.
- **Overuse:** not worth restructuring for one or two rare blocks.

### Instancing (instancing, örnekleme) `general`
- **Meaning:** one model is drawn many times in one order, with a list of positions.
- **What it changes:** hundreds of gears stay smooth. Create gets this from its Flywheel library.
- **Prompt line:** `Expected count: over 200 moving parts in view. Consider Flywheel instancing, and keep a plain BER as the fallback.`
- **In Minecraft:** Flywheel (visuals and instances) is the known option; check the version
  for your loader and its shader pack support.
- **Overuse:** an extra dependency for a mod with three moving blocks.

### Frustum culling, render bounding box (görüş dışı atma, render kutusu) `general`
- **Meaning:** things outside the camera view are skipped, judged by a box around them.
- **What it changes:** big models no longer pop out when you look slightly away.
- **Prompt line:** `The model reaches 2 blocks up, so give the renderer a bounding box of 1x3x1. Do not use an infinite box.`
- **In Minecraft:** NeoForge 1.21.1: `getRenderBoundingBox(blockEntity)` on the renderer, default
  one block. Forge 1.20.1: `getRenderBoundingBox()` on the block entity, default the collision
  shape. Vanilla and Fabric: `shouldRenderOffScreen` is the simple switch. Mobs use their own culling box.
- **Overuse:** infinite boxes draw it even behind you.

### Render distance of a renderer (renderer görüş mesafesi) `minecraft`
- **Meaning:** how far away a block entity is still drawn.
- **What it changes:** small detail stops early, large landmarks stay visible.
- **Prompt line:** `Draw the displayed item and the text only within 24 blocks; the machine body is baked and stays visible.`
- **In Minecraft:** `getViewDistance()` on the renderer; the usual vanilla value is 64 blocks.
- **Overuse:** raising it to 256 for every block.

### Core shader (core shader) `minecraft`
- **Meaning:** a GPU program that replaces how one render type colors its pixels.
- **What it changes:** true distortion, dissolve, portal depth, or a new shape per cast. Knowing the
  name lets you refuse it when a texture would do, or ask for it exactly.
- **Prompt line:** `No custom core shader. Do it with a 4-frame texture and vanilla render types. If you think it is impossible, name the exact part that needs a shader first.` Or, if you want one: `Core shader on a quad: UV snapped to 16 texels per block first, 5-colour ramp, hard cutout, new picture every 2 ticks, one heavy side, seed per cast, baked sheet as fallback.`
- **In Minecraft:** `assets/<ns>/shaders/core/`; `RegisterShadersEvent` (Forge, NeoForge),
  `CoreShaderRegistrationCallback` (Fabric 1.21.1). This API was reworked after 1.21.1.
- **Overuse:** fresnel rims, scrolling noise and gradients on a pixel-art block.

### Post-processing (post-processing, ekran efekti) `general`
- **Meaning:** an effect on the finished picture of the whole screen.
- **What it changes:** fits a rare, short, full-screen state such as a scope or a curse.
- **Prompt line:** `No post-processing. Use a full-screen 16-color overlay PNG for 10 ticks instead.`
- **In Minecraft:** `PostChain`, JSON in `shaders/post/`; vanilla's own examples are the
  creeper and spider spectator views. The Veil library offers a pipeline for 1.21.1.
- **Overuse:** bloom, chromatic aberration and vignette on by default. Offer an off switch.

### Shader pack compatibility, Iris / Oculus (shader paketi uyumu) `minecraft`
- **Meaning:** the mod still looks right when the player uses a shader pack.
- **What it changes:** effects do not vanish or turn black for many players.
- **Prompt line:** `Must work with Sodium and Iris: vanilla RenderTypes and vertex formats, or an own shader with a vanilla fallback. Test with no pack and with one common pack, day and night.`
- **In Minecraft:** Iris ignores mod core shaders while a pack is loaded; its developers advise
  avoiding own shaders or adding a path without them. Vanilla types map to pack programs:
  `eyes` has its own one, block entities another.
- **Overuse:** no per-pack fixes. Do not chase each pack's look.

### Fallback path (yedek çizim yolu, fallback) `general`
- **Meaning:** a simpler version that is used when the fancy one cannot run.
- **What it changes:** the effect always shows something readable.
- **Prompt line:** `Fallback path: if IrisApi.getInstance().isShaderPackInUse() is true, draw the plain textured quad with entityTranslucent. Both paths have the same size and timing.`
- **In Minecraft:** guard it with an "is the mod loaded" check, so Iris stays optional.
- **Overuse:** two paths for something that never needed a shader. Drop the shader.

### PBR maps, labPBR (PBR haritaları, _n ve _s) `general`
- **Meaning:** extra textures for roughness, metal and bumps, read only by shader packs.
- **What it changes:** nothing in the normal game. A polite extra for pack users.
- **Prompt line:** `No PBR in the base textures. Optional extra: a _s map that marks only the rune pixels as emissive.`
- **In Minecraft:** the labPBR standard uses `<name>_n.png` and `<name>_s.png`; emission is the alpha of
  `_s`, 0-254, and 255 means none.
- **Overuse:** asking for "PBR" in a prompt makes the AI paint fake reflections into the texture.
