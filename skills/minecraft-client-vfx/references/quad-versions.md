# Version differences

## 1.20.1 to 1.21.1

| Task | Forge 1.20.1 | NeoForge 1.21.1, Fabric 1.21.1 (Mojang names) |
|---|---|---|
| start a corner | `vertex(Matrix4f, x, y, z)` | `addVertex(PoseStack.Pose or Matrix4f, x, y, z)` |
| colour | `color(r, g, b, a)`, `color(argb)` | `setColor(r, g, b, a)`, `setColor(argb)` |
| texture | `uv(u, v)` | `setUv(u, v)` |
| overlay | `overlayCoords(int)` | `setOverlay(int)` |
| light | `uv2(int)` | `setLight(int)` |
| normal | `normal(Matrix3f, x, y, z)` | `setNormal(PoseStack.Pose, x, y, z)` |
| end a corner | `endVertex()` **required** | gone |
| forgotten element | wrong or missing geometry | exception that names the missing element (**verify**) |
| direct drawing | `Tesselator.getInstance().getBuilder()`, `begin(mode, format)`, `BufferUploader.drawWithShader(builder.end())` | `Tesselator.getInstance().begin(mode, format)` returns the builder, `BufferUploader.drawWithShader(builder.buildOrThrow())` |
| nothing was drawn | fine | `buildOrThrow()` throws. Use `build()` and check for null |
| own `BufferSource` | `MultiBufferSource.immediate(BufferBuilder)` | `MultiBufferSource.immediate(ByteBufferBuilder)` |
| multiply a matrix | `poseStack.mulPoseMatrix(m)` | `poseStack.mulPose(m)` |
| level event partial tick | `float` | `DeltaTracker` |
| camera rotation in a level event | in the PoseStack | in `RenderSystem`'s model-view |
| `camera.rotation()` for a billboard | plus 180 degrees around Y | as it is |
| beacon beam helper colour | `float[]` | packed `int` |
| `ResourceLocation` | `new ResourceLocation(ns, path)` | `ResourceLocation.fromNamespaceAndPath(ns, path)` |
| Java | 17 | 21 |

The shape code, the block scan, the render types and the effect class are one source for both. Only
`BufferSink` and the loader hook change.

`RenderType.create` and the state constants are not public in the game. Forge 1.20.1 opens `create`, `CompositeState`
and the state classes, and `extends RenderType` reaches the protected constants. NeoForge 1.21.1 opens all of it.
On Fabric 1.21.1 the Fabric API access wideners do. For Fabric 1.20.1, add your own access widener (**verify**).

## After 1.21.1: this code needs changes

| Version | What changes for quads |
|---|---|
| 1.21.2 | Entity renderers use render states: copy position, frame and seed in `extractRenderState`, draw from the state. Shader programs are handled differently. |
| 1.21.5 | Shader JSON files are gone. A `RenderPipeline` in code holds shader, blend, depth, cull and format. `RenderType.create` takes a pipeline, and most setters used in `VfxRenderTypes` are gone. |
| 1.21.9 | `render` becomes `submit`. Custom quads go through `SubmitNodeCollector#submitCustomGeometry(pose, renderType, (pose, consumer) -> ...)`. `SingleQuadParticle` works with layers. |
| 1.21.10 (seen in NeoForge 21.10) | `RenderLevelStageEvent` is split into classes such as `AfterEntities` and `AfterParticles`. There is no `AFTER_BLOCK_ENTITIES`: use `AfterEntities`, which runs after both. State must be collected in `ExtractLevelRenderStateEvent`. |
| 1.21.10 Fabric API | `WorldRenderEvents` moved to the `world` package. Events are split into an extraction phase and a drawing phase, with `BEFORE_ENTITIES`, `AFTER_ENTITIES`, `BEFORE_TRANSLUCENT` and `END_MAIN`. |
| 1.21.11 | Built-in types move from `RenderType` to `RenderTypes`. Types are made from a `RenderSetup`. |

`java/common` keeps working in all of them, because it only calculates corners. Port the sink, the types and the hook.
