# Iris, Oculus, Sodium, Embeddium, OptiFine

Read from the source of Iris (branches 1.20.1, 1.21.1, 1.21.11, 26.4), Oculus 1.20.1, Sodium 1.21.1
and Embeddium 20.1. Not run with a pack.

## What happens to a custom core shader with a pack on

While the world is drawn into the main framebuffer, Iris and Oculus replace every vanilla shader with
the pack's program. A `ShaderInstance` that is not one of theirs still runs, but they set the colour
mask and depth mask to off when it is applied. Result: **invisible, no error, no log line**.

| Situation | Custom shader |
|---|---|
| Iris or Oculus installed, no pack active | draws normally |
| Pack active, drawing in the world | invisible |
| Pack active, drawing in a GUI or the HUD | draws normally |
| Pack active, drawing into your own framebuffer | runs, but you still have to get the result on screen |

Iris 1.21.1 has a player setting `allowUnknownShaders` (in `iris.properties`, off by default) that lets
unknown shaders through. Oculus 1.20.1 does not have it. It belongs to the player: do not change it, and do not
build on it.

## Detecting a pack

`IrisApi.getInstance().isShaderPackInUse()` in `net.irisshaders.iris.api.v0`. Same package and class in
Iris and Oculus. It also returns false when the pack failed to compile, which is what you want.

Use the `ShaderPacks` class from `minecraft-client-vfx` (`VfxShaders.usable` asks it): it finds the API by name, so no dependency and no crash
when Iris is missing. Ask every frame, because packs are toggled with a key.

Checking the mod list (`iris`, `oculus`) is **not** enough: most players who have Iris play some time
without a pack, and would lose the shader for nothing.

`isRenderingShadowPass()` is true while the pack draws shadows. The world events above do not run then,
but entity and block entity renderers do. Skip the effect there, or it casts a shadow in the shape
of its quad.

OptiFine (Forge 1.20.1) has no API. The class `net.optifine.shaders.Shaders` with the static boolean
`shaderPackLoaded` is what mods read by reflection. Verify before relying on it.

## The fallback

Same quads, finished frames, vanilla type. Vanilla types survive because Iris swaps in the pack's
own program for them.

| Type | With a pack it is drawn as | Good for |
|---|---|---|
| `entityTranslucent(tex)` + `FULL_BRIGHT` | translucent entity | **the default**. Bright, no extra glow |
| `entityCutoutNoCull(tex)` | cutout entity | hard-edged shapes with no see-through texels |
| `entityTranslucentEmissive(tex)` | glowing entity layer | small cores. Many packs add bloom to it |
| `eyes(tex)` | glowing entity layer | same, additive in vanilla |
| `beaconBeam(tex, true)` | beacon beam | beams. Many packs add bloom to it |
| `lightning()` | lightning | untextured bolts |
| a normal particle | particle | bursts, dust, sparks |

Pick `entityTranslucent` unless the glow is wanted: the emissive types hand the look to the pack, and
packs like haze.

Avoid NeoForge's `NeoForgeRenderTypes.getUnlitTranslucent` and Forge's twin as a fallback. They use a loader
shader of their own, not a vanilla one, and nothing in the Iris or Oculus source handles it by name (inferred: it
disappears too).

What to keep the same in both paths: position, size, life in ticks, palette, and the moment of impact.
What may differ: how it breaks up. Export the frames from the shader itself or from the same mask, as
`scripts/make_scar.py` does, so they match.

## One experimental route

At `RenderLevelStageEvent.Stage.AFTER_LEVEL` on Forge and NeoForge, Iris and Oculus have already finished their last
pass and no longer block custom shaders. The world's depth is still in the main framebuffer. So a custom shader
drawn there should appear, on top of the finished picture: no pack lighting, no pack fog, drawn over water.
The pose must be built by hand from the camera (NeoForge: `event.getModelViewMatrix()`).
This is read from the source and **not tried in a game**. Offer it only for an effect that has no meaning
without its shader, and test it with at least three packs.

## Sodium and Embeddium

They replace terrain and cloud rendering, not entities, particles or your own types. On loading they scan
external resource packs for files in the `minecraft` namespace named like the terrain shaders
(`rendertype_solid`, `rendertype_cutout`, `rendertype_cutout_mipped`, `rendertype_translucent`,
`rendertype_tripwire`, `rendertype_clouds`) or `light.glsl` and `fog.glsl`, and show a warning. So:

- keep all your files in your own namespace, never override a `minecraft` shader from a mod
- do not expect a changed terrain shader to do anything with them installed
- effects on blocks (cracks, runes on the ground) must be separate quads, not terrain shader edits

## Later versions

From 1.21.5 there is a real answer: tell Iris which of its programs to use for your pipeline.

```java
IrisApi.getInstance().assignPipeline(MY_PIPELINE, IrisProgram.ENTITIES_TRANSLUCENT); // API v0.3
```

The pack's program then draws your quads, so your GLSL does not run, but the quads are visible with your
texture. Without it, Iris 1.21.11 logs `Missing program ... in override list ... could lead to weird
rendering`. The texture must therefore look right by itself: the fallback frames are still needed.

## Test list

1. No Iris. 2. Iris or Oculus, no pack. 3. A light pack. 4. A heavy pack with bloom. 5. Switch the pack while
the effect lives. 6. Fabulous graphics without a pack. Write down which ones you really ran.
