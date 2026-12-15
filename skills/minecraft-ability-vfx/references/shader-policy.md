# Shader policy

Default: **no custom shaders.** Sprites, animated textures, textured quads and render
types that vanilla already has cover nearly every mod effect.

## Why
- Style: smooth gradients, bloom, fresnel and noise look like another game.
- Compatibility: custom core shaders and post chains often break, flicker or are
  ignored with Iris, Oculus, Sodium/Embeddium and shader packs. Many players run
  these.
- Maintenance: shader and render pipeline APIs change almost every minor version
  (core shaders 1.17+, `RenderType` reshuffles, the 1.21.2+ and 1.21.5+ render
  rewrites). Sprites keep working.

## Use instead
| Wanted look | Do this |
|---|---|
| Glowing thing | `LightTexture.FULL_BRIGHT` on particles; `RenderType.eyes(tex)` / emissive layer for entities; bright pixels in the texture itself |
| Energy beam | textured quad with a scrolling or frame-animated texture (beacon/guardian style) |
| Pulsing aura | 2-4 frame animated texture or particle; `.png.mcmeta` animation |
| Distorted vision | full-screen overlay PNG with a few frames |
| Transparency | `entityTranslucent` / `PARTICLE_SHEET_TRANSLUCENT` with a texture that uses only a few alpha levels |
| Outline/highlight on an entity | vanilla glowing effect, or an outline texture layer |

## When a shader is acceptable
Only if the user asks for one, or the effect is truly impossible with textures
(screen-space refraction, a black hole lens, true heat haze). Then:
- Quantize to the texel grid: sample and output on a pixel grid that matches
  16px-per-block scale (`floor(uv * texSize) / texSize`).
- Posterize to a small palette (3-6 steps), no smooth gradients.
- No bloom, HDR or fresnel rim light.
- Keep a sprite fallback when shader packs are detected (check for Iris/Oculus
  with the loader's mod list) and say which path runs.
- Tell the user what version range it is tested on.
