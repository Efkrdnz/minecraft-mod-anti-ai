---
name: minecraft-ability-vfx
description: "Rules for Minecraft mod visual effects: spells, magic, attacks, projectiles, auras, explosions, impacts. Use before reaching for particles, a custom renderer or a shader."
---

# Hand-made ability and spell effects

## Why AI effects all look the same

Two failure modes, both instantly recognizable:

1. **Particle geometry.** A loop over `0..360` spawning `DustParticleOptions`,
   `END_ROD`, `ENCHANT`, `WITCH` or `SOUL_FIRE_FLAME` in a perfect ring, helix,
   sphere or spiral. Hundreds per tick. Every spell is the same ring in a
   different color.
2. **The smooth shader.** A custom GLSL core shader with fresnel, scrolling noise,
   bloom, HDR glow, smooth gradients and perfect symmetry. It looks like a Unity asset
   pasted into a pixel game, and it vanishes when a shader pack is on.

Vanilla does neither. Look at what Mojang shipped:
- **Sweep attack**: one 8-frame sprite-sheet particle.
- **Explosion**: a 16-frame sprite animation particle, plus smoke.
- **Evoker fangs**: an entity with a hand-drawn animated texture.
- **Sonic boom (Warden)**: 16 frames of a ring sprite, a few particles along a line.
- **Totem of Undying**: a full-screen item animation plus colored totem particles.
- **Potion swirls, crit, enchanted hit, note, heart, angry villager**: small sprites,
  few of them, randomized a little.
- **Beacon beam**: a textured quad with a scrolling texture, not a shader.

## Rules

### Must
- **Draw the effect.** Every signature ability gets its own particle sprite or
  sprite sheet (4-8 frames, 8x8 or 16x16 px, small palette, hard pixel edges).
  Make it with `minecraft-pixel-art`.
- **Animate by frames.** `TextureSheetParticle` + `SpriteSet` +
  `setSpriteFromAge(sprites)`, or `.png.mcmeta` animation for block/entity textures.
  Frame timing beats smooth interpolation.
- **Use few particles.** A good hit effect is 1 big sprite + 3-8 small ones.
  A cast is a burst of 6-15. Budget: under ~30 particles per event, under ~5 per
  tick for sustained auras.
- **Randomize like nature, not like math.** Random offsets, random lifetimes
  (e.g. 6-10 ticks), random small velocity, gravity or drag. Shapes come from
  the sprite drawing, not from spawn coordinates.
- **Layer the event**: anticipation (1-3 ticks: a small gather or a glint),
  impact (big sprite, sound, maybe a tiny screen shake or hit flash),
  aftermath (a few lingering motes or smoke that fall/fade by frames).
- **Give it a sound.** A layered or pitched vanilla sound, or a custom `.ogg`.
  An effect without sound reads as fake.
- **Projectiles are entities with a sprite**, billboarded like snowballs/fireballs
  (`ThrownItemRenderer`-style or a custom quad), with a small trail of sprite
  particles. Not a stream of 50 dust particles per tick.
- **Beams are textured quads** with a scrolling or frame-animated texture, like the
  beacon beam and guardian beam.
- **Full-screen effects are drawn** (`minecraft-overlay-art`) and textures by default, like the pumpkin blur, powder snow
  frost and portal overlays: one PNG blitted over the screen, maybe 2-4 frames. A screen
  shader only when the picture itself must change (`minecraft-shader-vfx`).
- **Emissive is a light level, not a glow shader.** Return full brightness from the
  particle (`getLightColor` → `0xF000F0`, i.e. `LightTexture.FULL_BRIGHT`) or use an
  `eyes`/emissive render type for entity layers, like spider and enderman eyes.

### Must not
- No `for (angle 0..360)` / `for (i 0..100)` ring/helix/sphere spawns as the main
  visual. A small ring is fine only if the sprite itself is a ring (one particle).
- No dust-particle "laser" lines spawned every 0.1 block.
- No smooth shader. No bloom, fresnel, noise fields, chromatic aberration, HDR, PBR,
  smooth gradients, or volumetric "energy". A shader is fine when a drawn sheet cannot do
  the job, or the user wants one: pixelated, few colours, uneven, stepped, with a fallback
  sheet. `references/shader-policy.md` says when, `minecraft-shader-vfx` has the code.
- No smooth color lerps through HSV rainbows. Pick a 3-5 color ramp and step through
  it by frames.
- No reusing the same vanilla particle (END_ROD, ENCHANT, WITCH, DRAGON_BREATH,
  SOUL_FIRE_FLAME) for every ability in the mod.
- No camera shake on every hit, no screen tint on every cast.

## Pick the effect language from the mod's style

Before drawing anything, find the mod's chosen art style (`minecraft-art-styles`:
vanilla, rustic, arcane, tech, nature, eldritch, infernal, frost, celestial,
steampunk, system, cozy) and take shapes, frame counts, motion, light and sounds
from its entry in `references/vfx-by-style.md`. If no style is chosen, ask or use
`vanilla`. Then build the effect from the matching recipe in
`references/effect-archetypes.md` (slash, ground slam, projectile, chain
lightning, beam, blink, shield, heal, aura, debuff mark, summon circle, explosion,
charge-up, dash, AoE zone decal, hit flash, dissolve, pickup sparkle), with timing
from `references/motion-and-timing.md`. Start sprites from the drawn examples in
`examples/particles/` (recolor the ramp to the style, then redraw what does not fit).

## Procedure for a new ability effect

1. Describe the effect as frames in one sentence each: "frame 1: 3 sparks gather,
   frame 2-3: a jagged burst, frame 4-6: burst breaks into 4 shards, shards fall".
2. Pick a 3-5 color ramp that fits the element (fire: dark red, orange, yellow,
   near-white; frost: navy, blue, light cyan, white; void: near-black purple,
   purple, magenta, pale pink). Hue-shift: darks go cooler, lights go warmer.
3. Draw the sprite sheet with `minecraft-pixel-art` (`pixelgrid.py`), one PNG per
   frame (`<name>_0.png` ... `<name>_5.png`).
4. Register the particle type and provider, write `particles/<name>.json`
   (`references/particle-recipes.md`).
5. Spawn it server-side with `ServerLevel.sendParticles(type, x, y, z, count, dx, dy, dz, speed)`
   with a small count and spread, or client-side from a packet for exact control.
6. Add the sound and, if it is a big ability, one secondary particle type.
7. Check it in game in daylight and at night, with and without shader packs if the
   user uses them. Then run `minecraft-ai-tells-audit`.

## When you cannot draw well enough

Say so. Ship a clearly named placeholder sprite (`fireball_burst_0.png` with a
simple shape) and tell the user which frames need hand drawing in Aseprite or
LibreSprite. A crude, honest sprite animation still looks more like Minecraft than
a smooth, polished glow.

## Files
- `references/particle-recipes.md`: registration per loader and version, plus
  recipes for common ability types (fireball, slash, dash, heal, shield, lightning,
  void, aura).
- `references/shader-policy.md`: sprite, quad or shader, what a shader costs, and what it
  must look like.
- `examples/before-after.md`: AI versions vs hand-made versions.
- `references/vfx-by-style.md`: effect language for each of the 12 art styles:
  shapes, sizes, frames, motion, ramps, light, signature effects as frame
  sequences, vanilla sound recipes, and the AI version of that style to avoid.
- `references/effect-archetypes.md`: 19 effect recipes (anticipation → impact →
  aftermath, sprites, spawn counts, render approach, sound), plus how to render a
  flat ground decal, beams/bolts as quads, and screen overlays, with version notes.
- `references/motion-and-timing.md`: ticks vs frames, easing by frame holds,
  squash/stretch, cheap hit-stop, screen shake limits, camera rules.
- `examples/particles/*.grid`: hand-drawn particle sheets to start from
  (`slash_arc` and `shockwave_ring` 16x16; `spark`, `smoke_puff`, `rune_glyph`,
  `leaf`, `snowflake`, `soul_wisp` 8x8; 4-5 frames each). Render with
  `python ../minecraft-pixel-art/scripts/pixelgrid.py <grid> -o <assets>/textures/particle/<name>`
  (writes `<name>_0.png ...`) and list the frames in `particles/<name>.json`.

## See also

- `minecraft-ability-kits`: a finished beam, dash, charged blow or domain, with damage, sound and sync. Take it before you build one from parts.
- `minecraft-impact-frame`: the impact frame of the heaviest hit, ready to install.
- `minecraft-slash-vfx`: the layered weapon slash, crits and claws, with damage on the tick the edge arrives.
- `minecraft-client-vfx`: code for quads, ribbons, decals, the effect manager and packets.
- `minecraft-shader-vfx`: pixelated, uneven core shaders for abilities, screens, mobs and items, with fallback sheets.
- `minecraft-vfx-style-kits`: complete effects per style, element and anime ability, with drawn particle sheets.
- `minecraft-game-feel`: wind-up, hit-stop, knockback, camera and animation timing for the same ability.
- `minecraft-sound-design`: the sound that goes with each effect.
- `minecraft-art-styles`: which particle shapes and colors belong to the mod's chosen style.
- `minecraft-terms-vfx`: exact words with ticks and counts for an effect prompt.
