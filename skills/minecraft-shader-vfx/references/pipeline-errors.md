# Symptoms, causes, fixes

Log texts are quoted from loader patches and bug reports where marked (log). The rest are symptoms.

| What you see | Cause | Fix |
|---|---|---|
| Crash on start or F3+T, `could not reload shaders` (log) | GLSL error, or a file is missing | read the first `ERROR: 0:NN` below it. Line numbers count the pasted imports too |
| `Could not open GLSL import` (log) | wrong name, or the quoted import form on Forge | `#moj_import <examplemod:file.glsl>` in `assets/examplemod/shaders/include/` |
| File not found: `minecraft:shaders/core/<yours>.vsh` | no namespace in the JSON's `vertex` or `fragment` | `"examplemod:scar"` |
| `fog_distance` no matching function | shader copied between 1.20.1 and 1.21.1 | compute the distance yourself |
| `... could not find sampler named X in the specified shader program` (log) | listed in JSON, not used in GLSL | remove it from the JSON, or use it. Only a warning |
| Effect invisible, no log | shader pack on | fallback path, `references/pipeline-shader-packs.md` |
| Effect invisible, no pack | no `endBatch`; or a stage whose pose lacks the camera; or everything discarded | draw the same quads with `entityTranslucent` to split geometry from shader |
| Visible from one side only | culling | `NO_CULL`, or fix the vertex order |
| Follows the camera or sits at spawn | camera position not subtracted | `translate(pos - camera)` |
| Turns with the view, or doubles its rotation | wrong stage | the stage table in `references/pipeline-render-types.md` |
| Jitters far from spawn | float world coordinates | subtract in doubles first |
| Black | `ColorModulator`, light or a uniform is 0 because the JSON does not list it | list it |
| Black only at night | all colours multiplied by the lightmap | light only the dull ramp entries |
| White or washed out | additive blend on stacked quads | normal blend, one additive core at most |
| Purple and black squares | texture path wrong, or `.png` missing in the id | `textures/vfx/scar_mask.png` in full |
| Soft or smeared texels | `texture()` with blur, or mipmaps | `texelFetch`, `TextureStateShard(tex, false, false)` |
| Square holes in water or in other effects | depth writes on | `COLOR_WRITE` |
| Every effect shows the same frame | age sent as a uniform to a batch | send it in the vertices |
| Starts in the middle of its animation | driven by `GameTime` | send the age |
| Hitch every 20 minutes | `GameTime` wraps | same |
| Works, then stops after F3+T | `ShaderInstance` cached somewhere | supplier, refilled by the callback |
| Crash `Not filled all elements of the vertex` (1.20.1), `Missing elements in vertex` (1.21.1) | format and written vertex differ | write every element, in order on 1.20.1 |
| Garbage numbers in `UV1` or `UV2` | declared `vec2` | `ivec2`, and `flat` for the varying |
| Blend differs from the RenderType's (1.20.1) | JSON `blend` wins | make both equal |
| Dedicated server crash, `ClassNotFoundException` for a client class | shader or render class loaded on the server | keep it in client-only classes: `value = Dist.CLIENT`, Fabric `client` entrypoint |
| Fine on NVIDIA, fails on AMD, Intel or Mac | GLSL above 150, missing `#version`, whole numbers where floats belong (`max(x, 0)`), or non-ASCII text | strict 150, `1.0` for floats, run the shared checker |

## Finding it in four steps

1. Draw the quads with `RenderType.entityTranslucent(fallback)`. Not visible: the bug is in Java.
2. Same quads, custom type, fragment shader reduced to `fragColor = vec4(1.0, 0.0, 1.0, 1.0);`.
   Not visible: registration, JSON, blend or a pack.
3. Output one input at a time as colour: UV, step, seed, light.
4. Put the logic back one block at a time, F3+T after each.
