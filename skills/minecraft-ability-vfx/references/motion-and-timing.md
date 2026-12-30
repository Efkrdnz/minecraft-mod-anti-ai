# Motion and timing

Minecraft runs game logic at 20 ticks per second and draws at whatever the
monitor does. Vanilla effects change **frame on tick boundaries** and move with
simple physics (velocity, gravity, friction). They do not ease along curves.
That is most of why they look hand-made. Keep your effects on that clock.

## Ticks vs frames

| Ticks | ms | Use it for |
|---|---|---|
| 1 | 50 | one impact frame, a flash, a hit spark frame |
| 2 | 100 | default frame hold for fast sprites (vanilla sweep ≈ 1-2 per frame) |
| 3-4 | 150-200 | anticipation hold, the "peak" frame of a burst |
| 5-8 | 250-400 | whole short particle (spark, slash, hit) |
| 10-20 | 0.5-1 s | smoke, motes, aftermath, a cast circle holding |
| 40-100 | 2-5 s | ground decals, zone markers, auras (looped frames) |

- A 6-frame sprite on a 6-tick lifetime = 1 tick per frame. On a 12-tick lifetime
  = 2 ticks per frame. `setSpriteFromAge` spreads frames evenly over `lifetime`.
- Randomize lifetime by ±1-3 ticks so a burst does not change frames in lockstep.
- Never animate from `System.currentTimeMillis()` or the render partial tick. Use
  `age` / `tickCount` / `level.getGameTime()`. Partial ticks are for interpolating
  *position* between ticks (vanilla does that for you in particles), not frames.

## Easing by frame holds

You get easing by holding frames for different numbers of ticks, not by curves.

| Feel | Holds (ticks per frame) | Example |
|---|---|---|
| Snap out (burst, explosion) | 1-1-2-3-4 | fast pop, slow break-up |
| Gather (charge, implode) | 3-2-1-1 | slow start, snaps into the release |
| Anticipation + hit | 3 · 1-1-2 | hold a wind-up frame, then fire |
| Twinkle | 2-1-2-4 | uneven so it does not tick like a metronome |
| Idle loop (aura, wisp) | 3-3-4-3 then repeat | slightly uneven loop |

Per-frame holds in a particle (works on 1.17+; `SpriteSet.get(i, n)` returns
index `i * (size-1) / n`, so passing `n = size-1` selects frame `i` exactly; check
`ParticleEngine.MutableSpriteSet#get` in your version):
```java
private static final int[] HOLDS = {1, 1, 2, 3, 4};   // lifetime = 11
private void pickFrame() {
    int t = this.age, i = 0;
    while (i < HOLDS.length - 1 && t >= HOLDS[i]) { t -= HOLDS[i]; i++; }
    this.setSprite(sprites.get(i, HOLDS.length - 1));
}
// constructor: lifetime = sum(HOLDS); pickFrame();   tick(): super.tick(); if (!removed) pickFrame();
```
For block/item/entity textures use per-frame times in `.png.mcmeta`:
```json
{ "animation": { "interpolate": false,
  "frames": [ {"index":0,"time":1}, {"index":1,"time":1}, {"index":2,"time":2}, {"index":3,"time":3} ] } }
```

## Motion rules

- **Physics, not paths.** Give a start velocity, gravity and friction
  (`this.gravity`, `this.friction` on `Particle`), then let it go. No parametric
  `cos/sin` positions, no Bezier curves, no orbiting by angle.
- **One change of mind, max.** A mote may get one new random nudge mid-life
  (e.g. at age 6), like a leaf catching wind. Not a smooth wobble every tick.
- **Fast things are short-lived**; slow things are few. Speed × lifetime should
  keep a particle within ~1-2 blocks of its spawn unless it is a projectile.
- **Size steps, not size tweens.** If a sprite must grow, either draw the growth in
  the frames (best) or change `quadSize` in 2-3 discrete steps on frame changes.
  Smoothly scaling a pixel sprite every frame shows texel swimming.
- **No spin by default.** `roll` (the screen-plane rotation field on particles)
  is fine for a leaf or a shard that tumbles, set once with a small random
  per-tick delta. A rune or slash that spins in place reads as a screensaver.
- **Stepped scrolling.** A beam or conveyor texture scrolls by whole texels per
  tick (1/16 of the texture per tick on a 16-px texture), not by smooth UV time.

## Squash and stretch in pixel art

- Draw it. A 6x6 ball becomes 8x4 on the impact frame and 5x7 on the rebound
  frame; area stays roughly equal. Never scale the quad non-uniformly at runtime.
- Use it on: projectile impact (1 squashed frame), a bouncy cozy pop (heart 7x6 →
  9x5 → 6x8 → pop), a slime-like summon. Skip it for hard materials (ice, metal).
- Smears: a fast slash or swing uses 1 smear frame (an elongated, thinner shape
  along the motion) instead of motion blur.

## Hit-stop (brief freeze), cheaply

What players feel as "impact" is a 2-3 tick pause on a strong hit. Do it without
touching the game clock:

1. On a heavy hit (crit, finisher, ground slam) only, not every hit.
2. Client: spawn the impact sprite with its first frame held 2-3 ticks
   (`HOLDS = {3, 1, 1, 2, 3}`), play the impact sound on tick 0.
3. Server: delay the knockback by the same 2-3 ticks. Store the knockback vector
   and the target on a small scheduled task (a tick counter in your own server-tick
   handler); set the target's `deltaMovement` to zero now, apply the vector later.
   Re-check the target is alive and in range before applying.
4. Optional: hold the attacker's custom swing animation on its last frame for the
   same ticks (only if you own the animation, e.g. GeckoLib or a custom model).

Never: `Thread.sleep`, changing tick rate (`/tick` / `TickRateManager` in 1.20.3+)
for a hit, slowing the whole client, or freezing other players. Keep ≤ 3 ticks; more
feels like lag in multiplayer. The heaviest hit of a fight has its own clock: `../minecraft-game-feel/references/heavy-hit.md`.

## Screen shake: limits

- Only for the player at the center of a big event (their own heavy ability, a nearby
  explosion). Not for every hit, not for casting, not for sustained effects.
- Duration ≤ 6 ticks. Amplitude ≤ 1.5° pitch/yaw at the start, dropping in steps
  (e.g. 1.5, 1.0, 1.0, 0.5, 0.5, 0). Random sign per tick, not a sine wave.
- Fall off with distance (0 beyond ~8 blocks).
- Multiply by the vanilla accessibility slider
  `Minecraft.getInstance().options.screenEffectScale().get()` (Double 0..1) and add a
  config toggle. At 0, no shake at all.
- Hook: Forge 1.20.1 / NeoForge 1.21.1 `ViewportEvent.ComputeCameraAngles`
  (`setPitch` / `setYaw` / `setRoll`). Fabric has no event: a small mixin into
  `Camera#setup` (Yarn `Camera#update`).

## Camera rules

- Never take the camera: no forced turning, no auto-aim snaps, no cinematic
  letterbox, no third-person switch for an ability.
- FOV: only small changes in the vanilla bow-pull pattern (≤ ~10%), scaled by
  `options.fovEffectScale()`. Forge/NeoForge: `ComputeFovModifierEvent`
  (Forge 1.20.1 and NeoForge 1.21.1 also have `ViewportEvent.ComputeFov`); pick the one that fits.
- No tint over the whole screen on every cast. A full-screen overlay PNG is for
  states (frozen, cursed, burning), shown while the state lasts.
- Respect the particle setting: decorative particles go through normal
  `addParticle` / `sendParticles` with `force = false`, so "Decreased/Minimal"
  thins them. Gameplay-critical visuals (an AoE warning) must not depend on
  particles at all: use a decal entity or client render from synced data.
