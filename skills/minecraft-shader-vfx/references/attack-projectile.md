# Projectile with trail

**Reads as** a thing with weight that sheds bits of itself. Preview: `preview/scene_projectile.gif`.

| Layer | Quad | What |
|---|---|---|
| Body | billboard on the entity, 20x16 texels, x along the flight | `orb_core` |
| Trail | ribbon through the positions of the last ticks, 10 texels wide | `trail` |
| Bits | one 8x8 sprite particle every 2-3 ticks, with gravity | from `minecraft-ability-vfx` |
| End | 40x40 star at the hit, x along the flight | `impact_burst` |

It is a real entity for movement and hits, but it draws itself through `ProjectileVisual.follow(entity, row, seed)`,
called once when the entity joins the client level. Give the entity `NoopRenderer`. That way the trail can outlive it.
The star is an `AttackFx` from the hit packet.

**Body**: `RedrawTicks` 2. The outline is seven uneven lobes, half fixed by the seed and half new per
pose, so it boils without changing character. `age` = ticks modulo 12: six poses, then again.
**Trail**: `Drift` 8. The vertex data means something else here:

- UV0.x = blocks travelled since launch x 16, so marks stay where they were made while the head flies on.
- UV1.x = the head's own count. `life` = trail length in texels, 40 to 80. `age` = 0 in flight.
- Use the interpolated head position as the newest point, and store one point per client tick.
  `ProjectileVisual` does this and hands the points to `AttackGeometry.trail`.
- After the hit keep the ribbon alive for 6 ticks without a body and count `age` up: the trail burns off
  towards the hit instead of vanishing.

| Tick | Server | Client |
|---|---|---|
| -3 to -1 | wind-up | the core grows in the hand: 12x10, then 20x16 texels |
| 0 | spawns the entity (vanilla spawn packet) | launch sound, body appears one block out |
| flight | moves at 0.6 to 1.2 blocks per tick | ribbon grows to its full length in the first 4 ticks |
| hit | damage, removes the entity, sends the hit packet with position and direction | star, trail burns off for 6 ticks |

**Breaks the symmetry**: the mass sits forward, the hot spot is up and in front of the middle, the tail
hangs to one side, the two edges of the ribbon step at 5 and 8 texels.
**Ramp**: `ember`, `void`, `tide`. The rim column keeps the body readable on snow and sand.
**Sound**: `BLAZE_SHOOT` or `EVOKER_CAST_SPELL` at launch. No flight loop for small shots.
**Fallback**: built into `ProjectileVisual`: `orb_core_<row>.png` for the body, `trail_<row>.png` for the last 60 texels.
**Sprite is better** for anything with a shape: an arrow, a card, a skull, a crescent. Keep the ribbon,
draw the body. For homing shots that turn hard, drop the ribbon too: its texels shear in tight curves.
Use a trail of sprite particles there.
