# drawn_shape.glsl: what each function is for

`#moj_import <examplemod:drawn_shape.glsl>` after `#version 150`. The file has no uniforms, samplers or
`#version` line and works in both shader stages. All lengths are texels.

```glsl
vec2 t = floor(texCoord0 * GRID) + 0.5;   // texel centre. With pixel_look.glsl: px_cell(uv, grid) + 0.5
vec2 d = t - GRID * 0.5;                  // from the centre
uint seed = uint(Seed);
vec2 aim = normalize(Aim);
```

| Function | Gives | Typical call |
|---|---|---|
| `asy_rand(int or ivec2, seed)` | 0..1, same on every GPU | `asy_rand(ivec2(t), seed)` |
| `asy_pick(n, lo, hi, seed)` | one value per cast | `asy_pick(1, 14.0, 18.0, seed)` radius |
| `asy_noise(t, cell, seed)` | smooth blobs, crowded around 0.5 | `asy_noise(t, 5.0, seed)` |
| `asy_even(noise)` | same blobs, spread evenly | always before a threshold |
| `asy_turn(d)` | angle as 0..1 | |
| `asy_sector(turn, count, jitter, seed)` | piece number, place in it, its width | `asy_sector(turn, 7, 0.8, seed)` |
| `asy_around(turn, lobes, seed)` | smooth 0..1 around the circle, no seam | `asy_around(turn, 3, seed)` |
| `asy_gaps(turn, count, share, seed)` | 1 ink, 0 gap | `asy_gaps(turn, 7, 0.16, seed)` |
| `asy_lean(d, aim, back, front)` | multiplier by direction | `asy_lean(d, aim, 0.65, 1.1)` |
| `asy_offcentre(d, radius, focus)` | replaces `length(d) / radius` | `asy_offcentre(d, 8.0, aim * 2.5)` |
| `asy_warp(t, cell, amount, seed)` | moved texel, still on the grid | `asy_warp(t, 7.0, 1.0, seed)` |
| `asy_ring(d, radius, thick, rough, seed)` | ink, place across, width there | `asy_ring(d, 18.0, 4.0, 1.3, seed)` |
| `asy_burst(turn, count, rMin, rMax, seed)` | outline radius with one hero spike | `length(d) < asy_burst(...)` |
| `asy_chip(t, inside, depth, seed)` | edge distance with bites taken out | `asy_chip(t, inside, 1.5, seed) > 0.0` |
| `asy_shards(d, aim, travel, spread, first, count, seed)` | 0, or size class 1 to 3 | `asy_shards(d, aim, 12.0, 0.14, 0, 5, seed)` |
| `asy_order(t, cell, seed)` | when a texel leaves, 0..1, even | `asy_order(t, 5.0, seed)` |
| `asy_order_along(order, along, weight)` | the same with a direction | weight 0.3 to 0.5 |
| `asy_alive(order, progress)` | still there? | `if (!asy_alive(o, p)) discard;` |
| `asy_dying(order, progress, band)` | leaves next: darker step | band 0.1 to 0.2 |
| `asy_part_age(age, part, maxDelay, seed)` | whole ticks since this part began | `< 0.0` means not yet |
| `asy_part_life(age, part, maxDelay, life, seed)` | 0..1 with its own length | |
| `asy_flicker(age, part, hold, seed)` | new random value every `hold` ticks | hold 2 to 4 |
| `asy_orient(uv, seed)` | one of 8 flips and turns | square masks without an up side |
| `asy_flip_side(uv, seed)` | mirrored across the stroke or not | slashes |

## Three that need a word

**Domain warping** is `shape(t + noise)` in place of `shape(t)`. Online examples push it by several
times the noise size and nest it twice, which gives marble. Here it is a tremble of the hand: one
layer, 1 or 2 texels, then snapped again. `asy_warp` moves everything together, so a ring stays a ring.

**`asy_even` is not optional.** Value noise is bell-shaped. With a raw threshold of 0.2 only 9 percent
of the texels are gone, and 0.8 removes 91 percent, so a dissolve waits, rushes through the middle and
waits again. After `asy_even` the measured error is under 1 percent. `asy_order` has it built in.

**`asy_offcentre`** moves the inner circles more than the outer ones, like nested bowls pushed to one
side. The outline stays where it was, so the hitbox reading does not change.

## Cost

One `asy_noise` is 4 hashes, `asy_warp` 8, `asy_order` 8, `asy_ring` 10, `asy_shards` 4 per shard. An
effect with all of them is around 60 small integer hashes per pixel. That is fine for a few quads and
wrong for hundreds of particles: bake those into a sprite sheet. Compute noise once and reuse it.
Not measured on a real graphics card.
