# What vanilla really does, in numbers

Use these when an agent asks "how many" or "how long". Counted from Mojang's official
`bedrock-samples` repository (194 particle files, version of 8 December 2026). They are Bedrock files, so treat them as the
house style and not as Java code. Ticks are converted from seconds.

## The set as a whole

| Question | Result |
|---|---|
| Cutout, blended, additive | 167, 26 and 0 files (1 more is opaque) |
| World-lit or always bright | 140 lit, 54 bright |
| Animated by flipbook | 85, and 82 of those stretch it to the lifetime |
| Most common frame count | 8 frames (60 files), then 16 (8 files) |
| Turned fully to the camera | 189 (176 aimed at it, 13 aligned with it) |
| Collides with blocks | 83 |
| Motion | 166 use forces and drag, 22 use a formula for position |

## Single effects

| Effect | Count | Life (ticks) | Notes |
|---|---|---|---|
| Large explosion | 1 | 6-10 | 16 frames, size 1 |
| Huge explosion | about 48 over 8 ticks | 6-10 | the same sprite repeated |
| Wind charge burst | up to 10 over 8 ticks | 12-16 | 12 frames, 32x32 |
| Sonic boom | 1 per point | 16 | 16 frames, 32x32 |
| Critical hit | up to 48 over 3 ticks | 4-10 | starts at 10-20 blocks/s, very strong drag |
| Totem | up to 48 over 3 ticks | 60-72 | starts at 10-35 blocks/s, very strong drag |
| Ravager roar | 40 | 18-82 | strong push, then drag |
| Dust plume | 7 | 7-14 | 8 frames |
| Electric spark | 1 per call | 3-5 | always bright |
| Sculk charge pop | 1 per call | 6-10 | 4 frames, 16x16 |
| Shrieker | 4 per second for 4 s | 30 | rings that rise |
| Ground smash (probably the mace: the sound file names match) | 500 and 250 | 40-50 | tiny block-colored flecks, world-lit, falling |

## What to take from it

1. A big moment is often one animated sprite, repeated a little, not a new shape.
2. High counts happen, but only for tiny, short or falling pieces that share one role.
3. Pops come from a high start speed and very strong drag, not from many particles.
4. Always-bright is the exception (about 3 in 10), and additive glow is not used. Hard edges and world light are normal.

Java facts that match: `sonic_boom` has 16 frames, `gust` 12 and `sculk_charge_pop` 4
(Minecraft Wiki). Java dust lives 8-40 ticks multiplied by its scale.
