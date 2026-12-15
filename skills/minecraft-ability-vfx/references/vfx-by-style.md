# Effect language by art style

Pick the mod's style first (`minecraft-art-styles`), then take its effect
language from here. One mod = one language. A frost spell in a `rustic` mod and a
frost spell in a `system` mod should look different; two spells in the same mod
should look like they came from the same hand.

Each entry: shapes, sizes and frames, motion, color ramp hints, light, signature
effects as frame sequences, sound, and the AI version to avoid. Archetype recipes
(how to build a slash, decal, beam...) are in `effect-archetypes.md`; timing rules
in `motion-and-timing.md`.

## Sound notes (all styles)

- Names are Mojang mappings of `SoundEvents`. Yarn (default Fabric) prefixes the
  category: `BLAZE_SHOOT` → `ENTITY_BLAZE_SHOOT`, `GLASS_BREAK` → `BLOCK_GLASS_BREAK`.
- Some fields are `Holder<SoundEvent>` instead of `SoundEvent`: all `NOTE_BLOCK_*`
  (1.19.3+), `UI_BUTTON_CLICK`, and in 1.20.5+/1.21 also e.g. `GENERIC_EXPLODE`,
  `TRIDENT_THUNDER`, `ARMOR_EQUIP_*`, `AMBIENT_CAVE`. Pass `.value()` where a
  `SoundEvent` is needed. Checked for 1.21.1: `GENERIC_EXPLODE`, `AMBIENT_CAVE`,
  `NOTE_BLOCK_*`, `ARMOR_EQUIP_*`; verify the others in your workspace.
- Pitch is clamped to 0.5-2.0. Volume above 1.0 only widens the hearing range.
- Randomize pitch ±0.05-0.1 per play (`0.9f + level.random.nextFloat() * 0.2f`) so
  repeats do not sound copy-pasted.
- Layer at most 2 sounds per event (body + accent). Three or more turns to mush.
- A distinct custom `.ogg` for the one hero ability beats any vanilla layering.

## Light notes (all styles)

- "Full-bright" = particle `getLightColor` returns `LightTexture.FULL_BRIGHT`
  (`0xF000F0`); entity layers use `RenderType.eyes(tex)` or an emissive render type.
- Full-bright only things that emit light (fire, magic glyphs, sparks, UI). Smoke,
  dust, leaves, ice and debris take world light, or they glow in a dark cave and
  look pasted on.

---

## vanilla

Looks like Mojang shipped it. The default when a mod has no strong theme.

- **Shapes**: crit-like stars, small puffs (`POOF`-like), swirls like potion
  particles, glints, chunky 2x2-3x3 blobs. Many reuse vanilla particles; your own
  sprites match their size and 2-4 color counts.
- **Frames/sizes**: 8x8, 3-8 frames. One 16x16 hero sprite per mod at most.
- **Motion**: vanilla physics: small random velocity, gravity on debris, slow rise
  on magic. Lifetimes 4-20 ticks.
- **Ramp hints**: take colors from the related vanilla block/item (amethyst for
  magic, copper for electricity, redstone dust for power). 3-4 colors per sprite.
- **Light**: like vanilla: flames, enchant glyphs, end rods full-bright; rest not.
- **Signature effects**
  - *Ability hit*: t0 1 custom `hit_star` (8x8, 4 frames: plus → bigger plus →
    X → dot) + 3-4 `CRIT` · aftermath 2 `POOF` at t3.
  - *Cast*: 6-8 custom swirl motes rising (8x8, 4 frames, drift up 0.02/tick,
    friction 0.96), no ring, + 1 `ENCHANT` burst of 4.
  - *Impact*: `EXPLOSION` x1 + your 6-frame burst sprite x1 + 4 `BlockParticleOption`
    of the ground block.
- **Sound**: reuse vanilla families matching the source: `EVOKER_CAST_SPELL`
  (p 1.0-1.2) for casts, `PLAYER_ATTACK_CRIT` / `PLAYER_ATTACK_STRONG` for hits,
  `FIRECHARGE_USE` for fire, `AMETHYST_BLOCK_CHIME` (p 1.2-1.6) for magic pickups.
- **AI version to avoid**: `END_ROD` or `ENCHANT` ring of 72 at the feet for every
  ability; `DustParticleOptions` in the mod's one accent color; title-screen-style
  glowing text.

## rustic

Medieval, low-magic, handmade: wood, iron, leather, stone, campfires.

- **Shapes**: wood splinters (2x1-3x1 sticks), dust clods, stone chips, iron
  sparks (short streaks), straw bits, campfire cinders, torn cloth scraps.
- **Frames/sizes**: 8x8, 2-4 frames (debris barely animates; it tumbles via
  `roll`). Hero slash 16x16, 4 frames, dull iron colors.
- **Motion**: heavy. Gravity 0.6-1.0 on debris, `hasPhysics = true` so chips land
  and stay 10-20 ticks. Dust spreads low and sideways, then sinks. Sparks fast and
  short (3-4 ticks).
- **Ramp hints**: wood `#3b2412 #6b4423 #9c6b3a #c99a5b`; iron
  `#2a2c33 #5a5e6a #9a9ea8 #d9dad4` (light end leans warm); dust `#4a3c30 #7d6a55 #b39f80`.
- **Light**: sparks and cinders full-bright, everything else world light.
- **Signature effects**
  - *Shield bash*: t0 `slash_arc`-style 16x16 impact in iron ramp (3 frames, 1 tick
    each) at the shield face · t0 4-6 splinters (gravity 0.8, roll ±0.2) + 3 dust
    clods · t4 dust settles, splinters lie on the ground until age 20.
  - *Heavy cleave*: t0-2 hold one "raised" item pose (item-model swap) · t3 1 smear
    slash (2 frames) + 3 iron sparks where the blade hits a block, 0 if it hits air
    · t5 2 dust puffs at the target's feet.
  - *Arrow storm impact*: per arrow: 2 dirt clods + 1 spark if stone; no trail at all.
- **Sound**: `PLAYER_ATTACK_STRONG` + `SHIELD_BLOCK` (p 0.8) for bash;
  `ANVIL_LAND` (v 0.3, p 1.6) for metal on metal; `WOOD_HIT` / `AXE_STRIP` for wood;
  `GRAVEL_BREAK` (p 0.7) for dirt impacts; `CAMPFIRE_CRACKLE` for fire bits.
- **AI version to avoid**: a golden glowing slash with a light trail on a plain
  iron sword; "rune-forged" glow on a blacksmith hammer; dust as white `CLOUD` spam.

## arcane

Book magic, enchanting, scholarly wizards: glyphs, sigils, motes, pages.

- **Shapes**: invented glyphs (not real-world alphabets), small diamonds, 1-2 px
  motes, page scraps, sigil circles drawn as one decal (not built from particles),
  short ink strokes.
- **Frames/sizes**: glyph 8x8, 4-5 frames (burn in → hold → break,
  `rune_glyph.grid`). Sigil decal 32x32, 4-6 frames draw-in + 2-frame hold loop.
  Motes 8x8 with 2-4 px of art.
- **Motion**: glyphs appear in place and do not move (they snap in, hold, crumble
  down 1 px per frame). Motes rise slowly (0.01-0.03/tick) with friction 0.9.
  Nothing orbits.
- **Ramp hints**: violet `#251848 #5b3aa8 #a07ce8 #efe2ff` with one gold accent
  `#e8b64a` for the "active" pixel. Or a non-purple identity: ink blue + parchment
  `#1c2a4a #35508a #e6d8b0`.
- **Light**: glyphs, sigils and motes full-bright on their bright frames; page
  scraps not.
- **Signature effects**
  - *Cast sigil*: t0-3 sigil decal draws in under the caster (4 frames: one arc,
    two arcs, full circle, inner glyph), t4-? hold on a 2-frame shimmer (swap every
    4 ticks), on release 2 frames of break-up + 4 motes. 1 decal, ≤ 6 particles.
  - *Arcane missile*: projectile entity with a 2-frame diamond sprite (8x8),
    1 mote every 2 ticks behind it; impact = 1 `rune_glyph` + 3 motes.
  - *Counterspell / dispel*: 1 big glyph (16x16) at the target, frames: whole →
    cracked → 3 shards that fall with gravity 0.5.
- **Sound**: `EVOKER_CAST_SPELL` (p 1.1-1.3) cast, `ENCHANTMENT_TABLE_USE` (p 0.8)
  sigil, `BOOK_PAGE_TURN` (p 1.4) for page bits, `AMETHYST_BLOCK_RESONATE` (v 0.6;
  1.20+) for a held charge, `ILLUSIONER_MIRROR_MOVE` for blinks.
- **AI version to avoid**: purple `WITCH`/`ENCHANT` helix around the player,
  rotating 3D ring of glyph particles, purple bloom shader, "arcane energy" noise.

## tech

Redstone engineering, machines, gadgets. Square, readable, built.

- **Shapes**: squares and rectangles, 1-2 px "bits", L-shaped brackets, short
  straight sparks (`ELECTRIC_SPARK`-like), pixel-block dissolves, warning stripes on
  decals.
- **Frames/sizes**: 8x8, 3-4 frames; decal markers 16x16 or 32x32 with a 2-frame
  blink. Beams as 16x16 textures on quads with a 2-3 frame stripe.
- **Motion**: linear, mechanical. Optional rule that sells it: quantize particle
  position to 1/16 block each tick (snap `x/y/z` to the texel grid in `tick()`).
  Bits fly straight, stop (friction 0.6), then vanish by frame. No floaty drift.
- **Ramp hints**: steel `#23262e #4a505e #8b93a3 #d4d9e0` + one signal color:
  redstone `#5a0a0a #b51a12 #ff5a3a` or copper-oxide teal `#1d4d47 #3aa08a #9be8cf`.
  Avoid cyan-on-black.
- **Light**: signal pixels full-bright (draw them on a separate frame or sprite);
  housing/debris not.
- **Signature effects**
  - *Teleport pad*: t0 4-frame pixel dissolve sprite (16x16: body silhouette →
    checker of 2x2 blocks → sparse blocks → none) at origin · t2 same reversed at
    target · 4 bits fly up at each end.
  - *Laser*: 2 crossed quads (guardian-style) with a 3-frame stripe texture
    switching every 2 ticks, width 2-3 px of texture; hit point: 1 spark sprite + 2
    bits; beam ends with 2 frames of thinning.
  - *EMP pulse*: 1 square-cornered ring decal (16x16, 4 frames expanding, 1 tick
    each) + 3 `ELECTRIC_SPARK` on affected entities. Not a sphere.
- **Sound**: `BEACON_POWER_SELECT` (p 1.5) activation, `COMPARATOR_CLICK` /
  `STONE_BUTTON_CLICK_ON` for steps, `NOTE_BLOCK_BIT` (Holder) for UI beeps,
  `PISTON_EXTEND` (p 1.3) for mechanisms, `DISPENSER_FAIL` for denied,
  `CONDUIT_ATTACK_TARGET` (v 0.5) for zaps.
- **AI version to avoid**: holographic cyan quads with scanline shader, glowing
  Tron lines, hexagon grids on everything, smooth "digitize" dissolve shader.

## nature

Druids, farming magic, forests, flowers, fungi.

- **Shapes**: leaves (`leaf.grid`), petals (3-4 px), seeds, pollen dots, spores,
  root and vine sprouts (as decals or small entities), thorns, mushroom caps.
- **Frames/sizes**: 8x8, 4 frames; leaves loop frames by tick (tumble) instead of
  aging. Bloom/root decals 16x16 or 32x32, 4-6 frames growing out of the ground.
- **Motion**: falling things sway: one random sideways nudge every 6-10 ticks,
  gravity 0.02-0.05, friction 0.95. Spores and pollen rise very slowly and stop.
  Growth happens by frames, not by scaling.
- **Ramp hints**: leaf `#22381c #3c6b2a #6fa23a #b9d06a`; petals (pick one flower,
  not a rainbow) e.g. `#5a1f3a #b04a72 #f08cb0 #ffd8e4`; bark/root
  `#2a1b12 #5a3a22 #8a6a44`.
- **Light**: none full-bright except fireflies/glow spores (1 pixel each).
- **Signature effects**
  - *Vine snare*: t0 root decal under target (4 frames: cracks → shoots → loops →
    hold) · t2 `BlockParticleOption` of the ground x6 · hold while rooted, swapping 2
    frames every 10 ticks · end: 2 frames wilt + 3 leaves fall.
  - *Bloom heal*: 1 flower decal opens under the target (4 frames, 2 ticks each) · 5
    petals drift up and sideways · 2-3 `HAPPY_VILLAGER`-sized green motes.
  - *Thorn burst*: 1 16x16 thorn spike sprite x3 at random spots around the target
    (3 frames: poke, full, crumble) + 4 leaves.
- **Sound**: `AZALEA_LEAVES_BREAK` / `CHERRY_LEAVES_BREAK` (1.20+) for leaves,
  `BONE_MEAL_USE` (p 0.8) for growth, `BIG_DRIPLEAF_TILT_DOWN` for snaps,
  `SWEET_BERRY_BUSH_PICK_BERRIES` for thorns, `MOSS_PLACE` / `ROOTED_DIRT_BREAK`
  for roots, `GRASS_BREAK` for small hits.
- **AI version to avoid**: green dust spiral, glowing green orbs, `HAPPY_VILLAGER`
  ring for every heal, green bloom shader, leaves spawned in a perfect circle.

## eldritch

Sculk, void, deep dark, cosmic horror. Wrong, slow, watching.

- **Shapes**: eyes that open and close, ink blots, tendrils (drawn per frame,
  not chains of particles), tears in space (decal), sculk-like ticks and veins.
- **Frames/sizes**: 8x8 and 16x16, 5-8 frames; long holds and sudden snaps
  (e.g. holds 6-6-1-1-8).
- **Motion**: slow and hesitant: things hang still, twitch (1-px offset on one
  frame), sink downward. Tendrils "grow" by frames from the ground. Nothing sparkles.
- **Ramp hints**: `#0b0f17 #14253a #1f5a6b #2fb3b0` (sculk teal) with one sick
  accent pixel `#d8f06a` or `#e8e0ff`; or violet void `#0d0716 #2a1245 #5c2a80`.
  Darks very dark but never `#000000`.
- **Light**: only pupils, vein tips and the accent pixel full-bright. Bodies dark
  and world-lit; they should be hard to see at night, which is scary.
- **Signature effects**
  - *Watcher mark* (debuff): 1 eye sprite above target's head (16x16, frames:
    closed, half, open, look-left, look-right; holds 10-10-30-6-6 loop) + a heartbeat.
  - *Tendril grasp*: entity or decal under target: 6 frames rising from a ground
    blot, 2-frame squeeze loop, retract 3 frames. 2 ink drips (gravity 0.4).
  - *Void rift*: 32x32 tear decal, upright (vertical quad), 5 frames open, holds,
    3 frames close. 1-2 `SCULK_SOUL`-like motes pulled in.
- **Sound**: `SCULK_CLICKING` (p 0.6), `WARDEN_HEARTBEAT` (v 0.5) for marks,
  `SCULK_SHRIEKER_SHRIEK` (p 0.5, v 0.4) for rifts, `SOUL_ESCAPE` for absorbs,
  `ENDERMAN_STARE` sparingly, `ELDER_GUARDIAN_CURSE` only for one hero ability.
- **AI version to avoid**: black-purple smoke spheres, chromatic aberration and
  screen-warp shaders, `SQUID_INK` / `PORTAL` spam, glowing purple eyes everywhere.

## infernal

Nether, fire, demons, brimstone, magma.

- **Shapes**: tongues of flame (`fire_burst`), cinders (`ember.grid`), ash flakes
  (gray, slow), magma cracks (decal), brimstone chunks, char marks.
- **Frames/sizes**: flame 16x16 6-8 frames; cinders/ash 8x8 4 frames; crack
  decal 32x32 4 frames + glow loop.
- **Motion**: flames rise and flicker (sprite does the flicker; motion is a slow
  rise 0.02-0.05). Cinders jump up fast then fall (gravity 0.5). Ash drifts down
  very slowly. Smoke comes after the flame, not with it.
- **Ramp hints**: `#2a0a08 #6e1610 #c23a14 #f08a24 #ffd85a` (dark reds lean
  brown/purple, lights yellow); ash `#3a3236 #6b6064 #a39894`; soul fire variant
  `#10262e #1e6a78 #5fd6d0`.
- **Light**: flame and cinders full-bright; ash and smoke world light; crack
  decal: bright pixels in a separate eyes/emissive layer or full-bright quad on the
  glow frames only.
- **Signature effects**
  - *Fireball*: see `particle-recipes.md`; trail 1 cinder/tick, impact 1
    `fire_burst` + 6 cinders + 3 smoke puffs at t3.
  - *Magma eruption*: t0-5 crack decal opens (4 frames) · t6 1 tall flame sprite +
    4 brimstone chunks thrown up (gravity 0.8, land and smoke) · t8-30 decal glow
    loop (2 frames, swap every 4 ticks) then cools to dark frames.
  - *Hellfire brand* (debuff): 1 brand sprite above head (8x8, 3-frame flicker),
    1 cinder every 6 ticks from the target.
- **Sound**: `BLAZE_SHOOT` (p 0.8-1.0), `FIRECHARGE_USE`, `LAVA_POP` (p 0.7) for
  cracks, `LAVA_EXTINGUISH` (v 0.4) for cool-down, `MAGMA_CUBE_SQUISH` for blobs,
  `GHAST_SHOOT` (v 0.4) once for the hero ability, `BASALT_BREAK` for chunks.
- **AI version to avoid**: orange dust ring explosion, `FLAME` x200 in a helix,
  bloom/heat-haze shader, the whole screen tinted orange.

## frost

Ice mages, winter, glaciers.

- **Shapes**: ice shards (angular 3-5 px), snowflakes (`snowflake.grid`), frost
  creep (decal of branching ice), breath puffs, cracks in ice shells.
- **Frames/sizes**: shards 8x8 2-3 frames (they mostly tumble); frost decal
  32x32 4-6 frames spreading; ice spike as a block-display or entity with 4 frames
  rising.
- **Motion**: shards are thrown and fall hard (gravity 0.8, hasPhysics), then
  shatter into 2 smaller shards on landing (spawn on `onGround`). Snow drifts slowly.
  Frost spreads by frames, never by growing a quad.
- **Ramp hints**: `#14213d #23498a #4a8fd4 #9fd2f2 #f2fbff`; darks lean navy,
  lights lean slightly warm white. Avoid pure cyan.
- **Light**: not full-bright. Ice reads by its white highlight pixels. At night it
  should look dim, like real ice blocks.
- **Signature effects**
  - *Frost nova*: t0 1 `shockwave_ring`-style ring decal in frost ramp (4 frames) ·
    t1 frost creep decal (4 frames, 2 ticks each) holds 40 ticks then 2 frames melt ·
    6 shards thrown outward randomly (count 6, spread 1.5) · 0 snowflakes.
  - *Ice spike*: 3 spikes at random points along a line (not evenly spaced), each a
    display entity / entity with 4 frames rising, holds 20 ticks, shatters into 3
    shards.
  - *Frozen*: entity overlay layer with an ice-shell texture (2 frames) +
    powder-snow-like screen overlay PNG for the frozen player.
- **Sound**: `GLASS_BREAK` (p 1.3-1.6, v 0.5) shards, `POWDER_SNOW_BREAK`
  (p 0.8) creep, `PLAYER_HURT_FREEZE` freeze, `AMETHYST_CLUSTER_BREAK` (p 1.4)
  spikes, `SNOW_GOLEM_SHOOT` for thrown flakes.
- **AI version to avoid**: sphere of cyan dust, `SNOWFLAKE`/`CLOUD` blizzard of 300,
  blue glow outline shader, frosted-glass blur shader.

## celestial

Stars, moon, sun, divine light, astrology.

- **Shapes**: 4- and 5-point stars (uneven arms, `spark.grid`-like), crescents,
  halos (one sprite), light shafts (vertical quads), constellation lines (thin quads
  between 3-5 points).
- **Frames/sizes**: stars 8x8 4 frames twinkle; halo 16x16 2-frame loop; shaft
  texture 16x16 on a tall quad with stepped scroll.
- **Motion**: still and slow: stars twinkle in place (frame swap), fall straight
  down when "falling", shafts appear in 2 frames and fade in 2. No swirling.
- **Ramp hints**: night `#0e1030 #26306a #4f63b8`, gold `#6b4a10 #c8901e #f4d264`,
  starlight `#fff6d8`. Two ramps, not a rainbow nebula.
- **Light**: full-bright (it is light). Keep the count low so it does not wash out.
- **Signature effects**
  - *Starfall*: projectile from above: 1 streak sprite (8x8, 2 frames, vertical
    smear) falling fast · impact: 1 big star burst 16x16 (5 frames) + 3 tiny stars
    that twinkle 2 times and vanish.
  - *Blessing*: 1 halo sprite above the head appears in 2 frames, holds 40 ticks
    with a 2-frame loop, 4 stars drift down slowly from it.
  - *Constellation bind*: up to 5 targets; a star on each, then thin line quads
    (2 px texture) connect them one per tick (t1, t2, t3...), hold 20 ticks, break
    from the last line back.
- **Sound**: `AMETHYST_BLOCK_CHIME` (p 1.4-1.8), `BELL_RESONATE` (v 0.5),
  `BEACON_ACTIVATE` (p 1.4) for shafts, `NOTE_BLOCK_CHIME` (Holder) stepped up per
  linked star, `TOTEM_USE` only for a revive.
- **AI version to avoid**: lens flares, god-ray post shader, golden bloom,
  `END_ROD` spirals, nebula gradients with HSV rainbow shifts.

## steampunk

Brass, copper, boilers, gears, soot, Victorian machines.

- **Shapes**: steam puffs (`smoke_puff.grid` in pale ramp), gears (4-frame
  rotation drawn, 8x8 or 16x16), rivets/bolts, brass sparks, soot flakes, pressure
  gauge needles (item-model swap).
- **Frames/sizes**: steam 8x8 5 frames; gear 16x16 4 frames (one tooth step per
  frame = rotation by redraw, not by `roll`); soot 8x8 3 frames.
- **Motion**: steam bursts out fast with strong friction (0.8) then rises; jets
  are short (5-8 ticks). Gears and needles move in ratchet steps (hold 2, jump 1).
  Debris clanks: gravity 0.8 with physics.
- **Ramp hints**: brass `#3a2410 #7a5418 #c4902c #f0d070`; copper
  `#3a1a14 #8a4026 #d07a4a #f2b48a`; steam `#6a6e78 #a8aab0 #e4e2da`; soot
  `#1e1c22 #3e3a40`.
- **Light**: sparks and furnace glow full-bright; steam is world-lit (bright at
  noon, gray at night).
- **Signature effects**
  - *Steam dash*: t0 3 steam puffs blast backward (speed 0.2, friction 0.75) +
    1 vent "pssh" sprite · end 2 puffs · no trail.
  - *Gear burst* (impact): 1 gear 16x16 x2 popping out (4-frame turn, gravity
    0.7, land) + 3 brass sparks + 1 soot puff.
  - *Overpressure*: item-model swap through 4 gauge frames while charging (needle
    steps), release: 4 steam puffs + screen-edge fog overlay PNG (2 frames) for 10 ticks.
- **Sound**: `FIRE_EXTINGUISH` / `LAVA_EXTINGUISH` (p 1.2) for steam hiss,
  `PISTON_EXTEND` / `PISTON_CONTRACT` (p 0.8) for mechanisms, `CHAIN_PLACE` for
  ratchets, `ANVIL_USE` (v 0.3, p 1.5) for clanks, `GRINDSTONE_USE` for gears,
  `DISPENSER_DISPENSE` for launches.
- **AI version to avoid**: copper-tinted dust swirl, smoke shader, every effect a
  spinning gear made of particles, sepia full-screen filter.

## system

LitRPG / anime "status window" (Solo Leveling-like): the world shows UI. Crisp,
flat, square, instant.

- **Shapes**: corner brackets, thin frames, pixel-font numerals and glyphs (own
  bitmap font), `!` and `?` alert icons, reticles, small squares, horizontal
  "scan" lines that collapse.
- **Frames/sizes**: UI pieces 8x8/16x16, 2-4 frames. Panels in world are sprites
  on a quad (nine-slice drawn in the texture), not `fill()`.
- **Motion**: none of it eases. Snap in (open in 2 frames: 1-px line → full),
  hold, snap out (2 frames: full → line → gone). Numbers pop up 4-6 px over 3
  frames and stop. Nothing fades with alpha; it switches.
- **Ramp hints**: system blue `#0c1a3a #1f4a8f #4a9ae0 #d0ecff` + white text +
  one warning color (`#c22a2a` / `#f0b030`). Panel face dark navy, not black.
  Bevel the panel like a GUI sprite (`minecraft-gui-hud`).
- **Light**: full-bright (it is UI). Keep it few: one window or icon at a time.
- **Signature effects**
  - *Skill activation*: HUD (not world) banner: 2-frame open, skill name in the
    mod's bitmap font, hold 30 ticks, 2-frame close. Plus 1 in-world square burst
    at the caster (8x8 4 frames). Sound: one click + one pling.
  - *Target lock*: 4 corner-bracket sprites around the target's bounding box,
    3 frames converging (far → mid → tight) 1 tick each, hold, blink twice by
    toggling every 4 ticks on lose. Render in `RenderLivingEvent` or a render layer.
  - *Level up*: 1 vertical light-column quad (16x64 texture, 3-frame stripe) for
    20 ticks + 6 small squares rising + HUD banner "Level Up" in the bitmap font.
- **Sound**: `UI_BUTTON_CLICK` (Holder, p 1.5-1.8) for open,
  `NOTE_BLOCK_PLING` (Holder, p 1.8) for notifications, `NOTE_BLOCK_BIT` (Holder)
  for ticks, `PLAYER_LEVELUP` (v 0.6) level up, `BEACON_POWER_SELECT` (p 1.8) for
  activation, `UI_TOAST_IN` for windows.
- **AI version to avoid**: the generic AI panel (translucent black box, glowing
  1px cyan border, cyan fill bar), holographic fade-ins, typewriter text with a
  blinking cursor, hex-grid backgrounds, sine-pulsing glow.

## cozy

Farming, cooking, pets, cottages. Soft, cute, bouncy, small.

- **Shapes**: hearts, music notes, bubbles, sparkles (small 4-point), steam curls
  from food, crumbs, petals, paw prints (decal).
- **Frames/sizes**: 8x8, 4-6 frames, with squash/stretch drawn in (heart 7x6 →
  8x5 → 6x7 → pop).
- **Motion**: float up slowly (0.02-0.04) with one sideways nudge, small bounce
  (frame-drawn), pop at the end (1-2 frames of burst). Short lifetimes 10-20 ticks.
- **Ramp hints**: warm pastels with real hue shift and a darker outline shade
  (never pure white shapes with no edge): pink `#7a2a4a #d0507a #f5a0b8 #ffe0e8`,
  butter `#7a5418 #e0a838 #fbe08a`, mint `#1f5a4a #4ab08a #b8f0d4`. One ramp per
  effect.
- **Light**: sparkles full-bright, everything else world light.
- **Signature effects**
  - *Happy pop* (pet affection): 2-3 hearts float up, each with 4-frame bounce, pop
    frame at the end + 1 tiny sparkle.
  - *Meal ready*: 2 steam curls rise from the pot (8x8, 5 frames, slow), 1 sparkle
    on the item, a chime.
  - *Harvest*: 3 crumbs/leaf bits (gravity) + 1 sparkle on the dropped item +
    `ITEM_PICKUP` pitch up.
- **Sound**: `NOTE_BLOCK_CHIME` / `NOTE_BLOCK_BELL` / `NOTE_BLOCK_FLUTE` (Holder,
  p 1.2-1.8, v 0.4), `BUBBLE_COLUMN_BUBBLE_POP` for pops, `CAT_PURR` for pets,
  `BUNDLE_INSERT` for small item actions, `COMPOSTER_FILL_SUCCESS` for farm events,
  `ITEM_PICKUP` (p 1.4-1.8).
- **AI version to avoid**: rainbow sparkle ring, pastel gradient glow, `HEART`
  particles spammed by the dozen, everything pink with white outlines.

---

## Mixing styles

A mod may have one main style and one "corruption" or "boss" style (e.g. `nature`
with `eldritch` blight). Keep the second style for one faction or one late-game
set of abilities, and keep sprite size, frame rate and particle budget the same
across both so they still look like one game.
