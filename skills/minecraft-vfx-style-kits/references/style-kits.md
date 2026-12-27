# Art-style kits

Six effect languages. Each card lists the sprites to draw (name, size, frames,
frame holds in ticks, light), then the four phases, sound and budget, then what
the AI version of this style looks like so you can avoid it.

Light: **FB** = full-bright (`getLightColor` returns `LightTexture.FULL_BRIGHT`),
**WL** = world-lit (default, darker at night and in caves).

Sound names are Mojang-mapped `SoundEvents` fields; check them in your version
(some became `Holder<SoundEvent>` in 1.20.5+, use `.value()` or the holder overload).

---

## Vanilla-faithful

```
Kit: Vanilla-faithful   Fits: vanilla+ magic, enchanting, potion/brewing mods, QoL abilities
Pairs with: any element kit (it is the neutral base)
Palette: greyscale sprite  #4a4a52 #8c8c94 #d0d0d4 #fafaf4, tinted per ability in code
Shape language: tiny plus/star glints, round-ish puffs, swirls of 2-4 px, exactly
                the size of vanilla particles (8x8 drawn, ~4-6 px used)
```

This is how vanilla itself does potion swirls and `entity_effect`: one white/grey
sprite set, colored per use with `setColor(r, g, b)`. You get many abilities from
one drawing, and they look like they shipped with the game.

| Sprite | Size | Frames | Holds | Light |
|---|---|---|---|---|
| `glint` (see `examples/particles/vanilla_glint.grid`) | 8x8 | 4 | 2,2,2,3 | FB |
| `swirl` (2-3 px hook that unrolls) | 8x8 | 6 | 2 each | WL |
| `puff` (lumpy, not round) | 8x8 | 5 | 2,2,3,3,4 | WL |

- **Cast**: 1 `glint` at the hand every 3 ticks, tinted the ability color.
- **Travel**: projectile = item-style 16x16 sprite on a `ThrownItemRenderer`-like
  entity; trail 1 `swirl` every 2 ticks, velocity 0, slight upward drift.
- **Impact**: vanilla-sized: 6-8 `swirl` + 1 `puff` with `sendParticles` spread 0.3.
  No hero sprite; vanilla never has one for potions.
- **Aftermath**: 2-3 `glint` drifting up, lifetime 12-16.
- **Sound**: `SPLASH_POTION_BREAK` 1.0-1.2, `ENCHANTMENT_TABLE_USE` 1.4, `AMETHYST_BLOCK_CHIME` 1.2-1.6.
- **Budget**: ≤ 12 per event, ≤ 2/tick sustained, lifetime 8-20.
- **Tint rule**: pick tints from your mod's palette (2-3 per mod), not pure RGB primaries.
  Keep saturation below vanilla's potion colors so yours don't shout.
- **The AI version (don't)**: `ParticleTypes.ENCHANT` + `END_ROD` + `DUST` mixed, 50 per cast,
  rainbow `DustParticleOptions` lerped over time.

---

## Rustic wood-and-iron

```
Kit: Rustic   Fits: blacksmith/forge mods, medieval weapons, dwarven tech, Create-adjacent
Pairs with: fire, lightning (sparks), tech (steam)
Palette: hot iron #4a1e0e #9c4416 #e8902a #ffd76a #fff3c8
         wood chip #3b2412 #5c3a1e #8a5a2b #b07c3f
         soot      #2e2a2a #57504c #8a827c
Shape language: short bent streaks, chips with 1 straight cut edge, chunky soot puffs.
                Things fall (gravity), bounce once, and cool from yellow to dark red.
```

| Sprite | Size | Frames | Holds | Light |
|---|---|---|---|---|
| `forge_spark` (`examples/particles/rustic_spark.grid`) | 8x8 | 4 | 1,2,2,3 | FB |
| `wood_chip` (2x3 to 3x4 px, 3 rotations drawn) | 8x8 | 3 | tumble 3 each | WL |
| `soot_puff` | 8x8 | 5 | 2,3,3,4,4 | WL |
| `anvil_flash` (blocky starburst, uneven arms) | 16x16 | 3 | 1,1,2 | FB |

- **Cast**: weapon wind-up shows 1-2 `forge_spark` falling off the blade every 4 ticks.
- **Travel**: thrown axes/hammers are item renders that spin in 4 fixed steps
  (90° per 2 ticks), not smooth rotation; trail: none, or 1 `soot_puff` every 3 ticks.
- **Impact**: 1 `anvil_flash` + 5-8 `forge_spark` with upward velocity 0.15-0.25,
  gravity 0.06, friction 0.95, so they arc and fall + vanilla block particles of the
  hit block x6.
- **Aftermath**: sparks land and sit 4-6 ticks as their last dark frame; 1-2
  `soot_puff` rise slowly (vy 0.01, gravity -0.002).
- **Sound**: `ANVIL_LAND` vol 0.3 pitch 1.4-1.7 (light ring), `ANVIL_USE` 1.2,
  `GRINDSTONE_USE` 1.6 (sharpening), `CHAIN_BREAK` 0.8, `WOOD_HIT` 0.9.
- **Budget**: impact ≤ 16 (plus block particles), sparks live 6-12.
- **The AI version (don't)**: orange `DUST` explosion, `LAVA` particles as sparks, smooth
  orange glow halo around the hammer.

---

## Arcane / runic

```
Kit: Arcane   Fits: wizard mods, spellbooks, enchanting expansions, rune magic
Pairs with: holy, void, fire, ice
Palette: #1d1640 #3e3a9a #7b78e0 #c9d4ff #fffbe6 (cool darks, warm-white tips)
         alt warm arcane: #2a1030 #6a2a6a #c0569a #f2b3d0 #fff3e8
Shape language: straight strokes and right angles. Glyphs that draw in stroke by
                stroke and break into loose strokes. Never perfect circles.
```

| Sprite | Size | Frames | Holds | Light |
|---|---|---|---|---|
| `sigil` (`examples/particles/arcane_sigil.grid`) | 8x8 | 5 | 2,2,2,4,3 | FB |
| `stroke` (1-px line piece, 3 angles drawn) | 8x8 | 3 | 2,2,3 | FB |
| `cast_circle` (broken square/octagon of glyph runs, ground decal) | 32x32 | 4 loop | 4 each | FB |
| `rune_burst` (angular, 5-6 spikes unequal) | 16x16 | 5 | 1,1,2,3,3 | FB |

- **Cast**: `cast_circle` decal under the caster for the charge time (flat ground
  quad, see `loader-particles.md`), it draws in over its first frames. 1 `sigil` at
  the hand every 4 ticks. The circle is an octagon of glyph segments on the pixel
  grid, with 1-2 gaps; never a cos/sin ring of particles.
- **Travel**: projectile = 16x16 "bolt" sprite with a 2-frame flicker; trail: 1
  `stroke` every 2 ticks at a random one of 3 angles, no velocity, lifetime 6.
- **Impact**: 1 `rune_burst` + 3-4 `sigil` thrown outward (speed 0.08, friction 0.8,
  no gravity) + 4 `stroke`.
- **Aftermath**: `sigil` sprites hold their "complete" frame 6-10 ticks, then break.
  Zero smoke: magic leaves light, not soot.
- **Sound**: `ENCHANTMENT_TABLE_USE` 0.8-1.2, `AMETHYST_CLUSTER_BREAK` 1.3,
  `ILLUSIONER_CAST_SPELL` 1.2, `EVOKER_CAST_SPELL` 1.4 (darker spells).
- **Budget**: ≤ 15 + 1 decal per cast, glyphs 8-20 ticks.
- **The AI version (don't)**: `ParticleTypes.ENCHANT` rising in a 360-point circle,
  rotating `END_ROD` rings at three heights, a glowing shader disc.

---

## Tech / industrial

```
Kit: Tech   Fits: machines, guns, power armor, Mekanism/Immersive-Engineering-like mods
Pairs with: lightning (arcs), fire (muzzle, exhaust), rustic (heavy machinery)
Palette: steam #3e4452 #6e7686 #a9b0bc #dfe3e8
         hazard/hot #5a3a0a #d9a520 #f5d35a (accent only)
         plasma/arc #1a2a5a #3a6ad0 #8fd0ff #f0fbff (accent only)
Shape language: lumpy steam puffs, hex/bolt shards, square muzzle flashes,
                1-px tracers. Mechanical timing: snaps, holds, exact frame counts.
```

| Sprite | Size | Frames | Holds | Light |
|---|---|---|---|---|
| `vent_steam` (`examples/particles/tech_steam.grid`) | 8x8 | 5 | 2,2,3,3,4 | WL |
| `muzzle_flash` (blocky, 3 uneven prongs) | 16x16 | 2 | 1,1 | FB |
| `shell_spark` (2-px square, cools) | 8x8 | 3 | 1,2,3 | FB |
| `tracer` (textured quad strip, not particles) | 16x4 | 2 | 1,1 | FB |
| `hex_shard` (debris, 3 tumble frames) | 8x8 | 3 | 2 each | WL |

- **Cast / charge**: machines charge with a **sprite swap on the block/item texture**
  (`.png.mcmeta`, 3-4 frames of a gauge or coil heating), plus 1 `vent_steam`
  every 6 ticks from a fixed vent point. No particles orbiting the gun.
- **Travel**: hitscan = `tracer` quad from muzzle to hit point living 2 ticks.
  Projectile = small entity sprite + 1 `vent_steam` every 3 ticks for rockets.
- **Impact**: 1 `muzzle_flash` at the muzzle, at the target 3-5 `shell_spark` +
  2 `hex_shard` (gravity 0.08, they bounce once with `hasPhysics = true`) + vanilla
  block particles x4.
- **Aftermath**: 1-2 `vent_steam` from the barrel for 10-20 ticks after a burst; spent
  casings as item entities if the mod wants them.
- **Sound**: `PISTON_EXTEND` 1.6 (mechanical clack), `IRON_DOOR_CLOSE` 1.4,
  `FIRE_EXTINGUISH` 1.6 vol 0.3 (steam hiss), `BEACON_POWER_SELECT` 1.8 (charge done),
  `FIREWORK_ROCKET_BLAST` 1.4 (shot). A custom `.ogg` gun shot is worth it.
- **Budget**: per shot ≤ 8; automatic fire ≤ 4/tick total including steam.
- **The AI version (don't)**: cyan `DUST` laser line every 0.1 block, `END_ROD`
  sparks, holographic shader scanlines, a smooth blue glow around everything.

---

## Nature / organic

```
Kit: Nature   Fits: druid/druidic magic, farming magic, forest spirits, fey
Pairs with: holy (life), blood (thorns), ice (winter)
Palette: leaf #2e5220 #4a7d2c #7cae3a #c3e07a, pollen #f4f0c4,
         bark accent #5c3a1e, flower accent 1 color (e.g. #d0508a)
Shape language: seeds, petals, leaves, spores, vines. Drift, flutter, sink.
                Asymmetric, slightly curled, never geometric.
```

| Sprite | Size | Frames | Holds | Light |
|---|---|---|---|---|
| `spore` (`examples/particles/nature_spore.grid`) | 8x8 | 4 | 3,3,3,4 | WL |
| `leaf` (3 tumble frames, see `../minecraft-ability-vfx/examples/particles/leaf.grid`) | 8x8 | 3 | 3 each, loop | WL |
| `petal` (2-3 px) | 8x8 | 3 | 3 each | WL |
| `vine_burst` (roots pushing up from the ground) | 16x16 | 6 | 1,1,2,2,4,4 | WL |
| `bloom` (one flower opening, then shedding) | 8x8 | 5 | 2,2,3,4,4 | WL |

- **Cast**: 2-3 `petal` or `leaf` rise from the ground around the feet (vy 0.03,
  random x/z 0.4), 1 every 3 ticks. The air smells green, not glowing.
- **Travel**: a thrown seed/thorn is a 16x16 item sprite; trail: 1 `spore` every 3
  ticks, gravity -0.003 so it floats.
- **Impact**: 1 `vine_burst` at the ground below the target + 4-6 `leaf` with
  outward speed 0.1, gravity 0.01, friction 0.9, `roll` random ±0.1 per tick
  (leaves tumble) + vanilla block particles of grass/dirt x6.
- **Aftermath**: 2-4 `spore` drifting for 20-40 ticks; optionally place real
  blocks (a flower that despawns) instead of more particles. Real blocks are the
  most "Minecraft" effect there is.
- **Sound**: `AZALEA_LEAVES_BREAK` 1.0, `BIG_DRIPLEAF_TILT_DOWN` 1.2,
  `SWEET_BERRY_BUSH_PICK_BERRIES` 1.1, `FLOWERING_AZALEA_PLACE` 0.9, `GRASS_BREAK` 0.8.
- **Budget**: ≤ 15 per event, sustained aura ≤ 1/tick, lifetime 20-60 (slow things live long, so keep counts low).
- **The AI version (don't)**: green `HAPPY_VILLAGER` spam, a spiral of `COMPOSTER`
  particles, bright lime full-bright everything.

---

## Dark / eldritch

```
Kit: Eldritch   Fits: horror, cults, curses, deep dark/sculk, cosmic dread
Pairs with: void/shadow, blood
Palette: #140a1e #2e1248 #5a2a7a + sick accents #a3385a (flesh) #e8d27a (iris),
         sculk alt #052a2e #0b4a50 #1f8a8a #6fe0d0
Shape language: eyes, mouths, tendrils, cracks, wrong numbers of things.
                Mostly dark sprites with 1-3 sickly bright pixels. Slow, then sudden.
```

| Sprite | Size | Frames | Holds | Light |
|---|---|---|---|---|
| `eye_mote` (`examples/particles/eldritch_eye.grid`) | 8x8 | 5 | 2,4,6,2,3 | FB on iris only* |
| `tendril` (curls up from ground, 1-2 px thick) | 8x16 | 6 | 2,2,2,3,3,4 | WL |
| `crack` (ground decal, jagged) | 16x16 | 4 | 2,2,8,4 | WL |
| `ichor_drip` | 8x8 | 4 | 3,2,2,4 | WL |

\* Emissive pixels on a dark sprite: render the sprite world-lit and add a second
particle (or a second texture layer in a custom render) with only the iris pixels,
full-bright. Same trick as spider eyes.

- **Cast**: nothing for 6-10 ticks except 1 low sound, then 2-3 `eye_mote` open at
  random spots within 2 blocks and **look at the caster's target**. Silence before
  the effect is the style.
- **Travel**: no flying projectiles; things **appear** at the target after a delay
  (cast here, `tendril` there). If something must travel, 1 `ichor_drip` per 2 ticks
  with gravity 0.04.
- **Impact**: 1 `crack` decal + 3-4 `tendril` rising around the target (spawn on the
  ground in a random cluster, not a circle) + `SCULK` vanilla particles x3 if the
  mod is sculk-themed.
- **Aftermath**: `crack` holds its last frame 40-80 ticks; 1 `eye_mote` blinks once
  far from the hit (2-4 blocks away). One thing that watches is scarier than ten.
- **Sound**: `WARDEN_HEARTBEAT` 0.8, `SCULK_CLICKING` 0.7, `ELDER_GUARDIAN_CURSE`
  vol 0.3 pitch 1.4 (rare, only big spells), `ENDERMAN_STARE` vol 0.2,
  `AMBIENT_CAVE` as a delayed tail.
- **Budget**: ≤ 10 per event. Eldritch is the kit with the fewest particles.
- **The AI version (don't)**: `SOUL` + `SCULK_SOUL` + `SMOKE` swirling in a helix,
  purple vignette shader, screen shake on every cast, constant red tint.
