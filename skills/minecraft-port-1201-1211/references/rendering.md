# Rendering

Pictures and models did not change. The code that draws did, in four places. A wrong one compiles and draws nothing or at the wrong place, so look at every effect in the game.

## Vertices

| Old | New |
|---|---|
| `c.vertex(m, x, y, z)` | `c.addVertex(m, x, y, z)` |
| `.color(r, g, b, a)` | `.setColor(r, g, b, a)` |
| `.uv(u, v)` | `.setUv(u, v)` |
| `.overlayCoords(o)`, `.uv2(light)` | `.setOverlay(o)`, `.setLight(light)` |
| `.normal(matrix3f, x, y, z)` | `.setNormal(pose, x, y, z)`: the `PoseStack.Pose`, not its normal matrix |
| `.endVertex()` | delete it |

`addVertex` comes first, the others in any order. If a value of the format is missing the game stops with "Missing elements in vertex". `renderToBuffer(..., int color)`: one ARGB number for the four floats, `FastColor.ARGB32.colorFromFloat(a, r, g, b)`.

## Tesselator

```java
BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
... addVertex ...
MeshData mesh = buffer.build();                       // null when nothing was written
if (mesh != null) BufferUploader.drawWithShader(mesh);
```

`Tesselator.end()` and `getBuilder()` are gone. `buildOrThrow()` stops the game on an empty mesh: use it only where at least one quad is always there. `POSITION_COLOR_TEX` is `POSITION_TEX_COLOR` too: another order of the parts, so set them by name as above.

## Level stage

`RenderLevelStageEvent`: the `PoseStack` is empty. The turn of the camera is in `event.getModelViewMatrix()` and already in `RenderSystem.getModelViewMatrix()`.

- Code that draws with `RenderType` buffers or `drawWithShader` and only moves by minus the camera position: works as it is, the game's own matrix turns it.
- Code that took the camera's turn out of the pose (for a billboard or its own shader uniform): take it from `event.getModelViewMatrix()`.
- Code that turned the pose itself by the camera: delete that turn, or it is done twice.
- `event.getPartialTick()` is `event.getPartialTick().getGameTimeDeltaPartialTick(false)`.

Test: stand still, look around. The effect must stay at its place in the world. Then walk with view bobbing on.

## Model view

`RenderSystem.getModelViewStack()` is a JOML `Matrix4fStack`: `pushMatrix()`, `popMatrix()`, `translate(...)`, `mul(...)`, then `RenderSystem.applyModelViewMatrix()` as before.

## Model color

`Model.renderToBuffer(pose, consumer, light, overlay, color)`. `setupAnim` as before. `LayerDefinition` as before. In `LivingEntityRenderer`: `setupRotations(entity, pose, bob, yRot, partialTick, scale)`.

## Shaders

`RegisterShadersEvent` and core shader files (`assets/ID/shaders/core/x.json`, `.vsh`, `.fsh`) as before. Our test mods' GLSL files ran unchanged.

- The vertex format in code and `attributes` in the JSON must fit, as before.
- Uniforms the game sets have the same names (`ModelViewMat`, `ProjMat`, `GameTime`, `ColorModulator`, `FogStart` ...).

### Shader blend

The `"blend"` part of a core shader's JSON does nothing any more. Set it in the `RenderType` (`setTransparencyState`) or with `RenderSystem.blendFunc` before drawing. If an effect that glowed looks flat or has black edges, this is why.

## Item extensions

`Item.initializeClient(consumer)` is gone:

```java
@SubscribeEvent
public static void extensions(RegisterClientExtensionsEvent event) {
    event.registerItem(new IClientItemExtensions() { ... }, ModItems.PIKE.get());
}
```

The same event has `registerBlock`, `registerFluidType`, `registerMobEffect`. An own item renderer: `getCustomRenderer()` in there; the item model keeps `"parent": "builtin/entity"`.

## Extra models

`ModelEvent.RegisterAdditional`: `event.register(ModelResourceLocation.standalone(id("item/pike_big")))`, and ask for it with the same `ModelResourceLocation`. `ModelResourceLocation.inventory(id)` for an item's own model.

## Block entity

`BlockEntityRenderer.getRenderBoundingBox(T)` in place of `getRenderBoundingBox()` in the block entity. Big or tall effects vanish at the screen's edge if this is missing. `shouldRenderOffScreen` as before.

## Particles

`ParticleRenderType.begin(Tesselator, TextureManager)` returns the `BufferBuilder` (or null for nothing), `end` is gone. `TextureSheetParticle` as before.

Sources: NeoForge news 21.0 (13 June 2024); primer 1.21 "Vertex Consumer", "ShaderInstance"; docs 1.21.1 `resources/client/particles`; `RenderLevelStageEvent.java`, `RegisterClientExtensionsEvent.java` in branch 1.21.1; `VertexConsumer`, `MeshData`, `ModelResourceLocation` in the 1.21.1 jar.
