# Movement abilities: dash, blink, leap, slam

## Who moves the player

Player movement is **client-authoritative**: the client simulates its own player
and sends positions; the server checks them. Consequences:
- A dash must start on the **caster's client** (set velocity on the
  `LocalPlayer`), or it arrives one round trip late and feels like lag.
- The server still decides if the dash is allowed (cooldown, stun, resources) and
  handles fall distance, damage on contact and what others see.
- Server-set velocity on a `ServerPlayer` only reaches the client with
  `hurtMarked = true`, and arrives after ping. Use it for knockback from others,
  not for your own dash.

Speeds for reference: walk 0.216 b/t, sprint ~0.28 b/t, sprint-jump ~0.35 b/t,
elytra up to ~1.5-2 b/t. Ground friction multiplies horizontal velocity by
~0.546 per tick (0.6 × 0.91), air by 0.91.

## Dash (ground or air)

```
tick 0      press → client: lean pose, whoosh sound, request packet
tick 1-4    action: client sets horizontal velocity to dir * 1.0 each tick (Y kept)
tick 5-9    recovery: velocity released to friction (natural slide), no new dash
server      on request: check cooldown → start cooldown → resetFallDistance()
            → broadcast anim to trackers → contact damage on action ticks if any
```

- **Direction from movement input**, not only from the camera: read
  `player.input.forwardImpulse` / `leftImpulse` (Yarn `input.movementForward` /
  `movementSideways`), rotate by yaw. No input → dash forward along the look yaw.
  Zero the pitch for a ground dash so looking down does not drive you into the floor.
- **Hold velocity only for the action ticks (3-5)**, then let friction take it.
  That slide-out is the recovery the eye reads. Knockback is different (one impulse).
- **Collisions come free** when you move by velocity: `LivingEntity#travel` /
  `Entity#move` stop you at walls. You stop at a 1-block step though; to hop
  steps during a dash, add a temporary step height modifier for the action ticks
  (1.20.5+ vanilla `Attributes.STEP_HEIGHT`; Forge 1.20.1 `ForgeMod.STEP_HEIGHT_ADDITION`,
  check your version), and remove it afterwards.
- **Fall damage**: call `resetFallDistance()` (Yarn `onLanding()`) on the server
  at dash start and every tick of the action, and once more at the end. An air dash
  then does not add to the fall, but a dash off a cliff still lets the drop after
  it hurt. Do not give blanket fall immunity.
- **FOV**: +5-8% for the action ticks (scaled by `fovEffectScale`), back over 3
  ticks. No camera shake for a dash.
- **Contact damage** (dash-through slash): server checks an AABB swept along the
  path each action tick, each target hit once per dash.

## Blink (short teleport)

Teleports are fine when they are readable and safe:
1. Wind-up 4-8 ticks with a pose and a gather sprite at the destination, so others
   can see where you will appear.
2. On the server: raycast from the eye with
   `level.clip(new ClipContext(eye, eye.add(look.scale(range)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player))`
   (Yarn `world.raycast(new RaycastContext(...))`), step back 0.5 blocks from the hit.
3. Find a place the player fits:
   `level.noCollision(player, player.getBoundingBox().move(target.subtract(player.position())))`
   (Yarn `isSpaceEmpty`). If not, step back along the ray up to 3 times, then fail
   with the denied cue and **no cooldown**.
4. Snap down to ground within 2 blocks so the player does not take fall damage
   from a mid-air arrival, or `resetFallDistance()`.
5. `player.teleportTo(x, y, z)` (server). Departure and arrival sprites, one sound
   at each point.
Never `setPos` on the client alone; never blink through a wall the ray hit.

## Leap and ground slam

- Leap: wind-up crouch 4-6 ticks, then one upward + forward impulse on the
  client (Y 0.6-0.9, horizontal 0.6-1.0). Gravity draws the arc. Reset fall
  distance at leap start on the server.
- Slam: either the end of a leap or a fast drop (`velocity.y = -1.5` for the action).
  Server detects landing (`onGround()` turns true while the slam flag is set),
  then on that tick: radial damage + knockback, impact sprites, sound, camera dip,
  hit-stop. Reset fall distance **before** vanilla applies fall damage: Forge /
  NeoForge cancel `LivingFallEvent` while the slam flag is set; Fabric reset
  `fallDistance` each tick while the flag is set.
- Time out the slam flag (e.g. 60 ticks) so a slam that never lands does not
  leave the player immune forever.

## Server checks that kick or rubber-band players

- "Moved too quickly": a movement packet far beyond the server's expected
  velocity (roughly > 10 blocks in one packet outside elytra). Dashes at ≤ 1.5 b/t
  never come close; big single-tick launches can. Split launches over ticks.
- "Moved wrongly": client and server disagree about collision. Rare with
  velocity-based moves; common with client-side `setPos`.
- Floating: a player in the air for more than 80 ticks without flight allowed is
  kicked on servers with `allow-flight=false`. Hover abilities longer than ~3 s
  must keep the player sinking, or grant `mayfly` for the duration (and take it
  back), or apply levitation-style motion.
- Anti-cheat plugins on hybrid servers are stricter; keep dashes short and
  velocity-based and they usually pass.

## Mobs

Mob dashes and leaps run on the server (mobs are server-authoritative): set
`deltaMovement` on the action tick, the client interpolates. Same three phases,
same "one impulse" rule, and sync a wind-up flag so players see it coming.
