# Timing and anchors

Code: `java/common/VfxTiming.java`, `java/client/VfxEffect.java`.

## Age

```
on arrival    age = clientGameTime - startTick     (once, limited)
every tick    age = age + 1                        (not while paused or frozen)
every frame   frame = lookup(age, holds)
```

- **Paused**: single player stops ticking the level, but the client tick event still fires. Ask `Minecraft.isPaused()`.
- **`/tick freeze`** (1.20.3 and later): ask `level.tickRateManager().runsNormally()`. 1.20.1 has neither the command nor the method.
- **Late start**: short hits from frame 0, dropped when older than 40 ticks. Long ones in the middle, dropped when already over.
- **Start ahead**: the server may name a start tick a little in the future. The effect waits with a negative age. Useful when a
  wind-up on one player and an impact on another must land on the same tick.

Do not time effects with `System.currentTimeMillis()`: it runs on while the game is paused. Do not use the shader's `GameTime`
either: it is one smooth value for the whole world and does not know when this effect began.

## Uneven holds

`int[] HOLDS = {1, 1, 2, 4}` holds four frames for 1, 1, 2 and 4 ticks. Fast in, slow out, without a curve. For loops, give each
piece its own offset (`frameLooped(age, i * 5, HOLDS)`), or all flames flicker together.

An own shader gets the same thing: send the **step**, `age / 2`, never `age + partialTick`. Send it in the vertices
(the vertex colour: `r` time, `g` seed), not as a uniform. A uniform is one value for the whole draw call, so ten scars of different ages
would need ten draw calls.

## Partial tick

Position only: `entity.getPosition(partialTick)`. For a direction, turn the old and new angle with `Mth.rotLerp`.

| Source | 1.20.1 | 1.21.1 |
|---|---|---|
| Forge, NeoForge stage event | `event.getPartialTick()` is a `float` | returns a `DeltaTracker`: `.getGameTimeDeltaPartialTick(false)` |
| Fabric | `context.tickDelta()` | `context.tickCounter().getGameTimeDeltaPartialTick(false)` |

`false` should stand still under `/tick freeze`. Players keep moving in a frozen world, so an effect on a player may jump there; pass
`true` for that one (both: verify in game).

## Following an entity

1. Look it up by network id. It may not be there yet: wait a few ticks.
2. Take its position each tick for distance checks, and with the partial tick each frame for drawing.
3. It dies or leaves: keep the last position and play the closing frames there. Do not vanish mid-frame, do not chase a new entity.
4. It is invisible: hide body effects. An aura that gives away an invisible player is a bug report.
5. It teleports: a trail must be cut, not drawn across the map (`TrailBuffer` in `references/quads.md` does that).

Height is a share of the hitbox (`getBbHeight() * 0.5`), so the same effect fits a chicken and a ravager. Scale the piece count, not
the texels: 16 texels per block stays.

## First and third person

`!camera.isDetached() && camera.getEntity() == owner` means "these are my own eyes".

| Effect | First person | Third person and others |
|---|---|---|
| aura around the body | off, or only the pieces below the knees | full |
| slash from my own weapon | start 1 block or more ahead of the camera | start at the hand |
| beam from the hand | start point offset to the side and slightly down, end point exact | start at the hand |
| shield bubble | off; a thin edge overlay (`minecraft-shader-vfx` (its `screen.md`)) | full |
| ground ring | the same | the same |

- The first person hand is drawn afterwards with its own field of view. A world quad cannot sit exactly on it. Hide the
  seam: begin the beam a little ahead and let a drawn muzzle frame cover it.
- Nothing see-through may fill the middle of the player's own screen for more than 2 or 3 ticks. It hides the fight.
- In third person the camera can be inside a big effect. Test with the back against a wall.
- Spectators look through another entity's eyes: `camera.getEntity()` covers that, `minecraft.player` does not.

## Ending

Three ways, all through the same closing frames: life runs out, the server stops it, the owner is gone. Plan 3 to 6 ticks in which
pieces disappear one after another. A fade of the alpha value is the modern-engine answer and shows as haze on a pixel sheet.

`stop(key, false)` cuts at once. Use it for a cancelled or interrupted cast, where the missing end is the message.
