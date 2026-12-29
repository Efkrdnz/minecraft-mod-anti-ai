# Vague request to exact request

Copy the exact version and change the numbers, do not drop them.

## The picture: quads

### Words

| Term | Means |
|---|---|
| quad | one flat rectangle, four corners |
| billboard | a quad that always faces the camera |
| axis-locked billboard | turns toward the camera around one axis only |
| crossed planes | two quads that cross at a right angle |
| ribbon, trail | a strip of quads along a path |
| beam | a strip between two points |
| ground decal | a picture that lies on the ground |
| stamp | one piece drawn many times |
| texel density | texture pixels per block |
| UV scroll | the texture moves, the quad does not |
| cutout | texels are there or not, none half see-through |
| additive | adds light to what is behind it |
| depth write | the quad hides what is drawn behind it later |
| z-fighting | two surfaces in one place that flicker |
| partial tick | how far this frame is between two ticks |
| seed | the number that decides the shape |

### Pairs

**"make a laser come out of the hand"**
> Beam as one camera-facing strip from the hand to the hit point, 8 texels wide, 16 texels per block, cutout,
> full-bright. Cut it into pieces of 5 to 11 texels, shift pieces by 1 texel, new seed every 2 ticks. Texture
> scrolls 1 texel per tick toward the target. Opens for 2 ticks at 2 texels wide. 3-frame sprite at the hit point.

**"add a cool sword trail"**
> Trail quads between 50 percent of the blade and the tip, 3 samples per tick during the 4-tick swing. UVs measured
> from the tip at 16 texels per block: a 2-texel bright edge on the tip path, darker rags inside. The old end tears
> into 3 pieces and is gone 4 ticks after the swing. No glow, no smooth fade.

**"shockwave when it hits the ground"**
> Ring of 8-texel stamps that stand on each block's own top face. Radius 10, 17, 22, 25, 27 texels, one step every
> 2 ticks. 15 percent of the stamps missing in runs of 3, more on each step. World-lit dust colours. Plus a 64x64
> crack decal that follows slabs and stairs, stays 12 ticks whole, then loses pieces in 2 frames.

**"make a magic circle"**
> Ground decal, 48x48 texels, drawn by hand with one gap and one rune out of line, turned by a quarter from the
> seed. Projected straight down over uneven blocks. Appears in 3 drawn frames of 2 ticks. It does not rotate.

**"a shield sphere around the player"**
> Faceted shell, 8 panels of 20 texels and one leaning tier, open at the top. One or two panels missing, 3 panel
> drawings. Cutout, far side in darker colours first. A hit lights the 2 nearest panels for 4 ticks. The owner in
> first person sees it only when hit.

**"chain lightning"**
> Jagged bolt per pair of targets: 5 uneven joints, up to 0.5 block sideways, 4 texels wide, new shape every 2 ticks,
> 6 ticks in all. One branch at most. Next target starts 2 ticks later. In the last 2 ticks every other piece is gone.

**"leave a trail when dashing"**
> Camera-facing ribbon through the last 8 ticks, 8 texels wide at the player and 2 at the end, in whole-texel steps.
> The texture is pinned to the distance travelled, so the marks stay in place in the world.

**"a pillar of light"**
> Upright billboard around Y, 12x64 texels, ragged sides, bright core 1 texel off the middle, 4 frames. A ground
> sprite at the foot, so it also reads from above. Additive only for the 3-texel core, over cutout art.

### Lines to add to any of them

- `16 texels per block on every quad. Thin parts crop the texture, they never squash it.`
- `Positions use the partial tick. Frame, seed and radius change only every 2 ticks.`
- `Draw it after block entities as cutout, so it shows through water.`
- `Say in one line what breaks the symmetry.`

### Words that lead the wrong way

`glowing`, `energy`, `smooth trail`, `volumetric`, `perfect ring`, `particles everywhere`. Say the quad type, the size
in texels and the number of ticks.

## The machinery: start, sync, performance

| Term | One line |
|---|---|
| client-side effect | drawn by each player's game, the server only says it began |
| effect manager | one list that ticks, draws and removes every running effect |
| start packet | the one message with kind, place, seed and start tick |
| seed | one number that gives everybody the same random shape |
| lifetime, closing frames | how many ticks it lives, and the last few in which it breaks up |
| anchor, follow an entity | what the effect is fixed to |
| partial tick | how far this frame is between two ticks; for position only |
| stepped animation | the picture changes on ticks, not on every frame |
| late joiner | someone who comes into range while it already runs |
| batching | many quads of one render type in one draw call |
| frustum culling | skip what the camera cannot see |
| level of detail (LOD) | fewer pieces far away |
| effect budget | an upper limit for all effects together |
| overdraw | see-through layers drawn over the same pixel again and again |
| fallback | the drawn sheet used while a shader pack is on |

### 1. Multiplayer shapes differ

Vague: "The ability effect looks different for each player, fix it."

Precise:
> The crack effect picks its shape with `level.random` on each client. Send one `int seed` in the start packet and take every random choice of
> the shape from it (`VfxTiming.pick(seed, slot, bound)`). Sparks may stay random. Check with two clients side by side.

### 2. Many particles from the server

Vague: "My beam ability lags the server."

Precise:
> The beam sends 60 particles per tick with `sendParticles`. Replace it: one start packet (kind, owner id, seed, start tick), one stop packet, and a
> client effect that draws the beam as 2 to 4 textured quads from the owner's hand to its look target. 16 texels per block, frame change every 2
> ticks, 4 closing ticks when it stops. Damage stays on the server and does not depend on the effect.

### 3. Aura that late players do not see

Vague: "Players who arrive later don't see the aura."

Precise:
> NeoForge 1.21.1. Keep running auras in a server list. Every 5 ticks tell players within 64 blocks who were not told yet; forget a player on
> login, respawn, dimension change and `StartTracking`. The client gets the start tick and joins the loop in the middle. Remove it when the owner is
> gone, play 6 closing ticks at the last position, and hide it while the owner is invisible.

### 4. Effect lags the game

Vague: "FPS drops when 20 players use the ability, optimize it."

Precise:
> Measure first: frame time with and without 20 effects, and the profiler slice of my render call. Then: one `static final` render type per texture, effects
> grouped so that each type is one draw call, light looked up per tick, not per frame, skip beyond 48 blocks and outside the frustum with a box
> around the whole effect, half the pieces from 24 blocks. Do not lower the texel density. Show the numbers before and after.

### 5. Crash on the server

Vague: "It won't start on a server: Attempted to load class net/minecraft/client/..."

Precise:
> Forge 1.20.1. My packet class names a client class. Move the handling to `VfxManager` and call it only through
> `DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> VfxManager.start(msg))`. No import from `net.minecraft.client` in the packet, the kind list or the
> server code. Prove it by starting the dedicated server run configuration.

### 6. A new ability effect from zero

Vague: "Add a cool hit effect to my sword."

Precise:
> Fabric 1.21.1, Mojang mappings. A cut mark at the hit position: one 16x16 sheet with 4 drawn frames, 4 steel tones, holds 1-1-2-4 ticks, cutout, full-bright,
> facing the camera. Lean, mirror and a nudge of whole texels from the seed, so two hits never look alike. Start it with one packet to players within 48
> blocks. No shader, no bloom, no ring. Vanilla sweep sound pitched 0.9 to 1.1. Drop it after 8 ticks.

### 7. Choosing a library

Vague: "Which library should I use for effects?"

Precise:
> My mod runs on Forge 1.20.1 and NeoForge 1.21.1, is on CurseForge with rewards on, and needs about 6 pixel-style effects. Compare own quads with ParticleStorm and
> Photon: builds for both versions, licence with rewards, behaviour with Oculus and Embeddium, size for players. Recommend one and say its catch.

### Lines to add to any effect prompt

- "Same seed, same shape on every client."
- "Frames change on ticks. Only the position uses the partial tick."
- "Say what happens when the owner dies, leaves, turns invisible or changes dimension."
- "With a shader pack on, use the drawn sheet: same place, size, life and palette."
- "Give the number of quads and draw calls for 20 at once."

### Words that lead the wrong way

"smooth" (gives per-frame blending), "optimized" without a number (gives random caching), "synced" (gives a packet every tick), "particle system"
(gives a framework before the first effect works).
