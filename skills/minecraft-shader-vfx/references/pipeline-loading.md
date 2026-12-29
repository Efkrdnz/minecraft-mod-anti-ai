# The three shader files and how they load

Applies to 1.20.1 and 1.21.1 unless a line says otherwise.

## Where the files go

```
assets/examplemod/shaders/core/scar.json     program: which stages, samplers, uniforms
assets/examplemod/shaders/core/scar.vsh      vertex shader
assets/examplemod/shaders/core/scar.fsh      fragment shader
assets/examplemod/shaders/include/burn.glsl  shared functions, optional
assets/examplemod/textures/vfx/...        masks and sprites
```

Subfolders work: `examplemod:vfx/scar` is `core/vfx/scar.json`. Use lower case only.
`shaders/post` and `shaders/program` are for full-screen effects, a different system (`references/screen-post-chain.md`).

## The JSON

```json
{
    "blend": { "func": "add", "srcrgb": "srcalpha", "dstrgb": "1-srcalpha" },
    "vertex": "examplemod:scar",
    "fragment": "examplemod:scar",
    "attributes": [ "Position", "Color", "UV0", "UV1", "UV2", "Normal" ],
    "samplers": [ { "name": "Sampler0" }, { "name": "Sampler2" } ],
    "uniforms": [
        { "name": "ModelViewMat", "type": "matrix4x4", "count": 16, "values": [ 16 numbers ] },
        { "name": "FogStart", "type": "float", "count": 1, "values": [ 0.0 ] },
        { "name": "MyInt", "type": "int", "count": 1, "values": [ 0 ] }
    ]
}
```

- `vertex` and `fragment` need the namespace. Without it the game looks in `minecraft`.
  Several programs may share one `.vsh`; that is normal and saves files.
- `attributes`: 1.20.1 reads it, so list the attributes of the vertex format in the format's order.
  Vanilla dropped it by 1.20.6. Leaving it in on 1.21.1 is harmless.
- `blend`: 1.20.1 applies it when the program is applied, after the `RenderType` has set its own blend.
  Keep both equal, or the JSON wins. Vanilla 1.21.1 files no longer have it, and there the
  `RenderType`'s transparency state alone decides. Leaving it in is harmless.
- `count` is the number of values: a `vec4` is `"type": "float", "count": 4`. A `mat4` is
  `matrix4x4` with 16.
- **List every uniform and sampler the GLSL uses.** One that is missing here is never set: the value
  stays 0 and nothing warns you.
- A listed uniform that the compiled program does not use gives a log line (`could not find uniform
  named`), not a crash. Remove it from the list, or use it.

## Uniforms the game fills for you

| Name | GLSL type | Holds |
|---|---|---|
| `ModelViewMat` | mat4 | `RenderSystem`'s model-view matrix |
| `ProjMat` | mat4 | projection |
| `ColorModulator` | vec4 | `RenderSystem.setShaderColor`, normally 1,1,1,1. Multiply by it |
| `GameTime` | float | world time as 0 to 1 over 24000 ticks. `GameTime * 24000.0` is ticks, with the partial tick in it |
| `ScreenSize` | vec2 | framebuffer size in pixels |
| `FogStart`, `FogEnd` | float | in blocks |
| `FogColor` | vec4 | alpha is the fog strength |
| `FogShape` | int | 0 sphere, 1 cylinder |
| `Light0_Direction`, `Light1_Direction` | vec3 | the two fixed entity lights |
| `TextureMat` | mat4 | set by scrolling types such as the glint |
| `LineWidth`, `GlintAlpha`, `ChunkOffset` | float, float, vec3 | lines, glint, terrain |
| `IViewRotMat` | mat3 | **1.20.1 only**, inverse camera rotation. It is not in 1.21.1 |

`GameTime` facts: it jumps from 1 to 0 once every 20 minutes, it freezes when the world does, and all
effects share it. Use it for endless idle loops, stepped: `int frame = int(GameTime * 24000.0) / 3;`
For anything with a beginning, send the age.

## Your own uniforms

Only for values that are the same for the whole draw call (a config setting, a boss phase).
List them in the JSON, then set them before the batch is drawn:

```java
shader.safeGetUniform("Phase").set(2);   // no crash if the compiler dropped the uniform
```

Setting it between two effects in one batch changes both. To tie it to the render type, set it from
the texturing state, which runs as part of the type's setup:

```java
stateBuilder.setTexturingState(new TexturingStateShard("examplemod_phase",
        () -> myShader.safeGetUniform("Phase").set(phase), () -> { }));
```

## Samplers

| Name | Filled by |
|---|---|
| `Sampler0` | the `TextureStateShard` of the render type |
| `Sampler1` | the hurt and white-flash overlay, with `OVERLAY` state |
| `Sampler2` | the lightmap, with `LIGHTMAP` state |
| `Sampler3` and up | free. Use `MultiTextureStateShard`, or `RenderSystem.setShaderTexture(3, id)` before drawing |

- Data textures (masks, ramps) must be read with `texelFetch`. Add no `.mcmeta` with `"blur": true`.
- Store data as whole steps (`life * 25`) and round when reading (`int(r * 255.0 + 0.5) / 25`).
- Save PNGs without premultiplied alpha: some editors zero the colour of transparent pixels.
- Particle and block sprites live in an atlas. There `textureSize` is the atlas size, so a texel grid
  must come from the sprite's own UVs. A texture of your own avoids the problem.

## Lightmap

`UV2` is block light and sky light, each times 16. Vanilla reads it in the vertex shader:
`texelFetch(Sampler2, UV2 / 16, 0)`. For an effect, multiply **some** ramp entries by it: burnt edges,
smoke and debris take world light, the hot core stays as painted. All lit looks dull, all full-bright
looks pasted on.

## Fog

```glsl
#moj_import <fog.glsl>
fragColor = linear_fog(color, fogDistance, FogStart, FogEnd, FogColor);
```

`linear_fog` has the same arguments in 1.20.1 and 1.21.1. With additive blending do not mix toward
the fog colour, that adds light: multiply by `linear_fog_fade(fogDistance, FogStart, FogEnd)`.

## moj_import

| Written | Forge 1.20.1, NeoForge 1.21.1 | Fabric 1.21.1 |
|---|---|---|
| `<fog.glsl>` | `minecraft:shaders/include/fog.glsl` | same |
| `<examplemod:burn.glsl>` | `examplemod:shaders/include/burn.glsl` | same |
| `"burn.glsl"` | next to the importing file, but in namespace **minecraft** | next to the importing file, in your namespace |

So use the second form for your own files. Import each file once per stage; a repeated import is
skipped. Leave `#version` in the include file if you like, vanilla does. An include that is missing
becomes `#error ...` in the source, and the log says `Could not open GLSL import`.

## GLSL limits

`#version 150` is OpenGL 3.2, the vanilla level here. You have `texelFetch`, `textureSize`, `uint`
maths and shifts, `flat` varyings, constant arrays and `discard`. You do not have
`layout(location = ...)` on inputs or uniforms, `floatBitsToUint`, compute or image writes.
Keep the source ASCII. Integers between the stages must be `flat`.

## Hot reload

1. Edit the file under `src/main/resources`.
2. Copy it into the running game's build output: IntelliJ **Build project** (Ctrl+F9), or Gradle
   `processResources`.
3. **F3+T** in the game. It reloads all resources, and the loader runs the registration again.

The old `ShaderInstance` is closed at that moment, which is why the field must be refilled by the
callback and the render type must hold a supplier. For faster loops, compile outside the game with the
shared `shader_check.py` first.

In vanilla a GLSL error at startup stops the game ("could not reload shaders"). The loader classes here catch it per program, log
`shader NAME did not load` and go on with the baked sheet. Search the log for that line: the effect may look right without its shader. Debug by output: `fragColor = vec4(fract(texCoord0 * 32.0), 0.0, 1.0);` shows the
grid, `vec4(vec3(float(stepAndSeed.x) / 10.0), 1.0)` shows whether the age arrives. RenderDoc
captures the draw call when output alone does not explain it.
