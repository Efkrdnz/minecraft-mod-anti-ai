# A heavy hit, on one clock

For the hit that is meant to be the heaviest thing in the fight: a crit, the end of a combo, a finisher. Everything below is
sixteen known tricks. Each is easy alone. Put on the same tick they hide each other, so the order is the work.

Code: `examples/HeavyBlow.java` (server) and `examples/HeavyClock.java` (client). Both are cut down from a test mod in which the whole
thing was filmed on NeoForge 1.21.1 and Forge 1.20.1. The cut-down files themselves ran tick by tick on stand-in classes (hit, miss, pause), not in the game. Screen passes:
`../minecraft-shader-vfx/references/screen-heavy-hit.md`. Pictures from the game: `../minecraft-shader-vfx/preview/heavy_hit.png`.

## The clock

`t` counts from the click, `u` from the contact.

| Ticks | What | Whose |
|---|---|---|
| t 0 to 6 | **anticipation**: blade over the shoulder, body turns away 40° and leans back. Quick at first, then it creeps. Walking at 35 percent, view narrows by 8 percent | all see it |
| t 5 to 8 | **silence**, only when something stands in the way | attacker |
| t 6 to 8 | **the cut**, slow for a moment, then it snaps (**speed ramp**). 5 or 6 thinner, darker copies of the blade behind it (**smear**) | all |
| u 0 | contact on a whole tick. Damage, crack and thud | server, all |
| u 0 to 3 | **freeze frame** with two **high-contrast pages**, 1.5 ticks each | attacker |
| u 0 to 6 | **hit-stop**: neither fighter moves. Target squashed to 0.62 the way it is hit | server and clients |
| u 3 | the picture is live again. **Shake**, **FOV kick**, **radial blur**, **colour split** and **shockwave** all start here, at full strength | attacker |
| u 6 | release: one push, target leans back 36° and **stretches**, blade goes past the hit (**follow-through**) | server, all |
| u 6 to 20 | **secondary motion**: head, arms, the point of the blade and chips of the ground arrive late and swing on | all |

The sixteenth is **layered sound**: see below.

## What mattered most in the film

1. **Nothing starts under the still picture.** Shake, blur and ring that begin at the contact are over before anyone can see them.
2. **The first live tick is the strongest.** Full value at once, then less in uneven steps. Anything that eases in feels soft.
3. **It belongs to few hits.** In the test mod: crit, claw and the last of four swings. If every hit does this, none is heavy, and it costs 14 ticks.

## Three words that are easily taken for one

| | Holds | For whom | How in Minecraft |
|---|---|---|---|
| **Hit-stop** | the two fighters | everybody sees it | server: target's movement to zero every tick, push saved for the end. Attacker's client: walking input 0, pose held |
| **Freeze frame** | the picture | only the attacker's screen | copy the frame once, show the copy again |
| **Speed ramp** | nothing. It bends the time inside one swing | everybody sees it | a curve in the pose, no clock is changed |

None of them may touch the server's tick rate, `Timer` or `TickRateManager`. Others play on.

## Limits, and why these numbers are larger than elsewhere

This page is the exception to three rules of this skill, for this kind of hit only:

| Rule elsewhere | Here | Why it holds |
|---|---|---|
| hit-stop at most 3 ticks | 6 ticks, 3 of them behind the pages | seen live it is 3 |
| camera at most 1.5° | 3.6° on the first tick, then 2.4, 1.8, 1.1, 0.7, 0.4, 0.2, each the other way | along the blade's way, not random, and scaled by Distortion Effects |
| FOV at most 10 percent | 16 percent in, 20 out, back in 11 ticks | scaled by FOV Effects |

Rules that stay: damage on the server on the cut, nothing for bystanders but the bodies and the sound, every slider at 0 means nothing
moves, at most one flash per second and none with Hide Lightning Flashes. In PvP think twice: the target cannot act for 6 ticks,
and a third player gets a free hit. Not tried with two players.

## Wiring

| | Forge 1.20.1, NeoForge 1.21.1 |
|---|---|
| server | `HeavyBlow.say` sends two packets, `HeavyBlow.tick()` at the end of the server tick |
| packets on the client | `HeavyClock.windUp(attackerId, seed)`, `HeavyClock.hit(attackerId, targetId, at, way)` |
| clock | `HeavyClock.frame(partialTick)` at the start of a frame, `HeavyClock.tick()` at the end of the client tick |
| camera | `ViewportEvent.ComputeCameraAngles`: add the three angles of `HeavyClock.camera` |
| FOV | `ViewportEvent.ComputeFov`: times `HeavyClock.fov()`, only if `usedConfiguredFov()`, or the hand jumps too |
| walking | `MovementInputUpdateEvent`: both impulses times `HeavyClock.walk()`, at 0 also `jumping = false` |
| hand | `RenderHandEvent`: draw the item yourself with the pose below and cancel the event |
| bodies | `RenderLivingEvent.Pre` and `Post`: push the pose stack, turn, lean and scale, pop |
| sounds | `HeavyClock.sounds = name -> yourEvent` |

Fabric has no event for camera, FOV and hand: mixins, `networking-and-sync.md` names the places. Not tried.

The attacker's client starts on the server's packet too, not on the click. So the contact comes exactly 8 ticks after the
wind-up for everyone, and the ping only delays the whole blow. If the hit packet is more than 1.5 ticks late, the swing goes on as a miss.

## Poses

`HeavyClock` has the curves: `woundUp(t)`, `cut(t)`, `overshoot(v)`, `settle`, `loose`. All drawing only, hitboxes stay.

| | Wound up | In the hit | Released |
|---|---|---|---|
| attacker, turn | 40° away | 24° into it | 46° past it |
| attacker, lean | 13° back | 17° forward | 12° forward |
| attacker, step | 0.14 back | 0.30 forward | 0.12 more |
| blade in the first person, along and across | 1, 1 | 0.84, 1.2 | up to 1.45 long and thin, then rest |
| target, lean | 0 | 5° | 36° back, then swings out: `cos` with a fade of 4 ticks |
| target, along the hit and tall | 1, 1 | 0.62, 0.8 | up to 1.6, 1.2, then rest |
| target, shift | 0 | 0.055 and -0.035 blocks, by turns | 0.42 away |
| loose parts | | 0.12 late | what the body did 2.2 ticks ago, plus a swing that dies. Not the same on both arms |

## Chips that fly

`ParticleTypes.BLOCK` ignores the speed it is given. Through `level.addParticle` or `sendParticles` the chips always leave slowly, with a
little hop, and look as if they fell straight down. To throw them the way of the blade:

```java
Particle chip = mc.particleEngine.createParticle(new BlockParticleOption(ParticleTypes.BLOCK, ground), x, y, z, 0, 0, 0);
if (chip != null) chip.setParticleSpeed(vx, vy, vz);
```

Give most of them little speed and a few much: `0.04 + 0.34 * r * r` blocks per tick with two random numbers. It asks the engine directly, so
the count is yours to keep small: 7 at the contact, 16 at the release, 5 on each of the next two ticks.

## Sound

| Tick | Layer | Volume |
|---|---|---|
| t 0 | gather: cloth and leather, very short tail | 0.7 |
| t 5, or t 2 before a hit | swing | 0.8 |
| t 5 to 8 | silence | |
| u 0 | crack (transient) and body (thud) on the same tick | 1 |
| u 1 | ring, what the blade is made of | 0.6 |
| u 6 | debris | 0.6 |

Every client plays them by itself from the packets, so they sit on the tick of the picture. Three takes each, one pitch per blow and
layer, plus or minus 6 percent. How the silence is made: `../minecraft-sound-design/references/audio-production.md`.
