# Shader policy

Order of choice: **drawn sprite, drawn texture on a quad, small pixelated shader.** Take the first one that can do the job. A shader is
fine when it earns its place and ends up looking like the other two.

## Which one?

| Wanted look | Do this |
|---|---|
| Glowing thing | `LightTexture.FULL_BRIGHT` on particles; `RenderType.eyes(tex)` or an emissive layer on entities; bright pixels in the texture |
| Beam, trail, crack, ring | drawn texture on quads: `minecraft-client-vfx` |
| Pulsing aura | 2-4 frame texture or particle |
| Vision effect that does not move the picture behind it | full-screen overlay PNG with a few frames |
| Transparency | cutout first; `entityTranslucent` with a few alpha levels if it must be see-through |
| Mob that breaks up on death | the ender dragon's way first: `dragonExplosionAlpha` with a drawn mask, then `entityDecal`. No own shader |
| A different shape for every cast, any length, reacts to a hit | shader on a quad: `minecraft-shader-vfx` |
| Dissolve, frost or burning in a mob's own texels, on any mob | shader: `minecraft-shader-vfx` |
| Depth behind a surface, bent space, screen palette change | shader: `minecraft-shader-vfx` |
| The user asked for a shader | shader: `minecraft-shader-vfx`. Say once what it costs |

## What makes a shader fit this set

- UV snapped to 16 texels per block **before** anything is computed. Not the finished colour, not the screen position.
- 4 or 5 flat colours from a drawn ramp, hard edge with `discard`, no half-transparent rim.
- Changes on whole ticks, held 2 or more. No sine pulse, nothing that slides between texels.
- Uneven on purpose: one heavy side, unequal pieces, gaps, a seed per cast.
- No bloom, fresnel, HDR, lens flare, chromatic aberration, smooth gradient or layered scrolling noise.

## What it costs

- **Shader packs.** With an Iris or Oculus pack on, a mod's own core shader draws nothing in the world, with no log line. Every
  shader effect needs a second path: same quad, same ticks, a drawn or baked sheet on a vanilla render type.
- **Detecting it.** Ask `IrisApi.getInstance().isShaderPackInUse()` every frame. The mod list is not enough: Iris can be installed with
  no pack on, and players switch packs while playing. `ShaderPacks` in `minecraft-client-vfx` does this without a dependency.
- **Upkeep.** Shader registration and render types were rewritten in 1.21.2 and 1.21.5. A sprite survives a port, a shader needs work.
- **Testing.** Say which versions it was tried on, and whether a pack was on.

The shader pack lines come from the source of Iris and Oculus and were not tried with a pack. The shaders and the sheets themselves ran in
the game on NeoForge 1.21.1 and Forge 1.20.1 on 2026-12-29, without a pack; Fabric was not run.
