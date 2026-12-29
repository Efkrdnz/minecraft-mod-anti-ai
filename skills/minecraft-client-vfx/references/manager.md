# Playing effects on the client

How an ability's visuals start, run, end and stay cheap. The other files make the picture; this one
decides who draws it, when, and what happens when the player leaves, dies, joins late or turns on a shader pack.

Read first: `minecraft-ability-vfx` (rules, frame counts) and its `motion-and-timing.md`.

## 1. Do you need this at all?

Take the first line that fits.

| The effect is | Use | Why |
|---|---|---|
| dust, sparks, a hit puff, nothing shared | vanilla particle, `ServerLevel.sendParticles` or `Level.addParticle` | one packet, one sprite sheet, respects the particle setting by itself |
| one drawn animation at one spot | one custom particle with a `SpriteSet` | still no packet and no renderer of your own |
| something players hit, dodge or stand in for seconds | a small entity with a renderer | position, late joiners and saving come for free |
| tied to a block | block entity renderer | the same, and the chunk carries it |
| part of an entity's body or armor | render layer (`minecraft-shader-vfx` (its `model.md`)) | follows the pose |
| a beam, trail, slash, ground mark, own shader, exact start tick, same shape for everyone | **the effect manager in `java/`** | needs a seed, a timeline and quads |

A free quad for something that decides damage is a mistake: the server cannot see it. Let an entity or plain server
code own the zone, and let the effect only show it.

## 2. Split the work

| Server decides | Client decides |
|---|---|
| that it happens, damage, targets | every quad, colour, frame and particle |
| place or entity, direction | first or third person version |
| start tick, kind, one seed | detail level, budget, shader or fallback |
| who is told (range) | when to drop it because nobody can see it |

The packet is about 40 bytes and is sent **once**. If you are about to send a second packet to move the effect, put it
on an entity id instead. If you are about to send colour or size, make another kind.

Never let the client report back that an effect hit something.

## 3. The packet

`key, kind, startTick, seed, ownerId, position, yaw, pitch` (`java/both-sides/VfxStart.java`).

- **key**: stops an effect, and makes a second start harmless.
- **seed**: the only source of randomness for the shape. `Math.random()` or `level.random` on the client gives every player
  a different crack. Decoration such as sparks may be random.
- **startTick**: server game time. The client turns it into an age once, on arrival, and then counts its own ticks.
  Reading game time every frame makes the effect hop whenever the server corrects the clock.
- **ownerId** with a position beside it, for a client that does not know the entity.

Short hits always begin at frame 0, even when the packet is late: a hit that starts at frame 3 has lost its punch.
Long effects join in the middle. That is the `seek` flag in `VfxKind`.

Details per loader, late joiners and dimension changes: `references/network-and-sync.md`.

## 4. The manager

Copy the Java in `java/`. It is complete:

| Folder | For |
|---|---|
| `common` | timing, budget, quad shapes, decal patches. No Minecraft classes |
| `both-sides` | kinds, packets, `ServerVfx` |
| `client` | client only: `VfxManager`, `VfxEffect`, `ShaderPacks`, render types, block scanner and the example effects |
| `mc-1.20.1` or `mc-1.21.1` | the few lines that differ by version |
| `forge-1.20.1`, `neoforge-1.21.1`, `fabric-1.21.1` | network, tick and render hooks |

On the server:

```java
ServerVfx.play(level, VfxKind.CUT_MARK, target.getEyePosition(), player.getYRot(), 0);
int key = ServerVfx.attach(player, VfxKind.EMBER_AURA);
ServerVfx.stop(key, true);              // true = play the closing frames
```

To add an effect: one line in `VfxKind`, one class that extends `VfxEffect`, one line in `VfxEffects`. The class says how many
quads it may use, how far it reaches, and writes corners in `emit`. It must not set render state, end a batch or
start its own timer.

The examples show the three cases:

- `CutMark`: a hit with a drawn sheet and a vanilla render type. **Start here.** Most effects need nothing more.
- `EmberAura`: follows an entity, loops until stopped, thins out with distance and settings.
- `GroundSlam`: two effects under one key, a crack that lies on uneven ground and a broken dust ring.
- `ClawScar` in `minecraft-shader-vfx`: own core shader with a drawn sheet as fallback.

Effects that keep a list of their own, because one draw call holds quads of many of them, implement `VfxBatch` and are added
once with `VfxManager.add(...)`. The attack, afterimage and zone code of `minecraft-shader-vfx` does that.

An effect made of several looks (ground crack, dust, core) is several `VfxEffect` objects under one key. Each has one
render type, so each can share a draw call with its neighbours.

## 5. Two clocks

| | Whole ticks (`age`) | Partial tick |
|---|---|---|
| Use for | frame, shape, piece count, erosion step, light | the position of the anchor, nothing else |
| Looks | stepped, like vanilla sprites | smooth, like vanilla entities |

A flame that steps every 3 ticks but glides with its owner looks right. One that also steps its position looks like lag, and
one that also blends its frames looks like another game. More in `references/timing-and-anchors.md`.

## 6. Shader packs

With an Iris or Oculus pack on, a mod's own core shader draws **nothing** in the world and logs nothing (area
`minecraft-shader-vfx` (its `pipeline.md`), read from their source). So a render type with your own shader is only half an effect. `VfxEffect` takes two
types, own and fallback, and the manager picks one every frame, so an effect that is already running survives the player
switching a pack. Use the one shared check, `ShaderPacks.active()` from `minecraft-shader-vfx` (its `pipeline.md`).

Give both paths the same place, size, life and palette. Only the way it breaks up may differ.

## 7. Limits

Start with these, measure, then change them. They are this guide's numbers, not Minecraft's.

- 1 to 60 quads per effect, 2048 quads for all effects together
- full detail to 24 blocks, fewer pieces to 48, one or two beyond that
- told within 48 blocks for a hit, 64 for a zone or aura
- nothing allocated in proportion to pixels or particles per frame; light and collision looked up per tick, never per frame
- large see-through quads near the camera cost more than hundreds of small cutout ones

Why, and how to measure: `references/performance.md`.

## 8. Library or own code?

Own code when the mod has fewer than about ten effects, when they are drawn sheets on quads, or when players should not
have to install more. A library when many effects are authored in an editor, or by someone who does not write Java. For
the pixel look, ParticleStorm and Photon 2 fit best, each with a catch. Table, licences and shader-pack behaviour:
`references/libraries.md`.

## 9. Before you call it done

1. Two clients: does the shape match on both?
2. Start a dedicated server: does it boot? A client class in shared code only fails there.
3. Join while the aura runs. Walk out of range and back. Relog. Change dimension.
4. Kill the owner. Make the owner invisible.
5. First person, third person, spectator.
6. Pause in single player. From 1.20.3, `/tick freeze`.
7. Particles on Minimal: decoration gone, warnings still there?
8. No pack, a pack, and switch while it plays.
9. Look at it from 5, 30 and 60 blocks, and past the edge of the screen.
10. Twenty at once: frame time before and after.
