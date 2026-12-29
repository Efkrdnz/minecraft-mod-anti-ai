# Shipping your own shader in a mod: the pipeline

For a coding agent that has to put a small, pixelated effect shader into a mod for
Forge 1.20.1, NeoForge 1.21.1 or Fabric 1.21.1. This file holds the decisions. The detail is in
the files listed in `SKILL.md`, and the smallest complete effect is `java/client/ClawScar.java`.

## 1. Decide whether it should be a shader

Draw it as a sprite or an animated texture when the frames are the same every time. That is most
effects, and it survives every shader pack.

Write a shader when at least one of these is true:
- each instance must break up, fill or erode differently, and drawing every variant is not realistic
- the shape follows something live: a charge level, a radius, a hit position, the angle to the player
- one texture must play at many lengths or speeds without new frames (beams, trails, shields)
- the look needs per-texel logic on world data (scene depth, light) that a texture cannot hold

Do not write one for a glow, a pulse, a colour change or a fade. A full-bright sprite, two or three
frames or vertex colour does those.

**The shader is the bonus layer, never the only layer.** With an Iris or Oculus shader pack on, a
custom core shader draws nothing at all (section 5). Plan the vanilla version of the effect first.

## 2. The six parts

1. `assets/<modid>/shaders/core/<name>.json`, `.vsh`, `.fsh`: the program.
2. Registration on the mod's client side, in the loader's own event.
3. One place that the registration callback fills, again after every resource reload: `VfxShaders`.
4. A `RenderType` whose shader state is a **supplier** that asks `VfxShaders`.
5. Code that writes quads into that `RenderType` once per frame.
6. A second `RenderType` from vanilla, plus the check that picks it when a shader pack is on.

| | Forge 1.20.1 | NeoForge 1.21.1 | Fabric 1.21.1 |
|---|---|---|---|
| Register | `RegisterShadersEvent`, mod bus | `RegisterShadersEvent`, mod bus | `CoreShaderRegistrationCallback.EVENT` |
| Create | `new ShaderInstance(event.getResourceProvider(), new ResourceLocation(id, name), format)` | same, `ResourceLocation.fromNamespaceAndPath(id, name)` | `context.register(id, format, callback)` creates it for you |
| Draw in the world, cutout (default) | `RenderLevelStageEvent`, `AFTER_BLOCK_ENTITIES` | the same | `WorldRenderEvents.AFTER_ENTITIES` |
| Draw in the world, blended | `AFTER_PARTICLES` | the same | `WorldRenderEvents.LAST` |
| Reach `RenderType.create` (7 arguments) | opened by Forge | opened by NeoForge | opened by Fabric API |
| Pose stack in that event | already holds the camera rotation | camera-relative, rotation is in `RenderSystem` | camera-relative, rotation is in `RenderSystem` |

`translate(worldPos - cameraPos)` is the right pose on all three, as long as you use the stage in the
table. Other stages differ; see
`references/pipeline-render-types.md`.

## 3. Defaults to use unless there is a reason not to

- **Vertex format `NEW_ENTITY`** for world quads. Vanilla's `entityTranslucent` uses it too, so one
  quad writer feeds both the shader path and the fallback path.
- **Per-quad numbers go into the vertices, not into uniforms.** A uniform has one value per draw call,
  and quads are batched. In this set the vertex `Color` is always **data**: `r` = time or progress, `g` = seed,
  `b` and `a` = whatever the family needs. A tint comes from the ramp, not from the colour.
- **Pass the age as a whole step number** counted in ticks on the Java side. `GameTime` is world time,
  not the effect's age: an effect driven by it starts in the middle.
- **One decision per texel.** `texelFetch` on a drawn mask, `NEAREST` filtering (`blur = false`),
  a `const vec3 RAMP[4]`, and `discard` for holes instead of soft alpha.
- **Draw the shape, let the shader break it.** The mask is hand-placed pixels, the shader removes
  texels by seed. Symmetry comes from formulas such as `length(uv - 0.5)`.
- **Every texel is there or discarded.** Then the quad can write depth, needs no sorting, and is drawn before the
  water. Only a blended type goes late and without depth write (`COLOR_WRITE`). Depth test at its default, culling off.
- **`#moj_import <examplemod:file.glsl>`** with the namespace and angle brackets, always. The quoted form
  resolves differently per loader.
- **Compute fog distance yourself**: `length((ModelViewMat * vec4(Position, 1.0)).xyz)`.
  `fog_distance()` has different arguments in 1.20.1 and 1.21.1, and it is gone in 1.21.6.

## 4. The minimal example

`scar.json`, `scar.vsh`, `scar.fsh` in `assets/examplemod/shaders/core/`, `ClawScar.java` and `ScarType.java` in
`java/client/`: three burning claw marks, 32x32 texels on a 2x2 block quad, 4 colours, a change every 2nd tick,
20 ticks long. `preview/scar_steps.png` shows ages 0 to 10 for three seeds, and the sprite fallback in the last row.

- What keeps it uneven: three hand-set cuts of different length and lean, nicks and loose chips, a hot
  spot that sits off-centre in each cut, a seed that shifts each texel's end by one step, and a lean per hit.
- What keeps it vanilla: whole texels, a drawn mask, a 4-colour ramp, stepped time, burnt texels lit by the world.
- The same shader files serve all three loaders.

**How the Java fits together**

| Class | Job | From |
|---|---|---|
| `VfxManager`, `VfxEffect`, `VfxKind` | which effects run, their clock, draw order, clean-up | `minecraft-client-vfx` |
| `ShaderPacks` | is a pack on | `minecraft-client-vfx` |
| `VfxShaders` | list of all core shaders, the loaded instances, `usable(name)` | `java/client/` |
| `VfxShaderEvents` (Fabric: `VfxShadersFabric`) | registers the list, adds the batches, hooks the screen effects | your loader's folder |
| `ScarType` | the custom type and the vanilla type | `java/client/` |
| `ClawScar` | the quad, for both types | `java/client/` |

Delete from `VfxShaders` what you do not ship: a listed program whose file is missing is logged as an error at every start.
Fabric code uses Mojang mappings. For a Yarn project take the names from `references/pipeline-render-types.md`.
Look at `mappings` in `build.gradle` first, never mix the two.

## 5. Shader packs: the rule that decides the design

On 1.20.1 and 1.21.1, Iris and Oculus let only their own programs write while they draw the world. Any
other `ShaderInstance` still runs, but colour and depth writes are switched off around it. So the
effect does not look wrong with a pack on, **it disappears**, and nothing appears in the log.

Do this:
1. Every frame, ask `ShaderPacks.active()` (no Iris dependency needed). `VfxShaders.usable(name)` does it.
2. If true, draw the same quads with a vanilla type: `RenderType.entityTranslucent(finishedFrames)`.
3. Keep the timing, size and palette the same in both, so gameplay reads the same.

Do not tell players to edit their Iris config, and do not try to force the custom shader through.
Sodium and Embeddium without a pack are no problem as long as you stay in your own namespace.
Details, the list of safe vanilla types and one experimental route: `references/pipeline-shader-packs.md`.

## 6. Order of work

1. Draw the mask and the fallback frames. Get the **fallback** on screen first with the vanilla type.
   Now geometry, timing and position are proven without any GLSL.
2. Add json, vsh and fsh. Compile them outside the game with the shared checker
   (`python scripts/shader_check.py <assets folder>`).
3. Add the name to `VfxShaders`, build the custom `RenderType`, let `VfxShaders.usable` pick the path.
4. In the game: F3+T after each GLSL edit. Then check day and night, behind water, behind glass,
   first and third person, Fast, Fancy and Fabulous graphics.
5. Install Iris or Oculus, turn a pack on **and** off while an effect is alive.
6. Say what you tested and what you did not.

If something goes wrong, go to `references/pipeline-errors.md` before changing code: most failures have one of
twelve causes.

## 7. Versions

One codebase does not cover everything. The shader files here work on 1.20.1 and 1.21.1.
1.21.2 moves paths and replaces `ShaderInstance`, 1.21.5 deletes the program JSON, 1.21.6 replaces loose
uniforms with blocks, 1.21.9 raises GLSL to 330, 26.2 adds Vulkan, 26.3 renames the import.
`references/pipeline-versions.md` has the table. Never paste a tutorial's code without
checking which row it belongs to.

## 8. Files

| File | Read it when |
|---|---|
| `references/pipeline-loading.md` | writing the three shader files, uniforms, samplers, imports, hot reload |
| `references/pipeline-render-types.md` | building the `RenderType`, choosing format, stage and pose |
| `references/pipeline-shader-packs.md` | anything about Iris, Oculus, Sodium, Embeddium, OptiFine |
| `references/pipeline-errors.md` | crash, invisible, black, white, wrong place, no animation |
| `references/pipeline-versions.md` | porting, or reading code from another version |
| `references/pipeline-mcreator.md` | the project is an MCreator workspace |
