# Four anime-style kits

Original abilities that use the recipes together. What makes them feel like anime is the **timing contrast**
(long quiet, one tick of everything, long echo), a clear pose, and one dark tick, not more light. Names, shapes
and colours here are inventions: keep it that way. Do not rebuild a known character's named move, crest or
colour signature; take the timing and give it your own shape.

Ticks count from the active tick. `ramp` names are rows of `ramps.png`.

## 1. Hushed Edge (single draw-cut)
| Tick | What |
|---|---|
| -8 to -1 | the player crouches, hand on the hilt; world sounds stay, no effect |
| 0 | the player is 6 blocks further. `cut_line`, ramp `steel`, slant 17. One afterimage at the start, life 12 |
| 1-4 | nothing moves. This is the ability |
| 5 | all damage at once. The halves slide |
| 6-8 | one star per target, left to right; the dark tick on the last |
| 9-20 | 3 dust motes; the sword goes back into its sheath with one click |

## 2. Threefold Tide (melee chain)
| Tick | What |
|---|---|
| 0 | `slash_arc` ramp `tide`, slant 18, size 48x30 |
| 7 | mirrored, slant -26, size 56x36 |
| 12 | mirrored back, slant 34, size 72x44, `Thickness` stays: more texels, not bigger pixels |
| 13 | finisher star 40x40 with the dark tick, target held 3 ticks |
| 13-40 | one `ground_crack` 64x64 with ramp `tide`, only if the target stands on the ground |

The gaps get shorter (7, then 5 ticks) while the arcs get larger. Equal gaps feel like a machine.

## 3. Lantern Palm (charged beam)
| Tick | What |
|---|---|
| -30 to -6 | charge: from `references/zone.md`. Every 10 ticks the core in the palm grows by one size step |
| -5 to -1 | everything stops, the core shrinks to 8x8. The pause sells the shot |
| 0 | `beam`, 30 texels wide, ramp `gold`, the caster slides back 0.4 blocks |
| 1 | the first star with the dark tick |
| 2-16 | hold; stars at 5, 12, 17, new seeds, no dark tick |
| 17-20 | closes into threads |
| 17-60 | a `ground_crack` with `HotTicks` 14 under the end point if it was on a floor |

## 4. Static Step (dash into chain lightning)
| Tick | What |
|---|---|
| 0 | dash of 7 blocks, 3 afterimages with ramp `storm`, lives 8, 10, 12 |
| 3 | `dash_streaks`; the player stands still in the end pose |
| 6 | the first `bolt` leaves from the **oldest afterimage**, not from the player |
| 8, 10 | the next hops, each to the nearest target not yet hit |
| 11 | dark tick on the last target only |

## How to make your own
1. One sentence: who moves, what stays still, what breaks.
2. Pick one hero layer. Everything else is darker, smaller or later.
3. Write the tick table before any code. Put a gap of at least 3 empty ticks into it.
4. One ramp for the ability, `steel` or `dust` for everything that is not magic.
5. Read the finished table aloud. If two rows happen on the same tick, one of them is probably not needed.
