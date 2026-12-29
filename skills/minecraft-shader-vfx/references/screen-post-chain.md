# Vanilla post chains in 1.20.1 and 1.21.1

A post chain is a list of full-screen passes in JSON. Vanilla uses it for the creeper, spider and
enderman views, the glowing outline, Fabulous transparency and, from 1.20.5 on, the menu blur.

## Files

```
assets/<ns>/shaders/post/<chain>.json        targets and passes
assets/<ns>/shaders/program/<name>.json      one program: vsh, fsh, samplers, uniforms, blend
assets/<ns>/shaders/program/<name>.fsh
```

Working examples: `low_res.json` and `dark_world.json` in `assets/examplemod/shaders/post/`.

**Chain**

| Field | Meaning |
|---|---|
| `targets` | names of temporary targets. A plain string is as large as the window and is resized with it. An object `{ "name", "width", "height" }` keeps a fixed size |
| `passes[].name` | program to run |
| `intarget`, `outtarget` | `minecraft:main` or a target name. They must not be the same: a pass cannot read what it writes |
| `auxtargets[]` | extra samplers: `{ "name": "DepthSampler", "id": "minecraft:main:depth" }`, or a texture from `textures/vfx/<id>.png` with `width`, `height` and `bilinear` |
| `uniforms[]` | `{ "name", "values" }`, overrides the default of the program |
| `use_linear_filter` | 1.21.1 only. Leave it out: nearest is what the pixel look needs |

**Program**

- Vertex shader `sobel` or `blit` from vanilla. Both give `texCoord`, `sobel` also `oneTexel`.
- The input sampler is always called `DiffuseSampler`.
- `ProjMat`, `InSize`, `OutSize`, `ScreenSize` and `Time` are filled in if they are listed. `Time` runs from
  0 to 1 and starts again every 20 ticks: good for a loop, useless for "ticks since the cast". Send your
  own uniform for that.
- **No `#moj_import`.** Post programs are loaded by another loader than core shaders. Paste the helper
  functions into the file.
- Write alpha 1.0. The vanilla `blit` program blends with source alpha, so a lower value lets old pixels
  through.

## Traps

- **Fixed-size targets are not square.** A 320 x 180 target gives stretched pixels on every window that is
  not 16:9. Compute the big pixel from the window size in the shader instead, as `low_res` does.
- **`minecraft:main:depth` is almost empty.** Vanilla runs its chain after the hand, and depth was cleared
  just before the hand. A chain that needs world depth must run at the end of the level.
- **Fabric.** Vanilla builds the program path from the plain name in the `minecraft` namespace, so
  `examplemod:low_res` does not load. Either put the program at
  `assets/minecraft/shaders/program/example_low_res.*` and use `example_low_res`, or depend on the Satin
  library, which adds namespaces, uniforms and resizing. The chain file itself may be in your namespace.
  Forge and NeoForge patch this and accept the namespace.

## Running your own chain

Do not use `GameRenderer.loadEffect`. It is one shared slot: looking through a creeper, or another mod,
replaces your effect, and switching the camera removes it.

```java
private static PostChain chain;
private static int w, h;

static void renderChain(float partialTick) {              // same place as ScreenFx.renderScreen()
    Minecraft mc = Minecraft.getInstance();
    RenderTarget main = mc.getMainRenderTarget();
    if (chain == null) {
        try {
            // 1.20.1: new ResourceLocation("examplemod", "shaders/post/dark_world.json")
            chain = new PostChain(mc.getTextureManager(), mc.getResourceManager(), main,
                    ResourceLocation.fromNamespaceAndPath("examplemod", "shaders/post/dark_world.json"));
        } catch (IOException | JsonSyntaxException e) {
            LOGGER.error("dark_world failed to load", e);
            active = false;                               // log once, then stay off
            return;
        }
        w = h = 0;
    }
    if (w != main.width || h != main.height) {
        w = main.width;
        h = main.height;
        chain.resize(w, h);
    }
    RenderSystem.disableBlend();
    RenderSystem.disableDepthTest();
    chain.process(partialTick);                           // 1.20.1 and 1.21.1 count time differently, see below
    main.bindWrite(true);
}
```

- On resource reload call `chain.close()` and set it to null. A chain is not reloaded for you. Use a client
  reload listener.
- Changing values: 1.21.1 has `chain.setUniform("PixelSize", 6f)` for **single floats**, in every pass that
  has that name. For vectors, and for everything in 1.20.1, add a mixin accessor for the private list
  `PostChain.passes` and call `pass.getEffect().safeGetUniform("Ramp0").set(r, g, b)`.
- `process()` only advances `Time`. If no program uses `Time`, the argument does not matter.
- The example chain above reads no depth and has two passes, so it costs two full-screen passes.

## When the chain is better than a core shader

- The look is fixed and has several steps that feed each other.
- Pack makers should be able to change it.
- You already ship Satin or another library that manages chains.

Otherwise use the core shader way. It is less code once `ScreenFx` exists.
