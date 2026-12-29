# What changes after 1.21.1

The shader file rows come from comparing the vanilla `particle` shader and the include folder of each
version. The Java rows come from the NeoForge primers, the NeoForge source and Fabric API's branches.

## Shader files

| | 1.20.1 | 1.21.1 | 1.21.2 to 1.21.4 | 1.21.5 | 1.21.6 to 1.21.8 | 1.21.9 to 26.2 | 26.3, 26.4 |
|---|---|---|---|---|---|---|---|
| Program JSON | yes, with `blend` and `attributes` | yes, neither needed | yes, `defines` added | **gone** | gone | gone | gone |
| `vertex` in the JSON | `examplemod:scar` | `examplemod:scar` | `examplemod:core/scar` | - | - | - | - |
| `#version` | 150 | 150 | 150 | 150 | 150 | **330** | 330 |
| Import | `#moj_import <fog.glsl>` | same | `#moj_import <minecraft:fog.glsl>` | same | same | same | **`#include <minecraft:fog.glsl>`** |
| Uniforms | loose | loose | loose | loose | **blocks** (`std140`) | blocks | blocks |
| Fog helper | `fog_distance(mat, pos, shape)` | `fog_distance(pos, shape)` | same as 1.21.1 | same | `fog_spherical_distance`, `fog_cylindrical_distance`, `apply_fog` | same | same |
| Inputs and varyings | `in`/`out` | same | same | same | same | same | `layout(location = n)` on all |

From 1.21.6 the matrices, colour, time and fog come from vanilla includes, not from your own `uniform` lines:

| Include | Block | Holds |
|---|---|---|
| `dynamictransforms.glsl` | `DynamicTransforms` | `ModelViewMat`, `TextureMat`, `ColorModulator`, `ModelOffset` |
| `projection.glsl` | `Projection` | `ProjMat` |
| `globals.glsl` | `Globals` | `GameTime`, `ScreenSize`, `CameraBlockPos`, `CameraOffset` and more |
| `fog.glsl` | `Fog` | `FogColor` and the start and end distances |

Import them, never copy the block by hand: the member order of `Globals` changed between 1.21.11 and 26.1, and a copied
block then reads the wrong bytes without an error.

## Java

| Version | What replaces what |
|---|---|
| 1.21.2 | `ShaderInstance` splits into `ShaderProgram` (id, format, defines) and `CompiledShaderProgram`. `ShaderManager` loads them, `CoreShaders` lists vanilla's. NeoForge: `RegisterShadersEvent.registerShader(ShaderProgram)`. Fabric API: `CoreShaderRegistrationCallback` is gone (absent from the 1.21.4 branch) |
| 1.21.5 | `RenderPipeline` in Java holds shaders, blend, depth, cull, format and samplers. `ShaderStateShard`, `RenderSystem.setShader` are removed. NeoForge: `RegisterRenderPipelinesEvent`. Fabric: `RenderPipelines.register`, opened by Fabric API. Custom uniforms do not fit into a `RenderType`, so per-vertex data matters even more |
| 1.21.6 | uniform buffers (`Std140Builder`, `RenderPass.setUniform`), GUI drawn from render states |
| 1.21.9 | Fabric's `WorldRenderEvents` is missing in the 1.21.9 branch, back in `rendering.v1.world` from 1.21.10 |
| 1.21.11 | `RenderType.create(String, RenderSetup)` in package `net.minecraft.client.renderer.rendertype`; `ResourceLocation` is named `Identifier` in Mojang mappings |
| 26.1 | Fabric: `LevelRenderEvents` in `rendering.v1.level`. Fabric API sources use Mojang names |
| 26.2 | **Vulkan** as a second backend: GLSL is translated to SPIR-V. Raw OpenGL calls in a mod break there. Samplers and uniforms go into `BindGroupLayout`s. Depth is reversed (`GREATER_THAN_OR_EQUAL`) |
| 26.3+ | order-independent transparency files appear (`oit*.glsl`), and vanilla's translucent shaders branch on `OIT_*` defines |

## What survives a port

The mask texture, the palette, the step logic in the fragment shader's `main`, the quad positions, the
timing and the fallback frames. What does not: the JSON, the registration, the `RenderType` and the vertex
shader's header.

So keep the interesting part in functions that take plain values, in `assets/examplemod/shaders/include/`, for example
`vec4 burn(vec4 mask, int step, int seed)`. A port then rewrites the 30 lines around it, not the effect.

A 1.21.5+ pipeline has this outline (from the NeoForge 1.21.5 primer, not compiled here):

```java
RenderPipeline.builder()
        .withLocation(id("pipeline/scar"))
        .withVertexShader(id("core/scar"))      // assets/examplemod/shaders/core/scar.vsh
        .withFragmentShader(id("core/scar"))
        .withVertexFormat(DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS) // changed again in 26.2
        .withSampler("Sampler0").withSampler("Sampler2")
        .withBlend(BlendFunction.TRANSLUCENT)
        .withDepthWrite(false).withCull(false)
        .build();
```

Uniforms such as `ModelViewMat` must be declared on it as well. Copy the list from a vanilla pipeline of the
exact version.
