# Beam

**Reads as** a thick stroke of energy pushed out of the hands. Preview: `preview/scene_beam.gif`.

| Layer | Quad | What |
|---|---|---|
| Charge | billboard at the hand, 12x10 then 20x16 | `orb_core`, 5 ticks |
| Ray | one ribbon from hand to hit point that turns to the camera, 12 texels wide for a ray, 30 for two hands | `beam` |
| End | star on the hit point, every 5 or 7 ticks with a new seed | `impact_burst` |
| Scorch | 1 smoke or block particle every 3 ticks at the hit point | sprite particle |

One ribbon is enough. A second, wider ribbon with low alpha around it is the usual glow haze: leave it out.
From straight behind, a ribbon gets short but not thin, so first person works when the ray starts at the
hand (right 0.35, down 0.3, forward 0.6 from the eye) and not at the eye.

**Uniforms**: `FlowTexels` 3 whole texels per tick, `CloseTicks` 4. **Ramp**: `tide`, `gold`, `ember`.

| Tick | Server | Client |
|---|---|---|
| 0-4 | casting, caster slowed | the core grows in two steps |
| 5 | first damage, ray cast | a 2-texel thread the whole way |
| 6 | | two thirds width |
| 7 | | overshoot to full width. The star's dark tick was one tick earlier |
| 8 to hold | damage every 5 ticks, sends the end point when it moves | width settles at 86 percent, marks flow outwards |
| last 4 | stops damage at the first of them | narrows, breaks into threads, gone |

If the end point moves, send it at most every 2 ticks and interpolate the ribbon's end between packets.
Do not interpolate the picture. The flow is counted from the hand, so a longer ray never slides its marks.

**Breaks the symmetry**: one side is thin and nearly flat, the other carries saw teeth of 9 to 12 texels that lean toward the
target, about one in four stays small, and the seed picks which side is the heavy one. The hot line sits off the middle, the ray
bends in long steps, the far end is torn, the muzzle is a wedge.
**Sound**: `BEACON_ACTIVATE` pitch 1.6 in the charge, `GUARDIAN_ATTACK` or a custom hit on tick 5, one
quiet loop while it holds, stopped with the ray.
**Fallback**: `textures/vfx/fallback/beam_<row>.png`, baked at 32 texels wide. Longer and shorter rays are cut from it in pieces,
never stretched. A thin ray (12 texels) squeezes its height, so bake a sheet with that size if you use one a lot.
**Sprite is better** for a thin, steady ray, such as a guardian-style channel: a 16x16 scrolling texture is
simpler and works with every shader pack.
