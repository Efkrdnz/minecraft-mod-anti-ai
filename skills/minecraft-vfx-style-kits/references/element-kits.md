# Element kits

Six elements. Each one is a palette, a motion rule and a sprite set. Layer an
element on a style kit (`style-kits.md`): the style gives the shapes, the element
gives color and motion. "Rustic lightning" = blocky sparks with lightning motion;
"arcane ice" = glyph strokes in the frost ramp.

**FB** = full-bright, **WL** = world-lit. Sound names are Mojang-mapped
`SoundEvents`; check each in your version.

The one rule that separates elements: **motion**. Recolor a fire sprite blue and it
is still fire, because it rises and licks. Ice falls and shatters. Lightning
teleports between shapes. Void pulls in. Holy radiates and hangs. Blood drips and
stains.

---

## Fire

```
Palette: #4a120c #a3301a #e86a1e #ffc24a #fff4cc   (white-yellow core 2-3 px max)
Soul/blue variant: #0e1e3a #1f4a8a #3aa0d8 #9ff0f0 #f0fff8
Motion: rises (gravity -0.005 to -0.02), leans with small random vx, gutters out
Light: FB
```

| Sprite | Size | Frames | Holds |
|---|---|---|---|
| `fire_lick` (`examples/particles/fire_lick.grid`) | 8x8 | 6 | 2,2,3,2,2,3 |
| `ember` (`../minecraft-pixel-art/examples/ember.grid`) | 8x8 | 4 | 2,2,3,4 |
| `fire_burst` (lopsided, flame tongues on top, smoke shoulders) | 16x16 | 6 | 1,1,2,2,3,3 |
| `char_smoke` (dark, lumpy) | 8x8 | 5 | 3,3,3,4,4 |

- **Cast**: 1 `ember` rises off the hand every 3 ticks; on release, 2 `fire_lick`.
- **Travel**: fireball = 16x16 item-style sprite with a 4-frame flicker; trail 1 `ember`
  per tick, no velocity, rises on its own.
- **Impact**: 1 `fire_burst` + 6 `ember` (speed 0.1, spread 0.3) + 2-3 `char_smoke`.
  Real fire blocks if the ability sets things alight.
- **Aftermath**: on a burning target, 1 `fire_lick` every 2 ticks on its hitbox
  (random point), 1 `char_smoke` every 5.
- **Sound**: `BLAZE_SHOOT` 0.8-1.0 (cast), `FIRECHARGE_USE` 1.0 (travel start),
  `GENERIC_EXPLODE` vol 0.4 pitch 1.3 or `FIRE_EXTINGUISH` 0.8 (impact), `FIRE_AMBIENT` (burning).
- **Budget**: impact ≤ 12, burning ≤ 1/tick.
- **Avoid**: `FLAME` x200 in a sphere, orange→red HSV lerp, a bloom glow sphere.

## Ice

```
Palette: #14213d #23498a #4a8fd4 #9fd2f2 #f2fbff   (navy darks, near-white facets)
Motion: falls (gravity 0.04-0.08), no drift, shatters on contact, settles
Light: WL (ice reflects, it doesn't glow; a 1-px glint frame is enough)
```

| Sprite | Size | Frames | Holds |
|---|---|---|---|
| `ice_shard` (`examples/particles/ice_shard.grid`) | 8x8 | 4 | 2,1,2,3 |
| `snowflake` (`../minecraft-ability-vfx/examples/particles/snowflake.grid`) | 8x8 | 3 | 4 each |
| `frost_burst` (spiky, flat bottom, facets) | 16x16 | 4 | 1,2,3,4 |
| `frost_patch` (ground decal, crystals at edges) | 16x16 | 3 | 2,2, hold 60 |

- **Cast**: the air gets cold: 1 `snowflake` every 4 ticks falling near the hand,
  the item gets a 2-frame frost texture (`.png.mcmeta`).
- **Travel**: icicle projectile = item sprite pointing along velocity (a few fixed
  rotations); trail 1 `snowflake` every 3 ticks.
- **Impact**: 1 `frost_burst` + 5-7 `ice_shard` (speed 0.12, gravity 0.06,
  `hasPhysics = true` so they hit the ground) + `frost_patch` decal.
- **Aftermath**: target gets vanilla freezing (`setTicksFrozen`) which already draws
  the powder-snow overlay for players. Decal holds 3 s and steps out in 2 frames.
- **Sound**: `GLASS_BREAK` 1.4 vol 0.5 (shatter), `AMETHYST_BLOCK_BREAK` 1.6,
  `POWDER_SNOW_BREAK` 0.8, `PLAYER_HURT_FREEZE` 1.0.
- **Budget**: impact ≤ 12, lifetime shards 8-14, flakes 20-30.
- **Avoid**: pale cyan `DUST` cloud, `SNOWFLAKE` particle sphere, a translucent blue
  glow shader on the target.

## Lightning

```
Palette: #24245e #4f6fd0 #a8dcff #fbfbe8   (or yellow: #3a2a0a #b88a1a #ffe060 #fffbe0)
Motion: none. It teleports: swaps between 2-3 drawn shapes every 1-2 ticks, then gone
Light: FB
```

| Sprite | Size | Frames | Holds |
|---|---|---|---|
| `lightning_fork` (`examples/particles/lightning_fork.grid`) | 16x16 | 3 | 1,1,2 |
| `arc_spark` (3-5 px zig-zag) | 8x8 | 3 | 1,1,2 |
| `bolt_strip` (beam texture for a quad from A to B) | 16x64 | 3 | 1 each |
| `scorch` (ground decal, dark, a few bright pixels) | 16x16 | 2 | 2, hold 40 |

- **Cast**: 1 `arc_spark` jumps between two random points on the hand/weapon
  every 2-3 ticks (spawn at random points, don't move it).
- **Travel**: chain lightning = a `bolt_strip` textured quad from A to B for 4-6
  ticks swapping texture every tick or two; a few `arc_spark` at the endpoints.
  Don't build bolts from particles every 0.1 block.
- **Impact**: 1 `lightning_fork` + 4-6 `arc_spark` + `scorch` decal. For a real strike,
  use vanilla `LightningBolt` entity (`setVisualOnly(true)` if no damage wanted); it
  already looks right.
- **Aftermath**: 1-2 `arc_spark` on the target every 4 ticks for 20 ticks (static).
- **Sound**: `LIGHTNING_BOLT_THUNDER` vol 0.3 pitch 1.4 (small), `TRIDENT_THUNDER`
  vol 0.4, `BEEHIVE_WORK` 2.0 / custom crackle for sustained arcs.
- **Budget**: impact ≤ 10, arcs live 2-4 ticks.
- **Avoid**: `ELECTRIC_SPARK` x100 along a straight line, smoothly moving glowing
  balls, a blue bloom shader.

## Void / shadow

```
Palette: #120a1e #2b1245 #4f2380 #8a4fc4 #e0c2ff   (mostly darks, pale rim on ONE side)
Motion: pulls in (velocity toward a point, friction 0.7), sinks slowly, tears open/closed
Light: FB for rims/tears, WL for smoke-like shadow
```

| Sprite | Size | Frames | Holds |
|---|---|---|---|
| `void_tear` (`examples/particles/void_tear.grid`) | 8x8 | 5 | 2,2,4,2,3 |
| `void_wisp` (`minecraft-ability-vfx` recipe) | 8x8 | 5 | 3 each |
| `rift` (a 16x16 tear with a pale rim, opens 3 frames, holds) | 16x16 | 5 | 1,2,3,hold,2 |
| `shadow_smear` (low, flat, creeping) | 16x8 | 4 | 3 each |

- **Cast**: 3-4 `void_wisp` spawn 1-1.5 blocks out and move **in** to the hand (velocity
  toward it, friction 0.8, lifetime 8-10). The pull is the signature.
- **Travel**: teleport/blink: 1 `rift` at the start, 1 at the end, nothing between.
  Projectile: dark 16x16 sprite with a 2-frame pale rim flicker, trail 1
  `shadow_smear` every 2 ticks, sinking.
- **Impact**: 1 `rift` + 3 `void_tear` at random points on the target + 2-3 wisps pulled in.
- **Aftermath**: `shadow_smear` on the ground 20-40 ticks, creeping slowly (vx/vz 0.005).
- **Sound**: `ENDERMAN_TELEPORT` 0.6, `PORTAL_TRIGGER` vol 0.2 pitch 1.8,
  `CHORUS_FRUIT_TELEPORT` 0.7, `SOUL_ESCAPE` 0.5.
- **Budget**: ≤ 12 per event. Dark sprites need the pale rim or they vanish at night.
- **Avoid**: purple `PORTAL`/`REVERSE_PORTAL` spam, a black sphere, a "darkness"
  post shader. Darkness is vanilla's `MobEffects.DARKNESS` if you need it.

## Holy / light

```
Palette: #7a4a12 #d99a2a #f5d35a #fff3b0 #fffef2   (warm gold; darks are amber, not grey)
Motion: hangs and radiates: almost no velocity, slow rise (gravity -0.002), long holds
Light: FB
```

| Sprite | Size | Frames | Holds |
|---|---|---|---|
| `holy_glint` (`examples/particles/holy_glint.grid`) | 8x8 | 4 | 2,3,3,4 |
| `light_shaft` (vertical beam texture, quad from sky to ground) | 16x64 | 3 | 2 each, loop |
| `feather` (small, falls and sways via `roll` steps) | 8x8 | 3 | 4 each |
| `heal_plus` (`minecraft-ability-vfx` recipe) | 8x8 | 3 | 3 each |

- **Cast**: 1 `holy_glint` above the head every 4 ticks; a hand raised is enough.
- **Travel**: holy is rarely a projectile. Smite = `light_shaft` quad from 8 blocks
  above the target down to it, 3 frames, lives 10 ticks.
- **Impact**: 1 `holy_glint` hero size (quadSize 0.6) + 4-6 small `holy_glint` hanging
  around the target (speed 0.01). Heals use `heal_plus` rising instead.
- **Aftermath**: 2-3 `feather` falling slowly, 30-50 ticks. Or nothing: light ends clean.
- **Sound**: `BEACON_ACTIVATE` 1.6 vol 0.4, `AMETHYST_BLOCK_CHIME` 1.8,
  `BELL_RESONATE` 1.2 (big), `TOTEM_USE` vol 0.2 pitch 1.8 (very big only).
- **Budget**: ≤ 12 per event, lifetime 15-50.
- **Avoid**: white `END_ROD` columns, a perfect golden halo ring of particles above
  the head, a lens-flare/bloom shader, pure #ffffff everywhere.

## Blood

```
Palette: #2a0610 #5e0c1c #9c1428 #d0283a #f08a8a   (dark wine shadows, 1 pink highlight)
Motion: drips (gravity 0.06-0.1), squashes on landing, leaves a stain
Light: WL always (blood never glows; FB blood looks like paint)
```

| Sprite | Size | Frames | Holds |
|---|---|---|---|
| `blood_drop` (`examples/particles/blood_drop.grid`) | 8x8 | 5 | 2,2,1,3,6 |
| `blood_spray` (directional, 3-4 droplets in a fan) | 16x16 | 4 | 1,1,2,3 |
| `stain` (ground decal, irregular) | 16x16 | 2 | 2, hold 100 |
| `blood_thread` (thin stream for blood-magic whips) | 16x16 | 4 | 2 each |

- **Cast** (blood magic): 2-3 `blood_drop` fall from the caster's hand, then the
  drops *rise* back up (gravity -0.03) as the spell takes them. Reversed gravity is
  the signature of blood magic.
- **Travel**: blood whip/lance = textured quad strip with `blood_thread`; blood ball
  = 8x8 sprite, trail 1 `blood_drop` every 2 ticks falling off it.
- **Impact**: 1 `blood_spray` facing away from the attacker (options carry yaw, see
  `loader-particles.md`) + 3-4 `blood_drop` + `stain` decal.
- **Aftermath**: stain holds 5 s and steps out. Add a config toggle "blood
  effects" (some players and servers want them off); fall back to vanilla
  `DAMAGE_INDICATOR`.
- **Sound**: `HONEY_BLOCK_SLIDE` 0.6 (wet), `SLIME_SQUISH_SMALL` 0.8,
  `PLAYER_HURT_SWEET_BERRY_BUSH` 1.0, `WARDEN_HEARTBEAT` 1.2 for blood-magic cast.
- **Budget**: ≤ 10 per hit. Never on every hit of a fast weapon: crits and finishers only.
- **Avoid**: red `DUST` cloud, red full-bright "glowing" blood, gore screen overlay
  on every hit.
