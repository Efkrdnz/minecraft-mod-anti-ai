# Effect archetypes

Structured recipes for the effects mods need most. Each one: what it should read
as, the three beats (anticipation → impact → aftermath) in ticks, sprites to draw,
spawn counts and spreads, render approach, sound, and the AI version to avoid.
Colors and shapes come from the mod's style (`vfx-by-style.md`). Timing rules are
in `motion-and-timing.md`; particle registration in `particle-recipes.md`.

Mojang mappings. Signatures marked **verify** move between versions: open the
vanilla class named next to it in your workspace and copy its pattern.

## Render approaches (pick the cheapest that works)

| Approach | Use for | Vanilla reference to copy |
|---|---|---|
| **Billboard particle** (`TextureSheetParticle`) | sparks, puffs, slashes, hits, motes, short-lived anything | `AttackSweepParticle`, `HugeExplosionParticle`, `SonicBoomParticle` |
| **Flat particle** (particle that draws a fixed-orientation quad) | short ground rings, cracks, splashes (≤ ~3 s, cosmetic) | `ShriekParticle` (draws horizontal quads), `VibrationSignalParticle` |
| **Decal entity** (own entity + renderer drawing a flat quad) | AoE zones, summon circles, anything gameplay-relevant, long-lived, server-timed | `EvokerFangsRenderer` (animated texture on an entity) |
| **Display entity** (`ItemDisplay`/`BlockDisplay`, 1.19.4+) | server-only decals and props, no client code at all | - |
| **Client world render** (`RenderLevelStageEvent` / `WorldRenderEvents`) | beams, bolts between points, decals from synced data | `GuardianRenderer`, `BeaconRenderer#renderBeaconBeam`, `LightningBoltRenderer` |
| **Entity billboard** (projectile renderer drawing one camera-facing quad) | projectiles, orbs, thrown things | `DragonFireballRenderer`, `ThrownItemRenderer` |
| **Render layer on an entity** | auras on the body, ice shell, hit flash, emissive eyes | `EnergySwirlLayer` (charged creeper), `EyesLayer`, `SpiderEyesLayer` |
| **Screen overlay PNG** | frozen/burning/cursed states, a big hit vignette | `Gui#renderTextureOverlay` (pumpkin, powder snow) |
| **Item-model swap** | charge stages, gauges, a glowing weapon state | bow `pulling`/`pull` predicates, crossbow `charged` |

Particles are dropped on "Minimal" particle setting and are client-only cosmetics.
If players must see it to play (an AoE warning), use a decal entity, a display
entity or client render from synced data.

---

## 1. Melee slash arc

- **Reads as**: one clean swing, the weapon's path, gone in a blink.
- **Beats**: anticipation 0-2 t (item-model wind-up pose if the weapon is special,
  else none) → impact 1 t (slash sprite peak frame, hit sound) → aftermath 2-3 t
  (slash thins and breaks, 1-3 sparks or debris on what was hit).
- **Sprites**: `slash_arc` 16x16, 5 frames (`examples/particles/slash_arc.grid`).
  Optional 2-3 drawn variants (horizontal, rising, falling) instead of rotating one.
- **Spawn**: 1 slash at `eye + look * 1.2`, `y - 0.3`; on hit 2-4 sparks
  (`count 3, spread 0.2, speed 0.15`) at the target's hit point. Holds 1-1-1-1-2.
- **Render**: billboard particle (vanilla sweep is billboarded too). For a combo,
  alternate variants per hit index. A fixed `roll` set once at spawn (±20°) is
  acceptable; never spin it.
- **Sound**: `PLAYER_ATTACK_SWEEP` (p 1.1-1.3) or the style's metal/wood hit.
- **AI version**: a fan of 20 `SWEEP_ATTACK` particles, or a 180° arc of dust.

## 2. Ground slam with crack ring

- **Reads as**: weight hitting the floor; the floor reacts.
- **Beats**: anticipation 3-6 t (player leaps or holds a raised pose; optional
  2 dust motes at feet) → impact 1-2 t (ring decal frame 0, block particles,
  heavy sound, optional hit-stop + ≤ 4 t shake for the slammer only) → aftermath
  10-40 t (ring expands and breaks, crack decal stays and fades by frames, dust settles).
- **Sprites**: `shockwave_ring` 16x16, 5 frames (`examples/particles/`); optional
  `ground_crack` 32x32, 3 frames (fresh, dusty, faint).
- **Spawn**: 1 ring (flat, scale 2-4 blocks), 1 crack decal, 10-14
  `new BlockParticleOption(ParticleTypes.BLOCK, groundState)` (`count 12, spread
  1.2/0.1/1.2`; block particles ignore the speed, see `../minecraft-impact-frame/references/how-it-works.md`), 2-3 dust/smoke puffs at t4.
- **Render**: flat particle for the ring (cosmetic), decal entity or flat particle
  with long lifetime for the crack. See "Flat ground decal" below.
- **Sound**: `GENERIC_EXPLODE` (Holder in 1.21, v 0.5, p 0.6) + `ANVIL_LAND`
  (v 0.25, p 0.5); stone floors add `STONE_BREAK`.
- **AI version**: concentric rings of dust built with `cos/sin`, 5 rings, 400 particles.

## 3. Projectile with trail

- **Reads as**: a thing flying, leaving a little residue, not a laser of dust.
- **Beats**: anticipation 1-3 t (glint at the hand) → flight (2-4 frame loop on the
  projectile, 1 trail particle per 1-2 ticks) → impact (see #12 Explosion, scaled down).
- **Sprites**: projectile 16x16 (or 8x8), 2-4 frames looping; trail 8x8, 3-4
  frames shrinking (`ember.grid`, `spark.grid`, `soul_wisp.grid`); impact burst.
- **Spawn**: trail from the entity's client tick: `if (level().isClientSide &&
  tickCount % 2 == 0) level().addParticle(TRAIL, xo, yo, zo, 0, 0, 0)` (spawn at the
  previous position so it sits behind). Random lifetime 4-7.
- **Render**: entity billboard. Simplest: `ThrowableItemProjectile` + `ThrownItemRenderer`
  with an item texture animated by `.mcmeta`. Custom quad: copy
  `DragonFireballRenderer#render` (camera-facing quad, `RenderType.entityCutoutNoCull`).
- **Sound**: launch `BLAZE_SHOOT`/`SNOWBALL_THROW`/`EVOKER_CAST_SPELL`; no flight
  loop unless it is a hero projectile (then a custom quiet loop).
- **AI version**: no entity sprite at all, a stream of 30 dust particles per tick.

## 4. Chain lightning (quad bolts between targets)

- **Reads as**: a jagged bolt jumping target to target, one hop per tick or two.
- **Beats**: anticipation 2 t (spark at caster's hand) → hops (bolt to target N
  appears at tick 2N, each bolt lives 6 t, re-jags every 2 t) → aftermath
  (3-4 sparks on each target, 1 smoke puff).
- **Sprites**: `bolt` texture 16x4 (or 16x8) with 2-3 variants in one strip;
  `spark` 8x8 (`examples/particles/spark.grid`).
- **Spawn**: server picks targets, sends one packet: caster id + list of target
  ids + seed. Client renders bolts and spawns 3 sparks per target.
- **Render**: client world render. Each bolt = 3-5 nodes between A and B, offset
  sideways at random (±0.3 block), re-rolled every 2 ticks from `seed + age / 2`.
  Each segment is a ribbon quad that faces the camera:
  ```java
  Vec3 dir = b.subtract(a), mid = a.add(b).scale(0.5);
  Vec3 side = dir.cross(camPos.subtract(mid)).normalize().scale(0.08); // half width
  // quad corners: a - side, a + side, b + side, b - side (relative to camera)
  // v = variant / variants; uv step per segment; light = FULL_BRIGHT
  // RenderType.entityTranslucentEmissive(tex) or RenderType.eyes(tex)
  ```
  Same math as a beam (#5). `LightningBoltRenderer` shows jagged nodes (but untextured).
- **Sound**: `TRIDENT_THUNDER` (v 0.25, p 1.6) on the first hop only, then a
  quieter crackle per hop (`FIRECHARGE_USE` v 0.2 p 2.0 or a custom `.ogg`).
- **AI version**: `ELECTRIC_SPARK`/dust every 0.1 block along a straight line.

## 5. Beam

- **Reads as**: a solid, textured ray with energy moving along it.
- **Beats**: anticipation 3-5 t (charge glint) → open 2 t (thin frame, then full
  width) → sustain (texture scrolls 1 texel/tick, or 2-3 frames swapping every
  2 t) → close 2 t (thin, gone) + 2 sparks at the end point.
- **Sprites**: `beam` 16x16 (tiles along length) with 2-4 frames; `beam_impact`
  8x8 or 16x16, 4 frames looping at the hit point.
- **Render**: two crossed ribbon quads, or one camera-facing ribbon, from hand to
  hit point. Copy `GuardianRenderer` (crossed quads with scrolling v) or call
  `BeaconRenderer.renderBeaconBeam` after rotating the PoseStack to the beam
  direction (its parameters changed between 1.20 and 1.21; **verify**). Length in
  blocks = v repeat count, so texels stay square.
- **Spawn**: hit point: 1 impact sprite every 3 t, 1 spark every 2 t. That's all.
- **Sound**: start `BEACON_ACTIVATE` (p 1.6) or `GUARDIAN_ATTACK`; sustain a
  custom loop via a `TickableSoundInstance` that stops when the beam stops.
- **AI version**: `END_ROD` every 0.1 block; a GLSL cylinder with fresnel and bloom.

## 6. Teleport blink

- **Reads as**: here, then there. Two small events, nothing in between.
- **Beats**: out 3 t (vertical slit sprite closes: body → narrow → line → gone) →
  0-2 t gap → in 3 t (line → narrow → open) + 3 motes at each end.
- **Sprites**: `blink` 16x16, 4 frames (a tall narrow shape, drawn inside the
  square); motes 8x8.
- **Spawn**: 1 blink + 3-4 motes (`spread 0.3, 0.6, 0.3`) at origin; same at
  destination. No line or trail between.
- **Render**: billboard particle, full-bright on the first two frames only.
- **Sound**: `ENDERMAN_TELEPORT` (p 1.2 at origin, 0.9 at destination) or the
  style's own (`ILLUSIONER_MIRROR_MOVE`, `BEACON_POWER_SELECT`).
- **AI version**: a `PORTAL` particle tunnel along the path, plus a white flash overlay.

## 7. Shield block

- **Reads as**: the hit stopped at a surface on the side it came from.
- **Beats**: impact 1 t (pulse sprite frame 0 on the attacker side) → 3 t (pulse
  spreads, cracks) → aftermath 6-10 t (2-3 shards fall, then gone).
- **Sprites**: `shield_pulse` 16x16, 4 frames (hex, rune, wooden or ice, per style);
  `shard` 8x8, 2-3 frames.
- **Spawn**: 1 pulse at `targetCenter + toAttacker.normalize() * 0.7`; 2-3 shards
  (`count 3, spread 0.2, speed 0.1`, gravity 0.6).
- **Render**: billboard particle is fine; a flat particle facing the attacker
  looks better if you already have the flat-quad code.
- **Sound**: `SHIELD_BLOCK` + `AMETHYST_BLOCK_HIT` (p 1.4) for magic shields,
  `ANVIL_LAND` (v 0.2, p 1.8) for metal.
- **AI version**: a full sphere of dust around the player, always on.

## 8. Heal

- **Reads as**: a few small signs of life rising off the body; a soft sound.
- **Beats**: impact 0 t (sound, 1 bigger sprite at chest) → aftermath 10-20 t
  (5-7 small sprites rise and fade by frames).
- **Sprites**: `heal_plus` 8x8, 3-4 frames (cross, petal, drop or leaf per style).
- **Spawn**: `count 6, spread 0.4, 0.6, 0.4, speed 0.02` at body center; particle
  gravity -0.01 (rises), friction 0.92, lifetime 12-18.
- **Render**: billboard particle, not full-bright (or only the core pixel frame).
- **Sound**: `AMETHYST_BLOCK_CHIME` (p 1.5) / `NOTE_BLOCK_CHIME` (cozy) /
  `BONE_MEAL_USE` (nature).
- **AI version**: green `HAPPY_VILLAGER` ring at the feet plus a helix of hearts.

## 9. Buff aura

- **Reads as**: "this entity is empowered" at a glance, without hiding it.
- **Beats**: apply 4-6 t (1 burst at feet, sound) → sustain (1 mote every
  4-8 ticks near feet or shoulders, random spot) → end (1 small puff, quieter sound).
- **Sprites**: `aura_mote` 8x8, 3 frames; optional `aura_layer` entity texture with
  2-3 frames.
- **Spawn**: ≤ 1 particle per 4 ticks per entity (≤ 5/tick total budget across all
  auras in view). Random position in the bounding box's lower half.
- **Render**: particles, or a render layer drawing an outline/shimmer texture over
  the model (copy `EnergySwirlLayer`; scroll stepped, not smooth). Players can be
  given a layer via the loader's add-layers event (Forge/NeoForge
  `EntityRenderersEvent.AddLayers`; Fabric `LivingEntityFeatureRendererRegistrationCallback`,
  checked for 1.21.1).
- **Sound**: apply only (`BEACON_POWER_SELECT` p 1.2, style equivalent). No loop.
- **AI version**: a permanent ring of 24 particles rotating around the player.

## 10. Debuff mark above head

- **Reads as**: an icon that says what is wrong, readable from 20 blocks.
- **Beats**: apply 3 t (icon pops in over 2-3 frames) → sustain (2-frame idle loop,
  holds 6-10 t each) → end 2 t (icon breaks).
- **Sprites**: `mark_<effect>` 8x8 or 16x16, apply frames + 2 idle frames + break frames.
- **Data**: other entities' effects are not synced to clients by default. Sync a
  flag yourself (custom payload, `SynchedEntityData` on your own entities, or the
  loader's data attachments with sync), or send "mark on/off" packets.
- **Render**: client draw at `entity.getBbHeight() + 0.5`, camera-facing, like the
  name tag. Forge/NeoForge `RenderLivingEvent.Post` (pose stack is already at the
  entity; rotate by `Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation()`
  like `EntityRenderer#renderNameTag` does); Fabric: a feature renderer, or a mixin
  into `EntityRenderer#render`. **verify** per version. Full-bright.
- **Sound**: on apply only, the style's "bad" sound (`SCULK_CLICKING`, `WITCH_THROW`).
- **AI version**: colored dust ring spinning at head height; chat message "You are cursed!".

## 11. Summon circle

- **Reads as**: a drawing on the ground that opens, something comes out, it closes.
- **Beats**: anticipation 8-12 t (decal draws in: 4 frames, 2-3 t each, low sound)
  → impact (mob appears at the decal's last frame, 4 `POOF`, louder sound) →
  aftermath 10 t (decal 2-frame fade-out by drawing, 3 motes rise).
- **Sprites**: `summon_circle` 32x32, 6-8 frames (arcs appearing, inner glyph,
  flash frame, fading frames). One drawn image, not a ring of particles.
- **Spawn**: 1 decal (scale 2-3 blocks), 3-5 motes during draw-in, 4 `POOF` on spawn.
- **Render**: decal entity (server times the summon, everyone sees it) or a flat
  particle if purely cosmetic. Full-bright on the bright frames.
- **Sound**: `EVOKER_PREPARE_SUMMON` (draw-in), `EVOKER_CAST_SPELL` or the style's
  hero sound at spawn.
- **AI version**: 3 concentric rotating rings of `ENCHANT`/`WITCH` + a vertical
  helix + a white flash.

## 12. Explosion

- **Reads as**: a quick violent pop, smoke after, debris.
- **Beats**: anticipation 0-10 t (fuse: item/block flashing by 2-frame swap, every
  4 t then every 2 t) → impact 1-2 t (burst sprite frame 0 held 2 t, sound, shake
  within 8 blocks) → aftermath 10-30 t (burst breaks up, smoke puffs rise from t3,
  debris falls).
- **Sprites**: `burst` 16x16, 6-8 frames (drawn at `quadSize` 1.5-2.5);
  `smoke_puff` 8x8 (`examples/particles/smoke_puff.grid`); `ember`/`spark`.
- **Spawn**: 1 burst (+1 smaller offset burst for big ones), 6-10 sparks
  (`spread 1.0, speed 0.25`), 3-4 smoke puffs (`spread 0.8`, start at t3 via
  `delay`: spawn them from a scheduled client tick or give the particle a
  hidden first frame), 8 `BlockParticleOption` of the ground.
- **Render**: billboard particles. Vanilla `EXPLOSION` is a good secondary.
- **Sound**: `GENERIC_EXPLODE` (Holder in 1.21; v 0.6-1.0, p 0.8-1.2) + one accent
  of the style (`FIRECHARGE_USE`, `GLASS_BREAK`, `BLAZE_SHOOT`).
- **AI version**: a sphere of 500 `FLAME` + `LARGE_SMOKE`, a bloom flash, screen
  shake for everyone on the server.

## 13. Charge-up

- **Reads as**: power building in steps, so the player can time the release.
- **Beats**: stage 1-3 (each 10-20 t): item-model swap to the stage, 1 glint
  sprite at the hand per 4 t, sound one step higher → full: 1 bigger flash sprite
  (2 frames) + "ready" sound, then glint every 8 t → release: the attack's own recipe.
- **Sprites**: item model per stage (2-4 textures, or a `.mcmeta` loop on the full
  stage); `glint` 8x8, 3 frames.
- **Spawn**: client side from the using player's tick (`isUsingItem`), at the
  hand position (copy how vanilla places the crossbow/spyglass in first person, or
  use `player.getEyePosition() + look * 0.6 + right * 0.3`).
- **Render**: item-model swap. 1.20.1-1.21.3: `ItemProperties.register(item,
  id, (stack, level, entity, seed) -> stage)` + `overrides` in the item model JSON.
  1.21.4+: item model definition in `assets/<modid>/items/<item>.json` with a
  `range_dispatch` on `minecraft:use_duration` (optional `remaining: true` counts down).
- **Sound**: `CROSSBOW_LOADING_START/MIDDLE/END` style steps, or one short sound
  played at p 0.8, 1.0, 1.2, 1.5; never a continuous rising sine.
- **AI version**: a growing sphere of particles at the hand, a full-screen
  vignette pulsing with a sine.

## 14. Dash

- **Reads as**: a burst of motion. The player's own movement is the effect.
- **Beats**: start 0 t (3-5 puffs blasting backward, sound) → travel (nothing, or
  1 puff at the halfway tick) → end (2 puffs, small sound or none).
- **Sprites**: `dash_puff` 8x8 4 frames (or `smoke_puff`, style-recolored);
  optional `speed_line` 8x8 2 frames, 2 of them, at start only.
- **Spawn**: start `count 4, spread 0.3, 0.1, 0.3`, velocity = `-look * 0.15`
  (client-side with explicit velocity: `addParticle(type, x, y, z, vx, vy, vz)`).
- **Render**: billboard particles.
- **Sound**: `BREEZE_WIND_CHARGE_BURST` (1.21+, `Holder.Reference<SoundEvent>`, so `.value()` where a `SoundEvent` is needed), `PHANTOM_FLAP`
  (p 1.4), `ENDER_DRAGON_FLAP` (v 0.3, p 1.8) or the style's (steam hiss).
- **AI version**: a continuous line of `CLOUD` along the whole path, white flash,
  FOV punch, camera shake.

## 15. AoE zone marker on the ground

- **Reads as**: "danger here" or "buff here", with an edge you can see and step out of.
- **Beats**: appear 4 t (decal draws in, 2-3 frames) → sustain (2-frame loop,
  swap every 6-10 t; 1 particle every 5 t inside, random spot) → warning (last
  20 t: toggle a dim/bright frame every 4 t, stepped, not a sine) → end 3 t.
- **Sprites**: `zone_<kind>` 32x32: edge drawn as a broken, hand-drawn rim (not a
  perfect stroke), 2-4 frames + 1 "warning" frame. Interior mostly transparent.
- **Spawn**: 1 decal, ≤ 1 particle per 5 t.
- **Render**: decal entity (server owns radius, duration and who is hit; sync
  radius and start tick via `SynchedEntityData`). Draw the quad at
  `y + 0.01-0.02` to avoid z-fighting; scale to radius; light from the block above
  the center unless it is a magic glow.
  Don't use `AreaEffectCloud`'s default look (it is particle spam); if you use it
  for the logic, set a custom sprite particle and render your decal separately.
- **Sound**: appear sound once; nothing while it sits; end sound once.
- **AI version**: a ring of 72 dust particles redrawn every tick + a filled disc of
  particles inside.

## 16. Status-applied hit flash on an entity

- **Reads as**: the entity was hit *by that element*, for 2-4 ticks.
- **Beats**: 1 t full flash → 1-2 t half → off. Combined with 2-3 element sprites.
- **Options** (cheapest first):
  1. Vanilla red hurt tint (free) + 1 element hit sprite at the hit point + 2 small
     particles. Enough for most.
  2. Own entities: override `LivingEntityRenderer#getWhiteOverlayProgress` (the
     creeper's white flash) for 2 ticks, or pass your own overlay coords
     (`OverlayTexture.pack(u, v)`).
  3. Any entity: a render layer that re-renders the model with an element-colored
     flash texture for 2-3 ticks after the hit (needs the hit time synced).
- **Sound**: the element's hit sound, short (`GLASS_BREAK` p 1.8 v 0.3 frost,
  `FIRECHARGE_USE` p 1.6 fire).
- **AI version**: full-body glowing outline shader pulsing for the whole debuff.

## 17. Death / dissolve

- **Reads as**: the body breaking into the element: ash, ice, petals, pixels.
- **Beats**: 0-10 t (vanilla tip-over, or own: hold death pose) → 10-20 t (texture
  swaps through 3-4 dissolve frames: holes appear in clusters, not noise) → end
  (6-10 element particles from the bounding box, 1 puff).
- **Sprites**: own mobs: `<mob>_dissolve_0..3.png` entity textures (same UVs,
  more transparent clusters each frame); particles 8x8 of the element.
- **Spawn**: `count 8, spread = bbWidth/2, bbHeight/2, bbWidth/2, speed 0.02`.
- **Render**: own entity: pick the texture in `getTextureLocation` from
  `deathTime` (`RenderType.entityCutoutNoCull`). Vanilla mobs: just the particles
  from `LivingDeathEvent` (Forge/NeoForge) or a death callback (Fabric
  `ServerLivingEntityEvents.AFTER_DEATH`, `(LivingEntity entity, DamageSource source)`).
- **Sound**: vanilla death sound + one quiet element accent.
- **Any mob, no own textures**: the ender dragon's two passes with a drawn mask, or `entity_dissolve` from
  `minecraft-shader-vfx` (the mob's own texels leave in clumps, a different order per limb).
- **AI version**: a smooth noise threshold with a glowing, blurred edge, the same on every mob. Texel clumps
  that leave in steps are fine; fine static and an even glow line are the tell.

## 18. Pickup sparkle

- **Reads as**: "this item is special / was picked up" without lighting up the area.
- **Beats**: idle (1 glint every 10-20 t at a random point on the item entity) →
  pickup (2-3 sparks + sound).
- **Sprites**: `glint` 8x8, 3-4 frames (twinkle holds 2-1-2-4); `spark`.
- **Spawn**: client-side from the item entity's tick, only if within ~16 blocks.
  Or put a 2-3 frame `.mcmeta` twinkle in the item texture itself (best: zero particles).
- **Sound**: `ITEM_PICKUP` (p 1.4-1.8) or `EXPERIENCE_ORB_PICKUP` (v 0.3).
- **AI version**: `END_ROD` fountain over every dropped item.

## 19. Impact flash on a block (bonus)

- **Reads as**: a projectile or weapon hit a surface.
- **Beats**: 1 flat sprite on the surface (4 frames, 1-1-2-3) + 3-4
  `BlockParticleOption` of that block + sound of that block's `SoundType` hit.
- **Render**: flat particle oriented by the hit face (`BlockHitResult#getDirection`),
  offset 0.01 off the face.
- **Sound**: `state.getSoundType().getHitSound()` at v 0.5. Free and always fitting.

---

## Flat ground decal: how to render it

Three ways, from least code to most control. All draw a textured quad lying on
the ground with a frame-animated texture. Pixel art scale: 1 texel ≈ 1/16 block,
so a 32x32 decal is 2 blocks wide at scale 1. Stay near that (1.5-3 blocks).

### A. Flat particle (cosmetic, short)
Copy `ShriekParticle` from your version (it renders flat, rotated quads) and
replace its rotation with "lie flat". Frames from `setSpriteFromAge` as usual.
In 1.20.x the trick is to override `render(VertexConsumer, Camera, float)` and
build the quad yourself with a fixed `Quaternionf().rotationX(-Mth.HALF_PI)`
instead of `camera.rotation()`. Later versions refactored `SingleQuadParticle`
rendering (e.g. a rotated-quad helper and facing modes): **verify** and follow
what `ShriekParticle` does there. If the decal is invisible from above, the
winding is reversed: flip the rotation sign or emit the quad twice (both sides).

### B. Decal entity (gameplay, long-lived, synced)
Entity with no gravity, no physics, not pickable, a few synced fields (radius,
start tick, kind), removed by the server when done. Renderer draws one quad:

```java
// EntityRenderer<ZoneEntity>#render  (1.20.1 - 1.21.1 shape; 1.21.2+ uses render states: verify)
@Override
public void render(ZoneEntity e, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
    int frames = 4, frame = (int) ((e.tickCount / 8) % frames);          // stepped loop
    float v0 = frame / (float) frames, v1 = (frame + 1) / (float) frames;  // vertical strip
    float r = e.getRadius();
    VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
    ps.pushPose();
    ps.translate(0, 0.015, 0);                      // above the floor, no z-fight
    PoseStack.Pose p = ps.last();
    int l = e.isMagic() ? LightTexture.FULL_BRIGHT : light;
    vert(vc, p, -r, -r, 0, v0, l); vert(vc, p, -r, r, 0, v1, l);
    vert(vc, p,  r, r, 1, v1, l); vert(vc, p,  r, -r, 1, v0, l);
    ps.popPose();
    super.render(e, yaw, pt, ps, buf, light);
}

// 1.21+ VertexConsumer
static void vert(VertexConsumer vc, PoseStack.Pose p, float x, float z, float u, float v, int light) {
    vc.addVertex(p, x, 0, z).setColor(255, 255, 255, 255).setUv(u, v)
      .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, 0, 1, 0);
}
// 1.20.1 VertexConsumer
// vc.vertex(p.pose(), x, 0, z).color(255, 255, 255, 255).uv(u, v)
//   .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(p.normal(), 0, 1, 0).endVertex();
```
Texture: one vertical strip PNG at `textures/entity/zone_<kind>.png`, frames
stacked, no `.mcmeta` (you pick the frame). `entityCutoutNoCull` keeps hard pixel
edges and draws both sides. Entity renderers are frustum-culled by bounding box:
make the entity's dimensions at least the decal width, or override
`shouldRender` / `getBoundingBoxForCulling`. 1.21.2+ entity renderers use render
state objects (`extractRenderState`); **verify** and move the frame/radius into
the state.

### C. Client world render from synced data
For decals tied to a block or to data you already sync. Draw in a level render
event, translated by `-camera position`:

- Forge 1.20.1: `RenderLevelStageEvent`, stage `AFTER_BLOCK_ENTITIES` for cutout,
  `AFTER_PARTICLES` for blended types, `getPoseStack()`, `getCamera()`,
  `getPartialTick()` (float).
- NeoForge 1.21.1: same event and stages; `getPartialTick()` returns a
  `DeltaTracker`. At these stages the game has already applied the view rotation to
  the model-view matrix, so only translate. Do not multiply `getModelViewMatrix()` in
  as well: the decal would turn with the camera twice. Read in NeoForge's source, not
  run in a game.
- Fabric 1.20-1.21.x: `WorldRenderEvents.AFTER_ENTITIES` (cutout) or `LAST` (blended) with
  `context.matrixStack()`, `context.camera()`, `context.consumers()`. The Fabric
  rendering API changed in late 1.21.x; **verify**.

```java
Vec3 cam = camera.getPosition();
ps.pushPose();
ps.translate(d.x - cam.x, d.y + 0.015 - cam.y, d.z - cam.z);
// same quad as in B, buffer from Minecraft.getInstance().renderBuffers().bufferSource()
ps.popPose();
bufferSource.endBatch(renderType);   // flush your render type
```
More than one effect, uneven ground, several players: use the manager and decal code of `minecraft-client-vfx`.
Light for non-glowing decals: `LevelRenderer.getLightColor(level, BlockPos.containing(x, y + 0.1, z))`.

### D. Display entity (server only, no client code)
`ItemDisplay` (1.19.4+) holding an item whose model is a flat 16x16 plane (an
item model with parent `item/generated`, seen from above). Set a transformation that rotates it
-90° on X and scales it, `brightness` override for glow, and give the item texture a
`.mcmeta` animation for frames. Spawn with NBT/commands or the entity's setters
(several setters are private in 1.20.1: use `load`/NBT or access wideners;
**verify**). Good for data packs and MCreator-style projects; limited control over
per-instance frame timing (all copies share the texture animation clock).

## Beams and bolts: shared math

Ribbon facing the camera between points A and B:
`side = normalize(cross(B - A, camPos - mid)) * halfWidth`; corners `A±side`,
`B±side`; `u` across, `v` along (repeat count = length in blocks for square
texels). Step `v` offset by whole texels per tick for "energy flow". Use
`RenderType.eyes(tex)` or `entityTranslucentEmissive(tex)` for glow; the texture
supplies the look. Ribbon, bolt and trail code: `minecraft-client-vfx`.

## Screen overlay

Draw a full-screen PNG (e.g. 256x256, transparent center, frosted / burning /
inky edges, 2-3 frames swapped every 4-6 ticks) with alpha from the effect's
strength, like vanilla's pumpkin and powder snow overlays. Register: Forge 1.20.1
`RegisterGuiOverlaysEvent#registerAbove(VanillaGuiOverlay.FROSTBITE.id(), ...)`;
NeoForge 1.21.1 `RegisterGuiLayersEvent#registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, ...)`;
Fabric `HudRenderCallback` (1.21.6+: `HudElementRegistry`). Alpha in 3-4 steps,
not a smooth fade. See `../minecraft-gui-hud/references/loader-apis.md`.
