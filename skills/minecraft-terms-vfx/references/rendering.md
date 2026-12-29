# Rendering and blending words

Enough to choose correctly for effects. Render types, lighting and shaders in depth
belong to `minecraft-terms-models-rendering`.

## Flipbook (sprite sheet animation)
**TR:** kare kare sprite animasyonu · `general`
- **Meaning:** A short sequence of drawn frames played over the particle's life.
- **What it changes:** Shape changes are drawn, not computed. This is what vanilla does: 85 of 194 official Bedrock effects use one, usually 8 frames, almost always stretched to the lifetime.
- **Prompt line:** `6-frame flipbook, 16x16, stretched to a 9-tick lifetime. Every frame has a different silhouette, not only a different size.`
- **In Minecraft:** Java uses separate files listed in `particles/<name>.json` (`"textures": [...]`), a `SpriteSet`, and `setSpriteFromAge` in the constructor and in `tick()`. Block, item and entity textures use a vertical strip.
- **Overuse:** 16+ frames for a 5-tick spark. Frames nobody can see are wasted.

## Billboard
**TR:** kameraya dönük düzlem · `general`
- **Meaning:** A flat quad that always turns toward the camera.
- **What it changes:** Right for sparks, puffs and bursts. Naming it lets you ask for the exceptions below.
- **Prompt line:** `Sparks and smoke are billboards. The ring and the crack are not.`
- **In Minecraft:** The default for `TextureSheetParticle`.
- **Overuse:** A ground ring or a sword slash as a plain billboard turns with the player and looks like a sticker.

## Facing mode (velocity-aligned, vertical, flat)
**TR:** yönelim modu · `general`
- **Meaning:** The rule for how the quad is turned: to the camera, around the vertical axis only, along its own motion, or flat on a surface.
- **What it changes:** Speed lines point where they fly, pillars stay upright, shockwaves lie on the ground. AI leaves everything camera-facing.
- **Prompt line:** `Facing: sparks aligned to velocity, light pillar turns around Y only, shockwave flat on the ground and visible from both sides.`
- **In Minecraft:** 1.21.1 has `SingleQuadParticle.FacingCameraMode` with `LOOKAT_XYZ` and `LOOKAT_Y` (override `getFacingCameraMode()`), and `renderRotatedQuad` for any rotation. 1.20.1 has neither, so override `render` and build the quad yourself. Flat-quad code: `minecraft-vfx-style-kits`.
- **Overuse:** A velocity-aligned particle that has stopped has no direction. Keep its last one.

## Cutout, translucent, additive
**TR:** kesme, yarı saydam, toplamalı karışım · `general`
- **Meaning:** Three ways to draw transparent pixels: fully on or off, mixed with the background, or added to it as light.
- **What it changes:** Cutout gives hard pixel edges that match vanilla. Of the 194 official Bedrock effects, 167 use the cutout material, 26 the blended one and none the additive one. AI reaches for additive, which gives the washed-out neon glow.
- **Prompt line:** `Cutout for everything. Translucent only for the smoke. No additive blending.`
- **In Minecraft:** `PARTICLE_SHEET_OPAQUE` is hard-edged, `PARTICLE_SHEET_TRANSLUCENT` is blended. There is no additive particle sheet in vanilla. A custom `ParticleRenderType` or a library such as Lodestone adds one.
- **Overuse:** Additive cannot darken, so it disappears on snow and sky. If you do want it for one core of light, put a darker cutout sprite behind it.

## Emissive (full-bright) and world-lit
**TR:** kendinden parlak ve dünya ışığıyla aydınlanan · `general`
- **Meaning:** Emissive pixels ignore darkness. World-lit ones get darker at night and in caves.
- **What it changes:** Only real light sources glow, so smoke and debris belong to the scene. 140 of 194 official Bedrock effects are world-lit. AI makes all of it full-bright.
- **Prompt line:** `Full-bright: core and sparks only. Smoke, dust, blood and debris are world-lit.`
- **In Minecraft:** Return `LightTexture.FULL_BRIGHT` (15728880) from `getLightColor`, or leave the method alone for world light. It does not light nearby blocks.
- **Overuse:** Full-bright smoke in a cave is the most common giveaway.

## Alpha erosion (dissolve)
**TR:** aşınarak kaybolma · `general`
- **Meaning:** The shape is eaten away from thin parts to thick parts instead of turning see-through.
- **What it changes:** Smoke tears and slashes break up. Replaces the flat alpha fade.
- **Prompt line:** `Last 4 frames: erosion. Holes open at the thin ends first, 2-4 clusters remain, then nothing. Pixels stay fully opaque.`
- **In Minecraft:** Draw it into the frames. No shader is needed at 16x16. On a mob or a long quad: `minecraft-shader-vfx`.
- **Overuse:** Random single-pixel holes look like static. Remove clusters.

## Scrolling texture (UV scroll)
**TR:** kayan doku · `general`
- **Meaning:** The picture slides along a still surface.
- **What it changes:** Beams, chains and shields show flow with one quad instead of hundreds of particles.
- **Prompt line:** `Beam texture 16x16, tiles along the length, scrolls 1 whole pixel per tick toward the target.`
- **In Minecraft:** Move the V coordinate in whole texel steps. Vanilla examples: the beacon and guardian beams, and `RenderType.energySwirl(texture, u, v)` for the charged creeper.
- **Overuse:** Two layers scrolling in different directions at sub-pixel speed is the "energy shader" look.

## Overdraw (fill rate)
**TR:** üst üste çizim yükü · `general`
- **Meaning:** The same screen pixel painted many times by stacked transparent quads.
- **What it changes:** Explains lag that a particle count does not. Also explains why ten big smoke quads look like fog.
- **Prompt line:** `Limit overdraw: no more than 3 large translucent quads overlapping, trim empty borders from the sprites.`
- **In Minecraft:** Worst in first person with an aura around the camera. Skip or shrink the player's own aura in first person.
- **Overuse:** Not worth worrying about for 8x8 cutout sparks.

## Z-fighting (polygon offset)
**TR:** yüzeylerin titreşmesi · `general`
- Two surfaces at the same depth flicker. Full entry: `../minecraft-terms-models-rendering/references/blockbench-and-uv.md`. For a ground decal say: `sits 0.02 blocks above the surface; overlapping decals at slightly different heights; check from 30 blocks away.` Above about 0.1 it visibly floats.

## Sorting
**TR:** çizim sırası · `general`
- **Meaning:** The order in which transparent things are drawn.
- **What it changes:** Fixes smoke that cuts a hole into water, glass or other smoke.
- **Prompt line:** `Avoid sorting problems: use cutout sprites, and draw custom world quads in one known stage.`
- **In Minecraft:** Particles are drawn grouped by render type. For your own quads, use `RenderLevelStageEvent` with `AFTER_PARTICLES` or `AFTER_TRANSLUCENT_BLOCKS` (Forge 1.20.1 and NeoForge 1.21.1), or `WorldRenderEvents.AFTER_TRANSLUCENT` (Fabric).
- **Overuse:** Do not write a sorter. Changing to cutout solves most cases.

## Culling bounds
**TR:** görüş dışı eleme sınırları · `general`
- **Meaning:** The box the game uses to decide whether something is on screen.
- **What it changes:** Stops large rings and beams from vanishing when their center leaves the view.
- **Prompt line:** `The 8-block ring must stay visible when its center is behind the camera. Set its render bounds.`
- **In Minecraft:** NeoForge 1.21.1: override `getRenderBoundingBox(float)` on the particle. Forge 1.20.1: override `shouldCull()` to return false. This check is added by those two loaders, so particles on Fabric 1.21.1 need nothing. For beams drawn by an entity, enlarge `getBoundingBoxForCulling()` on the entity (verify in your version).
- **Overuse:** Infinite bounds on every particle defeat the point.

## Particle limiter
**TR:** partikül ayarı sınırı · `minecraft`
- **Meaning:** The flag that decides whether a particle ignores the player's Particles setting (All, Decreased, Minimal) and the usual distance limit.
- **What it changes:** Your mod respects players on weak computers. AI passes `true` or `force` so the effect "always works".
- **Prompt line:** `overrideLimiter false for all decoration. The danger zone is not a particle at all.`
- **In Minecraft:** `new SimpleParticleType(false)`. `ServerLevel#sendParticles` reaches players within 32 blocks, or 512 when forced. Client side, `addAlwaysVisibleParticle` spawns one that is visible from any distance.
- **Overuse:** If players must see it to survive, use an entity or a client-drawn quad from synced data.
